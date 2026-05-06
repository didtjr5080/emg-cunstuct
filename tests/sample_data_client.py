import json
import random
import time

import requests


BASE_URL = "http://localhost:8000"


def create_patient() -> int:
    response = requests.post(
        f"{BASE_URL}/patients",
        json={
            "name": "Sample Patient",
            "identifier": f"sample-{int(time.time())}",
            "birth_year": 1980,
            "diagnosis": "MVP async feedback test",
        },
        timeout=10,
    )
    response.raise_for_status()
    patient = response.json()
    print("created patient:", patient["id"])
    return patient["id"]


def upload_completed_record(patient_id: int) -> str:
    now = time.time()
    emg_samples = [
        {"timestamp": now + index * 0.1, "channel": 0, "value": round(random.uniform(0.1, 0.95), 3)}
        for index in range(40)
    ]
    hand_samples = [
        {"timestamp": now + index * 0.1, "x": round(random.random(), 3), "y": round(random.random(), 3)}
        for index in range(40)
    ]
    game_events = [
        {"timestamp": now + 0.5, "event_type": "spawn", "target_id": "target-1"},
        {"timestamp": now + 1.2, "event_type": "hit", "target_id": "target-1", "x": 0.45, "y": 0.62},
        {"timestamp": now + 2.4, "event_type": "miss", "target_id": "target-2", "x": 0.10, "y": 0.20},
        {"timestamp": now + 3.1, "event_type": "click", "target_id": "target-3", "x": 0.80, "y": 0.40},
    ]

    files = {
        "video": ("sample.webm", b"sample video bytes for MVP upload test", "video/webm"),
    }
    data = {
        "patient_id": str(patient_id),
        "duration_seconds": "35.5",
        "emg_samples": json.dumps(emg_samples),
        "hand_samples": json.dumps(hand_samples),
        "game_events": json.dumps(game_events),
        "notes": "Patient completed the game on Android app.",
    }
    response = requests.post(f"{BASE_URL}/patients/{patient_id}/records", data=data, files=files, timeout=20)
    response.raise_for_status()
    record = response.json()
    print("uploaded record:", record["id"])
    return record["id"]


def submit_feedback(record_id: str) -> None:
    response = requests.post(
        f"{BASE_URL}/records/{record_id}/feedback",
        json={
            "doctor_name": "Dr. Sample",
            "comment": "Good completion. Review hand stability on misses.",
            "recommendation": "Repeat the same difficulty twice this week.",
        },
        timeout=10,
    )
    response.raise_for_status()
    print("saved feedback:", response.json()["id"])


def print_record(record_id: str) -> None:
    response = requests.get(f"{BASE_URL}/records/{record_id}", timeout=10)
    response.raise_for_status()
    print("record detail:")
    print(response.json())


def main() -> None:
    patient_id = create_patient()
    record_id = upload_completed_record(patient_id)
    submit_feedback(record_id)
    print_record(record_id)


if __name__ == "__main__":
    main()
