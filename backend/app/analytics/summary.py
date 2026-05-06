from sqlalchemy import func, select
from sqlalchemy.orm import Session

from backend.app.models.entities import EmgSample, GameEvent, RehabSession
from backend.app.repositories.session_repository import upsert_summary


def generate_session_summary(db: Session, session: RehabSession):
    duration = 0.0
    if session.ended_at is not None:
        duration = max((session.ended_at - session.started_at).total_seconds(), 0.0)

    emg_stats = db.execute(
        select(
            func.avg(EmgSample.value),
            func.min(EmgSample.value),
            func.max(EmgSample.value),
        ).where(EmgSample.session_id == session.id)
    ).one()

    counts = {"hit": 0, "miss": 0, "click": 0, "spawn": 0}
    event_rows = db.execute(
        select(GameEvent.event_type, func.count(GameEvent.id))
        .where(GameEvent.session_id == session.id)
        .group_by(GameEvent.event_type)
    ).all()
    for event_type, count in event_rows:
        if event_type in counts:
            counts[event_type] = count

    values = {
        "duration_seconds": duration,
        "emg_avg": emg_stats[0],
        "emg_min": emg_stats[1],
        "emg_max": emg_stats[2],
        "hit_count": counts["hit"],
        "miss_count": counts["miss"],
        "click_count": counts["click"],
        "spawn_count": counts["spawn"],
        "total_events": sum(counts.values()),
    }
    return upsert_summary(db, session.id, values)
