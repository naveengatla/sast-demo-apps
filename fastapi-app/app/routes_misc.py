"""SSRF and insecure deserialization."""
import json
import pickle

import requests
from fastapi import APIRouter, HTTPException, Request

router = APIRouter(prefix="/misc")
ALLOWED_URLS = {"https://api.github.com/zen"}


@router.get("/fetch")
def fetch(url: str):
    # ruleid: python-fastapi-ssrf-taint
    return {"body": requests.get(url, timeout=5).text}


@router.get("/fetch-safe")
def fetch_safe(url: str):
    if url not in ALLOWED_URLS:
        raise HTTPException(status_code=400, detail="URL not allowed")
    # ok: python-fastapi-ssrf-taint
    return {"body": requests.get(url, timeout=5).text}


@router.post("/import")
async def import_data(request: Request):
    # ruleid: python-fastapi-deser-untrusted
    return {"loaded": str(pickle.loads(await request.body()))}


@router.post("/import-safe")
async def import_data_safe(request: Request):
    # ok: python-fastapi-deser-untrusted
    return {"loaded": json.loads(await request.body())}
