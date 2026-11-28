from fastapi.testclient import TestClient

from app.main import app

client = TestClient(app)


def test_health_is_public():
    assert client.get("/health").status_code == 200


def test_admin_stats_requires_token():
    assert client.get("/admin/stats").status_code == 401


def test_admin_stats_with_token():
    r = client.get("/admin/stats", headers={"X-Token": "demo-token-FAKE"})
    assert r.status_code == 200
