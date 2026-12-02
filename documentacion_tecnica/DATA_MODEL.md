# Modelo de datos propuesto
Especificación conceptual, sin DDL implementado. [Arquitectura](ARCHITECTURE.md) y [privacidad](SECURITY_AND_PRIVACY.md).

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

