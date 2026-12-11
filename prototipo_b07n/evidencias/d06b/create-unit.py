"""D06b · Lugares y servicios: escribir y reforzar. Plantilla del esquema v2 (ver evidencias/unit_kit).

Uso, desde la raíz del repositorio:   python -I prototipo_b07n/evidencias/d06b/create-unit.py [--strict]
Para una unidad nueva: copiar este archivo, cambiar prefijos/carpetas/fuentes/actividades y su ORIGEN_PERSONAL.md.
Todo el euskera sale del corpus de `CORPUS` (líneas literales de las fuentes); el kit rechaza cualquier otro.
"""
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'unit_kit'))
from unit_kit import Task, UnitSpec, run  # noqa: E402

ROOT = Path(__file__).resolve().parents[3]

# Fuentes: las mismas dos de D06 (consultadas el 11/12/2026). No se incorpora ningún archivo de terceros.
SOURCES = [
 dict(id='STREET', url='https://www.euskadi.eus/appcont/hiztegiaeusale/aa18a/laguntza/hizketan.pdf#page=3', title='Eusko Jaurlaritza · Hizketan',
      locator='PDF3, 3) KALEAN GALDEZKA', checked_on='2026-12-11',
      finding_es='Tabla bilingüe euskera-alemán con Non dago posta bulego bat?, Non dago liburudenda bat?, Non dago udaletxea?, Hurbil dago?, Urrun dago?, Hurrengo kalean eskuinetara/ezkerretara hartu y Beti zuzen! Consulta de texto del PDF descargado el 11/12/2026 (la de D06; no se ha vuelto a descargar para D06b); el glosario es alemán y la traducción al español es propia. No valida cualquier sustitución o flexión. No se incorpora la hoja.'),
 dict(id='AISA', url='https://www.ikasbil.eus/documents/20928/15578219/2-IKASLE_2.pdf#page=12', title='HABE · AISA 2 · Lehen eskola eguna',
      locator='p.42, PDF12: D ATAZA, Juliana udaletxean', checked_on='2026-12-11',
      finding_es='Frases Juliana udaletxera doa («va al ayuntamiento») y Juliana udaletxean dago («está en el ayuntamiento») con traducción oficial al español en la misma página. Texto del PDF descargado el 11/12/2026 (el de D06). Respalda solo estas dos frases, no una regla general de casos.')]

# Corpus de euskera literal: la barra «eskuinetara/ezkerretara» de la tabla se lee como dos frases, una por lado (igual que en D06).
CORPUS = dict(
 STREET=['Non dago posta bulego bat?', 'Non dago liburudenda bat?', 'Non dago udaletxea?', 'Hurbil dago?', 'Urrun dago?',
         'Hurrengo kalean eskuinetara hartu.', 'Hurrengo kalean ezkerretara hartu.', 'Beti zuzen!'],
 AISA=['Juliana udaletxera doa.', 'Juliana udaletxean dago.'])

HIZKETAN = 'Hizketan, apartado «Kalean galdezka»'
AISA = 'AISA 2, p.42'
NOTE_OWN = ' La traducción al español es propia (la tabla es euskera-alemán).'
NOTE_ORDER = ' En la tabla, eskuinetara/ezkerretara van en ese orden: derecha / izquierda.'
FREE = 'Modelo de comparación, no solución única: combina dos fórmulas de Hizketan. Incluso si coincide, queda needs_review. Se comprueba que el escrito se guarda, no su corrección lingüística ni un nivel.'
WRITE = 'Escríbelo de memoria; puedes omitir el signo final.'

def place(name_eu, name_es, other):
    return f'{HIZKETAN}, da {name_eu} para preguntar por {name_es}. {other} Solo cambia el lugar, no la estructura Non dago ...? Se acepta la misma frase sin el signo final.'

TASKS = [
 Task('write-post', 'write', 'PRACTICE', '1 · Escribe: oficina de correos',
      f'Buscas una oficina de correos. Escribe en euskera la pregunta «¿Dónde hay una oficina de correos?». {WRITE}',
      'Non dago posta bulego bat?', place('Non dago posta bulego bat?', 'la oficina de correos', 'Non dago liburudenda bat? (librería) y Non dago udaletxea? (ayuntamiento) son otras preguntas.'),
      ['STREET'], negatives=['Non dago liburudenda bat?', 'Non dago udaletxea?']),
 Task('write-book', 'write', 'PRACTICE', '2 · Escribe: librería',
      f'Ahora buscas una librería. Escribe en euskera «¿Dónde hay una librería?». {WRITE}',
      'Non dago liburudenda bat?', place('Non dago liburudenda bat?', 'la librería', 'Non dago posta bulego bat? (oficina de correos) es otra pregunta.'),
      ['STREET'], negatives=['Non dago posta bulego bat?']),
 Task('gloss-far', 'gloss', 'PRACTICE', '3 · Entiende: Urrun dago?',
      'Lee: Urrun dago?\nEscribe en español qué se pregunta, con una frase corta.',
      '¿Está lejos?', f'{HIZKETAN}, separa Hurbil dago? (¿está cerca?) y Urrun dago? (¿está lejos?). Son preguntas opuestas, no intercambiables.' + NOTE_OWN,
      ['STREET'], shows=['Urrun dago?'], extra=['¿Queda lejos?'], negatives=['¿Está cerca?'], spanish_gloss_is_own=True),
 Task('gloss-near', 'gloss', 'PRACTICE', '4 · Entiende: Hurbil dago?',
      'Lee: Hurbil dago?\nEscribe en español qué se pregunta, con una frase corta.',
      '¿Está cerca?', f'{HIZKETAN}, separa Hurbil dago? (¿está cerca?) y Urrun dago? (¿está lejos?). Son preguntas opuestas, no intercambiables.' + NOTE_OWN,
      ['STREET'], shows=['Hurbil dago?'], extra=['¿Queda cerca?'], negatives=['¿Está lejos?'], spanish_gloss_is_own=True),
 Task('write-left', 'write', 'PRACTICE', '5 · Escribe: a la izquierda',
      f'Te indican cómo seguir. Escribe en euskera «Toma la próxima calle a la izquierda». {WRITE}',
      'Hurrengo kalean ezkerretara hartu.', f'{HIZKETAN}, da Hurrengo kalean eskuinetara/ezkerretara hartu para tomar la próxima calle a la derecha/izquierda.' + NOTE_ORDER + ' Aquí se pide la de la izquierda (ezkerretara). Se acepta la misma frase sin el punto final.',
      ['STREET'], negatives=['Hurrengo kalean eskuinetara hartu.']),
 Task('gap-state', 'gap', 'PRACTICE', '6 · Completa: ir y estar',
      'Escribe solo la palabra que falta en cada hueco.\nHueco 1, «Juliana va al ayuntamiento»: Juliana ___ doa.\nHueco 2, «Juliana está en el ayuntamiento»: Juliana ___ dago.',
      ['udaletxera', 'udaletxean'], f'{AISA}, traduce Juliana udaletxera doa como «Juliana va al ayuntamiento» y Juliana udaletxean dago como «Juliana está en el ayuntamiento». El final -ra/-an cambia entre ir y estar; no se generaliza a otras palabras en esta unidad. Invertir los dos huecos se rechaza porque cambia el significado de cada frase.',
      ['AISA'], slots=['go', 'at'], frames=['Juliana {} doa.', 'Juliana {} dago.'], negatives=[['udaletxean', 'udaletxera']]),
 Task('write-is', 'write', 'PRACTICE', '7 · Escribe: estar en el ayuntamiento',
      f'Escribe en euskera «Juliana está en el ayuntamiento». {WRITE}',
      'Juliana udaletxean dago.', f'{AISA}, traduce Juliana udaletxean dago como «Juliana está en el ayuntamiento». Juliana udaletxera doa («va al ayuntamiento») es otra frase. Se acepta la misma frase sin el punto final.',
      ['AISA'], negatives=['Juliana udaletxera doa.']),
 Task('gloss-goes', 'gloss', 'PRACTICE', '8 · Entiende: ir al ayuntamiento',
      'Lee: Juliana udaletxera doa.\nEscribe en español qué dice la frase.',
      'Juliana va al ayuntamiento.', f'{AISA}, traduce Juliana udaletxera doa como «Juliana va al ayuntamiento» (traducción oficial en la misma página). No es lo mismo que udaletxean dago («está en el ayuntamiento»).',
      ['AISA'], shows=['Juliana udaletxera doa.'], negatives=['Juliana está en el ayuntamiento.']),
 Task('write-straight', 'write', 'PRACTICE', '9 · Escribe: todo recto',
      f'Alguien te dice que sigas todo recto. Escribe en euskera «¡Siempre recto!». {WRITE}',
      'Beti zuzen!', f'{HIZKETAN}, da Beti zuzen! para «¡siempre recto!».' + NOTE_OWN + ' Se acepta la misma frase sin el signo final.',
      ['STREET']),
 Task('free-pair', 'review', 'PRODUCTION', '10 · Tus dos preguntas',
      'Escribe en euskera una pregunta para saber dónde hay una oficina de correos y otra para saber si está lejos. Usa solo las fórmulas de la tabla. No incluyas direcciones ni datos personales reales.\nLa producción libre siempre queda pendiente de revisión; podrás continuar. Al compararla, comprueba: ¿empieza por Non dago? ¿incluye Urrun dago?',
      'Non dago posta bulego bat? Urrun dago?', FREE, ['STREET']),
 Task('write-right', 'write', 'REVIEW', '11 · Otra indicación',
      f'Has preguntado Non dago udaletxea? y te dicen que sigas por la próxima calle a la derecha. Escribe esa indicación en euskera. {WRITE}',
      'Hurrengo kalean eskuinetara hartu.', f'{HIZKETAN}, da Hurrengo kalean eskuinetara hartu para tomar la próxima calle a la derecha.' + NOTE_ORDER + ' Es la indicación contraria a la de la tarea 5, con otra dirección. Es práctica visible de transferencia, no banco reservado ni evidencia competente de dominio.',
      ['STREET'], shows=['Non dago udaletxea?'], negatives=['Hurrengo kalean ezkerretara hartu.']),
]

SPEC = UnitSpec(
 prefix='d06b.personal.places-write.', package_id='euskera.personal.lugares-escritura',
 title='Lugares y servicios · escribir y reforzar', folder='personal-places-write', dossier='personal-places-write-checks.json',
 unit_title='Lugares y servicios · escribir (práctica A1 propuesta)',
 objective='Escribir de memoria preguntas de lugar y direcciones sencillas y entender su significado, con las mismas fórmulas de D06; A1 propuesto. Es práctica guiada de frases modelo; la producción libre queda pendiente de revisión; escucha, oral e interacción real ausentes.',
 situation_es='Lugares y servicios, parte 2 · Objetivo: escribir tú las preguntas y direcciones que en D06 solo reconocías. Todo el euskera es literal de documentos públicos citados; no hay diálogos inventados. A1 propuesto; práctica personal sin revisión profesional. Antes: Lugares y servicios (D06). Trabajarás escribiendo (casi sin elegir letras); los errores no puntúan y lo no contrastado queda pendiente de revisión.',
 input_es='Repasa las fórmulas, porque ahora las escribirás. Non dago ...?: ¿dónde está/hay ...? Hurbil dago?: ¿está cerca? Urrun dago?: ¿está lejos? Hurrengo kalean eskuinetara/ezkerretara hartu: toma la próxima calle a la derecha/izquierda. Beti zuzen!: ¡siempre recto! Juliana udaletxera doa: Juliana va al ayuntamiento; Juliana udaletxean dago: Juliana está en el ayuntamiento. Copia la ortografía exacta; el signo final puede omitirse. Una respuesta no prevista no es un error: queda pendiente de revisión.',
 glossary=[('Hizketan · Kalean galdezka', CORPUS['STREET']), ('AISA 2 · Juliana udaletxean', CORPUS['AISA'])],
 tasks=TASKS,
 vocabulary=[('far', 'Urrun dago', '¿está lejos?; en Urrun dago?, pregunta por la distancia'),
             ('left', 'ezkerretara', 'hacia la izquierda; en Hurrengo kalean ezkerretara hartu'),
             ('straight', 'Beti zuzen', '¡siempre recto!; en Beti zuzen!'),
             ('goes', 'udaletxera doa', 'va al ayuntamiento; en Juliana udaletxera doa')],
 sources=SOURCES, corpus=CORPUS, origin_ref='contenido_personal_d06b/ORIGEN_PERSONAL.md#encargo-y-procedencia',
 permission='encargo-original-uso-personal-d06b-2026-12-11', author='Asistente Claude (generación IA; sin revisor humano)',
 generation_model='Claude (Anthropic), generación IA; identificador de despliegue no registrado en este manifiesto',
 generation_missing=['Versión exacta del modelo no registrada; se declara la incertidumbre sin inventar una revisión.'],
 provenance_note='Unidad original generada por IA (Claude), por encargo del 11/12/2026 de añadir actividades de escribir y más variantes sobre las fuentes de D06 sin alterar D06 ni el progreso guardado. A1 propuesto; contraste documental sin revisor profesional.',
 rights_basis_es='Encargo del 11/12/2026 para crear e integrar una unidad original de uso personal que refuerza D06. Tareas y explicaciones originales; fuentes consultadas/enlazadas, sin incorporar PDF, audio, imágenes o cursos externos. Sin permiso de distribución pública.')

if __name__ == '__main__':
    run(SPEC, ROOT)
