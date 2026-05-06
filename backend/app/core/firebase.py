import os
from pathlib import Path
from typing import Any

from dotenv import load_dotenv


PROJECT_ROOT = Path(__file__).resolve().parents[3]
load_dotenv(PROJECT_ROOT / ".env")


class FirebaseConfigurationError(RuntimeError):
    pass


def _resolve_project_path(raw_path: str) -> Path:
    path = Path(raw_path).expanduser()
    if not path.is_absolute():
        path = PROJECT_ROOT / path
    return path.resolve()


def get_media_root() -> Path:
    raw_path = os.getenv("MEDIA_ROOT", "./media")
    path = _resolve_project_path(raw_path)
    path.mkdir(parents=True, exist_ok=True)
    return path


def get_firestore_client() -> Any:
    service_account = os.getenv("FIREBASE_SERVICE_ACCOUNT")
    project_id = os.getenv("FIREBASE_PROJECT_ID")

    if not service_account:
        raise FirebaseConfigurationError(
            "FIREBASE_SERVICE_ACCOUNT is not set. Add it to .env, for example "
            "FIREBASE_SERVICE_ACCOUNT=./secrets/firebase-service-account.json"
        )

    service_account_path = _resolve_project_path(service_account)
    if not service_account_path.exists():
        raise FirebaseConfigurationError(
            f"Firebase service account file not found: {service_account_path}. "
            "Download it from Firebase Console and save it under secrets/."
        )

    try:
        import firebase_admin
        from firebase_admin import credentials, firestore
    except ImportError as exc:
        raise FirebaseConfigurationError(
            "firebase-admin is not installed. Run pip install -r requirements.txt."
        ) from exc

    try:
        firebase_admin.get_app()
    except ValueError:
        options = {"projectId": project_id} if project_id else None
        cred = credentials.Certificate(str(service_account_path))
        firebase_admin.initialize_app(cred, options)

    return firestore.client()


def print_firebase_startup_message() -> None:
    service_account = os.getenv("FIREBASE_SERVICE_ACCOUNT")
    if not service_account:
        print(
            "[Firebase] FIREBASE_SERVICE_ACCOUNT is not set. "
            "Firestore endpoints will return a configuration error until .env is configured."
        )
        return

    service_account_path = _resolve_project_path(service_account)
    if not service_account_path.exists():
        print(
            f"[Firebase] Service account file not found: {service_account_path}. "
            "Download a Firebase service account JSON and update .env."
        )
