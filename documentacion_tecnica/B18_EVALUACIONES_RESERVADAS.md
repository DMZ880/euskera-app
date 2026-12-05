# B18 — Banco A1 y evaluaciones reservadas

05/12/2026, Europe/Madrid. Rama `p2/b18-banco-a1-evaluaciones-reservadas`, base y HEAD inicial `1cc2882efdae32fcf80b344ea2c0753bbed223e1`. Ruta verificada: `C:/Users/USUARIO/Documents/Euskera/EUSKERA_PAQUETE_REVISADO_CODEX`. Árbol inicialmente limpio; comprobación local de ancestro salida 0. Sin fetch, recreación de rama, cambio de copia, commit, push, PR ni merge. El encargo expreso autoriza desarrollo sobre la restricción documental histórica de AGENTS.

**Implementación técnica acotada; aceptación editorial/pedagógica B18 BLOQUEADA.** No existe banco A1 autorizado y revisado instalado por defecto. El producto muestra **«No hay evaluaciones disponibles»**. Los fixtures son sintéticos, exclusivos de test: no son preguntas de euskera, aprobaciones reales ni una evaluación A1 publicable. Pilotos B09/B12 en cuarentena; 57 escenarios físicos B13 siguen NOT_RUN. R04/B13 no se cierran y no se cambia audio.

## Contratos y separación

`ReservedAssessmentRepository` es una capacidad distinta de `ContentRepository`: no hereda sus accesores de estudio y no ofrece claves, archivos, medios, búsqueda ni cuerpos a consumidores generales. `AssessmentService` ofrece catálogo opaco, sesión, pregunta actual y resumen personal. Los tipos con soluciones permanecen internos. La UI presenta un acceso «Evaluaciones» separado de las lecciones, sin rediseño.

La validación común B09/B12 conserva versiones, UTF-8/NFC, inventario, rutas sin enlaces, tamaños, hashes, procedencia, derechos/acciones por artefacto, autoridad externa exacta, retiradas, referencias, objetivos, cuerpos y revisión de definiciones B11. Para evaluación se exige `audience=reserved_assessment`, A1 revisado y cuerpo reservado coherente. No basta declarar validación dentro del paquete. Los dictámenes editoriales vinculan también audience, nivel, objetivos/destrezas y relaciones; `DefinitionReview` liga el fingerprint completo cerrado con revisor, competencia y dictamen. No hay registro de aprobaciones reales. El anfitrión debe verificar/proteger la autoridad local fuera del paquete, igual que B12.

Se reutiliza el importador con un perfil interno reservado; los métodos generales de lección fallan si se intentan usar sobre ese perfil. El acceso normal de práctica pone paquetes reservados en cuarentena antes de interpretar cuerpos reservados. Un paquete mixto o con referencias incoherentes se rechaza entero. Candidatos sin evidencia quedan en cuarentena y no se instalan. Hashes/cuerpos/estados inválidos se rechazan. Fallar admisión no sustituye ni altera el catálogo ya instalado. Publicación de bytes mediante staging/rename, inmutabilidad e idempotencia B12; escritores serializados dentro del proceso.

Los dos catálogos deben configurarse como pareja: por defecto `content-catalog` y `reserved-assessments` en el mismo perfil. El constructor de práctica admite `reservedCatalog` para anfitriones con rutas propias; el reservado exige `practiceCatalog`. No montar particiones ajenas sin proporcionar su pareja. No se garantiza detección global entre instalaciones o catálogos externos que el anfitrión no registre. No se ofrecen permisos nuevos mediante la UI.

Práctica, selección de vocabulario/tarjetas B14, plan B17 y audio de estudio solo reciben `ContentRepository`. El banco no pasa por ninguno de esos accesos. Tampoco por `Store.media`, indexación, entrenamiento, exportación curricular ni fuentes RAG. **Contrato para futuros consumidores:** solo el catálogo de práctica puede ser fuente de búsqueda/RAG/índices/entrenamiento; no recorrer directorios del perfil, reutilizar la capacidad reservada o admitir un paquete reservado por disponer de una licencia amplia. B18 no implementa RAG ni índices. Las pruebas ejercitan enumeración/apertura/importación de práctica, vocabulario a través de su catálogo, recomendaciones y ZIP B16.

## Perfil ejecutable reservado v1

Se conserva manifiesto B09 1.0.0 y versión de cuerpo 1.0.0, discriminados por audience en el lector específico. La unidad reservada tiene exactamente `body_version`, `title_es`, `items`. Cada ítem tiene exactamente `exercise` (ref ID/versión), `task_id` y `context_id`; 1–32 por unidad. No admite pasos de práctica, vocabulario, explicaciones ni modelos de estudio. Las referencias coinciden exactamente con las relaciones editoriales. Ejercicios/soluciones/variantes/rúbricas usan los cuerpos B12 y las reglas B11 existentes. IDs de tarea/contexto ASCII acotados, sin duplicados de tarea o ejercicio entre unidades.

Cada ejercicio debe referenciar objetivos existentes que declaren **una única destreza** en este perfil. Se admite:

| Destreza | Perfil | Resultado |
|---|---|---|
| Lectura | Tarea cerrada con definición, soluciones, variantes/reglas y revisión externas | B11: accepted/rejected/needs_review según sus reglas |
| Escritura | Producción abierta, rúbrica human_review, conjunto abierto | Siempre needs_review, incluso si coincide con un ejemplo |
| Comprensión oral | Sin formato de evaluación admitido aquí | No disponible; sin evidencia inventada |
| Expresión/interacción oral | Sin captura ni dictamen oral implementados aquí | No disponible; sin evidencia inventada |

Medios/transcripciones y destrezas orales se rechazan en la admisión reservada de este perfil. El reproductor B13 de práctica no constituye un formato de evaluación ni un dictamen oral. No se añade ASR/TTS ni se modifican formatos o controles de audio. Un banco parcial de texto no acredita comprensión oral ni nivel A1 integral. Aprobar un futuro perfil auditivo exige contrato de medios/transcripción reservados, licencias/consentimientos, revisión y pruebas propias.

El nivel A1 del paquete es una clasificación editorial propuesta y revisada por el operador competente, no un nivel concedido al alumno. El motor no comprueba por sí mismo la adecuación MCER/HEOC.

## Contaminación y novedad

La admisión contrasta los catálogos en ambas direcciones bajo el mismo bloqueo de escritor. Considera todas las instantáneas instaladas, incluso las retiradas: una retirada no borra que un ítem pudiera haberse visto. Se detectan:

- Identidad estable de ejercicio/medio, ignorando cambios de versión.
- Identidad de tarea declarada en metadatos de planificación.
- Coincidencia de enunciado/textos de pasos tras NFC, minúsculas ROOT y colapso de espacios; huella adicional de presentación con fichas ordenadas por texto.
- Igualdad exacta de bytes de medios por SHA-256 en el catálogo de práctica; los medios reservados no se admiten en este perfil.
- En el banco y sus revisiones, duplicado de enunciado o identidad de tarea/ejercicio; renombrar un ítem sin eliminar la coincidencia rechaza la nueva versión. Un ítem estable puede conservarse entre versiones, pero nunca recupera novedad por cambiar su versión.

No se consideran duplicados todos los ítems que compartan una respuesta corta, una rúbrica o un texto de instrucciones genéricas dentro de claves; hacerlo bloquearía tareas distintas sin fundamento. Paráfrasis, traducciones equivalentes, cambios semánticos, fragmentos/subcadenas, medios recodificados, lecturas con otras preguntas y exposición fuera de esta instalación requieren **revisión humana de contaminación**. No hay búsqueda semántica ni prueba objetiva de desconocimiento fuera de la app. Las huellas de texto son deliberadamente conservadoras: el editor debe reformular instrucciones genéricas antes de publicar si provocan una colisión.

`assessment_exposed` se confirma antes de devolver cada pregunta. Cierre, fallo posterior o abandono consume su novedad. El resultado se enlaza con esa exposición y definición; un solo envío por tarea/sesión. Repetir un ítem conocido no suma evidencia nueva y su resultado es needs_review, evitando usar reintentos como oráculo de claves. No se muestra feedback por ítem, modelos, pistas ni respuestas correctas. Las preguntas solo aparecen en la sesión explícita de evaluación.

## Resultados, B17 y B16

Se guardan dos tipos versionados `assessment_exposed` y `assessment_result`, con payload `version=b18-1`, en el log append-only B10 existente. SQLite sigue en **3**, sobre B10 en **1**, proyección B10 en **1** y ZIP B16 en **2**. No hay DDL nuevo ni migración pendiente. B10 conserva estos tipos opacos; B18 los proyecta por separado. Append y su proyección B10 conservan la transacción/rollback y conflictos de UUID existentes.

La exposición guarda solo identificadores opacos/huellas SHA-256, destreza, revisión, fingerprint y declaración de independencia. El resultado guarda referencia de exposición, fingerprint, versión de motor y estado. Hay allowlist estricta en append y lector/escritor B16. **No se persisten la respuesta original reservada, la traza B11 completa, IDs de solución coincidente, preguntas, modelos, rúbricas, claves ni audios**: una respuesta o traza podría reconstruir una clave en una copia personal. B11 recibe la respuesta original intacta durante su llamada; B18 descarta después respuesta/traza y retiene el resultado mínimo. No usa el puente de práctica B12. No existe aún dictamen humano posterior ni conservación de producciones para enviarlas a revisión: hará falta un flujo separado de consentimiento/captura/revisión antes de ofrecerlo. Esta limitación está explícita, no se inventa una aprobación humana.

El resumen por las cinco destrezas muestra fecha UTC, muestras enviadas, aceptadas/rechazadas, pendientes y cuántas son nuevas admisibles; las destrezas ausentes permanecen sin evidencia. No hay nota total. Exposición sin envío queda pendiente. Solo evidencia de primer contacto, independiente declarado, cerrada confirmada, coherente con la autoridad/definición vigente y no futura/de hasta 30 días es admisible para B17. needs_review, ayudas, repetición, práctica y FSRS no la sustituyen. Independencia es autorreporte, no vigilancia de consultas externas.

B17 recibe un resumen separado por destreza mediante su mensaje de evaluación; sus ocasiones/prerrequisitos/recomendaciones de práctica no se modifican por resultados reservados. **No existe política calibrada suficiente para recomendar nivel**, así que se conserva práctica y «sin nivel asignado», incluso ante aciertos. La ausencia o retirada del banco no bloquea el plan.

B16 conserva los eventos personales mínimos y las huellas de exposición para impedir que restaurar historial íntegro convierta tareas conocidas en nuevas. No exporta catálogos ni autoridad; no añade preguntas, claves o medios reservados a learning.jsonl ni a ninguna otra entrada. Restauración doble/reapertura preservan historia. Sin banco/autoridad reinstalados, los resultados históricos siguen visibles, con cero muestras actualmente admisibles. Reinstalarlos es una operación editorial separada. Una copia sin firma propia de confianza conserva la frontera B16: hashes no autentican al productor ni acreditan dictámenes, y una copia antigua anterior a una exposición no permite conocerla. No se garantiza protección contra un propietario que manipule su máquina/autoridad o copie manualmente texto a sus notas libres.

## Aceptación y publicación pendientes

Para un banco A1 real se requiere autoría/licencia por artefacto, permisos de consulta y de distribución si se publica, fuentes y consentimientos, cualificación/dictamen competente por destreza, mapeo de objetivos a descriptores, soluciones/variantes/reglas/rúbricas revisadas, auditoría de contaminación entre bancos/versiones y cobertura suficiente de muestras nuevas. Hay que renovar autoridad exacta y versionar los bytes inmutables antes de admitir. Los originales PDF/AISA y pilotos no se reutilizan ni se aprueban por estar en el repo.

El inventario versionado solo contiene los manifiestos pilotos B09/B12; no aparece un banco reservado revisado ni un registro de autoridad real. No se crean aprobaciones/editoriales persistentes. **B18 no está aceptado en su totalidad** sin ese banco/revisión pedagógica. Ejecución Android/emulador/Moto, instalación limpia, accesibilidad completa, desconexión física, concurrencia multiproceso y eficacia se informan aparte de compilación y fixtures.

[Comandos y resultados reproducibles](../prototipo_b07n/evidencias/b18/RESULTADOS.md). Sin B19/B20, tutor, sincronización, certificado, cambios FSRS ni audio.

## Consumidor B19 — 05/12/2026

Progreso usa report(at, history) sobre la instantánea personal: solo resúmenes por destreza de muestras/pendientes/actualidad admisible. No accede a preguntas, claves, rúbricas, respuestas ni medios; no añade esos datos al ZIP. Sin banco, admisibilidad cero y estudio disponible. La aceptación editorial/pedagógica B18 sigue BLOQUEADA por ausencia de banco real autorizado/revisado. [Contrato B19](B19_PANEL_PROGRESO.md).
