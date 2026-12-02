"""Referencia B09 offline: valida contratos, no importa ni aprueba contenido."""

import argparse
import hashlib
import json
import re
import unicodedata
from datetime import datetime
from pathlib import Path, PurePosixPath

SCHEMA_VERSION = "1.0.0"
ID = r"[a-z][a-z0-9]*(?:[.:-][a-z0-9]+)+"
VERSION = r"[1-9][0-9]*\.[0-9]+\.[0-9]+"
ACTIONS = ["consult", "index_private", "adapt_private", "redistribute", "train"]
KINDS = ["unit", "exercise", "solution", "variant", "rubric", "media", "transcript"]


def string(pattern=None, enum=None):
    result = {"type": "string", "minLength": 1}
    if pattern:
        result["pattern"] = "^(?:" + pattern + ")$"
    if enum:
        result["enum"] = enum
    return result


def nullable(spec):
    return {"anyOf": [spec, {"type": "null"}]}


def array(spec, minimum=0):
    return {"type": "array", "items": spec, "minItems": minimum, "uniqueItems": True}


def obj(properties):
    return {"type": "object", "properties": properties,
            "required": list(properties), "additionalProperties": False}


REF = obj({"id": string(ID), "version": string(VERSION)})
DATE = string(r"[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}Z")
GENERATION = obj({"model": string(), "revision": nullable(string()),
                  "prompt_ref": string(), "missing_evidence": array(string())})
MEDIA = obj({"mime": string(), "origin": string(enum=["human", "synthetic", "not_applicable"]),
             "transcript": nullable(REF), "consent_evidence_ref": nullable(string())})
SCHEMA = {
    "$schema": "https://json-schema.org/draft/2020-12/schema",
    "$id": "urn:euskera:content-manifest:1.0.0",
    "title": "Manifiesto editorial B09 1.0.0",
    **obj({
        "schema_version": string(enum=[SCHEMA_VERSION]),
        "package_id": string(ID), "package_version": string(VERSION),
        "created_at": DATE, "title": string(),
        "language": string(enum=["eu"]), "variety": string(),
        "level": string(enum=["A1", "A2", "B1", "B2"]),
        "level_status": string(enum=["proposed", "reviewed"]),
        "release_state": string(enum=["draft", "candidate", "withdrawn"]),
        "audience": string(enum=["practice", "reserved_assessment"]),
        "objectives": array(obj({"id": string(ID), "description": string(),
                                  "skills": array(string(enum=["reading", "listening", "writing", "speaking", "interaction"]), 1)}), 1),
        "units": array(REF, 1),
        "artifacts": array(obj({
            "id": string(ID), "version": string(VERSION),
            "kind": string(enum=KINDS), "path": string(),
            "sha256": string(r"[0-9a-f]{64}"),
            "bytes": {"type": "integer", "minimum": 1, "maximum": 4 * 1024 * 1024},
            "objective_ids": array(string(ID), 1),
            "source": obj({"kind": string(enum=["original", "external", "generated_ai"]),
                           "locator": string(), "authors": array(string(), 1),
                           "rights_holder": nullable(string()),
                           "generation": nullable(GENERATION)}),
            "rights": obj({"status": string(enum=["pending", "verified", "denied"]),
                           "license_or_permission": nullable(string()),
                           "scope": string(enum=["private", "distributable"]),
                           "allowed_actions": array(string(enum=ACTIONS)),
                           "evidence_ref": nullable(string()),
                           "missing_evidence": array(string())}),
            "review": obj({"status": string(enum=["pending", "validated", "rejected"]),
                           "reviewer_id": nullable(string(ID)),
                           "reviewed_at": nullable(DATE),
                           "evidence_ref": nullable(string()),
                           "missing_evidence": array(string())}),
            "relations": array(obj({"role": string(enum=KINDS), "target": REF})),
            "media": nullable(MEDIA),
        }), 1),
    }),
}


def shape_errors(value, spec, path="$manifest"):
    """Solo el subconjunto de JSON Schema utilizado arriba; sin resolver URL/$ref."""
    if "anyOf" in spec:
        if not any(not shape_errors(value, choice, path) for choice in spec["anyOf"]):
            return [f"{path}: valor o tipo no permitido"]
        return []
    kind = spec["type"]
    types = {"object": dict, "array": list, "string": str, "integer": int, "null": type(None)}
    if type(value) is not types[kind]:
        return [f"{path}: se esperaba {kind}"]
    errors = []
    if kind == "object":
        for key in spec["required"]:
            if key not in value:
                errors.append(f"{path}.{key}: campo obligatorio ausente")
        for key, child in value.items():
            if key not in spec["properties"]:
                errors.append(f"{path}.{key}: campo desconocido")
            else:
                errors += shape_errors(child, spec["properties"][key], f"{path}.{key}")
    if kind == "array":
        if len(value) < spec["minItems"]:
            errors.append(f"{path}: lista incompleta")
        if len({json.dumps(x, sort_keys=True) for x in value}) != len(value):
            errors.append(f"{path}: entradas duplicadas")
        for i, child in enumerate(value):
            errors += shape_errors(child, spec["items"], f"{path}[{i}]")
    if kind == "string":
        if not value.strip() or unicodedata.normalize("NFC", value) != value:
            errors.append(f"{path}: texto vacío o no NFC")
        if "pattern" in spec and not re.fullmatch(spec["pattern"], value):
            errors.append(f"{path}: formato incompatible")
        if "enum" in spec and value not in spec["enum"]:
            errors.append(f"{path}: valor incompatible; admitidos {spec['enum']}")
    if kind == "integer" and not spec["minimum"] <= value <= spec["maximum"]:
        errors.append(f"{path}: tamaño fuera de límite")
    return errors


def strict_json(path, limit):
    if path.stat().st_size > limit:
        raise ValueError(f"{path.name}: tamaño excedido")

    def unique(pairs):
        result = {}
        for key, value in pairs:
            if key in result:
                raise ValueError(f"clave JSON duplicada: {key}")
            result[key] = value
        return result

    def invalid_constant(value):
        raise ValueError(f"constante JSON inválida: {value}")

    return json.loads(path.read_text(encoding="utf-8"), object_pairs_hook=unique,
                      parse_constant=invalid_constant)


def valid_date(value):
    try:
        datetime.strptime(value, "%Y-%m-%dT%H:%M:%SZ")
        return True
    except ValueError:
        return False


def validate(package_dir, manifest, approvals=None, action="consult", purpose="practice"):
    """Registro local confiable, separado del paquete. Sin él no hay aceptación."""
    rejected = shape_errors(manifest, SCHEMA)
    quarantine = []
    if action not in ACTIONS or purpose not in ("practice", "assessment"):
        rejected.append("REQUEST: acción o finalidad desconocida")
    if rejected:
        return {"status": "rejected", "reasons": rejected}
    if approvals is None:
        approvals = {"rights": [], "reviews": [], "consents": []}
    if (not isinstance(approvals, dict) or set(approvals) != {"rights", "reviews", "consents"}
            or any(not isinstance(approvals[k], list) or any(not isinstance(r, dict) for r in approvals[k]) for k in approvals)):
        return {"status": "rejected", "reasons": ["REGISTER: formato de registro local inválido"]}
    root = Path(package_dir).resolve()
    artifacts = manifest["artifacts"]
    by_id = {a["id"]: a for a in artifacts}
    if len(by_id) != len(artifacts) or len(artifacts) > 100:
        rejected.append("ARTIFACTS: IDs repetidos o más de 100 artefactos")
    objective_ids = {o["id"] for o in manifest["objectives"]}
    if len(objective_ids) != len(manifest["objectives"]):
        rejected.append("OBJECTIVES: IDs repetidos")
    if not valid_date(manifest["created_at"]):
        rejected.append("DATE: fecha de paquete inválida")
    if manifest["release_state"] == "withdrawn":
        rejected.append("WITHDRAWN: versión retirada")
    elif manifest["release_state"] != "candidate":
        quarantine.append("DRAFT: el paquete sigue siendo borrador")
    if manifest["level_status"] != "reviewed":
        quarantine.append("LEVEL: falta validar la asignación de nivel y objetivos")
    if manifest["audience"] == "reserved_assessment" and (purpose != "assessment" or action in ("index_private", "train")):
        quarantine.append("RESERVED: evaluación reservada fuera de práctica, RAG y entrenamiento")

    def resolve_ref(ref, expected, context):
        target = by_id.get(ref["id"])
        if not target or target["version"] != ref["version"] or target["kind"] != expected:
            rejected.append(f"REFERENCE {context}: destino, tipo o versión inválidos")

    for ref in manifest["units"]:
        resolve_ref(ref, "unit", "units")
    # No aceptar archivos escondidos fuera de la lista editorial. No se extrae ningún ZIP.
    declared = {a["path"] for a in artifacts} | {"manifest.json"}
    for index, file in enumerate(root.rglob("*")):
        if index >= 256:
            rejected.append("INVENTORY: más de 256 entradas de directorio")
            break
        if file.is_symlink() or file.is_junction():
            rejected.append("INVENTORY: enlaces no admitidos")
        elif file.is_file() and file.relative_to(root).as_posix() not in declared:
            rejected.append("INVENTORY: archivo no declarado en el manifiesto")
    paths = set()
    total = 0
    for a in artifacts:
        context = a["id"]
        path = PurePosixPath(a["path"])
        segments = a["path"].split("/")
        safe = (not path.is_absolute() and all(re.fullmatch(r"[a-z0-9][a-z0-9_.-]*", p) for p in segments)
                and all(p not in (".", "..") and not p.endswith(".") for p in segments)
                and all(p.split(".")[0] not in {"con", "prn", "aux", "nul", *[f"com{i}" for i in range(1, 10)], *[f"lpt{i}" for i in range(1, 10)]} for p in segments)
                and a["path"] != "manifest.json")
        if not safe or a["path"] in paths:
            rejected.append(f"PATH {context}: ruta insegura o repetida")
        else:
            paths.add(a["path"])
            file = root.joinpath(*segments)
            try:
                if any(p.is_symlink() or p.is_junction() for p in [file, *file.parents] if p != root and root in p.parents):
                    raise ValueError("enlace simbólico/junction no admitido")
                if not file.resolve().is_relative_to(root):
                    raise ValueError("ruta fuera del paquete")
                size = file.stat().st_size
                if size != a["bytes"] or size > 4 * 1024 * 1024:
                    raise ValueError("tamaño no coincide o excede límite")
                if hashlib.sha256(file.read_bytes()).hexdigest() != a["sha256"]:
                    raise ValueError("SHA-256 no coincide")
                total += size
            except (OSError, ValueError) as error:
                rejected.append(f"FILE {context}: {error}")
        if not set(a["objective_ids"]) <= objective_ids:
            rejected.append(f"OBJECTIVE {context}: objetivo inexistente")
        for relation in a["relations"]:
            resolve_ref(relation["target"], relation["role"], context)
        roles = {r["role"] for r in a["relations"]}
        if a["kind"] == "unit" and "exercise" not in roles:
            rejected.append(f"REFERENCE {context}: unidad sin ejercicio")
        if a["kind"] == "exercise" and not {"solution", "variant", "rubric"} <= roles:
            rejected.append(f"REFERENCE {context}: faltan solución, variantes o rúbrica")
        source, rights, review = a["source"], a["rights"], a["review"]
        if source["kind"] == "generated_ai" and source["generation"] is None:
            rejected.append(f"PROVENANCE {context}: falta modelo/revisión/prompt o pendiente explícito")
        if source["generation"] and (source["generation"]["revision"] is None or source["generation"]["missing_evidence"]):
            quarantine.append(f"PROVENANCE {context}: evidencia de generación incompleta")
        if rights["status"] == "denied" or review["status"] == "rejected":
            rejected.append(f"DENIED {context}: permiso o revisión rechazados")
        # La coincidencia exacta vincula la evidencia a bytes y versión, sin confiar en el remitente.
        rights_record = {"package_id": manifest["package_id"], "package_version": manifest["package_version"],
                         "artifact_id": a["id"], "version": a["version"], "sha256": a["sha256"], "source": source,
                         "rights_holder": source["rights_holder"], "license_or_permission": rights["license_or_permission"],
                         "scope": rights["scope"], "allowed_actions": rights["allowed_actions"],
                         "evidence_ref": rights["evidence_ref"]}
        if (rights["status"] != "verified" or not rights["license_or_permission"]
                or not source["rights_holder"] or not rights["evidence_ref"] or rights["missing_evidence"]
                or rights_record not in approvals.get("rights", [])):
            quarantine.append(f"RIGHTS {context}: licencia/permiso no demostrado en registro local")
        if action not in rights["allowed_actions"] or (action == "redistribute" and rights["scope"] != "distributable"):
            quarantine.append(f"ACTION {context}: {action} no autorizado")
        review_record = {"package_id": manifest["package_id"], "package_version": manifest["package_version"],
                         "artifact_id": a["id"], "version": a["version"], "sha256": a["sha256"],
                         "reviewer_id": review["reviewer_id"], "reviewed_at": review["reviewed_at"],
                         "kind": a["kind"], "media": a["media"],
                         "evidence_ref": review["evidence_ref"], "language": manifest["language"],
                         "variety": manifest["variety"], "level": manifest["level"],
                         "objective_ids": a["objective_ids"],
                         "objectives": manifest["objectives"], "relations": a["relations"],
                         "audience": manifest["audience"]}
        if (review["status"] != "validated" or not review["reviewer_id"] or not review["reviewed_at"]
                or not review["evidence_ref"] or review["missing_evidence"]
                or review_record not in approvals.get("reviews", [])):
            quarantine.append(f"REVIEW {context}: falta revisión competente documentada")
        if review["reviewed_at"] and not valid_date(review["reviewed_at"]):
            rejected.append(f"DATE {context}: fecha de revisión inválida")
        media = a["media"]
        if (a["kind"] == "media") != (media is not None):
            rejected.append(f"MEDIA {context}: metadatos de medio ausentes o en tipo incorrecto")
        if media:
            if media["transcript"]:
                resolve_ref(media["transcript"], "transcript", context)
            if media["mime"].startswith(("audio/", "video/")):
                if media["origin"] == "not_applicable" or not media["transcript"]:
                    rejected.append(f"MEDIA {context}: falta origen de voz o transcripción")
                if media["origin"] == "synthetic" and source["generation"] is None:
                    rejected.append(f"MEDIA {context}: voz sintética sin trazabilidad de generación")
                consent = {"package_id": manifest["package_id"], "package_version": manifest["package_version"],
                           "artifact_id": a["id"], "version": a["version"], "sha256": a["sha256"],
                           "evidence_ref": media["consent_evidence_ref"], "action": action}
                if media["origin"] == "human" and (not media["consent_evidence_ref"] or consent not in approvals.get("consents", [])):
                    quarantine.append(f"CONSENT {context}: uso de voz humana no demostrado")
    if total > 16 * 1024 * 1024:
        rejected.append("SIZE: total superior a 16 MiB")
    # Todo artefacto debe ser alcanzable desde las unidades, incluidos medios/transcripciones.
    reached = set()
    pending = [r["id"] for r in manifest["units"]]
    while pending:
        current = pending.pop()
        if current in reached or current not in by_id:
            continue
        reached.add(current)
        item = by_id[current]
        pending.extend(r["target"]["id"] for r in item["relations"])
        if item["media"] and item["media"]["transcript"]:
            pending.append(item["media"]["transcript"]["id"])
    if reached != set(by_id):
        rejected.append("REFERENCE: artefactos huérfanos fuera de las unidades")
    active, visited = set(), set()

    def has_cycle(artifact_id):
        if artifact_id in active:
            return True
        if artifact_id in visited or artifact_id not in by_id:
            return False
        active.add(artifact_id)
        a = by_id[artifact_id]
        targets = [r["target"]["id"] for r in a["relations"]]
        if a["media"] and a["media"]["transcript"]:
            targets.append(a["media"]["transcript"]["id"])
        cycle = any(has_cycle(t) for t in targets)
        active.remove(artifact_id)
        visited.add(artifact_id)
        return cycle

    if any(has_cycle(a["id"]) for a in artifacts):
        rejected.append("REFERENCE: ciclo de referencias no permitido")
    status = "rejected" if rejected else "quarantined" if quarantine else "accepted"
    return {"status": status, "reasons": rejected + quarantine}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("package_dir", type=Path)
    parser.add_argument("--action", choices=ACTIONS, default="consult")
    parser.add_argument("--purpose", choices=["practice", "assessment"], default="practice")
    parser.add_argument("--evidence-register", type=Path)
    args = parser.parse_args()
    try:
        root = args.package_dir.resolve()
        if (root / "manifest.json").is_symlink():
            raise ValueError("manifiesto enlazado no admitido")
        if args.evidence_register and args.evidence_register.resolve().is_relative_to(root):
            raise ValueError("el registro de confianza debe estar fuera del paquete")
        approvals = strict_json(args.evidence_register, 1024 * 1024) if args.evidence_register else None
        result = validate(root, strict_json(root / "manifest.json", 256 * 1024),
                          approvals, args.action, args.purpose)
    except (OSError, ValueError, TypeError, RecursionError, KeyError) as error:
        result = {"status": "rejected", "reasons": [f"INPUT: {error}"]}
    print(json.dumps(result, ensure_ascii=False, indent=2))
    return {"accepted": 0, "rejected": 1, "quarantined": 2}[result["status"]]


if __name__ == "__main__":
    raise SystemExit(main())
