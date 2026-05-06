from datetime import datetime, timedelta

from sqlalchemy import func, select
from sqlalchemy.orm import Session, selectinload

from backend.app.models.entities import (
    DoctorFeedback,
    EmgSample,
    GameEvent,
    HandSample,
    RehabSession,
    SessionSummary,
)


def create_session(
    db: Session,
    patient_id: int,
    played_at: datetime | None = None,
    duration_seconds: float | None = None,
    video_path: str | None = None,
    notes: str | None = None,
) -> RehabSession:
    session = RehabSession(
        patient_id=patient_id,
        status="submitted",
        started_at=played_at or datetime.utcnow(),
        ended_at=(played_at or datetime.utcnow()) if duration_seconds is None else None,
        played_at=played_at,
        submitted_at=datetime.utcnow(),
        video_path=video_path,
        notes=notes,
    )
    if duration_seconds is not None:
        start = played_at or datetime.utcnow()
        session.started_at = start
        session.ended_at = start + timedelta(seconds=duration_seconds)
    db.add(session)
    db.commit()
    db.refresh(session)
    return session


def get_session(db: Session, session_id: str) -> RehabSession | None:
    stmt = (
        select(RehabSession)
        .where(RehabSession.id == session_id)
        .options(
            selectinload(RehabSession.patient),
            selectinload(RehabSession.summary),
            selectinload(RehabSession.feedback),
        )
    )
    return db.scalars(stmt).first()


def list_records(db: Session) -> list[RehabSession]:
    stmt = (
        select(RehabSession)
        .options(
            selectinload(RehabSession.patient),
            selectinload(RehabSession.summary),
            selectinload(RehabSession.feedback),
        )
        .order_by(RehabSession.submitted_at.desc(), RehabSession.started_at.desc())
    )
    return list(db.scalars(stmt).all())


def list_records_by_patient(db: Session, patient_id: int) -> list[RehabSession]:
    stmt = (
        select(RehabSession)
        .where(RehabSession.patient_id == patient_id)
        .options(
            selectinload(RehabSession.patient),
            selectinload(RehabSession.summary),
            selectinload(RehabSession.feedback),
        )
        .order_by(RehabSession.submitted_at.desc(), RehabSession.started_at.desc())
    )
    return list(db.scalars(stmt).all())


def list_pending_review_records(db: Session) -> list[RehabSession]:
    stmt = (
        select(RehabSession)
        .where(RehabSession.status.in_(["submitted", "under_review"]))
        .options(
            selectinload(RehabSession.patient),
            selectinload(RehabSession.summary),
            selectinload(RehabSession.feedback),
        )
        .order_by(RehabSession.submitted_at.desc())
    )
    return list(db.scalars(stmt).all())


list_sessions = list_records
list_pending_review_sessions = list_pending_review_records


def add_emg_sample(db: Session, session_id: str, timestamp: datetime, channel: int, value: float) -> EmgSample:
    sample = EmgSample(session_id=session_id, timestamp=timestamp, channel=channel, value=value)
    db.add(sample)
    db.commit()
    db.refresh(sample)
    return sample


def add_hand_sample(db: Session, session_id: str, timestamp: datetime, x: float, y: float) -> HandSample:
    sample = HandSample(session_id=session_id, timestamp=timestamp, x=x, y=y)
    db.add(sample)
    db.commit()
    db.refresh(sample)
    return sample


def add_game_event(
    db: Session,
    session_id: str,
    timestamp: datetime,
    event_type: str,
    target_id: str | None = None,
    x: float | None = None,
    y: float | None = None,
    metadata_json: str | None = None,
) -> GameEvent:
    event = GameEvent(
        session_id=session_id,
        timestamp=timestamp,
        event_type=event_type,
        target_id=target_id,
        x=x,
        y=y,
        metadata_json=metadata_json,
    )
    db.add(event)
    db.commit()
    db.refresh(event)
    return event


def latest_emg_value(db: Session, session_id: str) -> float | None:
    stmt = select(EmgSample.value).where(EmgSample.session_id == session_id).order_by(EmgSample.timestamp.desc())
    return db.scalars(stmt).first()


def latest_hand_position(db: Session, session_id: str) -> dict[str, float] | None:
    stmt = select(HandSample).where(HandSample.session_id == session_id).order_by(HandSample.timestamp.desc())
    sample = db.scalars(stmt).first()
    if sample is None:
        return None
    return {"x": sample.x, "y": sample.y}


def event_counts(db: Session, session_id: str) -> dict[str, int]:
    stmt = select(GameEvent.event_type, func.count(GameEvent.id)).where(GameEvent.session_id == session_id).group_by(GameEvent.event_type)
    counts = {"hit": 0, "miss": 0, "click": 0, "spawn": 0}
    for event_type, count in db.execute(stmt).all():
        counts[event_type] = count
    return counts


def upsert_summary(db: Session, session_id: str, values: dict) -> SessionSummary:
    summary = db.scalars(select(SessionSummary).where(SessionSummary.session_id == session_id)).first()
    if summary is None:
        summary = SessionSummary(session_id=session_id, **values)
        db.add(summary)
    else:
        for key, value in values.items():
            setattr(summary, key, value)
    db.commit()
    db.refresh(summary)
    return summary


def upsert_feedback(
    db: Session,
    session: RehabSession,
    doctor_name: str,
    comment: str,
    recommendation: str | None,
) -> DoctorFeedback:
    feedback = db.scalars(select(DoctorFeedback).where(DoctorFeedback.session_id == session.id)).first()
    if feedback is None:
        feedback = DoctorFeedback(
            session_id=session.id,
            doctor_name=doctor_name,
            comment=comment,
            recommendation=recommendation,
        )
        db.add(feedback)
    else:
        feedback.doctor_name = doctor_name
        feedback.comment = comment
        feedback.recommendation = recommendation
        feedback.updated_at = datetime.utcnow()
    session.status = "feedback_sent"
    db.commit()
    db.refresh(feedback)
    return feedback


def get_emg_samples(db: Session, session_id: str) -> list[EmgSample]:
    stmt = select(EmgSample).where(EmgSample.session_id == session_id).order_by(EmgSample.timestamp)
    return list(db.scalars(stmt).all())


def get_hand_samples(db: Session, session_id: str) -> list[HandSample]:
    stmt = select(HandSample).where(HandSample.session_id == session_id).order_by(HandSample.timestamp)
    return list(db.scalars(stmt).all())


def get_game_events(db: Session, session_id: str) -> list[GameEvent]:
    stmt = select(GameEvent).where(GameEvent.session_id == session_id).order_by(GameEvent.timestamp)
    return list(db.scalars(stmt).all())
