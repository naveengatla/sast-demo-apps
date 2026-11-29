"""Deliberately vulnerable demo app for the SAST rule pack. Do not deploy."""
from fastapi import FastAPI

from . import routes_admin, routes_items, routes_misc, routes_webhooks

app = FastAPI(title="sast-demo fastapi-app")
app.include_router(routes_items.router)
app.include_router(routes_misc.router)
app.include_router(routes_admin.router)
app.include_router(routes_webhooks.router)


@app.get("/health")
def health():
    return {"ok": True}
