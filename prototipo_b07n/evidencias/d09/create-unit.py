"""D09 · Qué me gusta y cómo estoy. Gustos, preferencias y estados. Cuarta unidad hecha con el kit (esquema v2, ver evidencias/unit_kit).

Uso, desde la raíz del repositorio:   python -I -X utf8 prototipo_b07n/evidencias/d09/create-unit.py [--strict]
Todo el euskera sale del corpus de `CORPUS` (frases cortas literales con su cita); el kit rechaza cualquier otro.
R12 es una página web de HABE (leída en el navegador, sin descargar nada). R01 es el PDF del Gobierno Vasco ya guardado en materiales_locales/.
"""
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'unit_kit'))
from unit_kit import Task, UnitSpec, run  # noqa: E402

ROOT = Path(__file__).resolve().parents[3]

SOURCES = [
 dict(id='LIKES', url='https://www.ikasbil.eus/es/esaldiz-esaldi/-/categories/16148721?p_r_p_categoryId=16148721',
      title='HABE · Ikasbil · Frase a frase (Esaldiz esaldi) · Ezaugarriak, egoerak, zaletasunak',
      locator='categoría «Características- Situaciones- Preferencias» (16148721): lista de unas 40 frases con traducción al castellano y al francés',
      checked_on='2026-12-12',
      finding_es='Lista de HABE, consultada en el navegador el 12/12/2026; no se descarga ningún archivo. Cada entrada trae la frase en euskera y su traducción al castellano. Se usan frases cortas literales como modelo, con la traducción al español de la propia lista: gustos (Irakurtzea gustatzen zait, Hiri hau gustatzen zait), preferencia (Nahiago dut zinemara joan), deseo (Paseatzea gustatuko litzaidake), estados (Gose naiz, Egarri naiz, Hotz naiz, Bero naiz, Oso ondo nago, Ez nago oso ondo) y dificultad (Zaila da, Erraza da). Respalda estas frases, no una regla general de cómo se expresa un gusto. No se usan Badaukat gogoa (su traducción castellana «Ya tengo ganas» contradice la francesa «Je n\'ai pas envie») ni Lanak ematen dizkit.'),
 dict(id='MODELS', url='https://www.euskadi.eus/contenidos/informacion/6503/es_2415/adjuntos/ModelosdeConversaciones_CAST.pdf#page=64',
      title='Gobierno Vasco · Modelos de conversaciones: castellano-euskera (Hizketa-ereduak, 1.ª ed. 2015)',
      locator='tres modelos de conversación: páginas impresas 56, 61 y 63 (visor del PDF: 57, 62 y 64)',
      checked_on='2026-12-12',
      finding_es='Edición digital en castellano de la ficha oficial del Gobierno Vasco (PDF descargado el 11/12/2026 solo a materiales_locales/; no se incorpora al repositorio). Segunda fuente, independiente de HABE, para la estructura de gustar y preferir: Zer-nolako liburuak irakurtzea gustatzen zaio? («¿Qué clase de libros le gusta leer?»), Edo irratiarekin esnatzea nahiago duzu? («¿O prefiere despertarse con la radio?») y Zuria ala beltza nahiago duzu? («¿Prefiere la uva blanca o la negra?»). Son frases de trato formal o de tercera persona: contrastan la estructura (verbo en -tzea + gustatzen, nahiago + auxiliar), no las frases en primera persona de la lista de HABE.')]

# Corpus de euskera literal. Cada línea es una frase corta tal como aparece en la fuente. Adaptaciones documentadas:
#  · las frases de la lista de HABE llevan punto final y se admiten con y sin él;
#  · los huecos de la tarea 4 se rellenan con palabras que salen de esas mismas frases.
CORPUS = dict(
 LIKES=['Irakurtzea gustatzen zait', 'Hiri hau gustatzen zait', 'Nahiago dut zinemara joan', 'Paseatzea gustatuko litzaidake',
        'Gose naiz', 'Egarri naiz', 'Hotz naiz', 'Bero naiz', 'Oso ondo nago', 'Ez nago oso ondo', 'Zaila da', 'Erraza da'],
 MODELS=['Zer-nolako liburuak irakurtzea gustatzen zaio?', 'Edo irratiarekin esnatzea nahiago duzu?', 'Zuria ala beltza nahiago duzu?'])

R12 = 'La lista «Características, situaciones, preferencias» (HABE, Frase a frase)'
R01 = 'Los «Modelos de conversaciones» del Gobierno Vasco'
WRITE = 'Escríbelo de memoria; puedes omitir el punto final.'
NOTE_LISTA = ' La traducción al español es la de la propia lista.'
FREE = 'Modelo de comparación, no solución única: combina un gusto y un estado de la lista. Incluso si coincide, queda needs_review. Se comprueba que el escrito se guarda, no su corrección lingüística ni un nivel.'
ONLY_ONE = ' Esta frase solo la respalda la lista de HABE (una sola fuente).'

TASKS = [
 Task('write-read', 'write', 'PRACTICE', '1 · Escribe: me gusta leer',
      f'Cuentas un gusto. Escribe en euskera «Me gusta leer». {WRITE}',
      'Irakurtzea gustatzen zait.',
      f'{R12} da Irakurtzea gustatzen zait para «Me gusta leer»: irakurtzea = leer, gustatzen zait = me gusta. {R01} contrastan la estructura con Zer-nolako liburuak irakurtzea gustatzen zaio? («¿Qué clase de libros le gusta leer?»): verbo en -tzea + gustatzen + una forma de zait. Se acepta la misma frase con punto final.',
      ['LIKES', 'MODELS'], negatives=['Hiri hau gustatzen zait.']),
 Task('write-city', 'write', 'PRACTICE', '2 · Escribe: me gusta esta ciudad',
      f'Dices qué te parece tu ciudad. Escribe en euskera «Me gusta esta ciudad». {WRITE}',
      'Hiri hau gustatzen zait.',
      f'{R12} da Hiri hau gustatzen zait para «Me gusta esta ciudad»: hiri hau = esta ciudad. Con un nombre (no un verbo) delante, gustatzen zait sigue igual. Se acepta la misma frase con punto final.' + ONLY_ONE,
      ['LIKES'], negatives=['Irakurtzea gustatzen zait.']),
 Task('write-prefer', 'write', 'PRACTICE', '3 · Escribe: prefiero ir al cine',
      f'Dices qué prefieres hacer. Escribe en euskera «Prefiero ir al cine». {WRITE}',
      'Nahiago dut zinemara joan.',
      f'{R12} da Nahiago dut zinemara joan para «Prefiero ir al cine»: nahiago dut = prefiero, zinemara = al cine, joan = ir. {R01} contrastan nahiago + auxiliar con Edo irratiarekin esnatzea nahiago duzu? («¿O prefiere despertarse con la radio?»), en trato formal. Se acepta la misma frase con punto final.',
      ['LIKES', 'MODELS'], negatives=['Irakurtzea gustatzen zait.']),
 Task('gap-like', 'gap', 'PRACTICE', '4 · Completa: gustar y preferir',
      'Escribe solo la palabra que falta en cada hueco.\nHueco 1, «Me gusta leer»: Irakurtzea ___ zait.\nHueco 2, «Prefiero ir al cine»: ___ dut zinemara joan.',
      ['gustatzen', 'Nahiago'],
      f'{R12} usa gustatzen en Irakurtzea gustatzen zait y Nahiago en Nahiago dut zinemara joan. Los dos huecos no se pueden intercambiar: cambiarían el sentido de cada frase, por eso se rechazan invertidos.',
      ['LIKES'], slots=['like', 'prefer'], frames=['Irakurtzea {} zait', '{} dut zinemara joan'], negatives=[['Nahiago', 'gustatzen']]),
 Task('gloss-walk', 'gloss', 'PRACTICE', '5 · Entiende: me gustaría pasear',
      'Lee: Paseatzea gustatuko litzaidake\nEscribe en español qué dice, con una frase corta.',
      'Me gustaría pasear',
      f'{R12} traduce Paseatzea gustatuko litzaidake como «Me gustaría pasear».{NOTE_LISTA} Paseatzea = pasear; gustatuko litzaidake = me gustaría (deseo, no el gusto de siempre de gustatzen zait).' + ONLY_ONE,
      ['LIKES'], shows=['Paseatzea gustatuko litzaidake'], negatives=['Me gusta pasear']),
 Task('write-hungry', 'write', 'PRACTICE', '6 · Escribe: tengo hambre',
      f'Dices cómo estás. Escribe en euskera «Tengo hambre». {WRITE}',
      'Gose naiz.',
      f'{R12} da Gose naiz para «Tengo hambre»: gose = hambre. Egarri naiz es «tengo sed», otra frase. Se acepta la misma frase con punto final.' + ONLY_ONE,
      ['LIKES'], negatives=['Egarri naiz.']),
 Task('write-thirsty', 'write', 'PRACTICE', '7 · Escribe: tengo sed',
      f'Dices cómo estás. Escribe en euskera «Tengo sed». {WRITE}',
      'Egarri naiz.',
      f'{R12} da Egarri naiz para «Tengo sed»: egarri = sed. Es la forma de la primera persona de la pregunta Egarri zara? («¿Tienes sed?») de D08. Gose naiz es «tengo hambre». Se acepta la misma frase con punto final.' + ONLY_ONE,
      ['LIKES'], negatives=['Gose naiz.']),
 Task('gloss-cold', 'gloss', 'PRACTICE', '8 · Entiende: hotz naiz',
      'Lee: Hotz naiz\nEscribe en español qué dice, con una frase corta.',
      'Tengo frío',
      f'{R12} traduce Hotz naiz como «Tengo frío».{NOTE_LISTA} Bero naiz es el contrario, «tengo calor».' + ONLY_ONE,
      ['LIKES'], shows=['Hotz naiz'], negatives=['Tengo calor']),
 Task('gloss-hot', 'gloss', 'PRACTICE', '9 · Entiende: bero naiz',
      'Lee: Bero naiz\nEscribe en español qué dice, con una frase corta.',
      'Tengo calor',
      f'{R12} traduce Bero naiz como «Tengo calor».{NOTE_LISTA} Hotz naiz es el contrario, «tengo frío».' + ONLY_ONE,
      ['LIKES'], shows=['Bero naiz'], negatives=['Tengo frío']),
 Task('write-well', 'write', 'PRACTICE', '10 · Escribe: estoy muy bien',
      f'Respondes a cómo estás. Escribe en euskera «Estoy muy bien». {WRITE}',
      'Oso ondo nago.',
      f'{R12} da Oso ondo nago para «Estoy muy bien»: oso = muy, ondo = bien, nago = estoy. Ez nago oso ondo («No estoy muy bien») es la negación y aquí se rechaza. Se acepta la misma frase con punto final.' + ONLY_ONE,
      ['LIKES'], negatives=['Ez nago oso ondo.']),
 Task('write-notwell', 'write', 'PRACTICE', '11 · Escribe: no estoy muy bien',
      f'Respondes que no te encuentras bien. Escribe en euskera «No estoy muy bien». {WRITE}',
      'Ez nago oso ondo.',
      f'{R12} da Ez nago oso ondo para «No estoy muy bien»: ez = no, delante del verbo nago. Oso ondo nago es la afirmación y aquí se rechaza. Se acepta la misma frase con punto final.' + ONLY_ONE,
      ['LIKES'], negatives=['Oso ondo nago.']),
 Task('gloss-hard', 'gloss', 'PRACTICE', '12 · Entiende: zaila da',
      'Lee: Zaila da\nEscribe en español qué dice, con una frase corta.',
      'Es difícil',
      f'{R12} traduce Zaila da como «Es difícil».{NOTE_LISTA} Erraza da es lo contrario, «es fácil».' + ONLY_ONE,
      ['LIKES'], shows=['Zaila da'], negatives=['Es fácil']),
 Task('write-easy', 'write', 'PRACTICE', '13 · Escribe: es fácil',
      f'Dices que algo es sencillo. Escribe en euskera «Es fácil». {WRITE}',
      'Erraza da.',
      f'{R12} da Erraza da para «Es fácil». Zaila da es «es difícil» y aquí se rechaza. Se acepta la misma frase con punto final.' + ONLY_ONE,
      ['LIKES'], negatives=['Zaila da.']),
 Task('free-likes', 'review', 'PRODUCTION', '14 · Tu gusto y tu estado',
      'Escribe en euskera una frase que diga qué te gusta (con gustatzen zait) y otra que diga cómo estás (por ejemplo, hambre, sed, frío o calor). Usa solo las fórmulas de la unidad. No incluyas datos personales reales.\nLa producción libre siempre queda pendiente de revisión; podrás continuar. Al compararla, comprueba: ¿usa gustatzen zait con lo que te gusta? ¿distingue gose naiz de egarri naiz?',
      'Irakurtzea gustatzen zait. Gose naiz.', FREE, ['LIKES']),
 Task('gloss-books', 'gloss', 'REVIEW', '15 · Entiende: qué libros le gusta leer',
      'Lee: Zer-nolako liburuak irakurtzea gustatzen zaio?\nEscribe en español qué se pregunta, con una frase corta. Es una pregunta de trato formal, con zaio en lugar de zait.',
      '¿Qué clase de libros le gusta leer?',
      f'{R01} traducen Zer-nolako liburuak irakurtzea gustatzen zaio? como «¿Qué clase de libros le gusta leer?» (página impresa 63). Es la misma estructura que Irakurtzea gustatzen zait, con zaio («a él/ella, a usted») en lugar de zait («a mí»). Es práctica visible de transferencia, no banco reservado ni evidencia competente de dominio.',
      ['MODELS'], shows=['Zer-nolako liburuak irakurtzea gustatzen zaio?'], negatives=['¿Qué clase de libros te gusta leer?']),
]

SPEC = UnitSpec(
 prefix='d09.personal.likes.', package_id='euskera.personal.gustos',
 title='Qué me gusta y cómo estoy · gustos, preferencias y estados', folder='personal-likes', dossier='personal-likes-checks.json',
 unit_title='Qué me gusta y cómo estoy · gustos, preferencias y estados (práctica A1 propuesta)',
 objective='Decir qué te gusta y qué prefieres, y describir cómo estás (hambre, sed, frío, calor, bien, mal, fácil, difícil), escribiendo frases modelo literales de una lista pública de HABE y contrastando la estructura con los Modelos de conversaciones del Gobierno Vasco; A1 propuesto. Es práctica guiada de frases modelo; la producción libre queda pendiente de revisión; escucha, oral e interacción real ausentes.',
 situation_es='Gustos y estados · Objetivo: decir qué te gusta, qué prefieres y cómo te sientes. Todo el euskera es literal de las fuentes públicas citadas (HABE, Frase a frase, y Gobierno Vasco, Modelos de conversaciones); no hay diálogos inventados. A1 propuesto; práctica personal sin revisión profesional. Trabajarás escribiendo (sin elegir letras); los errores no puntúan y lo no contrastado queda pendiente de revisión.',
 input_es='Repasa las fórmulas, porque ahora las escribirás. Irakurtzea gustatzen zait: me gusta leer. Hiri hau gustatzen zait: me gusta esta ciudad. Nahiago dut zinemara joan: prefiero ir al cine. Paseatzea gustatuko litzaidake: me gustaría pasear. Gose naiz: tengo hambre. Egarri naiz: tengo sed. Hotz naiz: tengo frío. Bero naiz: tengo calor. Oso ondo nago: estoy muy bien. Ez nago oso ondo: no estoy muy bien. Zaila da: es difícil. Erraza da: es fácil. Copia la ortografía exacta; el punto final puede omitirse. Una respuesta no prevista no es un error: queda pendiente de revisión.',
 glossary=[('HABE · Frase a frase · Ezaugarriak, egoerak, zaletasunak', CORPUS['LIKES']),
           ('Gobierno Vasco · Modelos de conversaciones', CORPUS['MODELS'])],
 tasks=TASKS,
 vocabulary=[('likes', 'gustatzen zait', 'me gusta; en Irakurtzea gustatzen zait'),
             ('prefer', 'Nahiago dut', 'prefiero; en Nahiago dut zinemara joan'),
             ('hungry', 'Gose naiz', 'tengo hambre; en Gose naiz'),
             ('cold', 'Hotz naiz', 'tengo frío; en Hotz naiz'),
             ('hard', 'Zaila da', 'es difícil; en Zaila da')],
 sources=SOURCES, corpus=CORPUS, origin_ref='contenido_personal_d09/ORIGEN_PERSONAL.md#encargo-y-procedencia',
 permission='encargo-original-uso-personal-d09-2026-12-12', author='Asistente Claude (generación IA; sin revisor humano)',
 generation_model='Claude (Anthropic), generación IA; identificador de despliegue no registrado en este manifiesto',
 generation_missing=['Versión exacta del modelo no registrada; se declara la incertidumbre sin inventar una revisión.'],
 provenance_note='Unidad original generada por IA (Claude), por encargo del 12/12/2026 de crear la siguiente unidad A1/A2 a partir del índice de materiales: gustos, preferencias y estados, con una lista de HABE y los Modelos de conversaciones del Gobierno Vasco. A1 propuesto; contraste documental sin revisor profesional.',
 rights_basis_es='Encargo del 12/12/2026 para crear e integrar una unidad original de uso personal. Tareas y explicaciones originales; fuentes consultadas y enlazadas; solo se citan frases cortas como modelo y no se incorpora ningún PDF, audio, vídeo, imagen o curso externo. La lista de HABE y el PDF del Gobierno Vasco no declaran licencia abierta: se enlazan y se citan fragmentos mínimos. Sin permiso de distribución pública.',
 created_at='2026-12-12T00:00:00Z')

if __name__ == '__main__':
    run(SPEC, ROOT)
