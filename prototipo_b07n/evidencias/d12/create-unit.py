"""D12 · El tiempo. Decir qué tiempo hace y preguntar por él. Séptima unidad hecha con el kit (esquema v2, ver evidencias/unit_kit).

Uso, desde la raíz del repositorio:   python -I -X utf8 prototipo_b07n/evidencias/d12/create-unit.py [--strict]
Todo el euskera sale del corpus de `CORPUS` (frases cortas literales con su cita); el kit rechaza cualquier otro.
WEATHER es una página web de HABE (leída en el navegador, sin descargar nada). MODELS es el PDF del Gobierno Vasco ya guardado en materiales_locales/.
"""
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'unit_kit'))
from unit_kit import Task, UnitSpec, run  # noqa: E402

ROOT = Path(__file__).resolve().parents[3]

SOURCES = [
 dict(id='WEATHER', url='https://www.ikasbil.eus/es/esaldiz-esaldi/-/categories/16215039?p_r_p_categoryId=16215039',
      title='HABE · Ikasbil · Frase a frase: Eguraldia (Tiempo atmosférico)',
      locator='categoría 16215039 de «Frase a frase»: título y 17 expresiones con traducción al español y al francés (se usan 11)',
      checked_on='2026-12-13',
      finding_es='Lista de HABE con las expresiones del tiempo en euskera y su traducción al español y al francés. Consultada la página el 13/12/2026; no se descarga ningún archivo. Se usan frases cortas literales como modelo, con la traducción española de la propia lista: llover, nevar, viento, nubes, niebla, frío, calor, buen y mal tiempo y la pregunta por el tiempo de hoy. No se usan el título ni las expresiones Oskarbi dago, Hezetasuna dago, Ekaitza dago, Eguzkitsu dago y Eguraldi idorra dago; Hotz handia egiten du solo aparece como respuesta rechazada de la tarea 8. La pregunta de la lista es Ze eguraldi dago gaur? (con «Ze», coloquial); el Gobierno Vasco da Zer eguraldi dago gaur?, y las dos se aceptan. Respalda estas frases, no una regla general sobre cómo se habla del tiempo.'),
 dict(id='MODELS', url='https://www.euskadi.eus/contenidos/informacion/6503/es_2415/adjuntos/ModelosdeConversaciones_CAST.pdf#page=29',
      title='Gobierno Vasco · Modelos de conversaciones: castellano-euskera (Hizketa-ereduak, 1.ª ed. 2015)',
      locator='«04. El tiempo (meteorológico) / 04. Eguraldia» (páginas impresas 27-29): visor del PDF 28-30',
      checked_on='2026-12-13',
      finding_es='PDF ya guardado el 11/12/2026 solo en materiales_locales/ (D07, D09 y D11); no se descargó nada nuevo y no se incorpora al repositorio. Segunda fuente, independiente de HABE: confirma literalmente Haizea dabil («Hace viento»), Behe-lainoa dago («Hay niebla»), Euria hasi du («Ha empezado a llover») y Zer eguraldi dago gaur? («¿Qué tiempo hace hoy?»; el PDF lo reparte en dos líneas con la variante egiten du). Confirma la estructura de Zirimiria ari du («está lloviznando», con ari du como en Euria ari du y Elurra ari du), de Gaur eguraldi ederra dago («hace buen día») y de la tabla Gaur hotz/bero (apur bat/handia/gutxi) egiten du. Límite: para «está nublado» da Lainotuta (dago), no Hodeituta dago de HABE, y no trae Elurra ari du, Eguraldi txarra dago gaur ni Eguraldi ona dago gaur. Las traducciones españolas de estas frases son las del PDF.')]

# Corpus de euskera literal. Cada línea es una frase corta tal como aparece en la fuente. Adaptaciones documentadas:
#  · las frases de HABE llevan punto o signo final y se admiten con y sin él; la pregunta de HABE empieza con un guion de diálogo que no se copia;
#  · Behe-lainoa dago y Zer eguraldi dago gaur? se reúnen de las alternativas que el PDF imprime en columnas (Lainoa / Behe-lainoa dago; Zer eguraldi egiten du / dago gaur?);
#  · los huecos de las tareas 13 y 14 se rellenan con palabras que salen de esas mismas frases.
CORPUS = dict(
 WEATHER=['Euria ari du.', 'Elurra ari du.', 'Haizea dabil.', 'Hodeituta dago.', 'Behe-lainoa dago.', 'Ze eguraldi dago gaur?',
          'Eguraldi ona dago gaur.', 'Eguraldi txarra dago gaur.', 'Hotz egiten du.', 'Bero egiten du.', 'Bero handia egiten du.'],
 MODELS=['Haizea dabil.', 'Behe-lainoa dago.', 'Euria hasi du.', 'Zer eguraldi dago gaur?', 'Zirimiria ari du.', 'Gaur eguraldi ederra dago.'])

HABE = 'La lista «Frase a frase: Eguraldia» (HABE, Ikasbil)'
GV = 'El PDF «Modelos de conversaciones» del Gobierno Vasco'
WRITE = 'Escríbelo de memoria; puedes omitir el signo final.'
NOTE_LISTA = ' La traducción al español es la de la propia lista.'
ONLY_ONE = ' Esta frase solo la respalda la lista de HABE (una sola fuente).'
FREE = 'Modelo de comparación, no solución única: combina la pregunta por el tiempo de hoy con una respuesta de la unidad. Incluso si coincide, queda needs_review. Se comprueba que el escrito se guarda, no su corrección lingüística ni un nivel.'

TASKS = [
 Task('gloss-rain', 'gloss', 'PRACTICE', '1 · Entiende: está lloviendo',
      'Lee: Euria ari du.\nEscribe en español qué dice, con una frase corta.',
      'Está lloviendo',
      f'{HABE} traduce Euria ari du como «Está lloviendo»: euria = lluvia, ari du = está haciendo (está lloviendo).{NOTE_LISTA} {GV} confirma la misma construcción con Zirimiria ari du («está lloviznando») y da Euria hasi du para «ha empezado a llover».',
      ['WEATHER', 'MODELS'], shows=['Euria ari du.'], extra=['Llueve'], negatives=['Está nevando']),
 Task('gloss-snow', 'gloss', 'PRACTICE', '2 · Entiende: está nevando',
      'Lee: Elurra ari du.\nEscribe en español qué dice, con una frase corta.',
      'Está nevando',
      f'{HABE} traduce Elurra ari du como «Está nevando»: elurra = nieve, ari du = está haciendo. {GV} confirma la construcción ari du con Zirimiria ari du, pero no trae esta frase.{NOTE_LISTA}' + ONLY_ONE,
      ['WEATHER', 'MODELS'], shows=['Elurra ari du.'], extra=['Nieva'], negatives=['Está lloviendo']),
 Task('gloss-wind', 'gloss', 'PRACTICE', '3 · Entiende: hace viento',
      'Lee: Haizea dabil.\nEscribe en español qué dice, con una frase corta.',
      'Hace viento',
      f'{HABE} traduce Haizea dabil como «Hace viento»: haizea = el viento, dabil = anda, sopla. {GV} trae la misma frase, Haizea dabil, con la misma traducción.{NOTE_LISTA}',
      ['WEATHER', 'MODELS'], shows=['Haizea dabil.'], extra=['Hay viento'], negatives=['Hace frío']),
 Task('gloss-cloudy', 'gloss', 'PRACTICE', '4 · Entiende: está nublado',
      'Lee: Hodeituta dago.\nEscribe en español qué dice, con una frase corta.',
      'Está nublado',
      f'{HABE} traduce Hodeituta dago como «Está nublado»: hodeituta = nublado, dago = está.{NOTE_LISTA} Límite: {GV} da para «está nublado» la palabra Lainotuta, no Hodeituta, así que la segunda fuente confirma el significado con otra palabra.' + ONLY_ONE,
      ['WEATHER'], shows=['Hodeituta dago.'], negatives=['Está despejado']),
 Task('gloss-question', 'gloss', 'PRACTICE', '5 · Entiende: ¿qué tiempo hace hoy?',
      'Lee: Ze eguraldi dago gaur?\nEscribe en español qué pregunta, con una frase corta.',
      '¿Qué tiempo hace hoy?',
      f'{HABE} traduce Ze eguraldi dago gaur? como «¿Qué tiempo hace hoy?»: ze = qué (forma coloquial), eguraldi = tiempo, dago = está, gaur = hoy. {GV} da la misma pregunta con Zer en lugar de Ze (Zer eguraldi dago gaur?), con la misma traducción.{NOTE_LISTA}',
      ['WEATHER', 'MODELS'], shows=['Ze eguraldi dago gaur?'], extra=['¿Qué tiempo hay hoy?'], negatives=['Hoy hace buen tiempo']),
 Task('gloss-good-weather', 'gloss', 'PRACTICE', '6 · Entiende: hoy hace buen tiempo',
      'Lee: Eguraldi ona dago gaur.\nEscribe en español qué dice, con una frase corta.',
      'Hoy hace buen tiempo',
      f'{HABE} traduce Eguraldi ona dago gaur como «Hoy hace buen tiempo»: eguraldi ona = buen tiempo. {GV} confirma la estructura con Gaur eguraldi ederra dago («hoy hace buen día», con ederra en lugar de ona).{NOTE_LISTA}' + ONLY_ONE,
      ['WEATHER', 'MODELS'], shows=['Eguraldi ona dago gaur.'], extra=['Hace buen tiempo hoy'], negatives=['Hoy hace mal tiempo']),
 Task('write-cold', 'write', 'PRACTICE', '7 · Escribe: hace frío',
      f'Cuentas qué tiempo hace. Escribe en euskera «Hace frío». {WRITE}',
      'Hotz egiten du.',
      f'{HABE} da Hotz egiten du. para «Hace frío»: hotz = frío, egiten du = hace. {GV} confirma la estructura en su tabla Gaur hotz egiten du («hoy hace frío»). Se acepta la misma frase sin el punto final.',
      ['WEATHER', 'MODELS'], negatives=['Bero egiten du.']),
 Task('write-hot', 'write', 'PRACTICE', '8 · Escribe: hace mucho calor',
      f'Cuentas qué tiempo hace. Escribe en euskera «Hace mucho calor». {WRITE}',
      'Bero handia egiten du.',
      f'{HABE} da Bero handia egiten du. para «Hace mucho calor»: bero = calor, handia = grande (mucho), egiten du = hace. {GV} confirma la estructura en su tabla Gaur bero handia egiten du («hoy hace mucho calor»). Se acepta la misma frase sin el punto final.',
      ['WEATHER', 'MODELS'], negatives=['Hotz handia egiten du.']),
 Task('write-question', 'write', 'PRACTICE', '9 · Escribe: ¿qué tiempo hace hoy?',
      f'Preguntas por el tiempo de hoy. Escribe en euskera «¿Qué tiempo hace hoy?». {WRITE}',
      'Zer eguraldi dago gaur?',
      f'{GV} da Zer eguraldi dago gaur? para «¿Qué tiempo hace hoy?»: zer = qué, eguraldi = tiempo, dago = está, gaur = hoy. {HABE} trae la misma pregunta con Ze en lugar de Zer; se aceptan las dos. Se acepta la misma frase sin el signo de cierre.',
      ['WEATHER', 'MODELS'], extra=['Ze eguraldi dago gaur?'], negatives=['Eguraldi ona dago gaur.']),
 Task('write-started-rain', 'write', 'PRACTICE', '10 · Escribe: ha empezado a llover',
      f'Cuentas que acaba de empezar la lluvia. Escribe en euskera «Ha empezado a llover». {WRITE}',
      'Euria hasi du.',
      f'{GV} da Euria hasi du. para «Ha empezado a llover»: euria = lluvia, hasi du = ha empezado. Se acepta la misma frase sin el punto final. No es Euria ari du («está lloviendo»). Esta frase solo la respalda el PDF (una sola fuente); la lista de HABE no la trae.',
      ['MODELS'], negatives=['Euria ari du.']),
 Task('write-bad-weather', 'write', 'PRACTICE', '11 · Escribe: hoy hace mal tiempo',
      f'Cuentas cómo está el día. Escribe en euskera «Hoy hace mal tiempo». {WRITE}',
      'Eguraldi txarra dago gaur.',
      f'{HABE} da Eguraldi txarra dago gaur. para «Hoy hace mal tiempo»: eguraldi txarra = mal tiempo. Se acepta la misma frase sin el punto final. Eguraldi ona dago gaur es «hoy hace buen tiempo».' + ONLY_ONE,
      ['WEATHER'], negatives=['Eguraldi ona dago gaur.']),
 Task('gap-cold-snow', 'gap', 'PRACTICE', '12 · Completa: frío y nieve',
      'Escribe solo la palabra que falta en cada hueco.\nHueco 1, «Hace frío»: Hotz ___ du.\nHueco 2, «Está nevando»: Elurra ___ du.',
      ['egiten', 'ari'],
      f'{HABE} usa egiten en Hotz egiten du. y ari en Elurra ari du.; el tiempo se dice con egiten du («hace») y con ari du («está haciendo»), y las dos construcciones no son intercambiables. {GV} confirma ambas construcciones (Gaur hotz egiten du, Zirimiria ari du). Los dos huecos no se pueden intercambiar: se rechazan invertidos.',
      ['WEATHER', 'MODELS'], slots=['do', 'busy'], frames=['Hotz {} du.', 'Elurra {} du.'], negatives=[['ari', 'egiten']]),
 Task('gap-bad-what', 'gap', 'PRACTICE', '13 · Completa: mal tiempo y qué tiempo',
      'Escribe solo la palabra que falta en cada hueco.\nHueco 1, «Hoy hace mal tiempo»: Eguraldi ___ dago gaur.\nHueco 2, «¿Qué tiempo hace hoy?»: Zer ___ dago gaur?',
      ['txarra', 'eguraldi'],
      f'{HABE} usa txarra en Eguraldi txarra dago gaur. y {GV} usa eguraldi en Zer eguraldi dago gaur?. Los dos huecos no se pueden intercambiar: se rechazan invertidos.' + ONLY_ONE,
      ['WEATHER', 'MODELS'], slots=['bad', 'weather'], frames=['Eguraldi {} dago gaur.', 'Zer {} dago gaur?'], negatives=[['eguraldi', 'txarra']]),
 Task('free-weather', 'review', 'PRODUCTION', '14 · Pregunta y responde por el tiempo',
      'Escribe en euskera una pregunta por el tiempo de hoy y una respuesta (por ejemplo, que hace buen tiempo, que hace frío o que está lloviendo). Usa solo las fórmulas de la unidad. No incluyas nombres ni datos personales reales.\nLa producción libre siempre queda pendiente de revisión; podrás continuar. Al compararla, comprueba: ¿la pregunta usa eguraldi dago gaur? ¿la respuesta usa egiten du, ari du, dago o dabil?',
      'Zer eguraldi dago gaur? Eguraldi ona dago gaur.', FREE, ['WEATHER', 'MODELS']),
 Task('gloss-fog', 'gloss', 'REVIEW', '15 · Entiende: hay niebla',
      'Lee: Behe-lainoa dago.\nEscribe en español qué dice, con una frase corta.',
      'Hay niebla',
      f'{HABE} traduce Behe-lainoa dago como «Hay niebla»: behe-lainoa = niebla, dago = está (hay). {GV} trae la misma frase («Hay niebla. — Behe-lainoa dago») con la misma traducción. Es práctica visible de transferencia, no banco reservado ni evidencia competente de dominio.{NOTE_LISTA}',
      ['WEATHER', 'MODELS'], shows=['Behe-lainoa dago.'], extra=['Hay bruma'], negatives=['Hay humedad']),
]

SPEC = UnitSpec(
 prefix='d12.personal.weather.', package_id='euskera.personal.tiempo',
 title='El tiempo · decir qué tiempo hace y preguntar por él', folder='personal-weather', dossier='personal-weather-checks.json',
 unit_title='El tiempo · decir qué tiempo hace y preguntar por él (práctica A1 propuesta)',
 objective='Entender y escribir cómo se dice qué tiempo hace (llover, nevar, viento, nubes, niebla, frío, calor, buen y mal tiempo) y preguntar por el tiempo de hoy, con frases modelo literales de una lista pública de HABE y contrastando parte de ellas con el PDF de modelos de conversación del Gobierno Vasco; A1 propuesto. Es práctica guiada de frases modelo; la producción libre queda pendiente de revisión; escucha, oral e interacción real ausentes.',
 situation_es='El tiempo · Objetivo: decir qué tiempo hace hoy y preguntar a otra persona. Todo el euskera es literal de las fuentes públicas citadas (HABE, Frase a frase: Eguraldia, y Gobierno Vasco, Modelos de conversaciones); no hay diálogos inventados. A1 propuesto; práctica personal sin revisión profesional. Trabajarás escribiendo (sin elegir letras); los errores no puntúan y lo no contrastado queda pendiente de revisión.',
 input_es='Repasa las fórmulas, porque ahora las escribirás. Ze eguraldi dago gaur? o Zer eguraldi dago gaur?: ¿qué tiempo hace hoy? (Ze es la forma coloquial de la lista de HABE; Zer es la del PDF del Gobierno Vasco). Eguraldi ona dago gaur: hoy hace buen tiempo. Eguraldi txarra dago gaur: hoy hace mal tiempo. Hotz egiten du: hace frío. Bero egiten du, Bero handia egiten du: hace calor, hace mucho calor. Euria ari du: está lloviendo. Euria hasi du: ha empezado a llover. Elurra ari du: está nevando. Haizea dabil: hace viento. Hodeituta dago: está nublado. Behe-lainoa dago: hay niebla. Copia la ortografía exacta; el signo final puede omitirse. Una respuesta no prevista no es un error: queda pendiente de revisión.',
 glossary=[('HABE · Frase a frase: Eguraldia', CORPUS['WEATHER']),
           ('Gobierno Vasco · Modelos de conversaciones, el tiempo', CORPUS['MODELS'])],
 tasks=TASKS,
 vocabulary=[('rain', 'Euria ari du', 'está lloviendo; en Euria ari du'),
             ('snow', 'Elurra ari du', 'está nevando; en Elurra ari du'),
             ('wind', 'Haizea dabil', 'hace viento; en Haizea dabil'),
             ('cold', 'Hotz egiten du', 'hace frío; en Hotz egiten du'),
             ('hot', 'Bero egiten du', 'hace calor; en Bero egiten du')],
 sources=SOURCES, corpus=CORPUS, origin_ref='contenido_personal_d12/ORIGEN_PERSONAL.md#encargo-y-procedencia',
 permission='encargo-original-uso-personal-d12-2026-12-13', author='Asistente Claude (generación IA; sin revisor humano)',
 generation_model='Claude (Anthropic), generación IA; identificador de despliegue no registrado en este manifiesto',
 generation_missing=['Versión exacta del modelo no registrada; se declara la incertidumbre sin inventar una revisión.'],
 provenance_note='Unidad original generada por IA (Claude), por encargo del 13/12/2026 de crear la siguiente unidad A1/A2 a partir del índice de materiales: el tiempo atmosférico, con una lista de HABE y el PDF de modelos de conversación del Gobierno Vasco como segunda fuente. A1 propuesto; contraste documental sin revisor profesional.',
 rights_basis_es='Encargo del 13/12/2026 para crear e integrar una unidad original de uso personal. Tareas y explicaciones originales; fuentes consultadas y enlazadas; solo se citan frases cortas como modelo y no se incorpora ningún PDF, audio, vídeo, imagen o curso externo. La lista de HABE y el PDF del Gobierno Vasco no declaran licencia abierta para este uso: se enlazan y se citan fragmentos mínimos. Sin permiso de distribución pública.',
 created_at='2026-12-13T00:00:00Z')

if __name__ == '__main__':
    run(SPEC, ROOT)
