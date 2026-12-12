"""Tests of the CI results gate (ci/verify_test_results.py) and the Python runner (ci/run_python_checks.py).

Fixtures are tiny JUnit XML / summaries written to temporary folders; nothing here reads real results.
Run: python -m unittest discover -s ci -v
"""
from __future__ import annotations

import contextlib
import datetime as dt
import io
import json
import os
import subprocess
import sys
import tempfile
import textwrap
import unittest
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import verify_test_results as vtr  # noqa: E402

NOW = dt.datetime.now(dt.timezone.utc).replace(microsecond=0)
START = NOW - dt.timedelta(minutes=5)

MANIFEST = {
    "schema": "euskera-required-checks/1",
    "jobs": {
        "job": {"jvm_suites": ["eu.A", "eu.B"], "python_suites": ["py"]},
        "jvm-only": {"jvm_suites": ["eu.A", "eu.B"]},
    },
    "jvm_suites": {"eu.A": {"covers": "a", "min_tests": 2, "required_cases": ["a1"]}, "eu.B": {"covers": "b", "min_tests": 1}},
    "python_suites": {"py": {"covers": "p", "min_tests": 2}},
    "allowed_skips": [],
}


def junit(name: str, cases: dict[str, str], stamp: dt.datetime = NOW, declared: dict | None = None) -> str:
    body = []
    for case, status in cases.items():
        inner = {"passed": "", "failed": "<failure message='x'>boom</failure>", "error": "<error message='y'>crash</error>",
                 "skipped": "<skipped/>"}[status]
        body.append(f'<testcase name="{case}" classname="{name}" time="0.01">{inner}</testcase>')
    counts = declared or {"tests": len(cases), "failures": list(cases.values()).count("failed"),
                          "errors": list(cases.values()).count("error"), "skipped": list(cases.values()).count("skipped")}
    stamp_attr = f' timestamp="{stamp.strftime("%Y-%m-%dT%H:%M:%S.000Z")}"' if stamp else ""
    return (f'<?xml version="1.0" encoding="UTF-8"?>\n<testsuite name="{name}" tests="{counts["tests"]}" skipped="{counts["skipped"]}" '
            f'failures="{counts["failures"]}" errors="{counts["errors"]}"{stamp_attr} hostname="h" time="0.1">'
            + "".join(body) + "</testsuite>\n")


def py_summary(cases: dict[str, str], started: dt.datetime = NOW, commit: str | None = "abc", suite: str = "py") -> dict:
    statuses = list(cases.values())
    return {"schema": "euskera-python-summary/1", "suite": suite, "tested_commit": commit, "started_at": started.isoformat(),
            "tests_run": len(cases), "failures": statuses.count("failed"), "errors": statuses.count("error"),
            "skipped": statuses.count("skipped"), "unexpected_successes": 0,
            "cases": [{"id": k, "status": v} for k, v in cases.items()]}


class Fixture:
    def __init__(self, root: Path):
        self.root = root
        self.junit = root / "junit"; self.junit.mkdir()
        self.manifest = root / "manifest.json"
        self.write_manifest(MANIFEST)
        self.py = root / "py.json"

    def write_manifest(self, data: dict):
        self.manifest.write_text(json.dumps(data), encoding="utf-8")

    def add_junit(self, name: str, cases: dict[str, str], **kw):
        (self.junit / f"TEST-{name}.xml").write_text(junit(name, cases, **kw), encoding="utf-8")

    def add_py(self, cases: dict[str, str], **kw):
        self.py.write_text(json.dumps(py_summary(cases, **kw)), encoding="utf-8")

    def valid(self):
        self.add_junit("eu.A", {"a1": "passed", "a2": "passed"})
        self.add_junit("eu.B", {"b1": "passed"})
        self.add_py({"t.T.one": "passed", "t.T.two": "passed"})

    def run(self, job: str = "job", junit_root: Path | None | bool = True, py: bool = True) -> tuple[int, dict]:
        out = self.root / "summary.json"
        argv = ["--manifest", str(self.manifest), "--job", job, "--not-before", START.isoformat(),
                "--tested-commit", "abc", "--run-id", "test", "--output", str(out)]
        if junit_root is True:
            argv += ["--junit-root", str(self.junit)]
        elif junit_root:
            argv += ["--junit-root", str(junit_root)]
        if py:
            argv += ["--python-summary", str(self.py)]
        with contextlib.redirect_stdout(io.StringIO()):
            code = vtr.main(argv)
        return code, json.loads(out.read_text(encoding="utf-8"))


class VerifierTests(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.f = Fixture(Path(self._tmp.name))

    def tearDown(self):
        self._tmp.cleanup()

    def assertFailsWith(self, result, code_prefix, expected_exit=1):
        code, summary = result
        self.assertEqual(expected_exit, code, summary)
        self.assertEqual("FAIL", summary["status"])
        self.assertTrue(any(p.startswith(code_prefix) for p in summary["problems"]), summary["problems"])

    def test_ci_cannot_drop_a_registered_suite_from_its_job(self):
        self.f.valid()
        for group in ("jvm_suites", "python_suites"):
            with self.subTest(group=group):
                job = dict(MANIFEST["jobs"]["job"])
                job[group] = job[group][:-1]
                self.f.write_manifest({**MANIFEST, "jobs": {"euskera-ci": job}})
                self.assertFailsWith(self.f.run("euskera-ci"), "INVALID_INPUT", expected_exit=2)

    def test_missing_python_commit_is_rejected_when_sha_is_required(self):
        self.f.valid()
        self.f.add_py({"t.T.one": "passed", "t.T.two": "passed"}, commit=None)
        self.assertFailsWith(self.f.run(), "STALE_OR_FOREIGN")

    def test_valid_fresh_results_pass(self):
        self.f.valid()
        code, summary = self.f.run()
        self.assertEqual(0, code, summary["problems"])
        self.assertEqual({"tests": 5, "failures": 0, "errors": 0, "skipped": 0}, summary["totals"])

    def test_missing_report_folder_fails(self):
        self.f.add_py({"t.T.one": "passed", "t.T.two": "passed"})
        self.assertFailsWith(self.f.run(junit_root=self.f.root / "nowhere"), "RESULTS_MISSING")

    def test_no_xml_in_folder_fails(self):
        self.f.add_py({"t.T.one": "passed", "t.T.two": "passed"})
        self.assertFailsWith(self.f.run(), "RESULTS_MISSING")

    def test_junit_root_not_given_fails(self):
        self.f.valid()
        self.assertFailsWith(self.f.run(junit_root=None), "RESULTS_MISSING")

    def test_report_from_an_older_run_fails(self):
        self.f.valid()
        self.f.add_junit("eu.B", {"b1": "passed"}, stamp=START - dt.timedelta(hours=3))
        self.assertFailsWith(self.f.run(), "STALE_OR_FOREIGN")

    def test_old_file_with_rewritten_timestamp_fails_by_mtime(self):
        self.f.valid()
        old = (START - dt.timedelta(hours=3)).timestamp()
        os.utime(self.f.junit / "TEST-eu.B.xml", (old, old))
        self.assertFailsWith(self.f.run(), "STALE_OR_FOREIGN")

    def test_report_without_timestamp_fails(self):
        self.f.valid()
        self.f.add_junit("eu.B", {"b1": "passed"}, stamp=None)
        self.assertFailsWith(self.f.run(), "STALE_OR_FOREIGN")

    def test_zero_tests_fails(self):
        self.f.add_junit("eu.A", {})
        self.f.add_junit("eu.B", {})
        self.f.add_py({"t.T.one": "passed", "t.T.two": "passed"})
        self.assertFailsWith(self.f.run(), "EMPTY_RUN")

    def test_missing_required_suite_fails(self):
        self.f.valid()
        (self.f.junit / "TEST-eu.B.xml").unlink()
        self.assertFailsWith(self.f.run(), "REQUIRED_SUITE_MISSING")

    def test_fewer_tests_than_inventory_fails(self):
        self.f.valid()
        self.f.add_junit("eu.A", {"a1": "passed"})
        self.assertFailsWith(self.f.run(), "COVERAGE_LOST")

    def test_required_case_missing_fails(self):
        self.f.valid()
        self.f.add_junit("eu.A", {"other": "passed", "a2": "passed"})
        self.assertFailsWith(self.f.run(), "REQUIRED_CASE_MISSING")

    def test_failure_in_xml_fails(self):
        self.f.valid()
        self.f.add_junit("eu.B", {"b1": "failed"})
        self.assertFailsWith(self.f.run(), "TEST_FAILED")

    def test_error_in_xml_fails(self):
        self.f.valid()
        self.f.add_junit("eu.B", {"b1": "error"})
        self.assertFailsWith(self.f.run(), "TEST_FAILED")

    def test_counts_that_hide_a_failure_are_rejected(self):
        self.f.valid()
        self.f.add_junit("eu.B", {"b1": "failed"}, declared={"tests": 1, "failures": 0, "errors": 0, "skipped": 0})
        code, summary = self.f.run()
        self.assertEqual(1, code)
        self.assertTrue(any(p.startswith("INCONSISTENT_REPORT") for p in summary["problems"]))
        self.assertTrue(any(p.startswith("TEST_FAILED") for p in summary["problems"]))

    def test_unapproved_skip_fails(self):
        self.f.valid()
        self.f.add_junit("eu.B", {"b1": "passed", "b2": "skipped"})
        self.assertFailsWith(self.f.run(), "UNAPPROVED_SKIP")

    def test_skip_of_required_case_fails_even_with_exception(self):
        self.f.valid()
        self.f.add_junit("eu.A", {"a1": "skipped", "a2": "passed", "a3": "passed"})
        m = dict(MANIFEST, allowed_skips=[{"case": "eu.A.a1", "reason": "r", "scope": "s", "close_when": "c"}])
        self.f.write_manifest(m)
        self.assertFailsWith(self.f.run(), "REQUIRED_CASE_SKIPPED")

    def test_versioned_exception_is_reported_not_accepted_as_pass_of_capability(self):
        self.f.valid()
        self.f.add_junit("eu.B", {"b1": "passed", "b2": "skipped"})
        m = dict(MANIFEST, allowed_skips=[{"case": "eu.B.b2", "reason": "needs GPU", "scope": "eu.B.b2 only", "close_when": "GPU runner"}])
        self.f.write_manifest(m)
        code, summary = self.f.run()
        self.assertEqual(0, code, summary["problems"])
        self.assertEqual("eu.B.b2", summary["exceptions"][0]["case"])
        self.assertIn("no acepta", summary["exceptions"][0]["note"])

    def test_incomplete_exception_is_invalid_input(self):
        self.f.valid()
        self.f.write_manifest(dict(MANIFEST, allowed_skips=[{"case": "eu.B.b2", "reason": "x"}]))
        self.assertFailsWith(self.f.run(), "INVALID_INPUT", expected_exit=2)

    def test_uninventoried_suite_fails(self):
        self.f.valid()
        self.f.add_junit("eu.New", {"n1": "passed"})
        self.assertFailsWith(self.f.run(), "UNINVENTORIED_SUITE")

    def test_unknown_job_is_invalid_input(self):
        self.f.valid()
        self.assertFailsWith(self.f.run(job="nope"), "INVALID_INPUT", expected_exit=2)

    def test_unreadable_xml_is_invalid_input(self):
        self.f.valid()
        (self.f.junit / "TEST-eu.B.xml").write_text("<testsuite", encoding="utf-8")
        self.assertFailsWith(self.f.run(), "INVALID_INPUT", expected_exit=2)

    def test_python_summary_missing_fails(self):
        self.f.add_junit("eu.A", {"a1": "passed", "a2": "passed"})
        self.f.add_junit("eu.B", {"b1": "passed"})
        self.assertFailsWith(self.f.run(), "RESULTS_MISSING")

    def test_python_summary_not_given_fails(self):
        self.f.valid()
        self.assertFailsWith(self.f.run(py=False), "RESULTS_MISSING")

    def test_python_failure_fails(self):
        self.f.valid()
        self.f.add_py({"t.T.one": "passed", "t.T.two": "failed"})
        self.assertFailsWith(self.f.run(), "TEST_FAILED")

    def test_python_zero_tests_fails(self):
        self.f.valid()
        self.f.add_py({})
        self.assertFailsWith(self.f.run(), "EMPTY_RUN")

    def test_python_old_summary_fails(self):
        self.f.valid()
        self.f.add_py({"t.T.one": "passed", "t.T.two": "passed"}, started=START - dt.timedelta(days=1))
        self.assertFailsWith(self.f.run(), "STALE_OR_FOREIGN")

    def test_python_summary_of_another_commit_fails(self):
        self.f.valid()
        self.f.add_py({"t.T.one": "passed", "t.T.two": "passed"}, commit="other")
        self.assertFailsWith(self.f.run(), "STALE_OR_FOREIGN")

    def test_jvm_only_job_ignores_python(self):
        self.f.add_junit("eu.A", {"a1": "passed", "a2": "passed"})
        self.f.add_junit("eu.B", {"b1": "passed"})
        code, summary = self.f.run(job="jvm-only", py=False)
        self.assertEqual(0, code, summary["problems"])

    def test_not_before_is_mandatory(self):
        self.f.valid()
        with contextlib.redirect_stdout(io.StringIO()):
            code = vtr.main(["--manifest", str(self.f.manifest), "--job", "job", "--junit-root", str(self.f.junit),
                             "--python-summary", str(self.f.py)])
        self.assertEqual(2, code)

    def test_repository_inventory_is_valid(self):
        manifest = json.loads((HERE / "required_checks.json").read_text(encoding="utf-8"))
        self.assertEqual("euskera-required-checks/1", manifest["schema"])
        for job in manifest["jobs"].values():
            for suite in job.get("jvm_suites", []):
                self.assertIn(suite, manifest["jvm_suites"])
            for suite in job.get("python_suites", []):
                self.assertIn(suite, manifest["python_suites"])
        for exc in manifest["allowed_skips"]:
            for key in ("case", "reason", "scope", "close_when"):
                self.assertTrue(exc.get(key), exc)


class PythonRunnerTests(unittest.TestCase):
    def run_runner(self, files: dict[str, str]) -> tuple[int, dict]:
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            suite = root / "suite"; suite.mkdir()
            for name, text in files.items():
                (suite / name).write_text(textwrap.dedent(text), encoding="utf-8")
            out = root / "summary.json"
            proc = subprocess.run([sys.executable, str(HERE / "run_python_checks.py"), "--suite", "s", "--start", str(suite),
                                   "--output", str(out)], capture_output=True, text=True, timeout=120)
            return proc.returncode, json.loads(out.read_text(encoding="utf-8"))

    def test_failure_propagates_even_if_test_prints_pass(self):
        code, summary = self.run_runner({"test_x.py": """
            import unittest
            class T(unittest.TestCase):
                def test_ok(self): pass
                def test_bad(self):
                    print("PASS")
                    self.assertEqual(1, 2)
        """})
        self.assertEqual(1, code)
        self.assertEqual(1, summary["failures"])
        self.assertIn({"id": "test_x.T.test_ok", "status": "passed"}, summary["cases"])

    def test_empty_discovery_exits_nonzero(self):
        code, summary = self.run_runner({"helper.py": "X = 1\n"})
        self.assertEqual(1, code)
        self.assertEqual(0, summary["tests_run"])

    def test_import_error_is_an_error_case(self):
        code, summary = self.run_runner({"test_broken.py": "import does_not_exist_xyz\n"})
        self.assertEqual(1, code)
        self.assertEqual(1, summary["errors"])

    def test_skip_is_recorded_for_the_gate(self):
        code, summary = self.run_runner({"test_s.py": """
            import unittest
            class T(unittest.TestCase):
                @unittest.skip("hardware")
                def test_s(self): pass
                def test_ok(self): pass
        """})
        self.assertEqual(0, code)  # unittest itself accepts skips; the gate (verifier) decides
        self.assertIn({"id": "test_s.T.test_s", "status": "skipped", "detail": "hardware"}, summary["cases"])


if __name__ == "__main__":
    unittest.main()
