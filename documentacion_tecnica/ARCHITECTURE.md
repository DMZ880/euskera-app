# Arquitectura propuesta

## B26 — motor local compartido, sin transporte LAN (06/12/2026)

`EventSync`/`SyncJournal` amplían Store con diario, reloj lógico, identidad de instalación y cursores persistidos; append educativo y edición de vocabulario registran su operación en la misma transacción. Receptor valida lotes limitados, conserva IDs y solo emite acuse después de COMMIT. Proyecciones de lección/FSRS se reconstruyen del log unido; ediciones se desempatan por Lamport/dispositivo/secuencia. Tombstone terminal portable impide resurrección de tarjetas. SQLite 4; B16 mantiene ZIP2/snapshot lógico3 como copia manual, sin metadatos de pareja. [Contrato detallado](B26_SYNC_EVENTOS.md).

No se añade red al arranque ni a estudiar. `LanSync.enabled=false` y conexión rechazada: TLS/pinning/pairing y Android Keystore no implementados/verificados. B21 sigue en loopback sin cambios. Harness de dos perfiles Windows es prueba del motor compartido, sin declarar PC↔Moto ni cerrar G7/G8/57 físicos B13. [Evidencia B26](../prototipo_b07n/evidencias/b26/RESULTADOS.md).

## B21 — gateway opcional localhost (05/12/2026)

Proceso Windows separado `prototipo_b07n/gateway_b21`, Python 3.14.3/biblioteca estándar existente, sin dependencias nuevas. HTTP v1 acotado y `SimulatedService` (temporizador/metadatos, sin inferencia). `Authority` controla código efímero, confirmación local, hashes de credenciales, rotación/revocación; `SecureFile` aplica DPAPI de usuario, reemplazo atómico y exclusión de instancia. `serve.py` requiere consola local, sin administración HTTP; `client.py` es referencia Windows con credencial DPAPI. No accede a catálogo/Store, banco, respuestas ni rutas arbitrarias.

`Gateway` solo acepta bind `127.0.0.1`; LAN no tiene opción habilitable. [Contrato implementado](../prototipo_b07n/gateway_b21/README.md), sin habilitar tutor/voz/sync ni B08.IA. El arranque Kotlin no inicia ni consulta el gateway y muestra qué sigue disponible offline. Smoke y unidad personal B20 preservan lecciones/vocabulario/repaso/reapertura sin servicio. [Evidencia por bloques](../prototipo_b07n/evidencias/b21/RESULTADOS.md). Android/Keystore y canal TLS con identidad/pinning quedan sin implementar/validar.

## Práctica personal B20 en Windows — 05/12/2026

El `main` normal entrega a `runDesktop` un `ContentRepository` instalado idempotentemente por `PersonalPracticeCatalog`. Los originales y el dossier residen en recursos desktop, con hashes de manifiesto/dossier fijados en código. Se reutiliza importación por directorio, controles B12, almacenamiento B10 y recorrido existente. La autoridad de práctica personal es explícita, sin revisores simulados; el banco de evaluación conserva su autoridad vacía/contrato estricto. Android no incorpora esta unidad ni habilita el perfil por defecto.

`PersonalPracticeGrant` y `SourcePracticeEvidence` son distintos de `DefinitionReview`/`EvaluationEvidence`. La comparación reutiliza las reglas B11 mediante un punto de entrada separado; no altera los resultados/trazas profesionales previos. La traza personal guarda fuentes y hash de dossier, `evidence=null`; los verificadores estrictos B17/B19 no la confunden con evidencia competente. `LessonPanel` presenta estado, explicación y fuentes seleccionables; no rediseña el recorrido. SQLite 3/ZIP B16 v2 sin cambio, historial y continuidad reconstruibles. [Contenido y resultados](../contenido_personal_b20/README.md).

## Respaldo B16 — 05/12/2026

`ProductBackup` serializa un snapshot lógico personal ZIP v2 bajo el bloqueo/transacción Store. `Backup.preview` es el lector público versionado v1/v2 con límites/allowlist/manifiesto/hash/referencias; `Backup.restore` aplica datos al Store abierto en una sola transacción, sin sustituir SQLite. Preflight de solo lectura y comprobación repetida al confirmar. Nuevos medios con staging/renombrado y journal local de recuperación ligado a la confirmación SQLite; archivos existentes no se reemplazan. `Store` recoge restos pendientes al abrir. FilePort Windows/SAF Android reutilizan selección explícita; UI refresca sus paneles tras éxito. Sin sincronización ni red. [Contrato, aislamiento, límites y evidencia](B16_EXPORTACION_IMPORTACION.md). Prevalece sobre las restricciones históricas de formato portátil de B10/B14/B15.

## Subconjunto B15 vigente (04/12/2026)

`Fsrs5` porta el scheduler oficial de largo plazo FSRS 5.0/ts-fsrs 4.1.0 (MIT) como cálculo puro. `CardReviewReplay` proyecta reviews/políticas del log B10; `CardReviewService` selecciona tarjetas B14 y usa `ProgressRepository` sin acoplar cálculo a SQLite. `ReviewPanel`, integrado en la pantalla existente, permite revelar, valorar, ver fecha próxima, limitar sesión, pausar y aplazar. SQLite 3 y contratos B10 sin DDL nuevo; configuración completa en cada revisión. [Contrato, versión y resultados](B15_REPASO_FSRS.md). Esto amplía B14 y prevalece sobre sus límites históricos de ausencia de scheduler; no incorpora adaptación B17, IA, red o dominio lingüístico.

## Subconjunto B14

`ContentRepository.vocabulary` vuelve a verificar admisión y expone acepciones declaradas en el cuerpo de unidad; `VocabularyService` valida la selección frente al origen actual; `SqliteVocabularyRepository` guarda tarjetas locales en SQLite v3; `LessonPanel` presenta selección, edición y recuperación manual. El almacenamiento no depende de Compose ni de red. Sin scheduler ni métricas. [Contrato y evidencia](B14_VOCABULARIO.md).
**Decisión: escenario C en el alcance reducido B08.N.** El diseño general conserva componentes futuros; B07.N y el subconjunto B10 indicado abajo sí tienen código. Fuentes iniciales: [S33–S44](../SOURCES.md).

## Persistencia educativa B10 implementada

`ProgressRepository` recibe eventos del dominio; `SqliteProgressRepository` usa el `Store` SQLite existente y no depende de Compose, servicios IA ni red. `LearningReplay` es una función pura de eventos: no consulta hora actual, contenido disponible ni inferencia. Las referencias de ejercicios/tarjetas son históricas, no una importación de contenido ni aprobación del piloto B09. [Contrato, esquema e incidencias](DATA_MODEL.md#subconjunto-persistido-b10--esquema-sqlite-2).

Append, verificación de duplicados y escritura de proyección se confirman juntos mediante `BEGIN IMMEDIATE`, con WAL y `synchronous=FULL`. Triggers impiden actualizar/borrar filas del nuevo log desde las operaciones SQL normales. La proyección se compara con el replay al leer; `rebuild()` permite reparar una caché ausente o modificada. El replay completo en cada escritura es deliberadamente sencillo y tiene coste lineal en el historial; aún no hay compactación, snapshots incrementales ni mediciones de volumen de producto. Las operaciones del adaptador comparten el bloqueo de transacciones de `Store`; no deben anidarse dentro de otra transacción del llamante.

Las tablas técnicas v1 y la UI B07.N se conservan separadas de este puerto. No hay pantalla que registre intentos educativos ni tarjeta de producto en B10. Migración aditiva a v2 con copia previa y rollback de todos los pasos pendientes. Copia SQLite completa disponible; ZIP v1 bloqueado si omitiría eventos B10. Ningún transporte, servidor, importador de paquetes, scheduler FSRS o tutor se añade. El funcionamiento local no necesita conexión; la prueba con desconexión física y la ejecución del nuevo repositorio en Moto siguen pendientes.

## Evaluación determinista B11 implementada

`evaluation/DeterministicEvaluator.kt` es dominio puro compartido JVM/Android, con definición tipada, respuesta original y evidencia confiable separada. No depende de Compose, Store, red, reloj o inferencia. Solo compara respuestas declaradas y restricciones ejecutables conocidas; preserva incertidumbre con `needs_review`. `EvaluationAttemptPayload.kt` conecta su resultado/traza con el evento B10 v1 sin cambiar almacenamiento ni replay. [Contrato y reglas 1.0.0, pruebas y límites](B11_EVALUACION_DETERMINISTA.md).

Faltan importador/ContentRepository Kotlin, cuerpos B09 ejecutables completos y revisión/admisión real del piloto: no se simulan. Se prueba el núcleo con fixtures propios y evidencia hipotética en memoria, sin catálogo ni lección. 28 pruebas B11 y regresión JVM Windows PASS; Android compilado, ejecución NOT_RUN. Esta frontera mantiene separados el gate editorial y el mecanismo de comparación; un paquete no puede aprobarse mediante declaraciones que el futuro adaptador copie como confiables.

## A. Todo local por dispositivo
```mermaid
flowchart TD
 D["Dispositivo"] --> U["Interfaz y motor educativo"]
 U --> B["SQLite y contenido"]
 U --> I["Inferencia local"]
 I --> M["ASR, LLM y TTS"]
 B --> E["Exportación"]
```
Flujo: entrada y ejercicio→dominio→persistencia; audio→ASR→texto→LLM→TTS, todo en ese equipo. Ventajas: privacidad e independencia; escalado por hardware del usuario. Inconvenientes: modelos duplicados, calor y almacenamiento; la calidad móvil no está probada. Seguridad: permisos locales, cifrado del dispositivo y paquetes verificados. Coste contratado 0 €, integración alta.

## B. PC como servidor personal
```mermaid
flowchart TD
 A["Aplicación Android"] --> G["Canal autenticado y cifrado"]
 G --> S["Servicio personal PC"]
 S --> Q["Cola y control de sesión"]
 Q --> V["ASR, LLM y TTS"]
 S --> C["Fuentes autorizadas"]
```
Flujo: solicitud con session_id→cola→inferencia→fragmentos/respuesta. Ventaja: GPU disponible y móvil ligero. Desventajas: PC encendido, suspensión, red y emparejamiento. Diseñar una sesión de inferencia intensiva por usuario. El PC no es servidor público. Escalabilidad limitada a su capacidad; costes de energía y mantenimiento propios. Dificultad alta por audio/red.

## C. Núcleo offline y PC opcional
```mermaid
flowchart TD
 UI["UI Windows o Android"] --> ED["Dominio educativo local"]
 ED --> DB["SQLite y paquetes"]
 ED --> RP["Plan y repaso"]
 UI --> GW["Adaptador IA"]
 GW --> PC["Servicio personal PC"]
 DB <--> SY["Eventos de sincronización"]
 SY <--> OT["Otro dispositivo emparejado"]
```
El estudio y sus eventos no esperan a la red. IA es una capacidad disponible/ausente. Sin PC: explicación revisada, ejercicios, lectura, audios descargados, grabación y repaso funcionan. No hay conversación generativa remota ni TTS dinámico garantizado. Al reconectar se sincronizan eventos, no archivos SQLite. UX más robusta, a cambio de manejar estados y conflictos. Coste contratado 0 €, dificultad media-alta.

## D. Distribución pública con recursos propios
```mermaid
flowchart TD
 PK["Paquetes autorizados"] --> CL["Cliente de cada usuario"]
 CL --> DL["Datos locales del usuario"]
 CL --> BE["Backend propio elegido"]
 BE --> HW["Hardware del usuario"]
 MF["Manifiestos y versiones"] --> PK
 MF --> BE
```
el autor distribuye artefactos, no capacidad de GPU compartida. Cada usuario elige instalar modelos/licencias y asume recursos. Evita coste variable por llamada para el autor, pero soporte, actualizaciones y publicación requieren trabajo. Privacidad depende del backend elegido: mostrar destino y no cambiarlo silenciosamente. No ofrecer servicio central gratuito ilimitado.

## Componentes y responsabilidades
| Módulo lógico | Responsabilidad | No debe hacer |
|---|---|---|
| Domain | Validación de intentos, requisitos y planificación | Llamar a LLM para operaciones deterministas. |
| Content | Paquetes, versiones, fuentes, licencias y revisión | Dar por autorizado un PDF importado. |
| Progress | Eventos, proyecciones y exportación | Sobrescribir historial por resultado IA dudoso. |
| Scheduler | Calendario FSRS, límites y aplazamientos | Declarar nivel MCER. |
| Audio adapters | Capturar/reproducir/cancelar por SO | Guardar audio sin acción explícita. |
| AI gateway | Contratos, timeouts, disponibilidad y cancelación | Ejecutar instrucciones de documentos. |
| Personal service | Orquestar modelos y acceso autorizado | Abrir puerto público sin control. |
| Sync | Intercambio incremental e idempotente | Copiar una BD viva mediante carpeta sincronizada. |
| Evaluation | Tareas reservadas, rúbricas y evidencia | Certificar oficialmente. |

## Contratos de comunicación propuestos
HTTP local para salud/metadatos y trabajos; WebSocket o SSE para eventos de respuesta. Versión API v1, UUID por petición y sesión; request_id idempotente, límites de tamaño y duración, cancelación explícita. Errores estables: unavailable, unauthorized, resource_missing, input_invalid, timeout, cancelled, needs_review.

- Recognize: audio PCM mono 16 kHz para ASR, idioma eu, contexto opcional limitado; respuesta texto, segmentos y avisos. Nunca fabricar confianza calibrada si el motor no la ofrece.
- Tutor: nivel, pregunta, IDs de fuentes permitidas; devuelve respuesta, source_spans y estado supported/uncertain/abstain. No accede libremente a archivos.
- Speak: texto eu confirmado, voice_id, velocidad admitida y request_id; audio y metadatos humano/sintético.
- Conversation: mensajes con turn_id, corrección configurada y contexto acotado; eventos started/text/audio/completed/cancelled/error. Cliente descarta audio con generación de turno caducada.
- Sync: lista de eventos, identificador de dispositivo, cursor por dispositivo y tombstones. Confirmar lotes solo tras transacción local.

## Almacenamiento y despliegue
SQLite para progreso/metadatos; medios como blobs por hash fuera de BD; índices RAG reconstruibles. Paquetes de contenido inmutables con manifest y licencia. Capa SQL adaptable: comprobar Room estable KMP o adaptador JDBC/Android antes de fijar. No incorporar versión alpha solo por aparecer en documentación.

Backend separado inicialmente para cambiar runtimes sin rehacer UI. No depender de Docker/WSL para uso personal; si Conformer solo resulta cómodo en Linux, tratarlo como coste adicional y compararlo con la alternativa Windows. El servidor escucha loopback por defecto; LAN solo tras emparejar. Acceso remoto es extensión posterior.

## Conflictos
Eventos de intentos y revisiones se conservan; duplicados por UUID se ignoran. Para programación de repaso usar historial ordenado por marca temporal lógica y desempate device_id, reconstruir determinísticamente y señalar revisiones concurrentes; no sumar sin más dos estados FSRS. Ajustes: latest logical version con historial. Borrado: tombstones persistentes hasta confirmación de todos los dispositivos, evitando resurrección por una copia antigua. Exportaciones requieren advertencia ante restauración de borrados.


## Integración B12 — 04/12/2026

`content/ContentRepository` es un puerto independiente de UI/inferencia; adaptador de directorio local con autoridad externa, cuerpos acotados, instantáneas y catálogo privado. `LessonJourney` orquesta admisión vigente → B11 → eventos B10 y proyecta checkpoints B12 sin modificar esquema SQLite/proyección B10. `LessonPanel` consume el puerto y muestra solo contenido admitido; anfitrión inyectable y autoridad vacía por defecto. No hay un modo de estudio del borrador ni editor de aprobaciones para el alumno. Importación/registro editorial por API del anfitrión, no interpretación de prosa o instrucciones dentro del paquete. [Contrato y fronteras](B12_LECCION_A1.md).


## Audio local B13 — 04/12/2026

`AudioSession` coordina un `AudioPort` por pantalla; `AudioPanel` consume estados de reproducción/captura. Java Sound y MediaPlayer implementan pausa/reanudación/parada y liberación. Generaciones y cola de callbacks impiden que operaciones antiguas actualicen una captura nueva. Las comprobaciones de señal son de PCM, sin dominio IA ni evaluación educativa. Temporales separados de contenido y progreso; lifecycle cancela sin reinicio automático. El reproductor recibe instantáneas de `ContentRepository.audioBytes` con autoridad vigente, y vuelve a comprobar referencias pausadas antes de reanudar. Las relaciones `media` de unidad/ejercicio enlazan solo el perfil WAV implementado. [Funciones, velocidades por plataforma y pruebas](B13_AUDIO.md). Las pruebas físicas y la instrumentación ejecutada siguen pendientes/bloqueadas; Windows mantiene 1×.

## B17 — Plan adaptativo local (05/12/2026)

`AdaptivePlanner` contiene reglas puras con fecha explícita; `AdaptivePlanService` enlaza catálogo admitido, historial B10/contexto B12 y traza B11. `PlanPanel` presenta motivo, alternativas, foco por destreza y complemento FSRS; `LessonPanel` conserva ayudas declaradas y permite repetir tareas visitadas. No hay nuevo DDL, red, tutor, banco de evaluación o persistencia del plan. [Contrato y límites B17](B17_PLAN_ADAPTATIVO.md).

## B18 — 05/12/2026

ReservedAssessmentRepository no implementa ContentRepository. El importador común mantiene perfiles internos separados y catálogos emparejados. AssessmentService entrega solo pregunta actual y resumen; AssessmentPanel expone una sesión independiente. B17 consume un resumen admisible por destreza sin mezclar ocasiones ni inferir nivel. Eventos mínimos versionados sobre B10, sin DDL. Contrato de futuros consumidores: búsqueda/RAG/indexación/entrenamiento solo sobre práctica, nunca recorriendo directorios de perfil o bancos. [Detalle y fronteras](B18_EVALUACIONES_RESERVADAS.md).

## B19 — progreso local (05/12/2026)

`ProgressDashboardProjection` calcula métricas deterministas con eventos, evidencia B17, resumen B18, fecha y zona explícitas. `ProgressDashboardService` lee una instantánea del log y reutiliza B17/B18 sobre esa historia; `ProgressPanel` añade Progreso y navegación a práctica en la interfaz actual. `StudyActivityTracker` recibe UTC/monotónico inyectables, ventana de actividad y callbacks de ciclo de vida Windows/Android, sin red ni servicio de fondo. Log B10 existente, sin caché/DDL nuevo. [Contrato B19](B19_PANEL_PROGRESO.md), [resultados](../prototipo_b07n/evidencias/b19/RESULTADOS.md).
