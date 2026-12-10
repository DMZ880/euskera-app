# Transferencia principal a Codex

## Prioridad vigente: curso personal A1 → A2 · 08/12/2026

La petición posterior del usuario sustituye el orden C01–C12 y la meta B1/B2 para esta versión. Tutor IA, conversación IA, ASR/TTS, sincronización y aceptación multidispositivo salen del alcance y no bloquean el cierre. Reutilizar la base; siguiente incremento: **Lugares y servicios**, con correcciones contrastadas, vocabulario, transferencia y progreso. [Decisión, supuestos y estimación](DECISIONS.md#cambio-de-rumbo-personal-a1--a2--08122026). Los apartados siguientes son antecedentes: no reactivar sus tareas excluidas ni repetir la auditoría.

## Continuidad vigente y cierre efectivo · 08/12/2026

Leer primero el [informe de continuidad y cierre](INFORME_CONTINUIDAD_CIERRE_2026-12-08.md). Base local comprobada `ac3bc01`, entrega personal 0.3.0; D05 ya está en commit. El informe actualiza el orden de trabajo, conserva D01–D18/T01–T30 y fija C01–C12 con salidas verificables. Siguiente tarea: **C01, copias nativas y actualización**; activar C02 físico cuando haya equipo y continuar C03/C04 para conectar un tutor real sin encadenar más infraestructura o lecturas. Una sola tarea activa, recorrido normal, recuperación, prueba pertinente y paquete identificado. No repetir auditoría general ni desarrollar D05 otra vez. El proyecto completo sigue pendiente; los apartados siguientes son el historial y sus evidencias.

## Desarrollo D04/D05 · 08/12/2026

Se retoma el informe de la conversación «Auditar y finalizar la aplicación» desde `a900ec5`, rama `fix/experiencia-estudio-windows`. Unidad original **Nombre y residencia**, siete actividades y tres expresiones de vocabulario, integrada mediante pin independiente en Windows/Android. B20/B32 y datos SQLite4/ZIP2 permanecen compatibles. [Secuencia y límites](../contenido_personal_d05/SECUENCIA.md), [pruebas/paquetes y siguiente acción](../prototipo_b07n/evidencias/d05/RESULTADOS.md). Entrega personal 0.3.0. No reiniciar auditoría general; continuar D06/D07 y siguientes unidades de D10 sin presentar tutor, voz o LAN como implementados.

## Reanudación vigente después de la experiencia 0.2.0 · 07/12/2026

Base `6fa0364`, rama `fix/experiencia-estudio-windows`, PR #31 en borrador al cierre anterior. [Informe y plan operativo solicitado por el usuario](INFORME_PLAN_DESARROLLO_2026-12-07.md): pendientes completos, D01–D18, cronograma del 08/12 y prueba estricta T01–T30. Continuar por su sección 7.2; conservar requisitos abiertos y resultados previos, sin repetir la revisión integral de ramas ni iniciar otro rediseño general. Las restricciones y estados de los encargos históricos de debajo se interpretan con sus fechas y con la autorización de desarrollo vigente.

## B26 · 06/12/2026

Motor compartido de sincronización por eventos implementado y probado por separado del transporte: dos perfiles locales, intentos/checkpoints B12/B20, tarjetas B14, valoraciones/políticas B15; IDs persistentes, Lamport, lotes limitados, cursores contiguos, acuse tras commit, reintento/reapertura, ediciones deterministas y tombstones terminales. SQLite 4 con copia/migración/rollback; B16 permanece manual ZIP2/snapshot lógico3 y conserva borrados sin transportar pares. [Contrato](B26_SYNC_EVENTOS.md), [evidencia y recorrido corto](../prototipo_b07n/evidencias/b26/RESULTADOS.md). Rama preparada p4/b26-sync-eventos-lan, base exacta cde8cfce77746cc20bbd350998d6542bb6ea59d3, sin fetch/commit/push/PR/merge.

LAN deshabilitada: faltan TLS/pinning/pairing y cliente/Keystore Android verificados. No se expone B21 ni se presenta PC↔Moto. Merge B25 conserva aceptación parcial de emulador; G7/G8 y 57 casos físicos B13 siguen abiertos. Sin B27, nube, IA o rediseño.

**B24 · 06/12/2026:** registro acotado de errores confirmados desde el hueco B20 gap-ni (respuesta user exacta zara): fragmento/corrección/motivo/fuentes, propuesta pendiente, confirmación personal explícita, repaso con FSRS B15 intacto y retractación terminal. No es revisión profesional. Cola separada de vocabulario, historial conservado, retirada efectiva B19/B17; variantes/dudas/ASR y B23 excluidos. Eventos b24-1 sin DDL o formato ZIP nuevo, respaldos idempotentes y recuperación/conflictos probados. [Contrato/uso](B24_ERRORES_CONFIRMADOS.md), [resultados y límites](../prototipo_b07n/evidencias/b24/RESULTADOS.md), [checkpoint primer recorrido útil](../prototipo_b07n/evidencias/b24/REANUDAR.md). R13/G5/Moto abiertos, 57 físicos B13 NOT_RUN; sin B25/audio/generativo/piloto/commit/push/PR/merge. Copia/rama autorizadas conservadas, sin fetch.

**B23 · 06/12/2026:** fallback **Práctica guiada por turnos** desde B20: cuatro pasos con texto abierto, consignas preescritas explícitas y selección de propuestas, contexto textual completo y consulta B22 con ayuda final de turno/sesión/ninguna (defecto sesión). Sin proveedor, interpretación, corrección, persistencia ni voz; reproductor/grabadora intactos. [Contrato/uso](B23_PRACTICA_POR_TURNOS.md), [comandos/resultados](../prototipo_b07n/evidencias/b23/RESULTADOS.md), [checkpoint](../prototipo_b07n/evidencias/b23/REANUDAR.md). B06/B08.IA/G5/R12 abiertos; 57 físicos B13 NOT_RUN. Sin B24/sync/rediseño/piloto/commit/push/PR/merge.

**B22 · 06/12/2026:** consulta guiada local desde la unidad B20, sin modelo aprobado ni cliente del gateway B21. Seis fichas originales con búsqueda es/eu, fuentes exactas abribles y supported/uncertain/abstain; selección explícita y sin corrección libre. Sin profesional externo ni cierre de B04/B08.IA/G2/G3. [Uso/contrato](B22_CONSULTA_GUIADA.md), [fuentes/permisos](../prototipo_b07n/evidencias/b22/FUENTES.md), [resultados](../prototipo_b07n/evidencias/b22/RESULTADOS.md), [reanudación](../prototipo_b07n/evidencias/b22/REANUDAR.md). Rama preparada `p3/b22-tutor-citas-abstencion` desde merge B21 `6f9247b…`; cambios sin commit/push/PR/merge. No se inicia el piloto de cuatro semanas.

**Actualización B21 · 05/12/2026:** gateway/autenticación Windows localhost con servicio **SIMULADO**, sin modelos B08.IA aprobados. Bloque localhost/B20 apagado completado antes de pairing; código efímero/confirmación local, DPAPI, rotación y revocación persistente: 20/20 pruebas HTTP/DPAPI, 190/190 JVM y ambos recorridos Windows PASS. APK/Kotlin de instrumentación/lint Android compilan; ejecución Android/Moto NOT_RUN. LAN rechazada y no validada, sin cliente Android/Keystore ni sync. [Contrato y uso](../prototipo_b07n/gateway_b21/README.md), [resultados y reanudación](../prototipo_b07n/evidencias/b21/RESULTADOS.md). Rama `p3/b21-gateway-personal` en base `227f34a…`; cambios sin commit/push/PR/merge. B20 sin piloto de cuatro semanas iniciado. Esta actualización prevalece sobre descripciones históricas de ausencia de B21, sin aprobar modelos ni aceptación móvil.

Actualizado: 03/12/2026. Investigación inicial del 02/12/2026, incluido el apartado 26. **B07.N cerrado/mergeado; B08.N completado: continuar con alcance reducido.** Existe prototipo técnico; el producto educativo sigue pendiente. Fuente vigente: [DECISION_B08_N](DECISION_B08_N.md).

**B09 completado en diseño y validación de referencia** en `47a3578`, integrado en `origin/main` `bc6c766`. [Contrato 1.0.0 y límites](CONTENT_MANIFEST.md), [pruebas y piloto](../contenido_b09/README.md). El piloto queda en cuarentena, con titularidad/licencia y revisión competente pendientes. **B10 implementado en alcance mínimo**, base `bd448e0`, sin merge: eventos educativos, replay, migración aditiva a SQLite v2 y copia consistente. [Resultados B10](B10_EVENTOS_MIGRACIONES.md): 9 pruebas B10 + 8 regresión JVM PASS Windows, compilación Android PASS; ejecución Android/Moto y aceptación global pendientes. **B11 implementado como núcleo técnico** en `p1/b11-evaluacion-determinista` desde B10, sin merge. [Reglas, resultados y dependencias bloqueadas](B11_EVALUACION_DETERMINISTA.md): 28 B11 y 45 total JVM Windows PASS, compilación Android PASS, ejecución Android NOT_RUN. Faltan importador/cuerpos B09 ejecutables completos y revisión/admisión real para integración de contenido; no se simulan. R03 de producto, R07/NF02/G7/G8 no se declaran completos. No volver a B07.N ni iniciar puntos posteriores sin encargo.

## Qué se pretende
Aplicación instalable Windows/Android que organice aprendizaje intensivo de euskera desde cero, con profundidad gramatical, tareas comunicativas, adaptación, repaso, tutor y conversación libre por voz. Uso personal primero; publicación posible. Coste recurrente de servicios contratados: 0 €. B1 funcional en doce meses como meta educativa, B2 condicionado.

## Conclusión que debes conservar
GO para validación experimental y núcleo offline. Candidatos concretos eu justifican ensayar tutor y cascada oral, pero no están aprobados como docentes. Pronunciación fonética precisa, IA móvil autónoma y paridad con ChatGPT Voice no son promesas demostradas.

El usuario autorizó y cerró B07.N; hay fuentes, dependencias fijadas y resultados de un spike Windows/Android mergeados en `2a627fa`. B08.N se integró mediante PR #2 en `7deb5ca`. El encargo B09 autoriza solo el contrato editorial, sus ejemplos y validaciones, sin implementar aplicación ni B10. Las capacidades IA no se aceptan por el éxito del núcleo y no son requisito de B09.

## Qué se investigó
Prompt ampliado recuperado íntegro, plan/informe previo, inventario de carpeta, contenido real de PDF y solucionarios por muestras, medios y GPU. Fuentes oficiales de currículo/norma, modelos y licencias, papers de Latxa y CAPT eu, escritura HABE–HiTZ C1, runtimes y plataformas. [SOURCES](../SOURCES.md) registra accesos y límites.

Hallazgo que evita un error futuro: UT-02_Componentes_Interfaz_de_Usuario.pdf es en realidad Gramatika eta ariketak I. Los dos libros son refuerzo y no están autorizados aquí para redistribuir. Los medios son una parte de AISA1. No hay un curso digital A1–B2 ya preparado.

## Lectura necesaria
1. [Informe](../INFORME_VIABILIDAD.md) y [matriz](../MATRIZ_VIABILIDAD.md).
2. [AGENTS](../AGENTS.md), [REQUIREMENTS](REQUIREMENTS.md), [DECISIONS](DECISIONS.md).
3. [PEDAGOGY](PEDAGOGY.md), [EDUCATIONAL_RESOURCES](EDUCATIONAL_RESOURCES.md).
4. [ARCHITECTURE](ARCHITECTURE.md), [TECH_STACK](TECH_STACK.md), [DATA_MODEL](DATA_MODEL.md).
5. [AI_AND_VOICE](AI_AND_VOICE.md), [TESTING](TESTING.md), [SECURITY_AND_PRIVACY](SECURITY_AND_PRIVACY.md).
6. [UI_UX](UI_UX.md), [ROADMAP](ROADMAP.md), [BACKLOG](BACKLOG.md), [RISKS](RISKS.md).

## Decisiones justificadas
Núcleo offline; arquitectura híbrida con PC propio; progreso por eventos; contenido propio/licenciado; separación dominio/IA; repaso convencional; práctica de grabación sin nota fonética falsa; evaluación por destreza sin certificado. B08.N mantiene Kotlin/Compose y AndroidX sqlite-bundled 2.7.1 en el ámbito probado por B07.N; no hay causa para cambiar framework. Versiones y límites en la decisión.

## Límites que debe conservar el siguiente encargo

- PASS: stack Windows y compilación Android; persistencia/migración SQLite, Unicode y 12 escenarios de respaldo en Windows; audio/permisos automatizados 0.1.1 en emulador. [Matriz completa y JSON enlazados](DECISION_B08_N.md#evaluación-por-área-y-ámbito).
- No extrapolar a Moto: faltan evidencias físicas 0.1.1 y baterías Android completas. El uso comunicado de 0.1.0 y sus tonos audibles sí se conserva; la grabación inaudible es resultado histórico de esa versión.
- FAIL concreto: UI solo 1× y lint de exportación API26 con minSdk23. Captura física, paridad Android y exportación API23–25 restringidas para aceptación; seguimientos acotados B13/B16/B25, sin reabrir B07.N ni bloquear B09.
- IA, rendimiento integrado, modelos, revisión lingüística y permisos editoriales siguen sus gates propios. No convertir ausencia de evidencia en PASS ni resultados aprobados en pendientes.

## Resultado B09 y alcance implementado B10

El manifiesto editorial 1.0.0 define metadatos por artefacto, referencias/versiones/hashes, acciones, revisión y gates de evidencia externa al paquete. La referencia offline acepta un candidato hipotético de test y rechaza/cuarentena los casos inválidos. El piloto contiene solo textos nuevos de demostración, sin materiales originales del usuario, y no está aprobado para estudio o distribución. No hay unidad A1 completa, importador, motor ni persistencia nuevos.

B10 se desarrolla en una rama posterior a B09 con autorización explícita del usuario. [Alcance y evidencia](B10_EVENTOS_MIGRACIONES.md): puerto separado de UI/red, eventos de intento/repaso, procedencia de resultados y payloads originales; copia SQLite de BD y migración transaccional v1→v2 sin reinterpretar fixtures. ZIP técnico v1 bloqueado si omitiría eventos educativos. Quedan aceptación de ejecución Android y formato portátil/medios B16, sin adelantar B11 ni otros puntos. Preservar el [contrato y límites B09](CONTENT_MANIFEST.md) y el [plan vigente](../revision_ingenieria_2026-12-02/PLAN_FASE_0.md). B08.N continúa con alcance reducido, sin cerrar todo P0 ni conceder permisos editoriales.

## Restricciones innegociables
No API de pago ni suscripción obligatoria. No Plus como API. No copiar libros/Elhuyar/AISA como si fueran dominio público. No acceso remoto abierto por defecto. No confundir ASR con fonética. No decir B1 porque hay un contador. No usar evaluaciones C1 como prueba de calidad A1–B2. No depender de esta conversación: anotar toda decisión y evidencia nueva en el paquete.

## Orden de implementación posterior
P0.N/B08.N→P1→P2; P3 exige además gates IA propios; P4 conserva los gates pertinentes; P5 tras derechos y piloto. Android tiene spike temprano. Mantener plan de estudio en paralelo. Estimación global y exclusiones en ROADMAP; no prometer fecha de entrega sin descomponer tareas y conocer dedicación.

## Criterio de salida hacia producto
Una unidad completa que enseñe algo verificable, conserve progreso, funcione offline y admita feedback honesto vale más que una demo de muchas funciones sin revisión. La aprobación técnica exige pruebas y las funciones lingüísticas exigen evaluación específica eu, no solo compilación.


## Actualización vigente B12 — 04/12/2026

Rama `p1/b12-leccion-a1` desde `main` local `3a0460f` con B09/B10/B11 y CI presentes; fetch remoto falló y no se copian otras ramas. **B12 parcialmente implementado, aceptación pedagógica bloqueada.** [Alcance, contrato y pruebas](B12_LECCION_A1.md): importador/cuerpos Kotlin resuelven los bloqueos técnicos B11, catálogo de texto admitido, recorrido/evaluación/eventos/progreso integrados y panel Compose mínimo. No modifica SQLite 2 ni reglas B11. Autoridad vacía por defecto, importación editorial por API del anfitrión; ningún registro real de aprobaciones inventado. Piloto de 21 artefactos/5 ejercicios/7 pasos propio generado IA sigue en cuarentena, sin revisión/derechos/input humano resueltos. R02/R04/P1/G7/G8 y ejecución Android/Moto completos no se cierran. Sin merge ni inicio de B13 u otras funciones excluidas. Esta actualización prevalece sobre la descripción histórica de dependencias de integración aún inexistentes en la entrega B11.

## B28 · entrega local (07/12/2026)

MSI/APK0.28.1 de prueba preparados y auditados en `p5/b28-licencias-instaladores`, base `bb504a4` (merge B27); sin commit/push/PR/merge/publicación. Catálogo público vacío: contenido B20 y textos privados derivados excluidos solo de esa audiencia. [Paquetes, cómo probar, SHA, licencias y resultados](../prototipo_b07n/evidencias/b28/RESULTADOS.md). Firma/términos finales pendientes; lectores/Moto/G7/G8/B13 físico/LAN B26 y piloto siguen abiertos. No se inicia B29.
