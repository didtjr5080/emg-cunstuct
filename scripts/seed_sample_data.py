import json
import random
import sys
import time
from pathlib import Path

PROJECT_ROOT = Path(__file__).resolve().parents[1]
if str(PROJECT_ROOT) not in sys.path:
    sys.path.insert(0, str(PROJECT_ROOT))

from backend.app.database import SessionLocal, init_db
from backend.app.models.schemas import FeedbackCreate, PatientCreate
from backend.app.repositories import patient_repository
from backend.app.services.session_service import save_doctor_feedback, submit_rehab_record


def sample_series(start: float):
    emg_samples = [
        {"timestamp": start + index * 0.1, "channel": 0, "value": round(random.uniform(0.15, 0.9), 3)}
        for index in range(50)
    ]
    hand_samples = [
        {"timestamp": start + index * 0.1, "x": round(random.random(), 3), "y": round(random.random(), 3)}
        for index in range(50)
    ]
    game_events = [
        {"timestamp": start + 0.4, "event_type": "spawn", "target_id": "target-1"},
        {"timestamp": start + 1.1, "event_type": "hit", "target_id": "target-1", "x": 0.55, "y": 0.40},
        {"timestamp": start + 2.0, "event_type": "spawn", "target_id": "target-2"},
        {"timestamp": start + 2.8, "event_type": "miss", "target_id": "target-2", "x": 0.20, "y": 0.70},
        {"timestamp": start + 3.5, "event_type": "click", "target_id": "target-3", "x": 0.45, "y": 0.45},
    ]
    return emg_samples, hand_samples, game_events


def main() -> None:
    init_db()
    db = SessionLocal()
    try:
        patient = patient_repository.create_patient(
            db,
            PatientCreate(
                name="Seed Patient",
                identifier=f"seed-{int(time.time())}",
                birth_year=1978,
                diagnosis="Hand rehabilitation",
                memo="Seed data for doctor review workflow.",
            ),
        )

        start = time.time()
        emg_samples, hand_samples, game_events = sample_series(start)
        record = submit_rehab_record(
            db=db,
            patient_id=patient.id,
            duration_seconds=42.0,
            emg_samples_json=json.dumps(emg_samples),
            hand_samples_json=json.dumps(hand_samples),
            game_events_json=json.dumps(game_events),
            video=None,
            notes="Seed rehabilitation game record.",
        )
        save_doctor_feedback(
            db,
            record.id,
            FeedbackCreate(
                doctor_name="Dr. Seed",
                comment="Initial seed feedback.",
                recommendation="Repeat at the same difficulty next session.",
            ),
        )
        print(f"Seed patient created: {patient.id}")
        print(f"Seed record created: {record.id}")
    finally:
        db.close()


if __name__ == "__main__":
    main()
