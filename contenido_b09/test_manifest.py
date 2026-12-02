"""Casos del contrato B09. Toda aprobación positiva es hipotética y solo en memoria."""
import copy
import hashlib
import json
import tempfile
import unittest
from pathlib import Path

from validate_manifest import SCHEMA, shape_errors, strict_json, validate

BASE = Path(__file__).parent


class ManifestTests(unittest.TestCase):
    def setUp(self):
        self.root = BASE / "piloto"
        self.manifest = strict_json(self.root / "manifest.json", 256 * 1024)

    def hypothetical_candidate(self):
        """No escribe aprobaciones ni declara revisión real del piloto."""
        m = copy.deepcopy(self.manifest)
        m.update(release_state="candidate", level_status="reviewed")
        register = {"rights": [], "reviews": [], "consents": []}
        for a in m["artifacts"]:
            a["source"] = {"kind": "original", "locator": "fixture:hipotetico-no-publicable",
                           "authors": ["Autor hipotético de prueba"], "rights_holder": "Titular hipotético de prueba", "generation": None}
            a["rights"] = {"status": "verified", "license_or_permission": "Permiso hipotético, solo test en memoria",
                           "scope": "distributable", "allowed_actions": ["consult", "redistribute"],
                           "evidence_ref": "fixture:permiso", "missing_evidence": []}
            a["review"] = {"status": "validated", "reviewer_id": "fixture.reviewer",
                           "reviewed_at": "2026-12-03T00:00:00Z", "evidence_ref": "fixture:revision", "missing_evidence": []}
            register["rights"].append({"package_id": m["package_id"], "package_version": m["package_version"],
                                       "artifact_id": a["id"], "version": a["version"], "sha256": a["sha256"], "source": a["source"],
                                       "rights_holder": "Titular hipotético de prueba",
                                       "license_or_permission": "Permiso hipotético, solo test en memoria",
                                       "scope": "distributable", "allowed_actions": ["consult", "redistribute"], "evidence_ref": "fixture:permiso"})
            register["reviews"].append({"package_id": m["package_id"], "package_version": m["package_version"],
                                        "artifact_id": a["id"], "version": a["version"], "sha256": a["sha256"],
                                        "reviewer_id": "fixture.reviewer", "reviewed_at": "2026-12-03T00:00:00Z",
                                        "kind": a["kind"], "media": a["media"],
                                        "evidence_ref": "fixture:revision", "language": "eu", "variety": m["variety"],
                                        "level": "A1", "objective_ids": a["objective_ids"], "objectives": m["objectives"],
                                        "relations": a["relations"], "audience": "practice"})
        return m, copy.deepcopy(register)

    def assert_result(self, m, expected, reason, register=None, **kwargs):
        result = validate(self.root, m, register, **kwargs)
        self.assertEqual(expected, result["status"], result)
        self.assertTrue(any(reason in r for r in result["reasons"]), result)

    def test_pilot_shape_valid_but_quarantined(self):
        self.assertEqual([], shape_errors(self.manifest, SCHEMA))
        self.assert_result(self.manifest, "quarantined", "REVIEW")

    def test_valid_hypothetical_candidate_accepted(self):
        m, register = self.hypothetical_candidate()
        for action in ("consult", "redistribute"):
            with self.subTest(action=action):
                self.assertEqual({"status": "accepted", "reasons": []}, validate(self.root, m, register, action=action))

    def test_required_license_reviewer_versions_missing_rejected(self):
        for container, key in (("rights", "license_or_permission"), ("review", "reviewer_id"),
                               ("package", "schema_version"), ("package", "package_version"), ("artifact", "version")):
            with self.subTest(key=key):
                m, register = self.hypothetical_candidate()
                target = m if container == "package" else m["artifacts"][0] if container == "artifact" else m["artifacts"][0][container]
                del target[key]
                self.assert_result(m, "rejected", f"{key}: campo obligatorio ausente", register)

    def test_null_license_or_reviewer_cannot_be_accepted(self):
        for container, key, reason in (("rights", "license_or_permission", "RIGHTS"), ("review", "reviewer_id", "REVIEW")):
            m, register = self.hypothetical_candidate()
            m["artifacts"][0][container][key] = None
            self.assert_result(m, "quarantined", reason, register)

    def test_self_declared_approvals_do_not_authorize(self):
        m, _ = self.hypothetical_candidate()
        self.assert_result(m, "quarantined", "registro local")

    def test_educational_use_is_not_permission(self):
        m, register = self.hypothetical_candidate()
        m["artifacts"][0]["rights"]["license_or_permission"] = "uso educativo"
        self.assert_result(m, "quarantined", "RIGHTS", register, action="redistribute")

    def test_per_artifact_action_is_enforced(self):
        m, register = self.hypothetical_candidate()
        m["artifacts"][2]["rights"]["allowed_actions"] = ["consult"]
        self.assert_result(m, "quarantined", "redistribute no autorizado", register, action="redistribute")

    def test_private_is_not_distributable(self):
        m, register = self.hypothetical_candidate()
        m["artifacts"][0]["rights"]["scope"] = "private"
        self.assert_result(m, "quarantined", "redistribute no autorizado", register, action="redistribute")

    def test_incompatible_versions_rejected(self):
        for version in ("0.1.0", "1.1.0", "2.0.0"):
            m = copy.deepcopy(self.manifest)
            m["schema_version"] = version
            self.assert_result(m, "rejected", "schema_version")

    def test_invalid_reference_id_type_and_version(self):
        for key, value in (("id", "euskera.inexistente"), ("version", "1.0.1")):
            m = copy.deepcopy(self.manifest)
            m["units"][0][key] = value
            self.assert_result(m, "rejected", "REFERENCE")
        m = copy.deepcopy(self.manifest)
        m["units"][0] = {"id": m["artifacts"][1]["id"], "version": "1.0.0"}
        self.assert_result(m, "rejected", "REFERENCE")

    def test_missing_solution_variant_rubric_links(self):
        m = copy.deepcopy(self.manifest)
        m["artifacts"][1]["relations"] = []
        self.assert_result(m, "rejected", "faltan solución")

    def test_unsafe_paths_rejected(self):
        for path in ("../secret", "/etc/passwd", "C:/secret", "assets\\unit.json", "assets/../unit.json", "assets/con.json", "assets/unit.json:stream", "assets/unit.json."):
            with self.subTest(path=path):
                m = copy.deepcopy(self.manifest)
                m["artifacts"][0]["path"] = path
                self.assert_result(m, "rejected", "PATH")

    def test_hash_and_size_mismatch(self):
        for key, value in (("sha256", "0" * 64), ("bytes", 1)):
            m = copy.deepcopy(self.manifest)
            m["artifacts"][0][key] = value
            self.assert_result(m, "rejected", "FILE")

    def test_altered_bytes_with_updated_hash_invalidates_approvals(self):
        m, register = self.hypothetical_candidate()
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            for a in m["artifacts"]:
                target = root / a["path"]
                target.parent.mkdir(exist_ok=True)
                target.write_bytes((self.root / a["path"]).read_bytes())
            a = m["artifacts"][0]
            data = (root / a["path"]).read_bytes() + b"\n"
            (root / a["path"]).write_bytes(data)
            a.update(sha256=hashlib.sha256(data).hexdigest(), bytes=len(data))
            result = validate(root, m, register)
            self.assertEqual("quarantined", result["status"])
            self.assertTrue(any("RIGHTS" in r for r in result["reasons"]))
            self.assertTrue(any("REVIEW" in r for r in result["reasons"]))

    def test_changed_objectives_invalidate_review(self):
        m, register = self.hypothetical_candidate()
        m["objectives"] = copy.deepcopy(m["objectives"])
        m["objectives"][0]["description"] = "Objetivo cambiado sin revisión"
        self.assert_result(m, "quarantined", "REVIEW", register)

    def test_changed_provenance_invalidates_rights_evidence(self):
        m, register = self.hypothetical_candidate()
        m["artifacts"][0]["source"]["authors"] = ["Otra autoría no comprobada"]
        self.assert_result(m, "quarantined", "RIGHTS", register)

    def test_changed_package_identity_invalidates_evidence(self):
        m, register = self.hypothetical_candidate()
        m["package_id"] = "fixture.otro.paquete"
        self.assert_result(m, "quarantined", "RIGHTS", register)

    def test_reserved_assessment_not_practice_or_rag(self):
        m, register = self.hypothetical_candidate()
        m["audience"] = "reserved_assessment"
        self.assert_result(m, "quarantined", "RESERVED", register)
        self.assert_result(m, "quarantined", "RESERVED", register, action="index_private", purpose="assessment")

    def test_denied_or_withdrawn_rejected(self):
        m = copy.deepcopy(self.manifest)
        m["artifacts"][0]["rights"]["status"] = "denied"
        self.assert_result(m, "rejected", "DENIED")
        m = copy.deepcopy(self.manifest)
        m["release_state"] = "withdrawn"
        self.assert_result(m, "rejected", "WITHDRAWN")

    def test_unknown_fields_duplicate_ids_and_objectives(self):
        m = copy.deepcopy(self.manifest)
        m["unexpected"] = True
        self.assert_result(m, "rejected", "campo desconocido")
        m = copy.deepcopy(self.manifest)
        m["artifacts"][1]["id"] = m["artifacts"][0]["id"]
        self.assert_result(m, "rejected", "IDs repetidos")
        m = copy.deepcopy(self.manifest)
        m["artifacts"][0]["objective_ids"] = ["euskera.unknown"]
        self.assert_result(m, "rejected", "OBJECTIVE")

    def test_date_non_nfc_and_size_limits(self):
        for key, value, reason in (("created_at", "2026-02-30T00:00:00Z", "DATE"), ("title", "Kaixo e\u0301", "no NFC")):
            m = copy.deepcopy(self.manifest)
            m[key] = value
            self.assert_result(m, "rejected", reason)
        m = copy.deepcopy(self.manifest)
        m["artifacts"][0]["bytes"] = 4 * 1024 * 1024 + 1
        self.assert_result(m, "rejected", "tamaño fuera de límite")

    def test_media_requires_origin_and_transcript(self):
        m = copy.deepcopy(self.manifest)
        a = m["artifacts"][2]
        a["kind"] = "media"
        a["media"] = {"mime": "audio/wav", "origin": "not_applicable", "transcript": None, "consent_evidence_ref": None}
        self.assert_result(m, "rejected", "falta origen de voz")

    def test_strict_json_and_limit(self):
        with tempfile.TemporaryDirectory() as directory:
            file = Path(directory) / "input.json"
            for data in ('{"a":1,"a":2}', '{"a":NaN}', '{"a":Infinity}'):
                file.write_text(data, encoding="utf-8")
                with self.assertRaises(ValueError):
                    strict_json(file, 100)
            with self.assertRaises(ValueError):
                strict_json(file, 1)

    def test_schema_file_matches_reference(self):
        self.assertEqual(SCHEMA, json.loads((BASE / "manifest.schema.json").read_text(encoding="utf-8")))

    def test_reference_cycle_rejected(self):
        m = copy.deepcopy(self.manifest)
        m["artifacts"][2]["relations"] = [{"role": "unit", "target": m["units"][0]}]
        self.assert_result(m, "rejected", "ciclo de referencias")

    def test_unlisted_file_rejected(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            (root / "private.txt").write_text("Fixture propio; no datos de usuario", encoding="utf-8")
            result = validate(root, self.manifest)
            self.assertEqual("rejected", result["status"])
            self.assertTrue(any("archivo no declarado" in r for r in result["reasons"]))

    def test_invalid_register_rejected(self):
        m, _ = self.hypothetical_candidate()
        for register in ([], {}, {"rights": "incorrecto", "reviews": [], "consents": []}):
            self.assert_result(m, "rejected", "REGISTER", register)

    def test_human_voice_requires_external_consent(self):
        m, register = self.hypothetical_candidate()
        a = m["artifacts"][2]
        a["kind"] = "media"
        a["media"] = {"mime": "audio/wav", "origin": "human", "transcript": {"id": m["artifacts"][3]["id"], "version": "1.0.0"}, "consent_evidence_ref": None}
        m["artifacts"][3]["kind"] = "transcript"
        # Mantener enlaces estructurales válidos en esta variante hipotética.
        m["artifacts"][1]["relations"] = [{"role": "media", "target": {"id": a["id"], "version": "1.0.0"}}, *m["artifacts"][1]["relations"][2:]]
        # El ejercicio sigue necesitando solución y variantes: su rechazo no oculta el gate de voz.
        result = validate(self.root, m, register)
        self.assertNotEqual("accepted", result["status"])
        self.assertTrue(any("CONSENT" in r for r in result["reasons"]))


if __name__ == "__main__":
    unittest.main()
