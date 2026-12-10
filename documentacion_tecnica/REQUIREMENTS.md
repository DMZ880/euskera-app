# Requisitos y trazabilidad

## Alcance actual decidido por el usuario · 08/12/2026

R11 (tutor), R12 (conversación IA), R14 (sync), ASR/TTS y requisitos experimentales asociados quedan **fuera de esta versión**, no cumplidos ni pendientes de cierre. R13 se limita a correcciones fiables de ejercicios contrastados y modelos/autoobservación para producción libre; no se promete corrector general. R15 pasa a curso A1 y después A2; B1/B2 fuera de esta entrega. R01 mantiene la base Windows/Android, con comprobación acotada al entorno de entrega, sin aceptación en muchos dispositivos. NF06/NF07 y gates exclusivamente IA/sync no generan trabajo actual. Continúan contenido, fuentes/permisos, progreso, vocabulario/repaso, copias, privacidad y uso offline. La escucha humana permanece como hueco educativo; una actividad sin revisar no obtiene aprobación por esta decisión. [Decisión y estimación](DECISIONS.md#cambio-de-rumbo-personal-a1--a2--08122026). Las entradas inferiores conservan la trazabilidad histórica.

## Incremento educativo D05 · 08/12/2026

R02/R03/R05/R08/R09/R15 avanzan con una tercera unidad personal: datos sencillos, repertorio contrastado/variantes, pendientes sin penalización, tres expresiones guardables y nueva ficha de transferencia. R01 comparte los mismos artefactos en Windows/Android. [Alcance y fuentes](../contenido_personal_d05/README.md), [cobertura real por destreza](../contenido_personal_d05/SECUENCIA.md) y [validación](../prototipo_b07n/evidencias/d05/RESULTADOS.md). No se cierran R15 ni R11–R14; escuchar, oral, revisión profesional y aceptación física permanecen pendientes.

R05/NF04: el origen de las tarjetas se comprueba fuera del hilo de UI, con espera explícita y revalidación al usarlo. La validación global de rendimiento/volumen y dispositivos sigue abierta; no se declara una medición p95 a partir de este arreglo.

## Corrección de experiencia · 07/12/2026

El encargo integral actual autoriza corregir producto e interfaz. R01/R02/R05/R07/R09/NF05 reciben catálogo automático, navegación por tareas, continuidad al cambiar de sección, lectura/respuesta/repaso accesibles y controles técnicos separados. R15 continúa incompleto, igual que tutor real, conversación oral, corrección libre y sync segura. [Auditoría actual](AUDITORIA_ENTREGA_2026-12-07.md) y [resultados estrictos por plataforma](../prototipo_b07n/evidencias/ux/RESULTADOS.md) prevalecen para conocer el estado actual; los apartados Bxx conservan su evidencia histórica.

## B27 — NF03/NF05, aceptación abierta — 07/12/2026

NF03: borrado de perfil/tarjeta y derivados con recuperación, marcas mínimas, control de copias internas y límites externos visibles; 12 pruebas de privacidad PASS dentro de las 256 JVM. NF05: correcciones incrementales de teclado, foco, semántica y escala; el último retorno Guardar→Repaso y su smoke, lector real, TalkBack y Moto siguen pendientes. No se cierran NF03/NF05 ni G7/G8 de forma global. [Mapa](B27_ACCESIBILIDAD_PRIVACIDAD.md), [evidencia y límites](../prototipo_b07n/evidencias/b27/RESULTADOS.md).

## B26 — R14/F51–F52 y NF02, avance parcial (06/12/2026)

Motor local de eventos implementado: lecciones B12/B20, vocabulario y repasos B15 entre dos perfiles aislados, sin duplicados al reintentar, conflicto lógico y borrado terminal; migración física SQLite 4 con copia/rollback, B16 manual conservado. [Contrato](B26_SYNC_EVENTOS.md), [pruebas y límites](../prototipo_b07n/evidencias/b26/RESULTADOS.md). **R14/F51–F52 completos siguen abiertos**: no hay transporte LAN seguro, TLS/pinning/pairing y cliente/Keystore Android faltan. B21 conserva loopback y `LanSync.enabled=false`; no es PC↔Moto. NF02/G7/G8 globales abiertos, 57 casos físicos B13 NOT_RUN. Merge B25 no equivale a aceptación física. Esta actualización amplía las referencias históricas que siguen.

## B24 — avance acotado, 06/12/2026

R05/R13 reciben [registro de errores](B24_ERRORES_CONFIRMADOS.md) desde una negativa documentada de B20, propuesta pendiente, fundamento/fuentes visibles, confirmación personal explícita, repaso y retractación terminal. Variantes/dudas/ASR y producción B23 excluidos; retiro de efectos activos con historial conservado y tarjetas independientes intactas. Sin revisión profesional inventada, corrección libre ni cambios de B22/B23. **R13 integral, G5 y aceptación Moto siguen abiertos**; alcance/resultados por plataforma en [evidencias B24](../prototipo_b07n/evidencias/b24/RESULTADOS.md).

## B23 — avance acotado, 06/12/2026

R12/F19–F24 **no completados**: [Práctica guiada por turnos](B23_PRACTICA_POR_TURNOS.md) es andamiaje textual local con respuestas abiertas, objetivos variados, contexto propio conservado y ayuda de consulta configurable. No hay conversación generativa, voz, nivel adaptado, corrección automática, streaming, VAD, interrupción natural ni eco. B06/G5 y decisión B08.IA de cascada real pendientes. La ayuda B22 no convierte las respuestas en errores ni evidencia de dominio; sin B24.

## B21 — infraestructura independiente de IA, 05/12/2026

- R09: proceso opcional sin dependencia del arranque/estudio local; aviso visible y comprobación Windows de unidad personal B20/smoke/vocabulario/repaso/reapertura con gateway apagado PASS.
- R14: base de emparejamiento/autenticación Windows local implementada y probada; **sin sincronización** ni aceptación móvil/LAN. R14 completo permanece abierto.
- NF03: sin logs ni persistencia de códigos/audio/respuestas del servicio; credenciales/estado con DPAPI de usuario, rotación/revocación y límites de cuerpo/formato/plazos. Pruebas HTTP/DPAPI reales sobre datos sintéticos; no acreditan red segura ni borrado forense.
- 20/20 gateway, 190/190 JVM y recorridos Windows PASS; APK/Kotlin de instrumentación/lint Android compilan, **ejecución Android/Moto NOT_RUN**. B08.N no habilita modelos: B08.IA abierto y servicio explícitamente simulado. [Evidencia y límites](../prototipo_b07n/evidencias/b21/RESULTADOS.md).

## Continuación B20 — práctica personal contrastada, 05/12/2026

El usuario sustituye la exigencia de revisión profesional para su primera práctica de lectura Windows por contraste explícito con fuentes. R02/R03 disponen de una unidad original acotada con correcciones documentadas y recorrido normal; no se declara completado un curso A1 o su aceptación pedagógica integral. Estado `source_checked_personal`, permiso privado por artefacto, integridad y procedencia/limitaciones conservados. No se inventan revisores ni se promueven los pilotos antiguos. Banco reservado y R15 integral mantienen sus condiciones; las cuatro semanas no se inician. [Unidad y referencias](../contenido_personal_b20/README.md), [evidencia del recorrido](../prototipo_b07n/evidencias/b20/practica_personal/RESULTADOS.md). El diagnóstico B20 que sigue se conserva como histórico anterior a esta reducción de alcance.

## B20 — preparación, 05/12/2026

R15/F37–F40 siguen **BLOQUEADOS** para aceptación educativa: el inventario real no aporta unidad autorizada/revisada ni banco reservado aprobado. B20 deja [decisión y evidencia](../prototipo_b07n/evidencias/b20/INFORME.md), protocolo personal Windows/lectura con muestra inicial, cuatro semanas y retención/transferencia nuevas diferidas, y registro vacío. Es reducción de alcance explícita, no itinerario A1–B2, medición de cinco destrezas ni eficacia demostrada. Faltan también puesta en marcha con autoridad real y recuperación nativa ensayada ante capacidad B16 insuficientemente garantizada. No empezó el calendario ni se modificó código; B18/B19 y smoke histórico conservados. No se cierran R04/B13/G7/G8 ni ejecución Android.

## Actualización B16 — 05/12/2026

R07/NF02 implementan copia personal portátil ZIP v2, independiente de SQLite 3, con eventos B10/B12, tarjetas B14 y repaso B15/fechas originales, medios técnicos registrados, validación completa, previsualización, conflictos, doble importación sin escrituras y rollback SQL/archivos. Conserva lector v1 como subconjunto, sin inventar datos. Windows tiene evidencia de motor y ciclo UI con perfil vacío/reapertura; Android compila y lint no presenta NewApi con minSdk23. Ejecución Android/SAF y Moto permanecen pendientes/bloqueadas según la [evidencia B16](../prototipo_b07n/evidencias/b16/RESULTADOS.md); no se cierra paridad ni R07/NF02/G7/G8 globalmente. [Contrato y exclusiones](B16_EXPORTACION_IMPORTACION.md). Esta actualización prevalece sobre los pendientes B16 históricos de debajo. Pilotos A1 en cuarentena; 57 casos físicos B13 NOT_RUN.

**Actualización B15 (04/12/2026):** R05 añade programación de memoria de tarjetas B14 e historial de valoraciones B10 con FSRS 5.0 verificable, retención 0,90, carga ajustable, pausa/aplazamiento separados y próxima fecha tras reapertura. Errores lingüísticos confirmados siguen pendientes; FSRS no mide dominio. NF02 conserva esquema SQLite 3 y datos previos, con pruebas de rollback de append/proyección, duplicados y replay determinista. Windows técnico/UI verificados; ejecución Android/Moto y requisitos globales siguen abiertos. [Resultados y límites](B15_REPASO_FSRS.md). Esta actualización amplía el estado histórico B14 de debajo.

**Estado R05 (B14, 04/12/2026):** selección y consulta de acepciones declaradas en contenido admitido, frase/nota personal y tarjetas locales implementadas en alcance técnico. Historial de revisiones, errores confirmados y programación de repaso siguen pendientes; no se declara R05 completo. [Evidencia](B14_VOCABULARIO.md).
Ver [matriz](../MATRIZ_VIABILIDAD.md) para F01–F58; esos IDs son requisitos funcionales estables. Prioridad P1 = núcleo; P2 = extensión tras gate; P3 = opcional/investigación. No hay requisito «obligatorio» que obligue a fingir una capacidad sin evidencia.

## Obligatorios del núcleo
- R01: Windows y Android instalables; contenido y progreso local, sin cuenta obligatoria. F01–F03/F49.
- R02: unidades con objetivo comunicativo, prerrequisitos, explicación, ejemplo, práctica, producción y evaluación. F03–F15.
- R03: admitir variantes correctas de traducción, flexión y orden; las dudosas quedan pendientes. F05–F11.
- R04: reproductor con pausa/repetición/velocidad, grabación voluntaria, comparación y borrado. F12–F18/F42.
- R05: vocabulario contextual, selección→consulta→repaso, historial de revisiones y errores confirmados. F29–F32/F36.
- R06: plan modificable por dominio y destreza; evaluación nueva antes de recomendar nivel. F29/F39/F41.
- R07: exportar/importar copia versionada, sin pérdida ni duplicados. F52.
- R08: metadatos de licencia/revisión por recurso; distinguir texto/audio humano y sintético. F53–F55.
- R09: explicar qué está disponible offline y qué depende del PC, sin bloquear estudio por fallo IA.
- R10: no emitir acreditación; autoevaluación y métricas con cobertura visible.

## Objetivos obligatorios del producto ampliado, condicionados a prueba
- R11: tutor con fuentes, explicaciones iniciales en español y ejemplos eu; abstenerse sin base. F26–F28.
- R12: conversación libre por voz, mantener contexto, vocabulario ajustado y modos de corrección. F19–F24.
- R13: corrección escrita de ortografía, concordancia, casos, verbos, orden y naturalidad; separar regla normativa de preferencia. F16/F34.

Avance B22 (06/12/2026) para R11/R13: [consulta guiada local](B22_CONSULTA_GUIADA.md) en la unidad B20, con explicaciones españolas/ejemplos eu, citas por afirmación y abstención; variante válida separada de desconocido y modelo de orden. R11 con tutor generativo y R13 integral siguen condicionados a B04/B08.IA/G2/G3 y revisión competente. No se conectan modelos ni corrección libre por esta entrega.
- R14: sincronizar progreso PC/móvil sin servidor contratado; resolver duplicados, conflictos y borrado. F51–F52.
- R15: itinerario A1–B2 por destreza con contenido revisado suficiente; no confundir motor con curso terminado. F37–F40.

## Experimentales
R16: diagnóstico por fonema, sílaba, ritmo/entonación, articulación y registro de evolución calibrado. F43–F46.

**B30 — 07/12/2026:** [investigación resuelta con NO-GO para el diagnóstico automático](B30_CAPT_EU.md). R16/F43–F46 no se declaran cumplidos; ningún contraste validado y G6 local NOT_RUN. Los modelos ASR/alineadores eu y el reanálisis de resultados publicados no sustituyen voces L2 permitidas, anotación/acuerdo, variantes e intervalos por hablante. Se conserva la práctica de escuchar/grabarse/compararse sin nota ni diagnóstico, bajo los controles existentes.

R17: streaming con interrupción natural y eco. F23–F24.
R18: modelos autónomos en Moto sin PC. F50.
R19: estimación automática integral de nivel. F40.
R20: noticias adaptadas y generación de ejercicios sin revisión previa no se publicarán hasta evaluación.

## Opcionales
Gamificación, sinonimia amplia, sincronización remota fuera de LAN, variantes dialectales adicionales, nuevos sistemas operativos y distribución pública. La práctica básica de pronunciación sigue siendo P1 aunque el diagnóstico sea experimental.

## No funcionales
| ID | Requisito | Criterio |
|---|---|---|
| NF01 | Economía | Ningún flujo esencial exige API o servicio contratado; auditoría de dependencias y prueba offline. |
| NF02 | Integridad | Migración reversible con copia, transacciones y validación de paquetes; cero pérdida en batería de importaciones. |
| NF03 | Privacidad | Sin telemetría por defecto; audio no persistido salvo elección; borrado verificable. |
| NF04 | Rendimiento UI | Meta propuesta: interacciones de estudio p95 ≤200 ms con paquete local representativo; medir por dispositivo. |
| NF05 | Accesibilidad | Teclado, foco, tamaño de texto, lector de pantalla y feedback no dependiente del color. |
| NF06 | Trazabilidad | Resultado IA registra modelo/revisión/prompt/recurso; no almacena secretos. |
| NF07 | Voz | Metas y banco eu en TESTING; no fijar calidad a partir de otros idiomas. |
| NF08 | Mantenibilidad | Dominio sin inferencia; adaptadores sustituibles; contratos/migraciones versionados. |
| NF09 | Actualización | Cambiar modelo o contenido no invalida progreso sin migración explícita. |
| NF10 | Instalación | Sin privilegios admin innecesarios; permisos micro en contexto y backend personal optativo. |

## Trazabilidad de B08.N · 03/12/2026

[Decisión y matriz de evidencia](DECISION_B08_N.md): continuar con alcance reducido; B07.N cerrado. Estos resultados no completan requisitos de producto enteros.

| Requisito | Evidencia aceptada del spike | Límite / trabajo posterior |
|---|---|---|
| R01 / NF08 / NF10 | N01 Windows y compilación Android PASS; Kotlin/Compose y SQLite fijados. | Paridad/ciclos Moto y Windows limpio no acreditados; B25 conserva su gate. |
| R07 / NF02 | N02/N05 Windows del spike PASS. B10: 9 pruebas nuevas + regresión JVM PASS, copia SQLite, replay y migración v1→v2 con rollback en fixtures Windows; compilación Android PASS. | Requisitos completos abiertos: ejecución B10 Android y datos reales sin acreditar; formato portátil/medios B16 pendiente. Exportación Android API23–25 restringida por FAIL NewApi, resto de N05 Android NOT_RUN. [Evidencia B10](B10_EVENTOS_MIGRACIONES.md). |
| R03, conservación de texto | N03 Windows 24/24 y claves NFC separadas PASS. | No valida variantes lingüísticas ni cierra B11; batería Android no acreditada. |
| R04 / NF03 / NF10 | Fixtures y regresión de audio/permisos 0.1.1 automatizados PASS. | Audio/permisos físicos NOT_RUN en alcance señalado, UI solo 1× FAIL; B13/B25 antes de aceptación completa. |
| R09 | Continuidad del núcleo decidida sin depender de IA. | Diseño/base puede continuar; no es prueba de todo el flujo educativo offline. |
| R02 / R08 | B09 listo por B08.N favorable. | Manifiesto/contenido/revisión/derechos no implementados ni aprobados por B08.N. |

## Política de aceptación

R03/NF08 en B11: [motor técnico determinista y límites](B11_EVALUACION_DETERMINISTA.md), con huecos, ordenación y traducción, soluciones/variantes explícitas, restricciones y evidencia de revisión vinculada; `needs_review` ante insuficiencia y no-match abierto. Original y regla/versiones se conservan mediante el contrato B10. 28/28 pruebas B11 JVM Windows y 45/45 total PASS; Android compilado, ejecución NOT_RUN. Sin nueva dependencia IA/red ni aprobación lingüística: faltan importador/cuerpos ejecutables B09 y revisión/admisión real del piloto. R03 de producto y G7/G8 completos no se cierran con fixtures.

La trazabilidad B09 se concreta en [manifiesto 1.0.0, validación y límites](CONTENT_MANIFEST.md): R08 como contrato por artefacto con procedencia, derechos/acciones, revisión y evidencia separada; R02/R03 trazan objetivos, soluciones, variantes y rúbricas; NF02/NF08 aportan versiones, hashes, integridad y compatibilidad estricta. [Pruebas del contrato](../contenido_b09/COMPROBACIONES_B09.json) PASS, sin cerrar esos requisitos de producto completos. El piloto propio está en cuarentena por evidencia pendiente: no se ha aprobado contenido, unidad A1, evaluación, importador ni persistencia. Siguiente punto B10.
Un ejercicio cerrado se evalúa con soluciones revisadas; uno abierto puede devolver accepted/rejected/needs_review. El tiempo de respuesta no penaliza por sí solo: puede reflejar accesibilidad, interrupción o micrófono. R16/R19 no son bloqueos para liberar el MVP honesto. Ver [TESTING](TESTING.md) y [DECISIONS](DECISIONS.md).


## Trazabilidad B12 — 04/12/2026

- R02: cuerpos tipados, secuencia de cinco fases, recorrido offline e intentos conservados implementados técnicamente. Aceptación pedagógica BLOCKED por derechos/procedencia/revisión/input humano; no declarar unidad A1 aprobada.
- R03/R08: admisión externa B09 y definición íntegra B11 integradas; comparación declarada y abstención en tareas abiertas. Revisores/permiso reales del piloto pendientes.
- R04: sin audio educativo nuevo ni validación de pronunciación; input escrito solo, requisito completo pendiente de materiales autorizados/B13.
- R07/NF02/NF08/NF09: B10 conservado, eventos de recorrido versionados, importación idempotente, inmutabilidad y progreso histórico con contenido ausente/nueva versión comprobados con fixtures. Sin formato portatil nuevo ni cierre global de requisitos.
- R01/R09/NF05: código compartido y panel offline; compilación no sustituye ejecución Android, prueba manual de UI o accesibilidad. [Evidencia y límites](B12_LECCION_A1.md).


## Trazabilidad de cierre técnico B13 - 04/12/2026

- R04: FAIL técnico de tres velocidades Windows resuelto para WAV PCM16 mono16k mediante WSOLA y medición digital de duración/tono (tolerancia del 1 %). Aceptación de reproducción/captura física y Android/Moto pendiente; no se cierra R04 completo ni se acredita pronunciación.
- NF03/NF08: se mantiene validación estricta del medio, fuente intacta, procesamiento en memoria y grabación efímera excluida de respaldos. Regresión JVM 100/100 y Python 28/28 PASS, pilotos en cuarentena. No se confunde compilación/APK con ejecución Android ni fixtures con permisos reales.
- Evidencia actual y limitaciones: [cierre B13](../prototipo_b07n/evidencias/b13/cierre/RESULTADOS.md), [matriz física](../prototipo_b07n/evidencias/b13/MATRIZ_MANUAL.md). Estado previo preservado en B13_AUDIO y COMPROBACIONES_B13 originales.

## Seguimiento R06/F29/F39/F41 — B17 (05/12/2026)

Implementación técnica local del plan explicable y modificable por destreza, con prerrequisitos admitidos, incertidumbre/ayudas/antigüedad y alternativa sin bloqueo. Umbral provisional de producto, sin acreditación. No existe aún evaluación nueva admisible en el catálogo de práctica: no se asigna nivel ni se implementa banco B18. FSRS sigue separado del dominio. Perfil de evidencia por destreza, sin tiempo activo inventado; no cierra F41 completo ni eficacia/aceptación multiplataforma. [Contrato B17](B17_PLAN_ADAPTATIVO.md), [resultados observados](../prototipo_b07n/evidencias/b17/RESULTADOS.md).

## B18 vigente — 05/12/2026

R06/R15/F39 tienen una vía técnica reservada y resultados mínimos por destreza, separados de práctica y de B17/FSRS. No se asigna nivel ni nota global (R10). No hay banco A1 real autorizado/revisado: aceptación editorial/pedagógica B18 y R15 completo BLOQUEADOS; producto sin evaluaciones disponibles. Solo lectura cerrada revisada y escritura pendiente en el perfil técnico; escucha/oral sin formato admitido. SQLite 3/ZIP B16 v2 sin cambio, restauración de resúmenes sin banco/autoridad. [Contrato y evidencia B18](B18_EVALUACIONES_RESERVADAS.md). Android compilado no acredita ejecución; 57 físicos B13 NOT_RUN.

## B19 vigente — R06/R10/F41 (05/12/2026)

Implementación del panel offline con tiempo activo instrumentado desde señales verificables (sin minutos históricos inventados), recuerdo observado B15 separado de predicción FSRS y dominio B17, cobertura por destreza del catálogo disponible y recomendación explicable navegable. Ayudas, pendientes y correcciones retiradas explícitos; retiro excluye evidencia del refuerzo B17. Resumen B18 personal mínimo, sin banco real autorizado/revisado, nivel, nota global ni certificado. SQLite/ZIP sin DDL nuevo, compatibilidad B16 y reapertura comprobables. Validación por plataforma y eficacia pendientes se registran sin cerrar R06/R10/F41 globales, R15 o G7/G8 completos. [Contrato B19](B19_PANEL_PROGRESO.md), [resultados reales](../prototipo_b07n/evidencias/b19/RESULTADOS.md). Sin cambios ni cierre B13/R04, 57 físicos NOT_RUN.
## B25 vigente — R01/R09 (06/12/2026)

La APK 0.1.2 abre B20 sin cuenta/gateway, guarda una tarjeta y recupera paso/repaso; Progreso y ausencia de banco en Evaluaciones se comprobaron en emulador Android 36.1. SAF, Unicode original, rotación, segundo plano y denegación del micro tienen evidencia UI acotada; migración/rollback usan fixtures instrumentados. No se cierra R01/R09 multiplataforma ni G8 por falta de Moto, uso sostenido, captura/escucha física y ejecución API 23–25. [Resultados B25](../prototipo_b07n/evidencias/b25/RESULTADOS.md).

## B28 · trazabilidad acotada R08/NF10 (07/12/2026)

[R08/NF10 en la entrega local B28](B28_LICENCIAS_INSTALADORES.md): inventario y permisos por componente/archivo, exclusión de contenido personal/cuarentena y gate de contenido real; MSI por usuario/APK con perfil separado, sin cuenta ni gateway. Instalación/reapertura/actualización verificadas en Windows actual y emulador, con límites y firmas de prueba. No se cierran R08/NF10 globales, Moto ni G7/G8 por este resultado.

## B32, primera entrega personal (07/12/2026)

R15/F37 recibe una primera unidad original de lectura A2 propuesta, no acreditada, con mapeo HEOC y práctica guiada/final nueva. R15 integral, F38 noticias, F39 evaluaciones formales y F40 nivel integral permanecen abiertos; no se amplía banco reservado ni se transforma práctica en evidencia competente. [Uso y mapa](../contenido_personal_b32/README.md), [resultados por plataforma](../prototipo_b07n/evidencias/b32/RESULTADOS.md).
