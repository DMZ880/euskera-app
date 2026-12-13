"""D10 · Mi mañana y mis horarios. Rutina de la mañana y hasta qué hora. Quinta unidad hecha con el kit (esquema v2, ver evidencias/unit_kit).

Uso, desde la raíz del repositorio:   python -I -X utf8 prototipo_b07n/evidencias/d10/create-unit.py [--strict]
Todo el euskera sale del corpus de `CORPUS` (frases cortas literales con su cita); el kit rechaza cualquier otro.
R02 es una página web de HABE (leída en el navegador, sin descargar nada). R05 es la norma 203 de Euskaltzaindia, ya guardada en materiales_locales/.
"""
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'unit_kit'))
from unit_kit import Task, UnitSpec, run  # noqa: E402

ROOT = Path(__file__).resolve().parents[3]

SOURCES = [
 dict(id='ROUTINE', url='https://www.ikasbil.eus/es/hasi-hizketan-fitxa?articleId=16278364',
      title='HABE · Comienza a hablar (Hasi hizketan) · Eskolen ordutegia',
      locator='ficha 16278364 (A1, comprensión oral): diálogo de 9 turnos con traducción paralela al castellano y al francés',
      checked_on='2026-12-13',
      finding_es='Diálogo A1 leído en el navegador el 13/12/2026; no se descarga ningún archivo ni se usa el audio enlazado. D07 ya usó de esta misma ficha solo la pregunta de la hora de levantarse y su respuesta; aquí se usan los turnos que D07 no usa: el desayuno (Eta gosaldu? / Segidan egiten dut, dutxatu eta jantzi ondoren.), la mañana (Eta zer egiten duzu gero, goizean zehar? / Erosketak egitera joaten naiz ordu biak arte, orduan bazkaltzen dut.) y el trabajo (Eta zer ordutan hasten zara lanean? / Arratsaldeko txanda daukat.). Las traducciones al español son las de la propia ficha, algo libres en algún turno («Una vez de ducharme y vestirme, en seguida»); cuando una es poco natural, la consigna usa una paráfrasis que lo dice. La ficha respalda estas frases, no una regla general de la rutina. No se usan el turno final (9:00-11:00, eskolak garaiz) ni las traducciones al francés.'),
 dict(id='NORM', url='https://www.euskaltzaindia.eus/dok/arauak/Araua_0203.pdf#page=52',
      title='Euskaltzaindia · EBO (VI). Zenbakizko adierazpenak (norma 203)',
      locator='apartado 14.3, lectura de horarios y «ordu biak» (apartado 14.3.2): páginas del visor del PDF 52-53',
      checked_on='2026-12-13',
      finding_es='Norma oficial del batua (licencia de Arauak: CC BY-NC-SA 3.0 España: atribución, uso no comercial y compartir igual; aviso en https://www.euskaltzaindia.eus/lege-oharra). PDF de 1,21 MB guardado el 11/12/2026 solo en materiales_locales/ (D07); no se descargó nada nuevo. Segunda fuente, independiente de HABE, para dos cosas: que arte marca el límite de una hora (la tabla de preguntas trae Zer ordu arte?, y el horario escolar se lee bederatzietatik ordu batera [edo: ordu bata arte]) y que con el número dos se usa la palabra ordu (ordu biak), con ordu bata como excepción en singular. No contrasta literalmente las frases completas del diálogo de HABE ni los verbos de la rutina. Las traducciones al español de estas frases cortas son propias (la norma no las traduce).')]

# Corpus de euskera literal. Cada línea es una frase corta tal como aparece en la fuente. Adaptaciones documentadas:
#  · las frases de HABE llevan punto o signo final y se admiten con y sin él;
#  · los huecos de las tareas 4 y 9 se rellenan con palabras que salen de esas mismas frases.
CORPUS = dict(
 ROUTINE=['Eta gosaldu?', 'Segidan egiten dut, dutxatu eta jantzi ondoren.', 'Eta zer egiten duzu gero, goizean zehar?',
          'Erosketak egitera joaten naiz ordu biak arte, orduan bazkaltzen dut.', 'Eta zer ordutan hasten zara lanean?',
          'Arratsaldeko txanda daukat.',
          # fragmentos literales del turno anterior (sin cambios), para los huecos y la forma «hasta las dos»
          'Erosketak egitera joaten naiz ordu biak arte', 'ordu biak arte'],
 NORM=['Zer ordu arte?', 'ordu biak / bi orenak', 'bederatzietatik ordu batera. [edo: ordu bata arte]', 'ordu bata arte'])

HABE = 'El diálogo «Eskolen ordutegia» (HABE, Comienza a hablar)'
NORMA = 'La norma 203 de Euskaltzaindia'
WRITE = 'Escríbelo de memoria; puedes omitir el signo final.'
NOTE_FICHA = ' La traducción al español es la de la propia ficha.'
NOTE_OWN = ' La traducción al español es propia (la norma no la da).'
ONLY_ONE = ' Esta frase solo la respalda el diálogo de HABE (una sola fuente).'
FREE = 'Modelo de comparación, no solución única: combina el turno de trabajo y la hora hasta la que haces algo, con las fórmulas de la unidad. Incluso si coincide, queda needs_review. Se comprueba que el escrito se guarda, no su corrección lingüística ni un nivel.'

TASKS = [
 Task('gloss-breakfast', 'gloss', 'PRACTICE', '1 · Entiende: ¿y el desayuno?',
      'Lee: Eta gosaldu?\nEscribe en español qué pregunta, con una frase corta.',
      '¿Y cuándo desayunas?',
      f'{HABE} traduce Eta gosaldu? como «¿Y cuándo desayunas?»: gosaldu = desayunar; el cuándo lo da el hilo del diálogo (venía de la hora de levantarse).{NOTE_FICHA}' + ONLY_ONE,
      ['ROUTINE'], shows=['Eta gosaldu?'], extra=['¿Y desayunas?'], negatives=['¿Y cuándo comes?']),
 Task('gloss-after', 'gloss', 'PRACTICE', '2 · Entiende: ¿y después, por la mañana?',
      'Lee: Eta zer egiten duzu gero, goizean zehar?\nEscribe en español qué pregunta, con una frase corta.',
      '¿Y qué haces después, durante la mañana?',
      f'{HABE} traduce Eta zer egiten duzu gero, goizean zehar? como «¿Y qué haces después, durante la mañana?»: zer egiten duzu = qué haces, gero = después, goizean zehar = durante la mañana.{NOTE_FICHA}' + ONLY_ONE,
      ['ROUTINE'], shows=['Eta zer egiten duzu gero, goizean zehar?'], negatives=['¿Y a qué hora empiezas a trabajar?']),
 Task('gloss-shift', 'gloss', 'PRACTICE', '3 · Entiende: el turno de tarde',
      'Lee: Arratsaldeko txanda daukat.\nEscribe en español qué dice, con una frase corta.',
      'Tengo el turno de tarde',
      f'{HABE} traduce Arratsaldeko txanda daukat como «Tengo el turno de tarde»: arratsaldeko = de (la) tarde, txanda = turno, daukat = tengo.{NOTE_FICHA}' + ONLY_ONE,
      ['ROUTINE'], shows=['Arratsaldeko txanda daukat.'], negatives=['Tengo el turno de mañana']),
 Task('gap-until', 'gap', 'PRACTICE', '4 · Completa: ir de compras hasta las dos',
      'Escribe solo la palabra que falta en cada hueco.\nHueco 1, «Voy de compras (suelo ir) hasta las dos»: Erosketak egitera ___ naiz ordu biak arte.\nHueco 2, el límite «hasta»: Erosketak egitera joaten naiz ordu biak ___.',
      ['joaten', 'arte'],
      f'{HABE} dice Erosketak egitera joaten naiz ordu biak arte («Suelo ir de compras hasta las dos»): joaten naiz = voy (suelo ir), arte = hasta. {NORMA} confirma arte como límite de una hora (Zer ordu arte?; ordu bata arte). Los dos huecos no se pueden intercambiar: se rechazan invertidos.',
      ['ROUTINE', 'NORM'], slots=['go', 'until'], frames=['Erosketak egitera {} naiz ordu biak arte', 'Erosketak egitera joaten naiz ordu biak {}'], negatives=[['arte', 'joaten']]),
 Task('write-work', 'write', 'PRACTICE', '5 · Escribe: ¿a qué hora empiezas a trabajar?',
      f'Preguntas a alguien cuándo empieza su trabajo. Escribe en euskera «¿Y a qué hora empiezas a trabajar?». {WRITE}',
      'Eta zer ordutan hasten zara lanean?',
      f'{HABE} da Eta zer ordutan hasten zara lanean? para «¿Y a qué hora empiezas a trabajar?»: zer ordutan = a qué hora, hasten zara = empiezas, lanean = trabajando / en el trabajo. {NORMA} da la pregunta Zer ordutan? («¿a qué hora?»), igual que el principio de esta frase. Se acepta la misma frase sin el signo de cierre.',
      ['ROUTINE', 'NORM'], negatives=['Eta zer ordutan jaikitzen zara lanean?']),
 Task('write-shift', 'write', 'PRACTICE', '6 · Escribe: tengo el turno de tarde',
      f'Respondes a cuándo trabajas. Escribe en euskera «Tengo el turno de tarde». {WRITE}',
      'Arratsaldeko txanda daukat.',
      f'{HABE} da Arratsaldeko txanda daukat para «Tengo el turno de tarde». Se acepta la misma frase con y sin punto final.' + ONLY_ONE,
      ['ROUTINE'], negatives=['Goizeko txanda daukat.']),
 Task('gloss-one', 'gloss', 'PRACTICE', '7 · Entiende: ordu bata arte',
      'Lee: ordu bata arte\nEscribe en español qué dice, con una frase corta.',
      'Hasta la una',
      f'{NORMA} (§14.3, horario escolar) da bederatzietatik ordu batera [edo: ordu bata arte]: ordu bata = la una, arte = hasta. Con la una la palabra es bata, singular, a diferencia de ordu biak («las dos»).{NOTE_OWN}' + ' Esta frase solo la respalda la norma (una sola fuente).',
      ['NORM'], shows=['ordu bata arte'], spanish_gloss_is_own=True, negatives=['Hasta las dos']),
 Task('write-two', 'write', 'PRACTICE', '8 · Escribe: hasta las dos',
      f'Dices hasta qué hora haces algo. Escribe en euskera «hasta las dos». {WRITE}',
      'ordu biak arte',
      f'{HABE} usa ordu biak arte en Erosketak egitera joaten naiz ordu biak arte («hasta las dos»). {NORMA} (§14.3.2) confirma la forma ordu biak («las dos») y arte como límite. No se aceptan las dos formas juntas en otro orden: ordu bata arte es «hasta la una» y aquí se rechaza.',
      ['ROUTINE', 'NORM'], negatives=['ordu bata arte']),
 Task('gap-routine', 'gap', 'PRACTICE', '9 · Completa: ducharse y qué haces',
      'Escribe solo la palabra que falta en cada hueco.\nHueco 1, «Lo hago en seguida, después de ducharme y vestirme»: Segidan egiten dut, ___ eta jantzi ondoren.\nHueco 2, «¿Y qué haces después, durante la mañana?»: Eta zer egiten ___ gero, goizean zehar?',
      ['dutxatu', 'duzu'],
      f'{HABE} usa dutxatu (ducharse) en Segidan egiten dut, dutxatu eta jantzi ondoren y duzu en Eta zer egiten duzu gero, goizean zehar? («qué haces»). Los dos huecos no se pueden intercambiar: se rechazan invertidos.' + ONLY_ONE,
      ['ROUTINE'], slots=['shower', 'you'], frames=['Segidan egiten dut, {} eta jantzi ondoren', 'Eta zer egiten {} gero, goizean zehar?'], negatives=[['duzu', 'dutxatu']]),
 Task('write-breakfast', 'write', 'PRACTICE', '10 · Escribe: lo hago en seguida',
      f'Respondes cuándo desayunas. Escribe en euskera: «Lo hago en seguida, después de ducharme y vestirme». {WRITE}',
      'Segidan egiten dut, dutxatu eta jantzi ondoren.',
      f'{HABE} da Segidan egiten dut, dutxatu eta jantzi ondoren; su traducción literal es «Una vez de ducharme y vestirme, en seguida», y la consigna usa una paráfrasis más natural. segidan = en seguida, egiten dut = lo hago, dutxatu eta jantzi ondoren = después de ducharme y vestirme. Se acepta la misma frase sin el punto final.' + ONLY_ONE,
      ['ROUTINE']),
 Task('write-after', 'write', 'PRACTICE', '11 · Escribe: ¿y qué haces después?',
      f'Preguntas qué hace alguien durante la mañana. Escribe en euskera «¿Y qué haces después, durante la mañana?». {WRITE}',
      'Eta zer egiten duzu gero, goizean zehar?',
      f'{HABE} da Eta zer egiten duzu gero, goizean zehar? para «¿Y qué haces después, durante la mañana?». Se acepta la misma frase sin el signo de cierre.' + ONLY_ONE,
      ['ROUTINE'], negatives=['Eta zer egiten duzu gero, arratsaldean zehar?']),
 Task('write-shopping', 'write', 'PRACTICE', '12 · Escribe: voy de compras y como',
      f'Cuentas tu mañana. Escribe en euskera «Suelo ir de compras hasta las dos, entonces suelo comer». {WRITE}',
      'Erosketak egitera joaten naiz ordu biak arte, orduan bazkaltzen dut.',
      f'{HABE} da Erosketak egitera joaten naiz ordu biak arte, orduan bazkaltzen dut para «Suelo ir de compras hasta las dos, entonces suelo comer»: erosketak egitera joaten naiz = voy a hacer las compras, orduan = entonces, bazkaltzen dut = como (al mediodía). Se acepta la misma frase sin el punto final.' + ONLY_ONE,
      ['ROUTINE']),
 Task('write-breakfast-q', 'write', 'PRACTICE', '13 · Escribe: ¿y el desayuno?',
      f'Preguntas por el desayuno. Escribe en euskera «¿Y cuándo desayunas?». {WRITE}',
      'Eta gosaldu?',
      f'{HABE} da Eta gosaldu? para «¿Y cuándo desayunas?»: gosaldu = desayunar. La frase es corta porque se apoya en la pregunta anterior; se acepta la misma frase sin el signo de cierre.' + ONLY_ONE,
      ['ROUTINE'], negatives=['Eta bazkaldu?']),
 Task('free-morning', 'review', 'PRODUCTION', '14 · Tu turno y hasta qué hora',
      'Escribe en euskera una frase que diga qué turno tienes (de mañana o de tarde) y otra que diga hasta qué hora haces algo (por ejemplo, ir de compras). Usa solo las fórmulas de la unidad. No incluyas datos personales reales.\nLa producción libre siempre queda pendiente de revisión; podrás continuar. Al compararla, comprueba: ¿usa txanda daukat con arratsaldeko u otra parte del día? ¿termina con arte detrás de ordu biak (o de otra hora que ya conoces)?',
      'Arratsaldeko txanda daukat. Erosketak egitera joaten naiz ordu biak arte.', FREE, ['ROUTINE', 'NORM']),
 Task('gloss-untilq', 'gloss', 'REVIEW', '15 · Entiende: ¿hasta qué hora?',
      'Lee: Zer ordu arte?\nEscribe en español qué pregunta, con una frase corta. Es la misma pregunta que contesta ordu biak arte.',
      '¿Hasta qué hora?',
      f'{NORMA} (tabla de preguntas, §14.3.2.2) da Zer ordu arte? como pregunta por el límite de una hora: zer ordu = qué hora, arte = hasta.{NOTE_OWN} Es la pregunta que se contesta con ordu biak arte o ordu bata arte. Es práctica visible de transferencia, no banco reservado ni evidencia competente de dominio.',
      ['NORM'], shows=['Zer ordu arte?'], spanish_gloss_is_own=True, negatives=['¿A qué hora?']),
]

SPEC = UnitSpec(
 prefix='d10.personal.mornings.', package_id='euskera.personal.mananas',
 title='Mi mañana y mis horarios · rutina y hasta qué hora', folder='personal-mornings', dossier='personal-mornings-checks.json',
 unit_title='Mi mañana y mis horarios · rutina y hasta qué hora (práctica A1 propuesta)',
 objective='Contar tu mañana (desayuno, compras, trabajo) y decir hasta qué hora haces algo, escribiendo frases modelo literales de un diálogo público de HABE y contrastando el uso de arte y de ordu biak con la norma 203 de Euskaltzaindia; A1 propuesto. Es práctica guiada de frases modelo; la producción libre queda pendiente de revisión; escucha, oral e interacción real ausentes.',
 situation_es='Mi mañana · Objetivo: contar qué haces por la mañana, cuándo empiezas a trabajar y hasta qué hora haces algo. Todo el euskera es literal de las fuentes públicas citadas (HABE, Comienza a hablar, y Euskaltzaindia, norma 203); no hay diálogos inventados. A1 propuesto; práctica personal sin revisión profesional. Trabajarás escribiendo (sin elegir letras); los errores no puntúan y lo no contrastado queda pendiente de revisión.',
 input_es='Repasa las fórmulas, porque ahora las escribirás. Eta gosaldu?: ¿y cuándo desayunas? Segidan egiten dut, dutxatu eta jantzi ondoren: lo hago en seguida, después de ducharme y vestirme. Eta zer egiten duzu gero, goizean zehar?: ¿y qué haces después, durante la mañana? Erosketak egitera joaten naiz ordu biak arte, orduan bazkaltzen dut: suelo ir de compras hasta las dos, entonces suelo comer. Eta zer ordutan hasten zara lanean?: ¿y a qué hora empiezas a trabajar? Arratsaldeko txanda daukat: tengo el turno de tarde. Zer ordu arte?: ¿hasta qué hora? ordu biak arte: hasta las dos; ordu bata arte: hasta la una (con la una se dice bata). La norma 203 de Euskaltzaindia confirma arte como límite de una hora y ordu biak como forma de «las dos». Copia la ortografía exacta; el signo final puede omitirse. Una respuesta no prevista no es un error: queda pendiente de revisión.',
 glossary=[('HABE · Eskolen ordutegia', CORPUS['ROUTINE']),
           ('Euskaltzaindia · norma 203, §14', CORPUS['NORM'])],
 tasks=TASKS,
 vocabulary=[('breakfast', 'gosaldu', 'desayunar; en Eta gosaldu?'),
             ('shopping', 'Erosketak egitera', 'a hacer las compras; en Erosketak egitera joaten naiz ordu biak arte'),
             ('until', 'arte', 'hasta (límite de una hora); en ordu biak arte'),
             ('shift', 'txanda', 'turno; en Arratsaldeko txanda daukat'),
             ('start', 'hasten zara', 'empiezas; en Eta zer ordutan hasten zara lanean?')],
 sources=SOURCES, corpus=CORPUS, origin_ref='contenido_personal_d10/ORIGEN_PERSONAL.md#encargo-y-procedencia',
 permission='encargo-original-uso-personal-d10-2026-12-13', author='Asistente Claude (generación IA; sin revisor humano)',
 generation_model='Claude (Anthropic), generación IA; identificador de despliegue no registrado en este manifiesto',
 generation_missing=['Versión exacta del modelo no registrada; se declara la incertidumbre sin inventar una revisión.'],
 provenance_note='Unidad original generada por IA (Claude), por encargo del 13/12/2026 de crear la siguiente unidad A1/A2 a partir del índice de materiales: la rutina de la mañana y los horarios, con un diálogo de HABE y la norma 203 de Euskaltzaindia como segunda fuente. A1 propuesto; contraste documental sin revisor profesional.',
 rights_basis_es='Encargo del 13/12/2026 para crear e integrar una unidad original de uso personal. Tareas y explicaciones originales; fuentes consultadas y enlazadas; solo se citan frases cortas como modelo y no se incorpora ningún PDF, audio, vídeo, imagen o curso externo. La norma 203 está bajo CC BY-NC-SA 3.0 España (atribución, uso no comercial, compartir igual). La ficha de HABE no declara licencia abierta: se enlaza y se citan fragmentos mínimos. Sin permiso de distribución pública.',
 created_at='2026-12-13T00:00:00Z')

if __name__ == '__main__':
    run(SPEC, ROOT)
