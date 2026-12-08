# Validación técnica, lingüística y pedagógica

## Unidad D05 · 08/12/2026

`./evidencias/d05/run-checks.ps1 -Block Logic/Windows/Android/Package/Emulator` (un valor por ejecución, desde `prototipo_b07n`). D05 añade pruebas de todas las soluciones/variantes, negativas justificadas, desconocidos/producción pendientes, actualización desde catálogo anterior y preservación de tarjetas/checkpoints. `:desktop:personalDataWindows` usa main normal, navegación explícita y tres JVMs; Android añade `d05-ui`/`d05-ui-reopen` sobre `.uxtest`. El smoke mantiene su negativo controlado. [Comandos ejecutados, resultados y límites](../prototipo_b07n/evidencias/d05/RESULTADOS.md).

Aceptación final: 263 pruebas lógicas PASS, cuatro recorridos Windows PASS, cuatro modos Android PASS y comparación de 97 archivos JAR/APK PASS. Android final: AVD propio API36, x86_64, páginas 4 KB, RAM4 GB; `start-emulator.ps1` usa solo la imagen SDK existente y `.tools/d05-avds/`. El AVD anterior API36.1/16 KB sufrió ANR de sistema y cierres por LMKD; no se considera aceptado. Moto, audio y lectores hablados permanecen NOT_RUN. Lint final: 0 errores, 4 advertencias y 5 hints.

## Verificación estricta de experiencia · 07/12/2026

Nuevo `:desktop:studyExperienceWindows`: abre el main personal sin Actualizar lecciones, bloquea vacío/blancos, cambia secciones conservando borrador, responde, guarda vocabulario, recuerda/revela/valora, cierra/reabre y comprueba mismo paso/fecha, ventana estrecha y texto 200 %. Usa navegación explícita con `AccessibleUi(autoRoute=false)` y rechaza avisos de foco sin inicializar. Los recorridos existentes conservan sus aserciones/fallo controlado y usan las nuevas secciones/disclosures mediante botones reales. CI incorpora el nuevo recorrido junto al smoke original. Android añade modos `study-ui` y `study-ui-reopen` con AccessibilityNodeInfo del Activity real en APK `.uxtest`, sin autoridad/repositorio de test ni permisos de audio. [Comandos reales, fallos y resultados por plataforma](../prototipo_b07n/evidencias/ux/RESULTADOS.md).

## B27 — validación parcial y último foco pendiente — 07/12/2026

256/256 JVM estándar PASS y compilación/lint Android aislados PASS, 0 errores/sin NewApi. Smoke Windows anterior a los últimos ajustes PASS con negativo controlado; después del último foco, NOT_RUN por disponibilidad del ordenador. Teclado parcialmente observado, sin aprobación de Narrador/TalkBack, semántica/escala en emulador o Moto. G7/G8 y 57 físicos B13 abiertos. [Resultados exactos y siguiente comprobación](../prototipo_b07n/evidencias/b27/RESULTADOS.md).

## B26 — motor local y regresión (06/12/2026)

**PASS 243/243 JVM (18 B26 + 225 regresión), cinco recorridos Windows y smoke final; compilación/lint Android PASS sin NewApi.** Ejecución B26 Android/Moto NOT_RUN. `EventSyncTests` prueba dos perfiles aislados con repositorios/lección reales del fixture y B20 distribuido, duplicados, orden invertido y huecos de cursor, relojes desfasados, ediciones/repasos simultáneos, desconexión a mitad, pérdida del acuse/reapertura, rollback SQL, límites/allowlist, borrado contra edición/copia atrasada/B16 antiguo, identidad clonada, conflicto legado y migración v3→v4/copia/rollback. Runner estándar y script alternativo ejecutan las mismas clases; CI sigue descubriendo todos los *Tests y conserva el smoke Windows completo. [Comandos y resultados reales](../prototipo_b07n/evidencias/b26/RESULTADOS.md).

LAN sin transporte: certificados incorrectos/identidad TLS/par no autorizado por red/revocación del canal BLOCKED. Autorización/recibo/revocación local se prueba como lógica del motor, sin equivaler a seguridad LAN. Compilación Android, ejecución de emulador y Moto se registran por separado. G7/G8 completos y 57 físicos B13 abiertos; merge B25 no los cierra. [Contrato](B26_SYNC_EVENTOS.md).

## B24 — errores confirmados (06/12/2026)

`./evidencias/b24/run-checks.ps1 -Block First/Unit/Regression/Windows/Android` desde `prototipo_b07n` (elegir un valor). Batería B24 sobre el contenido B20 de producto y decisiones sintéticas: propuesta pendiente, fundamento concreto, confirmación personal, recuperación/valoración, fecha, reapertura, rechazo y retractación terminal con historial/tarjetas independientes conservados, B19/B17 sin nueva evidencia competente, variantes válidas, corrección sin respaldo y transcripción equivocada sin integrar ASR. Además, fechas históricas, reintentos, versiones/campos, trazas/contextos alterados, catálogo ausente, copia previa sin B24, doble restauración/prefijo antiguo sin resurrección, conflicto de historias y rollback ante fallos SQL en acciones/restauración.

Recorrido `:desktop:errorObservationWindows` por el main normal/B20 en tres JVMs aisladas, con propuesta → confirmación → repaso → cierre → reapertura → retractación → tercera JVM y cero activos; checkpoint/copia sintética tras primer recorrido útil. Conserva íntegros los cuatro checks Windows anteriores. El bloque Windows requiere acceso normal de escritorio para que B22 abra la fuente con el navegador; se preserva el fallo sandbox y se comprueba la repetición sin rebajar aserciones. [Resultados, comandos exactos, fallos y estado Android](../prototipo_b07n/evidencias/b24/RESULTADOS.md). R13/G5 y ejecución Moto siguen abiertos; 57 casos físicos B13 NOT_RUN. Sin audio nuevo, corrector generativo ni piloto B20.

## B23 — práctica guiada por turnos (06/12/2026)

Comandos desde `prototipo_b07n`: `./evidencias/b23/run-checks.ps1 -Block First/Unit/Regression/Windows/Android` (elegir un valor). **211/211 JVM PASS** (202 previas + 9 B23), recorridos Windows B23/B22/B20/smoke y observación visual adicional PASS; APK/Kotlin de instrumentación/lint Android PASS, ejecución Android/Moto NOT_RUN. Batería nueva sobre estados/textos originales, propuestas explícitas, ayuda diferida, límites, duplicados/acciones antiguas y cancelación; Windows abre el `main` normal con catálogo B20 de producto, sin proveedor/autoridad/UI sustitutos. Modos SESSION/TURN/NONE, contexto, cancelar/reabrir y retorno B20/B22. Conserva íntegros `:desktop:uiSmoke`, `:desktop:personalPracticeWindows` y `:desktop:guidedConsultationWindows`, gateway apagado. El bloque Windows B22 necesita escritorio normal para abrir la fuente mediante navegador; fallo sandbox se conserva y no se marca PASS. [Resultados por bloque](../prototipo_b07n/evidencias/b23/RESULTADOS.md), [checkpoint](../prototipo_b07n/evidencias/b23/REANUDAR.md).

**No es G5 integrado**: no hay modelos/proveedor, ASR/TTS/micro ni audio de B23. Rechazo de acciones antiguas es prueba técnica del estado local, no cancelación audible o reconexión de cascada. B06/B08.IA/R12/F19–F24/G5 abiertos; 57 casos físicos B13 NOT_RUN. Compilación/lint Android se separan de ejecución Android/Moto NOT_RUN; no se inicia piloto B20.

## B22 — consulta guiada local (06/12/2026)

`GuidedConsultationTests`: **12 métodos nuevos**, 202/202 JVM totales PASS (190 anteriores + 12), con el lanzador JUnit directo existente y dependencias locales. Comprueba búsqueda es/eu, fichas/citas exactas, abstención sin respaldo, citas existentes pero irrelevantes, cambios/ausencia/duplicado de fuente, material excluido e instrucciones adversarias como datos, variantes válidas, alcance personal y URLs fijas sin texto del alumno. No prueba un tutor generativo ni ejecuta los bancos reservados G2/G3.

`:desktop:guidedConsultationWindows` abre el main Windows normal y el catálogo B20 de producto con perfil temporal: consulta desde la lección, explicación española/ejemplos eu, fuente entregada al navegador real, equivalencia es/eu, variante válida, casos parciales y sin respaldo, cierre y continuidad en B20 con ayudas. Se observó además el PDF HABE en Brave, página 2 y §3.1 correctos. `:desktop:uiSmoke` y `:desktop:personalPracticeWindows` se conservan sin cambios y pasan, incluidos negativo controlado y B20/reapertura en tres JVMs; gateway apagado. El smoke sigue imprimiendo una incidencia de cierre de ReviewPanel ya presente en B21, registrada sin suprimirla ni ampliar alcance.

Desde `prototipo_b07n`: `./evidencias/b22/run-checks.ps1 -Block First/Unit/Regression/Windows/Android/All` (elegir un valor, sin barras). El bloque Windows requiere acceso de escritorio normal para que el handler pueda abrir el navegador; el sandbox muestra el fallback copiable, no un PASS falso. [Resultados por bloque, comandos, incidencias y límites](../prototipo_b07n/evidencias/b22/RESULTADOS.md), [checkpoint tras el primer recorrido útil](../prototipo_b07n/evidencias/b22/REANUDAR.md), [contraste de fuentes y permisos](../prototipo_b07n/evidencias/b22/FUENTES.md). Sin profesional externo ni dictamen; B04/B08.IA/G2/G3 abiertos. Compilación/lint Android y ejecución Android/Moto se informan por separado en el resultado, sin convertir compilación en ejecución ni cerrar G7/G8 completos.

Android final: APK, compilación Kotlin de instrumentación y lint PASS (0 errores, 5 advertencias, 3 hints); ejecución Android/Moto NOT_RUN. Inspección visual adicional inicialmente interrumpida y después reanudada por autorización expresa del usuario: PASS en main normal JDK 25, ficha legible y fuente HABE abierta en la página 2/§3.1; cierre normal de la app de prueba. No añade revisión profesional ni cierre de gates.

## B21 — Windows localhost y autenticación (05/12/2026)

Desde `prototipo_b07n`: `./evidencias/b21/run-checks.ps1 -Block All`; bloques independientes Gateway/Regression/Windows/Android. **20/20 Python gateway PASS** (HTTP localhost real, DPAPI nativo y subprocess), **190/190 JUnit PASS** por lanzador directo existente, smoke Windows conservado con fallo controlado y unidad B20 por `main` normal/tres JVMs PASS. Aviso offline comprobado en ambos recorridos. Compilación APK/Kotlin de instrumentación/lint Android PASS, **cero ejecución Android/Moto atribuida**. Check B21 añadido a CI, sin ejecución hospedada observada.

Bloque 1 completado antes de autenticación: deny-all/loopback/simulador/límites y recorridos Windows con gateway apagado, punto de reanudación conservado. Bloque 2 verifica código caducado/reutilizado/agotado/concurrente, pendiente sin confirmación y recogida única/ticket incorrecto, acceso sin credencial/token anterior/revocado/caducado, revocación tras arrancar servidor en otro proceso con otro dispositivo aún válido, DPAPI/corrupción/bloqueo, fallos de persistencia/replace, cliente real de referencia, límites WAV/HTTP/plazos/cancelación/aislamiento y ausencia de secretos en salida/estado. Audio y acción del operador son fixtures sintéticos; no modelos, micro, canal LAN o interacción humana real. [Comandos exactos, incidencias y matriz](../prototipo_b07n/evidencias/b21/RESULTADOS.md).

## Práctica personal B20 — 05/12/2026

`PersonalPracticeTests` añade 10 métodos sobre la unidad real incorporada a `main`: estado personal sin revisor, respuestas/variantes y negativas específicas, desconocidos y puntuación interna pendientes, límites estrictos/reservados, pilotos antiguos, bytes/rehash no concedidos, retirada, derechos/fuentes/definición ausentes y recorrido/ZIP/reapertura sin fabricar evidencia competente. `:desktop:personalPracticeWindows` abre el `main` normal en tres JVMs, con originales/dossier de producto y perfil aislado: lectura/huecos/intención/fichas/variante/interpretación pendiente, explicaciones/URLs y continuación tras cierre. No inyecta autoridad ni contenido de test. Se conserva `:desktop:uiSmoke` con todas sus aserciones y fallo controlado.

Resultado final: **190/190 JVM PASS**, ambos recorridos Windows PASS, Python B09 28/28 y tres cuarentenas estrictas; compilación Android/instrumentación Kotlin y lint PASS, sin ejecución Android. [Comandos, logs, hashes y límites](../prototipo_b07n/evidencias/b20/practica_personal/RESULTADOS.md). No acredita aprendizaje, revisión profesional ni piloto de cuatro semanas.

## B16 — 05/12/2026

`BackupTests`/`BackupScenarios` añaden 16 escenarios propios a la regresión: roundtrip/reapertura, doble importación sin escrituras, v1, corrupto/futuro/límites/rutas, referencias/medios, conflictos de UUID/identidad/ediciones/historial, rollback SQL y posterior a publicación WAV, recuperación simulada antes/después de commit y publicación sin sobrescribir copia previa. Mismos escenarios disponibles en instrumentación Android modo `b16`; compilación no es ejecución. El smoke Windows existente exporta desde UI, restaura dos veces en un perfil temporal vacío y reabre en otra JVM para comprobar progreso/tarjeta/frase y fecha B15 exacta, conservando el fallo controlado original. El selector de test elige un archivo temporal determinista; codecs/FilePort/confirmación/paneles son reales. [Comandos, resultados, bloqueo de workers/ADB y pendientes](../prototipo_b07n/evidencias/b16/RESULTADOS.md). Lint Android sin NewApi, minSdk23; check añadido al CI sin supresiones ni fallback. Pilotos en cuarentena y 57 pruebas físicas B13 NOT_RUN.

## B15 (04/12/2026)

`CardReviewTests` se descubre por `:desktop:test`: seis métodos, cinco vectores oficiales FSRS 5.0 long-term/45 transiciones, intervalos exactos y tolerancia absoluta 1e-8 en estabilidad/dificultad; olvido, DST, zona explícita, replay/duplicados/empates, versiones desconocidas, aplazamiento/pausa, límite de carga, SQLite offline/reapertura, preservación B10/B14 y rollback transaccional. `:desktop:uiSmoke` conserva todo el recorrido anterior y añade valoración/proxima fecha futura e idéntica en una nueva JVM. No usa SQL para comprobar resultados positivos.

110/110 JVM por lanzador directo existente y smoke Windows PASS; worker estándar BLOCKED por localhost, sin modificarlo ni atribuirle PASS. Python 28/28 y cuarentena B09/B12. Compilación Android se informa por separado de ejecución Android/Moto NOT_RUN; 57 celdas físicas B13 NOT_RUN. [Comandos, origen de vectores y resultados](B15_REPASO_FSRS.md), [evidencia B15](../prototipo_b07n/evidencias/b15/RESULTADOS.md). Ningún resultado acredita eficacia pedagógica ni cierra gates completos.

## Smoke de interfaz Windows

Desde `prototipo_b07n`: `.\gradlew.bat :desktop:uiSmoke --rerun-tasks --console=plain`. Abre la app real con fixture admitido y perfil temporal, acciona respuesta/corrección y tarjeta mediante accesibilidad, cierra y reabre en otra JVM y verifica progreso y datos desde UI. Incluye fallo controlado de tarjeta ausente; no altera el piloto. [Contrato, resultados y límites](UI_SMOKE_WINDOWS.md). Check separado: **`Euskera UI Smoke (Windows)`**; no sustituye la regresión JVM/Python/Android ni acredita G8 completo.

## B14 (04/12/2026)

La batería JVM directa compila fuentes actuales del dominio, importador y adaptadores con dependencias locales y ejecuta casos de duplicado, edición conservada, acepciones/formas, Unicode, reapertura offline, migración v2→v3 con rollback y copia SQLite. [Comandos, resultados y pasos manuales pendientes](B14_VOCABULARIO.md). Gradle/Compose y Android se informan por separado; ninguna compilación sustituye el flujo visual Windows o Moto.

Integración continua: [checks, comandos locales y límites](CI.md). El check `Euskera CI` vuelve a ejecutar las comprobaciones técnicas del estado actual; no acredita los gates manuales de este protocolo.

Protocolo general del estudio del 02/12/2026; sus umbrales son criterios propuestos, no métricas publicadas ni normas HABE. **Estado actualizado 03/12/2026:** B07.N cerrado y B08.N completado; hay resultados parciales ejecutados, según la [matriz B08.N y evidencia](DECISION_B08_N.md). El protocolo completo no está superado.

## Estado actual de comprobaciones
Realizadas en el estudio inicial: inventario, tamaños/hashes, identidad/estructura de libros, muestras de soluciones, metadatos de siete medios, GPU e investigación documental.

Realizadas y aceptadas en su ámbito B07.N: N01/N02/N03/N05 Windows, compilación Windows/Android y regresión digital/permisos 0.1.1 en emulador; los JSON y resultados se enlazan por área en [B08.N](DECISION_B08_N.md). No repetirlos como condición de la decisión ni marcar wrapper/compilación/SQLite Windows como pendientes.

No acreditadas por esa evidencia: N01/N02/N03/N05 completos en Moto, audio/permisos físicos 0.1.1, Windows limpio/desconexión física, velocidades completas y latencia UI. FAIL registrados: velocidades en UI y lint de exportación Android API23–25. Seguimiento específico en B13/B16/B25, sin reabrir B07.N. No se infiere que todo el protocolo sea NOT_RUN ni PASS.

IA, FSRS, sync, aceptación pedagógica y G7/G8 completos conservan sus gates propios. B08.N solo revisa resultados existentes y permite B09 con alcance reducido; no realiza experimentos nuevos.

## Comprobación del contrato B09 · 03/12/2026

Desde la raíz: `python -m unittest discover -s contenido_b09 -v` o `python contenido_b09/check_b09.py` (biblioteca estándar, Python 3.12+; probado 3.14.3). [Resultado y ejemplos](../contenido_b09/COMPROBACIONES_B09.json), [formato y límites](CONTENT_MANIFEST.md). Se comprueba aceptación positiva solo con evidencia hipotética en memoria; rechazos por falta de licencia/revisor/versiones, referencias/rutas/hashes/tamaños, y cuarentena ante permisos o revisión no demostrados. Cambiar bytes, hash o contexto de objetivos invalida la evidencia anterior. No se guarda ningún registro simulado de aprobaciones como real.

`python contenido_b09/validate_manifest.py contenido_b09/piloto` debe devolver salida **2**, `quarantined`: el piloto propio sigue siendo borrador sin derechos ni revisión competente resueltos. Eso es PASS del caso negativo esperado, no PASS editorial. No se prueba importación, persistencia, motor, curso, dispositivos ni gates G7/G8 completos en B09.

## Comprobaciones B10 · 03/12/2026

[Matriz, entorno, resultados y límites](B10_EVENTOS_MIGRACIONES.md); [evidencia de ejecución](../prototipo_b07n/evidencias/b10/COMPROBACIONES_B10.json). Comando existente Gradle desde `prototipo_b07n`: `.\gradlew.bat :desktop:test :androidApp:assembleDebug --offline --console=plain`. Se usaron JBR21 y la caché local previamente instalada, sin nuevas dependencias. El filtro `:desktop:test --tests eu.euskera.prototype.ProgressTests` permite seleccionar la batería nueva. Variables del proceso y rutas efectivamente utilizadas en el informe enlazado.

### Persistencia e idempotencia

PASS JVM Windows: reapertura, originales Unicode exactos, accepted/rejected/needs_review, repaso vinculado, copia SQLite consistente con WAL y recuperación aislada. Reintento idéntico y claves JSON reordenadas no duplican; UUID/cuerpo diferente falla sin modificar eventos/proyección. Triggers impiden editar/borrar el nuevo log. Un fallo SQL al guardar la proyección revierte también el nuevo evento.

### Replay

PASS JVM Windows: ocho órdenes de llegada con empates, eventos duplicados, entidades repetidas y versiones/tipos desconocidos producen el mismo estado. Vínculo a intento llegado después resuelto; referencia ausente conserva incidencia. Caché corrupta/ausente reconstruida desde eventos. Sin reloj, red, catálogo o algoritmo FSRS durante replay.

### Migraciones y rollback

PASS JVM Windows: fixture de DDL v1 congelado desde `47a3578`, con original descompuesto, feedback, historial, tombstone y metadatos de medio. Copia previa v1 comparada con el original; datos conservados en v2. Fallo antes del DDL v2, tras el DDL y tras escribir la versión: mismo esquema/datos/user_version previos; reintento posterior exitoso. BD futura rechazada sin modificación. El caso v0 heredado pasa en la regresión; su nombre histórico N02 no implica que la BD actual siga en v1.

### Intentos incompletos y autoridad

PASS JVM Windows: respuesta vacía, fecha de ocurrencia null, payload de tipos erróneos, duración negativa, resultado desconocido y evento futuro preservados sin inventar campos. Sobre inválido rechazado sin acuse/commit. IA/ASR no se convierten en accepted/rejected por sí solos. Las referencias de evaluación positivas son fixtures declarativos, no revisiones lingüísticas reales.

### Límites de estas comprobaciones

17/17 pruebas JVM (9 B10 + 8 regresión) y compilación Android PASS. Ejecución B10 en Moto/emulador, migración de datos personales, instalación del nuevo build, desconexión física, volumen y G7/G8 completos NOT_RUN. La regresión automatizada no reemplaza resultados físicos históricos B07.N. Se preservan sus JSON originales; la nueva evidencia se guarda separada. No se ejecutó lint ni se resolvió el FAIL de exportación Android API23–25 (B16/B25).

## Comprobaciones B11 · 03/12/2026

### Evaluación y conservación

**PASS 28/28 B11 JVM Windows**, fixtures propios con evidencia hipotética solo en memoria: respuestas/variantes declaradas, huecos/órdenes completos, restricciones, Unicode, diacríticos, mayúsculas ASCII/puntuación/espacios según regla, negativos cercanos, datos/evidencia ausentes o caducados y tres resultados. Repetición 50 veces y locale turco sin cambios; conservación de original descompuesto, regla/versión y traza en SQLite B10, reapertura/duplicados/replay sin reevaluación. [Matriz y límites](B11_EVALUACION_DETERMINISTA.md), [JSON de ejecución](../prototipo_b07n/evidencias/b11/COMPROBACIONES_B11.json).

### Regresión y piloto

**PASS 45/45 JVM total** (28 B11 + 9 B10 + 8 regresión). Desde `prototipo_b07n`, con el entorno JBR21/caché indicado en el informe B11: `.\gradlew.bat :desktop:test :androidApp:assembleDebug --init-script evidencias/b11/regresion.init.gradle --offline --console=plain`. El init script conserva los JSON históricos B07.N y dirige nuevas salidas a `build/evidencias-b11-regresion`. Filtro ejecutado también: `:desktop:test --tests eu.euskera.prototype.EvaluationTests`. **PASS 28/28 Python B09** (`python -m unittest discover -s contenido_b09 -v`); CLI del piloto conserva `quarantined`, salida 2 esperada. No se convierte evidencia de test en aprobación real.

### Compilación y ejecución por plataforma

Compilación JVM Windows y Android debug **PASS**; ejecución JVM Windows **PASS**. Ejecución B11 Android/Moto/emulador **NOT_RUN**, sin extrapolar paridad de tablas NFC, instalación limpia o desconexión física. UI/accesibilidad educativas, G7/G8 completos y evaluación pedagógica sin acreditar. Sin importador/cuerpos B09 ejecutables ni revisión real: integración de contenido bloqueada, no simulada. No se ejecutó lint ni se resuelve su FAIL histórico API23–25. Entorno, comandos, incidencia del daemon y corrección del init script registrados en el informe.

## Comprobación posterior B11

Comprobación del 03/12/2026, con la implementación ya presente en `e57998b`: `.\evidencias\b11\verificar-jvm.ps1` desde `prototipo_b07n` recompila dominio/puente y dependencias B10 desde fuentes actuales, sin clases precompiladas de aplicación, usando exclusivamente JAR locales existentes. **PASS 39/39 JVM** (28 B11, 9 B10 y 2 AudioSignal); **PASS 28/28 Python B09**, piloto `quarantined` y salida 2. El script no ejecuta CoreTests ni compila/empaqueta Compose/Android. Gradle completo falló antes de sus tareas por conexión al daemon, también con `--no-daemon`: nueva compilación de aplicaciones BLOCKED, ejecución Android NOT_RUN. Se conserva el PASS histórico 45/45 y compilación Android sin atribuirlos a este script. [Comandos, incidencia del fixture y límites](B11_EVALUACION_DETERMINISTA.md#comprobación-posterior-del-encargo--03122026), [evidencia independiente](../prototipo_b07n/evidencias/b11/REVALIDACION_B11.json).

## Diseño reproducible general
Guardar test_id, fecha, corpus/version/hash, consentimiento/licencia, split, modelo/revisión/hash, cuantización, runtime/commit, configuración, seed, prompt, hardware, micrófono, sample rate y normalización. No es necesario almacenar identidad de hablantes.

Separar desarrollo, calibración y test por **hablante y texto** cuando corresponda. Ningún ejemplo final se usa para escoger prompts/umbrales. Repetir con igual corpus sobre todos los candidatos; agregar resultados por subgrupo y fallos críticos, sin ocultarlos en promedio. Cuantizar o cambiar frontend exige volver a comparar con baseline. Publicar solo datos autorizados y resultados suficientemente anonimizados.

## G0: corpus y licencias
Antes de pruebas: conjunto inicial propio/autorizado. Para ASR proponemos piloto 12 hablantes competentes y 12 aprendices, 10 intervenciones por persona (240 audios), con lectura y conversación breve, entorno silencioso y ruido moderado. Es un **diseño mínimo de cribado**, no suficiente para certificar robustez pública. Si solo se dispone del autor y audios abiertos, informar estudio de caso y no estimar rendimiento poblacional.

Transcribir literalmente mediante dos revisores cuando sea posible; conservar desacuerdos y decisiones. Incluir errores reales L2 y pares controlados donde un error de caso, auxiliar o sibilante cambie la frase. No normalizar fuera precisamente los errores que se quieren detectar. Derechos de voluntarios y contenidos confirmados antes de reutilizar.

## G1: ASR
Comparar small-eu, large-v3-eu, Conformer y control pertinente:
- WER=(sustituciones+omisiones+inserciones)/palabras de referencia; CER análogo.
- Versión estricta y normalizada; declarar puntuación, mayúsculas y segmentación.
- Resultados por L1/nivel, ruido, habla leída/espontánea y variedad; intervalos por bootstrap de hablantes cuando el tamaño lo permita.
- RTF, latencia, texto alucinando sobre silencio, idioma equivocado y «errores del alumno corregidos por ASR».
- Evaluación de sentido: ¿el mensaje esencial quedó preservado?

Gate de cribado propuesto: WER L2 ≤20% en condiciones objetivo y ≥90% de mensajes preservados; cero episodios sistemáticos de transcripción inventada sobre silencio en batería crítica. Estas metas no son prueba de pronunciación. Si falla solo un subgrupo, limitar explícitamente uso; no ocultarlo. Si WER pasa pero normaliza errores de aprendizaje, ASR sirve para conversación y no para corrección automática sin confirmación.

## G2: tutor y corrección escrita
Banco reservado de 200 casos: 40 preguntas de gramática, 40 casos/auxiliares, 30 traducciones con alternativas, 30 correcciones de textos A1–B2, 20 preguntas sin evidencia y 40 pruebas adversarias/de registro/explicación española. Revisores competentes preparan referencia y criterios; no usar otro LLM como único juez.

Medir precisión de correcciones, recall de errores relevantes, falsas correcciones de frases correctas, reglas inventadas, respaldo real de citas, abstención y adecuación al nivel. Propuesta de gate: precisión ≥95%, recall ≥70% para categorías soportadas, ≥95% de citas que respaldan lo dicho y cero reglas gravemente inventadas en batería crítica; preguntas sin evidencia deben activar abstención en ≥90%. Reportar recuentos e incertidumbre: 200 ejemplos no garantizan seguridad universal.

Una respuesta elegante con cita irrelevante falla. Un corrector que acusa como error un orden válido falla aunque la frase propuesta sea correcta. Probar castellano explicativo separadamente: un resultado bueno en eu no valida esa función.

## G3: recuperación
100 consultas eu/es sobre contenido autorizado, con fragmentos relevantes anotados. Comparar FTS/metadatos, FTS+lemas y BGE-M3 si se incorpora. Meta de propuesta: Recall@5 ≥90% en ambos idiomas; añadir embeddings solo si mejora recuperación y no perjudica fuentes normativas. Medir errores en consultas de formas flexionadas. No indexar preguntas del test de tutor reservado.

## G4: TTS
100 frases revisadas: frecuentes de nivel, números/fechas, nombres, secuencias flexionadas y contrastes s/z/x, ts/tz/tx, r/rr. Mismas frases, volumen comparable y orden ciego para Maider/Antton/Piper; humano como ancla si hay derechos.

Al menos tres evaluadores competentes de más de una variedad, sin presentar una variedad como única legítima. Transcripción de lo oído, naturalidad 1–5, claridad, contraste y fallos de normalización. Meta de cribado: ≥95% de palabras comprendidas, mediana de claridad ≥4/5 y cero sustituciones sistemáticas de contraste crítico. Conservar todo fallo; «cero observado» no significa tasa real cero. Medir RTF y arranque; gate rendimiento local RTF<1 para frases representativas.

Si no hay evaluadores, el gate queda abierto: no afirmar voz educativa validada. Usar grabaciones humanas revisadas mientras tanto.

## G5: conversación y rendimiento integrado
30 sesiones de 10 turnos, contextos variados y niveles, incluidas preguntas nuevas, interrupción, silencio prolongado, ruido, corrección diferida y reconexión. Diez sesiones largas de 20 minutos para memoria/temperatura. Diferenciar arranque frío de modelos calientes.

Metas iniciales: fin de voz del usuario→primer audio p50≤3 s y p95≤5 s en turnos cortos con modelos calientes; cancelación audible ≤500 ms. Registrar VAD, ASR, primer token, síntesis y red por separado. Sin OOM, sin colas viejas, contexto coherente y sin cambio arbitrario a castellano. Evaluadores puntúan coherencia, naturalidad, nivel y utilidad de corrección: mediana ≥4/5 como cribado propuesto.

Medir RAM/VRAM pico, GPU offload, uso CPU, contexto 2k/4k y generación sostenida. No comparar solo latencia aislada ASR con UX completa. Si los modelos caben separados pero no juntos, el gate integrado falla hasta probar estrategia alternativa.

## G6: pronunciación experimental

**Resultado B30 — 07/12/2026:** [NO-GO documentado](B30_CAPT_EU.md), sin prueba acústica local (**NOT_RUN**) ni contraste aprobado. El reanálisis aritmético de tablas publicadas no es ejecución de G6; sus intervalos exploratorios por tokens no reemplazan intervalos por hablante ni falsos rechazos por variedad. Se conserva el protocolo/umbrales originales siguientes; las propuestas adicionales de seguridad del informe B30 no se declaran requisitos ya superados ni modifican este gate.

No desbloquear con G1. Preparar palabras/frases con contrastes y anotaciones de error por fonema; más de una referencia válida. Separar hablantes de calibración/test y variedades; los mínimos pares artificiales no reemplazan errores reales de aprendices.

Dos evaluadores anotan de forma ciega, tercero resuelve desacuerdos. Reportar acuerdo; si no es suficiente, redefinir rúbrica. Cribado propuesto: acuerdo κ≥0,7; precisión de diagnóstico ≥90% y sensibilidad ≥80% por contraste soportado, con intervalos y falsos rechazos de variantes legítimas. Se necesitan suficientes positivos/negativos por contraste para estimarlos; 30 casos por clase/contraste es solo piloto inicial, no validación pública definitiva.

Si no se alcanza el gate, no publicar score o consejos fonéticos individuales generados. Mantener grabación, referencia y ayuda revisada. Pitch, duración y similitud se muestran solo como descriptores si aportan utilidad verificada.

## G7: núcleo, datos y sincronización
- Ejercicios: variantes válidas, incorrectas cercanas, Unicode, espacios/puntuación y orden informativo. No testear solo el mismo ejemplo del código.
- FSRS: vectores de referencia del algoritmo, límites, olvido, cambios de zona/DST y replay determinista.
- Dominio: ayudas, intento pendiente, evidencia antigua y dos dispositivos concurrentes no producen desbloqueo indebido.
- Migración: abrir/exportar versiones anteriores, preservar intentos, restaurar tras fallo.
- Sync: entrega duplicada/desordenada, desconexión a mitad, relojes distintos, borrado y copia antigua. Importar dos veces no duplica.
- Seguridad: zip slip, archivo enorme, token inválido/revocado, documento con instrucciones y modelo fuera de lista.
- Offline: estudiar y grabar con red bloqueada y PC apagado; se pierde solo la capacidad IA.

Gate: cero pérdida/duplicación en batería y cero autorización indebida; comparación de hashes y recuentos de eventos antes/después.

## G8: Windows y Moto reales
Instalación limpia sin administración innecesaria; permisos micro, dispositivos audio, suspensión, red intermitente, pantalla/rotación, lector de pantalla y texto ampliado. Moto: registrar variante RAM, Android, espacio, batería y temperatura; 20 minutos de uso sostenido, sin cierres ni throttling que vuelva inusable la tarea.

Meta UI propuesta NF04. La velocidad NPU no se presume; si se ensaya 2B local, comparar con PC y modo sin IA en mismas tareas eu.

## Eficacia pedagógica y liberación
Piloto de cuatro semanas con tareas nuevas de retención/transferencia y comparación con rendimiento inicial. No afirmar causalidad a partir de una persona sin control; documentar caso y límites. Antes de publicar: más usuarios, más voces, evaluación externa y derechos cerrados.

El registro de cada gate contiene PASS/FAIL/BLOCKED/NOT_RUN, métricas, ejemplos de fallo, versión y decisión. La entrega inicial del estudio dejó gates NOT_RUN. Tras B07.N hay PASS/FAIL parciales por plataforma/versión, consolidados en B08.N; no equivalen a cerrar G7/G8 completos. Licencia/datos específicos pueden quedar BLOCKED. No convertir documentación en un PASS ni un resultado ya probado en pendiente.


## Comprobaciones B12 — 04/12/2026

[Comandos, casos, resultados y límites](B12_LECCION_A1.md), [JSON observado](../prototipo_b07n/evidencias/b12/COMPROBACIONES_B12.json). `ContentTests` usa 21 escenarios compartidos con instrumentación Android: admisión hipotética/cuarentena/rechazo, esquema/JSON/versiones/rutas/inventario/límites/hashes/referencias, cuerpos/rúbricas/contexto, autoridad/fingerprint/retirada, inmutabilidad, evaluación, recorrido con segundo intento/checkpoints, reapertura, caché y copia SQLite. Incluye subconjuntos técnicos de Unicode B11 y rollback del DDL v1 congelado B10. Regresión JVM completa de las fuentes actuales. Fixtures positivos no acreditan derechos, revisores o frases reales.

El runner estándar Gradle Test Executor encuentra bloqueo de loopback en este entorno. Se proporciona `evidencias/b12/restricted.init.gradle` para ejecutar **las mismas clases JUnit** mediante JavaExec directo, sin nuevo framework y sin sobrescribir evidencia histórica. No se presenta `:desktop:test` como PASS si no pudo ejecutar su worker. Android: distinguir fuentes compiladas/APK de aplicación/APK de pruebas de ejecución en emulador/Moto; ADB no pudo arrancar servidor, ejecución NOT_RUN. UI educativa manual, accesibilidad, enlaces/junctions reales, desconexión/corte físico, eficacia pedagógica y gates completos sin acreditar. Python B09 y ambos pilotos se vuelven a verificar; cuarentena y salida 2 son el resultado correcto de los casos negativos.


## Comprobaciones B13 — 04/12/2026

[Informe y comandos](B13_AUDIO.md), [evidencia](../prototipo_b07n/evidencias/b13/COMPROBACIONES_B13.json), [matriz física](../prototipo_b07n/evidencias/b13/MATRIZ_MANUAL.md). PASS JVM 93/93 (66 regresión + 27 nuevos); endpoints sintéticos Java Sound, estados, pausa/reanudación/parada, velocidades seleccionadas/rechazadas, cancelación, permiso simulado, señal/silencio, errores, callbacks obsoletos, temporales, respaldos y admisión de medios. APK aplicación y Kotlin de instrumentación PASS. Android unit task NO-SOURCE: NOT_RUN. Ensamblado de instrumentación y ejecución conectada BLOCKED por conexión del worker a localhost; ADB no inicia su servidor. Ningún test Android ni dispositivo físico se considera ejecutado por compilar.

Todos los escenarios físicos de auriculares/Moto son NOT_RUN. Android pide pitch=1, sin aceptación acústica; Windows solo 1×, criterio completo de velocidades FAIL por no implementación. Se conservan evidencia y fixtures históricos, sin cerrar B08.N/B25 ni aprobar el piloto. Modo instrumentado `b13` es exclusivamente sintético; no concede permiso del SO ni activa un micrófono real. No lanzar el modo histórico nativo de emulador como supuesto test sintético en el Moto.


## Cierre técnico B13 - 04/12/2026

PASS 100/100 métodos JVM por `./evidencias/b13/run-checks.ps1 -Tasks ':desktop:b13RestrictedTests'`: regresión anterior y fixtures analíticos propios de duración/tono WSOLA, mezcla armónica, cambios temporales/silencio, límites/formato y PCM real entregado a endpoints Java Sound sintéticos. Tono: error relativo ≤1 %, medición independiente por cruces por cero y DFT; duración: redondeo máximo 0,5 muestra, misma tasa 16 kHz. No es escucha ni validación fonética. El task estándar `:desktop:test` se intentó primero y sigue BLOCKED por loopback.

Compilación Kotlin y APK principal Android PASS; Kotlin de instrumentación verificado UP-TO-DATE. Unitarios NO-SOURCE (NOT_RUN); APK de instrumentación/runner BLOCKED por worker `Permission denied: getsockopt` y ADB no inicia servidor. Cero pruebas Android ejecutadas. Python 28/28 y cuarentena B09/B12 (salida 2) PASS. [Comandos, salidas exactas y estados separados](../prototipo_b07n/evidencias/b13/cierre/RESULTADOS.md); evidencia anterior sin sobrescribir. Completar la [matriz de 19 escenarios y tres rutas](../prototipo_b07n/evidencias/b13/MATRIZ_MANUAL.md) antes de cerrar aceptación física, sin inferir PASS por botones ni compilación.

## B17 — 05/12/2026

`AdaptivePlanTests` añade fixtures propios de prerrequisitos, ayudas/desconocidos, pendientes, umbral y separación de ocasiones, primer intento, transferencia/novedad/contexto, decadencia/futuro, conflictos/deduplicación/orden, foco y FSRS independiente. Integración real con admisión/contexto/traza B10/B11/B12, rúbrica humana, backup B16 y reapertura. El smoke Windows conserva todas sus aserciones/fallo controlado y añade cambio efectivo de actividad recomendada tras evidencia válida y continuación tras pendiente. No se rebajan tests anteriores. [Comandos, resultados e incidencias](../prototipo_b07n/evidencias/b17/RESULTADOS.md). Android compilado no equivale a ejecución Android/SAF/Moto; piloto A1 en cuarentena y 57 pruebas físicas B13 NOT_RUN.

## B18 — 05/12/2026

AssessmentTests cubre admisión reservada, integridad/autoridad, mezcla, separación bidireccional, versiones/renombrado, exposición conocida, cobertura desigual, abiertos pendientes, antigüedad/ayudas, ausencia de banco, B17, restauración B16 e inyección de claves/campos prohibidos. WindowsUiSmoke conserva las aserciones/fallo controlado y añade sesión reservada, cobertura por destreza, reapertura offline y ausencia de banco sin bloquear práctica. Fixtures sintéticos sin aprobaciones reales. [Comandos, resultados y bloqueos](../prototipo_b07n/evidencias/b18/RESULTADOS.md).

## B19 — panel y medición verificable (05/12/2026)

`ProgressDashboardTests` añade relojes controlados y fixtures para actividad/inactividad, pausa/fondo/cierre/suspensión, saltos UTC, batching, pérdida abrupta/fallo IO, unión/duplicados/conflictos, fechas/DST/periodo, historia sin señales, poco dato, recuerdo FSRS vs dominio, ayudas/pendientes/repetición/transferencia, corrección retirada y B17, rollback, copias anteriores/doble restore/reapertura y no fuga B18. WindowsUiSmoke conserva todas las aserciones anteriores y el fallo controlado, añade Progreso vacío/con datos/tiempo real/resumen reservado, práctica y reapertura/restauración. [Comandos/resultados y pendientes B19](../prototipo_b07n/evidencias/b19/RESULTADOS.md). Android compilado no acredita ejecución en emulador/Moto; 57 físicos B13 NOT_RUN.

## B28 · empaquetado y ensayo local (07/12/2026)

[Comandos, firmas, ámbitos y resultados](../prototipo_b07n/evidencias/b28/RESULTADOS.md): 256/256 JVM personal PASS, compilación y lint público PASS; 212 archivos MSI y135 entradas APK, 10 streams ejecutables/gráficos y12 streams crudos revisados. Controles negativos sobre copias de paquetes reales rechazan assets privados/desconocidos, texto privado compilado, archivo Windows ajeno, acción MSI y layout de test. Instalación baseline limpia por usuario y actualización0.2.8→0.28.1 con perfil aislado; ejecutable instalado sin Gradle y reapertura con red restringida. APK: compilación/inspección y ejecución en emulador API36 se distinguen de Moto NOT_RUN; versión28→281 y build reducido final conservan registro sintético exacto sin desinstalar. No se presentan estos ensayos como G7/G8, lectores, audio físico B13, LAN B26 ni aceptación B27 completos. Workflows de GitHub intactos.

## B32 — comprobación acotada de dos paquetes personales (07/12/2026)

Desde `prototipo_b07n`: `./evidencias/b32/run-checks.ps1 -Block Logic` (BusA2, B20, B24 y consulta B22), `-Block Windows` (main normal en tres JVMs/perfil temporal), `-Block Android` y `-Block Public`. Comprueba fallos independientes de manifiesto/artefactos/dossier/concesión, respuestas positivas/negativas/desconocidas, progreso de ambas unidades y exclusión de admisión estricta/reservada/pública. No atribuir a compilación un recorrido Android. [Resultados realmente ejecutados](../prototipo_b07n/evidencias/b32/RESULTADOS.md).
