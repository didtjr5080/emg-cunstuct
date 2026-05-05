# emg-rehab-target-game

REST 기반 재활 게임 수행 기록 제출 및 의사 피드백 백엔드입니다.

이 시스템은 실시간 모니터링 시스템이 아닙니다. WebSocket/WebRTC를 사용하지 않고 Android 앱이 수행 기록을 비동기로 제출하면 Python 백엔드가 Firestore에 저장하고 의사 웹 대시보드가 조회합니다.

## Setup

```powershell
cd "D:\Develop\emg construct"
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
```

Firebase Console에서 서비스 계정 JSON을 다운로드한 뒤 `secrets/firebase-service-account.json`에 저장합니다.

`.env`:

```env
FIREBASE_SERVICE_ACCOUNT=./secrets/firebase-service-account.json
FIREBASE_PROJECT_ID=your-project-id
MEDIA_ROOT=./media
```

서비스 계정 JSON, `.env`, `media/`는 Git에 커밋하지 않습니다.

## Run

```powershell
cd "D:\Develop\emg construct"
.\.venv\Scripts\python.exe -m uvicorn backend.app.main:app --reload --host 0.0.0.0 --port 8000
```

- Dashboard: `http://localhost:8000/`
- API docs: `http://localhost:8000/docs`

서버 시작 시 서비스 계정 경로가 없으면 콘솔에 안내 메시지가 출력됩니다. Firestore 설정이 잘못된 상태에서 API를 호출하면 `503`과 명확한 설정 오류 메시지를 반환합니다.

## Seed

```powershell
cd "D:\Develop\emg construct"
.\.venv\Scripts\python.exe scripts\seed_firestore.py
```

## Android Submit Example

`POST /patients/{patient_id}/records`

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

## Video

MP4 영상은 Firestore에 저장하지 않습니다.

`POST /patients/{patient_id}/records/{record_id}/video`로 업로드하면 서버 로컬 파일 시스템의 `media/patients/{patient_id}/records/{record_id}/session.mp4`에 저장하고, Firestore record 문서의 `video_path`만 업데이트합니다.

## API

Patient:

- `GET /patients`
- `POST /patients`
- `GET /patients/{patient_id}`
- `PUT /patients/{patient_id}`
- `PATCH /patients/{patient_id}/archive`

Records:

- `GET /patients/{patient_id}/records`
- `POST /patients/{patient_id}/records`
- `GET /patients/{patient_id}/records/{record_id}`
- `POST /patients/{patient_id}/records/{record_id}/video`

Feedback:

- `GET /patients/{patient_id}/records/{record_id}/feedback`
- `POST /patients/{patient_id}/records/{record_id}/feedback`
- `PUT /patients/{patient_id}/records/{record_id}/feedback/{feedback_id}`

## Firestore Collections

```text
patients/{patient_id}
patients/{patient_id}/records/{record_id}
patients/{patient_id}/records/{record_id}/emg_samples/{sample_id}
patients/{patient_id}/records/{record_id}/hand_samples/{sample_id}
patients/{patient_id}/records/{record_id}/game_events/{event_id}
patients/{patient_id}/records/{record_id}/feedback/{feedback_id}
```
# emg-cunstuct
