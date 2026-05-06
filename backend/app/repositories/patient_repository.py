from datetime import datetime

from sqlalchemy import select
from sqlalchemy.orm import Session

from backend.app.models.entities import Patient
from backend.app.models.schemas import PatientCreate, PatientUpdate


def create_patient(db: Session, data: PatientCreate) -> Patient:
    patient = Patient(**data.model_dump())
    db.add(patient)
    db.commit()
    db.refresh(patient)
    return patient


def get_patient(db: Session, patient_id: int) -> Patient | None:
    return db.get(Patient, patient_id)


def list_patients(db: Session) -> list[Patient]:
    stmt = select(Patient).where(Patient.is_archived.is_(False)).order_by(Patient.created_at.desc())
    return list(db.scalars(stmt).all())


def update_patient(db: Session, patient: Patient, data: PatientUpdate) -> Patient:
    for key, value in data.model_dump(exclude_unset=True).items():
        setattr(patient, key, value)
    db.commit()
    db.refresh(patient)
    return patient


def archive_patient(db: Session, patient: Patient) -> Patient:
    patient.is_archived = True
    patient.archived_at = datetime.utcnow()
    db.commit()
    db.refresh(patient)
    return patient
