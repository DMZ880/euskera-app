"""Reproduce only D05 original personal content. Host authorization pins stay separate."""
from pathlib import Path
import copy
import hashlib
import json

ROOT = Path(__file__).resolve().parents[3]
RES = ROOT / 'prototipo_b07n/desktop/src/main/resources/personal-practice'
OUT = RES / 'personal-data'
OUT.mkdir(exist_ok=True)
P = 'd05.personal.data.'

def encoded(value): return (json.dumps(value, ensure_ascii=False, indent=2) + '\n').encode('utf-8')
def sha(value): return hashlib.sha256(value).hexdigest()
def ref(key): return dict(id=P + key, version='1.0.0')
def write(path, value): path.write_bytes(encoded(value))

dialogue = ('Leire: Kaixo! Nola duzu izena?\nIker: Iker dut izena. Eta zu?\n'
            'Leire: Leire dut izena. Non bizi zara?\nIker: Gasteizen bizi naiz. Eta zu?\n'
            'Leire: Zarautzen bizi naiz.')
new_dialogue = ('June: Kaixo! Nola duzu izena?\nUnai: Unai dut izena. Eta zu?\n'
                'June: June dut izena. Non bizi zara?\nUnai: Zarautzen bizi naiz. Eta zu?\n'
                'June: Gasteizen bizi naiz.')
# key, phase, label, instruction, solutions, variants, explicit negatives, explanation, sources
tasks = [
 ('name', 'PRACTICE', '1 · Reconocer la pregunta del nombre',
  'Quieres preguntar cómo se llama alguien. Escribe una letra.\nA: Nola duzu izena?\nB: Non bizi zara?',
  ['A'], [], ['B'], 'A pregunta el nombre; B pregunta el lugar de residencia. Bai, esan?, p.128, separa ambas funciones. No son preguntas intercambiables.', ['NAME']),
 ('person', 'PRACTICE', '2 · Identificar a quien responde',
  dialogue + '\n\n¿Quién responde a la primera pregunta? Escribe solo su nombre.',
  ['Iker'], [], ['Leire'], 'Iker es quien contesta a la primera pregunta en el diálogo original. Leire es quien la formula. Los nombres y los turnos son datos ficticios del texto.', ['NAME', 'BAGOAZ']),
 ('place', 'PRACTICE', '3 · Distinguir las dos residencias',
  dialogue + '\n\n¿Dónde vive Iker? Escribe el nombre de la ciudad, solo o con la terminación que aparece en el texto.',
  ['Gasteiz'], ['Gasteizen'], ['Zarautz', 'Zarautzen'], 'Iker dice Gasteizen bizi naiz. Se admite Gasteiz como nombre de ciudad y Gasteizen como forma contextual. Zarautz es la residencia de Leire. AISA, p.34, documenta Gasteizen y Zarautzen con bizi naiz/bizi da. No se generaliza una regla de sufijos a cualquier topónimo.', ['AISA', 'PHRASES']),
 ('question', 'PRACTICE', '4 · Pedir el dato que falta',
  'Ya sabes el nombre. Ahora necesitas saber dónde vive la persona. Escribe la pregunta completa: Non bizi zara?\nPuedes omitir el signo final; no cambies el orden en esta práctica del modelo.',
  ['Non bizi zara?'], ['Non bizi zara'], [], 'El modelo Non bizi zara? solicita la residencia (Bai, esan?, p.128). La variante omite solo el signo final. Otras formulaciones quedan pendientes: no se afirma que sean incorrectas.', ['NAME', 'PHRASES']),
 ('reply', 'PRACTICE', '5 · Responder con un modelo',
  'Representas a Iker y vives en Gasteiz. Responde a Non bizi zara? usando el modelo Gasteizen bizi naiz.\nEscribe la frase; el punto final es opcional.',
  ['Gasteizen bizi naiz.'], ['Gasteizen bizi naiz'], [], 'Gasteizen bizi naiz expresa que yo vivo en Gasteiz. AISA, p.34, presenta este modelo con traducción española. Solo se contrasta este repertorio; otras respuestas quedan pendientes, sin penalización.', ['AISA', 'PHRASES']),
 ('write', 'PRODUCTION', '6 · Tu intercambio escrito',
  'Imagina que conoces a alguien en un grupo nuevo. Escribe un intercambio breve: pregunta su nombre, responde con un nombre inventado, pregunta dónde vive y responde. Puedes usar los modelos anteriores. No incluyas domicilio ni datos personales reales.\nLa producción libre siempre queda pendiente de revisión; podrás continuar. Al compararla, comprueba: ¿hay pregunta y respuesta de nombre? ¿hay pregunta y respuesta de residencia?',
  ['Nola duzu izena? Maialen dut izena. Non bizi zara? Gasteizen bizi naiz.'], [], [],
  'Modelo de comparación, no solución única: Nola duzu izena? Maialen dut izena. Non bizi zara? Gasteizen bizi naiz. Incluso si coincide, queda needs_review. Se comprueba que el escrito se guarda, no su corrección lingüística ni un nivel.', ['NAME', 'PHRASES', 'AISA']),
 ('transfer', 'REVIEW', '7 · Otra pareja, datos nuevos',
  new_dialogue + '\n\nDebes preparar una ficha para UNAI. Elige la única ficha que conserva su nombre y residencia. Escribe una letra.\nA: June · Gasteiz\nB: Unai · Gasteiz\nC: Unai · Zarautz',
  ['C'], [], ['A', 'B'], 'C corresponde a Unai: responde Unai dut izena y Zarautzen bizi naiz. A pertenece a June; B mezcla el nombre de Unai con la residencia de June. Los datos cambian respecto al diálogo guiado. Es práctica visible de transferencia, no banco reservado ni evidencia competente de dominio.', ['NAME', 'PHRASES', 'AISA'])
]
template = json.loads((RES / 'identity/manifest.json').read_bytes())
artifacts, corrections = [], []

def artifact(key, kind, body, relations=()):
    data = encoded(body)
    (OUT / (key + '.json')).write_bytes(data)
    a = copy.deepcopy(template['artifacts'][0])
    a.update(id=P+key, kind=kind, path=key+'.json', sha256=sha(data), bytes=len(data),
             objective_ids=[P+'reading'], relations=list(relations))
    a['source']['locator'] = 'contenido_personal_d05/ORIGEN_PERSONAL.md#encargo-y-procedencia'
    a['source']['generation']['prompt_ref'] = a['source']['locator']
    a['rights'].update(license_or_permission='encargo-original-uso-personal-d05-2026-12-08',
                       evidence_ref='contenido_personal_d05/ORIGEN_PERSONAL.md#permiso-y-limites')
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
 dict(id='situation', phase='SITUATION', text_es='Nombre y residencia · Objetivo: pedir datos sencillos y completar una ficha de otra persona. A1 propuesto; práctica personal sin revisión profesional. Antes: la presentación inicial. Después: lugares y necesidades cotidianas. Nombres y datos ficticios. Trabajaremos lectura, modelos escritos y una producción pendiente; no hay audio ni evaluación oral.', text_eu=None, exercise=None),
 dict(id='input', phase='INPUT', text_es='Lee el diálogo. Nola duzu izena?: ¿cómo te llamas? Nombre + dut izena: me llamo… Non bizi zara?: ¿dónde vives? Lugar + bizi naiz: vivo en… Gasteizen corresponde a Gasteiz; Zarautzen, a Zarautz. Aprende estas formas dentro de la frase; no añadas -n automáticamente a cualquier palabra. Eta zu?: ¿y tú? No confundas dónde vive alguien con de dónde es. Puedes guardar las expresiones como tarjetas.', text_eu=dialogue, exercise=None)]
steps += [dict(id=k, phase=phase, text_es=label, text_eu=None, exercise=ref(k)) for k,phase,label,*_ in tasks]
vocabulary = [dict(id=id, step_id='input', form=form, lemma=None, category=None, senses=[dict(id=id, meaning_es=meaning)])
    for id,form,meaning in [('name','izena','el nombre; en Nola duzu izena?, pregunta cómo te llamas'), ('where','Non','dónde; en Non bizi zara?, pregunta dónde vives'), ('live','bizi naiz','vivo; primera persona en Gasteizen bizi naiz')]]
artifact('unit', 'unit', dict(body_version='1.0.0', title_es='Nombre y residencia · práctica A1 propuesta', steps=steps, vocabulary=vocabulary),
         [dict(role='exercise', target=ref(t[0])) for t in tasks])
m = {k:v for k,v in template.items() if k!='artifacts'}
m.update(package_id='euskera.personal.datos', created_at='2026-12-08T00:00:00Z', title='Nombre y residencia · práctica personal',
         objectives=[dict(id=P+'reading', description='Comprender preguntas de nombre y residencia y seleccionar datos de un diálogo nuevo; A1 propuesto. Escritura libre pendiente; escucha, oral e interacción real ausentes.', skills=['reading'])], units=[ref('unit')], artifacts=artifacts)
write(OUT/'manifest.json', m)
def source(id, url, title, locator, finding):
    return dict(id=id, url=url, title=title, locator=locator, checked_on='2026-12-08', finding_es=finding)
sources = [
 source('NAME', 'https://www.ikasbil.eus/documents/20928/15491399/4-%20Bai%2C%20esan-%20-%20Ikaslearena.pdf#page=28', 'HABE · Bai, esan? · datos del cliente', 'p.128, PDF28, Unitatearen laburpena: IZENA GALDETZEKO / HELBIDEA GALDETZEKO', 'Tabla bilingüe: distingue la pregunta del nombre de la pregunta de residencia. Consulta de texto; render PDF de esta fuente no disponible en la herramienta. No se incorpora la hoja.'),
 source('PHRASES', 'https://www.euskadi.eus/appcont/hiztegiaeusale/aa18a/laguntza/hizketan.pdf#page=2', 'Eusko Jaurlaritza · Hizketan', 'PDF2, 1) ELKAR EZAGUTZEA, filas del nombre y residencia', 'Documenta las preguntas y los patrones nombre + dut izena y lugar + (-n) bizi naiz; también Eta zu? No valida cualquier sustitución o flexión. Consulta de texto; render no disponible.'),
 source('AISA', 'https://www.ikasbil.eus/documents/20928/15578219/2-IKASLE_2.pdf#page=3', 'HABE · AISA 2 · Lehen eskola eguna', 'p.34, PDF3: LAN-EGITASMOA; p.35/PDF4: itinerario', 'Explicación bilingüe de presentación, Gasteizen bizi naiz y residencia de Juliana en Zarautz. El itinerario incluye relacionar preguntas y respuestas. Respalda esos lugares y la tarea comunicativa, no un curso completo ni corrección libre.'),
 source('BAGOAZ', 'https://www.ikasbil.eus/documents/20928/15578709/A1E01i.pdf/0502112b-830e-4207-b1af-ea4a53bfd4bb#page=2', 'HABE · Bagoaz A1E01 · guía', 'PDF1 objetivos y PDF2, §3.1–3.3', 'Referencia A1 para presentarse, preguntar identidad/residencia y practicar intercambios. Texto y render PDF2 consultados. Orienta nivel propuesto; no aporta revisión profesional de esta unidad.')]
d = dict(profile_version='source-checked-personal-1', package=dict(id=m['package_id'],version='1.0.0'), manifest_sha256=sha((OUT/'manifest.json').read_bytes()), status='source_checked_personal', professional_review=False,
    provenance_note='Unidad original generada por Codex, familia GPT-6 (revisión no expuesta), por encargo del 08/12/2026 de continuar el informe, D04/D05. A1 propuesto; contraste documental sin revisor profesional.',
    rights_basis_es='Encargo para crear e integrar la siguiente unidad original de uso personal según el informe. Diálogos ficticios, tareas y explicaciones originales; fuentes consultadas/enlazadas, sin incorporar PDF, audio, imágenes o cursos externos. Sin permiso de distribución pública.', sources=sources, corrections=corrections)
write(RES/'personal-data-checks.json', d)
print('MANIFEST_SHA='+d['manifest_sha256'])
print('DOSSIER_SHA='+sha(encoded(d)))
