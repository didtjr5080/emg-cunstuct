# API

All primary APIs are REST endpoints. The system stores structured data in Firebase Cloud Firestore and stores uploaded MP4 files under the server local `media/` directory.

## Patients

### `GET /patients`

Returns active patients.

### `POST /patients`

```json
{
  "name": "Kim Patient",
  "memo": "Right hand rehab"
}
```

### `GET /patients/{patient_id}`

Returns one active patient.

### `PUT /patients/{patient_id}`

Updates `name` and/or `memo`.

### `PATCH /patients/{patient_id}/archive`

Sets `archived=true`. Existing records are kept.

## Records

### `GET /patients/{patient_id}/records`

Returns submitted records for a patient.

### `POST /patients/{patient_id}/records`

Android submits completed game data as JSON.

```json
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
    "avg_reaction_time_ms": 520
  },
  "emg_samples": [
    {"timestamp_ms": 0, "value": 320, "normalized_value": 0.31}
  ],
  "hand_samples": [
    {"timestamp_ms": 0, "x": 0.52, "y": 0.33, "confidence": 0.91}
  ],
  "game_events": [
    {"timestamp_ms": 1200, "event_type": "target_spawn", "payload": {"target_id": "t1", "x": 0.6, "y": 0.4}},
    {"timestamp_ms": 1800, "event_type": "hit", "payload": {"target_id": "t1", "reaction_time_ms": 600}}
  ]
}
```

Response:

```json
{
  "record_id": "abc123",
  "status": "submitted"
}
```

### `GET /patients/{patient_id}/records/{record_id}`

Returns the record, summary, feedback, samples, events, and `video_path`.

### `POST /patients/{patient_id}/records/{record_id}/video`

Uploads an MP4 file as multipart field `video`.

The server stores it at:

```text
media/patients/{patient_id}/records/{record_id}/session.mp4
```

Firestore stores only:

```json
{
  "video_path": "/media/patients/{patient_id}/records/{record_id}/session.mp4"
}
```

## Feedback

### `GET /patients/{patient_id}/records/{record_id}/feedback`

Returns feedback documents for a record.

### `POST /patients/{patient_id}/records/{record_id}/feedback`

```json
{
  "doctor_name": "Dr. Lee",
  "comment": "Hit rate improved.",
  "recommendation": "Repeat twice per day."
}
```

Creating feedback updates the record status to `feedback_sent`.

### `PUT /patients/{patient_id}/records/{record_id}/feedback/{feedback_id}`

Updates feedback fields and refreshes `updated_at`.

## Status Values

- `submitted`
- `under_review`
- `reviewed`
- `feedback_sent`

No WebSocket/WebRTC endpoints are used.
