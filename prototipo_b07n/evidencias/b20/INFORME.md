Bloqueado

Faltan una unidad de práctica autorizada y revisada y muestras reservadas nuevas. La acción inmediata es obtener autoría y revisión competente del lote mínimo descrito abajo, con evidencia por artefacto. No iniciar el calendario ni repetir la demo sintética.

05/12/2026, Europe/Madrid. Piloto **no iniciado**: 0 participantes observados, 0 semanas, sin muestra inicial ni resultados de aprendizaje. Preparación documental B20; no aceptación del piloto ni cierre de R15.

## Base y comprobación real

Ruta `C:/Users/USUARIO/Documents/Euskera/EUSKERA_PAQUETE_REVISADO_CODEX`; rama `p2/b20-piloto-cuatro-semanas`; HEAD y base autorizada `ae4bd4f1ccf2db9f92e554d7d581979578f4f856`. Árbol inicialmente limpio; ancestro comprobado con salida 0. No había trabajo B20 previo. Sin fetch, cambio de copia, recreación de rama, acceso a BD personal, contactos externos, commit, push, PR ni merge.

Se revisaron AGENTS, HANDOFF, informe/matriz, B20, R15/F37–F40, pedagogía, manifiesto y contratos/evidencias B12/B14/B16/B18/B19. Los enlaces históricos de AGENTS a HANDOFF/PEDAGOGY se resolvieron en `documentacion_tecnica`; el informe está en la raíz del repositorio.

Inventario versionado y fuentes predeterminadas, no una inspección de posibles materiales privados fuera del repo:

| Candidato / capacidad | Evidencia verificable hoy | Uso en piloto real |
|---|---|---|
| `euskera.demo.saludo` 1.0.0, B09 | 5 artefactos, draft/proposed; todos con derechos y revisión pending, sin revisor | Ninguno. Cuarentena; ejemplo de contrato |
| `euskera.demo.presentarse` 1.0.0, B12 | 21 artefactos, 7 pasos/5 ejercicios; procedencia IA incompleta, derechos y revisión pending, sin revisor; sin input humano aprobado | Ninguno. Cuarentena; no es unidad utilizable |
| Banco reservado real | Ningún manifiesto reservado ni registro real de autoridad en el inventario versionado | 0 muestras aprobadas por cualquier destreza |
| B18 lectura | Formato cerrado con autoridad y DefinitionReview exigidos; probado con fixtures | Medición posible cuando exista banco revisado; hoy vacío |
| B18 escritura | Siempre needs_review; no conserva producción ni admite dictamen humano posterior | No permite medir mejora escrita con el recorrido actual |
| Escucha, expresión e interacción oral | Sin perfil reservado admitido; etiqueta de objetivo no demuestra ejecución oral | Sin medición; B13 físico conserva 57 NOT_RUN |
| B19 | Tiempo de interacción, recuerdo B15 autorreportado y resumen B18 separados | Útil para uso/cobertura; no demuestra aprendizaje por sí solo |

Los 26 artefactos conservan tamaños/hashes correctos: integridad no concede derechos ni revisión. Se ejecutó de nuevo la CLI B09 sobre ambos pilotos: **quarantined, salida 2**. [Inventario y comprobaciones](COMPROBACIONES_B20.json), diagnósticos [B09](B09_QUARANTINE.json) y [B12](B12_QUARANTINE.json). La CLI no valida los cuerpos Kotlin B12/B18.

## Lote mínimo para desbloquear

Propuesta editorial, **sin textos redactados ni aprobaciones atribuidas**. Autor/a de material y docente o hablante competente de euskara batua con competencia pedagógica A1 documentada: roles por cubrir, nadie designado/contactado. El participante no debe preparar ni leer el banco reservado. El operador técnico registra únicamente comprobaciones humanas reales.

| Entrega | Mínimo concreto | Revisión y evidencia que deben quedar |
|---|---|---|
| Una unidad nueva de práctica: «Presentaciones y datos de un encuentro» (título de trabajo) | Input escrito humano; identificar interlocutor/nombre, origen o lugar, y hora/lugar de un encuentro. Situación, input, 8 tareas guiadas distintas, 2 producciones abiertas y 2 reutilizaciones; 14 pasos, 12 ejercicios. 10 entradas de vocabulario contextualizadas si se usa B15 | Adecuación al principiante, descriptores/objetivos, variedad, explicaciones, carga para cuatro semanas, respuestas completas, variantes/contextos, reglas y rúbricas; evitar que distintas actividades solo pidan el mismo saludo. Producciones abiertas siguen pendientes en la app |
| A inicial, B final inmediata, C diferida | 5 tareas de lectura cerrada nuevas por bloque: distribución común de objetivos 2/2/1 y dificultad comparable, textos y datos distintos | Dictamen de equivalencia de formas por el revisor, comprensión del mensaje frente a copia literal; ninguna tarea practicada ni pregunta pública |
| T transferencia diferida | 5 tareas de lectura cerrada; mismos objetivos 2/2/1, situación/interlocutores y contexto comunicativo no vistos en práctica ni en A/B/C | Dictamen explícito de qué cambia y por qué exige aplicar lo aprendido; no basta renombrar personas o cambiar IDs |
| Paquetes y autoridad | Práctica y banco separados; 4 unidades reservadas de 5 ítems cada una, identidades estables task_id/context_id; reservar suplentes si se desea poder sustituir una filtración | B09 por cada unidad, ejercicio, solución, variantes y rúbrica: procedencia completa, titular/permiso consult y adapt_private cuando corresponda, alcance privado, texto de licencia/permiso y referencia. Revisor/competencia/consentimiento, fecha y dictamen ligados a paquete/versión/hash/objetivos/destreza/audience; DefinitionReview del fingerprint completo B11 |

El lote reservado de 20 tareas y 4 unidades cabe en 84 artefactos con solución/variantes/rúbrica individuales, por debajo del máximo B09 de 100. No se crea aquí. Una reserva suplente exige su propia revisión y puede ir en otro paquete. El mínimo no permite reemplazos improvisados: si se contamina una forma sin suplente aprobado, se bloquea esa comparación.

El revisor auditará exposición fuera de la app, paráfrasis y reutilización de fragmentos entre práctica/banco y versiones. Guardar matriz de separación, mapeo de formas y dictamen en expediente privado. El participante solo ve IDs opacos y el bloque al administrarlo. No poner preguntas, claves, rúbricas, documentos personales o autoridad en este directorio de evidencias, notas de práctica, RAG, tarjetas ni ZIP B16. Los pilotos B09/B12 y sus bytes/estados permanecen intactos.

## Condiciones técnicas antes del día 0

1. **Conectar el material real al anfitrión.** `desktop/.../Main.kt` llama `runDesktop(home)` sin repositorios; `shared/.../App.kt` crea ambos con autoridad vacía. No existe cargador de autoridad editorial real ni importación de alumno en UI. Copiar paquetes al perfil no los habilita. Con el expediente resuelto, el mantenedor debe suministrar `ContentAuthority.current()` real y renovable a `DirectoryContentRepository` y `ReservedAssessmentRepository`, emparejar los catálogos, importar por sus APIs y pasar ambas capacidades al anfitrión. Registrar admisiones, build y rutas privadas; nunca sustituirlo por autoridad de tests. Es un bloqueo de despliegue pendiente, no una capacidad lista por defecto.
2. **Comprobar el recorrido real admitido**, reapertura con la misma autoridad y ausencia del banco en práctica. La prueba de puesta en marcha no abrirá A/B/C/T: una exposición consume novedad. Si requiere ajuste de código, limitarlo al cableado, probarlo y ejecutar el smoke Windows existente antes del día 0. No se implementa un cargador genérico sin material/evidencia que conectar en esta tarea.
3. **Ensayar el resguardo completo y la recuperación aislada** del perfil real según el protocolo. B16 no garantiza capacidad suficiente para el ritmo previsto; los registros y la autoridad se preservan además por separado. Ensayo pendiente, no se afirma realizado.
4. **Congelar protocolo, material y medición inicial válida.** Fechas de inicio/final siguen sin asignar. Si A no cumple los criterios, corregir la causa y usar otra forma aprobada no vista antes de comenzar.

El alcance mínimo propuesto es **Windows personal y lectura**, con producción escrita como práctica pendiente. Se explicita la reducción respecto a la evaluación de cinco destrezas de PEDAGOGY: no cierra B12/B18 pedagógicos completos ni R15/F37–F40, curso A1 o nivel. Un piloto integral continúa bloqueado también por contenido y medición de escucha/oral y revisión de producciones.

## Entrega y comprobación

[Protocolo ejecutable y resguardo](PROTOCOLO.md), [plantilla vacía](REGISTRO.md). Solo documentación y evidencia de auditoría; sin nueva función, demo, instrumentación ni formato. El [smoke Windows B19](../b19/UI_RESULT.txt) conserva su PASS histórico; fuentes, pruebas, workflows y evidencias B13/B19 sin diff frente a la base. No se reejecutó ni se presenta como prueba nueva B20. Históricos: 180/180 JVM B19 y compilación/lint Android PASS; ejecución Android/Moto y eficacia siguen sin medir.
