# Architecture

## Goal

Android submits completed rehabilitation game records to the Python backend. The backend writes structured data to Firebase Cloud Firestore. Doctors use the web dashboard to review patients, submitted records, videos, summaries, and feedback.

This is not a real-time monitoring system. There is no WebSocket or WebRTC flow.

## Components

- Android app: records EMG samples, hand samples, game events, summary, and optional video.
- FastAPI backend: exposes REST APIs, validates request data, saves videos locally, and writes Firestore documents.
- FirestoreRepository: isolates all Firestore reads and writes from route handlers.
- Doctor dashboard: reads Firestore-backed patient, 수행 기록, and 피드백 data through the backend.
- Local media directory: stores MP4 files under `media/`; this can later be replaced with Firebase Storage without changing Firestore document structure.

## Firebase Initialization

`backend/app/core/firebase.py` loads `.env`, checks `FIREBASE_SERVICE_ACCOUNT`, initializes `firebase-admin`, and returns `firestore.client()`.

Required `.env`:

```env
FIREBASE_SERVICE_ACCOUNT=./secrets/firebase-service-account.json
FIREBASE_PROJECT_ID=your-project-id
MEDIA_ROOT=./media
```

If the service account path is missing, startup prints an instruction message and Firestore endpoints return a clear `503` configuration error.

## Firestore Structure

```text
patients/{patient_id}
{
  "name": string,
  "memo": string,
  "created_at": timestamp,
  "updated_at": timestamp,
  "archived": boolean
}

patients/{patient_id}/records/{record_id}
{
  "patient_id": string,
  "submitted_at": timestamp,
  "status": "submitted" | "under_review" | "reviewed" | "feedback_sent",
  "game_type": "target_hit",
  "score": number,
  "duration_sec": number,
  "video_path": string | null,
  "summary": {
    "avg_emg": number,
    "max_emg": number,
    "hit_count": number,
    "miss_count": number,
    "hit_rate": number,
    "avg_reaction_time_ms": number
  }
}

patients/{patient_id}/records/{record_id}/emg_samples/{sample_id}
{
  "timestamp_ms": number,
  "value": number,
  "normalized_value": number | null
}

patients/{patient_id}/records/{record_id}/hand_samples/{sample_id}
{
  "timestamp_ms": number,
  "x": number,
  "y": number,
  "confidence": number | null
}

patients/{patient_id}/records/{record_id}/game_events/{event_id}
{
  "timestamp_ms": number,
  "event_type": "target_spawn" | "hit" | "miss" | "emg_click" | "game_start" | "game_end",
  "payload": object
}

patients/{patient_id}/records/{record_id}/feedback/{feedback_id}
{
  "doctor_name": string,
  "comment": string,
  "recommendation": string,
  "created_at": timestamp,
  "updated_at": timestamp
}
```

## Bulk Writes

`emg_samples`, `hand_samples`, and `game_events` may be large. `FirestoreRepository` stores them with Firestore batch writes split into 400-document chunks.

## Video Storage

Videos are not stored in Firestore. Uploaded MP4 files are stored locally:

```text
media/patients/{patient_id}/records/{record_id}/session.mp4
```

The record document stores only the `video_path` string.
