"""Tiny in-memory SQLite database plus the project's raw-SQL helpers."""
import sqlite3

conn = sqlite3.connect(":memory:", check_same_thread=False)
conn.executescript(
    """
    CREATE TABLE items (id INTEGER PRIMARY KEY, name TEXT);
    CREATE TABLE users (id INTEGER PRIMARY KEY, username TEXT);
    INSERT INTO items (name) VALUES ('apple'), ('pear');
    INSERT INTO users (username) VALUES ('demo'), ('alice');
    """
)


def run_sql(sql: str) -> list:
    """Runs a raw SQL string. Callers must never build `sql` from user input."""
    return conn.execute(sql).fetchall()


def run_sql_params(sql: str, params: tuple) -> list:
    """Runs a parameterized query: the safe way."""
    return conn.execute(sql, params).fetchall()
