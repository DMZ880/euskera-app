# B11 · Motor de evaluación determinista

03/12/2026, Europe/Madrid. Rama `p1/b11-evaluacion-determinista`, base `bd448e0` (B10). En la implementación inicial, `origin/main` estaba en `bc6c766` y solo incluía hasta B09; se conserva B10 como base porque B11 depende de su contrato. En la comprobación posterior de este encargo la rama solicitada ya existía, con B11 en `e57998b` y árbol limpio; se conservó esa implementación sin recrear la rama. No se realiza merge ni se crean nuevos commits o pushes en esta comprobación.

**Núcleo técnico implementado y probado en JVM Windows; Android compilado, ejecución NOT_RUN.** R03 queda cubierto en este contrato acotado, sin aceptación lingüística ni cierre global de producto/G7/G8. [Criterios](BACKLOG.md#b11-motor-de-evaluación-determinista), [evidencia de ejecución y hashes](../prototipo_b07n/evidencias/b11/COMPROBACIONES_B11.json).

## Arquitectura y dependencias disponibles

`evaluation/DeterministicEvaluator.kt` es dominio compartido JVM/Android, sin Compose, almacenamiento, reloj, aleatoriedad, servicios IA ni red. Solo utiliza Kotlin/JDK y `kotlinx-serialization-json` ya fijados en la base. No se cambian versiones, lockfiles, esquema SQLite 2, evento v1 ni proyección v1. `EvaluationAttemptPayload.kt` adapta el resultado al evento B10 existente; no crea IDs, fechas, sesiones ni progreso por sí mismo.

La referencia Python B09 valida manifiesto, archivos y evidencia editorial; **no existe importador Kotlin/ContentRepository ni una sintaxis ejecutable completa de cuerpos B09**. Tampoco existe un registro de admisión/revisión real del piloto. No se recrean ni se simulan esas dependencias: el contrato B11 recibe una definición tipada y una instantánea confiable separada. No lee ni transforma automáticamente los JSON ilustrativos del piloto, ni interpreta sus restricciones españolas como reglas ejecutables.

Puede avanzar el evaluador puro, su puente B10 y las pruebas con fixtures propios. Queda **bloqueada la integración con contenido real** hasta disponer de adaptador/importador con admisión B09, revisión competente y traducción verificada de cuerpos/restricciones a este contrato. No se construyen lecciones, UI educativa, FSRS, adaptación, tutor, sincronización ni puntos posteriores.

## Contrato de entrada 1.0.0

`EvaluationContent` identifica ejercicio por ID/versión y contiene forma de respuesta, soluciones, variantes, contexto editorial fijo, regla y declaración de repertorio cerrado. `DeclaredAnswer` tiene ID/versión, respuesta completa y restricciones. Las colecciones son entrada de una llamada; el productor debe proporcionar una instantánea estable y no mutarla concurrentemente.

| Forma | Original recibido | Comparación |
|---|---|---|
| `Gap(slotIds)` | Cadena JSON que codifica un array de cadenas en el orden declarado de huecos. | Una cadena por hueco. Se compara el vector completo con cada solución/variante completa; no se mezclan partes de distintas variantes. |
| `Ordering(tokenIds)` | Cadena JSON que codifica un array de IDs de ocurrencia. | Secuencia exacta de IDs, con longitud/multiplicidad. Dos apariciones de la misma palabra tienen IDs distintos. No se ordena el array ni se fragmenta una frase por espacios. |
| `Translation` | Cadena del alumno, literal; no se interpreta como JSON. | Coincidencia con una traducción declarada tras aplicar solo la política explícita. No se infiere significado, flexión, sinonimia ni orden alternativo. |

Los arrays son un **formato de transporte técnico**, no una UI para el alumno. Su espacio sintáctico JSON no pertenece a los valores; se preserva igualmente en `original`. Espacios/escapes dentro de cada cadena se interpretan como parte de su valor y se comparan según su política. No hay un segundo campo de respuesta derivada que pueda contradecir al original.

`variants=null` significa datos ausentes y produce `needs_review`; `variants=[]` declara expresamente que no hay variantes adicionales. Soluciones vacías, referencias inválidas/repetidas, forma incoherente o respuestas de referencia incompletas impiden decidir. Huecos e IDs deben ser únicos, no vacíos y como máximo 128. Respuesta original limitada a 4.096 unidades UTF-16 y arrays planos de hasta 128 cadenas; JSON mal formado, anidado, tipos erróneos, UTF-16 con sustitutos aislados o entrada fuera de límites quedan pendientes, conservando el original en el resultado. No se trunca ni se repara una entrada.

Las restricciones ejecutables son únicamente igualdades exactas `requiredContext` contra `context` editorial fijo. Contexto ausente o restricción no soportada/en prosa → `needs_review`; contexto conocido distinto → alternativa no aplicable. La respuesta del alumno nunca fija ese contexto. Sin una solución principal aplicable tampoco se decide. Nueva clase de restricción necesita contrato/regla versionados y pruebas propias.

## Evidencia y frontera de confianza

`EvaluationEvidence` se proporciona **fuera de la definición**, por un productor interno confiable. Exige referencia a admisión B09, revisor, evidencia de competencia y dictamen sobre **toda la definición**, junto con SHA-256 exacto de esta. El fingerprint incluye ejercicio, forma, soluciones/variantes y sus IDs/versiones, restricciones, contexto, regla/política y repertorio abierto/cerrado. Ordena claves de mapas; no normaliza sus cadenas. Cualquier cambio exige renovar evidencia; un hash no demuestra competencia ni derechos.

Sin instantánea, con campos vacíos o hash distinto → `needs_review`, tanto ante coincidencias como ante respuestas distintas. Este contrato **no verifica identidades, permisos, documentos externos ni revocaciones**. El futuro adaptador debe resolverlos y entregar una instantánea vigente antes de cada nuevo uso; no basta copiar declaraciones de aprobación del paquete. Los tests construyen evidencia hipotética solo en memoria: no existe fichero de aprobación del piloto ni se publica como evidencia lingüística real.

## Regla `declared-exact` 1.0.0

Motor `deterministic-evaluator` 1.0.0. ID/versión de regla desconocidos no hacen fallback: `needs_review`, con regla solicitada registrada y regla aplicada null.

| Política de texto | Conducta |
|---|---|
| `unicode=EXACT` (predeterminada) | Igualdad literal; no equipara formas compuestas/descompuestas. |
| `unicode=NFC` | Solo equivalencia canónica con `java.text.Normalizer` NFC. Nunca NFKC, transliteración ni eliminación de diacríticos. |
| `case=EXACT` (predeterminada) | Mayúsculas significativas. |
| `case=ASCII_INSENSITIVE` | Solo A–Z → a–z. No depende del locale ni aplica case folding Unicode, que este contrato no soporta. |
| `spaces=EXACT` (predeterminada) | No recorta, colapsa ni elimina espacios, tabuladores, saltos, NBSP o caracteres invisibles. |
| `spaces=TRIM_ASCII_SPACE` | Solo recorta U+0020 en los extremos. Conserva espacios internos y el resto del espacio Unicode. |
| `ignoredPunctuation` (vacía por defecto) | Elimina únicamente los caracteres ASCII de puntuación enumerados en esa regla revisada. Listas que incluyan letras, espacios, diacríticos o puntuación no ASCII no se soportan. |

Orden fijo: NFC si está habilitado → minúsculas ASCII si están habilitadas → quitar la puntuación enumerada → recortar U+0020 si está habilitado. Se aplica a cada cadena de referencia y de respuesta por separado. Una cadena normalizada vacía deja el caso pendiente. Las opciones no exactas **no son una política general del curso**: deben autorizarse para cada ejercicio y quedan vinculadas al dictamen. En ordenación los IDs son opacos y solo se admite política exacta; no se normalizan.

No hay distancia de edición, fuzzy matching, umbral de similitud ni generación de variantes. La tabla NFC es la del runtime: JBR21 es el entorno ejecutado; compilar Android no acredita su paridad. Cambiar runtime/plataforma de normalización exige ejecutar la batería antes de aceptar ese uso. No se promete equivalencia universal entre tablas Unicode de runtimes aún no probados.

## Decisiones y trazabilidad

| Resultado | Condición |
|---|---|
| `accepted` | Datos, restricciones y evidencia suficientes, respuesta de usuario/confirmada por humano y coincidencia con una respuesta aplicable declarada. |
| `rejected` | Mismas garantías anteriores, sin coincidencia y **`closedAnswerSet=true` revisado**. Una longitud/orden distinto puede ser un no-match de ese conjunto cerrado. |
| `needs_review` | Datos/evidencia/revisión/contexto insuficientes, regla/forma/restricción no soportada, entrada incompleta o no interpretable; origen ASR/IA/desconocido; o no-match con repertorio abierto. No equivale a fallo del alumno. |

Una lista de traducciones puede ser incompleta aunque tenga una solución correcta: `closedAnswerSet=false` es el valor predeterminado. Solo una revisión explícita del conjunto en ese contexto permite usar rechazo automático. El motor no declara exhaustivas las variantes de euskera.

`EvaluationResult` conserva `original` exacto (incluido null), ejercicio, origen, resultado, motivo y referencia coincidente. `traceJson` es una instantánea serializada inmutable con versión del contrato de traza, motor y regla solicitada/aplicada, política, fingerprint, evidencia y decisión. La prioridad de motivos es fija; se devuelve el primer impedimento, no un diagnóstico lingüístico. Si varias respuestas coinciden, se conserva la primera según el orden editorial soluciones→variantes.

`toAttemptPayload()` guarda el original en `response_original`, la traza en `evaluation_ref` y `evaluation_origin=rule`. B10 guarda el evento íntegro y proyecta los tres resultados con sus garantías existentes. Se prueba reapertura, duplicado, reconstrucción y conservación de la traza. La proyección B10 es un resumen y no expone todos sus campos: la auditoría está en el evento. Su límite de sobre de 64 KiB sigue vigente; el llamante conserva una entrada que no pueda guardarse. No se amplía ese límite ni se inventa una persistencia alternativa.

## Pruebas de evaluación

**PASS: 28/28 pruebas B11 JVM Windows**, cero fallos/omisiones. [Fixtures propios](../prototipo_b07n/desktop/src/test/kotlin/eu/euskera/prototype/EvaluationFixtures.kt), [batería](../prototipo_b07n/desktop/src/test/kotlin/eu/euskera/prototype/EvaluationTests.kt). Cubren soluciones/variantes, huecos posicionales/combinaciones no declaradas, órdenes alternativos y ocurrencias repetidas, restricciones, Unicode compuesto/descompuesto, diacríticos, ASCII case, puntuación, espacios e invisibles, negativos cercanos, datos/evidencia ausentes o caducados, entradas mal formadas/límites, origen no confirmado, repetibilidad y locale turco, hash estable con mapas reordenados, traza inmutable y puente SQLite B10. Las cadenas son literales de test, no traducciones ni variantes aprobadas para enseñanza.

## Regresión y piloto

**PASS: 45/45 JVM total**, 28 B11 + 9 B10 + 6 Core + 2 AudioSignal, sin fallos ni omitidas. Evidencia histórica B07.N/B10 conservada; `regresion.init.gradle` dirige las nuevas salidas Core a `build/evidencias-b11-regresion`. No se interpreta esta regresión como nueva aceptación física del spike.

**PASS: 28/28 tests Python B09** sin modificar contenido ni su evidencia histórica. CLI del piloto: `quarantined`, salida 2 esperada, por borrador y evidencia pendiente. Es comprobación del bloqueo, no aprobación del piloto ni de los fixtures B11.

## Compilación por plataforma

**PASS JVM Windows:** fuentes principales y de test compiladas y ejecutadas con JBR21. **PASS Android:** `:androidApp:assembleDebug` recompila las fuentes compartidas y produce APK debug. No se genera un instalador Windows nuevo. Sin dependencias nuevas, instalaciones globales ni descargas; resolución Gradle `--offline` con caché existente.

## Ejecución por plataforma y límites

JVM Windows: pruebas técnicas anteriores ejecutadas. Android/Moto/emulador B11: **NOT_RUN**, sin instalación ni ejecución del motor en dispositivo. UI educativa, accesibilidad de nuevos flujos, desconexión física, uso pedagógico real, revisión de variantes y G7/G8 completos: no acreditados. No se ejecuta lint ni se resuelve el FAIL histórico de exportación Android API23–25 (B16/B25). No se añaden licencias, materiales externos ni medios; la auditoría de alcance confirma uso de dependencias ya fijadas y fixtures técnicos propios.

## Comandos observados

Desde `prototipo_b07n`, PowerShell; variables solo de proceso:

```powershell
$env:JAVA_HOME = 'C:/Program Files/Android/Android Studio/jbr'
$env:GRADLE_USER_HOME = 'C:/Users/USUARIO/Documents/Euskera/prototipo_b07n/.tools/gradle-home'
$env:ANDROID_USER_HOME = 'C:/Users/USUARIO/Documents/Euskera/prototipo_b07n/.tools/android-user'
$env:ANDROID_HOME = "$env:LOCALAPPDATA/Android/Sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
.\gradlew.bat :desktop:test :androidApp:assembleDebug --init-script evidencias/b11/regresion.init.gradle --offline --console=plain
```

Resultado final: `BUILD SUCCESSFUL`, 45 pruebas. Se ejecutó también el filtro `:desktop:test --tests eu.euskera.prototype.EvaluationTests :androidApp:assembleDebug --offline --console=plain`: 28/28 y APK PASS. La primera llamada dentro del sandbox no conectó con el daemon local; se repitió fuera de esa restricción manteniendo modo offline. El primer init script usaba `project()` sobre Gradle y falló antes de los tests; corregido a `rootProject.project()`. La primera compilación advertía sobre visibilidad del `copy()` del resultado; corregido con `@ConsistentCopyVisibility`, sin ese aviso en la compilación final.

Desde la raíz: `python -m unittest discover -s contenido_b09 -v` y `python contenido_b09/validate_manifest.py contenido_b09/piloto` (salida 2 esperada). Reportes JVM locales: `prototipo_b07n/desktop/build/test-results/test` y `prototipo_b07n/desktop/build/reports/tests/test`. Checks documentales y de alcance en la evidencia B11; no se sobrescriben resultados históricos para presentar este hito como aceptación de contenido o multiplataforma.

## Integración posterior B12 — 04/12/2026

Los bloqueos técnicos de importador/cuerpos se resuelven en [B12](B12_LECCION_A1.md), sobre la base mergeada local `3a0460f`. `DirectoryContentRepository` traduce solo cuerpos tipados admitidos y exige revisión externa B09 más `DefinitionReview` confiable del fingerprint completo B11. No cambia el motor, sus reglas, resultados ni fixtures históricos. Producción/rúbrica humana se conserva `needs_review` incluso ante coincidencia; el piloto sigue en cuarentena. Persistencia mediante la envoltura B12 de `evaluation_ref`, conservando dentro la traza B11 original. Se mantiene la distinción de ejecución JVM, compilación Android y ejecución Android/Moto no realizada; resultados nuevos en evidencia B12.
## Comprobación posterior del encargo · 03/12/2026

Se revisaron las instrucciones, los criterios B11 de la base B10, los documentos requeridos y las fuentes de dominio/persistencia/pruebas. El motor y sus 28 tests ya estaban implementados en `e57998b`; no se sustituyen ni se añaden variantes. Los cambios de esta comprobación son el script de validación JVM, este registro y la actualización de backlog/pruebas. [Evidencia separada](../prototipo_b07n/evidencias/b11/REVALIDACION_B11.json); la evidencia histórica se conserva intacta.

El comando Gradle de regresión falló antes de compilar con `Could not connect to the Gradle daemon`. El segundo intento con `--no-daemon -Dorg.gradle.jvmargs= -Dorg.gradle.internal.instrumentation.agent=false` también intentó crear un daemon de un solo uso y falló igual. No se solicita elevación ni se modifica el entorno global. Esto bloquea la nueva compilación de aplicación Windows/Android y la regresión Gradle completa en esta sesión; no invalida el PASS histórico ni constituye una nueva ejecución Android.

Se añadió [verificar-jvm.ps1](../prototipo_b07n/evidencias/b11/verificar-jvm.ps1), ejecutado desde `prototipo_b07n` con `.\evidencias\b11\verificar-jvm.ps1`. Usa JBR21 y los JAR de la caché existente, con versiones explícitas, sin red ni instalación. Invoca el compilador Kotlin 2.5.0 directamente, compila desde fuente siete archivos compartidos (dominio B11, puente y dependencias B10/audio/backup) y cuatro archivos de test en un directorio nuevo bajo `build/b11-jvm-direct`. No reutiliza clases precompiladas de aplicación ni simula dependencias. Los parámetros `-JavaHome` y `-CacheRoot` permiten indicar las rutas locales disponibles; si falta un JAR falla explícitamente.

| Ámbito de esta comprobación | Resultado observado |
|---|---|
| Compilación JVM del subconjunto indicado | PASS, desde fuentes actuales con dependencias ya fijadas. No incluye Compose ni empaquetado. |
| Ejecución B11 JVM Windows | PASS 28/28, incluidos puente SQLite, originales, traza y repetibilidad. |
| Regresión JVM B10 y señal de audio | PASS 11/11 (9 ProgressTests + 2 AudioSignalTests); 39/39 total, sin fallos ni omisiones. |
| CoreTests / aplicación Windows / Gradle completo | No repetidos con éxito en esta sesión: daemon bloqueado. 45/45 total es evidencia histórica, no resultado de este script. |
| Compilación Android nueva | BLOCKED antes de las tareas por conexión al daemon; compilación histórica PASS conservada. |
| Ejecución Android/Moto/emulador | NOT_RUN. |
| Referencia Python B09 | PASS 28/28; piloto `quarantined`, salida 2 verificada por separado. |

La primera ejecución del nuevo script compiló bien, pero tres pruebas B10 fallaron por resolver `src/test/resources/schema_v1.sql` desde la raíz del prototipo. Se corrigió el directorio de trabajo del proceso JUnit a `desktop` con restauración en `finally`; la ejecución final dio `OK (39 tests)`. No se cambió el fixture ni la lógica de esas pruebas. Los bloqueos de integración editorial/importador, la cuarentena y los límites de producto anteriores se mantienen.
