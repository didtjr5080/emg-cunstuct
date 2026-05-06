from backend.app.repositories.firestore_repository import FirestoreRepository


def main() -> None:
    repo = FirestoreRepository()

    patient = repo.create_patient(
        {
            "name": "Kim Patient",
            "memo": "Right hand rehabilitation sample patient",
        }
    )

    record = repo.create_record(
        patient["id"],
        {
            "game_type": "target_hit",
            "score": 120,
            "duration_sec": 60,
            "summary": {
                "avg_emg": 430.5,
                "max_emg": 812,
                "hit_count": 12,
                "miss_count": 3,
                "hit_rate": 0.8,
                "avg_reaction_time_ms": 520,
            },
            "emg_samples": [
                {"timestamp_ms": 0, "value": 320, "normalized_value": 0.31},
                {"timestamp_ms": 1000, "value": 460, "normalized_value": 0.46},
                {"timestamp_ms": 2000, "value": 610, "normalized_value": 0.61},
            ],
            "hand_samples": [
                {"timestamp_ms": 0, "x": 0.52, "y": 0.33, "confidence": 0.91},
                {"timestamp_ms": 1000, "x": 0.58, "y": 0.38, "confidence": 0.92},
                {"timestamp_ms": 2000, "x": 0.62, "y": 0.41, "confidence": 0.9},
            ],
            "game_events": [
                {
                    "timestamp_ms": 0,
                    "event_type": "game_start",
                    "payload": {},
                },
                {
                    "timestamp_ms": 1200,
                    "event_type": "target_spawn",
                    "payload": {"target_id": "t1", "x": 0.6, "y": 0.4},
                },
                {
                    "timestamp_ms": 1800,
                    "event_type": "hit",
                    "payload": {"target_id": "t1", "reaction_time_ms": 600},
                },
                {
                    "timestamp_ms": 60000,
                    "event_type": "game_end",
                    "payload": {},
                },
            ],
        },
    )

    feedback = repo.create_feedback(
        patient["id"],
        record["id"],
        {
            "doctor_name": "Dr. Lee",
            "comment": "Hit rate is stable and EMG activation improved.",
            "recommendation": "Repeat the same exercise twice per day for one week.",
        },
    )

    print("Seed data created")
    print(f"patient_id={patient['id']}")
    print(f"record_id={record['id']}")
    print(f"feedback_id={feedback['id']}")


if __name__ == "__main__":
    main()
