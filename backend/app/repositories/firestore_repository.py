from __future__ import annotations

from datetime import datetime, timezone
from typing import Any

from google.cloud.firestore_v1.base_query import FieldFilter

from backend.app.core.firebase import get_firestore_client


VALID_STATUSES = {"submitted", "under_review", "reviewed", "feedback_sent"}
BATCH_LIMIT = 400


def utcnow() -> datetime:
    return datetime.now(timezone.utc)


class FirestoreRepository:
    def __init__(self, db: Any | None = None) -> None:
        self.db = db or get_firestore_client()

    def _patients(self):
        return self.db.collection("patients")

    def _patient_ref(self, patient_id: str):
        return self._patients().document(str(patient_id))

    def _records(self, patient_id: str):
        return self._patient_ref(patient_id).collection("records")

    def _record_ref(self, patient_id: str, record_id: str):
        return self._records(patient_id).document(str(record_id))

    def _feedback(self, patient_id: str, record_id: str):
        return self._record_ref(patient_id, record_id).collection("feedback")

    def _with_id(self, snapshot) -> dict[str, Any] | None:
        if not snapshot.exists:
            return None
        data = snapshot.to_dict() or {}
        data["id"] = snapshot.id
        return data

    def _batch_set_collection(self, collection_ref, items: list[dict[str, Any]]) -> None:
        for start in range(0, len(items), BATCH_LIMIT):
            batch = self.db.batch()
            for item in items[start : start + BATCH_LIMIT]:
                batch.set(collection_ref.document(), item)
            batch.commit()

    def list_patients(self) -> list[dict[str, Any]]:
        patients = []
        for snapshot in self._patients().where(filter=FieldFilter("archived", "==", False)).stream():
            patient = self._with_id(snapshot)
            if patient:
                patients.append(patient)
        return sorted(patients, key=lambda item: item.get("created_at") or datetime.min.replace(tzinfo=timezone.utc), reverse=True)

    def create_patient(self, data: dict[str, Any]) -> dict[str, Any]:
        now = utcnow()
        payload = {
            "name": data["name"],
            "memo": data.get("memo"),
            "created_at": now,
            "updated_at": now,
            "archived": False,
        }
        ref = self._patients().document()
        ref.set(payload)
        payload["id"] = ref.id
        return payload

    def get_patient(self, patient_id: str) -> dict[str, Any] | None:
        patient = self._with_id(self._patient_ref(patient_id).get())
        if patient is None or patient.get("archived") is True:
            return None
        return patient

    def update_patient(self, patient_id: str, data: dict[str, Any]) -> dict[str, Any] | None:
        if self.get_patient(patient_id) is None:
            return None
        payload = {key: value for key, value in data.items() if value is not None}
        payload["updated_at"] = utcnow()
        self._patient_ref(patient_id).set(payload, merge=True)
        return self.get_patient(patient_id)

    def archive_patient(self, patient_id: str) -> dict[str, Any] | None:
        if self.get_patient(patient_id) is None:
            return None
        self._patient_ref(patient_id).set({"archived": True, "updated_at": utcnow()}, merge=True)
        return self._with_id(self._patient_ref(patient_id).get())

    def list_records(self, patient_id: str) -> list[dict[str, Any]]:
        records = []
        for snapshot in self._records(patient_id).stream():
            record = self._with_id(snapshot)
            if record:
                record["feedback"] = self.list_feedback(patient_id, record["id"])
                records.append(record)
        return sorted(records, key=lambda item: item.get("submitted_at") or datetime.min.replace(tzinfo=timezone.utc), reverse=True)

    def list_all_records(self) -> list[dict[str, Any]]:
        records = []
        patients = {patient["id"]: patient for patient in self.list_patients()}
        for patient_id, patient in patients.items():
            for record in self.list_records(patient_id):
                record["patient"] = patient
                records.append(record)
        return sorted(records, key=lambda item: item.get("submitted_at") or datetime.min.replace(tzinfo=timezone.utc), reverse=True)

    def list_pending_review_records(self) -> list[dict[str, Any]]:
        return [record for record in self.list_all_records() if record.get("status") in {"submitted", "under_review"}]

    def create_record(self, patient_id: str, record_data: dict[str, Any]) -> dict[str, Any]:
        if self.get_patient(patient_id) is None:
            raise ValueError("Patient not found")

        now = utcnow()
        payload = {
            "patient_id": str(patient_id),
            "submitted_at": now,
            "status": "submitted",
            "game_type": record_data.get("game_type", "target_hit"),
            "score": record_data["score"],
            "duration_sec": record_data["duration_sec"],
            "video_path": None,
            "summary": record_data.get("summary", {}),
        }
        ref = self._records(patient_id).document()
        ref.set(payload)

        self._batch_set_collection(ref.collection("emg_samples"), record_data.get("emg_samples", []))
        self._batch_set_collection(ref.collection("hand_samples"), record_data.get("hand_samples", []))
        self._batch_set_collection(ref.collection("game_events"), record_data.get("game_events", []))

        payload["id"] = ref.id
        payload["feedback"] = []
        return payload

    def get_record(self, patient_id: str, record_id: str) -> dict[str, Any] | None:
        record = self._with_id(self._record_ref(patient_id, record_id).get())
        if record is None:
            return None
        record["patient"] = self.get_patient(patient_id)
        record["feedback"] = self.list_feedback(patient_id, record_id)
        return record

    def get_record_detail(self, patient_id: str, record_id: str) -> dict[str, Any] | None:
        record = self.get_record(patient_id, record_id)
        if record is None:
            return None
        ref = self._record_ref(patient_id, record_id)
        record["emg_samples"] = [self._with_id(snapshot) for snapshot in ref.collection("emg_samples").order_by("timestamp_ms").stream()]
        record["hand_samples"] = [self._with_id(snapshot) for snapshot in ref.collection("hand_samples").order_by("timestamp_ms").stream()]
        record["game_events"] = [self._with_id(snapshot) for snapshot in ref.collection("game_events").order_by("timestamp_ms").stream()]
        return record

    def attach_video_path(self, patient_id: str, record_id: str, video_path: str) -> dict[str, Any] | None:
        if self.get_record(patient_id, record_id) is None:
            return None
        self._record_ref(patient_id, record_id).set({"video_path": video_path}, merge=True)
        return self.get_record(patient_id, record_id)

    def list_feedback(self, patient_id: str, record_id: str) -> list[dict[str, Any]]:
        feedback = []
        for snapshot in self._feedback(patient_id, record_id).stream():
            item = self._with_id(snapshot)
            if item:
                feedback.append(item)
        return sorted(feedback, key=lambda item: item.get("created_at") or datetime.min.replace(tzinfo=timezone.utc))

    def create_feedback(self, patient_id: str, record_id: str, feedback_data: dict[str, Any]) -> dict[str, Any]:
        if self.get_record(patient_id, record_id) is None:
            raise ValueError("Record not found")
        now = utcnow()
        payload = {
            "doctor_name": feedback_data["doctor_name"],
            "comment": feedback_data["comment"],
            "recommendation": feedback_data.get("recommendation"),
            "created_at": now,
            "updated_at": now,
        }
        ref = self._feedback(patient_id, record_id).document()
        ref.set(payload)
        self._record_ref(patient_id, record_id).set({"status": "feedback_sent"}, merge=True)
        payload["id"] = ref.id
        return payload

    def update_feedback(
        self,
        patient_id: str,
        record_id: str,
        feedback_id: str,
        feedback_data: dict[str, Any],
    ) -> dict[str, Any] | None:
        ref = self._feedback(patient_id, record_id).document(feedback_id)
        if not ref.get().exists:
            return None
        payload = {
            key: value
            for key, value in feedback_data.items()
            if key in {"doctor_name", "comment", "recommendation"} and value is not None
        }
        payload["updated_at"] = utcnow()
        ref.set(payload, merge=True)
        self._record_ref(patient_id, record_id).set({"status": "feedback_sent"}, merge=True)
        item = self._with_id(ref.get())
        return item
