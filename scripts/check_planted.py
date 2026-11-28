"""Checks a Semgrep JSON report against the `ruleid:` / `ok:` markers in the demo apps.

A `# ruleid: <id>` (or `// ruleid: <id>`) comment means the next line MUST be reported by
that rule; `ok:` means it must NOT. Any finding on an unmarked line is also unexpected.
This is what `semgrep --test` does for rule fixtures, applied to a whole app.

Usage: semgrep scan --json --output report.json --config <rules> <src>
       python check_planted.py report.json <src-dir> [<src-dir> ...]
"""
import json
import os
import re
import sys

MARKER = re.compile(r"^\s*(?:#|//)\s*(ruleid|ok):\s*([\w-]+)")


def read_markers(paths):
    """Returns ({(path, line, rule)} that must be reported, set that must not)."""
    must, must_not = set(), set()
    for path in paths:
        with open(path, encoding="utf-8") as f:
            for number, text in enumerate(f, start=1):
                m = MARKER.match(text)
                if m:
                    (must if m.group(1) == "ruleid" else must_not).add(
                        (os.path.normpath(path), number + 1, m.group(2))
                    )
    return must, must_not


def compare(results, paths):
    """Returns (missed, unexpected), each a sorted list of (path, line, rule)."""
    must, _ = read_markers(paths)
    actual = {
        (os.path.normpath(r["path"]), r["start"]["line"], r["check_id"].rsplit(".", 1)[-1])
        for r in results
    }
    return sorted(must - actual), sorted(actual - must)


def load_report(path):
    # utf-8-sig also accepts the byte-order mark Windows PowerShell may add.
    with open(path, encoding="utf-8-sig") as f:
        return json.load(f)


def source_files(dirs):
    for d in dirs:
        for root, _, files in os.walk(d):
            for name in files:
                if name.endswith((".py", ".java")):
                    yield os.path.join(root, name)


if __name__ == "__main__":
    report = load_report(sys.argv[1])
    missed, unexpected = compare(report["results"], list(source_files(sys.argv[2:])))
    for item in missed:
        print("MISSED     %s:%d %s" % item)
    for item in unexpected:
        print("UNEXPECTED %s:%d %s" % item)
    planted = len(read_markers(list(source_files(sys.argv[2:])))[0])
    print(f"planted {planted}, caught {planted - len(missed)}, unexpected {len(unexpected)}")
    sys.exit(1 if missed or unexpected else 0)
