"""Gate for test results of THIS execution (Euskera CI and local Logic block).

    python ci/verify_test_results.py --manifest ci/required_checks.json --job euskera-ci \
        --junit-root prototipo_b07n/desktop/build/test-results/test \
        --python-summary build/ci/python-contenido_b09.json --python-summary ... \
        --not-before 2026-12-10T21:00:00Z --tested-commit <sha> --run-id <id> --output build/ci/summary.json

Exit 0 only when every obligation of the job holds. Exit 1 when results are absent, stale, empty,
incomplete or contain failures/errors/unapproved skips. Exit 2 for unusable input (bad manifest,
unknown job, unreadable XML): still a failure, never an approval. The verifier reads the content of every
report (suite names, counts, cases, timestamps); a folder that merely exists proves nothing.
It never writes or edits a test report; the summary it writes describes what it checked.
"""
from __future__ import annotations

import argparse
import datetime as dt
import json
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

SCHEMA = "euskera-ci-summary/1"
PYTHON_SCHEMA = "euskera-python-summary/1"
# Clock tolerance between the job start stamp and the report writer (same machine, but different processes).
CLOCK_SKEW = dt.timedelta(seconds=5)


class InputError(Exception):
    """Unusable input: reported with exit 2, which is still a failed gate."""


def parse_time(value: str) -> dt.datetime:
    text = value.strip()
    if text.endswith("Z"):
        text = text[:-1] + "+00:00"
    try:
        stamp = dt.datetime.fromisoformat(text)
    except ValueError as exc:
        raise InputError(f"fecha no válida: {value!r}") from exc
    # Gradle and the Python runner write UTC; a stamp without zone is read as UTC.
    return stamp if stamp.tzinfo else stamp.replace(tzinfo=dt.timezone.utc)


def load_manifest(path: Path, job: str) -> tuple[dict, dict]:
    try:
        manifest = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, ValueError) as exc:
        raise InputError(f"no se puede leer el inventario {path}: {exc}") from exc
    if manifest.get("schema") != "euskera-required-checks/1":
        raise InputError("inventario con schema desconocido")
    jobs = manifest.get("jobs", {})
    if job not in jobs:
        raise InputError(f"trabajo {job!r} no declarado en el inventario ({', '.join(sorted(jobs))})")
    # The hosted gate covers the complete inventory. Local jobs can use subsets.
    if job == "euskera-ci":
        for group in ("jvm_suites", "python_suites"):
            required = jobs[job].get(group, [])
            registered = manifest.get(group, {})
            if not registered or sorted(required) != sorted(registered):
                raise InputError(f"{job} debe exigir exactamente todas las suites de {group}")
    for exc in manifest.get("allowed_skips", []):
        missing = [k for k in ("case", "reason", "scope", "close_when") if not exc.get(k)]
        if missing:
            raise InputError(f"excepción de skip incompleta ({', '.join(missing)}): {exc}")
    return manifest, jobs[job]


def read_junit(root: Path, not_before: dt.datetime | None, problems: list[str]) -> dict[str, dict]:
    """Returns suite name -> {tests, failures, errors, skipped, cases{name: status}, file, timestamp}."""
    suites: dict[str, dict] = {}
    if not root.is_dir():
        problems.append(f"RESULTS_MISSING: no existe la carpeta de reportes JUnit {root}")
        return suites
    files = sorted(root.glob("TEST-*.xml"))
    if not files:
        problems.append(f"RESULTS_MISSING: no hay reportes TEST-*.xml en {root}")
        return suites
    for file in files:
        try:
            tree = ET.parse(file)
        except ET.ParseError as exc:
            raise InputError(f"reporte JUnit ilegible {file.name}: {exc}") from exc
        node = tree.getroot()
        nodes = [node] if node.tag == "testsuite" else list(node.iter("testsuite"))
        if not nodes:
            raise InputError(f"{file.name} no contiene <testsuite>")
        for suite in nodes:
            name = suite.get("name") or file.stem
            stamp_text = suite.get("timestamp")
            if not stamp_text:
                problems.append(f"STALE_OR_FOREIGN: {name} no declara timestamp; no se puede atribuir a esta ejecución")
            elif not_before is not None and parse_time(stamp_text) + CLOCK_SKEW < not_before:
                problems.append(f"STALE_OR_FOREIGN: {name} es de {stamp_text}, anterior al inicio de esta ejecución ({not_before.isoformat()})")
            mtime = dt.datetime.fromtimestamp(file.stat().st_mtime, dt.timezone.utc)
            if not_before is not None and mtime + CLOCK_SKEW < not_before:
                problems.append(f"STALE_OR_FOREIGN: el archivo {file.name} se escribió en {mtime.isoformat()}, antes del inicio de esta ejecución")
            cases: dict[str, str] = {}
            for case in suite.iter("testcase"):
                status = "passed"
                if case.find("failure") is not None:
                    status = "failed"
                elif case.find("error") is not None:
                    status = "error"
                elif case.find("skipped") is not None:
                    status = "skipped"
                cases[case.get("name", "")] = status
            declared = {k: int(suite.get(k, "0")) for k in ("tests", "failures", "errors", "skipped")}
            counted = {"tests": len(cases), "failures": sum(s == "failed" for s in cases.values()),
                       "errors": sum(s == "error" for s in cases.values()), "skipped": sum(s == "skipped" for s in cases.values())}
            if declared != counted:
                problems.append(f"INCONSISTENT_REPORT: {name} declara {declared} pero contiene {counted}")
            entry = suites.setdefault(name, {"tests": 0, "failures": 0, "errors": 0, "skipped": 0, "cases": {}, "files": []})
            for k in ("tests", "failures", "errors", "skipped"):
                entry[k] += max(declared[k], counted[k])
            entry["cases"].update(cases)
            entry["files"].append(file.name)
            entry["timestamp"] = stamp_text
    return suites


def read_python(paths: list[Path], not_before: dt.datetime | None, tested_commit: str | None, problems: list[str]) -> dict[str, dict]:
    suites: dict[str, dict] = {}
    for path in paths:
        if not path.is_file():
            problems.append(f"RESULTS_MISSING: no existe el resumen Python {path}")
            continue
        try:
            data = json.loads(path.read_text(encoding="utf-8"))
        except ValueError as exc:
            raise InputError(f"resumen Python ilegible {path}: {exc}") from exc
        if data.get("schema") != PYTHON_SCHEMA:
            raise InputError(f"{path} no es un resumen de ci/run_python_checks.py")
        name = data.get("suite")
        started = parse_time(data.get("started_at", ""))
        if not_before is not None and started + CLOCK_SKEW < not_before:
            problems.append(f"STALE_OR_FOREIGN: el resumen Python {name} empezó en {started.isoformat()}, antes de esta ejecución")
        if tested_commit and data.get("tested_commit") != tested_commit:
            problems.append(f"STALE_OR_FOREIGN: el resumen Python {name} declara {data.get('tested_commit')!r}, se esperaba {tested_commit}")
        cases = {c["id"]: c["status"] for c in data.get("cases", [])}
        counted = {"tests": data.get("tests_run", 0), "failures": data.get("failures", 0), "errors": data.get("errors", 0),
                   "skipped": data.get("skipped", 0)}
        statuses = list(cases.values())
        if counted["failures"] != statuses.count("failed") or counted["errors"] != statuses.count("error") \
                or counted["skipped"] != statuses.count("skipped"):
            problems.append(f"INCONSISTENT_REPORT: el resumen Python {name} no cuadra con sus casos")
        if data.get("unexpected_successes"):
            problems.append(f"TEST_FAILED: {name} tiene {data['unexpected_successes']} éxitos inesperados")
        entry = {**counted, "cases": cases, "files": [path.name], "timestamp": data.get("started_at")}
        # A failed subtest is an extra case on top of testsRun; count failures from both views.
        entry["failures"] = max(counted["failures"], statuses.count("failed"))
        entry["errors"] = max(counted["errors"], statuses.count("error"))
        suites[name] = entry
    return suites


def check_group(kind: str, required: dict, found: dict[str, dict], allowed_skips: dict[str, dict],
                problems: list[str], exceptions: list[dict]) -> list[dict]:
    rows = []
    total = sum(s["tests"] for s in found.values())
    if found and total == 0:
        problems.append(f"EMPTY_RUN: los reportes {kind} contienen 0 pruebas")
    for name, rule in sorted(required.items()):
        suite = found.get(name)
        row = {"kind": kind, "suite": name, "status": "PASS"}
        if suite is None:
            problems.append(f"REQUIRED_SUITE_MISSING: la suite obligatoria {kind} {name} no se ejecutó ({rule.get('covers', '')})")
            row["status"] = "NOT_RUN"; rows.append(row); continue
        row.update({k: suite[k] for k in ("tests", "failures", "errors", "skipped")})
        if suite["tests"] == 0:
            problems.append(f"EMPTY_RUN: la suite obligatoria {name} ejecutó 0 pruebas")
            row["status"] = "FAIL"
        if suite["tests"] < rule.get("min_tests", 1):
            problems.append(f"COVERAGE_LOST: {name} ejecutó {suite['tests']} pruebas; el inventario exige al menos {rule['min_tests']}")
            row["status"] = "FAIL"
        for case, status in sorted(suite["cases"].items()):
            if status in ("failed", "error"):
                problems.append(f"TEST_FAILED: {name}.{case} -> {status}")
                row["status"] = "FAIL"
            elif status == "skipped":
                key = f"{name}.{case}" if kind == "jvm" else case
                exc = allowed_skips.get(key)
                if exc is None:
                    problems.append(f"UNAPPROVED_SKIP: {key} se omitió sin excepción versionada en el inventario")
                    row["status"] = "FAIL"
                else:
                    exceptions.append({"case": key, **{k: exc[k] for k in ("reason", "scope", "close_when")},
                                       "note": "excepción registrada: no acepta la capacidad no ejecutada"})
        if suite["failures"] or suite["errors"]:
            if row["status"] != "FAIL":
                problems.append(f"TEST_FAILED: {name} declara failures={suite['failures']} errors={suite['errors']}")
            row["status"] = "FAIL"
        for case in rule.get("required_cases", []):
            status = suite["cases"].get(case)
            if status is None:
                problems.append(f"REQUIRED_CASE_MISSING: {name}.{case} no figura en los resultados")
                row["status"] = "FAIL"
            elif status == "skipped":
                problems.append(f"REQUIRED_CASE_SKIPPED: {name}.{case} es obligatorio y se omitió")
                row["status"] = "FAIL"
        rows.append(row)
    return rows


def verify(args: argparse.Namespace) -> tuple[int, dict]:
    manifest, job = load_manifest(args.manifest, args.job)
    not_before = parse_time(args.not_before) if args.not_before else None
    if not_before is None:
        raise InputError("--not-before es obligatorio: sin inicio de ejecución no se puede rechazar un resultado viejo")
    problems: list[str] = []
    exceptions: list[dict] = []
    allowed = {e["case"]: e for e in manifest.get("allowed_skips", [])}
    rows: list[dict] = []

    jvm_required = {n: manifest["jvm_suites"][n] for n in job.get("jvm_suites", [])}
    if jvm_required:
        if not args.junit_root:
            problems.append("RESULTS_MISSING: el trabajo exige pruebas JVM y no se indicó --junit-root")
        found = {}
        for root in args.junit_root or []:
            found.update(read_junit(root, not_before, problems))
        unknown = sorted(set(found) - set(manifest["jvm_suites"]))
        for name in unknown:
            problems.append(f"UNINVENTORIED_SUITE: {name} se ejecutó pero no figura en ci/required_checks.json; añádela con su obligación")
        rows += check_group("jvm", jvm_required, found, allowed, problems, exceptions)

    py_required = {n: manifest["python_suites"][n] for n in job.get("python_suites", [])}
    if py_required:
        if not args.python_summary:
            problems.append("RESULTS_MISSING: el trabajo exige pruebas Python y no se indicó --python-summary")
        found = read_python(args.python_summary or [], not_before, args.tested_commit, problems)
        rows += check_group("python", py_required, found, allowed, problems, exceptions)

    if not jvm_required and not py_required:
        raise InputError(f"el trabajo {args.job} no declara ninguna suite obligatoria")

    status = "PASS" if not problems else "FAIL"
    summary = {
        "schema": SCHEMA, "job": args.job, "run_id": args.run_id, "tested_commit": args.tested_commit,
        "not_before": not_before.isoformat(), "checked_at": dt.datetime.now(dt.timezone.utc).isoformat(),
        "status": status, "suites": rows,
        "totals": {k: sum(r.get(k, 0) for r in rows) for k in ("tests", "failures", "errors", "skipped")},
        "exceptions": exceptions, "problems": problems,
    }
    return (0 if status == "PASS" else 1), summary


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Verifica resultados de pruebas de esta ejecución")
    parser.add_argument("--manifest", required=True, type=Path)
    parser.add_argument("--job", required=True)
    parser.add_argument("--junit-root", action="append", type=Path)
    parser.add_argument("--python-summary", action="append", type=Path)
    parser.add_argument("--not-before", help="Inicio de la ejecución (ISO 8601, UTC si no lleva zona)")
    parser.add_argument("--tested-commit")
    parser.add_argument("--run-id")
    parser.add_argument("--output", type=Path)
    args = parser.parse_args(argv)
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(errors="replace")
    try:
        code, summary = verify(args)
    except InputError as exc:
        code, summary = 2, {"schema": SCHEMA, "job": args.job, "status": "FAIL", "problems": [f"INVALID_INPUT: {exc}"]}
    if args.output:
        args.output.parent.mkdir(parents=True, exist_ok=True)
        args.output.write_text(json.dumps(summary, ensure_ascii=False, indent=1), encoding="utf-8")
    totals = summary.get("totals", {})
    print(f"VERIFY_TEST_RESULTS {summary['status']} job={args.job} tests={totals.get('tests', 0)} failures={totals.get('failures', 0)} "
          f"errors={totals.get('errors', 0)} skipped={totals.get('skipped', 0)} suites={len(summary.get('suites', []))}")
    for problem in summary.get("problems", []):
        print(f"  - {problem}")
    for exc in summary.get("exceptions", []):
        print(f"  * excepción: {exc['case']} ({exc['reason']})")
    return code


if __name__ == "__main__":
    sys.exit(main())
