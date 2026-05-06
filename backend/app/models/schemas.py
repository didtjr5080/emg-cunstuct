from datetime import datetime
from typing import Any, Literal

from pydantic import BaseModel, ConfigDict, Field


RecordStatus = Literal["submitted", "under_review", "reviewed", "feedback_sent"]
GameType = Literal["target_hit"]
GameEventType = Literal["target_spawn", "hit", "miss", "emg_click", "game_start", "game_end"]


class PatientCreate(BaseModel):
    name: str
    memo: str | None = None


class PatientUpdate(BaseModel):
    name: str | None = None
    memo: str | None = None


class PatientRead(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: str
    name: str
    memo: str | None = None
    created_at: datetime | None = None
    updated_at: datetime | None = None
    archived: bool = False


class RecordSummary(BaseModel):
    avg_emg: float | None = None
    max_emg: float | None = None
    hit_count: int = 0
    miss_count: int = 0
    hit_rate: float | None = None
    avg_reaction_time_ms: float | None = None


class EmgSampleIn(BaseModel):
    timestamp_ms: int | float
    value: float
    normalized_value: float | None = None


class HandSampleIn(BaseModel):
    timestamp_ms: int | float
    x: float
    y: float
    confidence: float | None = None


class GameEventIn(BaseModel):
    timestamp_ms: int | float
    event_type: GameEventType
    payload: dict[str, Any] = Field(default_factory=dict)


class RecordCreate(BaseModel):
    game_type: GameType = "target_hit"
    score: float
    duration_sec: float
    summary: RecordSummary
    emg_samples: list[EmgSampleIn] = Field(default_factory=list)
    hand_samples: list[HandSampleIn] = Field(default_factory=list)
    game_events: list[GameEventIn] = Field(default_factory=list)


class RecordCreateResponse(BaseModel):
    record_id: str
    status: RecordStatus


class FeedbackCreate(BaseModel):
    doctor_name: str
    comment: str
    recommendation: str | None = None


class FeedbackRead(FeedbackCreate):
    model_config = ConfigDict(from_attributes=True)

    id: str
    created_at: datetime | None = None
    updated_at: datetime | None = None


class RehabRecordRead(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: str
    patient_id: str
    submitted_at: datetime | None = None
    status: RecordStatus
    game_type: GameType
    score: float
    duration_sec: float
    video_path: str | None = None
    summary: RecordSummary
    feedback: list[FeedbackRead] = Field(default_factory=list)


class RehabRecordDetail(RehabRecordRead):
    patient: PatientRead | None = None
    emg_samples: list[EmgSampleIn] = Field(default_factory=list)
    hand_samples: list[HandSampleIn] = Field(default_factory=list)
    game_events: list[GameEventIn] = Field(default_factory=list)


EmgIn = EmgSampleIn
HandIn = HandSampleIn
SessionSummaryRead = RecordSummary
SessionRead = RehabRecordRead
SessionDetail = RehabRecordDetail
