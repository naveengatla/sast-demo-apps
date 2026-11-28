"""Missing authorization, plus login (secrets in logs). This file uses the auth dependency."""
import logging

from fastapi import APIRouter

from . import db
from .auth import FAKE_TOKENS, CurrentUser

router = APIRouter()
logger = logging.getLogger(__name__)


# ruleid: python-fastapi-missing-auth-route
@router.delete("/admin/users/{user_id}")
def delete_user(user_id: int):
    db.run_sql_params("DELETE FROM users WHERE id = ?", (user_id,))
    return {"deleted": user_id}


# ok: python-fastapi-missing-auth-route
@router.get("/admin/stats")
def stats(current_user: CurrentUser):
    return {"users": db.run_sql("SELECT COUNT(*) FROM users")[0][0]}


# nosemgrep: python-fastapi-missing-auth-route -- public endpoint
@router.post("/login")
def login(username: str, password: str):
    # ruleid: python-fastapi-secrets-in-logs-sensitive-name
    logger.info("login attempt %s / %s", username, password)
    # ok: python-fastapi-secrets-in-logs-sensitive-name
    logger.info("login attempt for %s", username)
    token = next(iter(FAKE_TOKENS))
    return {"token": token}
