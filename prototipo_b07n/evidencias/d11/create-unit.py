"""D11 · Mi familia. Nombrar parientes y preguntar por ellos. Sexta unidad hecha con el kit (esquema v2, ver evidencias/unit_kit).

Uso, desde la raíz del repositorio:   python -I -X utf8 prototipo_b07n/evidencias/d11/create-unit.py [--strict]
Todo el euskera sale del corpus de `CORPUS` (frases cortas literales con su cita); el kit rechaza cualquier otro.
R13 es una página web de HABE (leída en el navegador, sin descargar nada). MODELS es el PDF del Gobierno Vasco ya guardado en materiales_locales/.
"""
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'unit_kit'))
from unit_kit import Task, UnitSpec, run  # noqa: E402

ROOT = Path(__file__).resolve().parents[3]

SOURCES = [
 dict(id='FAMILY', url='https://www.ikasbil.eus/es/dokutekako-fitxa?articleId=40018472',
      title='HABE · Dokuteka · Familia-izenak (Ingura A1)',
      locator='ficha 40018472 (A1, ficha fechada 03/11/2026): transcripción paralela con título y 10 enunciados (se usan 9)',
      checked_on='2026-12-13',
      finding_es='Ficha de HABE con vídeo enlazado (no se archiva ni se usa) y transcripción en euskera con traducción paralela al español, inglés y francés. Consultada la página y desplegada la transcripción el 13/12/2026; no se descarga ningún archivo. Se usan frases cortas literales como modelo, con la traducción española de la propia ficha: los padres, la tía, el tío, los primos y los abuelos, con sus preguntas. No se usa la línea «Gu beren semea-alabak gara.» (posible errata en la transcripción) ni el título. Algunas traducciones de la ficha son libres (nuestras/os primas/os, nuestras/os abuelas/os) y la consigna lo avisa. Respalda estas frases, no una regla general de cómo se nombra a la familia.'),
 dict(id='MODELS', url='https://www.euskadi.eus/contenidos/informacion/6503/es_2415/adjuntos/ModelosdeConversaciones_CAST.pdf#page=20',
      title='Gobierno Vasco · Modelos de conversaciones: castellano-euskera (Hizketa-ereduak, 1.ª ed. 2015)',
      locator='«Preguntar por alguien» (página impresa 19) y «Parientes» (páginas impresas 20-21): visor del PDF 20-22',
      checked_on='2026-12-13',
      finding_es='PDF ya guardado el 11/12/2026 solo en materiales_locales/ (D07 y D09); no se descargó nada nuevo y no se incorpora al repositorio. Segunda fuente, independiente de HABE, para los nombres: Aita, Ama, Gurasoak (padres), Aitona-amonak (abuelos), Izeba (tía), Osaba (tío), Lehengusua y Lehengusu-lehengusinak (primos y primas), y la pregunta de cortesía Zer moduz (dago) zure aita? (¿cómo está su padre?). Límite: no trae las frases completas de HABE y, para «hermano» y «hermana», da neba como forma bizkaina y anaia, arreba o ahizpa como formas generales; no confirma, por tanto, el uso de neba en «el hermano de nuestra madre» de HABE. Las traducciones al español de estas palabras son las del PDF; la pregunta por el padre es traducción propia a partir de la del PDF.')]

# Corpus de euskera literal. Cada línea es una frase corta tal como aparece en la fuente. Adaptaciones documentadas:
#  · las frases de HABE llevan punto o signo final y se admiten con y sin él;
#  · las palabras sueltas de MODELS son las entradas de su lista de parientes, tal como están impresas;
#  · los huecos de las tareas 12 y 13 se rellenan con palabras que salen de esas mismas frases.
CORPUS = dict(
 FAMILY=['Gure aita eta ama gure gurasoak dira.', 'Gure aitaren arreba, nor da?', 'Izeba da.', 'Eta gure amaren neba?', 'Osaba.',
         'Gure osaba edo izebaren seme-alabak, zer dira?', 'Lehengusuak dira.', 'Eta gure gurasoen gurasoak?', 'Aitona-amonak dira.'],
 MODELS=['Aita', 'Ama', 'Gurasoak', 'Aitona-amonak', 'Izeba', 'Osaba', 'Lehengusua', 'Lehengusu-lehengusinak',
         'Zer moduz (dago) zure aita?'])

HABE = 'La ficha «Familia-izenak» (HABE, Ingura A1)'
GV = 'El PDF «Modelos de conversaciones» del Gobierno Vasco'
WRITE = 'Escríbelo de memoria; puedes omitir el signo final.'
NOTE_FICHA = ' La traducción al español es la de la propia ficha.'
NOTE_FREE = ' La ficha lo traduce de forma libre ({ficha}); la consigna usa una paráfrasis y se aceptan las dos.'
ONLY_ONE = ' Esta frase solo la respalda la ficha de HABE (una sola fuente).'
FREE = 'Modelo de comparación, no solución única: combina la pregunta de la ficha por la tía con su respuesta. Incluso si coincide, queda needs_review. Se comprueba que el escrito se guarda, no su corrección lingüística ni un nivel.'

TASKS = [
 Task('gloss-aunt-q', 'gloss', 'PRACTICE', '1 · Entiende: ¿quién es la hermana de mi padre?',
      'Lee: Gure aitaren arreba, nor da?\nEscribe en español qué pregunta, con una frase corta.',
      'La hermana de nuestro padre, ¿qué es?',
      f'{HABE} traduce Gure aitaren arreba, nor da? como «La hermana de nuestro padre, ¿qué es?»: gure aitaren arreba = la hermana de nuestro padre, nor da = quién es.{NOTE_FICHA}' + ONLY_ONE,
      ['FAMILY'], shows=['Gure aitaren arreba, nor da?'], extra=['¿Quién es la hermana de nuestro padre?', 'La hermana de nuestro padre, ¿quién es?'],
      spanish_gloss_is_own=False, negatives=['El hermano de nuestro padre, ¿qué es?']),
 Task('gloss-aunt', 'gloss', 'PRACTICE', '2 · Entiende: es mi tía',
      'Lee: Izeba da.\nEscribe en español qué dice, con una frase corta.',
      'Es nuestra tía',
      f'{HABE} traduce Izeba da como «Es nuestra tía» (el «nuestra» lo da la pregunta anterior): izeba = tía. {GV} confirma izeba como «Tía» en su lista de parientes.{NOTE_FICHA}',
      ['FAMILY', 'MODELS'], shows=['Izeba da.'], extra=['Es tía', 'Es la tía', 'Es mi tía'], negatives=['Es nuestro tío']),
 Task('gloss-uncle', 'gloss', 'PRACTICE', '3 · Entiende: mi tío',
      'Lee: Osaba.\nEscribe en español qué dice, con una palabra o una frase corta.',
      'Nuestro tío',
      f'{HABE} traduce Osaba. como «Nuestro tío» (el «nuestro» lo da la pregunta anterior): osaba = tío. {GV} confirma osaba como «Tío».{NOTE_FICHA}',
      ['FAMILY', 'MODELS'], shows=['Osaba.'], extra=['Tío', 'El tío', 'Mi tío'], negatives=['Nuestra tía']),
 Task('gloss-cousins', 'gloss', 'PRACTICE', '4 · Entiende: mis primos',
      'Lee: Lehengusuak dira.\nEscribe en español qué dice, con una frase corta.',
      'Son nuestros primos',
      f'{HABE} responde Lehengusuak dira a la pregunta por los hijos e hijas de la tía o del tío: lehengusuak = primos y primas, dira = son.' + NOTE_FREE.format(ficha='«Nuestras/os primas/os»') + f' {GV} confirma la raíz: Lehengusua y Lehengusu-lehengusinak (primos y primas).',
      ['FAMILY', 'MODELS'], shows=['Lehengusuak dira.'], extra=['Son primos', 'Son primas y primos', 'Son nuestras primas y primos', 'Nuestras/os primas/os', 'Son nuestras/os primas/os'],
      spanish_gloss_is_own=True, negatives=['Son nuestros abuelos']),
 Task('gloss-grandparents', 'gloss', 'PRACTICE', '5 · Entiende: mis abuelos',
      'Lee: Aitona-amonak dira.\nEscribe en español qué dice, con una frase corta.',
      'Son nuestros abuelos',
      f'{HABE} responde Aitona-amonak dira a la pregunta por los padres de nuestros padres: aitona-amonak = abuelos y abuelas, dira = son.' + NOTE_FREE.format(ficha='«Son nuestras/os abuelas/os»') + f' {GV} lista Aitona-amonak como «Abuelos (abuelo y abuela)».',
      ['FAMILY', 'MODELS'], shows=['Aitona-amonak dira.'], extra=['Son abuelos', 'Son abuelas y abuelos', 'Son nuestras abuelas y abuelos', 'Son nuestras/os abuelas/os'],
      spanish_gloss_is_own=True, negatives=['Son nuestros padres']),
 Task('gloss-parents', 'gloss', 'PRACTICE', '6 · Entiende: mi padre y mi madre',
      'Lee: Gure aita eta ama gure gurasoak dira.\nEscribe en español qué dice, con una frase corta.',
      'Nuestro padre y nuestra madre son nuestros progenitores',
      f'{HABE} traduce Gure aita eta ama gure gurasoak dira como «Nuestro padre y nuestra madre son nuestros progenitores»: aita = padre, ama = madre, gurasoak = progenitores (padres). {GV} lista Aita, Ama y Gurasoak («Padres (padre y madre)»). «Padres» es un sinónimo habitual del autor, no de la ficha.{NOTE_FICHA}',
      ['FAMILY', 'MODELS'], shows=['Gure aita eta ama gure gurasoak dira.'], extra=['Nuestro padre y nuestra madre son nuestros padres'], negatives=['Nuestro padre y nuestra madre son nuestros abuelos']),
 Task('write-aunt', 'write', 'PRACTICE', '7 · Escribe: es mi tía',
      f'Te preguntan quién es la hermana de tu padre. Escribe en euskera «Es nuestra tía». {WRITE}',
      'Izeba da.',
      f'{HABE} da Izeba da. para «Es nuestra tía»: izeba = tía, da = es. Se acepta la misma frase sin el punto final. Osaba es «tío», no «tía».',
      ['FAMILY', 'MODELS'], negatives=['Osaba.']),
 Task('write-uncle', 'write', 'PRACTICE', '8 · Escribe: mi tío',
      f'Te preguntan quién es el hermano de tu madre. Escribe en euskera «Nuestro tío». {WRITE}',
      'Osaba.',
      f'{HABE} da Osaba. para «Nuestro tío»: osaba = tío. {GV} lo lista como «Tío». Se acepta la misma palabra sin el punto final. Izeba da es «Es nuestra tía».',
      ['FAMILY', 'MODELS'], negatives=['Izeba da.']),
 Task('write-cousins', 'write', 'PRACTICE', '9 · Escribe: son mis primos',
      f'Te preguntan qué son los hijos e hijas de tu tía o de tu tío. Escribe en euskera «Son nuestros primos (y primas)». {WRITE}',
      'Lehengusuak dira.',
      f'{HABE} da Lehengusuak dira. para «Nuestras/os primas/os»; la consigna usa una paráfrasis más natural. {GV} confirma lehengusua y lehengusu-lehengusinak. Se acepta la misma frase sin el punto final.',
      ['FAMILY', 'MODELS'], negatives=['Aitona-amonak dira.']),
 Task('write-grandparents-q', 'write', 'PRACTICE', '10 · Escribe: ¿y los padres de mis padres?',
      f'Preguntas por los abuelos. Escribe en euskera «¿Y los padres de nuestros padres?». {WRITE}',
      'Eta gure gurasoen gurasoak?',
      f'{HABE} da Eta gure gurasoen gurasoak? para «¿Y el padre y la madre de nuestra madre y nuestro padre?»; la consigna usa una paráfrasis más corta: gure gurasoen gurasoak = los padres de nuestros padres. Se acepta la misma frase sin el signo de cierre.' + ONLY_ONE,
      ['FAMILY'], negatives=['Eta gure amaren neba?']),
 Task('write-ask-father', 'write', 'PRACTICE', '11 · Escribe: ¿cómo está su padre?',
      f'Preguntas con cortesía por el padre de alguien. Escribe en euskera «¿Cómo está su padre?», con el paréntesis tal como lo da el modelo. {WRITE}',
      'Zer moduz (dago) zure aita?',
      f'{GV} da, en «Preguntar por alguien», Zer moduz (dago) zure aita? para «¿Cómo está su padre?»: zer moduz = qué tal, dago = está (el modelo lo pone entre paréntesis), zure aita = su padre. La traducción española del modelo está repartida en dos líneas del PDF y la consigna la reúne. Se acepta la misma frase sin el signo de cierre. Esta frase solo la respalda el PDF (una sola fuente); HABE no la trae.',
      ['MODELS'], negatives=['Zer moduz (dago) zure ama?']),
 Task('gap-aunt-parents', 'gap', 'PRACTICE', '12 · Completa: la hermana de mi padre y mis padres',
      'Escribe solo la palabra que falta en cada hueco.\nHueco 1, «La hermana de nuestro padre, ¿quién es?»: Gure aitaren ___, nor da?\nHueco 2, «Nuestro padre y nuestra madre son nuestros progenitores»: Gure aita eta ama gure ___ dira.',
      ['arreba', 'gurasoak'],
      f'{HABE} usa arreba (hermana) en Gure aitaren arreba, nor da? y gurasoak (padres, progenitores) en Gure aita eta ama gure gurasoak dira. Los dos huecos no se pueden intercambiar: se rechazan invertidos.' + ONLY_ONE,
      ['FAMILY'], slots=['sister', 'parents'], frames=['Gure aitaren {}, nor da?', 'Gure aita eta ama gure {} dira.'], negatives=[['gurasoak', 'arreba']]),
 Task('gap-brother-what', 'gap', 'PRACTICE', '13 · Completa: el hermano de mi madre y qué son',
      'Escribe solo la palabra que falta en cada hueco.\nHueco 1, «¿Y el hermano de nuestra madre?»: Eta gure amaren ___?\nHueco 2, «Los hijos e hijas de nuestra tía o tío, ¿qué son?»: Gure osaba edo izebaren seme-alabak, ___ dira?',
      ['neba', 'zer'],
      f'{HABE} usa neba en Eta gure amaren neba? («¿Y el hermano de nuestra madre?») y zer (qué) en Gure osaba edo izebaren seme-alabak, zer dira?. Límite: {GV} da neba como forma bizkaina de «hermano» (anaia, en general), así que la segunda fuente no confirma neba; solo HABE lo respalda. Los dos huecos no se pueden intercambiar: se rechazan invertidos.' + ONLY_ONE,
      ['FAMILY', 'MODELS'], slots=['brother', 'what'], frames=['Eta gure amaren {}?', 'Gure osaba edo izebaren seme-alabak, {} dira?'], negatives=[['zer', 'neba']]),
 Task('free-family', 'review', 'PRODUCTION', '14 · Pregunta y responde por tu familia',
      'Escribe en euskera una pregunta por una persona de la familia (por ejemplo, la hermana de tu padre) y su respuesta (por ejemplo, que es tu tía). Usa solo las fórmulas de la unidad. No incluyas nombres ni datos personales reales.\nLa producción libre siempre queda pendiente de revisión; podrás continuar. Al compararla, comprueba: ¿la pregunta usa nor da o zer dira? ¿la respuesta nombra al pariente con izeba, osaba o lehengusuak?',
      'Gure aitaren arreba, nor da? Izeba da.', FREE, ['FAMILY']),
 Task('gloss-cousins-word', 'gloss', 'REVIEW', '15 · Entiende: primos y primas',
      'Lee: Lehengusu-lehengusinak\nEscribe en español qué dice, con una o dos palabras.',
      'Primos y primas',
      f'{GV} lista Lehengusu-lehengusinak bajo «Primos (primos y primas)»: lehengusu = primo, lehengusina = prima (forma bizkaina para «prima» en el PDF). Es práctica visible de transferencia, no banco reservado ni evidencia competente de dominio. Esta forma solo la respalda el PDF (una sola fuente).',
      ['MODELS'], shows=['Lehengusu-lehengusinak'], extra=['Primos', 'Los primos y las primas', 'Primos (primos y primas)'], spanish_gloss_is_own=False, negatives=['Abuelos']),
]

SPEC = UnitSpec(
 prefix='d11.personal.family.', package_id='euskera.personal.familia',
 title='Mi familia · nombrar parientes y preguntar por ellos', folder='personal-family', dossier='personal-family-checks.json',
 unit_title='Mi familia · nombrar parientes y preguntar por ellos (práctica A1 propuesta)',
 objective='Entender y escribir los nombres de los parientes más cercanos (padres, tía, tío, primos, abuelos) y preguntar por ellos, con frases modelo literales de una ficha pública de HABE y contrastando los nombres con el PDF de modelos de conversación del Gobierno Vasco; A1 propuesto. Es práctica guiada de frases modelo; la producción libre queda pendiente de revisión; escucha, oral e interacción real ausentes.',
 situation_es='Mi familia · Objetivo: nombrar a tus parientes más cercanos y preguntar quién es quién o cómo está alguien. Todo el euskera es literal de las fuentes públicas citadas (HABE, Familia-izenak, y Gobierno Vasco, Modelos de conversaciones); no hay diálogos inventados. A1 propuesto; práctica personal sin revisión profesional. Trabajarás escribiendo (sin elegir letras); los errores no puntúan y lo no contrastado queda pendiente de revisión.',
 input_es='Repasa las fórmulas, porque ahora las escribirás. Gure aita eta ama gure gurasoak dira: nuestro padre y nuestra madre son nuestros progenitores (gurasoak = padres). Gure aitaren arreba, nor da? Izeba da: la hermana de nuestro padre, ¿quién es? Es nuestra tía (izeba = tía). Eta gure amaren neba? Osaba: ¿y el hermano de nuestra madre? Nuestro tío (osaba = tío). Gure osaba edo izebaren seme-alabak, zer dira? Lehengusuak dira: los hijos e hijas de nuestra tía o tío, ¿qué son? Son primos y primas (lehengusuak). Eta gure gurasoen gurasoak? Aitona-amonak dira: ¿y los padres de nuestros padres? Son los abuelos (aitona-amonak). Para preguntar con cortesía por alguien: Zer moduz (dago) zure aita? (¿cómo está su padre?). El PDF del Gobierno Vasco confirma los nombres, pero da neba como forma bizkaina de «hermano»; el uso de neba en «el hermano de nuestra madre» solo lo respalda HABE. Copia la ortografía exacta; el signo final puede omitirse. Una respuesta no prevista no es un error: queda pendiente de revisión.',
 glossary=[('HABE · Familia-izenak', CORPUS['FAMILY']),
           ('Gobierno Vasco · Modelos de conversaciones, parientes', CORPUS['MODELS'])],
 tasks=TASKS,
 vocabulary=[('parents', 'gurasoak', 'padres (padre y madre); en Gure aita eta ama gure gurasoak dira'),
             ('aunt', 'izeba', 'tía; en Izeba da'),
             ('uncle', 'osaba', 'tío; en Osaba'),
             ('cousins', 'Lehengusuak', 'primos y primas; en Lehengusuak dira'),
             ('grandparents', 'Aitona-amonak', 'abuelos y abuelas; en Aitona-amonak dira')],
 sources=SOURCES, corpus=CORPUS, origin_ref='contenido_personal_d11/ORIGEN_PERSONAL.md#encargo-y-procedencia',
 permission='encargo-original-uso-personal-d11-2026-12-13', author='Asistente Claude (generación IA; sin revisor humano)',
 generation_model='Claude (Anthropic), generación IA; identificador de despliegue no registrado en este manifiesto',
 generation_missing=['Versión exacta del modelo no registrada; se declara la incertidumbre sin inventar una revisión.'],
 provenance_note='Unidad original generada por IA (Claude), por encargo del 13/12/2026 de crear la siguiente unidad A1/A2 a partir del índice de materiales: la familia, con una ficha de HABE y el PDF de modelos de conversación del Gobierno Vasco como segunda fuente. A1 propuesto; contraste documental sin revisor profesional.',
 rights_basis_es='Encargo del 13/12/2026 para crear e integrar una unidad original de uso personal. Tareas y explicaciones originales; fuentes consultadas y enlazadas; solo se citan frases cortas como modelo y no se incorpora ningún PDF, audio, vídeo, imagen o curso externo. La ficha de HABE y el PDF del Gobierno Vasco no declaran licencia abierta para este uso: se enlazan y se citan fragmentos mínimos. Sin permiso de distribución pública.',
 created_at='2026-12-13T00:00:00Z')

if __name__ == '__main__':
    run(SPEC, ROOT)
