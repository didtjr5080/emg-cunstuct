from pathlib import Path

from fastapi import FastAPI, Request
from fastapi.responses import JSONResponse, PlainTextResponse
from fastapi.staticfiles import StaticFiles
from fastapi.templating import Jinja2Templates
from google.api_core.exceptions import GoogleAPIError

from backend.app.api.routes import router as api_router
from backend.app.core.firebase import get_media_root, print_firebase_startup_message


PROJECT_ROOT = Path(__file__).resolve().parents[2]
DASHBOARD_DIR = PROJECT_ROOT / "dashboard"

app = FastAPI(
    title="emg-rehab-target-game",
    description="Asynchronous EMG rehab feedback backend. REST upload and doctor review MVP.",
    version="0.1.0",
)

app.state.templates = Jinja2Templates(directory=str(DASHBOARD_DIR / "templates"))
app.mount("/static", StaticFiles(directory=str(DASHBOARD_DIR / "static")), name="static")
app.mount("/media", StaticFiles(directory=str(get_media_root())), name="media")

app.include_router(api_router)


@app.on_event("startup")
def on_startup() -> None:
    print_firebase_startup_message()


@app.exception_handler(GoogleAPIError)
async def google_api_exception_handler(request: Request, exc: GoogleAPIError):
    detail = f"Firestore request failed: {exc}"
    if "text/html" in request.headers.get("accept", ""):
        return PlainTextResponse(detail, status_code=503)
    return JSONResponse({"detail": detail}, status_code=503)
