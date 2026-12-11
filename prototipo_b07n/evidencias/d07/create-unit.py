"""D07 · ¿A qué hora abre y cierra? Horas y horarios. Segunda unidad hecha con el kit (esquema v2, ver evidencias/unit_kit).

Uso, desde la raíz del repositorio:   python -I -X utf8 prototipo_b07n/evidencias/d07/create-unit.py [--strict]
Todo el euskera sale del corpus de `CORPUS` (frases cortas literales de las fuentes, con su cita); el kit rechaza cualquier otro.
Los PDF de R01 y R05 están solo en materiales_locales/ (ignorada por Git): no se copian al repositorio.
"""
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'unit_kit'))
from unit_kit import Task, UnitSpec, run  # noqa: E402

ROOT = Path(__file__).resolve().parents[3]

SOURCES = [
 dict(id='HOURS', url='https://www.euskadi.eus/contenidos/informacion/6503/es_2415/adjuntos/ModelosdeConversaciones_CAST.pdf#page=23',
      title='Gobierno Vasco · Modelos de conversaciones: castellano-euskera (Hizketa-ereduak, 1.ª ed. 2015)',
      locator='apartado «03. El tiempo cronológico / 03. Denbora kronologikoa» y «La hora / Ordua»; páginas impresas 22-25 (visor del PDF: 23-26)',
      checked_on='2026-12-11',
      finding_es='Edición digital en castellano de la ficha oficial del Gobierno Vasco (PDF de 1,24 MB, descargado el 11/12/2026 solo a materiales_locales/; no se incorpora al repositorio). Tabla bilingüe castellano-euskera con las preguntas por la hora y por la apertura y el cierre (irekitzen / ixten dute), las horas en punto, y media, y cuarto, menos y los intervalos «de ... a ...». Se usan frases cortas literales como modelo. La consigna en español es propia salvo cuando se indica que es la del PDF. No se usan las lecturas de 24 horas (p. ej. las de 16:05 o 22:10), ni las líneas con «(ago)» entre paréntesis, ni «ordubata» en una sola palabra (posible errata). Respalda estas frases, no una regla general.'),
 dict(id='NORM', url='https://www.euskaltzaindia.eus/dok/arauak/Araua_0203.pdf#page=53',
      title='Euskaltzaindia · EBO (VI). Zenbakizko adierazpenak (norma 203)',
      locator='§14 «Ordua adieraztea»: 14.2 (nota 34), 14.3.1, 14.3.2.3, 14.3.2.4 y 14.3.2.5; páginas 48-60 (la numeración impresa coincide con la del visor)',
      checked_on='2026-12-11',
      finding_es='Norma oficial del batua (licencia de Arauak: CC BY-NC-SA 3.0 España: atribución, uso no comercial y compartir igual; aviso en https://www.euskaltzaindia.eus/lege-oharra). PDF de 1,21 MB descargado el 11/12/2026 solo a materiales_locales/. Contrasta a R01: la hora se lee en el sistema de 12 horas con la parte del día delante (Goizeko bostak), eta laurden / eta erdiak para 15 y 30 minutos, gutxi para lo que falta hasta la hora siguiente, y lo escrito con cifras (09:00-13:00) se lee con -etatik / -etara. La norma considera poco habitual la lectura de 24 horas. Se citan fragmentos breves; no valida otras flexiones.'),
 dict(id='SCHOOL', url='https://www.ikasbil.eus/es/hasi-hizketan-fitxa?articleId=16278364', title='HABE · Comienza a hablar (Hasi hizketan) · Eskolen ordutegia',
      locator='ficha 16278364 (A1, 25/01/2006), primeros turnos del diálogo: levantarse',
      checked_on='2026-12-11',
      finding_es='Diálogo A1 con traducción paralela oficial al español y al francés. Consultada la página el 11/12/2026; no se descarga ni se usa el audio enlazado (no comprobado). Respalda solo la pregunta Zer ordutan jaikitzen zara normalean? («¿A qué hora te sueles levantar?») y la respuesta Zazpietan, gutxi gora behera. («A las siete, más o menos»). La ficha escribe «gutxi gora behera» en tres palabras y R01 «gutxi gorabehera» en una: se respeta la grafía de la ficha y la otra queda pendiente de revisión.')]

# Corpus de euskera literal. Cada línea es una frase corta tal como aparece en la fuente. Adaptaciones documentadas (como la barra de D06):
#  · tabla «¿A qué hora cierra __?»: cada fila de la tabla se lee como una pregunta completa;
#  · «(Goizeko) zortzietatik...»: el paréntesis marca texto opcional, se admite con y sin él;
#  · «Bai, hirurak bost gutxi dira.»: se usa sin «Bai,»;
#  · R05, «bederatzietatik ordu batera. [edo: ordu bata arte]»: se leen las dos alternativas que la norma da.
CORPUS = dict(
 HOURS=['Zer ordu da, mesedez?', 'Zer ordu da?', 'Zer ordutan?', 'Zer ordutatik zer ordutara?',
        'Zer ordutan irekitzen dute arratsaldean?', 'Zer ordutan ixten dute leihatila?', 'Zer ordutan ixten dute ile-apaindegia?',
        'Zer ordutan ixten dute jatetxea?', 'Zer ordutan ixten dute taberna?',
        'Goizeko hamarrak dira.', 'Arratsaldeko bostak dira.', 'Laurak eta laurden dira.', 'Hamaika eta erdiak dira.',
        'Hamaikak eta laurden dira.', 'Hirurak bost gutxi dira.', 'Hurrengo filma sei eta erdietan hasiko da.',
        'Goizeko zortzietatik gaueko bederatzi eta erdietara', 'Zortzietatik gaueko bederatzi eta erdietara',
        'Goizeko bederatzietatik eguerdiko ordu bat eta erdietara.',
        'Goizeko hamarretatik eguerdiko ordu bietara eta arratsaldeko lauretatik gaueko hamarretara.'],
 NORM=['Zer ordu da?', 'Zer ordutan?', 'Zer ordutatik?', 'Zer ordutara?', 'Zer ordu arte?',
       'Goizeko bostak', 'Arratsaldeko zazpiak eta hamar', 'hirurak eta laurden', 'hiru eta erdiak', 'bostak laurden gutxi',
       'bederatzietatik ordu batera', 'bederatzietatik ordu bata arte', 'hiruretatik bost eta erdietara'],
 SCHOOL=['Zer ordutan jaikitzen zara normalean?', 'Zazpietan, gutxi gora behera.', 'Zazpietan'])

R01 = 'R01 (Gobierno Vasco, Modelos de conversaciones, pp. 22-25)'
R05 = 'norma 203 de Euskaltzaindia'
WRITE = 'Escríbelo de memoria; puedes omitir el signo final.'
NOTE_PDF_ES = ' La traducción al español es la del propio PDF.'
FREE = 'Modelo de comparación, no solución única: combina dos fórmulas de R01. Incluso si coincide, queda needs_review. Se comprueba que el escrito se guarda, no su corrección lingüística ni un nivel.'

TASKS = [
 Task('write-ask', 'write', 'PRACTICE', '1 · Escribe: ¿qué hora es?',
      f'Quieres saber la hora. Escribe en euskera «¿Qué hora es?». {WRITE}',
      'Zer ordu da?',
      f'{R01}, p. 24 (cabecera «¿Qué hora es? / Zer ordu da?»), da Zer ordu da? para «¿qué hora es?» y, en p. 22, la versión cortés Zer ordu da, mesedez? («¿Qué hora es, por favor?»); la {R05} (§14.3.2) abre sus tablas con la misma pregunta. Zer ordutan? es otra pregunta («¿a qué hora?»). Se acepta también con mesedez y sin el signo final.',
      ['HOURS', 'NORM'], extra=['Zer ordu da, mesedez?'], negatives=['Zer ordutan?']),
 Task('write-open', 'write', 'PRACTICE', '2 · Escribe: ¿a qué hora abren?',
      f'Quieres saber cuándo abren por la tarde. Escribe en euskera «¿A qué hora abren por la tarde?». {WRITE}',
      'Zer ordutan irekitzen dute arratsaldean?',
      f'{R01}, p. 22, da esta pregunta para «¿A qué hora abren por la tarde?»: irekitzen dute = abren. Zer ordutan ... ? pregunta «a qué hora», como en la tabla de la {R05}. Preguntar por el cierre usa otro verbo (ixten dute, tarea 3). Se acepta la misma frase sin el signo final.',
      ['HOURS', 'NORM'], negatives=['Zer ordutan ixten dute taberna?']),
 Task('write-close', 'write', 'PRACTICE', '3 · Escribe: ¿a qué hora cierra el bar?',
      f'Ahora quieres saber cuándo cierra el bar. Escribe en euskera «¿A qué hora cierra el bar?». {WRITE}',
      'Zer ordutan ixten dute taberna?',
      f'{R01}, p. 22, tiene una tabla «¿A qué hora cierra la taquilla / la peluquería / el restaurante / el bar?» con Zer ordutan ixten dute + leihatila / ile-apaindegia / jatetxea / taberna. Cada fila se lee como una pregunta completa. Aquí se pide el bar (taberna); jatetxea es el restaurante. Se acepta la misma frase sin el signo final.',
      ['HOURS'], negatives=['Zer ordutan ixten dute jatetxea?', 'Zer ordutan irekitzen dute arratsaldean?']),
 Task('gap-open-close', 'gap', 'PRACTICE', '4 · Completa: abrir y cerrar',
      'Escribe solo la palabra que falta en cada hueco.\nHueco 1, «¿A qué hora abren por la tarde?»: Zer ordutan ___ dute arratsaldean?\nHueco 2, «¿A qué hora cierran el bar?»: Zer ordutan ___ dute taberna?',
      ['irekitzen', 'ixten'],
      f'{R01}, p. 22, usa irekitzen dute para «abren» y ixten dute para «cierran». Los dos huecos no se pueden intercambiar: cambiarían el significado de cada pregunta, por eso se rechazan invertidos.',
      ['HOURS'], slots=['opens', 'closes'], frames=['Zer ordutan {} dute arratsaldean?', 'Zer ordutan {} dute taberna?'], negatives=[['ixten', 'irekitzen']]),
 Task('write-pm', 'write', 'PRACTICE', '5 · Escribe: las cinco de la tarde',
      f'Te dicen la hora: «Son las cinco de la tarde.» Escríbela en euskera. {WRITE}',
      'Arratsaldeko bostak dira.',
      f'{R01}, p. 22, da Arratsaldeko bostak dira. para «Son las cinco de la tarde.» y Goizeko hamarrak dira. para «las diez de la mañana». La {R05} (§14.2, nota 34) confirma que al hablar se pone la parte del día delante de la hora (Goizeko bostak, Arratsaldeko zazpiak eta hamar). «Son las ...» acaba en -ak dira. Se acepta la misma frase sin el punto final.',
      ['HOURS', 'NORM'], negatives=['Goizeko hamarrak dira.']),
 Task('write-half', 'write', 'PRACTICE', '6 · Escribe: las once y media',
      f'Escribe en euskera «Son las once y media.». {WRITE}',
      'Hamaika eta erdiak dira.',
      f'{R01}, pp. 22 y 24, da Hamaika eta erdiak dira. para «Son las once y media.» La {R05} (§14.3.2.4) usa el mismo patrón, hiru eta erdiak, y recomienda poner el plural solo en erdi. Hamaikak eta laurden dira. es «las once y cuarto», otra hora. Se acepta la misma frase sin el punto final.',
      ['HOURS', 'NORM'], negatives=['Hamaikak eta laurden dira.']),
 Task('gloss-quarter', 'gloss', 'PRACTICE', '7 · Entiende: y cuarto',
      'Lee: Laurak eta laurden dira.\nEscribe en español qué hora es, con una frase corta.',
      'Son las cuatro y cuarto.',
      f'{R01}, p. 22, traduce Laurak eta laurden dira. como «Son las cuatro y cuarto.»{NOTE_PDF_ES} La {R05} (§14.3.2.3) da el mismo patrón, hirurak eta laurden (las tres y cuarto): laurden = cuarto. «Y media» es eta erdiak, otra hora.',
      ['HOURS', 'NORM'], shows=['Laurak eta laurden dira.'], negatives=['Son las cuatro y media.']),
 Task('gloss-minus', 'gloss', 'PRACTICE', '8 · Entiende: menos',
      'Lee: Hirurak bost gutxi dira.\nEscribe en español qué hora es, con una frase corta.',
      'Son las tres menos cinco.',
      f'{R01}, p. 22, traduce esta frase (con «Bai,» delante en el PDF) como «Sí, son las tres menos cinco.» y la {R05} (§14.3.2.5) explica que gutxi indica lo que falta para la hora siguiente (bostak laurden gutxi). Es distinto de eta («y»): las tres y cinco sería otra hora.',
      ['HOURS', 'NORM'], shows=['Hirurak bost gutxi dira.'], negatives=['Son las tres y cinco.']),
 Task('write-film', 'write', 'PRACTICE', '9 · Escribe: a las seis y media',
      f'En el cine te informan: «La próxima película empezará a las seis y media.» Escríbelo en euskera. {WRITE}',
      'Hurrengo filma sei eta erdietan hasiko da.',
      f'{R01}, p. 22, da esta frase para «La próxima película empezará a las seis y media.»{NOTE_PDF_ES} Para «a las ...» la hora lleva -etan (sei eta erdietan), mientras que «son las ...» termina en -ak dira (tarea 6); es el contraste entre Zer ordutan? y Zer ordu da?. Se acepta la misma frase sin el punto final.',
      ['HOURS', 'NORM']),
 Task('write-interval', 'write', 'PRACTICE', '10 · Escribe: de ocho a nueve y media',
      f'Un cartel dice que la tienda abre «de ocho de la mañana a nueve y media de la noche». Escribe ese horario en euskera. {WRITE}',
      'Goizeko zortzietatik gaueko bederatzi eta erdietara',
      f'{R01}, p. 24, en la sección «¿Desde qué hora a qué hora? / Zer ordutatik zer ordutara?», da «De ocho de la mañana a nueve y media de la noche» como (Goizeko) zortzietatik gaueko bederatzi eta erdietara; el paréntesis marca «Goizeko» como opcional, así que se acepta con y sin él. «Desde» es -etatik y «hasta» es -etara. Es otro intervalo documentado el de Goizeko bederatzietatik eguerdiko ordu bat eta erdietara (09:00 a 13:30), que se rechaza aquí.',
      ['HOURS'], extra=['Zortzietatik gaueko bederatzi eta erdietara'], negatives=['Goizeko bederatzietatik eguerdiko ordu bat eta erdietara.']),
 Task('gloss-split', 'gloss', 'PRACTICE', '11 · Entiende: horario partido',
      'Lee: Goizeko hamarretatik eguerdiko ordu bietara eta arratsaldeko lauretatik gaueko hamarretara.\nEscribe en español el horario, de qué hora a qué hora.',
      'De diez de la mañana a dos del mediodía y de cuatro de la tarde a diez de la noche.',
      f'{R01}, p. 24, traduce esta frase como «De diez de la mañana a dos del mediodía y de cuatro de la tarde a diez de la noche», con la columna numérica 10:00-14:00 y 16:00-22:00 en la misma tabla.{NOTE_PDF_ES} Es un horario partido: abre por la mañana, cierra al mediodía y vuelve a abrir por la tarde. Se acepta también la forma con cifras, tomada de esa columna.',
      ['HOURS'], shows=['Goizeko hamarretatik eguerdiko ordu bietara eta arratsaldeko lauretatik gaueko hamarretara.'], extra=['De 10:00 a 14:00 y de 16:00 a 22:00'], spanish_gloss_is_own=False),
 Task('write-digits', 'write', 'PRACTICE', '12 · Escribe: lo escrito con cifras',
      f'En el horario escrito de una escuela pone «Mañana: 09:00-13:00». Según la norma 203, se lee «de nueve a una». Escribe esas dos horas en euskera: la de inicio y la de fin, sin «por la mañana». {WRITE}',
      'bederatzietatik ordu batera',
      f'La {R05} (§14.3.1) da, para el horario escolar de la mañana 09:00-13:00, la lectura «bederatzietatik ordu batera» [o: ordu bata arte]; es el mismo patrón -etatik / -etara de R01. Contraste: 15:00-17:30 se lee hiruretatik bost eta erdietara, otro horario de la misma tabla, que aquí se rechaza. Se acepta también la forma con arte que la norma da entre corchetes.',
      ['NORM', 'HOURS'], extra=['bederatzietatik ordu bata arte'], negatives=['hiruretatik bost eta erdietara']),
 Task('free-hours', 'review', 'PRODUCTION', '13 · Tus dos preguntas',
      'Escribe en euskera una pregunta para saber a qué hora abren por la tarde y otra para saber a qué hora cierra el bar. Usa solo las fórmulas de la unidad. No incluyas direcciones ni datos personales reales.\nLa producción libre siempre queda pendiente de revisión; podrás continuar. Al compararla, comprueba: ¿empieza por Zer ordutan? ¿distingue irekitzen de ixten?',
      'Zer ordutan irekitzen dute arratsaldean? Zer ordutan ixten dute taberna?', FREE, ['HOURS']),
 Task('write-routine', 'write', 'REVIEW', '14 · Una respuesta con hora',
      f'En un diálogo de HABE te preguntan: Zer ordutan jaikitzen zara normalean? («¿A qué hora te sueles levantar?»). Responde como en el modelo: «A las siete, más o menos». {WRITE}',
      'Zazpietan, gutxi gora behera.',
      'HABE, Comienza a hablar (Eskolen ordutegia, A1), traduce Zer ordutan jaikitzen zara normalean? como «¿A qué hora te sueles levantar?» y su respuesta Zazpietan, gutxi gora behera. como «A las siete, más o menos». La hora lleva -etan, como en R01 (sei eta erdietan, tarea 9). La ficha escribe «gutxi gora behera» en tres palabras y R01 «gutxi gorabehera» en una: se respeta la grafía de la ficha y la otra queda pendiente de revisión. Se acepta también solo Zazpietan. Es práctica visible de transferencia, no banco reservado ni evidencia competente de dominio.',
      ['SCHOOL', 'HOURS'], shows=['Zer ordutan jaikitzen zara normalean?'], extra=['Zazpietan']),
]

SPEC = UnitSpec(
 prefix='d07.personal.hours.', package_id='euskera.personal.horarios',
 title='¿A qué hora abre y cierra? · horas y horarios', folder='personal-hours', dossier='personal-hours-checks.json',
 unit_title='¿A qué hora abre y cierra? · horas y horarios (práctica A1 propuesta)',
 objective='Preguntar y entender la hora, a qué hora abren y cierran los sitios y de qué hora a qué hora, escribiendo frases modelo literales de fuentes públicas y contrastando la escritura con la norma 203 de Euskaltzaindia; A1 propuesto, con partes cercanas a A2. Es práctica guiada de frases modelo; la producción libre queda pendiente de revisión; escucha, oral e interacción real ausentes.',
 situation_es='Horas y horarios · Objetivo: preguntar qué hora es y a qué hora abren y cierran los sitios, y entender un horario. Todo el euskera es literal de documentos públicos citados (Gobierno Vasco, Euskaltzaindia y HABE); no hay diálogos inventados. A1 propuesto; práctica personal sin revisión profesional. Trabajarás escribiendo (sin elegir letras); los errores no puntúan y lo no contrastado queda pendiente de revisión.',
 input_es='Repasa las fórmulas, porque ahora las escribirás. Zer ordu da?: ¿qué hora es? Zer ordutan?: ¿a qué hora? Zer ordutatik zer ordutara?: ¿desde qué hora hasta qué hora? irekitzen dute: abren; ixten dute: cierran. «Son las ...» termina en -ak dira (Hamaika eta erdiak dira; Laurak eta laurden dira); «a las ...» lleva -etan (sei eta erdietan); gutxi es «menos» (Hirurak bost gutxi dira). La norma 203 de Euskaltzaindia lo confirma: al hablar se pone la parte del día delante (Goizeko bostak), y lo escrito con cifras se lee con -etatik / -etara (09:00-13:00: bederatzietatik ordu batera). R01 trae también lecturas de 24 horas (por ejemplo las de 16:05 y 22:10), que la norma considera poco habituales: no se piden aquí. Copia la ortografía exacta; el signo final puede omitirse. Una respuesta no prevista no es un error: queda pendiente de revisión.',
 glossary=[('Gobierno Vasco · Modelos de conversaciones, pp. 22-25', CORPUS['HOURS'][:2] + ['Zer ordutan irekitzen dute arratsaldean?', 'Zer ordutan ixten dute taberna?', 'Arratsaldeko bostak dira.',
                'Hamaika eta erdiak dira.', 'Laurak eta laurden dira.', 'Hirurak bost gutxi dira.', 'Hurrengo filma sei eta erdietan hasiko da.',
                'Goizeko zortzietatik gaueko bederatzi eta erdietara',
                'Goizeko hamarretatik eguerdiko ordu bietara eta arratsaldeko lauretatik gaueko hamarretara.']),
           ('Euskaltzaindia · norma 203, §14', CORPUS['NORM'][:5] + ['hiru eta erdiak', 'bederatzietatik ordu batera']),
           ('HABE · Eskolen ordutegia', CORPUS['SCHOOL'][:2])],
 tasks=TASKS,
 vocabulary=[('opens', 'irekitzen dute', 'abren; en Zer ordutan irekitzen dute arratsaldean?'),
             ('closes', 'ixten dute', 'cierran; en Zer ordutan ixten dute taberna?'),
             ('half', 'eta erdiak', 'y media; en Hamaika eta erdiak dira'),
             ('quarter', 'eta laurden', 'y cuarto; en Laurak eta laurden dira'),
             ('less', 'gutxi', 'menos (para la hora siguiente); en Hirurak bost gutxi dira')],
 sources=SOURCES, corpus=CORPUS, origin_ref='contenido_personal_d07/ORIGEN_PERSONAL.md#encargo-y-procedencia',
 permission='encargo-original-uso-personal-d07-2026-12-11', author='Asistente Claude (generación IA; sin revisor humano)',
 generation_model='Claude (Anthropic), generación IA; identificador de despliegue no registrado en este manifiesto',
 generation_missing=['Versión exacta del modelo no registrada; se declara la incertidumbre sin inventar una revisión.'],
 provenance_note='Unidad original generada por IA (Claude), por encargo del 11/12/2026 de crear la siguiente unidad A1/A2 a partir de materiales_locales/: horas y horarios, con R01 (Gobierno Vasco), contrastada con la norma 203 (Euskaltzaindia) y con un diálogo de HABE. A1 propuesto; contraste documental sin revisor profesional.',
 rights_basis_es='Encargo del 11/12/2026 para crear e integrar una unidad original de uso personal. Tareas y explicaciones originales; fuentes consultadas y enlazadas; solo se citan frases cortas como modelo y no se incorpora ningún PDF, audio, imagen o curso externo. La norma 203 está bajo CC BY-NC-SA 3.0 España (atribución, uso no comercial, compartir igual). El PDF del Gobierno Vasco y la ficha de HABE no declaran licencia abierta: se enlazan y se citan fragmentos mínimos. Sin permiso de distribución pública.')

if __name__ == '__main__':
    run(SPEC, ROOT)
