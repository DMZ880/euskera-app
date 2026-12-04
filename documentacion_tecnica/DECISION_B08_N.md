# B08.N · Decisión de continuidad del núcleo offline

Fecha: 03/12/2026, Europe/Madrid. **B08.N completado: continuar con alcance reducido.** Siguiente tarea: **B09, «Diseñar manifiesto de contenido»**, todavía no iniciada.

## Base y alcance de la decisión

Revisión documental de la base mergeada `2a627fa7fe26b76a95f9a24b93d71a7e0a9baa83` (PR #1; incorpora `13fad28` y `d4136c3`). Rama de esta decisión: `p0/b08n-decision-nucleo`. B07.N está cerrado; sus fuentes, resultados y evidencias se conservan sin cambios. No se recompila ni se repite el hito en B08.N.

Se evalúan únicamente stack, persistencia/SQLite, Unicode, audio básico, permisos y exportación/importación del spike. La decisión permite diseñar contenido y continuar la base offline apoyada en los resultados Windows. La compilación Android y la regresión automatizada 0.1.1 se conservan como logros probados, con su alcance explícito. No se declara paridad física Windows/Moto, producto terminado ni aprobación de G7/G8 completos.

Fuentes de verdad: [resultados B07.N](../prototipo_b07n/RESULTADOS.md), [decisiones y versiones](../prototipo_b07n/DECISIONES.md), [seguimiento 0.1.1](../prototipo_b07n/AUDIO_0.1.1.md) y JSON mergeados enlazados abajo. No se usa un binario local sin seguimiento como evidencia adicional. El cierre de una rama no convierte escenarios no ejecutados en PASS.

## Evaluación por área y ámbito

PASS significa demostrado solo en el ámbito indicado; FAIL, incumplimiento concreto observado o registrado; NOT_RUN, sin ejecución documentada para ese escenario/versión; BLOCKED, uso o aceptación del módulo restringidos por una condición identificada. Los estados de módulos bloqueados se distinguen de los estados de sus pruebas.

| Área / ámbito | Estado de prueba | Evidencia y resultado conservado | Consecuencia B08.N |
|---|---|---|---|
| Stack Windows: compilación, EXE portátil y persistencia entre procesos | PASS | [N01](../prototipo_b07n/RESULTADOS.md#n01--apertura-cierre-y-persistencia), [N01-process.json](../prototipo_b07n/evidencias/automaticas/N01-process.json): 3 ciclos, 6 aperturas; runtime incluido, sin UAC observado. | Continuar con Kotlin/Compose y adaptadores; mantener versiones probadas. |
| Stack Android: APK y regresión compiladas | PASS | [0.1.1, validación](../prototipo_b07n/AUDIO_0.1.1.md#validación-reproducible), [JSON 0.1.1](../prototipo_b07n/evidencias/automaticas/N04-audio-0.1.1.json): assembleDebug/assembleDebugAndroidTest y pruebas offline completados. | Conservar Android como plataforma compilada, sin exigir otro spike de stack. |
| Stack Android: 3 ciclos completos N01 en Moto; Windows limpio ajeno y desconexión física | NOT_RUN | [N01 y sus límites](../prototipo_b07n/RESULTADOS.md#n01--apertura-cierre-y-persistencia). El reporte del usuario acredita uso de APK 0.1.0, pero no documenta los 3 ciclos N01. | Sin certificar instalación universal ni paridad; no bloquea B09. |
| SQLite Windows: eventos, transacciones y migración mínima | PASS | [N02.json](../prototipo_b07n/evidencias/automaticas/N02.json): SQLite 3.50.1, 100 eventos, 10 duplicados no-op, 5 inválidos rechazados, 5 interrupciones precommit y 2 controles FK; [migración](../prototipo_b07n/evidencias/automaticas/N02-migration.json): copia v0→v1 y rollback. | Continuar SQLite mediante AndroidX sqlite-bundled 2.7.1, sin ORM. B10 ampliará el modelo de producto. |
| SQLite Android: batería N02 en Moto | NOT_RUN | [N02](../prototipo_b07n/RESULTADOS.md#n02--sqlite-transacciones-y-migración) y [alcance compartido](../prototipo_b07n/DECISIONES.md#tecnología-y-adaptaciones-verificadas). Compartir fuentes y compilar no demuestra esa batería. | Conservar PASS Windows; aceptación de persistencia Android pendiente específica, sin reabrir B07.N. |
| Unicode Windows: original exacto y clave NFC separada | PASS | [N03.json](../prototipo_b07n/evidencias/automaticas/N03.json): 24/24 cadenas en SQLite→ZIP→importación, 2 equivalencias NFC y 8 pares distintos preservados; [UI](../prototipo_b07n/RESULTADOS.md#n03--unicode). | Mantener original exacto y comparación NFC separada; no quitar diacríticos. |
| Unicode Android: batería N03 en Moto | NOT_RUN | [N03](../prototipo_b07n/RESULTADOS.md#n03--unicode). | Sin extrapolar el PASS Windows a Moto; no impide diseñar metadatos de contenido. |
| Audio básico: fixtures y cancelación en reposo Windows | PASS | [N04-fixtures.json](../prototipo_b07n/evidencias/automaticas/N04-fixtures.json): tonos propios PCM16 mono16k de 5/30 s; [N04](../prototipo_b07n/RESULTADOS.md#n04--audio-y-permisos): 100 cancelaciones en reposo. | Reutilizar fixtures y adaptadores; esto no acredita audibilidad física. |
| Audio Android 0.1.0: reproducción de tonos | PASS | [Reporte del usuario conservado](../prototipo_b07n/RESULTADOS.md#seguimiento-de-audio-android--versión-011): tonos audibles de 5/30 s, sin cierres. Es histórico de 0.1.0. | Conservar el éxito comunicado; no equivale a matriz N04 completa. |
| Audio Android 0.1.0: reproducción de voz capturada | FAIL | [Mismo reporte del usuario](../prototipo_b07n/RESULTADOS.md#seguimiento-de-audio-android--versión-011): grabación inaudible. | No trasladar el fallo automáticamente a 0.1.1 ni declararlo corregido físicamente sin evidencia. |
| Audio Android 0.1.1: regresión digital y adaptador en emulador API36 | PASS | [JSON 0.1.1](../prototipo_b07n/evidencias/automaticas/N04-audio-0.1.1.json): 8/8 métodos JVM, 10/10 comprobaciones con permiso y 2/2 denegado/cancelado; señal sintética, silencio, errores, timeout y cancelación. | Conservar el PASS automatizado; no repetir esas pruebas como requisito de B08.N. |
| Audio físico 0.1.1 en Moto; captura/audibilidad Windows y rutas reales | NOT_RUN | [Prueba física pendiente en 0.1.1](../prototipo_b07n/AUDIO_0.1.1.md#comprobación-pendiente-en-el-teléfono), [matriz manual](../prototipo_b07n/evidencias/MATRIZ_MANUAL.md). No consta resultado físico posterior mergeado. | Captura/reproducción de voz aún no aceptadas para producto. Seguimiento acotado en B13/B25. |
| Audio: velocidades 0,75/1,25× conservando altura en UI | FAIL | [N04](../prototipo_b07n/RESULTADOS.md#n04--audio-y-permisos), [decisiones de audio](../prototipo_b07n/DECISIONES.md#audio-y-permisos): UI solo 1×. | Alcance actual 1×; cerrar velocidades en B13 antes de aceptar R04 completo. |
| Permisos Android 0.1.1: concedido, denegado y concesión tardía cancelada en emulador | PASS | [JSON 0.1.1](../prototipo_b07n/evidencias/automaticas/N04-audio-0.1.1.json): rechazo sin WAV, entrada cerrada y callbacks tardíos sin reabrir captura. | No marcar estos controles automatizados como pendientes. |
| Permisos reales Windows/Moto: matriz completa, revocación, suspensión y cierre en captura | NOT_RUN | [Matriz N04-01 a N04-08](../prototipo_b07n/evidencias/MATRIZ_MANUAL.md), [límites 0.1.1](../prototipo_b07n/AUDIO_0.1.1.md). | Mantener restricción de captura hasta aceptación física específica; texto sigue independiente del micrófono. |
| Exportación/importación Windows: motor y flujo UI observado | PASS | [N05.json](../prototipo_b07n/evidencias/automaticas/N05.json): 12/12 escenarios; [N05](../prototipo_b07n/RESULTADOS.md#n05--respaldo-e-importación): 124 eventos y WAV sin pérdida/duplicados; UI exporta/importa 3 textos. La doble importación se verificó en motor. | Continuar con respaldo propio v1 validado, perfil único y límites del spike. No equivale a sincronización. |
| Exportación Android API23–25: compatibilidad declarada minSdk23 | FAIL | [Lint registrado](../prototipo_b07n/evidencias/automaticas/N04-audio-0.1.1.json), [explicación](../prototipo_b07n/AUDIO_0.1.1.md#validación-reproducible): 5 errores NewApi en Backup.kt:83, operaciones NIO API26 con minSdk23. | BLOCKED la aceptación de exportación en Android 6/7; reparar el adaptador o decidir soporte mínimo en seguimiento B16/B25. No se cambia minSdk en B08.N. |
| Exportación/importación Android: batería N05 y flujo SAF real, incluido API26+ | NOT_RUN | [N05 y alcance manual](../prototipo_b07n/RESULTADOS.md#n05--respaldo-e-importación), [matriz N05](../prototipo_b07n/evidencias/MATRIZ_MANUAL.md#n05). | API26+ no se declara PASS por ausencia del error NewApi; aceptación de respaldo Android pendiente específica. |

## Contradicciones concretas y su impacto

1. Los documentos generales de la base aún dicen «sin aplicación», «no se ha compilado», wrapper pendiente y todos los gates NOT_RUN. Eso contradice los PASS de B07.N. Se actualizan sus entradas de estado, D03/D04 y trazabilidad; los resultados históricos se conservan. No procede repetir stack, N02/N03/N05 Windows ni regresión automatizada 0.1.1.
2. RESULTADOS, LEEME y la matriz mezclan pendientes de 0.1.0 con el seguimiento 0.1.1. La afirmación histórica de «Android no instalado / no se ejecutó adb» queda superada para el uso comunicado de 0.1.0 y la instrumentación 0.1.1. Esta última no prueba los ciclos N01 ni el audio físico Moto. Se aplica el JSON 0.1.1 al ámbito automatizado y se mantienen NOT_RUN solo los escenarios no acreditados.
3. La recomendación histórica de completar todo Moto/N04 antes de B08.N no es un resultado experimental. En este punto se toma expresamente una decisión con alcance reducido usando lo ya medido: B07.N sigue cerrado y B09 puede avanzar; no se declara N01–N05 globalmente PASS.
4. Compilar APK con minSdk23 y completar instrumentación API36 no resuelve el FAIL de lint API26. Su impacto está acotado a la exportación en API23–25 y a la aceptación Android; no invalida SQLite/Unicode/respaldo Windows ni exige cambiar framework.

## Decisión y restricciones por módulo

**Continuar con alcance reducido.** Mantener Kotlin/Compose, SQLite y adaptadores de B07.N como base para el diseño y desarrollo offline posterior. Versiones medidas: Kotlin/Compose Compiler 2.5.0, Compose Multiplatform 1.13.0, Gradle 9.6.0, AGP 9.4.1 y sqlite-bundled 2.7.1; detalle, JDK y lockfiles en [DECISIONES B07.N](../prototipo_b07n/DECISIONES.md#tecnología-y-adaptaciones-verificadas). Sin cambio de stack ni actualización de dependencias en este hito.

| Módulo / aceptación | Estado de decisión | Condición y seguimiento futuro |
|---|---|---|
| Base offline de texto, persistencia, Unicode y respaldo propio Windows | PASS para continuar | Preservar garantías medidas al ampliar dominio en B10/B16. No equivale a cerrar esas tareas de producto. |
| Captura/escucha física de voz y permisos reales | BLOCKED para aceptación de producto | En B13/B25, acreditar solo escenarios físicos faltantes y velocidades; ofrecer texto y limitar audio a lo probado mientras tanto. No volver a abrir B07.N. |
| Exportación Android API23–25 | BLOCKED | En B16/B25, corregir uso de API o decidir y justificar soporte mínimo; probar solo alcance afectado. |
| Paridad Android del núcleo y respaldo real | BLOCKED para declarar paridad | En B25, N01/N02/N03/N05 y matriz física faltante en Moto; conservar compilación y regresión automatizada PASS. |

Los bloqueos de aceptación no implican desactivaciones implementadas: esta rama solo modifica documentación. El prototipo conserva su comportamiento. El producto no deberá presentar como aceptadas las capacidades restringidas hasta resolver sus condiciones.

Respaldo aceptado: copias propias v1, sin firma ni cifrado, perfil técnico único; 16 MiB de ZIP/total, 4 MiB por archivo, 100 entradas y 1.000 eventos. Formato v0 de backup rechazado; migración SQLite v0→v1 sí probada. Hash no autentica remitente. No se acepta importación pública, sincronización ni borrado forense por este resultado.

La latencia p95 de 100 acciones, velocidades completas, Windows limpio, paridad y G7/G8 completos conservan sus gates futuros. No se afirman medidos. IA (ASR, tutor, recuperación, TTS e integración) queda fuera de B08.N; sus pruebas y decisiones B08.IA son independientes y **no bloquean el núcleo offline ni B09**. Tampoco se acepta FSRS, CAPT, curso ni revisión editorial por este cierre.

## Siguiente encargo: B09, Diseñar manifiesto de contenido

**Estado: listo para encargo; no iniciado en esta rama.** Dependencia crítica: B08.N favorable con el alcance reducido aquí decidido, satisfecha. Entradas de diseño: [R02/R08](REQUIREMENTS.md), [DATA_MODEL](DATA_MODEL.md), [PEDAGOGY](PEDAGOGY.md) y [recursos/derechos](EDUCATIONAL_RESOURCES.md). La revisión competente y los permisos por artefacto condicionan la publicación de contenido; no se dan por obtenidos ni impiden diseñar el manifiesto con fixtures propios. B03–B06/B08.IA no son dependencias de B09.

Criterios de aceptación para el futuro B09:

1. Especificar un manifiesto versionado con identificadores estables, idioma/nivel/objetivo, referencias de unidad/ejercicio/medio y hashes/versiones; separar manifiesto editorial de respaldo personal.
2. Registrar procedencia/autor, licencia o permiso, acciones permitidas, uso privado/distribuible, revisor, fecha/versión y estado de validación por artefacto. Unknown no autoriza publicación.
3. Trazar objetivos, soluciones/variantes y rúbricas; distinguir audio humano/sintético y material de práctica/evaluación reservado. Sin dar contenido IA por revisado.
4. Definir validaciones y ejemplos válidos/negativos que rechacen publicación de paquetes sin permisos/metadatos/revisión o referencias inconsistentes; los borradores permanecen explícitos.
5. Describir una unidad piloto mínima con contenido propio de ejemplo, sin construir el curso, el importador, B10 ni una unidad de producción B12.

La implementación y validación de ese manifiesto pertenecen al encargo B09. Este documento solo fija su alcance y aceptación.

## Comprobación de B08.N

Revisión de enlaces locales y coherencia de estados/dependencias; verificación de que el diff es documental y no altera B07.N. No se ejecutan nuevas pruebas de dispositivos ni de código: todos los resultados experimentales de esta decisión proceden de la evidencia mergeada.

Resultado de la comprobación documental: **PASS**, 11 archivos Markdown y 97 enlaces/anclas locales válidos dentro del repositorio. `git diff --check` sin errores y `git diff --exit-code 2a627fa -- prototipo_b07n` sin diferencias. Se contrastaron los estados/recuentos de los JSON citados y se verificó el SHA-256 del plan original externo, conservado sin cambios.


## Seguimiento acotado B13 — 04/12/2026

[B13](B13_AUDIO.md) amplía reproducción/captura y validación local de WAV, con 93 pruebas JVM PASS y APK aplicación compilado. Mantiene el PASS histórico automatizado 0.1.1 sin convertirlo en aceptación física actual. Auriculares/Moto, permisos reales, suspensión/cierre y escucha siguen NOT_RUN; aceptación física BLOCKED. Android implementa la petición de velocidades con altura fija, pendiente de escucha; Windows sigue solo 1× (criterio completo no cumplido). Instrumentación nueva BLOCKED por worker localhost/ADB. No se reabre B07.N ni se cierran R04/paridad/G7/G8 o aprobación editorial del piloto.
