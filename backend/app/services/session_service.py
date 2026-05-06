import json
import shutil
from datetime import datetime
from pathlib import Path
from typing import Any
from uuid import uuid4

from fastapi import HTTPException, UploadFile
from pydantic import ValidationError
from sqlalchemy.orm import Session

from backend.app.analytics.summary import generate_session_summary
from backend.app.database import UPLOAD_DIR
from backend.app.models.entities import RehabSession
from backend.app.models.schemas import EmgIn, FeedbackCreate, GameEventIn, HandIn
from backend.app.repositories import patient_repository, session_repository


ALLOWED_VIDEO_EXTENSIONS = {".mp4", ".mov", ".webm", ".m4v"}


def _timestamp_to_datetime(value: float | None) -> datetime:
    if value is None:
        return datetime.utcnow()
    return datetime.utcfromtimestamp(value)


def _parse_json_list(raw: str | None, field_name: str) -> list[dict[str, Any]]:
    if raw in (None, ""):
        return []
    try:
        value = json.loads(raw)
    except json.JSONDecodeError as exc:
        raise HTTPException(status_code=422, detail=f"{field_name} must be valid JSON") from exc
    if not isinstance(value, list):
        raise HTTPException(status_code=422, detail=f"{field_name} must be a JSON array")
    return value


def save_video_file(video: UploadFile | None) -> str | None:
    if video is None or not video.filename:
        return None

    extension = Path(video.filename).suffix.lower()
    if extension not in ALLOWED_VIDEO_EXTENSIONS:
        raise HTTPException(status_code=400, detail="Video must be one of: mp4, mov, webm, m4v")

    filename = f"{uuid4()}{extension}"
    destination = UPLOAD_DIR / filename
    with destination.open("wb") as output:
        shutil.copyfileobj(video.file, output)
    return f"/uploads/{filename}"


def submit_rehab_record(
    db: Session,
    patient_id: int,
    duration_seconds: float,
    emg_samples_json: str | None,
    hand_samples_json: str | None,
    game_events_json: str | None,
    video: UploadFile | None,
    played_at: datetime | None = None,
    notes: str | None = None,
) -> RehabSession:
    patient = patient_repository.get_patient(db, patient_id)
    if patient is None:
        raise HTTPException(status_code=404, detail="Patient not found")

    try:
        emg_samples = [EmgIn(**item) for item in _parse_json_list(emg_samples_json, "emg_samples")]
        hand_samples = [HandIn(**item) for item in _parse_json_list(hand_samples_json, "hand_samples")]
        game_events = [GameEventIn(**item) for item in _parse_json_list(game_events_json, "game_events")]
    except ValidationError as exc:
        raise HTTPException(status_code=422, detail=exc.errors()) from exc

    video_path = save_video_file(video)
    session = session_repository.create_session(
        db,
        patient_id=patient_id,
        played_at=played_at,
        duration_seconds=duration_seconds,
        video_path=video_path,
        notes=notes,
    )

    for sample in emg_samples:
        session_repository.add_emg_sample(
            db,
            session.id,
            timestamp=_timestamp_to_datetime(sample.timestamp),
            channel=sample.channel,
            value=sample.value,
        )
    for sample in hand_samples:
        session_repository.add_hand_sample(
            db,
            session.id,
            timestamp=_timestamp_to_datetime(sample.timestamp),
            x=sample.x,
            y=sample.y,
        )
    for event in game_events:
        session_repository.add_game_event(
            db,
            session.id,
            timestamp=_timestamp_to_datetime(event.timestamp),
            event_type=event.event_type,
            target_id=event.target_id,
            x=event.x,
            y=event.y,
            metadata_json=json.dumps(event.metadata) if event.metadata else None,
        )

    generate_session_summary(db, session)
    db.refresh(session)
    return session


def save_doctor_feedback(db: Session, record_id: str, payload: FeedbackCreate):
    session = session_repository.get_session(db, record_id)
    if session is None:
        raise HTTPException(status_code=404, detail="Record not found")
    feedback = session_repository.upsert_feedback(
        db,
        session=session,
        doctor_name=payload.doctor_name,
        comment=payload.comment,
        recommendation=payload.recommendation,
    )
    db.refresh(session)
    return feedback


submit_completed_session = submit_rehab_record


def attach_video_to_record(db: Session, record_id: str, video: UploadFile):
    record = session_repository.get_session(db, record_id)
    if record is None:
        raise HTTPException(status_code=404, detail="Record not found")
    record.video_path = save_video_file(video)
    db.commit()
    db.refresh(record)
    return record
