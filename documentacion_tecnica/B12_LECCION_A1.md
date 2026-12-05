# B12 — Lección A1 e integración de contenido

04/12/2026, Europe/Madrid. Rama `p1/b12-leccion-a1`, creada desde `main` local `3a0460f8e7e980f69900c37016a26807de6d55fb` con árbol limpio. B09, B10, B11 y CI están presentes en esa base. `git fetch origin` falló (`getaddrinfo() thread failed to start`); HEAD y la referencia local `origin/main` coincidían. No se afirma que la referencia remota esté actualizada. No se copiaron ni simularon dependencias de otras ramas. Sin merge.

**Parcialmente implementado; aceptación pedagógica bloqueada.** Se resuelven el importador Kotlin y la sintaxis ejecutable que bloqueaban la integración B11. El piloto propio conserva permisos, procedencia de generación y revisión competente pendientes. No se cierra B12 pedagógico, R02/R04/R03 completos, P1 ni G7/G8.

## Alcance implementado

`content/ContentRepository.kt` define el puerto y `DirectoryContentRepository`: importación de directorios locales, inspección sin instalar, catálogo privado de instantáneas inmutables y acceso solo a contenido admitido. Sin ZIP, descargas, interpretación de HTML, scripts ni ejecución de instrucciones del paquete. `ContentJson.kt` y la copia congelada `ManifestSchema.kt` comprueban el esquema B09 exacto `1.0.0`, UTF-8 estricto, NFC editorial, claves duplicadas, campos desconocidos, tipos, IDs, fechas, versiones, referencias y objetivos. Una prueba compara la copia de esquema con el original B09; no es un motor JSON Schema general.

Se comprueban antes de admitir: inventario completo, rutas POSIX seguras/minúsculas, dispositivos Windows, límites, tamaño y SHA-256 de los bytes originales, relaciones exactas ID/versión/tipo, ausencia de ciclos y huérfanos y todos los cuerpos ejecutables. Límites B09: 256 KiB de manifiesto, 100 artefactos, 4 MiB por artefacto, 16 MiB de cuerpos y 256 entradas de directorio. Se limita además el catálogo a 100 paquetes. El parser compartido impone profundidad 12 y hasta 2.000 elementos por array. Solo paquetes/artefactos de versión mayor 1 y cuerpo exacto `1.0.0`.

`ContentFiles` verifica rutas canónicas y atributos sin seguir enlaces: `Os.lstat` en Android API21+ y atributos NIO en JVM, mediante reflexión para no exigir NIO API26 en Android 23-25. Se rechazan enlaces/entradas especiales y `isOther` en JVM, incluidos puntos de reanálisis de directorio. No se declara probado un enlace/junction real en esta ejecución: su creación de prueba fue denegada por el entorno. El perfil actual admite **solo texto JSON para consulta/práctica**; rechaza medios/transcripciones sin un lector de formato implementado. El banco reservado queda en cuarentena y nunca entra en el catálogo de estudio. No implementa acciones de distribución, índices o entrenamiento.

`ContentAuthority` es un puerto del operador anfitrión, externo a los paquetes. Su `EvidenceSnapshot` contiene los registros exactos B09 de derechos y revisión, dictámenes de definiciones B11 y retiradas. Por defecto está vacío: no hay aprobaciones reales ni una opción de autoaprobación en UI. El anfitrión debe verificar documentos, cualificación, consentimiento y alcance, proteger y proporcionar el registro; esta entrega no inventa un revisor ni autentica identidades. Declaraciones `verified`/`validated` dentro de un paquete no autorizan nada por sí solas.

Cada definición automática requiere además `DefinitionReview(packageRef, exercise, definitionSha256, reviewerId, competenceEvidenceRef, reviewEvidenceRef)` en la autoridad confiable. El fingerprint B11 incluye forma, respuestas completas, restricciones, contexto y regla. El revisor y referencia deben coincidir con la revisión editorial del ejercicio. La admisión vincula paquete, versión y hash de manifiesto a consulta/práctica. Se renueva la consulta a la autoridad al abrir, enumerar, evaluar y operar sobre el recorrido; retirada o evidencia ausente bloquean usos nuevos, sin borrar historia.

`accepted` instala todos los bytes de la instantánea ya comprobada mediante staging, sincronización de archivos y renombrado en el mismo directorio; `quarantined` y `rejected` no crean catálogo ni exponen cuerpos al alumno. El origen puede cambiar después de la admisión sin alterar la instantánea. Reimportar idéntico es idempotente; misma identidad de paquete con bytes diferentes, o mismo artefacto/versión con hash distinto en otra versión de paquete, se rechazan incluso tras reabrir el repositorio. Los escritores se serializan dentro de un proceso. No se afirma soporte de escritores multiproceso, resistencia a un atacante que controle el catálogo/autoridad, atomicidad frente a cambios hostiles simultáneos del árbol de origen o durabilidad probada ante corte físico. El directorio privado debe protegerse en el anfitrión. Un staging dejado por un cierre abrupto no se enumera como lección; no hay recolección automática de esos restos.

## Cuerpos ejecutables 1.0.0

Todos los cuerpos son objetos JSON UTF-8/NFC; `body_version` es obligatorio y exactamente `1.0.0`. Todos los campos de cada fila son obligatorios; se rechazan campos desconocidos. No se interpreta prosa como una regla. Las referencias tienen exactamente `id` y `version`.

| Tipo | Campos además de `body_version` y restricciones |
|---|---|
| `unit` | `title_es`, `steps`. Cada paso: `id`, `phase`, `text_es`, `text_eu` (texto/null), `exercise` (ref/null). De 5 a 32 pasos en las cinco fases `SITUATION`, `INPUT`, `PRACTICE`, `PRODUCTION`, `REVIEW`, sin retrocesos. Situación/input sin ejercicio; las otras fases con ejercicio. IDs de paso únicos; las referencias coinciden exactamente con las relaciones del manifiesto. |
| `exercise` | `prompt_es`, `shape`, `solutions` (refs), `variants` (refs), `rubric` (ref), `context` (mapa), `closed_answer_set` (booleano), `rule`. Solo relaciones solución/variante/rúbrica y coincidencia exacta con las referencias del cuerpo. |
| `shape` | `{"type":"gap","slot_ids":[...]}`, `{"type":"ordering","tokens":[{"id":"...","text":"..."}]}` o `{"type":"translation"}`. IDs locales únicos, ASCII acotado y hasta 128 huecos/fichas. Los IDs de ocurrencia son opacos. |
| `solution` / `variant` | `answers`: lista de `{id, parts, required_context}`. `parts` es la respuesta completa por posición; `required_context` es únicamente un mapa de igualdades exactas contra el contexto editorial. Una solución no puede estar vacía; un artefacto de variantes sí puede declarar `answers: []`. Hasta 128 respuestas por artefacto y IDs únicos. El ID B11 de respuesta es `artifact_id:answer_id`, con la versión del artefacto. |
| `rule` | `id=declared-exact`, `version=1.0.0`, `unicode` (`EXACT`/`NFC`), `case` (`EXACT`/`ASCII_INSENSITIVE`), `spaces` (`EXACT`/`TRIM_ASCII_SPACE`), `ignored_punctuation` (lista explícita de caracteres ASCII de puntuación). Se aplican las restricciones B11; la ordenación requiere política exacta. |
| `rubric` | `mode` (`declared_exact`/`human_review`), `criteria_es` (1-16 textos), `uncertain_outcome=needs_review`. Los criterios son instrucciones para la persona revisora, no código. Producción exige `human_review` y repertorio abierto. |

Los mapas de contexto tienen hasta 32 claves ASCII acotadas y valores de texto. El perfil rechaza cualquier definición que B11 diagnostique como forma/regla/restricción/respuesta inválida; además exige al menos una solución aplicable en ese contexto. Los textos se muestran con `Text`/campos Compose; no son Markdown ejecutable ni HTML. Nuevos tipos requieren nueva implementación y pruebas, sin fallback silencioso.

## Evaluación, persistencia y recorrido

`LessonJourney` une el repositorio con B11 y el `ProgressRepository` B10 existente. El dominio permanece sin Compose, reloj, IDs aleatorios, red ni IA. El productor entrega `EventStamp` con UUID, reloj lógico y UTC estables para reintentos. `submit` conserva el original exacto y el resultado B11 mediante el puente B10; un append fallido no se acusa como guardado. Se permiten segundos intentos y se preservan ambos. Una rúbrica `human_review` siempre deja `needs_review`, incluso ante coincidencia literal con el ejemplo.

`evaluation_ref` contiene una envoltura `b12-lesson-attempt-1.0.0` con `lesson_context` (paquete/versión/hash del manifiesto/unidad/versión/paso) y la traza B11 original en `evaluation`. No se altera ni reevalúa la respuesta durante replay. Esto evita mezclar intentos de versiones/paquetes diferentes aunque coincidan IDs de ejercicio.

`completeStep` añade `lesson_step_completed` con `schema_version=1` y payload `{body_version, lesson_context, attempt_id}`. Situación/input no requieren intento; los demás pasos requieren un intento anterior de ese ejercicio/paso/versión. El replay B12 ordena por `(logicalTime,deviceId,id)`, valida contexto y secuencia y reconstruye la siguiente fase. Datos incompletos/futuros no adelantan el recorrido. Reintento idéntico no duplica; UUID en conflicto falla. Haber enviado una tarea pendiente permite continuar, **sin afirmar acierto ni dominio**.

SQLite sigue en esquema 2, evento B10 v1 y proyección B10 v1; no se cambian migraciones. B10 conserva el nuevo tipo como evento opaco en `pendingEvents`; B12 lo interpreta en su proyección propia. Este comportamiento es compatibilidad explícita, no pérdida del checkpoint ni una función FSRS. La caché B10 sigue reconstruyéndose; los intentos sobreviven aunque falte el paquete o se retire. La copia SQLite completa incluye los checkpoints e intentos; no incluye el catálogo de contenido ni sus medios. El ZIP técnico v1 sigue rechazando eventos educativos. Respaldo portatil de producto: B16, sin adelantarlo.

`LessonPanel` integra una pantalla Compose mínima en el prototipo: catálogo admitido, lectura por fases, campos de hueco/texto, fichas por ocurrencia, feedback honesto, segundo intento y continuación. El anfitrión puede inyectar un `ContentRepository` admitido en `PrototypeApp`; el predeterminado usa autoridad vacía y muestra que no hay lecciones aprobadas. La API de importación/editorial es programática; no se ofrece al alumno un botón para aprobar el piloto o editar permisos. No hay una instalación automática del borrador, ni se afirma prueba manual de UI, accesibilidad o Moto. Los rótulos del prototipo y sus herramientas B07.N se conservan.

## Piloto y aceptación pendiente

[Paquete](../contenido_b12/piloto/manifest.json), [secuencia y tareas](../contenido_b12/README.md), [origen](../contenido_b12/ORIGEN_PILOTO.md). 21 artefactos propios de demostración, 7 pasos y 5 ejercicios. Contexto de primer encuentro, diálogo escrito, práctica de un modelo literal, producción con información propia y tarea nueva tras una pausa elegida por el alumno. No hay programación de repaso. Los conjuntos cerrados pertenecen solo a tareas de reproducción del modelo; no afirman agotar los órdenes/traducciones del euskera.

Faltan permisos/titularidad y evidencia de generación resueltos, dictamen competente de euskera/objetivos/nivel/variantes/rúbricas y input humano autorizado/revisado. No se ha medido eficacia, transferencia humana ni retención diferida. El borrador no cumple todavía la aceptación pedagógica de una lección completa según PEDAGOGY/R02/R04. Tampoco se incorporan tarjetas/vocabulario, FSRS, adaptación, tutor, sincronización ni publicación.

## Validación observada

| Comprobación | Resultado observado |
|---|---|
| Compilación y ejecución JVM Windows | PASS, 66/66 pruebas con las mismas clases JUnit: 45 regresión + 21 escenarios compartidos nuevos. Task alternativo `:desktop:b12RestrictedTests`; no se presenta el worker bloqueado de `:desktop:test` como PASS. |
| Compilación Android de aplicación | PASS, `:androidApp:assembleDebug` genera APK con las fuentes B12. |
| Compilación de instrumentación | Kotlin PASS; APK de pruebas BLOCKED en `compileDebugAndroidTestJavaWithJavac`, conexión al worker localhost denegada. |
| Ejecución Android B10/B11/B12 | NOT_RUN; ADB no puede iniciar/conectar su servidor. Ningún resultado físico Moto. |
| Python B09 | PASS, 28/28; ambos pilotos `quarantined`, salida 2 esperada. |
| UI/manual, accesibilidad, enlace/junction creado y eficacia | NOT_RUN/BLOCKED según el entorno; no se infieren del PASS de compilación o fixtures. |

Los resultados y hashes de la versión final se registran en [COMPROBACIONES_B12.json](../prototipo_b07n/evidencias/b12/COMPROBACIONES_B12.json) y el log enlazado desde allí. Los resultados históricos B09/B10/B11/B07.N se conservan. Se distingue ejecución JVM de compilación Android; no hay pruebas físicas en Moto.

Comando habitual, sin restricciones de loopback, desde `prototipo_b07n`:

```powershell
.\gradlew.bat :desktop:test :androidApp:assembleDebug :androidApp:assembleDebugAndroidTest --init-script evidencias/b11/regresion.init.gradle --offline --console=plain
```

El ensamblado de instrumentación se intentó por separado añadiendo `:androidApp:assembleDebugAndroidTest`; su fallo de worker se conserva en `instrumentacion-bloqueada.txt`.

En este entorno se bloquea la conexión al daemon/worker por localhost. Se ejecuta Gradle en el proceso lanzador y el mismo JUnit mediante `JavaExec` directo (sin protocolo del Test Executor); no se inventan resultados del task `:desktop:test`. La alternativa no modifica el compilador ni el task de pruebas estándar del proyecto. Variables de proceso y comando utilizados:

```powershell
$env:JAVA_HOME = 'C:/Program Files/Android/Android Studio/jbr'
$env:GRADLE_USER_HOME = 'C:/Users/USUARIO/Documents/Euskera/prototipo_b07n/.tools/gradle-home'
$env:ANDROID_USER_HOME = 'C:/Users/USUARIO/Documents/Euskera/prototipo_b07n/.tools/android-user'
$env:ANDROID_HOME = 'C:/Users/USUARIO/AppData/Local/Android/Sdk'
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$agentJar = Get-ChildItem "$env:GRADLE_USER_HOME/wrapper/dists" -Recurse -Filter gradle-instrumentation-agent-9.6.0.jar | Select-Object -First 1 -ExpandProperty FullName
$env:JAVA_OPTS = "-Xmx2048m -Dfile.encoding=UTF-8 -javaagent:$agentJar"
.\gradlew.bat :desktop:b12RestrictedTests :androidApp:assembleDebug --init-script evidencias/b12/restricted.init.gradle --offline --console=plain --no-daemon '-Dorg.gradle.jvmargs=-Xms64m -Xmx2048m -Dfile.encoding=UTF-8'
```

La configuración inicial que usaba `$env:LOCALAPPDATA` no encontró el SDK dentro del entorno aislado; se corrigió a la ruta absoluta existente. Sin cambios globales, descargas, dependencias o lockfiles nuevos. El primer escenario SQL compartido falló por separar un punto y coma dentro de una cadena del DDL congelado; se corrigió al lector por líneas ya usado por B10. El primer ensamblado de instrumentación encontró otra conexión de worker bloqueada en javac; el intento de desactivar el fork no resolvió ese bloqueo. Intentar cambiar `javaCompiler` desde el init script fue rechazado por ser una propiedad final de AGP; se retiró esa configuración. El APK de instrumentación queda BLOCKED por el entorno, no PASS.

La instrumentación disponible amplía el runner existente: `adb shell am instrument -w -e mode learning eu.euskera.prototype.test/eu.euskera.prototype.AudioRegressionInstrumentation`. Ejecuta los escenarios comunes B12 y subconjuntos técnicos B10/B11, sin abrir el micrófono ni afirmar audibilidad/UI. Para ejecutarlo primero hay que instalar ambos APK en un dispositivo/emulador seleccionado. `adb devices -l` no pudo iniciar el servidor en esta sesión; Android ejecutado **NOT_RUN**, no equivalente a fallo de las aserciones. No se arrancó un emulador ni se instaló nada en el Moto. Lint y su FAIL histórico de exportación API23-25 no se cierran aquí.

Desde raíz: `python -m unittest discover -s contenido_b09 -v`; ambos pilotos con `validate_manifest.py` conservan `quarantined`, salida 2 esperada. La prueba Kotlin `pilotQuarantine` verifica además el aislamiento B12 y la copia congelada del esquema. Fixtures positivos con derechos/revisores hipotéticos solo en memoria; no acreditan contenido real.


## Seguimiento de audio B13 — 04/12/2026

El rechazo de todos los medios descrito arriba corresponde a la entrega histórica B12. [B13](B13_AUDIO.md) añade al lector únicamente WAV PCM16 mono16k local con rutas/tamaños/hash y autoridad editorial/consentimiento vigentes. No cambia ni aprueba este piloto, sus variantes, permisos o nivel; B12 pedagógico continúa BLOCKED y en cuarentena. La instrumentación se volvió a intentar: continúa BLOCKED por worker localhost; ejecución Android no acreditada. No se reescriben los resultados históricos de esta página.

## Extensión B17 — 05/12/2026

Se añade `planning` opcional al cuerpo de unidad 1.0.0, sujeto al mismo hash/revisión y política de versiones inmutables; unidades históricas siguen admitiéndose sin metadatos de adaptación. `LessonJourney.submit` acepta ayuda declarada opcional en el campo B10 existente, sin cambiar traza B11/wrapper B12 ni checkpoints. UI permite repetir tareas visitadas; las pendientes conservan continuación. [Contrato B17](B17_PLAN_ADAPTATIVO.md). Piloto sin cambios y en cuarentena.
