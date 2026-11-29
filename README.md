# sast-demo-apps

> **Deliberately vulnerable code. Do not deploy.** These two small apps exist to exercise the
> [sast-rule-pack](https://github.com/naveengatla-org/sast-rule-pack) Semgrep rules and CodeQL queries.

Every planted bug sits next to a safe twin, so you can compare the vulnerable code with the fix.
Comments in the code mark what each scanner must find:

| Marker | Meaning |
|---|---|
| `# ruleid: <rule-id>` / `// ruleid: <rule-id>` | Semgrep **must** report the next line |
| `# ok: <rule-id>` / `// ok: <rule-id>` | Semgrep **must not** report the next line |
| `// codeql: <query-id>` | A cross-file bug only CodeQL can follow |
| `# nosemgrep: <rule-id> -- public endpoint` | An intentionally public route, suppressed |

## What's planted

| Class | FastAPI (`fastapi-app/`) | Spring Boot (`spring-app/`) |
|---|---|---|
| SQL injection (same file) | `GET /items/search` | `GET /users/by-email` |
| SQL injection (across files) | `GET /items/report` → `services.report_by_name()` → `db.run_sql()` | `GET /users/search` → `UserService` → `UserRepository.rawQuery()` |
| SSRF | `GET /misc/fetch` | `GET /fetch-direct`, and `GET /fetch` → `HttpHelper` (cross-file) |
| Insecure deserialization | `POST /misc/import` (pickle) | `POST /import` (`ObjectInputStream`) |
| Secrets in logs | `POST /login` logs the password | `POST /login` logs the password |
| Missing authorization | `DELETE /admin/users/{id}` | `DELETE /ops/users/{id}` |

Results with the pack:
- **Semgrep caught 10 of 10 same-file bugs**, with 0 unexpected findings.
- **CodeQL caught all 3 cross-file bugs**, which Semgrep can't follow. It also found the same-file
  Java SQLi and SSRF, with no false positives.

## On a pull request

[PR #1](https://github.com/naveengatla/sast-demo-apps/pull/1) adds two new features, each with a
security bug and no test markers. It is kept open on purpose. The scan reports both bugs inline on
the changed lines, with fix guidance:
- **Semgrep:** SSRF in a new FastAPI webhook route.
- **CodeQL:** SQL injection that crosses the Spring controller → service → repository layers.

![Inline Semgrep and CodeQL alerts on PR #1](docs/demo-pr.png)

Code scanning's checks fail because the PR adds new alerts. The scan jobs themselves pass:

![PR checks: 2 new alerts, scan jobs green](docs/demo-pr-checks.png)

## Run the apps

FastAPI (Python 3.12):

```powershell
python -m venv .venv; .venv\Scripts\pip install -r fastapi-app\requirements.txt
cd fastapi-app; ..\.venv\Scripts\python -m pytest -q tests      # smoke tests
..\.venv\Scripts\uvicorn app.main:app --reload                    # http://127.0.0.1:8000/docs
```

Use the header `X-Token: demo-token-FAKE` for authenticated routes.

Spring Boot (Java 17):

```powershell
cd spring-app; .\mvnw.cmd test            # smoke tests
.\mvnw.cmd spring-boot:run                # http://localhost:8080
```

Use HTTP Basic `demo` / `demo-FAKE` for `/admin/**`.

## Check the planted bugs locally

```powershell
$env:PYTHONUTF8 = "1"
semgrep scan --metrics=off --json --output report.json --config ..\sast-rule-pack\semgrep spring-app\src fastapi-app
.venv\Scripts\python scripts\check_planted.py report.json spring-app\src fastapi-app
# planted 10, caught 10, unexpected 0
```

`check_planted.py` does for a whole app what `semgrep --test` does for a rule fixture. Its own
tests: `cd scripts; ..\.venv\Scripts\python -m pytest -q`.

## CI

`.github/workflows/sast.yml` calls the reusable workflow from the rule pack:

```yaml
jobs:
  sast:
    uses: naveengatla-org/sast-rule-pack/.github/workflows/sast.yml@v1
```

Findings show up under **Security → Code scanning** and inline on pull requests.
