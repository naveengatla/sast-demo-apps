"""SQL injection: same-file (Semgrep) and across modules via services → db.run_sql (CodeQL)."""
from fastapi import APIRouter

from . import db, services

router = APIRouter(prefix="/items")


@router.get("/search")
def search(q: str):
    cursor = db.conn.cursor()
    # ruleid: python-fastapi-sqli-taint
    return cursor.execute(f"SELECT * FROM items WHERE name = '{q}'").fetchall()


@router.get("/search-safe")
def search_safe(q: str):
    cursor = db.conn.cursor()
    # ok: python-fastapi-sqli-taint
    return cursor.execute("SELECT * FROM items WHERE name = ?", (q,)).fetchall()


@router.get("/report")
async def report(name: str):
    # Cross-module SQLi: the string is built in services.py (CodeQL finds it, Semgrep CE can't).
    return services.report_by_name(name)


@router.get("/report-safe")
async def report_safe(name: str):
    # ok: python-fastapi-sqli-taint
    return db.run_sql_params("SELECT * FROM items WHERE name = ?", (name,))
