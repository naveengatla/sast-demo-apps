"""Webhook settings: lets a user check that their callback URL is reachable."""
import requests
from fastapi import APIRouter
from pydantic import BaseModel

router = APIRouter(prefix="/webhooks")


class WebhookTest(BaseModel):
    callback_url: str


@router.post("/test")
def test_webhook(payload: WebhookTest):
    url = payload.callback_url
    resp = requests.post(url, json={"event": "ping"}, timeout=5)
    return {"status": resp.status_code}
