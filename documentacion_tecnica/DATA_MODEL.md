# Modelo de datos

## B27 — mapa real y eliminación explícita — 06/12/2026

Esquema físico 4 y ZIP2/snapshot3 conservados. Marcadores mínimos `private_data_erased` b27-1, purga transaccional, proyección reconstruida y limpieza recuperable de diarios/archivos/copias premigración. El diario B26 se retira con origen nuevo y pares locales revocados. [Mapa de datos, campos y límites](B27_ACCESIBILIDAD_PRIVACIDAD.md).

## B26 — SQLite física 4 y protocolo de operaciones 1 (06/12/2026)

Migración aditiva v3→v4 con copia previa y rollback de DDL/datos/marcador. `sync_identity` guarda UUID aleatorio, secuencia y reloj Lamport; `sync_operations` conserva operaciones inmutables por `(device,sequence)` y digest; `sync_card_winners` guarda la versión activa; `sync_peers` y `sync_cursors` guardan autorización solo local y prefijos confirmados por par/origen. Las tablas de producto previas se preservan. Identidades históricas B10 no se remapean. [Campos, límites y transacciones](B26_SYNC_EVENTOS.md).

Nuevas tarjetas del servicio usan ID determinista por paquete/versión/forma/acepción; IDs existentes intactos. `vocabulary_deleted` B10 v1 tiene `{version:b26-1,card_id,identity}` y es terminal por UUID/hash natural, sin reloj de pared. No se compacta ni borra ese marcador. Nuevos repasos/políticas añaden `replay_version=b26-1`: orden lógico y UTC efectiva no decreciente para FSRS, originales conservados; historias sin marca mantienen replay B15. Estado de memoria reconstruido, nunca sumado.

ZIP B16 v2 conserva su **snapshot lógico 3**, eventos B10 v1 y proyección v1, sin copiar diario/identidad/pares/cursores. Tombstones y marcador viajan como eventos; restaurar una copia anterior al borrado en un destino que ya lo conoce se rechaza. Los apartados históricos que siguen describen la versión física vigente en su hito; SQLite actual es 4. [Pruebas y recuperación](../prototipo_b07n/evidencias/b26/RESULTADOS.md).

## ErrorObservation B24 — 06/12/2026

[Subconjunto implementado](B24_ERRORES_CONFIRMADOS.md): identidad estable por intento/regla versionada, referencia al evento B10/B12, taxonomía `izan.person.singular.identification`, UNCONFIRMED/CONFIRMED/RETRACTED y `confirmedBy=local_user` solo tras elección personal explícita. No acredita revisión profesional. Nuevos eventos opacos `error_observed`, `error_status_changed`, `error_review_recorded` con payload estricto `b24-1`; originales/fuentes siguen en la traza B20 existente. Memoria/fecha derivadas con FSRS B15 intacto, cola separada de vocabulario.

SQLite 3, sobre/proyección B10 1 y ZIP B16 2 sin cambio. No se duplica texto de conversaciones ni audio. Retirada terminal conserva valoraciones históricas, excluye repaso/recuento activo y enlaza retirada efectiva B19/B17; rechazo de propuesta sin confirmar solo rechaza guardarla. Copia doble idempotente, prefijo antiguo no reactiva retiradas y divergencia de historia B24 se rechaza. Catálogo/autoridad ausentes bloquean confirmación/repaso, sin borrar historia. Lectores anteriores conservan eventos opacos pero no interpretan B24. [Evidencia](../prototipo_b07n/evidencias/b24/RESULTADOS.md).

## Traza de práctica personal B20 — 05/12/2026

Sin cambios de SQLite 3, sobre/eventos B10 v1, wrapper B12 ni ZIP B16 v2. Los intentos de la unidad personal reutilizan `attempt_recorded`, originales, ayuda y checkpoints existentes. Su evaluación automática puede devolver accepted/rejected para coincidencias/negativas explícitas documentadas; no es dictamen profesional. La traza B11 conserva `evidence=null` y añade `source_practice` con estado `source_checked_personal`, fingerprint de definición, hash del dossier y referencias. El wrapper B12 mantiene la identidad/versión/hash del paquete. Producción libre sigue needs_review incluso coincidente.

B16 conserva esa traza sin cambios de formato y sin exportar la concesión/catálogo. B17/B19 exigen evidencia competente no nula y no convierten estos resultados personales en dominio o muestras reservadas. Los datos pueden conservarse/reabrirse aunque una app anterior no admita el contenido; no se fabrican revisores o autorizaciones al restaurar. [Contrato y evidencia](../prototipo_b07n/evidencias/b20/practica_personal/RESULTADOS.md).

## Contrato de respaldo B16 — 05/12/2026

ZIP producto 2 y SQLite fuente 3 son versiones distintas. Sin DDL nuevo. [Contrato de archivos, inventarios, referencias, conflictos y compatibilidad v1](B16_EXPORTACION_IMPORTACION.md). Guarda los sobres/payloads/digests B10/B12/B15 y todos los campos B14 sin transformar originales. La proyección exportada de progreso/memoria/fecha/pausa/aplazamiento debe coincidir con replay histórico; no se consulta la hora actual durante restauración. Medios locales registrados bajo hash y tamaño, catálogo curricular/autoridad y voz efímera excluidos. IDs contradictorios, identidad B14 distinta o historia de repaso local divergente rechazan la operación. ZIP v1 importa únicamente sus datos técnicos. [Resultados B16](../prototipo_b07n/evidencias/b16/RESULTADOS.md); no elimina restricciones editoriales o Android físico.

## B15 vigente: programación derivada del log B10

SQLite sigue en **3**, sin tablas, DDL ni migración B15. `review_recorded` v1 conserva sus campos: valoración 1–4/origen user/tarjeta/fechas UTC/UUID/orden lógico y versión de algoritmo; `parameters_version` contiene el JSON canónico íntegro de `b15-general-1` con pesos generales, retención 0,90, modo long-term, redondeo y zona Europe/Madrid. Configuración desconocida no se sustituye por la actual. `attempt_id=null`: recuerdo mental, sin intento lingüístico fabricado.

`fsrs_policy_changed` v1 añade al mismo log operaciones pause/resume/postpone (`card_id,version,operation,until,zone`); B10 las conserva opacamente y B15 las proyecta aparte. No son valoraciones. Replay puro por instante real y desempate lógico/dispositivo/UUID, con validación/deduplicación B10 previa; fechas FSRS suman segundos UTC y los límites civiles usan ZoneId explícito. Estado en memoria reconstruible, sin caché SQLite nueva. [Reglas completas, entidades duplicadas y compatibilidad](B15_REPASO_FSRS.md). Pruebas preservan B10/B14 y verifican rollback de append/proyección ante fallo SQL. No hay exportación/restauración B16.

## Extensión B14: vocabulario SQLite v3 (04/12/2026)

`vocabulary_cards` agrega al esquema v2: perfil, UUID de tarjeta, paquete/versión/hash del manifiesto, unidad/versión, paso, entrada, forma exacta, lema/categoría opcionales, ID/texto de acepción, contexto y frase/nota personales. Clave única: perfil + paquete/versión + forma exacta + ID de acepción; las entradas equivalentes en distintos pasos reutilizan tarjeta si significado, lema y categoría coinciden. El importador rechaza contradicciones de esa identidad en un paquete. Repetir devuelve la tarjeta original sin sobrescribir frase/nota; formas y acepciones distintas permanecen separadas. Solo frase y nota son editables. Migración v0/v1/v2→v3 con copia previa y transacción; ZIP técnico v1 bloquea omisión de tarjetas. [Detalle](B14_VOCABULARIO.md).
Especificación conceptual salvo el subconjunto B10 implementado abajo y los fixtures técnicos B07.N. No se declaran implementadas todas las entidades de esta tabla. [Arquitectura](ARCHITECTURE.md) y [privacidad](SECURITY_AND_PRIVACY.md).

## Subconjunto persistido B10 · esquema SQLite 2

Implementación compartida JVM/Android en `prototipo_b07n/shared/src/main/kotlin/eu/euskera/prototype/`: contrato `ProgressRepository`, eventos/entidades y reducer `LearningReplay` en `Progress.kt`; adaptador `SqliteProgressRepository.kt`; migraciones y copia SQLite en `Store.kt`. Sin UI educativa, red, catálogo importado ni cálculo FSRS. [Evidencia y límites](B10_EVENTOS_MIGRACIONES.md).

| Registro | Contrato implementado |
|---|---|
| `LearningEvent` / `learning_events` | UUID de evento, entidad, perfil y dispositivo; `logical_time` entero no negativo; `recorded_at` UTC obligatorio; `occurred_at` UTC o null si se desconoce; tipo, `schema_version`, cuerpo JSON y SHA-256. PK `(profile_id,id)` y FK al perfil local. Índice `(profile_id,logical_time,device_id,id)`. |
| `AttemptRecord` | Evento `attempt_recorded`; referencia externa `exercise_id` + `exercise_version`, `response_original`, origen de respuesta, resultado solicitado y procedencia/referencia de evaluación. Ayuda y duración activa opcionales se conservan en el payload. Original exacto, sin recortar ni normalizar; ausencia no equivale a cadena vacía. |
| `ReviewRecord` | Evento `review_recorded`; UUID propio, referencia UUID de tarjeta, intento opcional, calificación de recuerdo 1–4 declarada por usuario, versiones de algoritmo y parámetros. No es una nota lingüística. Sin estabilidad, dificultad ni próxima fecha inventadas. |
| `LearningState` / `learning_state` | Una caché JSON por perfil, `projection_version=1`: intentos, repasos e IDs de eventos pendientes. Entidades persistidas mediante sus eventos; no se crean catálogos ni tablas de tarjetas ficticias. Caché reemplazable desde el log. |

El esquema de BD (2), el de evento (1) y el de proyección (1) tienen versiones separadas. Continúa el perfil técnico único de B07.N; `device_id` es identidad estable del productor, no emparejamiento. El productor debe conservar UUID, reloj lógico y cuerpo al reintentar: el repositorio no genera IDs, horas o incrementos durante append/replay. Marcas temporales presentes en formato canónico de `Instant.toString()` con `Z`; no se usa el reloj del sistema en el reducer. `recorded_at` no sustituye una fecha de ocurrencia desconocida.

Orden total: `(logical_time, device_id, event_id)`. La llegada, el orden de claves JSON y el orden físico SQL no alteran el resultado. Mismo ID/cuerpo canónico: no-op; mismo ID/cuerpo distinto: conflicto con rollback. Dos capturas distintas para una misma entidad se conservan: gana en la proyección la primera según ese orden, y las otras quedan pendientes, sin sobrescribir el original. Intentos y vínculos de repaso se resuelven en dos pasadas; un repaso sin su intento queda registrado con incidencia y se resuelve al estar presentes ambos. La ausencia de contenido local no borra referencias históricas ni afirma aprobación editorial.

### Entradas y autoridad de evaluación

- Sobre inválido (UUID/perfil/reloj/fecha/tipo sintáctico/versiones no positivas, tamaño >64 KiB, JSON fuera de límites): excepción antes del commit; sin acuse de guardado. El llamante debe conservar la entrada y corregir el sobre; no se asigna un ID o fecha de sustitución. Se aplican también los límites del parser compartido: profundidad 12 y hasta 2.000 elementos por array.
- Payload incompleto, campo desconocido o valor inválido: el evento íntegro se guarda. En un intento conocido se conserva el texto si existe, el resto desconocido permanece null y el resultado efectivo es `needs_review` con códigos de incidencia. Una respuesta vacía se distingue de una ausente o de tipo incorrecto. Repasos inválidos se conservan con incidencias y no son entradas aptas para un futuro scheduler.
- Tipo o versión de evento desconocidos: cuerpo opaco conservado, ID en `pending_events`, sin aplicar efectos educativos. No se interpreta usando el esquema actual.
- `accepted`/`rejected` solo se proyectan con respuesta de usuario o texto confirmado por humano, respuesta/referencia completas, origen de evaluación `human`/`rule` y referencia de evaluación no vacía, sin incidencias. IA/ASR y autoridad desconocida quedan en `needs_review`; el resultado solicitado sigue en el evento original. Son declaraciones del productor confiable: B10 no comprueba una revisión lingüística externa ni implementa el evaluador B11. Una referencia textual no demuestra por sí sola derechos, revisión editorial o calidad pedagógica.

### Compatibilidad y migraciones B10

`Store` aplica los pasos versionados v0→v1→v2 pendientes dentro de **una sola transacción**, incluidos los marcadores `user_version`. Antes de modificar una BD existente crea `pre_migration_<UUID>.sqlite` con `VACUUM INTO` y verifica integridad/FK. Fallar DDL, validación o antes/después del marcador revierte esquema, datos y versión. Versión futura: apertura rechazada. Conexión cerrada si falla inicialización. No hay downgrade automático.

v1→v2 es aditiva: conserva tablas, eventos, respuestas, feedback, tombstones y metadatos de medios B07.N sin reclasificarlos como intentos evaluados. Los datos técnicos siguen accesibles por `Store` y su UI. No se copian al log educativo ni se inventan ejercicios, tiempos o calificaciones; el log educativo empieza vacío. El adaptador v0 histórico conserva su fecha sintética de fixture; no constituye evidencia de la hora real de aprendizaje y B10 no la reutiliza como tal.

`Store.backupDatabase(archivoNuevo)` ofrece una instantánea consistente de la BD completa, incluido WAL. La copia contiene datos privados sin cifrado; no incluye los archivos externos de medios. El ZIP técnico v1 conserva su contrato solo para B07.N y rechaza exportar si existen eventos educativos, evitando una copia aparentemente completa que los omita. Formato portátil/restauración de producto y medios: B16. La copia SQLite se restaura con la app cerrada en un directorio aislado; nunca sustituir una BD abierta ni dejar WAL/SHM de otra BD junto a ella.

## Contrato de evaluación B11 · 1.0.0

`EvaluationContent` y sus `DeclaredAnswer` son valores de dominio, no tablas ni un importador: referencias ID/versión, forma hueco/ordenación/traducción, respuestas completas, restricciones/contexto, regla/política y repertorio abierto/cerrado. `EvaluationEvidence` es una instantánea confiable externa con fingerprint SHA-256 de toda esa definición y referencias a admisión, revisor, competencia y dictamen. Ausencia o cambio no cubierto por evidencia → `needs_review`. Los tests no acreditan revisores reales.

`EvaluationResult` conserva `original` exacto/null, origen, resultado, motivo, referencia coincidente y `traceJson` serializado inmutable. La traza 1.0.0 registra motor 1.0.0, regla `declared-exact` 1.0.0 solicitada/aplicada, política, fingerprint y evidencia. El puente `toAttemptPayload()` usa **los campos B10 existentes**: original en `response_original`, traza en `evaluation_ref`, `evaluation_origin=rule`. No se añade campo desconocido que degrade el evento v1, ni se cambian esquema/proyección. Auditoría desde el evento íntegro; el resumen `AttemptRecord` mantiene su contrato anterior. Replay no reevalúa ni consulta contenido actualizado.

[Formato de originales, reglas Unicode/restricciones, motivos y límites B11](B11_EVALUACION_DETERMINISTA.md). La conservación exacta del original tiene prioridad sobre la convención NFC de contenido. No hay un catálogo persistido B11 ni aceptación editorial del piloto; adaptador/importador y revisión reales permanecen bloqueados.

## Entidades
| Entidad | Campos principales | Relaciones / invariantes |
|---|---|---|
| UserProfile | id UUID, display_name opcional, locale, timezone, target, weekly_budget | Sin email obligatorio; separar preferencias de aprendizaje. |
| Device | id, paired_key_ref, revoked_at, logical_clock | Clave privada en almacén seguro, nunca en exportación plana. |
| Resource | id, title, source_uri, author, license_id, rights_status, hash, private_owner | Fuente de contenido y medios. |
| LicenseRecord | id, text_hash, attribution, permitted_actions, reviewed_at | unknown bloquea empaquetado público. |
| ContentPackage | id, version, manifest_hash, language, review_state | Inmutable; retirada de versión mediante estado explícito. |
| Level/Unit/Lesson | id estable, package_version, descriptors, order, objectives | Lección pertenece a unidad; nivel no se deduce de orden solo. |
| Skill/Concept | id, category, descriptor_ref | Conceptos y destrezas separados. |
| Prerequisite | concept_id, requires_id, rule_version | Grafo sin ciclos no justificados. |
| Exercise | id, version, type, prompt, target_concepts, grading_policy | Inmutable por versión; sin solución LLM como autoridad. |
| AcceptedAnswer | exercise_version, variant, constraints, reviewer_id | Variantes y contexto; no solo una cadena. |
| Rubric | id, version, criteria, evidence_required | Para producción abierta y evaluación. |
| Attempt | id, exercise_version, response, assistance, duration_active, outcome | accepted/rejected/needs_review; conservar intento original. |
| Feedback | id, attempt_id, origin, explanation, confidence_status, source_spans | AI/human/rule distintos; no fabricar confianza numérica. |
| VocabularyEntry | id, lemma, form, POS, meaning, context, source_id | Varias acepciones por lema; forma flexionada enlazada. |
| Flashcard | id, vocab_or_concept_id, prompt, reference, direction | Ítem de memoria, no nivel MCER. |
| ReviewEvent | id, card_id, occurred_at, grade, device_id, logical_time | Append-only; algoritmo y parámetros versionados. |
| CardState | card_id, stability, difficulty, due_at, algorithm_version | Proyección reconstruible desde eventos válidos. |
| MasteryEvidence | id, skill_id, attempt_id, transfer, age, status | Separar medición de interpretación. |
| MasteryProjection | profile_id, skill_id, estimate, evidence_count, updated_at | No comparable a certificado oficial. |
| ErrorObservation | id, attempt_or_turn, taxonomy, confirmed_by, status | Unconfirmed/confirmed/retracted; no penalizar hipótesis. |
| Assessment | id, level_target, bank_version, rubric_version | Material reservado; no usado por RAG de práctica. |
| AssessmentResult | id, assessment_id, skill_scores, coverage, reviewer | Nivel estimado y limitaciones visibles. |
| MediaAsset | id hash, mime, bytes, sample_rate, duration, transcript_id, synthetic, dialect | Audio como archivo por hash; rights_status heredado. |
| Recording | id, owner, media_hash, consent, expires_at, saved_by_user | Efímera por defecto; no sincroniza sin elección. |
| Transcript | id, text, origin, model_revision, user_confirmed | ASR y referencia revisada distintos. |
| Conversation/Turn | id, role, text, level, generation_id, correction_mode | Historial opcional; borrar con sus medios derivados. |
| ModelArtifact | id, repo, revision, file_hash, runtime, quantization, license_id | No descargar desde URL arbitraria de contenido. |
| InferenceRun | id, artifact_id, prompt_version, timings, source_ids, status | Datos mínimos; no secretos ni audio en logs por defecto. |
| StudySession | id, start/end, active_ms, activities | Descontar inactividad; no confundir app abierta con estudio. |
| SyncEvent | id UUID, device_id, logical_time, entity_ref, event_type, schema_version | Idempotencia global y validación de esquema. |
| Tombstone | entity_id, deletion_version, acknowledged_devices | Evitar resurrección por importación antigua. |

## Relaciones esenciales
```mermaid
erDiagram
 ContentPackage ||--o{ Lesson : contiene
 Lesson ||--o{ Exercise : propone
 Exercise ||--o{ Attempt : recibe
 Attempt ||--o{ Feedback : obtiene
 VocabularyEntry ||--o{ Flashcard : origina
 Flashcard ||--o{ ReviewEvent : registra
 ReviewEvent }o--|| Device : procede
 Resource ||--o{ MediaAsset : documenta
 Resource }o--|| LicenseRecord : limita
 Conversation ||--o{ Turn : contiene
```

## Tipos y reglas

El contrato editorial de `ContentPackage`, recursos/derechos, ejercicios/variantes/rúbricas y medios se concreta en [CONTENT_MANIFEST 1.0.0 (B09)](CONTENT_MANIFEST.md). Referencias por ID+versión y archivos por SHA-256; metadatos y evidencia por artefacto, sin heredar una licencia general. El manifiesto editorial y el respaldo personal son formatos separados. La referencia Python B09 solo valida el diseño; no crea tablas, repositorios, importaciones ni migraciones B10. Un paquete estructuralmente válido pero sin derechos/revisión demostrados queda en cuarentena, no en el catálogo de estudio. La aprobación no se deduce del JSON remitido.
UUID estables para eventos/entidades, IDs de contenido con versión. Fechas persistidas UTC y logical_time por dispositivo para conflictos; due_at convertido a calendario local al presentar. Texto NFC y UTF-8. Duraciones en milisegundos enteros; tamaños en bytes; hashes SHA-256. Si se desconoce duración/confianza, null y estado unknown.

No guardar score ASR como nota de pronunciación. No mezclar corrección normativa con alternativa de estilo. Nunca sobrescribir la respuesta original con una versión corregida.

## Índices y rendimiento
Índices por due_at, lesson_id/version, skill_id, session_id y sync cursor. FTS por título, lemma y explicación revisada; búsqueda morfológica opcional. Medios fuera de tablas grandes; blobs por contenido deduplicados. Índices/embeddings reconstruibles sin perder progreso.

## Migración, exportación y borrado
Exportación versionada: manifest, eventos y preferencias, paquetes de contenido referenciados por hash; medios privados solo por selección. Validar tamaños y rutas, comprobar hash, transacción de importación y preview de conflictos. Copia previa antes de migrar; prueba con exportación de versión anterior. Si falta contenido antiguo, conservar intento y referencia, no eliminar historia.

Borrado elimina contenido personal y derivados; tombstone mínimo sin texto mantiene sincronización. Definir política de respaldo para que «restaurar» no reintroduzca grabaciones borradas sin advertencia.


## Subconjunto B12 — cuerpos, catálogo y recorrido

[Contrato completo](B12_LECCION_A1.md). `PackageRef`, `Lesson`, `LessonStep` y `LessonExercise` son valores de dominio derivados exclusivamente de paquetes admitidos. Cuerpos JSON versión 1.0.0; manifiesto B09 1.0.0 independiente. Catálogo de instantáneas de bytes en directorio privado, identidad paquete/versión y artefacto/versión inmutables. Autoridad externa renovada antes de uso; retirada no elimina intentos históricos. No se añaden tablas ni migraciones: SQLite 2, evento B10 1 y proyección B10 1 se conservan.

Intentos B12 reutilizan `attempt_recorded`; `evaluation_ref` contiene la envoltura `b12-lesson-attempt-1.0.0` con contexto de paquete/versión/hash del manifiesto/unidad/versión/paso y traza B11 íntegra. Originales intactos y segundos intentos separados. `lesson_step_completed` v1 guarda `{body_version, lesson_context, attempt_id}` en el log B10; el reducer B10 lo conserva como opaco/pendiente y `LessonJourney` lo proyecta separadamente por secuencia y orden lógico. Enviar una tarea pendiente no acredita aprendizaje. Reapertura/caché reconstruida, contenido ausente/retirado y nueva versión no reinterpretan intentos antiguos. Copia SQLite completa incluye log/checkpoints, sin catálogo ni archivos externos; formato portatil de producto sigue en B16.


## Audio efímero B13 — 04/12/2026

`PlaybackSnapshot` y `AudioSessionState` son valores de sesión en memoria, no eventos educativos ni tablas SQLite. `recording.wav` (10 s) y `reference.wav` viven en un directorio temporal privado; se eliminan al cancelar/abandonar/cerrar y se recogen al abrir tras salida abrupta. Nunca se registran en `media`, respaldos o biblioteca. No hay migración: SQLite 2, evento B10 1 y cuerpos de texto 1.0.0 sin cambios.

El manifiesto B09 1.0.0 admite ahora en el lector un perfil `kind=media` WAV PCM16 mono16k de hasta 30 s, enlazado desde unidad/ejercicio. `MediaConsent(packageRef, artifactRef, sha256, evidenceRef)` existe solo en la autoridad externa, vinculado a los bytes y versión del audio humano; no se persiste ni se confía en una declaración incluida en el paquete. [Contrato B13](B13_AUDIO.md). Piloto B12 sin cambios y en cuarentena.

## B17 — Proyección de evidencia, sin esquema nuevo (05/12/2026)

SQLite 3/eventos B10 v1/ZIP B16 v2 conservados. `assistance` existente registra `b17:independent` o `b17:assisted`; ausencia histórica queda desconocida. `PlanEvidence`, `SkillEvidence` y `AdaptivePlan` son valores derivados, sin tablas. El cuerpo de unidad admite `planning` opcional versionado (prerrequisitos de unidades, identidad/contexto de tareas y declaración de transferencia), ligado a hash/revisión editorial; destrezas proceden de objetivos del ejercicio. Foco de sesión transitorio, visible como tal. B16 conserva eventos completos y reconstruye igual plan con mismo catálogo/fecha; sin catálogo no fabrica admisión. [Reglas, formato y respaldo](B17_PLAN_ADAPTATIVO.md).

## B18 — eventos personales mínimos

SQLite 3, sobre/proyección B10 1 y ZIP B16 2 permanecen. assessment_exposed/assessment_result llevan version=b18-1 y allowlist estricta. Guardan huellas/destreza/independencia, referencia de exposición y estado; no respuesta original reservada ni traza B11, para no transportar claves. B10 los preserva opacos; B18 reconstruye evidencia/primer contacto, y B16 restaura historia sin importar el banco ni autoridad. Sin DDL nuevo; rollback/migraciones previos se conservan como regresión. [Campos, compromiso de retención y compatibilidad](B18_EVALUACIONES_RESERVADAS.md).

## B19 — intervalos y evidencia retirada (05/12/2026)

SQLite 3, sobre/proyección B10 v1 y ZIP B16 v2 sin DDL nuevo. `study_active_interval` y `attempt_evaluation_retracted` usan payload `version=b19-1` con allowlist estricta en append/backup. B10 los preserva opacos; proyecciones B19/B17 aplican intervalos UTC unidos y retirada personal de evidencia sin alterar originales. Historia sin protocolo de foco/intervalos no produce minutos, tampoco mediante `duration_active_ms`. [Campos, versiones, tiempo, retractación y compatibilidad](B19_PANEL_PROGRESO.md).
