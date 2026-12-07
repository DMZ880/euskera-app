# B09 · Manifiesto de contenido educativo 1.0.0

**B22, 06/12/2026:** catálogo cerrado de seis fichas originales de consulta guiada, separado del contrato B09 y condicionado a la unidad personal B20 exacta/admitida. Cada ficha conserva ID, versión, procedencia IA sin revisión de servicio expuesta y permiso privado consult/index_private del encargo. No modifica manifiestos ni fabrica revisiones. Solo incorpora síntesis/ejemplos originales y metadatos/URLs; sin empaquetar obras externas ni indexar reservado, claves, cuarentena o datos del alumno. [Permisos y contraste por afirmación](../prototipo_b07n/evidencias/b22/FUENTES.md), [contrato](B22_CONSULTA_GUIADA.md).

Fecha: 03/12/2026, Europe/Madrid. **B09 completado en diseño y validación de referencia.** Base: `origin/main`, merge `7deb5cab84311651666730f13fe71d0239e4c49d` (PR #2), que contiene B08.N `fb23ad3`. Rama: `p1/b09-manifiesto-contenido`. El árbol inicial estaba limpio; la rama local inicial era `p0/b08n-decision-nucleo` y las referencias remotas estaban desactualizadas. Tras `git fetch origin`, se comprobó la ascendencia de B08.N y se creó la rama solicitada desde el merge. No hay discrepancia de alcance con el plan.

La dependencia crítica es la [decisión B08.N](DECISION_B08_N.md): **continuar con alcance reducido**. B03–B06/B08.IA, paridad Android y audio físico no bloquean este diseño. Entradas: [R02/R08](REQUIREMENTS.md), [modelo conceptual](DATA_MODEL.md), [pedagogía](PEDAGOGY.md), [recursos](EDUCATIONAL_RESOURCES.md) y [seguridad](SECURITY_AND_PRIVACY.md). Siguiente punto: **B10, Persistir eventos y migraciones**, sin iniciar en B09.

## Alcance del contrato

Un paquete editorial contiene `manifest.json` UTF-8 sin BOM y archivos locales declarados. [JSON Schema 2020-12](../contenido_b09/manifest.schema.json) define la estructura. [validate_manifest.py](../contenido_b09/validate_manifest.py) añade integridad, referencias y gates de evidencia. Es una herramienta de diseño independiente de Kotlin/Compose: no es un importador de la app, no persiste eventos ni ejecuta contenido.

El manifiesto editorial es distinto del respaldo personal v1 de B07.N: no lleva perfiles, intentos, progreso, claves, conversaciones ni grabaciones del estudiante. Su versión de esquema no es la del backup ni la de SQLite. No se conectan ambos formatos en este hito. `.gitattributes` fija LF para los artefactos B09 y evita alterar sus hashes al hacer checkout en Windows.

Diseñar este contrato **no crea ni aprueba una unidad A1 completa**. El piloto solo ejemplifica un saludo y metadatos de ejercicio, solución, variantes y rúbrica. No cumple la secuencia completa de R02/PEDAGOGY; B11/B12 y el gate editorial siguen pendientes.

## Campos del paquete

Todos los campos del esquema son obligatorios; `null` solo se admite donde está expresamente definido. Campo ausente o desconocido se rechaza; pendiente explícito conserva un borrador en cuarentena.

| Campo | Regla y finalidad |
|---|---|
| `schema_version` | Exactamente `1.0.0` en esta referencia. Selecciona reglas y compatibilidad. |
| `package_id`, `package_version` | ID estable y versión inmutable `mayor.menor.parche`, mayor ≥1. Ejemplo `euskera.demo.saludo`, `1.0.0`. |
| `created_at`, `title` | Fecha editorial UTC `AAAA-MM-DDThh:mm:ssZ` válida y título no vacío. La precisión convencional del piloto se explica en su origen. |
| `language`, `variety` | Este perfil soporta `eu`; variedad explícita, inicialmente batua. Explicaciones españolas dentro del contenido se etiquetan con sufijo `_es`. |
| `level`, `level_status` | A1/A2/B1/B2 y `proposed`/`reviewed`. Nivel propuesto no es mapeo HEOC aprobado ni acreditación. |
| `release_state` | `draft`, `candidate`, `withdrawn`. Una candidatura aún debe pasar todos los gates; no existe autoaprobación por declarar el estado. |
| `audience` | `practice` o `reserved_assessment`. No mezclar banco reservado y práctica en un paquete. |
| `objectives[]` | ID estable, descripción y destrezas `reading/listening/writing/speaking/interaction`. Los artefactos los referencian. Mapeo normativo/descriptores revisados será evidencia editorial futura. |
| `units[]` | Referencias exactas `{id, version}` a artefactos de tipo `unit`. |
| `artifacts[]` | Inventario completo: unidades, ejercicios, soluciones, variantes, rúbricas, medios y transcripciones. No se aceptan archivos ocultos fuera del inventario. |

IDs de contenido/objetivo: minúsculas ASCII, segmentos alfanuméricos separados por `.`, `:` o `-`, al menos dos segmentos, primer carácter letra. Son únicos dentro del paquete y se preservan entre versiones. El editor debe reservar su espacio de nombres para evitar colisiones entre productores; el validador aislado no comprueba un catálogo global. La identidad global de referencia es `(package_id, package_version, artifact_id, artifact_version)`; no hay referencias cruzadas entre paquetes en 1.0.0. Los IDs de personas son referencias internas, nunca documentos identificativos públicos.

## Campos de cada artefacto

| Campo | Regla y finalidad |
|---|---|
| `id`, `version`, `kind` | Identidad estable, versión inmutable, tipo `unit/exercise/solution/variant/rubric/media/transcript`. Un ID no representa simultáneamente varias versiones dentro del mismo paquete. |
| `path`, `sha256`, `bytes` | Ruta relativa POSIX, SHA-256 hexadecimal minúsculo y tamaño exacto de los bytes. Nunca normalizar ni transcodificar antes de verificar el hash. |
| `objective_ids[]` | Uno o más objetivos existentes en el paquete. |
| `source` | Procedencia por artefacto; no se hereda de una licencia general del paquete. |
| `rights` | Titularidad, licencia/permiso, acciones, alcance y evidencia. |
| `review` | Revisor, fecha, dictamen y evidencia para esta versión/contenido/objetivos. |
| `relations[]` | `{role, target:{id,version}}`, donde `role` coincide con el tipo real del destino. Unidad→ejercicio; ejercicio→solución, variantes y rúbrica, con medios opcionales. Todos deben ser alcanzables desde las unidades y no formar ciclos. |
| `media` | `null` para artefactos que no sean medios; metadatos obligatorios para `kind=media`. |

`source` contiene `kind` (`original`, `external`, `generated_ai`), `locator` (fuente/página/revisión o registro local de origen), `authors[]`, `rights_holder` y `generation`. Localizar la fuente no concede derechos. `generation` es obligatorio para salida IA: modelo, revisión exacta o `null`, referencia al prompt/proceso y lista de evidencia pendiente. No usar una revisión ficticia. La salida IA sigue siendo borrador hasta la revisión competente; para liberarla esta referencia exige resolver los pendientes de generación.

`rights` contiene `status` (`pending`, `verified`, `denied`), `license_or_permission` (identificador de licencia o permiso identificable, nunca solo «uso educativo»), `scope` (`private`, `distributable`), `allowed_actions[]`, `evidence_ref` y `missing_evidence[]`. Titular, licencia/permiso y evidencia pueden ser nulos en un borrador; no habilitan uso. Las acciones conservan el vocabulario de EDUCATIONAL_RESOURCES: `consult`, `index_private`, `adapt_private`, `redistribute`, `train`. No hay permisos implícitos: ninguna acción autoriza otra. Mostrar contenido para estudio requiere `consult`; redistribuir además exige alcance `distributable`. Que sea privado, educativo, accesible por URL o que el usuario posea un PDF no sustituye evidencia verificable. No se establece una nueva conclusión jurídica en B09.

`review` contiene `status` (`pending`, `validated`, `rejected`), `reviewer_id`, `reviewed_at`, `evidence_ref`, `missing_evidence[]`. `validated` exige revisor competente y dictamen real sobre bytes, lengua/variedad, objetivos, nivel, variantes y rúbrica. No basta el nombre del autor o un LLM que se autovalide. La cualificación, consentimiento del revisor y criterios se documentan en la evidencia local, sin publicar datos personales innecesarios. Evidencia ausente implica pendiente, nunca PASS automático.

`media` contiene MIME, origen (`human`, `synthetic`, `not_applicable`), referencia exacta a transcripción y referencia de consentimiento. Audio/vídeo requiere origen humano/sintético y transcripción revisable con sus propios derechos/revisión; voz sintética exige trazabilidad de generación y licencias de la voz/modelo verificadas en la evidencia. La voz humana requiere evidencia separada de consentimiento para la acción solicitada. Imágenes sin voz pueden usar `not_applicable`. El piloto no contiene medios: todos los `media` son `null`.

El contrato no define el motor ni la sintaxis completa de los cuerpos de ejercicio. Los cinco JSON propios del piloto son ilustrativos: en `variant` se registran variantes propuestas con restricciones de contexto, en `rubric` criterios y `needs_review` ante incertidumbre. No convertir esas cadenas en una política general de corrección. La validación lingüística del cuerpo es responsabilidad de la revisión competente, no del hash ni del JSON Schema.

## Registro de evidencia y frontera de confianza

El paquete es entrada no confiable. No puede autorizarse incluyendo una ficha que diga «licencia verificada» o «revisor aprobado». Un operador autorizado debe examinar la evidencia de origen, titularidad, texto íntegro del permiso/licencia, compatibilidad/condiciones de atribución, alcance, identidad/cualificación y dictamen del revisor, además de consentimientos de voz cuando proceda. La evidencia puede mantenerse privada; `evidence_ref` es un identificador local, no una URL que el validador descargue.

Tras esa comprobación, el operador registra los resultados **fuera del paquete**, en un registro local confiable. El contrato de referencia del registro es un objeto con tres listas obligatorias `rights`, `reviews`, `consents`. Cada entrada coincide exactamente con los campos que se indican; cualquier discrepancia deja el artefacto en cuarentena:

| Lista | Campos exactos por entrada |
|---|---|
| `rights` | `package_id`, `package_version`, `artifact_id`, `version`, `sha256`, `source` (objeto completo de procedencia), `rights_holder`, `license_or_permission`, `scope`, `allowed_actions`, `evidence_ref`. |
| `reviews` | `package_id`, `package_version`, `artifact_id`, `version`, `sha256`, `kind`, `media`, `reviewer_id`, `reviewed_at`, `evidence_ref`, `language`, `variety`, `level`, `objective_ids`, `objectives` (lista completa del paquete), `relations`, `audience`. |
| `consents` | `package_id`, `package_version`, `artifact_id`, `version`, `sha256`, `evidence_ref`, `action` (una por acción autorizada). |

Las listas se comparan en su orden registrado. La evidencia queda vinculada también al ID y versión del paquete: una nueva versión requiere registrar de nuevo el alcance aplicable, aunque se conserven artefactos. El registro no contiene secretos ni otorga permisos por sí mismo: representa verificaciones humanas previas. En B09 no existe un registro de aprobaciones reales del piloto. Los registros de los tests son hipotéticos, efímeros y nunca se guardan como evidencia real.

La CLI permite seleccionar `--evidence-register` de fuera del directorio del paquete; sin registro ningún candidato resulta aceptado. Esto evita confiar en declaraciones del remitente, pero no protege contra un atacante que controle al operador, el registro o la máquina. No hay firma, PKI, autenticación del remitente, revocación en línea ni auditoría criptográfica del registro. Un SHA-256 verifica integridad, **no identidad, titularidad, licencia ni corrección lingüística**. El importador futuro deberá proteger el registro y consultar retiradas/revocaciones antes de cada nuevo uso. La aceptación se refiere a la instantánea, acción y finalidad comprobadas; no es una autorización perpetua.

## Orden y resultados de validación

1. Leer solo el manifiesto JSON con límite de 256 KiB; rechazar JSON inválido, constantes no JSON, claves duplicadas, campos ausentes/desconocidos, tipos incorrectos y versión no soportada. Texto del manifiesto NFC; no modificar automáticamente los originales.
2. Comprobar fecha, IDs únicos, rutas, tamaños y SHA-256. Máximo 100 artefactos, 4 MiB por artefacto, 16 MiB de archivos declarados en total y 256 entradas de directorio. Rechazar rutas absolutas, `..`, barras Windows, streams `:`, nombres de dispositivo Windows, rutas repetidas, enlaces/junctions y archivos no declarados. Las rutas de esta versión usan minúsculas ASCII. No descargar fuentes ni ejecutar archivos.
3. Resolver todas las referencias con ID, versión y tipo exactos; comprobar objetivos, unidad con ejercicio, ejercicio con solución/variantes/rúbrica, ausencia de huérfanos y ciclos. Un solo artefacto inválido impide aceptar todo el paquete; no se muestra parcialmente ni se promueven soluciones aisladas.
4. Comprobar borrador/retirada, nivel, procedencia IA, permisos/acciones y revisión con el registro confiable. `pending`, `null` o evidencia no demostrada conservan cuarentena. `denied`, `rejected` editorial o versión retirada producen rechazo.
5. Aplicar separación de uso: banco `reserved_assessment` queda fuera de práctica y de `index_private`/`train` incluso si hay permisos. El importador futuro deberá mantenerlo fuera de RAG de práctica, UI de estudio, exportaciones e índices compartidos; un mero campo no implementa esa separación.

| Resultado | Significado y acción prevista |
|---|---|
| `accepted` (salida 0) | Todas las comprobaciones y la evidencia registrada coinciden para esa acción/finalidad. Permite continuar el flujo futuro correspondiente; no ejecuta importación ni acredita calidad universal. |
| `rejected` (salida 1) | Contrato/integridad/referencias inválidos, evidencia negativa o versión retirada. No importar ni mostrar. Si existe además incertidumbre, prevalece rechazo. |
| `quarantined` (salida 2) | Estructura suficiente para examinar, pero borrador/evidencia/acciones/revisión no cerradas. No importar al catálogo de estudio ni mostrar al alumno ni redistribuir. Solo diagnóstico editorial aislado. |

La cuarentena es **un resultado de diseño**, no una carpeta, base de datos o mecanismo implementado de aislamiento. La CLI solo lee un directorio ya seleccionado y emite diagnósticos; no extrae ZIP ni mueve archivos. Un importador futuro necesitará límites antes de extraer, defensa zip slip/bombas, copias, validación de formato real de medios, contenido no ejecutable, política de HTML, protección frente a cambios concurrentes de archivos y transacciones/idempotencia. No se atribuyen esas garantías a este script. Los cuerpos de artefacto son bytes opacos para el validador; NFC y validación detallada de cuerpos/medios se deberán verificar antes de publicar o mostrar, sin perder la forma original.

## Piloto y ejemplos de aceptación

[Paquete piloto mínimo](../contenido_b09/piloto/manifest.json): ID `euskera.demo.saludo`, versión `1.0.0`, cinco artefactos redactados de nuevo para B09 y sin medios; [procedencia y evidencia que falta](../contenido_b09/ORIGEN_PILOTO.md). No se empaquetó material del usuario ni contenido externo. Titularidad/permiso y revisión competente están pendientes. El origen IA y la revisión exacta del modelo no disponible se declaran. El resultado correcto hoy es **quarantined**.

[Batería ejecutable](../contenido_b09/test_manifest.py) y [comandos](../contenido_b09/README.md):

| Ejemplo | Resultado esperado |
|---|---|
| Candidato hipotético con bytes/referencias correctos y registro simulado de permisos y revisión | `accepted` para `consult` y `redistribute`, exclusivamente dentro del test. No se guarda ni se presenta como aprobación real. |
| Falta `license_or_permission` | `rejected`: campo obligatorio ausente, con ruta al campo. |
| Falta `reviewer_id` | `rejected`: campo obligatorio ausente, con ruta al campo. |
| Falta versión de esquema, paquete o artefacto | `rejected`: campo obligatorio ausente. |
| Licencia o revisor nulos pero explícitos | `quarantined`: RIGHTS/REVIEW, sin aceptación de estudio ni publicación. |
| Declara `verified`/`validated` sin registro externo; «uso educativo» sin evidencia | `quarantined`: permiso/revisión no demostrados. |
| Esquema 0.1.0, 1.1.0 o 2.0.0; referencia de versión o tipo incorrecta | `rejected`: versión incompatible o referencia inválida. |
| Hash/tamaño/ruta inválidos; duplicados, objetivos ausentes, huérfanos o ciclos | `rejected`, con motivo. |
| Bytes cambiados y hash recalculado, u objetivos cambiados sin nueva revisión | `quarantined`: la evidencia anterior ya no coincide. |

Los motivos incluyen códigos/rutas comprensibles y no imprimen el cuerpo educativo ni voces. [COMPROBACIONES_B09.json](../contenido_b09/COMPROBACIONES_B09.json) conserva el resultado real y los ejemplos negativos. La batería prueba el contrato en este entorno; no demuestra seguridad de un importador futuro ni revisión lingüística del piloto.

## Inmutabilidad y evolución

### Frontera posterior B11

[B11](B11_EVALUACION_DETERMINISTA.md) implementa un contrato **tipado de dominio** 1.0.0 para huecos, ordenación y traducción, con restricciones ejecutables conocidas y evidencia vinculada a toda la definición. No modifica este manifiesto 1.0.0 ni convierte los cuerpos ilustrativos del piloto en ejercicios ejecutables. Falta adaptador/importador Kotlin y sintaxis editorial completa de cuerpos; no se recrean ni simulan. La evidencia de B09 deberá comprobarse realmente antes de producir una instantánea confiable B11. El piloto conserva sus bytes, metadatos y cuarentena; los dictámenes hipotéticos B11 existen solo en tests en memoria. Una coincidencia de cadenas no sustituye permisos ni revisión competente.

- Cambiar bytes implica nueva versión de artefacto y nuevo hash; actualizar referencias y versión del paquete. Conservar IDs solo si sigue siendo la misma entidad editorial. Una variante nueva puede tener otro ID. No sobrescribir una versión liberada ni reasignar su ID a otro ejercicio.
- Cambiar objetivo, nivel, variedad, audiencia, vínculos de soluciones/variantes o rúbricas exige nueva revisión vinculada al contexto. Los registros de revisión incluyen ese contexto para evitar reutilización indebida. Un cambio de permiso exige nueva comprobación de evidencia; no se infiere de la revisión lingüística.
- Versionar el esquema aparte del paquete: parche para aclaraciones/correcciones compatibles; menor para ampliaciones aditivas optativas con lectores actualizados; mayor para cambios de significado, campos obligatorios nuevos o retirada de campos/valores. Publicar esquema y matriz de compatibilidad por versión, con pruebas válidas/negativas y documentación de migración.
- El lector 1.0.0 acepta **solo 1.0.0**. Incluso una versión menor futura se rechaza hasta actualizar el lector y ejecutar sus casos. No ignorar campos desconocidos de permisos ni bajar de versión silenciosamente. La igualdad estricta prioriza seguridad frente a extensibilidad prematura.
- Una migración futura debe ser explícita, preservar paquete/versión/hash originales, registrar transformador y mapa de IDs/versiones y mantener la evidencia anterior como histórica. Si cambia contenido o significado, la evidencia anterior no aprueba el resultado transformado. Conservar intentos históricos ligados al ejercicio antiguo corresponde a B10/B16, no se implementa aquí.

El detector aislado no puede saber si ya existe en otro catálogo el mismo ID/versión con bytes distintos. Esa inmutabilidad global y las retiradas son obligaciones del futuro repositorio/importador, con pruebas propias; no se crea persistencia en B09.

## Comprobaciones y cierre

Evidencia automatizada: `python -m unittest discover -s contenido_b09 -v`, `python contenido_b09/check_b09.py` y CLI del piloto con salida 2 esperada. Resultado y recuento en [JSON B09](../contenido_b09/COMPROBACIONES_B09.json). Revisión documental: enlaces locales de los documentos modificados, coherencia B09→B10, `git diff --check` y ausencia de cambios en `prototipo_b07n` respecto a `7deb5ca`. No se repiten pruebas B07.N ni se miden dispositivos, importación o eficacia educativa.

Resultado observado: **28/28 métodos de prueba PASS, sin errores, fallos ni omisiones**; piloto `quarantined` con salida 2. Revisión de **16 Markdown y 132 enlaces/anclas locales**, sin destinos ni anclas ausentes; `git diff --check` sin errores y `git diff --exit-code 7deb5ca -- prototipo_b07n` sin diferencias. B08.N conserva su documento histórico sin reescribirlo como trabajo B09; backlog, roadmap y handoff reflejan el estado actual. No se han creado commit, push ni merge de B09.

No se implementan persistencia, importación en aplicación, motor de ejercicios, curso A1, B10 ni tareas posteriores. No hay merge de esta rama. Publicación y aprobación educativa siguen bloqueadas hasta resolver evidencia de derechos/revisión; B09 termina por cumplir el diseño, los ejemplos y la validación del contrato.

## Integración posterior B12 — 04/12/2026

[ContentRepository Kotlin y cuerpos ejecutables 1.0.0](B12_LECCION_A1.md) resuelven el bloqueo de importador de B11 para el perfil textual `consult`/práctica. Se conserva sin modificar el esquema/bytes/piloto histórico B09. Su validador Python continúa siendo referencia editorial; no ejecuta los cuerpos nuevos. El lector Kotlin comprueba el esquema B09 congelado más cuerpos, integridad, grafo y autoridad externa antes de instalar una instantánea completa. Perfil con medios/transcripciones no soportado: rechazo; banco reservado: cuarentena, sin mostrarlo en práctica.

El [piloto B12](../contenido_b12/README.md) es distinto, con 21 artefactos propios; sigue `draft`/`quarantined`, sin permisos ni revisión competente reales. El productor de `EvaluationEvidence` exige además dictamen externo sobre el fingerprint íntegro B11. Un registro hipotético de test no se incorpora al paquete ni se presenta como aprobación. El anfitrión protege y proporciona la autoridad por API; no hay PKI ni verificación automática de la competencia del revisor.


## Perfil local de medios B13 — 04/12/2026

El esquema editorial 1.0.0 no cambia. El lector Kotlin permite exclusivamente `kind=media`, path `.wav`, `media.mime=audio/wav`, origen `human` o `synthetic`, transcripción `null` y relaciones salientes vacías. Cabecera WAV fija de 44 bytes RIFF/PCM16 mono16k, 1 ms–30 s, máximo 960044 bytes; se rechazan otros formatos/chunks. Las unidades y ejercicios enlazan mediante relaciones `media`; los cuerpos de texto siguen 1.0.0. No hay perfil de transcripciones ni descarga.

Se exige admisión completa B12 y las mismas comprobaciones de ruta/tipo/tamaño/hash, derechos `consult`, revisión externa y versiones. Audio humano requiere además consentimiento en autoridad externa ligado al paquete/artefacto/versiones/hash; una referencia declarada no constituye evidencia. Lectura y reanudación renuevan autoridad, y solo exponen medios enlazados a la unidad. [Contrato y límites B13](B13_AUDIO.md). Los pilotos existentes no se modifican ni aprueban.

## Perfil reservado B18 — 05/12/2026

La separación ya cuenta con un repositorio/capacidad de admisión y sesión distintos del estudio. Reutiliza evidencia externa B09/B12/B11; unidad reservada con items, task_id/context_id y referencias exactas, sin pasos de práctica. Dos particiones emparejadas, control de duplicados en ambas direcciones y entre versiones. No pasa al catálogo de práctica, vocabulario, RAG, índices, entrenamiento ni ZIP personal. [Perfil, límites, autoridad y contaminación B18](B18_EVALUACIONES_RESERVADAS.md). No hay banco real aprobado; los pilotos siguen en cuarentena.

## Práctica personal contrastada B20 — autorización posterior

Se conserva el esquema/manifiesto B09 1.0.0, su CLI y el constructor estricto: no se añaden campos ni se declaran `validated` revisiones inexistentes. La nueva unidad mantiene nivel `proposed`, revisiones `pending` y personas/fechas de revisión nulas; la CLI estricta la conserva en cuarentena. Su admisión de práctica personal es una capacidad anfitriona distinta, `DirectoryContentRepository.personalPractice`, y devuelve `AdmissionBasis.SOURCE_CHECKED_PERSONAL` en lugar de `PROFESSIONAL_REVIEW`.

Requiere concesión externa `PersonalPracticeGrant` sobre identidad y hash exacto del manifiesto, todos los registros de derechos B09 coincidentes y un dossier de correcciones por fingerprint completo. No basta una marca dentro del paquete. El perfil se limita a lectura y texto; no admite medios, no evita retiradas ni invalidez estructural y no permite reutilizar la concesión sobre otros bytes/objetivos/paquetes. En el arranque Windows, `PersonalPracticeCatalog` acepta exclusivamente originales incorporados a recursos y un dossier cuyos hashes están fijados en código; cubre cada solución/variante con fuente y fundamento. Procedencia IA y revisión de despliegue no expuesta se reconocen explícitamente para esta concesión, sin fingir completarlas profesionalmente. El permiso privado de consulta por artefacto sigue siendo obligatorio.

No crea registros `reviews`/`DefinitionReview`. La traza personal tiene `evidence=null` y sección `source_practice`; no es evidencia competente para B17/B19 ni reservada. Se permiten solo negativas enumeradas y justificadas; no coincidencia desconocida, orden alternativo o interpretación libre ⇒ `needs_review`. El constructor reservado no recibe esta capacidad y sigue exigiendo su aprobación íntegra. B09/B12 históricos sin cambios. [Unidad y expediente](../contenido_personal_b20/README.md).

## B28 · separación de paquetes locales (07/12/2026)

La variante pública de prueba no incorpora manifiestos didácticos: B20 solo acredita uso personal; B09/B12 siguen en cuarentena y reservado/fixtures quedan fuera. También se excluyen textos privados incrustados B22/B23/B24/B25. El catálogo vacío se explica sin sustituirlo por ejemplos de test. No se modifica este contrato ni se crean revisiones/permisos. [Auditoría del payload real](../prototipo_b07n/evidencias/b28/RESULTADOS.md).

## B32 — varios originales personales (07/12/2026)

Windows/Android comparten ahora la verificación de una lista cerrada de pins externos al paquete. B20 y B32 tienen cada uno una PersonalPracticeGrant sobre su identidad/hash, dossier y derechos exactos; un fallo no admite ni retira el otro. Revisiones pending y nivel proposed permanecen. La vía estricta/reservada y B28 no reciben esta capacidad. [Expediente B32](../contenido_personal_b32/README.md).
