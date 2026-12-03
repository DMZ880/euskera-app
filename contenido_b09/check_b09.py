"""Ejecuta la evidencia B09 sin importar contenido ni validar una unidad educativa."""
import copy
import hashlib
import json
import platform
import unittest
from pathlib import Path

from validate_manifest import strict_json, validate
from test_manifest import ManifestTests

BASE = Path(__file__).parent


def main():
    suite = unittest.defaultTestLoader.discover(str(BASE), pattern="test_manifest.py")
    result = unittest.TextTestRunner(verbosity=1).run(suite)
    manifest = strict_json(BASE / "piloto/manifest.json", 256 * 1024)
    examples = {"pilot_pending": validate(BASE / "piloto", manifest)}
    hypothetical = ManifestTests()
    hypothetical.setUp()
    candidate, register = hypothetical.hypothetical_candidate()
    examples["hypothetical_valid_test_only"] = validate(BASE / "piloto", candidate, register, action="redistribute")
    for parent, key in (("rights", "license_or_permission"), ("review", "reviewer_id"), (None, "schema_version"), (None, "package_version")):
        invalid = copy.deepcopy(manifest)
        target = invalid["artifacts"][0][parent] if parent else invalid
        del target[key]
        examples["missing_" + key] = validate(BASE / "piloto", invalid)
    evidence = {
        "milestone": "B09", "editorial_date": "2026-12-03", "timezone": "Europe/Madrid",
        "base_commit": "7deb5cab84311651666730f13fe71d0239e4c49d", "b08n_commit": "fb23ad3",
        "branch": "p1/b09-manifiesto-contenido", "python": platform.python_version(),
        "command": "python contenido_b09/check_b09.py", "tests_run": result.testsRun,
        "failures": len(result.failures), "errors": len(result.errors), "skipped": len(result.skipped),
        "result": "PASS" if result.wasSuccessful() and not result.skipped else "FAIL",
        "examples": examples,
        "files_sha256": {str(p.relative_to(BASE)).replace("\\", "/"): hashlib.sha256(p.read_bytes()).hexdigest()
                         for p in [BASE / "validate_manifest.py", BASE / "test_manifest.py", BASE / "manifest.schema.json", BASE / "piloto/manifest.json"]},
        "limits": ["Aceptación positiva solo con fixture y registro hipotéticos en memoria.",
                   "Piloto real en cuarentena; sin licencia ni revisión competente concedidas.",
                   "Sin prueba de importación, persistencia, motor, curso A1 ni paridad física."],
    }
    (BASE / "COMPROBACIONES_B09.json").write_text(json.dumps(evidence, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    return 0 if evidence["result"] == "PASS" else 1


if __name__ == "__main__":
    raise SystemExit(main())
