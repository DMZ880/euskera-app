"""D08 · ¿Qué quieres beber? Pedir y ofrecer bebidas. Tercera unidad hecha con el kit (esquema v2, ver evidencias/unit_kit).

Uso, desde la raíz del repositorio:   python -I -X utf8 prototipo_b07n/evidencias/d08/create-unit.py [--strict]
Todo el euskera sale del corpus de `CORPUS` (frases cortas literales de las transcripciones, con su cita); el kit rechaza cualquier otro.
Las dos fichas son páginas web de HABE: se leyeron en el navegador y no se descargó ningún archivo.
"""
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'unit_kit'))
from unit_kit import Task, UnitSpec, run  # noqa: E402

ROOT = Path(__file__).resolve().parents[3]

SOURCES = [
 dict(id='DRINKS', url='https://www.ikasbil.eus/es/dokutekako-fitxa?articleId=39830814',
      title='HABE · Dokuteka · Edarien izenak (Ingura A1)',
      locator='ficha 39830814 (A1, ficha fechada 10/11/2026): transcripción paralela de 8 enunciados con título',
      checked_on='2026-12-11',
      finding_es='Ficha de HABE con vídeo enlazado (no se archiva ni se usa) y transcripción en euskera con traducción paralela al español, inglés y francés. Consultada la página y desplegada la transcripción el 11/12/2026; no se descarga ningún archivo. Se usan frases cortas literales como modelo, con la traducción al español de la propia ficha: preguntar si hay sed, ofrecer agua, zumo, vino, refresco, sidra y chacolí, y la frase final sobre la cerveza. Respalda estas frases, no una regla general de cómo se ofrece una bebida.'),
 dict(id='COFFEE', url='https://www.ikasbil.eus/es/dokutekako-fitxa?articleId=39984003',
      title='HABE · Dokuteka · Zer kafe eskatuko duzu? (Ingura A1)',
      locator='ficha 39984003 (A1, ficha fechada 16/10/2026): transcripción paralela de 11 filas',
      checked_on='2026-12-11',
      finding_es='Ficha de HABE con vídeo enlazado (no se archiva ni se usa) y transcripción con traducción paralela al español, inglés y francés. Consultada y desplegada la transcripción el 11/12/2026; no se descarga ningún archivo. Se usan frases cortas literales con la traducción española de la ficha para los tipos de café (kafe hutsa, deskafeinatua, kafesnea) y tres preguntas del diálogo. La fila inicial en castellano de la ficha («que queremos solo café?») continúa una frase de introducción y no se usa como traducción de Kafea bakarrik?. Respalda estas frases, no una regla general.')]

# Corpus de euskera literal. Cada línea es una frase corta tal como aparece en la transcripción. Adaptaciones documentadas:
#  · «Baso bat ur nahi duzu?» y «Zuku bat?» llevan el signo final en la ficha; se admiten con y sin él;
#  · el hueco de la tarea 4 se rellena con una palabra que sale de esas mismas frases.
CORPUS = dict(
 DRINKS=['Edariak', 'Egarri zara?', 'Baso bat ur nahi duzu?', 'Zuku bat?', 'Agian ardoa?', 'Edo freskagarri bat?',
         'Sagardoa ere badugu', 'Txakolina ere bai', 'A! Zuk garagardo bat nahi duzu!'],
 COFFEE=['Kafea bakarrik?', 'Kafe hutsa', 'Kafeinarik gabea?', 'Deskafeinatua', 'Eta kafea esne pixka batekin?', 'Ebakia',
         'Eta kafea esnearekin eta katilu handian?', 'Kafesnea', 'Eta kafea gustatzen ez bazaizu?', 'Txokolatea edo infusioa'])

R08 = 'La ficha «Edarien izenak» (HABE, Ingura A1)'
R09 = 'La ficha «Zer kafe eskatuko duzu?» (HABE, Ingura A1)'
WRITE = 'Escríbelo de memoria; puedes omitir el signo final.'
NOTE_FICHA = ' La traducción al español es la de la propia ficha.'
FREE = 'Modelo de comparación, no solución única: combina dos preguntas de la ficha de bebidas. Incluso si coincide, queda needs_review. Se comprueba que el escrito se guarda, no su corrección lingüística ni un nivel.'

TASKS = [
 Task('write-thirst', 'write', 'PRACTICE', '1 · Escribe: ¿tienes sed?',
      f'Quieres saber si alguien tiene sed. Escribe en euskera «¿Tienes sed?». {WRITE}',
      'Egarri zara?',
      f'{R08} da Egarri zara? para «¿Tienes sed?». Se acepta la misma frase sin el signo final.',
      ['DRINKS']),
 Task('write-water', 'write', 'PRACTICE', '2 · Escribe: ¿quieres un vaso de agua?',
      f'Ofreces agua. Escribe en euskera «¿Quieres un vaso de agua?». {WRITE}',
      'Baso bat ur nahi duzu?',
      f'{R08} da Baso bat ur nahi duzu? para «¿Quieres un vaso de agua?»: baso bat = un vaso, ur = agua, nahi duzu = quieres. Zuku bat? («¿Un zumo?») es otra oferta. Se acepta la misma frase sin el signo final.',
      ['DRINKS'], negatives=['Zuku bat?']),
 Task('write-juice', 'write', 'PRACTICE', '3 · Escribe: ¿un zumo?',
      f'Ofreces ahora un zumo, en una frase corta. Escribe en euskera «¿Un zumo?». {WRITE}',
      'Zuku bat?',
      f'{R08} da Zuku bat? para «¿Un zumo?»: zuku = zumo, bat = un/uno. Se acepta la misma frase sin el signo final.',
      ['DRINKS'], negatives=['Baso bat ur nahi duzu?']),
 Task('gap-water-juice', 'gap', 'PRACTICE', '4 · Completa: agua y zumo',
      'Escribe solo la palabra que falta en cada hueco.\nHueco 1, «¿Quieres un vaso de agua?»: Baso bat ___ nahi duzu?\nHueco 2, «¿Un zumo?»: ___ bat?',
      ['ur', 'zuku'],
      f'{R08} usa ur para «agua» (Baso bat ur nahi duzu?) y zuku para «zumo» (Zuku bat?). Los dos huecos no se pueden intercambiar: cambiarían la bebida, por eso se rechazan invertidos.',
      ['DRINKS'], slots=['water', 'juice'], frames=['Baso bat {} nahi duzu?', '{} bat?'], negatives=[['zuku', 'ur']]),
 Task('gloss-wine', 'gloss', 'PRACTICE', '5 · Entiende: ¿quizás vino?',
      'Lee: Agian ardoa?\nEscribe en español qué se pregunta, con una frase corta.',
      '¿Quizás vino?',
      f'{R08} traduce Agian ardoa? como «¿Quizás vino?»{NOTE_FICHA} Agian = quizás; ardoa = el vino. Se acepta también «tal vez», que es sinónimo español añadido por el autor, no de la ficha.',
      ['DRINKS'], shows=['Agian ardoa?'], extra=['¿Tal vez vino?'], negatives=['¿Quizás cerveza?']),
 Task('write-soft', 'write', 'PRACTICE', '6 · Escribe: ¿o un refresco?',
      f'Ofreces una alternativa: «¿O un refresco?». Escríbela en euskera. {WRITE}',
      'Edo freskagarri bat?',
      f'{R08} da Edo freskagarri bat? para «¿O un refresco?»: edo = o, freskagarri = refresco. Se acepta la misma frase sin el signo final.',
      ['DRINKS'], negatives=['Zuku bat?']),
 Task('gloss-cider', 'gloss', 'PRACTICE', '7 · Entiende: sidra',
      'Lee: Sagardoa ere badugu\nEscribe en español qué dice, con una frase corta.',
      'También tenemos sidra',
      f'{R08} traduce Sagardoa ere badugu como «También tenemos sidra»{NOTE_FICHA} Sagardoa = la sidra; ere = también; badugu = tenemos. No dice que no haya otras bebidas.',
      ['DRINKS'], shows=['Sagardoa ere badugu'], negatives=['No tenemos sidra', 'También tenemos chacolí']),
 Task('write-txakoli', 'write', 'PRACTICE', '8 · Escribe: también chacolí',
      f'Añades otra bebida: «También chacolí». Escríbelo en euskera. {WRITE}',
      'Txakolina ere bai',
      f'{R08} da Txakolina ere bai para «También chacolí»: ere = también. Es otra frase que Sagardoa ere badugu («también tenemos sidra»), que aquí se rechaza. Se acepta la misma frase sin signos.',
      ['DRINKS'], negatives=['Sagardoa ere badugu']),
 Task('gloss-beer', 'gloss', 'PRACTICE', '9 · Entiende: la cerveza',
      'Lee: A! Zuk garagardo bat nahi duzu!\nEscribe en español qué dice, con una frase corta.',
      '¡Ah! ¡Tú quieres una cerveza!',
      f'{R08} traduce A! Zuk garagardo bat nahi duzu! como «¡Ah! ¡Tú quieres una cerveza!»{NOTE_FICHA} garagardo = cerveza; zuk = tú (énfasis). Es una afirmación, no una pregunta.',
      ['DRINKS'], shows=['A! Zuk garagardo bat nahi duzu!'], negatives=['¡Ah! ¡Tú quieres un vino!']),
 Task('write-black', 'write', 'PRACTICE', '10 · Escribe: café solo',
      f'En la cafetería pides «café solo». Escríbelo en euskera. {WRITE}',
      'Kafe hutsa',
      f'{R09} da Kafe hutsa para «Café solo»: kafe = café, hutsa = solo (sin nada más). Kafesnea es el café con leche, otra bebida. Se acepta la misma frase sin signos.',
      ['COFFEE'], negatives=['Kafesnea']),
 Task('gloss-decaf', 'gloss', 'PRACTICE', '11 · Entiende: deskafeinatua',
      'Lee: Deskafeinatua\nEscribe en español qué tipo de café es, con una palabra.',
      'Descafeinado',
      f'{R09} traduce Deskafeinatua como «Descafeinado»{NOTE_FICHA} Es la respuesta a Kafeinarik gabea? («¿Sin cafeína?»). Ebakia es otro café, el cortado.',
      ['COFFEE'], shows=['Deskafeinatua'], negatives=['Cortado']),
 Task('write-latte', 'write', 'PRACTICE', '12 · Escribe: café con leche',
      f'Pides un café con leche. Escribe en euskera «Café con leche». {WRITE}',
      'Kafesnea',
      f'{R09} da Kafesnea para «Café con leche» (respuesta a Eta kafea esnearekin eta katilu handian?, «¿Y café con leche y en taza grande?»). Ebakia es el cortado, otro café. Se acepta la misma frase sin signos.',
      ['COFFEE'], negatives=['Ebakia']),
 Task('gloss-little-milk', 'gloss', 'PRACTICE', '13 · Entiende: con un poco de leche',
      'Lee: Eta kafea esne pixka batekin?\nEscribe en español qué se pregunta, con una frase corta.',
      '¿Y café con un poco de leche?',
      f'{R09} traduce Eta kafea esne pixka batekin? como «¿Y café con un poco de leche?»{NOTE_FICHA} La ficha da Ebakia («cortado») como respuesta. Es distinta de Eta kafea esnearekin eta katilu handian? («¿Y café con leche y en taza grande?»), que aquí se rechaza.',
      ['COFFEE'], shows=['Eta kafea esne pixka batekin?'], negatives=['¿Y café con leche y en taza grande?']),
 Task('free-offer', 'review', 'PRODUCTION', '14 · Tus dos ofertas',
      'Escribe en euskera una pregunta para ofrecer un vaso de agua y otra para ofrecer un zumo. Usa solo las fórmulas de la unidad. No incluyas datos personales reales.\nLa producción libre siempre queda pendiente de revisión; podrás continuar. Al compararla, comprueba: ¿dice baso bat ur? ¿distingue ur de zuku?',
      'Baso bat ur nahi duzu? Zuku bat?', FREE, ['DRINKS']),
 Task('write-no-coffee', 'write', 'REVIEW', '15 · Y si no te gusta el café',
      f'En el diálogo de la ficha de cafés, tras ofrecer varios cafés, se pregunta: «¿Y si no te gusta el café?». Escríbelo en euskera. {WRITE}',
      'Eta kafea gustatzen ez bazaizu?',
      f'{R09} da Eta kafea gustatzen ez bazaizu? para «¿Y si no te gusta el café?»; la ficha continúa con Txokolatea edo infusioa («Chocolate o infusión»). Se acepta la misma frase sin el signo final. Es práctica visible de transferencia, no banco reservado ni evidencia competente de dominio.',
      ['COFFEE'], negatives=['Eta kafea esne pixka batekin?']),
]

SPEC = UnitSpec(
 prefix='d08.personal.drinks.', package_id='euskera.personal.bebidas',
 title='¿Qué quieres beber? · pedir y ofrecer bebidas', folder='personal-drinks', dossier='personal-drinks-checks.json',
 unit_title='¿Qué quieres beber? · pedir y ofrecer bebidas (práctica A1 propuesta)',
 objective='Ofrecer y entender ofertas de bebidas (agua, zumo, vino, refresco, sidra, chacolí, cerveza) y pedir los cafés más comunes, escribiendo frases modelo literales de dos fichas públicas de HABE; A1 propuesto. Es práctica guiada de frases modelo; la producción libre queda pendiente de revisión; escucha, oral e interacción real ausentes.',
 situation_es='Bebidas · Objetivo: ofrecer una bebida, entender qué te ofrecen y pedir un café. Todo el euskera es literal de las transcripciones públicas citadas (HABE, Ingura A1); no hay diálogos inventados. A1 propuesto; práctica personal sin revisión profesional. Trabajarás escribiendo (sin elegir letras); los errores no puntúan y lo no contrastado queda pendiente de revisión.',
 input_es='Repasa las fórmulas, porque ahora las escribirás. Egarri zara?: ¿tienes sed? Baso bat ur nahi duzu?: ¿quieres un vaso de agua? Zuku bat?: ¿un zumo? Agian ardoa?: ¿quizás vino? ur: agua; zuku: zumo; ardoa: el vino; sagardoa: la sidra; garagardo: cerveza; ere: también. Para el café: Kafe hutsa (café solo), Deskafeinatua (descafeinado), Ebakia (cortado), Kafesnea (café con leche). Copia la ortografía exacta; el signo final puede omitirse. Una respuesta no prevista no es un error: queda pendiente de revisión.',
 glossary=[('HABE · Edarien izenak (Ingura A1)', CORPUS['DRINKS']),
           ('HABE · Zer kafe eskatuko duzu? (Ingura A1)', CORPUS['COFFEE'])],
 tasks=TASKS,
 vocabulary=[('water', 'ur', 'agua; en Baso bat ur nahi duzu?'),
             ('juice', 'Zuku', 'zumo; en Zuku bat?'),
             ('wine', 'ardoa', 'el vino; en Agian ardoa?'),
             ('beer', 'garagardo', 'cerveza; en A! Zuk garagardo bat nahi duzu!'),
             ('latte', 'Kafesnea', 'café con leche; en Kafesnea')],
 sources=SOURCES, corpus=CORPUS, origin_ref='contenido_personal_d08/ORIGEN_PERSONAL.md#encargo-y-procedencia',
 permission='encargo-original-uso-personal-d08-2026-12-11', author='Asistente Claude (generación IA; sin revisor humano)',
 generation_model='Claude (Anthropic), generación IA; identificador de despliegue no registrado en este manifiesto',
 generation_missing=['Versión exacta del modelo no registrada; se declara la incertidumbre sin inventar una revisión.'],
 provenance_note='Unidad original generada por IA (Claude), por encargo del 11/12/2026 de crear la siguiente unidad A1/A2 a partir del índice de materiales: pedir y ofrecer bebidas, con dos fichas de HABE (Ingura A1). A1 propuesto; contraste documental sin revisor profesional.',
 rights_basis_es='Encargo del 11/12/2026 para crear e integrar una unidad original de uso personal. Tareas y explicaciones originales; fuentes consultadas y enlazadas; solo se citan frases cortas como modelo y no se incorpora ningún PDF, audio, vídeo, imagen o curso externo. Las fichas de HABE no declaran licencia abierta: se enlazan y se citan fragmentos mínimos. Sin permiso de distribución pública.')

if __name__ == '__main__':
    run(SPEC, ROOT)
