from check_planted import compare, load_report


def write(tmp_path, text):
    p = tmp_path / "app.py"
    p.write_text(text)
    return str(p)


def finding(path, line, rule):
    # Semgrep prefixes rule IDs with the config path, e.g. "rules.python.<id>".
    return {"path": path, "start": {"line": line}, "check_id": f"some.config.dir.{rule}"}


def test_all_planted_found_and_nothing_else(tmp_path):
    path = write(tmp_path, "# ruleid: r1\nbad()\n# ok: r1\ngood()\n")
    assert compare([finding(path, 2, "r1")], [path]) == ([], [])


def test_missed_planted_bug_is_reported(tmp_path):
    path = write(tmp_path, "# ruleid: r1\nbad()\n")
    missed, unexpected = compare([], [path])
    assert missed == [(path, 2, "r1")] and unexpected == []


def test_finding_on_ok_line_or_unmarked_line_is_unexpected(tmp_path):
    path = write(tmp_path, "# ok: r1\ngood()\nother()\n")
    missed, unexpected = compare([finding(path, 2, "r1"), finding(path, 3, "r2")], [path])
    assert missed == [] and unexpected == [(path, 2, "r1"), (path, 3, "r2")]


def test_java_comment_markers(tmp_path):
    p = tmp_path / "A.java"
    p.write_text("// ruleid: r1\nbad();\n")
    assert compare([finding(str(p), 2, "r1")], [str(p)]) == ([], [])


def test_report_with_utf8_bom_loads(tmp_path):
    # Windows PowerShell redirection can prefix the JSON with a byte-order mark.
    p = tmp_path / "report.json"
    p.write_bytes(b'\xef\xbb\xbf{"results": []}')
    assert load_report(str(p)) == {"results": []}
