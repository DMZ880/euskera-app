"""D13 · Cita médica. Entender y decir lo básico en la recepción de un centro de salud. Octava unidad hecha con el kit (esquema v2, ver evidencias/unit_kit).

Uso, desde la raíz del repositorio:   python -I -X utf8 prototipo_b07n/evidencias/d13/create-unit.py [--strict]
Todo el euskera sale del corpus de `CORPUS` (frases cortas literales con su cita); el kit rechaza cualquier otro.
OSATEK es la guía de recepción de Osatek (PDF ya guardado en materiales_locales/, no se incorpora). MODELS es el PDF del Gobierno Vasco, también ya guardado.
"""
from pathlib import Path
import sys

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'unit_kit'))
from unit_kit import Task, UnitSpec, run  # noqa: E402

ROOT = Path(__file__).resolve().parents[3]

SOURCES = [
 dict(id='OSATEK', url='https://www.osakidetza.euskadi.eus/contenidos/informacion/osk_ostk_uso_euskera_osatek/es_def/adjuntos/guia-de-recepcion-en-los-centros-de-Osatek-version-actualizada.pdf',
      title='Osakidetza · OSATEK · Guía de recepción en los centros de OSATEK (versión actualizada)',
      locator='apartado «B) Recepción presencial a pacientes en los centros» y «C) Cómo responder a llamadas de pacientes y personas usuarias» (páginas impresas 20-23): frases en euskera con su traducción al castellano',
      checked_on='2026-12-14',
      finding_es='PDF ya guardado el 11/12/2026 solo en materiales_locales/ (SHA-256 a23cc67f…017c); no se descargó nada nuevo y no se incorpora al repositorio. Guía para el personal de recepción: casi todas las frases son del personal hacia el paciente; se usan como frases que el paciente debe entender y, las más simples, como modelo para escribir. Se citan frases cortas literales con la traducción española de la propia guía: nombre y apellidos, carnet/DNI, peso y altura, cita para resultados, certificado, sala de espera, fecha y lugar de la cita y los saludos. Adaptaciones: donde la guía da dos opciones se usa la primera (hitzordua/zita → hitzordu; ostirala/barikua → ostirala; hitzordurik/zitarik → hitzordurik); la guía mezcla batua con variantes occidentales (zita, barikua) y se prefiere hitzordu. No se usan las frases clínicas (marcapasos, contraste, colonoscopia), las de quejas ni las de llamadas por cambio de cita. Respalda estas frases, no una regla general sobre cómo se habla en una consulta.'),
 dict(id='MODELS', url='https://www.euskadi.eus/contenidos/informacion/6503/es_2415/adjuntos/ModelosdeConversaciones_CAST.pdf#page=69',
      title='Gobierno Vasco · Modelos de conversaciones: castellano-euskera (Hizketa-ereduak, 1.ª ed. 2015)',
      locator='«08. Dar las gracias / Eskerrak eman» (p. impresa 35), «Recibir al cliente / proveedor» (NANa utziko didazu, mesedez?; Pasa itxarongelara bitartean, arren) y saludos sueltos',
      checked_on='2026-12-14',
      finding_es='PDF ya guardado el 11/12/2026 solo en materiales_locales/ (D07, D09, D11 y D12); no se descargó nada nuevo y no se incorpora al repositorio. Segunda fuente parcial, independiente de OSATEK: confirma literalmente Eskerrik asko («Muchas gracias»), Egun on y Arratsalde on, y confirma la estructura de la petición del documento con NANa utziko didazu, mesedez? («¿me permite su DNI por favor?»; OSATEK dice Karneta/Nortasun-agiria utziko didazu, mesedez?) y solo la palabra itxarongela (en Pasa itxarongelara bitartean, arren). No trae ninguna de las frases de peso, altura, cita para resultados, certificado ni fecha de la cita. Las traducciones españolas de estas frases son las del PDF.')]

# Corpus de euskera literal. Cada línea es una frase corta tal como aparece en la fuente. Adaptaciones documentadas:
#  · donde OSATEK da dos opciones separadas por barra se toma la primera (hitzordua/zita, ostirala/barikua, hitzordurik/zitarik), salvo Karneta/Nortasun-agiria, que son dos palabras distintas y se deja literal;
#  · los saludos de OSATEK llevan coma final y los del PDF van seguidos de más texto: se admiten con punto final;
#  · los huecos de las tareas 12 y 13 se rellenan con palabras que salen de esas mismas frases.
CORPUS = dict(
 OSATEK=['Egun on.', 'Arratsalde on.', 'Eskerrik asko.', 'Izen-abizenak, mesedez?', 'Karneta/Nortasun-agiria utziko didazu, mesedez?',
         'Zenbat pisatzen duzu?', 'Zein altuera duzu?', 'Baduzu hitzordurik emaitzak jasotzeko?', 'Hemen duzu ziurtagiria',
         'Itxarongelara joan zaitezke.', 'Hitzordua duzu azaroaren 7an, ostirala, 12:00etan, Zumarragako Ospitalean.'],
 MODELS=['Egun on.', 'Arratsalde on.', 'Eskerrik asko.', 'NANa utziko didazu, mesedez?', 'Pasa itxarongelara bitartean, arren.'])

OS = 'La guía de recepción de OSATEK'
GV = 'El PDF «Modelos de conversaciones» del Gobierno Vasco'
WRITE = 'Escríbelo de memoria; puedes omitir el signo final.'
NOTE = ' La traducción al español es la de la propia guía.'
ONLY_ONE = ' Esta frase solo la respalda la guía de OSATEK (una sola fuente).'
FREE = 'Modelo de comparación, no solución única: combina un saludo y una frase de la unidad. Incluso si coincide, queda needs_review. Se comprueba que el escrito se guarda, no su corrección lingüística ni un nivel.'

TASKS = [
 Task('gloss-id', 'gloss', 'PRACTICE', '1 · Entiende: ¿me deja el carnet/DNI?',
      'Lee: Karneta/Nortasun-agiria utziko didazu, mesedez?\nEscribe en español qué te piden, con una frase corta.',
      '¿Me deja el carnet/DNI, por favor?',
      f'{OS} traduce Karneta/Nortasun-agiria utziko didazu, mesedez? como «¿Me deja el carnet/DNI, por favor?»: karneta = carnet, nortasun-agiria = DNI, utziko didazu = me dejará (me deja), mesedez = por favor.{NOTE} {GV} confirma la estructura con NANa utziko didazu, mesedez? («¿me permite su DNI por favor?»), pero no trae esta frase.',
      ['OSATEK', 'MODELS'], shows=['Karneta/Nortasun-agiria utziko didazu, mesedez?'], extra=['Me deja el carnet, por favor', 'Me deja el DNI, por favor'], negatives=['¿Me deja la tarjeta, por favor?']),
 Task('gloss-weight', 'gloss', 'PRACTICE', '2 · Entiende: ¿cuánto pesas?',
      'Lee: Zenbat pisatzen duzu?\nEscribe en español qué pregunta, con una frase corta.',
      '¿Cuánto pesa?',
      f'{OS} traduce Zenbat pisatzen duzu? como «¿Cuánto pesa?»: zenbat = cuánto, pisatzen duzu = pesas (pesa).{NOTE}' + ONLY_ONE,
      ['OSATEK'], shows=['Zenbat pisatzen duzu?'], extra=['¿Cuánto pesas?'], negatives=['¿Cuánto mide?']),
 Task('gloss-height', 'gloss', 'PRACTICE', '3 · Entiende: ¿cuánto mides?',
      'Lee: Zein altuera duzu?\nEscribe en español qué pregunta, con una frase corta.',
      '¿Cuánto mide?',
      f'{OS} traduce Zein altuera duzu? como «¿Cuánto mide?/¿Qué altura tiene?/¿Cuál es su altura?»: zein = qué, altuera = altura, duzu = tienes (tiene).{NOTE}' + ONLY_ONE,
      ['OSATEK'], shows=['Zein altuera duzu?'], extra=['¿Qué altura tiene?', '¿Cuál es su altura?', '¿Qué altura tienes?', '¿Cuánto mides?'], negatives=['¿Cuánto pesa?']),
 Task('gloss-wait', 'gloss', 'PRACTICE', '4 · Entiende: puede pasar a la sala de espera',
      'Lee: Itxarongelara joan zaitezke.\nEscribe en español qué te dicen, con una frase corta.',
      'Puede pasar a la sala de espera',
      f'{OS} traduce Itxarongelara joan zaitezke como «Puede pasar a la sala de espera»: itxarongela = sala de espera, -ra = a, joan zaitezke = puedes ir (puede pasar).{NOTE} {GV} trae itxarongelara en Pasa itxarongelara bitartean, arren («pasen a la sala de espera»), así que confirma la palabra, no la frase.',
      ['OSATEK', 'MODELS'], shows=['Itxarongelara joan zaitezke.'], extra=['Puedes ir a la sala de espera', 'Puede ir a la sala de espera'], negatives=['Puede pasar a la consulta']),
 Task('gloss-results', 'gloss', 'PRACTICE', '5 · Entiende: ¿tiene cita para el resultado?',
      'Lee: Baduzu hitzordurik emaitzak jasotzeko?\nEscribe en español qué pregunta, con una frase corta.',
      '¿Tiene cita para el resultado?',
      f'{OS} traduce Baduzu hitzordurik/zitarik emaitzak jasotzeko? como «¿Tiene cita para el resultado?»: hitzordu = cita (la guía da también zita, forma occidental; aquí se usa hitzordu), emaitzak = los resultados, jasotzeko = para recoger.{NOTE}' + ONLY_ONE,
      ['OSATEK'], shows=['Baduzu hitzordurik emaitzak jasotzeko?'], extra=['¿Tienes cita para el resultado?', '¿Tienes cita para los resultados?', '¿Tiene cita para los resultados?'], negatives=['¿Tiene el carnet?']),
 Task('gloss-name', 'gloss', 'PRACTICE', '6 · Entiende: ¿nombre y apellidos?',
      'Lee: Izen-abizenak, mesedez?\nEscribe en español qué te piden, con una frase corta.',
      '¿Nombre y apellidos, por favor?',
      f'{OS} traduce Izen-abizenak, mesedez? como «¿Nombre y apellidos, por favor?»: izen-abizenak = nombre y apellidos, mesedez = por favor.{NOTE} También lo da su glosario (nombre y apellidos = izen-abizenak).' + ONLY_ONE,
      ['OSATEK'], shows=['Izen-abizenak, mesedez?'], extra=['Nombre y apellidos, por favor'], negatives=['¿Me deja el carnet/DNI, por favor?']),
 Task('gloss-certificate', 'gloss', 'PRACTICE', '7 · Entiende: aquí tiene el certificado',
      'Lee: Hemen duzu ziurtagiria\nEscribe en español qué te dicen, con una frase corta.',
      'Aquí tiene el certificado',
      f'{OS} traduce Hemen duzu ziurtagiria como «Aquí tiene el certificado»: hemen = aquí, duzu = tienes (tiene), ziurtagiria = el certificado.{NOTE}' + ONLY_ONE,
      ['OSATEK'], shows=['Hemen duzu ziurtagiria'], extra=['Aquí tienes el certificado'], negatives=['Aquí tiene el carnet']),
 Task('write-morning', 'write', 'PRACTICE', '8 · Escribe: buenos días',
      f'Llegas por la mañana a la recepción. Escribe en euskera «Buenos días». {WRITE}',
      'Egun on.',
      f'{OS} y {GV} dan Egun on para «Buenos días»: egun = día, on = bueno. Se acepta la misma frase sin el punto final.',
      ['OSATEK', 'MODELS'], negatives=['Arratsalde on.']),
 Task('write-afternoon', 'write', 'PRACTICE', '9 · Escribe: buenas tardes',
      f'Llegas por la tarde a la recepción. Escribe en euskera «Buenas tardes». {WRITE}',
      'Arratsalde on.',
      f'{OS} da Arratsalde on para «Buenas tardes» y {GV} la trae en Arratsalde on! («Buenas tardes»): arratsalde = tarde, on = bueno. Se acepta la misma frase sin el punto final.',
      ['OSATEK', 'MODELS'], negatives=['Egun on.']),
 Task('write-thanks', 'write', 'PRACTICE', '10 · Escribe: gracias',
      f'Te atienden y das las gracias. Escribe en euskera «Gracias». {WRITE}',
      'Eskerrik asko.',
      f'{OS} da Eskerrik asko para «Gracias» y {GV} trae Eskerrik asko para «Muchas gracias»: esker = gratitud, asko = mucho. Se acepta la misma frase sin el punto final.',
      ['OSATEK', 'MODELS'], negatives=['Egun on.']),
 Task('write-certificate', 'write', 'PRACTICE', '11 · Escribe: aquí tiene el certificado',
      f'Entregas un papel en la recepción. Escribe en euskera «Aquí tiene el certificado». {WRITE}',
      'Hemen duzu ziurtagiria',
      f'{OS} da Hemen duzu ziurtagiria para «Aquí tiene el certificado»: hemen = aquí, duzu = tienes (tiene), ziurtagiria = el certificado. La guía no la termina con punto; se acepta la misma frase.' + ONLY_ONE,
      ['OSATEK'], negatives=['Itxarongelara joan zaitezke.']),
 Task('gap-weight-height', 'gap', 'PRACTICE', '12 · Completa: peso y altura',
      'Escribe solo la palabra que falta en cada hueco.\nHueco 1, «¿Cuánto pesas?»: Zenbat ___ duzu?\nHueco 2, «¿Qué altura tienes?»: Zein ___ duzu?',
      ['pisatzen', 'altuera'],
      f'{OS} usa pisatzen en Zenbat pisatzen duzu? y altuera en Zein altuera duzu?. Los dos huecos no se pueden intercambiar: se rechazan invertidos.' + ONLY_ONE,
      ['OSATEK'], slots=['weigh', 'height'], frames=['Zenbat {} duzu?', 'Zein {} duzu?'], negatives=[['altuera', 'pisatzen']]),
 Task('gap-wait-certificate', 'gap', 'PRACTICE', '13 · Completa: sala de espera y certificado',
      'Escribe solo la palabra que falta en cada hueco.\nHueco 1, «Puede pasar a la sala de espera»: Itxarongelara joan ___.\nHueco 2, «Aquí tiene el certificado»: Hemen duzu ___',
      ['zaitezke', 'ziurtagiria'],
      f'{OS} usa zaitezke en Itxarongelara joan zaitezke. y ziurtagiria en Hemen duzu ziurtagiria. Los dos huecos no se pueden intercambiar: se rechazan invertidos.' + ONLY_ONE,
      ['OSATEK'], slots=['may', 'certificate'], frames=['Itxarongelara joan {}.', 'Hemen duzu {}'], negatives=[['ziurtagiria', 'zaitezke']]),
 Task('free-reception', 'review', 'PRODUCTION', '14 · Saluda y da las gracias en la recepción',
      'Escribe en euskera un saludo y una frase de la unidad que podrías decir o responder en la recepción de un centro de salud (por ejemplo, entregar el certificado o dar las gracias). Usa solo las fórmulas de la unidad. No incluyas nombres ni datos personales reales.\nLa producción libre siempre queda pendiente de revisión; podrás continuar. Al compararla, comprueba: ¿hay un saludo (egun on, arratsalde on)? ¿hay una frase de la unidad (hemen duzu, eskerrik asko)?',
      'Egun on. Hemen duzu ziurtagiria Eskerrik asko.', FREE, ['OSATEK', 'MODELS']),
 Task('gloss-appointment', 'gloss', 'REVIEW', '15 · Entiende: tiene la cita el 7 de noviembre',
      'Lee: Hitzordua duzu azaroaren 7an, ostirala, 12:00etan, Zumarragako Ospitalean.\nEscribe en español qué dice, con una frase corta (fecha, día, hora y lugar).',
      'Tiene la cita el 7 de noviembre, viernes, a las 12:00, en el Hospital de Zumarraga',
      f'{OS} traduce Hitzordua duzu azaroaren 7an, ostirala/barikua, 12:00etan, Zumarragako Ospitalean como «Tiene la cita el 7 de noviembre, viernes, a las 12:00, en el Hospital de Zumarraga»: hitzordua = la cita, azaroaren 7an = el 7 de noviembre, ostirala = viernes (la guía da también barikua, forma occidental), 12:00etan = a las 12:00, Zumarragako Ospitalean = en el Hospital de Zumarraga. Es práctica visible de transferencia, no banco reservado ni evidencia competente de dominio.{NOTE}' + ONLY_ONE,
      ['OSATEK'], shows=['Hitzordua duzu azaroaren 7an, ostirala, 12:00etan, Zumarragako Ospitalean.'],
      extra=['Tienes la cita el 7 de noviembre, viernes, a las 12:00, en el Hospital de Zumarraga'], negatives=['Tiene la cita el 8 de junio, martes, a las 9:00, en el Hospital de Txagorritxu']),
]

SPEC = UnitSpec(
 prefix='d13.personal.appointment.', package_id='euskera.personal.cita',
 title='Cita médica · entender y decir lo básico en la recepción', folder='personal-appointment', dossier='personal-appointment-checks.json',
 unit_title='Cita médica · entender y decir lo básico en la recepción (práctica A1 propuesta)',
 objective='Entender las frases básicas que se oyen en la recepción de un centro de salud (nombre, carnet, peso, altura, cita, certificado, sala de espera) y escribir saludos, agradecimientos y la entrega de un papel, con frases modelo literales de la guía de recepción de Osatek y contrastando solo una parte con el PDF de modelos de conversación del Gobierno Vasco; A1 propuesto. Es práctica guiada de frases modelo; la producción libre queda pendiente de revisión; escucha, oral e interacción real ausentes.',
 situation_es='Cita médica · Objetivo: entender lo que te preguntan en recepción y responder con fórmulas básicas. Todo el euskera es literal de las fuentes públicas citadas (guía de recepción de OSATEK y Gobierno Vasco, Modelos de conversaciones); no hay diálogos inventados. La guía es para el personal de recepción: lo que dice el personal se practica para entenderlo. A1 propuesto; práctica personal sin revisión profesional. Trabajarás escribiendo (sin elegir letras); los errores no puntúan y lo no contrastado queda pendiente de revisión.',
 input_es='Repasa las fórmulas, porque ahora las escribirás. Egun on, Arratsalde on: buenos días, buenas tardes. Eskerrik asko: gracias. Izen-abizenak, mesedez?: ¿nombre y apellidos, por favor? Karneta/Nortasun-agiria utziko didazu, mesedez?: ¿me deja el carnet/DNI, por favor? Zenbat pisatzen duzu?: ¿cuánto pesas? Zein altuera duzu?: ¿cuánto mides? Baduzu hitzordurik emaitzak jasotzeko?: ¿tienes cita para el resultado? Hemen duzu ziurtagiria: aquí tienes el certificado. Itxarongelara joan zaitezke: puedes ir a la sala de espera. Hitzordua duzu azaroaren 7an, ostirala, 12:00etan, Zumarragako Ospitalean: tienes la cita el 7 de noviembre, viernes, a las 12:00, en el Hospital de Zumarraga. Hitzordu significa cita (la guía da también zita, forma occidental). Copia la ortografía exacta; el signo final puede omitirse. Una respuesta no prevista no es un error: queda pendiente de revisión.',
 glossary=[('OSATEK · Guía de recepción', CORPUS['OSATEK']),
           ('Gobierno Vasco · Modelos de conversaciones, saludos y petición del documento', CORPUS['MODELS'])],
 tasks=TASKS,
 vocabulary=[('thanks', 'Eskerrik asko', 'gracias; en Eskerrik asko'),
             ('waiting-room', 'Itxarongelara joan zaitezke', 'puede pasar a la sala de espera; en Itxarongelara joan zaitezke'),
             ('weight', 'Zenbat pisatzen duzu', 'cuánto pesas; en Zenbat pisatzen duzu'),
             ('appointment', 'Hitzordua duzu', 'tiene la cita; en Hitzordua duzu azaroaren 7an'),
             ('certificate', 'Hemen duzu ziurtagiria', 'aquí tiene el certificado; en Hemen duzu ziurtagiria')],
 sources=SOURCES, corpus=CORPUS, origin_ref='contenido_personal_d13/ORIGEN_PERSONAL.md#encargo-y-procedencia',
 permission='encargo-original-uso-personal-d13-2026-12-14', author='Asistente Claude (generación IA; sin revisor humano)',
 generation_model='Claude (Anthropic), generación IA; identificador de despliegue no registrado en este manifiesto',
 generation_missing=['Versión exacta del modelo no registrada; se declara la incertidumbre sin inventar una revisión.'],
 provenance_note='Unidad original generada por IA (Claude), por encargo del 14/12/2026 de crear la siguiente unidad A1/A2 a partir del índice de materiales: la cita médica, con la guía de recepción de Osatek como fuente principal y el PDF de modelos de conversación del Gobierno Vasco como segunda fuente parcial. A1 propuesto; contraste documental sin revisor profesional.',
 rights_basis_es='Encargo del 14/12/2026 para crear e integrar una unidad original de uso personal. Tareas y explicaciones originales; fuentes consultadas y enlazadas; solo se citan frases cortas como modelo y no se incorpora ningún PDF, audio, vídeo, imagen o curso externo. La guía de Osatek y el PDF del Gobierno Vasco no declaran licencia abierta para este uso: se enlazan y se citan fragmentos mínimos. Sin permiso de distribución pública.',
 created_at='2026-12-14T00:00:00Z')

if __name__ == '__main__':
    run(SPEC, ROOT)
