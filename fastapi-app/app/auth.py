"""Demo authentication: a fake token map. Never use hard-coded tokens in real apps."""
from typing import Annotated

from fastapi import Depends, Header, HTTPException

FAKE_TOKENS = {"demo-token-FAKE": {"username": "demo", "role": "admin"}}


def get_current_user(x_token: Annotated[str | None, Header()] = None) -> dict:
    user = FAKE_TOKENS.get(x_token or "")
    if user is None:
        raise HTTPException(status_code=401, detail="missing or invalid X-Token")
    return user


CurrentUser = Annotated[dict, Depends(get_current_user)]
