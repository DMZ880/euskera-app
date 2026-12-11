"""Runs one standard unittest discovery and writes an accountable JSON summary of THIS execution.

    python ci/run_python_checks.py --suite contenido_b09 --start contenido_b09 --output build/ci/python-contenido_b09.json
    python -W error::ResourceWarning ci/run_python_checks.py --suite gateway_b21 --start prototipo_b07n/gateway_b21 --output ...

Keeps the normal unittest output (verbosity 2) on stderr and propagates its result in the exit code
(0 only when unittest reports success with at least one test run). The summary records the run identity
from the environment the runner sees (GITHUB_RUN_ID/ATTEMPT, git HEAD), the start time and every case
with its status, so ci/verify_test_results.py can check it. It never writes a summary for a run that did
not happen: if discovery fails to import a module, unittest reports it as an error case.
"""
from __future__ import annotations

import argparse
import datetime as dt
import json
import os
import subprocess
import sys
import unittest
from pathlib import Path

SCHEMA = "euskera-python-summary/1"


class RecordingResult(unittest.TextTestResult):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, **kwargs)
        self.cases: list[dict] = []

    def _record(self, test, status, detail=None):
        entry = {"id": test.id(), "status": status}
        if detail:
            entry["detail"] = detail[:2000]
        self.cases.append(entry)

    def addSuccess(self, test):
        super().addSuccess(test); self._record(test, "passed")

    def addFailure(self, test, err):
        super().addFailure(test, err); self._record(test, "failed", self._exc_info_to_string(err, test))

    def addError(self, test, err):
        super().addError(test, err); self._record(test, "error", self._exc_info_to_string(err, test))

    def addSkip(self, test, reason):
        super().addSkip(test, reason); self._record(test, "skipped", reason)

    def addExpectedFailure(self, test, err):
        super().addExpectedFailure(test, err); self._record(test, "expected_failure")

    def addUnexpectedSuccess(self, test):
        super().addUnexpectedSuccess(test); self._record(test, "unexpected_success")

    def addSubTest(self, test, subtest, err):
        super().addSubTest(test, subtest, err)
        if err is not None:
            failed = issubclass(err[0], test.failureException)
            self._record(subtest, "failed" if failed else "error", self._exc_info_to_string(err, test))


def git_head(cwd: Path) -> str | None:
    try:
        out = subprocess.run(["git", "rev-parse", "HEAD"], cwd=cwd, capture_output=True, text=True, check=True, timeout=30)
        return out.stdout.strip()
    except (OSError, subprocess.SubprocessError):
        return None


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--suite", required=True, help="Suite name declared in ci/required_checks.json")
    parser.add_argument("--start", required=True, type=Path, help="Discovery start directory")
    parser.add_argument("--pattern", default="test*.py")
    parser.add_argument("--output", required=True, type=Path)
    args = parser.parse_args(argv)

    started = dt.datetime.now(dt.timezone.utc)
    start = args.start.resolve()
    loader = unittest.TestLoader()
    suite = loader.discover(str(start), pattern=args.pattern, top_level_dir=str(start))
    runner = unittest.TextTestRunner(stream=sys.stderr, verbosity=2, resultclass=RecordingResult)
    result: RecordingResult = runner.run(suite)
    finished = dt.datetime.now(dt.timezone.utc)

    # Import errors during discovery show up as _FailedTest cases, already recorded as errors.
    summary = {
        "schema": SCHEMA,
        "suite": args.suite,
        "start_dir": args.start.as_posix(),
        "run_id": os.environ.get("GITHUB_RUN_ID"),
        "run_attempt": os.environ.get("GITHUB_RUN_ATTEMPT"),
        "tested_commit": git_head(start),
        "python": sys.version.split()[0],
        "warnings_filters": [str(w) for w in sys.warnoptions],
        "started_at": started.isoformat(),
        "finished_at": finished.isoformat(),
        "tests_run": result.testsRun,
        "failures": len(result.failures),
        "errors": len(result.errors),
        "skipped": len(result.skipped),
        "expected_failures": len(result.expectedFailures),
        "unexpected_successes": len(result.unexpectedSuccesses),
        "was_successful": result.wasSuccessful(),
        "cases": result.cases,
    }
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(summary, ensure_ascii=False, indent=1), encoding="utf-8")
    print(f"PYTHON_SUMMARY {args.suite}: run={result.testsRun} failures={len(result.failures)} errors={len(result.errors)} "
          f"skipped={len(result.skipped)} -> {args.output}", file=sys.stderr)
    return 0 if result.wasSuccessful() and result.testsRun > 0 else 1


if __name__ == "__main__":
    sys.exit(main())
