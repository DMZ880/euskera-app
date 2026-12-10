# Backlog concreto para desarrollo posterior

## Orden vigente: contenido personal A1 → A2 · 08/12/2026

Primero **Lugares y servicios** (6–10 h estimadas); después números/horas y compra sencilla, reajustando por tiempo real. Cada bloque deja una unidad estudiable con soluciones contrastadas, transferencia, vocabulario y progreso recuperable. Corregir fallos de estudio/datos cuando se reproduzcan. Se retiran del trabajo actual C03–C08/D13–D16 y los gates exclusivos de IA, voz generada, sync o aceptación multidispositivo. C01/copias se conserva acotado a la entrega usada; no constituye una fase general previa a ampliar el curso. [Decisión vigente](DECISIONS.md#cambio-de-rumbo-personal-a1--a2--08122026). El orden de abajo es histórico y no prevalece.

## Orden vigente para terminar · 08/12/2026

Ejecutar el [informe de continuidad y cierre, C01–C12](INFORME_CONTINUIDAD_CIERRE_2026-12-08.md#7-línea-de-desarrollo-hasta-el-cierre). Primero C01 copias nativas/actualización y aceptación física C02 cuando sea posible; después conectar tutor real C03/C04, voz C05/C06 y PC–Moto seguro C07/C08, con contenido/cobertura y aceptación final C09–C12. Una tarea activa; no contar contratos, simuladores o compilaciones como prestaciones terminadas. D04/D05 ya están integrados en `ac3bc01`. Este orden prevalece sobre los «siguientes bloques» históricos de debajo, sin eliminar requisitos ni gates pendientes.

## Delta D04/D05 · 08/12/2026

Mapa inicial y unidad **Nombre y residencia** incorporados: [cobertura, prerrequisitos y siguiente candidata](../contenido_personal_d05/SECUENCIA.md). Siete actividades, tres expresiones para repaso y producción/transferencia con límites visibles; A1 propuesto. [Resultados y defectos abiertos](../prototipo_b07n/evidencias/d05/RESULTADOS.md). La admisión personal y los recorridos no cierran revisión pedagógica independiente ni aceptación física. Siguiente trabajo: D06 físico cuando esté disponible, D07 copias nativas/actualización y D10 lugares con input contrastado; D13–D16 conservan sus salidas del informe original.

## Plan operativo vigente solicitado el 07/12/2026

Usar [INFORME_PLAN_DESARROLLO](INFORME_PLAN_DESARROLLO_2026-12-07.md): tareas D01–D18, secuencia de trabajo, cronograma del 08/12 y aceptación T01–T30. Siguiente bloque: baseline, mapa de primera secuencia y una unidad nueva contrastada e integrada, corrigiendo los bloqueos de uso que aparezcan. La navegación 0.2.0 ya está implementada; no reiniciar otro rediseño general. Las entradas Bxx siguientes conservan el historial y sus evidencias; no equivalen a producto terminado.

## Prioridad de producto vigente · 07/12/2026

El encargo actual exige una entrega utilizable y comprobada para el 08/12 por la tarde. Se trabaja en la rama `fix/experiencia-estudio-windows`, con el árbol de B32 ya integrado en main, sobre catálogo/navegación/interfaz/entrega personal y validación estricta. [Auditoría y prioridades concretas](AUDITORIA_ENTREGA_2026-12-07.md) · [resultados](../prototipo_b07n/evidencias/ux/RESULTADOS.md). No declarar terminado el conjunto por tener Bxx integrados: siguen abiertos la suficiencia de contenido R15, tutor/voz/corrección libre, sync por red y aceptación física/lectores. Las restricciones de encargos anteriores se conservan como historia, sin frenar este encargo autorizado.

**Seguimiento B13 · 04/12/2026, cierre técnico:** Windows implementa 0,75×/1×/1,25× con altura fija mediante WSOLA; PASS digital de duración/tono. Instrumentación Android y aceptación física siguen BLOCKED. [B13](B13_AUDIO.md).

**Actualización 04/12/2026:** B12 parcialmente implementado; integración técnica de contenido y recorrido disponibles, piloto A1 en cuarentena y aceptación pedagógica bloqueada. Los resultados del 03/12 que siguen son históricos; estado y límites actuales en [B12](B12_LECCION_A1.md).

**Estado al 03/12/2026:** B07.N cerrado y mergeado; B08.N completado con decisión de **continuar con alcance reducido**; **B09 completado en diseño y validación de referencia**. **B10 implementado en alcance mínimo, con validación parcial Windows y compilación Android; aceptación de ejecución Android pendiente. B11 implementado como núcleo técnico, probado JVM Windows y compilado Android; integración con contenido real bloqueada y ejecución Android pendiente.** No se cierran R03 de producto, R07/NF02 ni G7/G8 completos. [Resultados B11](B11_EVALUACION_DETERMINISTA.md), [resultados B10](B10_EVENTOS_MIGRACIONES.md), [manifiesto B09](CONTENT_MANIFEST.md), [decisión B08.N](DECISION_B08_N.md), [plan vigente](../revision_ingenieria_2026-12-02/PLAN_FASE_0.md). IA y puntos posteriores fuera de este encargo.

Estimaciones S/M/L/XL = baja/media/alta/muy alta complejidad relativa; horas P0 orientativas sumadas dentro del rango ROADMAP. Las tareas posteriores se estiman por fase hasta descomposición; las de autoría no se dan por resueltas mediante generación de código. Cada tarea incluye objetivo, dependencias, requisitos y aceptación.

## B00. Registrar hardware y entorno

- **Fase / prioridad:** P0 / P1.
- **Descripción y objetivo:** Completar RAM, disco y variante Moto sin cambios.
- **Dependencias:** Ninguna.
- **Requisitos:** NF04,NF07; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Inventario firmado por fecha; desconocidos explícitos.
- **Pruebas necesarias:** Lectura no invasiva; no instalar.
- **Complejidad estimada:** S / 2–4 h.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B01. Cerrar corpus y permisos de validación

- **Fase / prioridad:** P0 / P1.
- **Descripción y objetivo:** Evitar resultados sin referencia o derechos.
- **Dependencias:** B00.
- **Requisitos:** R08,R11,R12; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Dataset versionado y consentimiento; splits por hablante/texto.
- **Pruebas necesarias:** Auditar manifiesto y separación de splits.
- **Complejidad estimada:** M / 6–12 h.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B02. Fijar candidatos y licencias

- **Fase / prioridad:** P0 / P1.
- **Descripción y objetivo:** Ensayo reproducible sin latest mutable.
- **Dependencias:** B01.
- **Requisitos:** R08,NF06; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Repo/revisión/hash/runtime/cuanti/licencia por artefacto.
- **Pruebas necesarias:** Verificar hashes y condiciones antes de descargar.
- **Complejidad estimada:** S / 2–4 h.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B03. Comparar ASR eu

- **Fase / prioridad:** P0 / P1.
- **Descripción y objetivo:** Elegir transcripción para habla L2.
- **Dependencias:** B02.
- **Requisitos:** R12; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** G1 ejecutado con errores preservados y métricas por grupo.
- **Pruebas necesarias:** WER/CER, silencio, acento, ruido y RTF.
- **Complejidad estimada:** L / 6–12 h.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B04. Comparar tutor y recuperación

- **Fase / prioridad:** P0 / P1.
- **Descripción y objetivo:** Detectar reglas inventadas y falsa corrección.
- **Dependencias:** B02.
- **Requisitos:** R11,R13; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** G2/G3 con referencias; decisión por candidato.
- **Pruebas necesarias:** Banco eu/es reservado y revisión humana.
- **Complejidad estimada:** L / 8–16 h.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B05. Comparar TTS y frontend

- **Fase / prioridad:** P0 / P1.
- **Descripción y objetivo:** Elegir voz lingüísticamente apta.
- **Dependencias:** B02.
- **Requisitos:** R12,R04; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** G4 y prueba frontend Windows o bloqueo documentado.
- **Pruebas necesarias:** Escucha ciega, normalización, contrastes y RTF.
- **Complejidad estimada:** L / 6–12 h.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B06. Medir cascada integrada

- **Fase / prioridad:** P0 / P1.
- **Descripción y objetivo:** Comprobar memoria/latencia real.
- **Dependencias:** B03,B04,B05.
- **Requisitos:** R12,NF07; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** G5 sin OOM; frío/caliente separados; decisión escrita.
- **Pruebas necesarias:** 30 sesiones, cancelación, contexto y p95.
- **Complejidad estimada:** L / 6–12 h.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B07.N. Spike de stack y persistencia (B07)

- **Estado:** CERRADO, mergeado en `2a627fa` (PR #1). No reabrir ni repetir el hito.
- **Fase / prioridad:** P0 / P1.
- **Objetivo y dependencias:** Stack estable y fixtures propios de la ruta B00/B01.N/B02.N, independiente de corpus/modelos IA.
- **Requisitos:** R01,R07,NF08.
- **Resultado:** PASS Windows N01/N02/N03/N05; compilación Android PASS; regresión automatizada Android 0.1.1 PASS. Los resultados parciales no equivalen a aprobación global N01–N05 en ambas plataformas.
- **Evidencia:** [RESULTADOS](../prototipo_b07n/RESULTADOS.md), [audio 0.1.1 y lint](../prototipo_b07n/AUDIO_0.1.1.md), [evaluación B08.N por ámbito](DECISION_B08_N.md).
- **Residual:** Audio/permisos físicos y velocidades → B13/B25; compatibilidad/exportación Android → B16/B25. Seguimientos específicos de producto, sin reabrir B07.N.
- **Complejidad estimada:** M / 8–16 h según plan revisado; estimación, no horas medidas.

## B08.N. Decidir continuidad del núcleo (B08)

- **Estado:** COMPLETADO el 03/12/2026. **Continuar con alcance reducido.**
- **Fase / prioridad:** P0 / P1.
- **Dependencia:** B07.N mergeado, satisfecha. B03–B06/B08.IA no son dependencias del núcleo.
- **Requisitos:** R01,R04,R07,R09,NF02,NF08,NF10.
- **Criterios cumplidos:** Stack, SQLite, Unicode, audio, permisos y respaldo evaluados por ámbito con PASS/FAIL/NOT_RUN; restricciones de aceptación BLOCKED, contradicciones e impacto documentados; siguiente tarea identificada.
- **Prueba realizada:** Revisión de evidencia mergeada; sin repetir pruebas B07.N ni cambiar código/dispositivos.
- **Resultado y límites:** [DECISION_B08_N](DECISION_B08_N.md). Base offline Windows habilitada para continuar; aceptación física de audio y paridad/respaldo Android restringidas. P0 completo y gates IA no se declaran cerrados.

## B08.IA. Decidir continuidad de componentes IA (B08)

- **Estado:** Fuera de este encargo; sin decisión nueva ni aceptación implícita.
- **Dependencias propias:** Resultados B03/B04/B05/B06 según componente; registrar bloqueos directamente cuando no puedan ejecutarse. Independiente de B08.N.
- **Criterio futuro:** Evidencia y decisión separadas para ASR, tutor, recuperación, TTS e integración; conservar fallback offline. No bloquear B09 por estos ensayos.

## B09. Diseñar manifiesto de contenido

- **Estado:** COMPLETADO el 03/12/2026, solo diseño y validación del contrato. No equivale a aprobación de contenido ni unidad A1.
- **Fase / prioridad:** P1 / P1.
- **Descripción y objetivo:** Garantizar trazabilidad editorial, revisión y derechos mediante el diseño del manifiesto.
- **Dependencia crítica:** B08.N favorable con alcance reducido, satisfecha. Sin dependencia de B08.IA ni de cerrar paridad/audio físicos.
- **Entradas:** REQUIREMENTS R02/R08, DATA_MODEL, PEDAGOGY y EDUCATIONAL_RESOURCES. Permisos por artefacto y revisión competente exigidos para publicación; no se presuponen obtenidos.
- **Criterios de aceptación:** Especificación versionada con IDs/referencias/hashes; procedencia/autor/licencia o permiso/acciones permitidas/uso privado o distribuible; revisor/fecha/versión/estado de validación por recurso; objetivos/soluciones/variantes/rúbricas; audio humano/sintético y práctica/evaluación diferenciados; unidad piloto mínima con ejemplos propios.
- **Validación realizada:** Batería de referencia offline PASS; aceptación positiva con registro hipotético solo en memoria; rechazo por ausencia de licencia, revisor o versiones, referencias/rutas/hashes inválidos; cuarentena ante evidencia pendiente o no demostrada. [Resultados reproducibles](../contenido_b09/COMPROBACIONES_B09.json), [criterios de origen B08.N](DECISION_B08_N.md#siguiente-encargo-b09-diseñar-manifiesto-de-contenido).
- **Límite:** No construir aquí el curso, el importador, B10 ni la unidad de producción B12.
- **Complejidad estimada:** M.
- **Resultado:** [Especificación 1.0.0 y límites](CONTENT_MANIFEST.md), [esquema](../contenido_b09/manifest.schema.json), [piloto propio](../contenido_b09/piloto/manifest.json), validación y pruebas. Titularidad/licencia y revisión competente del piloto pendientes; no se inventan aprobaciones. El piloto queda en cuarentena. Siguiente B10.

## B10. Persistir eventos y migraciones

- **Estado:** IMPLEMENTADO el 03/12/2026 en el alcance mínimo de este encargo, **validación parcial**, sin cierre de requisitos completos ni aceptación multiplataforma. Rama `p1/b10-eventos-migraciones`; sin merge. El piloto B09 sigue sin aprobación editorial.
- **Fase / prioridad:** P1 / P1.
- **Descripción y objetivo:** Conservar intentos y memoria.
- **Dependencias:** B07.N cerrado, B08.N favorable (alcance reducido) y B09. No repetir el spike; ampliar las garantías a los cambios del modelo de producto.
- **Requisitos:** R07,NF02; consultar REQUIREMENTS y matriz funcional.
- **Alcance real:** Contrato y adaptador offline de eventos de intento/repaso; IDs, UTC/null explícito, versiones, originales exactos, resultados con procedencia; idempotencia/conflictos, replay determinista y caché reconstruible. Migración SQLite v1→v2 aditiva con copia consistente previa y transacción de todos los pasos pendientes. Tablas/UI técnicas B07.N conservadas; no se inventan intentos educativos a partir de fixtures.
- **Pruebas observadas:** 9/9 pruebas B10 y 8/8 de regresión JVM PASS en Windows (17/17 total), incluida migración desde DDL v1 congelado, tres puntos de rollback, intento incompleto, duplicados, replay desordenado, reapertura y copia SQLite con recuperación en directorio aislado. Compilación Android PASS; ejecución B10 en Android/Moto NOT_RUN. [Matriz y comandos](B10_EVENTOS_MIGRACIONES.md), [evidencia](../prototipo_b07n/evidencias/b10/COMPROBACIONES_B10.json).
- **Límites de aceptación:** Fixtures propios; sin migración observada de datos personales reales, desconexión física ni pruebas de volumen. Copia SQLite completa de BD, sin medios externos ni formato portátil B16; ZIP técnico v1 bloqueado si omitiría eventos B10. Sin UI educativa, importador de contenido, sync, servidor, motor B11, FSRS completo o tutor. No se declaran completos R07/NF02 ni G7/G8 por esta batería.
- **Complejidad estimada:** L.
- **Resultado:** [Modelo y políticas implementadas](DATA_MODEL.md#subconjunto-persistido-b10--esquema-sqlite-2), arquitectura, privacidad, pruebas, decisiones y riesgos actualizados. La aceptación multiplataforma permanece pendiente de evidencia específica, sin reabrir B07.N.

## B11. Motor de evaluación determinista

- **Estado:** IMPLEMENTADO el 03/12/2026 en el contrato técnico acotado, **validación parcial por plataforma**. Rama `p1/b11-evaluacion-determinista` desde B10 `bd448e0`, sin merge. No equivale a aprobación de contenido ni cierre global de R03.
- **Fase / prioridad:** P1 / P1.
- **Descripción y objetivo:** Admitir variantes correctas.
- **Dependencias:** B09,B10.
- **Requisitos:** R03; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Tipos hueco, orden y traducción con needs_review.
- **Pruebas necesarias:** Variantes eu, Unicode y negativos cercanos.
- **Alcance real:** Dominio puro con huecos posicionales, orden por IDs de ocurrencia y traducción literal; solo soluciones/variantes explícitas, restricciones de contexto soportadas y evidencia confiable vinculada a la definición completa. Regla `declared-exact` 1.0.0, originales intactos y traza versionada persistible mediante B10. Normalización exacta por defecto, opciones explícitas NFC/ASCII/espacios/puntuación; sin similitud ni IA. No-match abierto y casos insuficientes → `needs_review`; rechazo solo con conjunto cerrado revisado.
- **Pruebas observadas:** 28/28 B11 JVM Windows y regresión total 45/45 PASS; compilación Android PASS, ejecución Android/Moto NOT_RUN. Regresión B09 28/28 y piloto `quarantined` (salida 2 esperada). [Matriz, comandos, reglas y límites](B11_EVALUACION_DETERMINISTA.md), [evidencia](../prototipo_b07n/evidencias/b11/COMPROBACIONES_B11.json).
- **Dependencias bloqueadas:** B09 carece de importador/ContentRepository Kotlin y de sintaxis ejecutable completa de cuerpos; no hay admisión ni revisión competente real del piloto. No se recrean ni simulan. Se termina el motor/puente/pruebas técnicos; evaluación integrada de contenido real pendiente de esas dependencias. Sin lección B12, FSRS, adaptación, tutor ni otros puntos posteriores.
- **Comprobación posterior del encargo:** La rama ya contenía B11 en `e57998b`. Recompilación directa JVM desde fuente y 39/39 pruebas PASS (28 B11 + 9 B10 + 2 señal); B09 28/28 y cuarentena esperada. Se añade script reproducible sin nuevas dependencias. La nueva compilación Gradle Windows/Android queda BLOCKED por conexión al daemon, incluso con `--no-daemon`; 45/45 y Android compilado corresponden a la evidencia histórica anterior, conservada. Ejecución Android NOT_RUN. [Registro separado](../prototipo_b07n/evidencias/b11/REVALIDACION_B11.json) y [detalle](B11_EVALUACION_DETERMINISTA.md#comprobación-posterior-del-encargo--03122026).
- **Complejidad estimada:** L.
- **Resultado:** Contrato, reglas, trazabilidad, pruebas y límites documentados; fixtures propios con evidencia hipotética solo en memoria. El piloto conserva su cuarentena; G7/G8 y aceptación lingüística/multiplataforma completos siguen abiertos.

## B12. Lección completa A1

- **Estado al 04/12/2026:** PARCIALMENTE IMPLEMENTADO; aceptación pedagógica BLOCKED. Rama `p1/b12-leccion-a1`, base local `main` `3a0460f` con B09/B10/B11 y CI. Sin merge. No se pudo actualizar el remoto por fallo de conexión; no se copiaron dependencias de otras ramas.
- **Fase / prioridad:** P1 / P1.
- **Objetivo y dependencias:** Primera lección útil; B09 y B11 presentes, persistencia B10 disponible. Se resuelven en este encargo sus bloqueos técnicos de integración (importador Kotlin y cuerpos ejecutables), autorizados expresamente.
- **Requisitos:** R02/R04 y trazabilidad R03/R08/NF02/NF08. No se declaran completos globalmente.
- **Alcance real:** `ContentRepository` offline de directorios, esquema B09 estricto, cuerpos 1.0.0, integridad/referencias, autoridad editorial externa y revisión de fingerprint B11, catálogo inmutable e importación idempotente. `LessonJourney` une contenido admitido, B11 y B10, conserva originales/intentos/checkpoints y reconstruye el recorrido tras reapertura. Pantalla Compose mínima consume solo catálogo admitido; autoridad vacía por defecto, sin autoaprobación.
- **Piloto propio:** 7 pasos / 5 ejercicios / 21 artefactos, situación → input escrito → práctica → producción → repaso con tarea nueva y segundo intento. Generación IA declarada, sin libros/audio/recursos copiados. `draft`, A1 propuesto y `quarantined`; no se instala para estudio.
- **Pruebas y alcance por plataforma:** [Matriz, comandos e incidencias](B12_LECCION_A1.md), [resultados observados y hashes](../prototipo_b07n/evidencias/b12/COMPROBACIONES_B12.json). Paquetes admitidos hipotéticos/rechazados/cuarentena, hashes/referencias/cuerpos, autoridad vigente, versiones inmutables, evaluación, recorrido/reintentos/replay, reapertura y copia SQLite. Distinguir ejecución JVM, compilación APK y ejecución Android NOT_RUN. `:desktop:test` estándar bloqueado por loopback; runner JUnit alternativo con las mismas fuentes/clases. Sin pruebas físicas Moto ni aprobación lingüística.
- **Criterio pendiente de aceptación:** Secuencia revisada y input humano autorizado, derechos/procedencia/generación resueltos, dictamen competente de euskera sobre nivel/objetivos/soluciones/variantes/rúbricas y prueba humana de tarea nueva. Completar ejecución Android y UI/accesibilidad antes de afirmar paridad. B12 no cierra P1 ni G7/G8.
- **Complejidad estimada:** L.
- **Límites:** Perfil de texto para `consult`/práctica; no ZIP/medios/bancos reservados ejecutables. Autoridad suministrada por el anfitrión mediante API, sin registro real inventado. Sin vocabulario/tarjetas, FSRS, adaptación, tutor IA, sync ni publicación. R04 completo pendiente; no se reabre B07.N.

## B13. Reproductor y grabadora

- **Estado al 04/12/2026, cierre técnico:** IMPLEMENTADO en el perfil local, con validación digital Windows; aceptación B13 física y ejecución Android BLOCKED. Rama `fix/b13-cierre-audio` desde B13 local `135de65`, árbol inicialmente limpio. Sin merge; nuevo fetch remoto BLOCKED (`getaddrinfo() thread failed to start`), sin afirmar remoto actualizado. Estado previo y FAIL histórico conservados en el informe/evidencia original.
- **Fase / prioridad:** P1 / P1.
- **Descripción y objetivo:** Practicar audio local sin IA obligatoria. Dependencias B07.N/B10 presentes; se extiende el perfil de medios B12 sin aprobar su piloto.
- **Requisitos:** R04,NF03; no se cierran completos ni se reabre B07.N.
- **Alcance:** Inicio, pausa/reanudación, parada, estados/posición/errores; consentimiento de captura en contexto, permiso Android, señal/tiempo, comparación secuencial y borrado. Temporales fuera de SQLite/medios de respaldo, limpieza al abandonar/suspender/cerrar y al recuperar restos; sin red ni conservación automática. WAV local PCM16 mono16k de hasta 30 s, con rutas/tipos/tamaño/hash y autoridad de derechos/revisión/consentimiento humano vigente.
- **Velocidades:** Windows 0,75/1/1,25× mediante WSOLA en memoria, PCM16 mono16k sin cambiar tasa de muestreo; duración exacta con redondeo ≤0,5 muestra y tono medido con tolerancia ±1 %. FAIL previo por ausencia de implementación resuelto técnicamente; escucha física NOT_RUN. Android mantiene speed=0,75/1/1,25 y pitch=1, con rechazo explícito si no las admite; ejecución/escucha NOT_RUN.
- **Pruebas observadas en cierre:** PASS 100/100 métodos JVM (93 previos + 7 nuevos; endpoints sintéticos, sin hardware); task estándar BLOCKED por loopback. APK de aplicación actual PASS; Kotlin principal compilado y Kotlin de instrumentación verificado UP-TO-DATE. Unitarios Android NO-SOURCE (NOT_RUN, cero tests); APK de instrumentación y runner BLOCKED en worker localhost `Permission denied: getsockopt`; ADB no inicia servidor. Python B09 PASS 28/28, pilotos B09/B12 `quarantined`, salida 2. [Resultados actuales](../prototipo_b07n/evidencias/b13/cierre/RESULTADOS.md), [JSON actual](../prototipo_b07n/evidencias/b13/cierre/COMPROBACIONES_CIERRE_B13.json); [93/93 y FAIL históricos](../prototipo_b07n/evidencias/b13/COMPROBACIONES_B13.json) intactos.
- **Pendientes:** Instrumentación Android ejecutada con conteo/resultados, permisos reales concedidos/denegados/revocados, captura/silencio, auriculares/Moto, acústica/inteligibilidad/tiempos/tono, suspensión/cierre/cancelación/limpieza y respaldo/UI. Las 57 celdas siguen NOT_RUN en la [matriz física e instrucciones](../prototipo_b07n/evidencias/b13/MATRIZ_MANUAL.md); aceptación BLOCKED hasta evidencia observada. No hay un nuevo bloqueo de implementación de velocidades Windows. Se conserva el PASS histórico automatizado 0.1.1 y los pendientes B08.N/B25.
- **Complejidad estimada:** M.
- **Límites:** Sin ASR/TTS, evaluación fonética, sync, tutor, guardado de voz ni aprobación de lección/variantes. Piloto `draft`/cuarentena por permisos y revisión competente pendientes.

## B14. Vocabulario y tarjetas

- **Avance 04/12/2026:** Implementación B14 en `p1/b14-vocabulario-tarjetas` desde `origin/main` `f63bfe44bbbe828866ca58c216e0f73ae0effe5d`. Entradas y acepciones solo desde cuerpos de unidades admitidas; tarjetas locales SQLite v3 y recuperación manual sin planificación. [Contrato y evidencia](B14_VOCABULARIO.md). El piloto A1 permanece en cuarentena. R05 completo requiere historial de revisiones y errores confirmados en puntos posteriores; aceptación Windows UI/Android pendiente de ejecución.

- **Fase / prioridad:** P1 / P1.
- **Descripción y objetivo:** Convertir consulta en recuperación contextual.
- **Dependencias:** B10,B12.
- **Requisitos:** R05; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Selección de palabra añade acepción/frase editable.
- **Pruebas necesarias:** Duplicados, varias acepciones y offline.
- **Complejidad estimada:** M.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B15. Repaso FSRS

- **Estado 04/12/2026:** IMPLEMENTADO en el perfil local, con validación técnica Windows; aceptación de ejecución Android/Moto pendiente. Rama `p1/b15-repaso-fsrs`, base exacta `origin/main` `2336fb15d03eb3a98014ffe3089c4b0e190d11c2`, árbol inicialmente limpio; sin fetch repetido, push, PR ni merge.
- **Alcance real:** port verificable FSRS 5.0 / ts-fsrs 4.1.0 long-term (MIT), parámetros generales fijos y retención 0,90; tarjetas B14, recuerdo antes de revelar, cuatro valoraciones, fecha próxima, carga limitada, pausa/aplazamiento separados. Eventos B10 y configuración íntegra, replay determinista con duplicados/empates explícitos, SQLite 3 sin cambios de esquema.
- **Evidencia:** 110/110 métodos JVM por JUnit directo existente (seis B15, con cinco vectores oficiales/45 transiciones), 28/28 Python, pilotos B09/B12 en cuarentena. Smoke real Windows ampliado con valoración y misma próxima fecha tras cerrar/reabrir, conservando el fallo controlado original. Worker `:desktop:test` y empaquetado de instrumentación Android BLOCKED por loopback; compilación/APK principal y ejecución se distinguen en [B15](B15_REPASO_FSRS.md) y [resultados](../prototipo_b07n/evidencias/b15/RESULTADOS.md).
- **Límites:** no mide dominio lingüístico ni cierra R05/NF02/G7/G8 completos; ejecución Moto y desconexión física NOT_RUN. Las 57 celdas físicas B13 permanecen NOT_RUN. Sin B16/B17, sincronización, IA o cambios de audio.
- **Fase / prioridad:** P1 / P1.
- **Descripción y objetivo:** Programar memoria reproducible.
- **Dependencias:** B14.
- **Requisitos:** R05,NF02; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Replay determinista con versión y carga ajustable.
- **Pruebas necesarias:** Vectores oficiales, DST, olvido y aplazamiento.
- **Complejidad estimada:** M.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B16. Exportación e importación

- **Estado 05/12/2026:** IMPLEMENTADO técnicamente; aceptación multiplataforma PARCIAL. Rama `p1/b16-exportacion-importacion`, base `d5c3e9d17300887bd4992dbaa14e7f2d71f17e8e` (merge B15), sin push/PR/merge.
- **Alcance:** ZIP personal v2/SQLite3, eventos/progreso B10/B12, tarjetas/ediciones B14, historial/configuración/fecha B15, medios registrados N05; v1 como subconjunto. Validación, preview, conflicto explícito y rollback SQL/archivos; recuperación de medios pendientes. Sin catálogo/autoridad curricular ni voz efímera.
- **Evidencia:** [Contrato y decisiones](B16_EXPORTACION_IMPORTACION.md), [comandos/resultados B16](../prototipo_b07n/evidencias/b16/RESULTADOS.md). Motor y ciclo UI real Windows con perfil vacío, doble importación y fecha idéntica tras nueva JVM. Lint sin NewApi con minSdk23, sin ocultar avisos. Ejecución Android/SAF/Moto pendiente; workers/ADB bloqueados según evidencia. Pilotos A1 en cuarentena y 57 celdas físicas B13 NOT_RUN. R07/NF02/G7/G8 globales abiertos.

- **Fase / prioridad:** P1 / P1.
- **Descripción y objetivo:** Tener respaldo antes de sincronizar.
- **Dependencias:** B10,B15.
- **Requisitos:** R07,NF02; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Paquete validado y restauración sin pérdida.
- **Pruebas necesarias:** Doble importación, archivo corrupto, versión antigua sobre las ampliaciones de producto; conservar baseline N05 Windows PASS. Resolver el FAIL NewApi de exportación Android API23–25 (o decidir soporte mínimo) y probar el flujo Android afectado; no repetir B07.N entero. [Restricción B08.N](DECISION_B08_N.md).
- **Complejidad estimada:** M.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B17. Prerrequisitos y plan adaptativo

- **Estado al 05/12/2026:** Implementación técnica local validada en Windows: 142/142 JVM, smoke real y restauración B16 PASS; APK Android y lint PASS, ejecución Android pendiente. Detalle por plataforma y límites en [B17](B17_PLAN_ADAPTATIVO.md) y [evidencia](../prototipo_b07n/evidencias/b17/RESULTADOS.md). Recomendaciones explicables, alternativas/foco de sesión, grafo revisado, ayudas/pendientes/transferencia/antigüedad y reproducción desde historial. Sin nivel asignado ni banco B18; eficacia y ejecución Android/SAF/Moto pendientes. Sin esquema nuevo; compatibilidad B16 comprobada con fixtures. A1 en cuarentena y 57 casos físicos B13 NOT_RUN.

- **Fase / prioridad:** P2 / P2.
- **Descripción y objetivo:** Ajustar trabajo por evidencia.
- **Dependencias:** B11,B15.
- **Requisitos:** R06; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Recomienda y explica sin bloquear por intento dudoso.
- **Pruebas necesarias:** Ayudas, pending, transferencia y evidencia antigua.
- **Complejidad estimada:** L.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B18. Banco A1 y evaluaciones reservadas

- **Estado al 05/12/2026:** Implementación técnica acotada validada en Windows (164/164 JVM y smoke real); APK/lint Android PASS, ejecución Android pendiente. Aceptación pedagógica/editorial BLOQUEADA por ausencia de banco real autorizado/revisado. Perfil de lectura cerrada y escritura pendiente; no hay formato de evaluación oral. Catálogos separados, novedad, resumen por destreza y backup mínimo B16; sin nivel/certificado. [Contrato](B18_EVALUACIONES_RESERVADAS.md) y [resultados](../prototipo_b07n/evidencias/b18/RESULTADOS.md). Pilotos en cuarentena; 57 físicos B13 NOT_RUN.

- **Fase / prioridad:** P2 / P2.
- **Descripción y objetivo:** Separar práctica de medición.
- **Dependencias:** B12,B17.
- **Requisitos:** R06,R15; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Paquete revisado y banco fuera de RAG.
- **Pruebas necesarias:** Revisión por destreza y fuga de preguntas.
- **Complejidad estimada:** L.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B19. Panel de progreso

- **Estado al 05/12/2026:** Implementado en alcance técnico local: panel, medición verificable sin minutos históricos inventados, recuerdo diferido separado de FSRS/dominio, cobertura/muestras por destreza, retractación de evidencia y refuerzo B17 navegable. SQLite/ZIP sin DDL nuevo, copias previas B16/doble restore/reapertura y resumen mínimo B18. [Contrato](B19_PANEL_PROGRESO.md), [comandos/resultados y pendientes por plataforma](../prototipo_b07n/evidencias/b19/RESULTADOS.md). Banco A1 real autorizado/revisado ausente; eficacia/aceptación multiplataforma pendientes. Sin B20 ni cierre R04/B13: 57 físicos NOT_RUN.

- **Fase / prioridad:** P2 / P2.
- **Descripción y objetivo:** Mostrar decisiones útiles.
- **Dependencias:** B10,B17.
- **Requisitos:** R06,R10; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Tiempo activo, retención y cobertura, sin certificado.
- **Pruebas necesarias:** Inactividad, poco dato y corrección retractada.
- **Complejidad estimada:** M.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B20. Piloto de cuatro semanas

- **Continuación autorizada: práctica personal sin profesional externo (05/12/2026).** Se incorpora una primera unidad original de lectura, 12 pasos/9 ejercicios, con dossier de fuentes oficiales por respuesta/variante y explicaciones; estado `source_checked_personal` distinto de revisión profesional. Arranque Windows normal con autoridad de recursos originales fijados por hash. Desconocidos y producción libre pendientes; negativas solo enumeradas/justificadas. [Unidad, procedencia y referencias](../contenido_personal_b20/README.md), [pruebas reales y límites](../prototipo_b07n/evidencias/b20/practica_personal/RESULTADOS.md). El requisito de profesional externo no se exige para esta práctica personal. El banco reservado conserva su gate, no existe piloto de cuatro semanas ejecutado ni nivel asignado; los informes anteriores se conservan como diagnóstico de ese piloto y del alcance anterior.

- **Estado al 05/12/2026: BLOQUEADO para iniciar; preparación documental realizada, piloto no ejecutado.** Rama/base verificadas localmente, árbol inicial limpio. Solo existen dos manifiestos de demostración en cuarentena (26 artefactos con derechos/revisión pendientes); ninguna unidad utilizable ni muestra reservada real aprobada. [Decisión, inventario y lote mínimo para autoría/revisión](../prototipo_b07n/evidencias/b20/INFORME.md), [protocolo](../prototipo_b07n/evidencias/b20/PROTOCOLO.md) y [plantilla vacía](../prototipo_b07n/evidencias/b20/REGISTRO.md). Propuesta reducida Windows/lectura: A inicial, cuatro semanas, B inmediata y C/T nuevas diferidas; sin cierre R15 ni evaluación integral. Faltan material/autoridad real conectada al anfitrión y ensayo de recuperación completa; B16 puede superar 1.000 eventos al ritmo previsto. Día 0 sin fecha, 0 semanas observadas. Fuentes/smoke Windows intactos; sin demo ni código nuevo, commit, push, PR o merge. Siguiente acción: conseguir unidad y 20 tareas reservadas con permisos/dictamen competente por artefacto, sin levantar cuarentena ni inventar aprobación.

- **Fase / prioridad:** P2 / P2.
- **Descripción y objetivo:** Observar retención y transferencia.
- **Dependencias:** B18,B19.
- **Requisitos:** R15; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Muestras nuevas y límites de inferencia documentados.
- **Pruebas necesarias:** Comparación inicial/diferida y registro de uso.
- **Complejidad estimada:** L + tiempo de observación.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B21. Gateway personal y autenticación

- **Estado 05/12/2026:** IMPLEMENTADO y probado en alcance **Windows/localhost, servicio SIMULADO**, por autorización expresa posterior a B20. No aprueba B08.IA ni cierra aceptación multiplataforma. Copia/rama verificadas, HEAD inicial `227f34a95d506193fef2f9b98fee9d3020a04677`, árbol limpio, sin fetch ni cambio de copia. [Contrato y uso](../prototipo_b07n/gateway_b21/README.md), [comandos/resultados](../prototipo_b07n/evidencias/b21/RESULTADOS.md), [reanudación](../prototipo_b07n/evidencias/b21/REANUDAR.md).
- **Orden y resultado:** bloque 1 cerrado antes de autenticación: loopback estricto, deny-all, límites/simulador 6/6 PASS; smoke Windows y unidad B20 real con gateway apagado PASS. Bloque 2: código de 8 cifras/120 s/5 intentos, confirmación solo local, token por dispositivo, DPAPI Windows nativo, rotación y revocación persistidas antes de confirmar éxito. **20/20 gateway PASS**, con HTTP localhost y reapertura de servidor/estado en otro proceso; **190/190 JVM PASS**, ambos recorridos Windows conservados y aviso offline visible. APK/Kotlin de instrumentación y lint Android PASS; ejecución Android/Moto **NOT_RUN**.
- **Dependencias y abiertos:** B08.N favorable con alcance reducido y B10 disponibles; **B08.IA sin modelos aprobados**. Sin tutor/conversación/ASR/TTS/sync. R14 solo recibe base de autenticación, no sincronización. **LAN desactivada/rechazada y no validada**; requiere TLS/identidad/pinning y pruebas de canal seguro antes de habilitar. Cliente Android/Keystore, PC↔Moto, confirmación manual humana y aceptación de red/volumen pendientes. Las pruebas simulan la acción del operador local y usan audio sintético, sin micro. No se inicia el piloto B20 ni se cierran gates anteriores. Sin commit, push, PR ni merge.
- **Fase / prioridad:** P3 / P2.
- **Descripción y objetivo:** Aislar modelos y proteger acceso.
- **Dependencias:** B08,B10; distinguir B08.N (núcleo) de B08.IA (integración futura de modelos aprobados).
- **Requisitos:** R09,R14,NF03; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Loopback default, pairing, token y revocación.
- **Pruebas necesarias:** Sin credencial, token viejo, límite de audio.
- **Complejidad estimada:** L.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B22. Tutor con citas y abstención

- **Estado 06/12/2026:** fallback solicitado implementado como **Consulta guiada local** para B20, seis fichas originales, búsqueda es/eu y contrato supported/uncertain/abstain. B04/B08.IA siguen sin aprobar modelos: no se conecta B21 ni un modelo remoto, no se presenta el simulador como tutor. [Contrato y uso](B22_CONSULTA_GUIADA.md), [contraste de fuentes por afirmación](../prototipo_b07n/evidencias/b22/FUENTES.md), [resultados y límites](../prototipo_b07n/evidencias/b22/RESULTADOS.md). Sin revisión profesional externa, corrección libre, voz, conversación, sync ni inicio de las cuatro semanas. G2/G3 y tutor con modelo permanecen abiertos; no se dan por superados por la batería técnica pequeña. Sin commit/push/PR/merge.
- **Fase / prioridad:** P3 / P2.
- **Descripción y objetivo:** Integrar solo calidad aprobada.
- **Dependencias:** B04,B21.
- **Requisitos:** R11,R13; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Contrato supported/uncertain/abstain y fuentes abribles.
- **Pruebas necesarias:** G2/G3 de regresión; documento adversario.
- **Complejidad estimada:** L.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B23. Conversación libre por turnos

- **Estado 06/12/2026:** fallback solicitado implementado como **Práctica guiada por turnos**, respuestas abiertas por texto y cuatro objetivos distintos relacionados con B20, propuestas preescritas elegidas explícitamente, contexto textual completo y consulta B22 con ayuda al final del turno/sesión o ninguna (defecto sesión). Sin proveedor/interpretación/corrección/voz/persistencia/errores B24; no se presenta como conversación libre con IA. [Contrato y uso](B23_PRACTICA_POR_TURNOS.md), [comandos/resultados y pendientes](../prototipo_b07n/evidencias/b23/RESULTADOS.md), [checkpoint tras primer recorrido útil](../prototipo_b07n/evidencias/b23/REANUDAR.md).
- **Pruebas observadas:** 211/211 JVM PASS, Windows normal B23 con SESSION/TURN/NONE y cancelación/reinicio/ayudas B20, B22 con fuente abierta, B20/reapertura y smoke original con negativo esperado PASS. Inspección visual adicional PASS. APK/Kotlin de instrumentación/lint Android PASS; ejecución Android/Moto NOT_RUN. Fallos sandbox y la incidencia histórica de cierre de ReviewPanel conservados en el expediente.
- **Dependencias y aceptación:** B06/G5 sin evidencia de cascada real y B08.IA sin aprobación aplicable; B21 local simulado, B22 guiado. **R12/F19–F24/G5 no cerrados** por este fallback ni sus pruebas técnicas. Cancelación local sin cola de proveedor/audio; desconexión/reconexión de proveedor real pendiente (no conectado, no simulada como resultado real). Reproductor/grabadora intactos, 57 casos físicos B13 NOT_RUN; Android compilado no acredita Moto. Sin sincronización, rediseño, piloto B20, commit, push, PR ni merge.

- **Fase / prioridad:** P3 / P2.
- **Descripción y objetivo:** Practicar sin guion cerrado.
- **Dependencias:** B06,B13,B21.
- **Requisitos:** R12; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Contexto, cancelar y modo de corrección configurables.
- **Pruebas necesarias:** G5 integrado y desconexión a mitad.
- **Complejidad estimada:** L.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B24. Registro de errores confirmados

- **Avance 06/12/2026:** implementado en la rama preparada `p3/b24-errores-confirmados`, HEAD inicial/base B23 `246fffd36a4653218e4cd9917c9c4afc56b26dc4`, árbol inicial limpio. Único vínculo documental B20: zara en el hueco Ni Oier ___ → naiz, con motivo y fuentes exactas; propuesta sin confirmar, confirmación personal explícita, rechazo, repaso y retractación terminal. La elección local no acredita revisión profesional; no se convierten variantes, discrepancias genéricas, lectura equivocada, dudas, B23 o ASR/IA en errores. [Contrato y uso](B24_ERRORES_CONFIRMADOS.md), [comandos, resultados y límites por comprobación](../prototipo_b07n/evidencias/b24/RESULTADOS.md), [checkpoint después del primer recorrido útil](../prototipo_b07n/evidencias/b24/REANUDAR.md).
- **Persistencia y aceptación acotada:** payloads `b24-1` sobre log B10; SQLite3/ZIP2 sin cambio, datos mínimos, doble restauración idempotente y prefijo antiguo sin resurrección, historias divergentes rechazadas, fallos SQL con rollback. Retirada conserva historial/valoraciones, aparta repaso/recuento activo y enlaza B19/B17, sin borrar tarjetas independientes ni ajustar FSRS. Ciclo Windows normal en tres JVMs comprobado y regresión 225/225 JVM (211 previas + 14 B24); detalle de la comprobación final/Android en resultados. Los cuatro checks Windows anteriores se conservan; el fallo sandbox al abrir la fuente B22 y su repetición exitosa con escritorio normal quedan registrados.
- **Límites:** R13 integral y G5 **abiertos**; Android compilado no acredita ejecución Moto. 57 casos físicos B13 NOT_RUN. B22 sigue como fichas y B23 sin evaluación/persistencia; sin corrector generativo, ASR integrado, cambios de audio, B25, sincronización o inicio de cuatro semanas B20. Sin fetch, cambio de copia/rama, commit, push, PR ni merge.
- **Comprobación final:** ciclo B24 en tres JVMs + 14/14 B24 revalidadas tras preservar recuentos históricos PASS; los cuatro recorridos Windows previos PASS (B22 con escritorio normal). APK/Kotlin de instrumentación/lint Android PASS, 0 errores/5 advertencias/3 sugerencias; ejecución Moto NOT_RUN. Comandos desde `prototipo_b07n`: `./evidencias/b24/run-checks.ps1 -Block Regression`, `-Block Windows` o `-Block Android` (bloques separados); códigos, repeticiones e incidencias íntegros en resultados. Comparación de alcance: 62 archivos anteriores intactos; `git diff --check` PASS.
- **Fase / prioridad:** P3 / P2.
- **Descripción y objetivo:** No penalizar errores del reconocedor.
- **Dependencias:** B22,B23.
- **Requisitos:** R05,R13; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Propuesta→confirmación/retractación→repaso.
- **Pruebas necesarias:** ASR equivocado y variantes válidas.
- **Complejidad estimada:** M.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B25. Paridad Android offline

- **Avance 06/12/2026, aceptación parcial:** en la rama preparada desde `2d56019aa6134b244a3f3389c02313107e60d178` se habilitó B20 original y su admisión `source_checked_personal` en APK offline, con una entrada mínima «Ni → yo» anclada al manifiesto para guardar y repasar vocabulario. En emulador Android 36.1 se abrió sin cuenta, se corrigió el primer ejercicio con fuentes, se guardó tarjeta, se valoró repaso y se recuperó el paso 2. Se corrigieron dos rutas canónicas Android observadas al arrancar. **APK 0.1.2** y lint PASS (sin NewApi); **225/225 JVM Windows** y los smokes previos PASS, incluido B24; **16/16 B16** y **27/27 contenido** instrumentados Android PASS. SAF exportó/restauró dos veces, rechazó copia inválida sin pérdida; Unicode original U+0301, Progreso offline, ausencia de banco, rotación, segundo plano y denegación de micro se observaron en UI API 36. [APK, comandos, estados y límites B25](../prototipo_b07n/evidencias/b25/RESULTADOS.md). El AVD de 2 GB expulsó la app por presión de memoria; un segundo arranque con 2560 MiB temporales completó el ciclo. Runner sintético B13 FAIL en MediaPlayer con emulador `-no-audio`, sin prueba de audibilidad. Migración de datos personales reales, API 23–25, permisos concedidos/revocados, Moto y **57 casos físicos B13 NOT_RUN**. **Paridad completa y G8 abiertos**; sin B26, IA, rediseño ni piloto de cuatro semanas.
- **Fase / prioridad:** P4 / P2.
- **Descripción y objetivo:** Completar experiencia en Moto real.
- **Dependencias:** B12–B19.
- **Requisitos:** R01,R09; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Todas las tareas de núcleo funcionan sin PC.
- **Pruebas necesarias:** G8, rotación, permisos y recuperación; completar solo aceptación Android faltante N01/N02/N03/N05 y matriz física de audio/permisos. Compilación y regresión 0.1.1 ya PASS; exportación API23–25 BLOCKED según [B08.N](DECISION_B08_N.md). No reabrir B07.N.
- **Complejidad estimada:** L.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B26. Sync por eventos en LAN

- **Estado 06/12/2026: motor local implementado; transporte LAN BLOCKED/deshabilitado.** Rama preparada `p4/b26-sync-eventos-lan`, HEAD inicial exacto merge B25 `cde8cfce77746cc20bbd350998d6542bb6ea59d3`, árbol limpio, sin fetch/cambio de copia/commit/push/PR/merge. No implica aceptación física de B25.
- **Alcance:** dos perfiles aislados estudian offline y unen intentos/checkpoints B12/B20, vocabulario B14 y valoraciones/políticas B15; diario versionado, identidad persistente, Lamport, lotes limitados, cursores contiguos por origen, transacción antes del acuse, reintento/reapertura, ediciones deterministas y borrado terminal. SQLite 4 con migración/copia/rollback; B16 sigue manual ZIP2/snapshot lógico3, preserva tombstones sin incluir identidad/pares/cursores. [Contrato y límites](B26_SYNC_EVENTOS.md), [comandos, resultados y recorrido](../prototipo_b07n/evidencias/b26/RESULTADOS.md).
- **Bloqueo de LAN:** faltan TLS mutuo/pinning verificados, pairing unido a identidad, certificados incorrectos/revocación del canal y cliente/credenciales Android Keystore. `LanSync.enabled=false`, sin sockets ni conexión de producto; B21 permanece en `127.0.0.1`. Autorización local del harness no equivale a pairing seguro. **No es PC↔Moto**. R14/NF02/G7/G8 completos abiertos; Moto y 57 físicos B13 NOT_RUN. Sin B27/rediseño/nube/IA.

- **Validación observada:** 243/243 JVM Windows (18 B26 + 225 regresión), 28/28 Python B09; cinco recorridos Windows y smoke final con negativo controlado PASS; APK/AndroidTest/lint PASS sin NewApi. Demo: 11 eventos idénticos/SHA igual, 2 intentos, 2 repasos y borrado en ambos perfiles. Ejecución B26 Android/emulador/Moto NOT_RUN; certificados/TLS BLOCKED. CI sin cambios; no se cierran gates globales.
- **Fase / prioridad:** P4 / P2.
- **Descripción y objetivo:** Continuar entre dispositivos.
- **Dependencias:** B16,B21,B25.
- **Requisitos:** R14,NF02; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Idempotencia, conflicto y borrado consistentes.
- **Pruebas necesarias:** G7, relojes y red intermitente.
- **Complejidad estimada:** L.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B27. Accesibilidad y seguridad transversal

- **Estado 07/12/2026: implementación y regresión JVM verificadas; aceptación ABIERTA.** Misma rama `p4/b27-accesibilidad-seguridad`, HEAD/base `4504ab72ac9ebed4d04cf4467d9298e89ac62987`, sin fetch/cambio de copia/commit/push/PR/merge. Foco/semántica/escala en la UI existente, Tab/Shift+Tab fuera de editores, vocabulario de lectura compartido con su fuente real; privacidad/borrado con límites de copias externas y limpieza recuperable de SQLite/archivos/diarios/copias internas. [Mapa y contrato](B27_ACCESIBILIDAD_PRIVACIDAD.md).
- **Automáticas:** 256/256 JVM estándar PASS (12 privacidad + procedencia + 243 previas), APK/instrumentación Android aisladas y lint PASS (0 errores, sin NewApi). La prueba de procedencia exige rechazos exactos de identidad y paso ajenos. B16 y motor B26 conservados; LAN deshabilitada y B21 sin exposición. [Resultados, incidencias y comandos](../prototipo_b07n/evidencias/b27/RESULTADOS.md).
- **Validación interactiva:** smoke Windows PASS antes de los últimos cambios de Tab/foco, con negativo controlado intacto; **smoke final tras el último foco NOT_RUN**. Teclado observado hasta responder/corrección/guardar, privacidad/Escape y texto 200 %; retorno final Guardar→Repaso pendiente. Se detuvo el uso interactivo porque el usuario necesitaba el ordenador. Narrador sin salida hablada verificada (observación bloqueada por integridad); TalkBack, UI/semántica/escala B27 en emulador y Moto NOT_RUN. Arranque del AVD y compilación no equivalen a esas pruebas. G7/G8 y **57 físicos B13 abiertos**. Preparada solo para revisión en borrador, no para cierre B27 ni inicio B28.

- **Fase / prioridad:** P4 / P2.
- **Descripción y objetivo:** Cerrar flujo de datos y controles.
- **Dependencias:** B13,B21,B25,B26.
- **Requisitos:** NF03,NF05; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Foco/lector, borrado completo y logs mínimos.
- **Pruebas necesarias:** G7/G8 y mapa de datos.
- **Complejidad estimada:** L.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B28. Licencias e instaladores públicos

- **Fase / prioridad:** P5 / P2.
- **Descripción y objetivo:** Preservar futura distribución.
- **Dependencias:** B20,B27.
- **Requisitos:** R08,NF10; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Manifiesto completo, ninguna obra desconocida empaquetada.
- **Pruebas necesarias:** Auditoría de artefactos, instalación limpia.
- **Complejidad estimada:** L.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

- **Resultado B28 · 07/12/2026:** entrega local de prueba **0.28.1** preparada en `p5/b28-licencias-instaladores` desde merge B27 `bb504a4`. MSI por usuario con runtime y APK con ID aislado; B20/B22/B23 y derivados privados excluidos sin eliminar el flujo personal. Catálogo público vacío explícito. Inventario por archivo/dependencia/runtime, avisos y fuentes WiX/desugar; verificación de MSI extraído/tablas/streams y APK con fail-closed. R8 elimina layouts de test transitivos Android. [Contrato y límites](B28_LICENCIAS_INSTALADORES.md), [paquetes/SHA/comandos y resultados](../prototipo_b07n/evidencias/b28/RESULTADOS.md).
- **Aceptación local:** JVM personal 256/256 PASS; compilación/lint, instalación aislada, apertura sin Gradle/cuenta/gateway, reapertura offline y conservación tras actualización Windows0.2.8→0.28.1 y Android28→281 verificadas en los ámbitos documentados. APK reducido final ejecutado en emulador. MSI sin firma; APK solo Android Debug. Sin publicación, commit/push/PR/merge. Firma/términos del código y revisión final de cumplimiento pendientes para distribución a terceros; no se declara release final.
- **Pendientes preservados:** lectores/B27, G7/G8 completos, Moto y 57 físicos B13, LAN B26 y piloto B20 abiertos. El «sin B29» del cierre B28 es histórico; avance posterior en B29 debajo. Los dos jobs de GitHub se conservan sin cambios. PR#27 integrado en `main` como `74f549f6348c5f582b98aa48d8a9e3c9fcda3b7e`, verificado al iniciar B29; el «sin commit/push/PR/merge» de la aceptación local anterior describe aquella entrega original.

## B29. Documentación y mantenimiento

- **Estado · 07/12/2026:** tandas 1 y 2 documentadas en `p5/b29-documentacion-mantenimiento`, base verificada `74f549f6348c5f582b98aa48d8a9e3c9fcda3b7e`. **B29 ABIERTO: aceptación por usuario nuevo independiente pendiente.** Sin commit/push/PR/merge del trabajo B29.
- **Fase / prioridad:** P5 / P2.
- **Descripción y objetivo:** Permitir soporte reproducible.
- **Dependencias:** B28.
- **Requisitos:** NF06,NF09; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Guías, backups, cambios, limitaciones y selección backend.
- **Pruebas necesarias:** Usuario nuevo sigue instalación sin intervención del autor.
- **Complejidad estimada:** M.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

- **Documentación disponible:** [instalación/primer uso/copias](GUIA_INSTALACION_PRIMER_USO_COPIAS.md), [actualización/compatibilidad/backends/limitaciones](GUIA_MANTENIMIENTO.md), [historial de cambios](../CHANGELOG.md), enlazados desde los README. Prueba pública y uso personal separados; MSI sin firma/APK Debug y catálogo vacío explícitos. Offline por defecto; B21 solo simulación localhost, sin selector de modelos ni inferencia integrada; LAN deshabilitada.
- **Verificado, sin repetir suites:** evidencia B28 de actualización Windows 0.2.8→0.28.1 y Android 28→281 en emulador conserva **un registro sintético**, con los límites de su informe. Tanda 1: SHA de MSI/APK y 212 archivos del MSI extraído coincidentes; UI Windows con dos perfiles nuevos, selector nativo → exportar/importar/confirmar → reabrir → texto/UUID conservados. Tanda 2: contraste documental con contratos/código y evidencia B12/B16/B21/B22/B23/B26/B27/B28, historial local, enlaces y sintaxis de comandos; sin nueva ejecución de actualización, gateway, Android o UI. [Checkpoint y evidencia por tanda](../prototipo_b07n/evidencias/b29/RESULTADOS.md).
- **NF06/NF09, alcance:** procedencia/revisiones y secretos documentados; no hay inferencia real que permita cerrar NF06 completo. Versiones de app/SQLite 4 / ZIP 2 / snapshot lógico 3 separadas; eventos y contenido versionados, borrados B26/B27 y ausencia de downgrade documentados. Evidencia previa de migraciones/restauración conservada; no se afirma actualización de todo el perfil personal ni compatibilidad de un modelo/futuro formato no probado.
- **Pendientes explícitos:** instalación MSI nueva de tanda 1 **BLOCKED por 1638**; asistente/avisos/accesos, Android/SAF manual, Moto y persona nueva independiente siguiendo la guía **NOT_RUN en B29**. No se resuelve 1638 con reparación/desinstalación/borrado. Sin nueva desconexión física, apagón o ensayo multiproceso/grandes perfiles. G7/G8, lectores/B27, 57 físicos B13, gates IA, firma/cumplimiento final, LAN y piloto B20 conservan sus pendientes. Siguiente aceptación B29: persona nueva usa la guía en un entorno de prueba limpio disponible, registra pasos reales y bloqueos sin intervención del autor; actualizar evidencia/backlog sin convertir lo no ejecutado en PASS.

## B30. Investigar CAPT eu

- **Estado — 07/12/2026: RESUELTO COMO INVESTIGACIÓN, NO-GO para el diagnóstico automático.** [Decisión, comparación de candidatos eu, protocolo G6, fuentes y reanálisis reproducible](B30_CAPT_EU.md). Ningún contraste aprobado; G6 acústico local **NOT_RUN**, R16/F43–F46 sin superar. Se conserva escuchar la referencia, grabarse y compararse sin nota ni diagnóstico. Reapertura condicionada a datos permitidos ya anotados, evaluadores/acuerdo documentados, variantes y prueba independiente por contraste; no se contratarán profesionales ni se inventarán etiquetas para cerrar el gate.
- **Base y alcance:** rama preparada `px/b30-investigacion-capt-eu`, HEAD/origin/main verificados localmente en `ad866866c968b8e0f9f51a677ac55f7efa35ec50` (merge B29); árbol inicial limpio. Sin fetch/recrear rama, cambios de código/CI/interfaz, inferencia, descargas de pesos/corpus, entrenamiento, voz personal, banco reservado, commit/push/PR/merge ni B31/B32. La aceptación independiente de B29 sigue pendiente y no bloquea esta investigación.
- **Fase / prioridad:** PX / P3.
- **Descripción y objetivo:** Determinar si diagnóstico fonético es defendible.
- **Dependencias:** B01,B05,B08.
- **Requisitos:** R16; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** G6 o informe NO-GO; sin puntuación engañosa.
- **Pruebas necesarias:** Fonemas/variedades/hablantes no vistos.
- **Complejidad estimada:** Investigación, sin horas comprometidas.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B31. Evaluar IA Moto autónoma

- **Fase / prioridad:** Opcional / P3.
- **Descripción y objetivo:** Comprobar opción sin PC.
- **Dependencias:** B03–B06,B25.
- **Requisitos:** R18; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Comparación eu y consumo sostenido con variante real.
- **Pruebas necesarias:** G1/G2/G4/G8 adaptados a móvil.
- **Complejidad estimada:** Investigación.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B32. Ampliar A2/B1 y después B2

- **Primera entrega B32, 07/12/2026; B32 y R15 ABIERTOS.** Unidad original «¿Qué autobús me conviene?», seis actividades de lectura, A2 `proposed`, revisión `pending`, práctica `source_checked_personal`. Calentamiento A1, horario/aviso guiados, explicación libre pendiente y tarea final con nuevos datos, cancelación de sábado, hora límite y parada. [Material y mapa HEOC](../contenido_personal_b32/README.md), [pruebas ejecutadas, uso y pendientes](../prototipo_b07n/evidencias/b32/RESULTADOS.md).
- **Alcance:** dos paquetes personales con concesiones independientes, fijadas por identidad/manifiesto/dossier; B20 conserva bytes, identidades y progreso. No cambia admisión estricta, cuarentena, banco reservado, B24 ni exclusión B28. Sin nivel asignado, IA, audio, B31 o curso A2–B2 completo. Pendientes: más unidades, revisión externa para aceptación formal, niveles posteriores, retención y transferencia diferidas.


- **Fase / prioridad:** Posterior / P2.
- **Descripción y objetivo:** Completar currículo con revisión.
- **Dependencias:** B20.
- **Requisitos:** R15; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Mapa de descriptores, contenido y evidencias por nivel.
- **Pruebas necesarias:** Tareas nuevas y revisión externa.
- **Complejidad estimada:** XL, autoría separada.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## Reglas de ejecución

Continuar por B09 conforme a B08.N; B07.N permanece cerrado. La ruta IA conserva sus propias dependencias. La autorización y el alcance de cada encargo gobiernan su ejecución; B09 no se inicia en esta rama. Mantener relación tarea→requisito→prueba→resultado. No continuar una dependencia crítica con FAIL sin registrar reducción de alcance o alternativa validada. BLOCKED por revisión/derechos no significa PASS. [TESTING](TESTING.md), [ROADMAP](ROADMAP.md) y [AGENTS](../AGENTS.md) gobiernan el orden.
