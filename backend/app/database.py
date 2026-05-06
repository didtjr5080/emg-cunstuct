from collections.abc import Generator
from pathlib import Path

from sqlalchemy import create_engine, text
from sqlalchemy.orm import DeclarativeBase, Session, sessionmaker


PROJECT_ROOT = Path(__file__).resolve().parents[2]
DATA_DIR = PROJECT_ROOT / "data"
DATA_DIR.mkdir(exist_ok=True)
UPLOAD_DIR = DATA_DIR / "uploads"
UPLOAD_DIR.mkdir(exist_ok=True)

DATABASE_URL = f"sqlite:///{DATA_DIR / 'emg_rehab.db'}"

engine = create_engine(
    DATABASE_URL,
    connect_args={"check_same_thread": False},
)
SessionLocal = sessionmaker(bind=engine, autocommit=False, autoflush=False)


class Base(DeclarativeBase):
    pass


def get_db() -> Generator[Session, None, None]:
    db = SessionLocal()
    try:
        yield db
    finally:
        db.close()


def init_db() -> None:
    from backend.app.models import entities  # noqa: F401

    Base.metadata.create_all(bind=engine)
    _apply_lightweight_migrations()


def _apply_lightweight_migrations() -> None:
    """Keep the local SQLite MVP database usable after small model changes."""
    with engine.begin() as conn:
        session_columns = {row[1] for row in conn.execute(text("PRAGMA table_info(sessions)"))}
        if "played_at" not in session_columns:
            conn.execute(text("ALTER TABLE sessions ADD COLUMN played_at DATETIME"))
        if "submitted_at" not in session_columns:
            conn.execute(text("ALTER TABLE sessions ADD COLUMN submitted_at DATETIME"))
        if "video_path" not in session_columns:
            conn.execute(text("ALTER TABLE sessions ADD COLUMN video_path VARCHAR(500)"))
        if "notes" not in session_columns:
            conn.execute(text("ALTER TABLE sessions ADD COLUMN notes TEXT"))
        conn.execute(text("UPDATE sessions SET status = 'submitted' WHERE status IN ('active', 'ended')"))

        patient_columns = {row[1] for row in conn.execute(text("PRAGMA table_info(patients)"))}
        if "memo" not in patient_columns:
            conn.execute(text("ALTER TABLE patients ADD COLUMN memo TEXT"))
        if "is_archived" not in patient_columns:
            conn.execute(text("ALTER TABLE patients ADD COLUMN is_archived INTEGER DEFAULT 0 NOT NULL"))
        if "archived_at" not in patient_columns:
            conn.execute(text("ALTER TABLE patients ADD COLUMN archived_at DATETIME"))
