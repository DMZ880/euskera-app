"""Kit de unidades personales · esquema v2.

Genera los artefactos JSON de una unidad `source_checked_personal` (manifiesto, ejercicios, soluciones,
variantes, rúbricas, unidad) y su dossier de fuentes a partir de una descripción declarativa (`UnitSpec`).
Sustituye al guion monolítico de D06 (evidencias/d06/create-unit.py, que se conserva congelado).

Lo que añade respecto a D06:
  * Tipos de actividad que el motor ya soporta y D06 no aprovechaba:
      write   español -> euskera, se teclea la frase completa      (sin acierto al azar)
      gloss   euskera -> español, se teclea la traducción          (sin acierto al azar)
      gap     huecos por palabra (varios huecos por tarea)         (sin acierto al azar)
      choice  elegir letra; solo como apoyo, con variantes y negativas automáticas
      review  respuesta abierta; el motor devuelve siempre `needs_review`
  * Variantes automáticas y documentadas (signo final, signos de apertura, tildes del español, texto de la opción).
  * Negativas explícitas (respuestas que se rechazan con justificación) en vez de dejar todo en `needs_review`.
  * Guarda de «euskera literal»: todo el euskera visible o aceptado debe aparecer en el corpus de las fuentes
    citadas. Lo que no cumple solo puede ir en una actividad `review` (estado needs_review).
  * Informe: acierto al azar por actividad y proporción de actividades tecleadas.

El resultado es determinista: ejecutar dos veces produce los mismos bytes (y por tanto los mismos SHA-256).
"""
from __future__ import annotations

import copy
import hashlib
import json
import re
import sys
import unicodedata
from dataclasses import dataclass, field
from pathlib import Path

PRACTICE_RES = Path('prototipo_b07n/desktop/src/main/resources/personal-practice')
PIN_FILE = Path('prototipo_b07n/shared/src/main/kotlin/eu/euskera/prototype/PersonalPracticePackages.kt')
KINDS = ('write', 'gloss', 'gap', 'choice', 'review')
TYPED_KINDS = ('write', 'gloss', 'gap', 'review')
PHASE_ORDER = ('PRACTICE', 'PRODUCTION', 'REVIEW')
MIN_TYPED_SHARE = 0.6
ID = re.compile(r'[a-z][a-z0-9_-]{0,63}')
_END = re.compile(r'[.?!]+$')


def encoded(value) -> bytes: return (json.dumps(value, ensure_ascii=False, indent=2) + '\n').encode('utf-8')
def sha(value: bytes) -> str: return hashlib.sha256(value).hexdigest()
def ref(prefix: str, key: str) -> dict: return dict(id=prefix + key, version='1.0.0')


# ---------------------------------------------------------------- variantes automáticas
def eu_variants(text: str) -> list[str]:
    """Euskera: la misma frase sin el signo final. No se inventa ninguna otra forma."""
    plain = _END.sub('', text).rstrip()
    return [plain] if plain and plain != text else []


def _unaccent(text: str) -> str:
    # Solo tildes agudas del español; se conservan ñ y ü.
    return unicodedata.normalize('NFC', unicodedata.normalize('NFD', text).replace('́', ''))


def es_variants(text: str) -> list[str]:
    """Español: sin ¿¡, sin signo final y/o sin tildes. Las tildes nunca se ignoran en el motor, de ahí la lista."""
    no_open = text.replace('¿', '').replace('¡', '')
    forms = [text, no_open, _END.sub('', text).rstrip(), _END.sub('', no_open).rstrip()]
    forms += [_unaccent(form) for form in forms]
    out: list[str] = []
    for form in forms:
        if form and form != text and form not in out:
            out.append(form)
    return out


def _literal_key(text: str) -> str:
    return re.sub(r'[.?!¿¡]+', '', unicodedata.normalize('NFC', text)).strip().lower()


# ---------------------------------------------------------------- descripción de la unidad
@dataclass
class Task:
    key: str
    kind: str
    phase: str
    label: str
    prompt: str
    answer: object                      # str, o list[str] (un elemento por hueco) en `gap`
    basis: str                          # por qué es correcta, citando la fuente
    sources: list
    shows: list = field(default_factory=list)      # euskera que aparece en la consigna (debe ser literal)
    options: dict = field(default_factory=dict)    # choice: letra -> texto
    options_lang: str = 'eu'
    slots: list = field(default_factory=list)      # gap: ids de hueco
    frames: list = field(default_factory=list)     # gap: frase con {} por hueco, para comprobar literalidad
    extra: list = field(default_factory=list)      # variantes aceptadas añadidas a mano (mismo tipo que `answer`)
    negatives: list = field(default_factory=list)  # respuestas rechazadas explícitamente (mismo tipo que `answer`)
    spanish_gloss_is_own: bool = False             # gloss: traducción propia, no literal de la fuente


@dataclass
class UnitSpec:
    prefix: str                         # p. ej. 'd06b.personal.places-write.'
    package_id: str
    title: str
    folder: str                         # carpeta de recursos, p. ej. 'personal-places-write'
    dossier: str                        # p. ej. 'personal-places-write-checks.json'
    unit_title: str
    objective: str
    situation_es: str
    input_es: str
    glossary: list                      # [(encabezado, [líneas en euskera literal])]
    tasks: list
    vocabulary: list                    # [(id, forma, significado)]
    sources: list                       # [dict(id, url, title, locator, checked_on, finding_es)]
    corpus: dict                        # id de fuente -> líneas literales en euskera
    origin_ref: str                     # ruta#ancla del documento de procedencia
    permission: str
    author: str
    generation_model: str
    generation_missing: list
    provenance_note: str
    rights_basis_es: str
    created_at: str = '2026-12-11T00:00:00Z'


# ---------------------------------------------------------------- respuestas por actividad
def _dedupe(rows, taken=()):
    seen = {tuple(parts) for parts, _ in taken}
    out = []
    for parts, why in rows:
        if tuple(parts) not in seen:
            seen.add(tuple(parts)); out.append((parts, why))
    return out


def answers_for(t: Task):
    """(soluciones, variantes, negativas); cada elemento es (partes, motivo)."""
    one = lambda v: [v] if isinstance(v, str) else list(v)
    if t.kind in ('write', 'gloss'):
        variants_of = eu_variants if t.kind == 'write' else es_variants
        reason = 'sin el signo final' if t.kind == 'write' else 'sin signos de apertura/cierre o sin tildes'
        solutions = [([t.answer], 'respuesta modelo')]
        variants = [([v], reason) for v in variants_of(t.answer)]
        for extra in t.extra:
            variants.append(([extra], 'variante aceptada'))
            variants += [([v], reason) for v in variants_of(extra)]
        negatives = []
        for n in t.negatives:
            negatives.append(([n], 'alternativa rechazada')); negatives += [([v], 'alternativa rechazada') for v in variants_of(n)]
    elif t.kind == 'gap':
        solutions = [(one(t.answer), 'respuesta modelo')]
        variants = [(one(e), 'variante aceptada') for e in t.extra]
        negatives = [(one(n), 'alternativa rechazada') for n in t.negatives]
    elif t.kind == 'choice':
        right = t.answer
        solutions = [([right], 'letra correcta')]
        variants, negatives = [], []
        for letter, text in t.options.items():
            texts = [text] + (eu_variants(text) if t.options_lang == 'eu' else [])
            if letter == right:
                variants += [([x], 'texto de la opción en lugar de la letra') for x in texts]
            else:
                negatives.append(([letter], 'opción incorrecta')); negatives += [([x], 'opción incorrecta') for x in texts]
    elif t.kind == 'review':
        solutions, variants, negatives = [([t.answer], 'modelo de comparación; no es solución única')], [], []
    else:
        raise ValueError(t.kind)
    variants = _dedupe(variants, solutions)
    negatives = _dedupe(negatives)      # solo entre sí: un choque con lo aceptado debe verse en validate(), no ocultarse
    return solutions, variants, negatives


def chance(t: Task) -> float:
    return 1 / len(t.options) if t.kind == 'choice' else 0.0


# ---------------------------------------------------------------- validación y informe
def validate(spec: UnitSpec) -> list[str]:
    errors: list[str] = []
    literal = {_literal_key(line) for lines in spec.corpus.values() for line in lines}
    def need_literal(text: str, where: str):
        if _literal_key(text) not in literal:
            errors.append(f'EUSKERA_NO_LITERAL {where}: «{text}» no aparece en el corpus de las fuentes')
    for _, lines in spec.glossary:
        for line in lines: need_literal(line, 'glosario')
    keys = [t.key for t in spec.tasks]
    if len(set(keys)) != len(keys) or not all(ID.fullmatch(k) for k in keys): errors.append('CLAVES_INVALIDAS')
    phases = [PHASE_ORDER.index(t.phase) if t.phase in PHASE_ORDER else -1 for t in spec.tasks]
    if -1 in phases or phases != sorted(phases) or set(phases) != {0, 1, 2}: errors.append('FASES: PRACTICE → PRODUCTION → REVIEW, las tres presentes y en orden')
    known = {s['id'] for s in spec.sources}
    for t in spec.tasks:
        where = t.key
        if t.kind not in KINDS: errors.append(f'{where}: tipo desconocido {t.kind}'); continue
        if t.phase == 'PRODUCTION' and t.kind != 'review': errors.append(f'{where}: PRODUCTION exige kind=review')
        if not t.sources or any(s not in known for s in t.sources): errors.append(f'{where}: fuentes no declaradas')
        if not t.basis.strip(): errors.append(f'{where}: falta la justificación')
        for text in t.shows: need_literal(text, where + ' (consigna)')
        if t.kind == 'gap':
            if len(t.slots) != len(t.frames) or not t.slots or len(t.answer) != len(t.slots) or not all(ID.fullmatch(s) for s in t.slots):
                errors.append(f'{where}: gap necesita slots, frames y answer del mismo tamaño')
            else:
                for filled, frame in zip(t.answer, t.frames): need_literal(frame.format(filled), where)
                for extra in t.extra:
                    for filled, frame in zip(extra, t.frames): need_literal(frame.format(filled), where + ' (variante)')
        elif t.kind == 'write':
            for text in [t.answer] + list(t.extra): need_literal(text, where)
        elif t.kind == 'choice':
            if t.answer not in t.options or len(t.options) < 2: errors.append(f'{where}: choice mal formada')
            if t.options_lang == 'eu':
                for text in t.options.values(): need_literal(text, where + ' (opción)')
        elif t.kind == 'gloss':
            if not t.shows: errors.append(f'{where}: gloss debe mostrar el euskera que se traduce (shows)')
        sol, var, neg = answers_for(t)
        if {tuple(p) for p, _ in neg} & ({tuple(p) for p, _ in sol} | {tuple(p) for p, _ in var}):
            errors.append(f'{where}: una negativa coincide con una respuesta aceptada')
    typed = sum(t.kind in TYPED_KINDS for t in spec.tasks) / max(1, len(spec.tasks))
    if typed < MIN_TYPED_SHARE: errors.append(f'TECLEADAS {typed:.0%} < {MIN_TYPED_SHARE:.0%}: demasiado «elegir letra»')
    return errors


def report(spec: UnitSpec) -> str:
    rows = []
    for t in spec.tasks:
        sol, var, neg = answers_for(t)
        rows.append(f'REPORT {t.key:<10} {t.kind:<6} {t.phase:<10} azar={chance(t):>4.0%} aceptadas={len(sol) + len(var):>2} (variantes={len(var)}) rechazadas={len(neg)}')
    typed = sum(t.kind in TYPED_KINDS for t in spec.tasks)
    rows.append(f'REPORT tecleadas={typed}/{len(spec.tasks)} elegir_letra={sum(t.kind == "choice" for t in spec.tasks)} '
                f'azar_medio={sum(chance(t) for t in spec.tasks) / len(spec.tasks):.0%} needs_review={sum(t.kind == "review" for t in spec.tasks)}')
    return '\n'.join(rows)


# ---------------------------------------------------------------- generación
def build(spec: UnitSpec, root: Path) -> tuple[str, str]:
    errors = validate(spec)
    if errors:
        raise SystemExit('UNIDAD_NO_VALIDA\n' + '\n'.join(errors))
    res = root / PRACTICE_RES
    out = res / spec.folder
    out.mkdir(exist_ok=True)
    if out.resolve().parent != res.resolve(): raise SystemExit('RUTA_FUERA_DE_RECURSOS')
    for stale in out.glob('*.json'): stale.unlink()      # solo dentro de la carpeta propia de la unidad
    template = json.loads((res / 'identity/manifest.json').read_bytes())
    P = spec.prefix
    artifacts, corrections = [], []

    def artifact(key, kind, body, relations=()):
        data = encoded(body)
        (out / (key + '.json')).write_bytes(data)
        a = copy.deepcopy(template['artifacts'][0])
        a.update(id=P + key, kind=kind, path=key + '.json', sha256=sha(data), bytes=len(data),
                 objective_ids=[P + 'reading'], relations=list(relations))
        a['source'].update(kind='generated_ai', locator=spec.origin_ref, authors=[spec.author])
        a['source']['generation'] = dict(model=spec.generation_model, revision=None, prompt_ref=spec.origin_ref,
                                         missing_evidence=list(spec.generation_missing))
        a['rights'].update(license_or_permission=spec.permission, evidence_ref=spec.origin_ref.split('#')[0] + '#permiso-y-limites')
        artifacts.append(a)

    rule = dict(id='declared-exact', version='1.0.0', unicode='NFC', case='ASCII_INSENSITIVE', spaces='TRIM_ASCII_SPACE', ignored_punctuation=[])
    for t in spec.tasks:
        key = t.key
        sol, var, rub = ref(P, key + '-solution'), ref(P, key + '-variant'), ref(P, key + '-rubric')
        solutions, variants, negatives = answers_for(t)
        def bodies(rows): return [dict(id='answer' + str(i), parts=parts, required_context={}) for i, (parts, _) in enumerate(rows)]
        shape = dict(type='gap', slot_ids=list(t.slots)) if t.kind == 'gap' else dict(type='translation')
        human = t.kind == 'review'
        artifact(key + '-solution', 'solution', dict(body_version='1.0.0', answers=bodies(solutions)))
        artifact(key + '-variant', 'variant', dict(body_version='1.0.0', answers=bodies(variants)))
        artifact(key + '-rubric', 'rubric', dict(body_version='1.0.0', mode='human_review' if human else 'declared_exact',
            criteria_es=['Práctica personal contrastada; sin revisión profesional.', 'Respuestas no cubiertas: pendientes (needs_review), sin penalización.'],
            uncertain_outcome='needs_review'))
        context = dict(purpose='personal_reading')
        artifact(key, 'exercise', dict(body_version='1.0.0', prompt_es=t.prompt, shape=shape, solutions=[sol], variants=[var],
                 rubric=rub, context=context, closed_answer_set=False, rule=rule),
                 [dict(role=role, target=r) for role, r in [('solution', sol), ('variant', var), ('rubric', rub)]])
        def definition_answers(rows, reference):
            return [dict(ref=dict(id=reference['id'] + ':answer' + str(i), version='1.0.0'), parts=parts, required_context={}, unsupported_constraints=[])
                    for i, (parts, _) in enumerate(rows)]
        definition = dict(contract_version='1.0.0', exercise=ref(P, key), shape=shape, solutions=definition_answers(solutions, sol),
            variants=definition_answers(variants, var), context=context,
            rule=dict(id=rule['id'], version=rule['version'], text={k: v for k, v in rule.items() if k not in ('id', 'version')}), closed_answer_set=False)
        fingerprint = sha(json.dumps(definition, ensure_ascii=False, sort_keys=True, separators=(',', ':')).encode('utf-8'))
        corrections.append(dict(exercise=ref(P, key), definition_sha256=fingerprint, explanation_es=t.basis, source_ids=list(t.sources),
            answers=[dict(parts=parts, source_ids=list(t.sources), basis_es=f'{t.basis} [{why}]') for parts, why in solutions + variants],
            rejected_responses=[parts for parts, _ in negatives],
            negative_basis_es=t.basis if negatives else 'Sin alternativas rechazadas: toda respuesta no declarada queda pendiente (needs_review).',
            automatic=not human))

    glossary = '\n\n'.join(head + '\n' + '\n'.join(lines) for head, lines in spec.glossary)
    steps = [dict(id='situation', phase='SITUATION', text_es=spec.situation_es, text_eu=None, exercise=None),
             dict(id='input', phase='INPUT', text_es=spec.input_es, text_eu=glossary, exercise=None)]
    steps += [dict(id=t.key, phase=t.phase, text_es=t.label, text_eu=None, exercise=ref(P, t.key)) for t in spec.tasks]
    vocabulary = [dict(id=i, step_id='input', form=form, lemma=None, category=None, senses=[dict(id=i, meaning_es=meaning)])
                  for i, form, meaning in spec.vocabulary]
    artifact('unit', 'unit', dict(body_version='1.0.0', title_es=spec.unit_title, steps=steps, vocabulary=vocabulary),
             [dict(role='exercise', target=ref(P, t.key)) for t in spec.tasks])
    manifest = {k: v for k, v in template.items() if k != 'artifacts'}
    manifest.update(package_id=spec.package_id, created_at=spec.created_at, title=spec.title,
        objectives=[dict(id=P + 'reading', description=spec.objective, skills=['reading'])], units=[ref(P, 'unit')], artifacts=artifacts)
    (out / 'manifest.json').write_bytes(encoded(manifest))
    dossier = dict(profile_version='source-checked-personal-1', package=dict(id=manifest['package_id'], version='1.0.0'),
        manifest_sha256=sha((out / 'manifest.json').read_bytes()), status='source_checked_personal', professional_review=False,
        provenance_note=spec.provenance_note, rights_basis_es=spec.rights_basis_es, sources=spec.sources, corrections=corrections)
    (res / spec.dossier).write_bytes(encoded(dossier))
    return dossier['manifest_sha256'], sha(encoded(dossier))


def check_pin(root: Path, spec: UnitSpec, manifest_sha: str, dossier_sha: str) -> bool:
    """Compara con la lista de autorización del anfitrión (PersonalPracticePackages.kt)."""
    text = (root / PIN_FILE).read_text(encoding='utf-8')
    m = re.search(r'PersonalPackagePin\("' + re.escape(spec.folder) + r'/", "' + re.escape(spec.dossier) + r'", "([0-9a-f]{64})", "([0-9a-f]{64})"\)', text)
    return bool(m) and m.group(1) == manifest_sha and m.group(2) == dossier_sha


def run(spec: UnitSpec, root: Path) -> None:
    manifest_sha, dossier_sha = build(spec, root)
    print(report(spec))
    print('MANIFEST_SHA=' + manifest_sha)
    print('DOSSIER_SHA=' + dossier_sha)
    ok = check_pin(root, spec, manifest_sha, dossier_sha)
    print('PIN=' + ('OK' if ok else 'DESACTUALIZADO: copia los dos SHA en PersonalPracticePackages.kt'))
    if not ok and '--strict' in sys.argv: raise SystemExit(1)
