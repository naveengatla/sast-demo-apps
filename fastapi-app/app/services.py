"""Service layer between routes and the database."""
from . import db


def report_by_name(name: str) -> list:
    # codeql: sast-pack/python/sqli-run-sql-helper (name comes from GET /items/report)
    return db.run_sql(f"SELECT * FROM items WHERE name = '{name}'")
