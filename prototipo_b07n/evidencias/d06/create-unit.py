"""Reproduce only D06 original personal content. Host authorization pins stay separate."""
from pathlib import Path
import copy
import hashlib
import json

ROOT = Path(__file__).resolve().parents[3]
RES = ROOT / 'prototipo_b07n/desktop/src/main/resources/personal-practice'
OUT = RES / 'personal-places'
OUT.mkdir(exist_ok=True)
P = 'd06.personal.places.'

def encoded(value): return (json.dumps(value, ensure_ascii=False, indent=2) + '\n').encode('utf-8')
def sha(value): return hashlib.sha256(value).hexdigest()
def ref(key): return dict(id=P + key, version='1.0.0')
def write(path, value): path.write_bytes(encoded(value))

# Basque text is limited to lines that appear in the cited public documents (no invented dialogue).
glossary = ('Hizketan · Kalean galdezka\nNon dago posta bulego bat?\nNon dago liburudenda bat?\nNon dago udaletxea?\n'
            'Hurbil dago?\nUrrun dago?\nHurrengo kalean eskuinetara hartu.\nHurrengo kalean ezkerretara hartu.\nBeti zuzen!\n\n'
            'AISA 2 · Juliana udaletxean\nJuliana udaletxera doa.\nJuliana udaletxean dago.')
# key, phase, label, instruction, solutions, variants, explicit negatives, explanation, sources
tasks = [
 ('ask', 'PRACTICE', '1 · Preguntar por la oficina de correos',
  'Quieres preguntar dónde hay una oficina de correos. Escribe una letra.\nA: Non dago posta bulego bat?\nB: Non dago liburudenda bat?',
  ['A'], [], ['B'], 'Hizketan, apartado «Kalean galdezka», da Non dago posta bulego bat? para la oficina de correos y Non dago liburudenda bat? para la librería. Cambia el lugar, no la estructura Non dago ...?', ['STREET']),
 ('meaning', 'PRACTICE', '2 · Entender una pregunta de lugar',
  'Lee: Non dago udaletxea?\n¿Qué significa? Escribe una letra.\nA: ¿Dónde está el ayuntamiento?\nB: ¿Está lejos el ayuntamiento?',
  ['A'], [], ['B'], 'Hizketan da Non dago udaletxea? como pregunta por el ayuntamiento (en la tabla, «Wo ist das Rathaus?»). La pregunta por la distancia es otra: Urrun dago?', ['STREET']),
 ('direction', 'PRACTICE', '3 · Hacia dónde ir',
  'Lee: Hurrengo kalean eskuinetara hartu.\nSegún Hizketan, es la indicación de tomar la próxima calle hacia un lado. ¿Hacia cuál? Escribe una letra.\nA: derecha\nB: izquierda',
  ['A'], [], ['B'], 'Hizketan da Hurrengo kalean eskuinetara/ezkerretara hartu para tomar la próxima calle a la derecha/izquierda, en ese orden: eskuinetara es derecha y ezkerretara izquierda. En esta unidad se usa solo la frase de la tabla.', ['STREET']),
 ('question', 'PRACTICE', '4 · Preguntar por otro lugar',
  'Estás en una plaza y buscas el ayuntamiento. Escribe la pregunta completa: Non dago udaletxea?\nPuedes omitir el signo final; no cambies el orden en esta práctica del modelo.',
  ['Non dago udaletxea?'], ['Non dago udaletxea'], [], 'Non dago udaletxea? es el modelo de Hizketan para preguntar por el ayuntamiento. La variante omite solo el signo final. Otras formulaciones quedan pendientes: no se afirma que sean incorrectas.', ['STREET']),
 ('distance', 'PRACTICE', '5 · Preguntar si está lejos',
  'Ya sabes dónde está el lugar y quieres saber si está lejos. Escribe una letra.\nA: Hurbil dago?\nB: Urrun dago?',
  ['B'], [], ['A'], 'Hizketan separa Hurbil dago? (¿está cerca?) y Urrun dago? (¿está lejos?). Son preguntas opuestas, no intercambiables.', ['STREET']),
 ('state', 'PRACTICE', '6 · Estar o ir',
  'Lee las dos frases de AISA 2:\nJuliana udaletxera doa.\nJuliana udaletxean dago.\n¿Cuál dice que Juliana ya está en el ayuntamiento? Escribe una letra.\nA: Juliana udaletxera doa.\nB: Juliana udaletxean dago.',
  ['B'], [], ['A'], 'AISA 2, p.42, traduce Juliana udaletxera doa como «Juliana va al ayuntamiento» y Juliana udaletxean dago como «Juliana está en el ayuntamiento». El final -ra/-an cambia entre ir y estar; no se generaliza a otras palabras en esta unidad.', ['AISA']),
 ('write', 'PRODUCTION', '7 · Tu pregunta escrita',
  'Escribe en euskera una pregunta para saber dónde está un lugar y otra para saber si está cerca o lejos. Usa solo los modelos de la tabla (cambia el lugar por uno de los modelos). No incluyas direcciones ni datos personales reales.\nLa producción libre siempre queda pendiente de revisión; podrás continuar. Al compararla, comprueba: ¿empieza por Non dago? ¿hay Hurbil dago? o Urrun dago?',
  ['Non dago liburudenda bat? Hurbil dago?'], [], [],
  'Modelo de comparación, no solución única: combina dos fórmulas de Hizketan. Incluso si coincide, queda needs_review. Se comprueba que el escrito se guarda, no su corrección lingüística ni un nivel.', ['STREET']),
 ('transfer', 'REVIEW', '8 · Otra indicación',
  'Has preguntado Non dago liburudenda bat? y te responden: Hurrengo kalean ezkerretara hartu.\nElige la ficha que conserva el lugar y la dirección. Escribe una letra.\nA: liburudenda · eskuinetara\nB: liburudenda · ezkerretara\nC: posta bulego · ezkerretara',
  ['B'], [], ['A', 'C'], 'B conserva el lugar (liburudenda) y la dirección (ezkerretara). A cambia la dirección y C cambia el lugar. Usa las fórmulas de Hizketan con otro lugar y otra dirección que en la práctica guiada. Es práctica visible de transferencia, no banco reservado ni evidencia competente de dominio.', ['STREET'])
]
template = json.loads((RES / 'identity/manifest.json').read_bytes())
artifacts, corrections = [], []

def artifact(key, kind, body, relations=()):
    data = encoded(body)
    (OUT / (key + '.json')).write_bytes(data)
    a = copy.deepcopy(template['artifacts'][0])
    a.update(id=P+key, kind=kind, path=key+'.json', sha256=sha(data), bytes=len(data),
             objective_ids=[P+'reading'], relations=list(relations))
    a['source']['locator'] = 'contenido_personal_d06/ORIGEN_PERSONAL.md#encargo-y-procedencia'
    a['source']['generation']['prompt_ref'] = a['source']['locator']
    a['rights'].update(license_or_permission='encargo-original-uso-personal-d06-2026-12-11',
                       evidence_ref='contenido_personal_d06/ORIGEN_PERSONAL.md#permiso-y-limites')
    artifacts.append(a)

rule = dict(id='declared-exact', version='1.0.0', unicode='NFC', case='ASCII_INSENSITIVE', spaces='TRIM_ASCII_SPACE', ignored_punctuation=[])
for key, phase, label, prompt, solutions, variants, negatives, basis, source_ids in tasks:
    sol, var, rub = ref(key+'-solution'), ref(key+'-variant'), ref(key+'-rubric')
    def answers(values): return [dict(id='answer'+str(i), parts=[a], required_context={}) for i, a in enumerate(values)]
    artifact(key+'-solution', 'solution', dict(body_version='1.0.0', answers=answers(solutions)))
    artifact(key+'-variant', 'variant', dict(body_version='1.0.0', answers=answers(variants)))
    artifact(key+'-rubric', 'rubric', dict(body_version='1.0.0', mode='human_review' if phase=='PRODUCTION' else 'declared_exact',
        criteria_es=['Práctica personal contrastada; sin revisión profesional.', 'Respuestas no cubiertas: pendientes, sin penalización.'], uncertain_outcome='needs_review'))
    context = dict(purpose='personal_reading')
    artifact(key, 'exercise', dict(body_version='1.0.0', prompt_es=prompt, shape=dict(type='translation'),
        solutions=[sol], variants=[var], rubric=rub, context=context, closed_answer_set=False, rule=rule),
        [dict(role=role, target=r) for role, r in [('solution',sol), ('variant',var), ('rubric',rub)]])
    def definition_answers(values, reference):
        return [dict(ref=dict(id=reference['id']+':answer'+str(i), version='1.0.0'), parts=[a], required_context={}, unsupported_constraints=[]) for i,a in enumerate(values)]
    definition = dict(contract_version='1.0.0', exercise=ref(key), shape=dict(type='translation'),
        solutions=definition_answers(solutions, sol), variants=definition_answers(variants, var), context=context,
        rule=dict(id=rule['id'], version=rule['version'], text={k:v for k,v in rule.items() if k not in ('id','version')}), closed_answer_set=False)
    fingerprint = sha(json.dumps(definition, ensure_ascii=False, sort_keys=True, separators=(',',':')).encode('utf-8'))
    corrections.append(dict(exercise=ref(key), definition_sha256=fingerprint, explanation_es=basis, source_ids=source_ids,
        answers=[dict(parts=[a], source_ids=source_ids, basis_es=basis) for a in solutions+variants],
        rejected_responses=[[a] for a in negatives], negative_basis_es=basis, automatic=phase!='PRODUCTION'))

steps = [
 dict(id='situation', phase='SITUATION', text_es='Lugares y servicios · Objetivo: preguntar dónde está un lugar y entender una indicación sencilla. Todo el euskera de esta unidad es literal de documentos públicos citados; no hay diálogos inventados. A1 propuesto; práctica personal sin revisión profesional. Antes: nombre y residencia. Después: horarios, compras y rutinas. Trabajaremos lectura, modelos escritos y una producción pendiente; no hay audio ni evaluación oral.', text_eu=None, exercise=None),
 dict(id='input', phase='INPUT', text_es='Lee las fórmulas. Non dago ...?: ¿dónde está/hay ...? Posta bulego: oficina de correos. Hurrengo kalean eskuinetara/ezkerretara hartu: toma la próxima calle a la derecha/izquierda. Juliana udaletxera doa: Juliana va al ayuntamiento; Juliana udaletxean dago: Juliana está en el ayuntamiento. Hurbil dago?: ¿está cerca? Urrun dago?: ¿está lejos? Beti zuzen!: ¡siempre recto! Aprende estas fórmulas completas; no construyas otras por tu cuenta todavía. Puedes guardar las expresiones como tarjetas.', text_eu=glossary, exercise=None)]
steps += [dict(id=k, phase=phase, text_es=label, text_eu=None, exercise=ref(k)) for k,phase,label,*_ in tasks]
vocabulary = [dict(id=id, step_id='input', form=form, lemma=None, category=None, senses=[dict(id=id, meaning_es=meaning)])
    for id,form,meaning in [('where','Non dago','¿dónde está/hay…?; en Non dago posta bulego bat?, pregunta por un lugar'), ('right','eskuinetara','hacia la derecha; en Hurrengo kalean eskuinetara hartu'), ('near','Hurbil dago','¿está cerca?; en Hurbil dago?, pregunta por la distancia'), ('is','udaletxean dago','está en el ayuntamiento; en Juliana udaletxean dago')]]
artifact('unit', 'unit', dict(body_version='1.0.0', title_es='Lugares y servicios · práctica A1 propuesta', steps=steps, vocabulary=vocabulary),
         [dict(role='exercise', target=ref(t[0])) for t in tasks])
m = {k:v for k,v in template.items() if k!='artifacts'}
m.update(package_id='euskera.personal.lugares', created_at='2026-12-11T00:00:00Z', title='Lugares y servicios · práctica personal',
         objectives=[dict(id=P+'reading', description='Comprender preguntas de lugar y direcciones sencillas y seleccionar datos de un diálogo nuevo; A1 propuesto. Escritura libre pendiente; escucha, oral e interacción real ausentes.', skills=['reading'])], units=[ref('unit')], artifacts=artifacts)
write(OUT/'manifest.json', m)
def source(id, url, title, locator, finding):
    return dict(id=id, url=url, title=title, locator=locator, checked_on='2026-12-11', finding_es=finding)
sources = [
 source('STREET', 'https://www.euskadi.eus/appcont/hiztegiaeusale/aa18a/laguntza/hizketan.pdf#page=3', 'Eusko Jaurlaritza · Hizketan', 'PDF3, 3) KALEAN GALDEZKA', 'Tabla bilingüe euskera-alemán con Non dago posta bulego bat?, Non dago liburudenda bat?, Non dago udaletxea?, Hurbil dago?, Urrun dago?, Hurrengo kalean eskuinetara/ezkerretara hartu y Beti zuzen! Consulta de texto del PDF descargado el 11/12/2026; el glosario es alemán y la traducción al español es propia. No valida cualquier sustitución o flexión. No se incorpora la hoja.'),
 source('AISA', 'https://www.ikasbil.eus/documents/20928/15578219/2-IKASLE_2.pdf#page=12', 'HABE · AISA 2 · Lehen eskola eguna', 'p.42, PDF12: D ATAZA, Juliana udaletxean', 'Frases Juliana udaletxera doa («va al ayuntamiento») y Juliana udaletxean dago («está en el ayuntamiento») con traducción oficial al español en la misma página. Texto del PDF descargado el 11/12/2026. Respalda solo estas dos frases, no una regla general de casos.')]
d = dict(profile_version='source-checked-personal-1', package=dict(id=m['package_id'],version='1.0.0'), manifest_sha256=sha((OUT/'manifest.json').read_bytes()), status='source_checked_personal', professional_review=False,
    provenance_note='Unidad original generada por Claude Sonnet 5.5, por encargo del 11/12/2026 de ampliar el contenido A1/A2 (Lugares y servicios, D06). A1 propuesto; contraste documental sin revisor profesional.',
    rights_basis_es='Encargo del 11/12/2026 para crear e integrar la siguiente unidad original de uso personal. Tareas y explicaciones originales; fuentes consultadas/enlazadas, sin incorporar PDF, audio, imágenes o cursos externos. Sin permiso de distribución pública.', sources=sources, corrections=corrections)
write(RES/'personal-places-checks.json', d)
print('MANIFEST_SHA='+d['manifest_sha256'])
print('DOSSIER_SHA='+sha(encoded(d)))
