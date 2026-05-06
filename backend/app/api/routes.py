import shutil
from pathlib import Path

from fastapi import APIRouter, Depends, File, Form, HTTPException, Request, UploadFile
from fastapi.responses import HTMLResponse, RedirectResponse

from backend.app.core.firebase import FirebaseConfigurationError, get_media_root
from backend.app.models.schemas import (
    FeedbackCreate,
    FeedbackRead,
    PatientCreate,
    PatientRead,
    PatientUpdate,
    RecordCreate,
    RecordCreateResponse,
    RehabRecordDetail,
    RehabRecordRead,
)
from backend.app.repositories.firestore_repository import FirestoreRepository


router = APIRouter()

STATUS_LABELS = {
    "submitted": "제출됨",
    "under_review": "검토 중",
    "reviewed": "검토 완료",
    "feedback_sent": "피드백 전송됨",
}


def get_repository() -> FirestoreRepository:
    try:
        return FirestoreRepository()
    except FirebaseConfigurationError as exc:
        raise HTTPException(status_code=503, detail=str(exc)) from exc
    except Exception as exc:
        raise HTTPException(status_code=503, detail=f"Firestore connection failed: {exc}") from exc


def status_label(status: str) -> str:
    return STATUS_LABELS.get(status, status)


def record_score(record) -> float:
    return record.get("score", 0) if isinstance(record, dict) else getattr(record, "score", 0)


def get_patient_or_404(repo: FirestoreRepository, patient_id: str) -> dict:
    try:
        patient = repo.get_patient(patient_id)
    except Exception as exc:
        raise HTTPException(status_code=503, detail=f"Firestore read failed: {exc}") from exc
    if patient is None:
        raise HTTPException(status_code=404, detail="Patient not found")
    return patient


def get_record_or_404(repo: FirestoreRepository, patient_id: str, record_id: str) -> dict:
    try:
        record = repo.get_record(patient_id, record_id)
    except Exception as exc:
        raise HTTPException(status_code=503, detail=f"Firestore read failed: {exc}") from exc
    if record is None:
        raise HTTPException(status_code=404, detail="Record not found")
    return record


def find_record_location(repo: FirestoreRepository, record_id: str) -> tuple[str, dict]:
    try:
        for record in repo.list_all_records():
            if record["id"] == record_id:
                return record["patient_id"], record
    except Exception as exc:
        raise HTTPException(status_code=503, detail=f"Firestore read failed: {exc}") from exc
    raise HTTPException(status_code=404, detail="Record not found")


def save_record_video(patient_id: str, record_id: str, video: UploadFile) -> str:
    if not video.filename:
        raise HTTPException(status_code=400, detail="Video filename is required")
    if Path(video.filename).suffix.lower() != ".mp4":
        raise HTTPException(status_code=400, detail="Video must be an MP4 file")

    destination = get_media_root() / "patients" / patient_id / "records" / record_id / "session.mp4"
    destination.parent.mkdir(parents=True, exist_ok=True)
    with destination.open("wb") as output:
        shutil.copyfileobj(video.file, output)

    return f"/media/patients/{patient_id}/records/{record_id}/session.mp4"


@router.get("/", response_class=HTMLResponse)
def dashboard_home(request: Request, repo: FirestoreRepository = Depends(get_repository)):
    patients = repo.list_patients()
    records = repo.list_all_records()
    pending_records = repo.list_pending_review_records()
    return request.app.state.templates.TemplateResponse(
        "patients.html",
        {
            "request": request,
            "patients": patients,
            "records": records,
            "pending_records": pending_records,
            "status_label": status_label,
            "record_score": record_score,
        },
    )


@router.get("/dashboard/patients/new", response_class=HTMLResponse)
def dashboard_patient_new(request: Request):
    return request.app.state.templates.TemplateResponse(
        "patient_form.html",
        {"request": request, "patient": None, "action": "/dashboard/patients"},
    )


@router.post("/dashboard/patients", response_class=HTMLResponse)
def dashboard_patient_create(
    name: str = Form(...),
    memo: str | None = Form(None),
    repo: FirestoreRepository = Depends(get_repository),
):
    patient = repo.create_patient({"name": name, "memo": memo})
    return RedirectResponse(url=f"/dashboard/patients/{patient['id']}", status_code=303)


@router.get("/dashboard/patients/{patient_id}", response_class=HTMLResponse)
def dashboard_patient_detail(patient_id: str, request: Request, repo: FirestoreRepository = Depends(get_repository)):
    patient = get_patient_or_404(repo, patient_id)
    records = repo.list_records(patient_id)
    return request.app.state.templates.TemplateResponse(
        "patient_detail.html",
        {
            "request": request,
            "patient": patient,
            "records": records,
            "status_label": status_label,
            "record_score": record_score,
        },
    )


@router.get("/dashboard/patients/{patient_id}/edit", response_class=HTMLResponse)
def dashboard_patient_edit(patient_id: str, request: Request, repo: FirestoreRepository = Depends(get_repository)):
    patient = get_patient_or_404(repo, patient_id)
    return request.app.state.templates.TemplateResponse(
        "patient_form.html",
        {"request": request, "patient": patient, "action": f"/dashboard/patients/{patient_id}/edit"},
    )


@router.post("/dashboard/patients/{patient_id}/edit", response_class=HTMLResponse)
def dashboard_patient_update(
    patient_id: str,
    name: str = Form(...),
    memo: str | None = Form(None),
    repo: FirestoreRepository = Depends(get_repository),
):
    patient = repo.update_patient(patient_id, {"name": name, "memo": memo})
    if patient is None:
        raise HTTPException(status_code=404, detail="Patient not found")
    return RedirectResponse(url=f"/dashboard/patients/{patient_id}", status_code=303)


@router.post("/dashboard/patients/{patient_id}/archive", response_class=HTMLResponse)
def dashboard_patient_archive(patient_id: str, repo: FirestoreRepository = Depends(get_repository)):
    patient = repo.archive_patient(patient_id)
    if patient is None:
        raise HTTPException(status_code=404, detail="Patient not found")
    return RedirectResponse(url="/", status_code=303)


@router.get("/dashboard/records/{record_id}", response_class=HTMLResponse)
def dashboard_record_detail(record_id: str, request: Request, repo: FirestoreRepository = Depends(get_repository)):
    patient_id, _ = find_record_location(repo, record_id)
    record = repo.get_record_detail(patient_id, record_id)
    if record is None:
        raise HTTPException(status_code=404, detail="Record not found")
    return request.app.state.templates.TemplateResponse(
        "record_detail.html",
        {
            "request": request,
            "record": record,
            "status_label": status_label,
            "record_score": record_score,
            "emg_samples_json": record.get("emg_samples", []),
            "hand_samples_json": record.get("hand_samples", []),
        },
    )


@router.post("/dashboard/records/{record_id}/feedback", response_class=HTMLResponse)
def create_feedback_from_dashboard(
    record_id: str,
    doctor_name: str = Form(...),
    comment: str = Form(...),
    recommendation: str | None = Form(None),
    repo: FirestoreRepository = Depends(get_repository),
):
    patient_id, _ = find_record_location(repo, record_id)
    repo.create_feedback(
        patient_id,
        record_id,
        {"doctor_name": doctor_name, "comment": comment, "recommendation": recommendation},
    )
    return RedirectResponse(url=f"/dashboard/records/{record_id}", status_code=303)


@router.get("/patients", response_model=list[PatientRead])
def get_patients(repo: FirestoreRepository = Depends(get_repository)):
    return repo.list_patients()


@router.post("/patients", response_model=PatientRead)
def create_patient(payload: PatientCreate, repo: FirestoreRepository = Depends(get_repository)):
    return repo.create_patient(payload.model_dump())


@router.get("/patients/{patient_id}", response_model=PatientRead)
def get_patient(patient_id: str, repo: FirestoreRepository = Depends(get_repository)):
    return get_patient_or_404(repo, patient_id)


@router.put("/patients/{patient_id}", response_model=PatientRead)
def update_patient(patient_id: str, payload: PatientUpdate, repo: FirestoreRepository = Depends(get_repository)):
    patient = repo.update_patient(patient_id, payload.model_dump(exclude_unset=True))
    if patient is None:
        raise HTTPException(status_code=404, detail="Patient not found")
    return patient


@router.patch("/patients/{patient_id}/archive", response_model=PatientRead)
def archive_patient(patient_id: str, repo: FirestoreRepository = Depends(get_repository)):
    patient = repo.archive_patient(patient_id)
    if patient is None:
        raise HTTPException(status_code=404, detail="Patient not found")
    return patient


@router.get("/patients/{patient_id}/records", response_model=list[RehabRecordRead])
def get_patient_records(patient_id: str, repo: FirestoreRepository = Depends(get_repository)):
    get_patient_or_404(repo, patient_id)
    return repo.list_records(patient_id)


@router.post("/patients/{patient_id}/records", response_model=RecordCreateResponse)
def create_patient_record(patient_id: str, payload: RecordCreate, repo: FirestoreRepository = Depends(get_repository)):
    try:
        record = repo.create_record(patient_id, payload.model_dump())
    except ValueError as exc:
        raise HTTPException(status_code=404, detail=str(exc)) from exc
    except Exception as exc:
        raise HTTPException(status_code=503, detail=f"Firestore write failed: {exc}") from exc
    return {"record_id": record["id"], "status": record["status"]}


@router.get("/patients/{patient_id}/records/{record_id}", response_model=RehabRecordDetail)
def get_patient_record(patient_id: str, record_id: str, repo: FirestoreRepository = Depends(get_repository)):
    record = repo.get_record_detail(patient_id, record_id)
    if record is None:
        raise HTTPException(status_code=404, detail="Record not found")
    return record


@router.post("/patients/{patient_id}/records/{record_id}/video", response_model=RehabRecordRead)
def upload_record_video(
    patient_id: str,
    record_id: str,
    video: UploadFile = File(...),
    repo: FirestoreRepository = Depends(get_repository),
):
    get_record_or_404(repo, patient_id, record_id)
    video_path = save_record_video(patient_id, record_id, video)
    record = repo.attach_video_path(patient_id, record_id, video_path)
    if record is None:
        raise HTTPException(status_code=404, detail="Record not found")
    return record


@router.get("/patients/{patient_id}/records/{record_id}/feedback", response_model=list[FeedbackRead])
def get_record_feedback(patient_id: str, record_id: str, repo: FirestoreRepository = Depends(get_repository)):
    get_record_or_404(repo, patient_id, record_id)
    return repo.list_feedback(patient_id, record_id)


@router.post("/patients/{patient_id}/records/{record_id}/feedback", response_model=FeedbackRead)
def create_record_feedback(
    patient_id: str,
    record_id: str,
    payload: FeedbackCreate,
    repo: FirestoreRepository = Depends(get_repository),
):
    try:
        return repo.create_feedback(patient_id, record_id, payload.model_dump())
    except ValueError as exc:
        raise HTTPException(status_code=404, detail=str(exc)) from exc
    except Exception as exc:
        raise HTTPException(status_code=503, detail=f"Firestore write failed: {exc}") from exc


@router.put("/patients/{patient_id}/records/{record_id}/feedback/{feedback_id}", response_model=FeedbackRead)
def update_record_feedback(
    patient_id: str,
    record_id: str,
    feedback_id: str,
    payload: FeedbackCreate,
    repo: FirestoreRepository = Depends(get_repository),
):
    feedback = repo.update_feedback(patient_id, record_id, feedback_id, payload.model_dump(exclude_unset=True))
    if feedback is None:
        raise HTTPException(status_code=404, detail="Feedback not found")
    return feedback
