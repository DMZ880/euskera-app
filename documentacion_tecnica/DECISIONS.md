# Registro de decisiones

## CI Windows compartida y medición · 12/12/2026

Se mantiene `Euskera CI` y se integra el recorrido UI en el mismo job para compartir compilación. Se acepta más espera de reloj a cambio de menos minutos de máquina. El [run 48901446962](https://github.com/DMZ880/euskera/actions/runs/48901446962) pasó lógica y falló en el catálogo automático de la UI. Por eso se mantiene la cobertura en borradores hacia main y cualquier fallo de ventana bloquea el check. No se omiten PR por rutas. El timeout conjunto es de 35 minutos y debe revisarse con ejecuciones hospedadas.

El JUnit de ese run suma 799,4 s de suites. BusA2Tests (170,0 s) y ErrorObservationTests (138,7 s) reúnen el 39 %. Se publican tiempos en el resumen para seguir su evolución sin reducir aserciones. Se exige todo el inventario en el job hospedado y se rechazan resúmenes Python sin el SHA esperado. Los trabajos locales conservan su propio alcance.

Ensayo local con Gradle 9.6.0 offline y dos directorios de salida distintos, midiendo solo `:desktop:testClasses --build-cache`. La primera compilación tardó 67,5 s y la segunda 10,2 s con compileKotlin y compileTestKotlin recuperadas. Es una sola pareja de medidas con otra batería en marcha. Los ocho merges de main del #31 al #38 modificaron Kotlin. El ahorro de una coincidencia exacta no se puede extrapolar a esos cambios. En CI se cachean solo descargas y se conserva la ejecución forzada. Volver a evaluar la caché de compilación si predominan PR sin cambios Kotlin. Véase [CI](CI.md).


## Personal 0.4.0 y gate de resultados · 11/12/2026

- **0.4.0 solo Windows.** `packageVersion` de escritorio pasa a 0.4.0 (tutor y voz locales). Android conserva 0.3.0/versionCode 5: fuera de alcance, sin nueva entrega. Sin cambio de esquema SQLite (4) ni ZIP (2); la base de 0.3.0 se abre sin migración.
- **Entrega separada.** `evidencias/personal_0.4.0/package-windows.ps1` escribe `entrega/Personal-0.4.0` y su inventario; `run-checks.ps1 -Block Package` lo usa y ya no puede reemplazar `entrega/Personal-0.3.0`.
- **Gate de resultados.** `ci/verify_test_results.py` + `ci/required_checks.json`: resultados nuevos, no vacíos, todas las suites obligatorias con su mínimo, sin fallos ni skips sin excepción versionada. Mínimos = recuento actual (294 JVM, 28 B09, 20 gateway); bajar uno es un cambio de cobertura visible.
- **Android en CI se mantiene** (lint y compilación): el código compartido sigue compilándose para Android y se conserva; retirarlo ocultaría roturas. Revisable si su coste o mantenimiento estorba al MVP Windows.

## Cambio de rumbo personal A1 → A2 · 08/12/2026

Decisión expresa del usuario: aplicación personal, curso coherente A1 y después A2; sin tutor IA, conversación IA, ASR/TTS, sync PC–móvil ni aceptación multidispositivo. Estos elementos salen del cierre actual: no se dan por implementados ni se conservan como obligaciones. B1/B2, publicación y experimentales quedan fuera de esta versión. La escucha con referencias humanas y la práctica oral personal no equivalen a esas funciones eliminadas.

Revisión enfocada sobre `ac3bc01`, con modificaciones documentales previas conservadas: ejecutable personal 0.3.0 presente; tres paquetes normales, 22 actividades (B20: 9, D05: 7, B32: 6), sin audio educativo incorporado en esos paquetes. Los 263 casos y recorridos Windows/Android son evidencia histórica D05, no pruebas repetidas hoy. Reutilizables: Kotlin/Compose, catálogo y evaluación determinista, SQLite4, ZIP2, vocabulario, FSRS, progreso y empaquetado. Reconstruir no resuelve la falta de contenido.

Recomendación técnica: continuar con la base. Retirar del texto del producto las promesas de IA/sync y conservar solo las ayudas locales que enseñen algo; B21, LAN/B26 y baterías de funciones excluidas no generan trabajo nuevo. Preservar datos/eventos y compatibilidad: quitar sincronización del alcance no autoriza a eliminar su esquema. No borrar archivos, ramas ni entregas.

Estimación provisional de esfuerzo activo, no calendario ni horas de estudio:

| Trabajo | Continuar | Reconstruir Windows/Android con alcance equivalente |
|---|---|---|
| A1 con contenido, escucha y cierre local | 90–150 h | 140–240 h |
| A2 posterior, adicionales | 100–170 h | 100–170 h |
| Total hasta A2 | 190–320 h | 240–410 h |

A1 reutilizando: ajuste del producto 3–5 h; autoría y contraste 65–100 h; escucha/práctica oral con material permitido 15–30 h; comprobación y entrega 7–12 h (90–147 h, redondeado a 90–150). Supuestos: alrededor de 16 unidades por nivel, 8–12 actividades por unidad y consolidaciones; B20/D05 reutilizados y B32 adaptado cuando existan sus prerrequisitos; sin modelo, framework ni banco profesional nuevo. Ese volumen es una hipótesis de coste, no prueba de cobertura. Recalcular con el tiempo real de las dos próximas unidades. El cierre exige mapear objetivos/destrezas A1/A2, resolver los huecos y comprobar tareas nuevas; no basta contar unidades.

Riesgos materiales: contraste de variantes, disponibilidad y permiso de audio humano, fallos reales de copias/actualización y revisión de producción abierta. Los rangos no incluyen esperas de terceros ni contratación de docente/locutor. Sin audio permitido no se da la escucha por cubierta; sin evaluación competente no se declara un nivel logrado. Si hace falta grabar y revisar audio desde cero, reestimar antes de comprometer ese bloque.

Propuesta de entrega reducida, sin sustituir el objetivo A1→A2: primer incremento Lugares y servicios, 6–10 h estimadas, lectura/ubicación/petición sencilla, 8–10 actividades contrastadas, vocabulario y transferencia con datos nuevos; completado y repaso conservados al reabrir. Es práctica inicial escrita A1, no A1 completo. Primer lote de tres unidades nuevas (lugares, números/horas y compra sencilla): 16–24 h estimadas, dependiente del coste real del primer incremento. Cada bloque debe entregar una unidad utilizable, tiempo real y comprobación proporcionada; no abrir una nueva fase documental.

## Unidad personal D05 · 08/12/2026

Seguir §7.2 del informe: ampliar práctica comunicativa antes de otro rediseño. D05 reutiliza admisión `source_checked_personal`, huellas del anfitrión y vocabulario nativo del cuerpo de unidad, sin nuevos adaptadores, permisos de red ni esquema. Diálogo/tareas originales y fuentes por respuesta; las variantes desconocidas y producción libre siguen pendientes. Se incrementa entrega personal a 0.3.0 y Android a versionCode 5, conservando applicationId/perfil y binarios 0.2.0 aparte. [Procedencia](../contenido_personal_d05/ORIGEN_PERSONAL.md) · [validación](../prototipo_b07n/evidencias/d05/RESULTADOS.md).

La aceptación detecta un ANR al abrir repaso: verificación de paquetes dentro de la composición. Se ejecuta en `Dispatchers.IO` y se presenta un estado de espera; cambios de tarjeta/proyección/revelado renuevan el estado. La selección de sesión y cada valoración mantienen su comprobación actual de integridad, admisión y acepción antes de escribir. Una prueba con paquete alterado comprueba que la tarjeta personal se conserva y el origen deja de admitirse. El runner Android limita cada recorrido a 180 s y trata ANR/timeout como FAIL.

## Experiencia personal y auditoría integral · 07/12/2026

El usuario autoriza revisión integral y correcciones efectivas de uso/interfaz, con fecha objetivo 08/12 por la tarde. Se conserva Kotlin/Compose, contratos, originales, SQLite4 y ZIP2, y se prioriza el flujo real de estudio. Navegación y estado de la sesión se separan de diagnósticos; las fuentes públicas se enlazan, sin incorporarlas automáticamente como curso. Versión personal 0.2.0 y entrega con runtime se distinguen de B28/0.28.1 vacío. No hay motivo técnico para simular tutor/voz/sync ni cerrar R15. [Auditoría](AUDITORIA_ENTREGA_2026-12-07.md) · [validación](../prototipo_b07n/evidencias/ux/RESULTADOS.md).

## B30 — NO-GO de diagnóstico automático de pronunciación (07/12/2026)

Se resuelve la investigación CAPT eu por la salida NO-GO del backlog. [Evidencia, comparación local priorizada, protocolo y reapertura](B30_CAPT_EU.md). Alineamiento/ASR y reconocimiento de phones no acreditan errores lingüísticos; los resultados publicados inspeccionados no permiten validar ningún contraste conforme a G6. Prueba acústica local NOT_RUN por falta del conjunto admisible de datos/etiquetas/modelo; R16/F43–F46 siguen abiertos. No se contratan evaluadores, inventan anotaciones ni se amplía la excepción personal B20 a voz. Se conserva referencia, grabación y comparación sin nota/diagnóstico, con límites existentes. Sin funciones nuevas, cambios de CI/UI ni inicio de B31/B32.

## D38 — B27: purga recuperable y accesibilidad incremental — 06/12/2026

Se mantiene SQLite4/ZIP2. La eliminación explícita suspende guards de borrado dentro de una transacción, conserva marcadores mínimos y reconstruye proyección; solo después limpia archivos y compacta. Ante fallo no se restaura texto desde una copia. Retirar cuerpos inmutables de B26 exige retirar pares/cursores y renovar origen; no se inventa una operación de redacción incompatible dentro del protocolo existente. B16 conserva las marcas opacas y B27 rechaza copias antiguas conocidas. Correcciones de foco/semántica/escala sobre la UI actual. [Tradeoffs y mapa](B27_ACCESIBILIDAD_PRIVACIDAD.md).

## D37 — B26: diario transaccional y LAN bloqueada (06/12/2026)

Autorización expresa de desarrollo B26 en rama preparada desde merge B25. Se incorpora diario de operaciones a la misma SQLite (v4), para confirmar progreso/ediciones/cursor reconstruible juntos antes del acuse; no se usa un archivo lateral con otra transacción. IDs estables, reloj Lamport, cursores contiguos por origen y desempate total permiten reenvíos y orden invertido sin depender del reloj de pared. FSRS conserva valoraciones y reconstruye desde historia; marcador versionado b26-1 habilita orden lógico y tiempo efectivo no decreciente, manteniendo el replay histórico sin marca. Nuevas tarjetas usan UUID determinista, tarjetas legadas no se remapean silenciosamente. Tombstones terminales conservados también por B16 manual; no compactación ni borrado forense. [Contrato y tradeoffs](B26_SYNC_EVENTOS.md).

TLS/pinning/identidad/pairing y almacenamiento Android seguro no están implementados/verificados. Se termina el motor con dos perfiles locales y se deja LAN deshabilitada, sin extender HTTP B21 ni tocar ajustes del sistema. Autorización del harness no equivale a transporte autenticado. R14/G7/G8 completos y 57 físicos B13 abiertos; sin PC↔Moto, B27 o IA. [Evidencia](../prototipo_b07n/evidencias/b26/RESULTADOS.md).

## D36 — B24: confirmación personal con respaldo delimitado (06/12/2026)

Se añade un único vínculo documental de corrección: hueco B20 gap-ni, respuesta user exacta zara, primera persona naiz, definición/paquete/traza/fuentes fijados. No se generaliza rejected/no-match a error. B22 sigue como fichas y B23 sin evaluación/persistencia. Confirmación local es elección de estudio, no revisión profesional; retirada terminal enlaza B19/B17 sin cambiar originales ni tarjetas B14. Cola propia reutiliza Fsrs5/configuración B15 sin ajustes. Eventos estrictos b24-1 sobre log B10; sin DDL o formato ZIP nuevo. B16 preserva prefijos, deduplica y rechaza historias divergentes. Datos mínimos y revalidación antes de cada acción que activa repaso. [Contrato, tradeoffs y límites](B24_ERRORES_CONFIRMADOS.md).

## D35 — B23: andamiaje explícito sin cascada aprobada (06/12/2026)

La petición autoriza desarrollo posterior al límite documental histórico de AGENTS. B06/G5 carecen de evidencia de cascada y B08.IA no aprueba componentes; B13 conserva aceptación física pendiente, B21 es simulado y B22 es consulta preescrita. Se entrega **Práctica guiada por turnos** textual, sin interlocutor simulado. Cuatro objetivos distintos relacionados con el primer encuentro B20; las consignas originales españolas no enseñan nuevas reglas eu ni fuerzan una frase. El alumno elige entre propuestas preescritas y conserva sus palabras completas como contexto; no se extraen entidades ni se inventa aceptación de la propuesta. Ayuda por consulta B22 al final de turno/sesión o ninguna, defecto sesión; cobertura de identificación declarada y abstención fuera de ella. Sin evaluación, errores B24, persistencia, servicios, voz o cambios de audio. [Contrato y evidencia](B23_PRACTICA_POR_TURNOS.md). R12/F19–F24/G5 continúan condicionados a evidencia integrada y decisión B08.IA aplicable; esta entrega no los cierra.

## D34 — B22: consulta guiada mientras no haya modelo aprobado (06/12/2026)

B04/G2/G3 y B08.IA no respaldan un modelo real; B21 es simulación de infraestructura. Por encargo expreso se implementa una consulta guiada local útil desde B20, con originales preescritos y búsqueda es/eu sobre un catálogo cerrado. Elegir una ficha es explícito: coincidencia léxica no se convierte en respuesta ni juicio sobre una frase libre. Correspondencia afirmación/fuente exacta y abstención técnica ante cambios; respaldo parcial mostrado como uncertain, sin falsa corrección de variantes/órdenes. Sin nuevo índice de documentos, inferencia, red de consultas, BD, modelo descargado o permisos del sistema. [Contrato](B22_CONSULTA_GUIADA.md), [contraste y permisos](../prototipo_b07n/evidencias/b22/FUENTES.md). Sin revisión profesional ni cierre de G2/G3; seis fichas no bastan para declarar tutor general o R13 completo.

## D33 — B21, localhost independiente de modelos (05/12/2026)

El encargo expreso autoriza B21 después de B20 sin aprobar B08.IA. Proceso opcional Python 3.14.3/biblioteca estándar existente para limitar dependencias y no acoplar red/modelos al dominio Kotlin/B10; servicio de prueba identificado. Primero se cierra localhost/deny-all/degradación B20, después emparejamiento/rotación/revocación. Consola administrativa local en lugar de administración HTTP; código 8 cifras/120 s/5 intentos y confirmación de UUIDs, ticket de recogida único y tokens por dispositivo. DPAPI de usuario Windows, hashes de tokens en servidor, reemplazo atómico y exclusión de instancia. Sin fallback inseguro para otros sistemas.

Toda dirección distinta de `127.0.0.1` se rechaza; HTTP loopback no autoriza LAN. Canal TLS/identidad/pinning, Android/Keystore y PC↔Moto pendientes. `http.server` limitado a infraestructura personal localhost; exposición futura exige revisar transporte/amenazas y validarlo, sin heredar aceptación. Sin sync, inferencia ni piloto B20 iniciado. [Contrato y recuperación](../prototipo_b07n/gateway_b21/README.md), [evidencia](../prototipo_b07n/evidencias/b21/RESULTADOS.md).

## D26 - B15, FSRS 5.0 y memoria separada de políticas

04/12/2026. Se porta `LongTermScheduler` de ts-fsrs 4.1.0, FSRS 5.0, MIT, con fuentes fijadas por tag/árbol/blobs y cinco vectores oficiales (45 transiciones). Perfil oficial sin pasos intradía ni fuzz; no es la versión más reciente. Pesos generales, retención 0,90, sin optimización por usuario. El cálculo puro no depende de UI/SQLite. Configuración íntegra en cada `review_recorded` B10; fecha real UTC y orden de empates explícito permiten replay sin reloj actual. SQLite permanece en 3, sin DDL nuevo ni cambio del historial previo.

Aplazar/pausar/reanudar son políticas separadas que no alteran memoria ni cuentan como recuerdo/olvido. Calendario Europe/Madrid; FSRS usa segundos UTC. Carga de sesión acotada sin eliminar pendientes. No se asigna dominio lingüístico ni se adelanta B17. Se mantienen los checks y se amplía el smoke real con valoración/fecha exacta tras nueva JVM, conservando su detección negativa. [Contrato y resultados](B15_REPASO_FSRS.md). Reabrir al cambiar modelo/configuración o perfil intradía, medir volumen/concurrencia, obtener evidencia Android/Moto o abordar B16. No atribuir PASS al worker estándar bloqueado ni eficacia pedagógica a vectores técnicos.

## D24 · B14: identidad y persistencia local

Se guarda la forma exacta y el ID de acepción versionados, sin normalización destructiva ni clave basada solo en lema. La misma forma/acepción en otro paso es idempotente y preserva edición personal; el importador rechaza significados contradictorios con la misma identidad. Una forma o acepción diferente conserva otra tarjeta. SQLite v3 usa migración aditiva transaccional y copia previa. El ZIP técnico v1 falla si omitiría tarjetas. Recuperación manual sin calendario; exportación portátil y borrado se difieren. [Motivación y pruebas](B14_VOCABULARIO.md).
Actualizado 03/12/2026. Las decisiones iniciales del 02/12 son de diseño del estudio; D03/D04 y D19 reflejan la evidencia mergeada B07.N y el cierre documental B08.N. D20 registra el contrato B09, D21 el alcance mínimo B10 y D22 el evaluador técnico B11 con validación parcial. La autorización de cada encargo conserva su alcance.

| ID | Decisión / estado | Alternativas consideradas | Motivo y consecuencia | Reabrir cuando |
|---|---|---|---|---|
| D01 | Núcleo offline, aceptada | Nube obligatoria | Gratuidad y continuidad; IA opcional. | Cambie restricción económica. |
| D02 | Arquitectura C, aceptada | Todo móvil, PC solo, servicio central | PC tiene GPU; móvil puede estudiar sin ella. | P0 demuestre IA móvil equivalente. |
| D03 | Kotlin/Compose, continuar en el ámbito B07.N | Flutter, MAUI, Tauri, dos UI nativas | Spike/empaquetado Windows y compilación Android PASS; versiones verificadas en [B07.N](../prototipo_b07n/DECISIONES.md). Audio físico/paridad conservan límites [B08.N](DECISION_B08_N.md). | Fallo reproducible del stack que no pueda aislarse en adaptador; sin reabrir el hito cerrado. |
| D04 | SQLite mediante AndroidX sqlite-bundled 2.7.1, continuar | Room alpha, SQLDelight no verificado, servidor SQL | N02/N03/N05 Windows PASS, motor 3.50.1; fuentes compartidas compiladas para Android, baterías físicas sin extrapolar. [B08.N](DECISION_B08_N.md). | Ampliación de esquema/adaptador en B10/B16 o fallo concreto de plataforma. |
| D05 | Latxa8 candidato, no aprobado | Salamandra7/2, LLM general, 70B | Evidencia eu; comparar castellano y coste de licencia. | Banco G2 o distribución. |
| D06 | No integrar SFE C1 | Usarlo de corrector A1–B2 | Nivel y condiciones de investigación incompatibles con promesa. | Permisos nuevos y validación nivel objetivo. |
| D07 | ASR small como primer ensayo | large, Conformer, wav2vec2 | Menor carga; cifras de WER no comparables entre corpus. | G1/G5 elijan mejor combinación. |
| D08 | TTS eu específico a validar | Voz genérica, Piper sin auditoría, MMS | Referencias y licencias por capa; no garantía pedagógica por ficha. | G4 y portabilidad frontend. |
| D09 | Práctica de pronunciación en MVP; diagnóstico experimental | Score por transcripción/DTW | Evitar feedback fonético falso. | G6 supere calibración. |
| D10 | Cascada por turnos | Voz-a-voz de calidad no verificada | Permite medir y sustituir módulos; menor complejidad inicial. | Evidencia eu de alternativa y recursos. |
| D11 | FTS/metadatos primero | RAG solo vectorial | Trazabilidad de conceptos y menor coste; embeddings no demostrados eu. | G3 muestre mejora. |
| D12 | FSRS y reglas, aceptada | LLM decide cada repaso, SM-2 | Memoria reproducible y sin inferencia; FSRS no mide nivel. | Datos indiquen necesidad de ajuste. |
| D13 | Eventos de progreso | Sincronizar archivo SQLite vivo | Idempotencia y conflictos controlables; más implementación. | Requisitos de sync cambien. |
| D14 | Contenido propio y enlaces | Empaquetar PDFs/web públicas | Derechos no establecidos; preservar publicación futura. | Licencia/permiso explícito verificado. |
| D15 | B1 central, B2 condicionado | Prometer B2 en año | Objetivo funcional y evaluación real. | Nuevas muestras y carga sostenible. |
| D16 | No cuenta cloud ni telemetría | Analítica SaaS/freemium | Minimización y coste sostenible. | Usuario cambie requisitos y se analicen consecuencias. |
| D17 | Publicación sin backend central | GPU del autor sirve a todos | Evitar costes proporcionales al número de usuarios. | Exista financiación explícita. |
| D18 | Documentar versiones sin lockfile falso | Copiar latest y matrices no probadas | Compatibilidad documental no es compilación verificada. | Fase 0 fija artefactos y pruebas. |
| D19 | B08.N completado: continuar con alcance reducido | Bloquear todo el núcleo; declarar PASS global | [Decisión y evidencia por área](DECISION_B08_N.md): base offline Windows viable; captura física y paridad/respaldo Android restringidos. IA no bloquea. Habilitó B09; su estado actual figura en D20. | Nueva evidencia específica del módulo o cambio de alcance; conservar B07.N cerrado. |
| D20 | B09: contrato editorial 1.0.0 y gates de evidencia, completado | Confundir backup/manifiesto; confiar en aprobación declarada por el paquete; inventar revisión del piloto | [Esquema y referencia offline](CONTENT_MANIFEST.md), sin dependencias externas. IDs/versiones/hashes y evidencia por artefacto en registro local separado. Rechazo/cuarentena antes de estudio/distribución. Piloto propio borrador; aceptación positiva solo hipotética en tests. Igualdad estricta de versión prioriza control de permisos frente a extensibilidad. Siguiente B10 sin iniciar. | Evolución explícita de esquema/importador, nueva evidencia de permisos/revisión o necesidad de otros idiomas/perfiles; no aprobar contenido por el mero cierre B09. |

## D21 · Persistencia mínima B10, validación parcial

Se amplía el SQLite existente a esquema 2, sin dependencias nuevas. Puerto educativo independiente de UI y log append-only separado de los fixtures B07.N; eventos v1, proyección v1 y replay por `(logical_time,device_id,event_id)`. Se elige caché JSON reconstruible y replay completo por escritura frente a añadir de antemano tablas de contenido, scheduler o sincronización. Coste lineal, volumen de producto aún no medido.

Migración aditiva v1→v2 sin convertir textos técnicos en evaluaciones; copia SQLite consistente previa y todos los pasos pendientes/marcadores en una transacción. Cuerpos inválidos/incompletos se preservan con incidencias; sobres inválidos fallan sin acuse. `accepted`/`rejected` exigen procedencia/referencia declaradas; hipótesis IA/ASR quedan `needs_review`. No se implementa ni valida el motor B11 ni autoridad editorial externa.

Se conserva el ZIP v1 del spike solo donde representa todo su ámbito; con eventos B10 exportar ese ZIP se rechaza explícitamente y se ofrece el método de copia SQLite completa. Se pospone un nuevo formato portátil a B16 para evitar un respaldo silenciosamente incompleto. Medios externos no incluidos en la copia SQLite. [Contrato](DATA_MODEL.md), [evidencia y límites](B10_EVENTOS_MIGRACIONES.md): 9 pruebas B10 y 8 de regresión JVM PASS Windows, compilación Android PASS; no equivalen a ejecución B10 Android ni cierre R07/NF02/G7/G8.

Reabrir al integrar el productor educativo, cambiar versiones de evento/proyección, medir volumen o implementar backup portátil/borrado/sync en sus tareas propias. Se preserva el alcance reducido B08.N y los derechos pendientes B09.

## D22 · B11, comparación explícita y abstención

Se implementa el núcleo tipado de evaluación separado de UI/persistencia/IA, con regla `declared-exact` 1.0.0. Alternativas descartadas: similitud textual, variantes generadas, orden único implícito, normalización general destructiva o usar el piloto como aprobado. Se comparan respuestas completas declaradas bajo restricciones ejecutables conocidas y contexto editorial fijo. Solo un conjunto cerrado revisado permite rechazo por no-match; en repertorio abierto se deja pendiente. Opciones textuales estrictas por defecto, opt-ins acotados/versionados; diacríticos conservados.

La evidencia confiable separada enlaza admisión y revisión competente a la definición completa mediante fingerprint. No se implementa un registro falso ni un importador sustituto: B09 no tiene cuerpos ejecutables completos ni adaptador Kotlin. Esto bloquea la integración con contenido real, permite probar el mecanismo y conserva la cuarentena del piloto. El puente B10 reutiliza `evaluation_ref` como traza serializada versionada sin modificar eventos/esquema/proyección. Se preserva el original y no se reevalúa durante replay.

[Pruebas, reglas, comandos y límites](B11_EVALUACION_DETERMINISTA.md): 28 B11 y 45 total JVM Windows PASS, Android compilado y ejecución NOT_RUN; B09 28 tests PASS y cuarentena esperada. Reabrir al definir cuerpos/importador, nuevas restricciones o normalizaciones, ampliar plataforma/runtime Unicode o disponer de revisión/admisión reales. No se cierran R03 de producto ni G7/G8 completos.

Fuentes y fundamentos completos: [informe](../INFORME_VIABILIDAD.md) y [SOURCES](../SOURCES.md).


## D23 — B12, integración técnica y aceptación pedagógica separadas

Se implementan importador Kotlin B09 y cuerpos ejecutables 1.0.0 dentro del encargo explícito B12, usando las dependencias mergeadas presentes en la base. Se elige un perfil textual para `consult`/práctica y se rechazan medios no soportados; no se reinterpreta el piloto B09 ni prosa como código. Autoridad externa y dictamen íntegro B11 antes de estudio, vacíos por defecto. Alternativas descartadas: autoaprobación por metadatos, variantes inventadas, copiar materiales del usuario, ejecutar borradores y aceptar por compilación.

Catálogo privado de instantáneas inmutables, staging/renombrado e idempotencia dentro de un proceso; no se cambia SQLite 2. B12 proyecta sus checkpoints desde el log B10 opaco, y envuelve la traza B11 con contexto completo para preservar historia por paquete/versión. Una tarea enviada/pending permite seguir sin calificar dominio. Copia de contenido/autoridad y respaldo portatil siguen fuera del contrato SQLite B10.

[Alcance, evidencia y límites](B12_LECCION_A1.md): piloto propio en cuarentena, sin derechos/revisión/input humano aprobados. Pruebas JVM separadas de APK compilado y ejecución Android no realizada. Reabrir al recibir dictamen/permiso verificable, ampliar cuerpos/medios, medir UI/volumen/concurrencia y completar plataformas. No anticipa vocabulario, FSRS, adaptación, tutor, sincronización ni publicación.


## D24 - Cierre técnico B13, cambio temporal Windows

Se implementa WSOLA propio en Kotlin para el perfil B13 WAV canónico PCM16 mono16k, sin nuevas dependencias, resampling ni temporales de disco. Ventana 40 ms/salto 10 ms y búsqueda ±10 ms por similitud, normalización de solapamientos, duración de salida redondeada a muestras; 1× conserva bytes. El perfil de admisión sigue limitado a 30 s, aunque la reproducción a 0,75× llega a 40 s. Alternativas descartadas: variar frecuencia de muestreo (cambia tono), incorporar un decodificador genérico/ejecutable externo o fingir aceptación mediante selección UI. Puede haber artefactos de transitorios; no hay garantía de transparencia perceptual. Fundamento, autoría y límites en [RESULTADOS](../prototipo_b07n/evidencias/b13/cierre/RESULTADOS.md).

El FAIL de implementación Windows queda resuelto mediante medidas digitales con tolerancia de tono del 1 % y longitud exacta a ≤0,5 muestra; 100 métodos JVM y 28 Python PASS. No se cierra B13 físico: instrumentación Android y ADB siguen BLOCKED y unitarios Android NO-SOURCE. Escucha humana, permisos, rutas, suspensión/cierre y limpieza observada siguen NOT_RUN. Reabrir al ampliar formatos/velocidades, detectar artefactos en escucha o disponer de ejecución/dispositivos. No cambiar permisos globales/drivers para evadir los bloqueos; preservar pilotos y evidencia histórica.

## D25 - Regresión funcional de interfaz Windows (04/12/2026)

Se añade un job separado para recorrer la ventana real del prototipo mediante accesibilidad Java/Compose, sin dependencias nuevas ni referencias visuales. Se extrae el anfitrión desktop a `runDesktop` para inyectar el catálogo y perfil exclusivos de test; el entry point normal conserva autoridad vacía por defecto. Fixtures y arnés solo en fuentes de test. Las descripciones accesibles preservan el contenido de estado y proporcionan selectores estables para un futuro rediseño.

La reapertura usa otro proceso JVM y comprueba el siguiente paso y la tarjeta desde UI. Una eliminación deliberada de tarjetas solo en la BD temporal debe provocar la aserción específica de tarjeta ausente; no se acepta cualquier error como prueba negativa. Se mantiene la regresión existente y se distinguen los bloqueos del worker local de los resultados del lanzador JUnit alternativo. [Contrato, comandos, resultados y límites](UI_SMOKE_WINDOWS.md). No acredita apariencia, entrada física, accesibilidad completa, Android, pedagogía ni ejecución hospedada. No modifica protecciones remotas.


## D26 — B16, respaldo personal lógico versionado

ZIP v2 con SQLite fuente 3 independiente; conserva v1 como lector de subconjunto. Se elige serialización lógica bajo transacción y restauración en la conexión abierta con validaciones/IDs estables frente a copiar o sustituir una BD viva. Inventario de medios por hash/tamaño y proyección FSRS de comprobación evitan respaldos parciales o fechas dependientes de la hora de restauración. Ediciones/historiales distintos son conflicto, sin política de sincronización implícita. Catálogo curricular y autoridad editorial se reinstalan por separado; nunca se confían aprobaciones incluidas en una copia.

Publicación de ZIP nuevo mediante File.renameTo en vez de NIO API26 mantiene minSdk23; no se borra una copia previa para sobrescribirla. Medios nuevos con staging/fsync, rollback y journal de recuperación confirmado contra SQLite. Archivo existente o dato divergente no se reemplaza silenciosamente. Sin cifrado/firma, explicado antes de exportar/importar. Alternativas descartadas: ZIP v1 aparentemente completo, paquete SQLite sin medios, recalcular con Instant.now(), autoaprobar currículo o fusionar historiales FSRS. [Contrato, límites y evidencia por plataforma](B16_EXPORTACION_IMPORTACION.md). Android/SAF, hardware físico y escritores concurrentes conservan pendientes explícitos; no se afirma paridad por compilar.

## D27 — B17, recomendaciones reconstruibles y orientativas

Se deriva el plan del historial B10/B12 y trazas B11 vigentes para contenido admitido, sin tablas nuevas ni migraciones innecesarias. El uso de ayudas se conserva en su campo B10 ya definido y B16 lo respalda íntegro. Metadatos de planificación opcionales en la unidad revisada; no se extraen relaciones lingüísticas de prosa ni se autoaprueba contenido. El grafo inválido impide inferir preparación, pero no bloquea práctica.

Dos ocasiones ≥80 % más transferencia se aplican como umbral provisional, con 24 h entre muestras y peso que se reduce a la mitad cada 30 días. Se exige novedad registrada y contexto distinto; se conservan incertidumbre, revisión humana y ayudas desconocidas. No se recomienda nivel porque aún no hay banco nuevo admisible. FSRS solo complementa el plan; foco de sesión explícitamente transitorio. Alternativas descartadas: dominio a partir de tarjetas/checkpoints, tomar reintentos como ocasiones, IA como juez, tablas de dominio sin respaldo o avanzar automáticamente por puntuaciones. [Contrato, resultados y límites](B17_PLAN_ADAPTATIVO.md).

## B18 — particiones y resultados mínimos (05/12/2026)

Capacidad reservada distinta de ContentRepository y catálogos emparejados; reutilizar validación, no accesores de estudio. Exposición durable antes de mostrar. Resultado personal mínimo sin originales/traceJson para evitar filtración de claves por B16; no hay revisión humana posterior implementada. Perfil textual parcial; rechazar medios/oral en evaluación antes que atribuirles medición inexistente. No inferir nivel ni completar B18 pedagógico sin banco real. [Justificación y límites](B18_EVALUACIONES_RESERVADAS.md).

## D30 — B19: medir interacción, conservar incertidumbre (05/12/2026)

Panel local por eventos existentes; añadir dos tipos opacos versionados en vez de DDL. Tiempo opt-in con actividad/latidos/foco/UTC+monotónico, unión temporal y sin reconstrucción histórica; puede infracontar lectura pasiva. Retención autorreportada ≥24 h separada de predicción FSRS/dominio, mínimo provisional de cinco muestras para porcentaje. Retirada personal convierte evidencia efectiva a pendiente en B19/B17 sin cambiar original ni confirmar alternativas. Banco ausente no bloquea; solo resúmenes B18. Se conserva límite B16 de 1.000 eventos, con rechazo explícito si se excede. [Contrato B19](B19_PANEL_PROGRESO.md).

## D31 — B20: no iniciar sin material y muestra inicial (05/12/2026)

Decisión **Bloqueado**: dos paquetes de demostración en cuarentena no sustentan un piloto de aprendizaje. Se define el mínimo editorial y un [protocolo personal acotado a Windows/lectura](../prototipo_b07n/evidencias/b20/PROTOCOLO.md), con formas nuevas inicial/inmediata/diferida y transferencia en otro contexto; sin representar R15 o evaluación integral como completados. Ningún texto/aprobación generado sustituye dictamen competente. La autoridad vacía del lanzador exige puesta en marcha posterior con evidencia real; no construir otro cargador/demo sin contenido que conectar. Capacidad B16 no garantizada a 5 × 30 min/semana: preservar formato e historial y exigir copia nativa completa con app cerrada y ensayo de recuperación antes de D0. Registro manual mínimo reutiliza B18/B19, sin nueva instrumentación. [Motivos, evidencia y acción inmediata](../prototipo_b07n/evidencias/b20/INFORME.md).

## D32 — práctica original personal sin profesional externo (05/12/2026)

El usuario autoriza expresamente sustituir ese gate para su primera lectura personal por comprobación contra fuentes públicas exactas. Se añade una capacidad de admisión separada, con originales/dossier de hash fijado en el arranque Windows normal; no se cambia el schema B09, ni se rellenan revisores o dictámenes, ni se habilita contenido desde marcas autoafirmadas. Se conserva trazabilidad/permiso privado/integridad por artefacto y la incertidumbre de la generación IA. Estado propio `source_checked_personal`, no dominio competente. Respuestas/variantes comprobadas admitidas; solo negativas explícitas justificadas y desconocidos pendientes. El banco reservado no recibe la capacidad y conserva sus requisitos. Se elige una unidad cotidiana real y pequeña sobre identidades, sin tutor, red ni nueva instrumentación. D31/informes se conservan como histórico del piloto, que no comienza. [Material y expediente](../contenido_personal_b20/README.md), [comprobación](../prototipo_b07n/evidencias/b20/practica_personal/RESULTADOS.md).
## D33 — B25, catálogo personal Android y tarjeta mínima (06/12/2026)

La APK instala los mismos bytes B20 y verifica los mismos hashes, dossier y permiso source_checked_personal que Windows antes de abrir la unidad. Las rutas privadas Android se canonizan para los controles existentes de catálogo y audio. Para cumplir el recorrido de vocabulario sin alterar el manifiesto B20 ya versionado ni romper perfiles anteriores, Android añade únicamente «Ni → yo» a la pantalla de su paso input, tomado literalmente del texto admitido y condicionado al hash exacto del manifiesto. No concede revisión profesional, no añade una respuesta automática, no crea banco reservado ni cambia SQLite/ZIP. La tarjeta queda identificada como derivación B25; Windows conserva su catálogo y regresión. [Ejecución y límite](../prototipo_b07n/evidencias/b25/RESULTADOS.md).

## B28 · audiencia pública separada (07/12/2026)

El encargo B28 autoriza paquetes locales aptos para preparar distribución, sin publicarlos. Se elige `-PpublicTrial`, salidas `build-public-trial`, catálogo vacío e identificadores/perfiles propios. Los permisos personales B20/B22/B23 no se convierten en redistribución; originales y flujo personal permanecen. Fuentes/avisos correspondientes acompañan WiX/MS-RL y desugar/GPL2+Classpath. Aprobaciones estáticas y verificación del MSI/APK real preceden a la entrega. Sin licencia pública inventada para código propio ni claves de distribución. [Decisión, evidencia y condiciones pendientes](B28_LICENCIAS_INSTALADORES.md).

## B32 — concesión independiente por paquete personal (07/12/2026)

Se extrae a código compartido el verificador de originales fijados del anfitrión Windows/Android y se conserva la concesión B20 exacta. B32 tiene identidad y pins propios de manifiesto/dossier, derechos por recurso y correcciones ligadas a B11; no se acepta autorización declarada por un paquete. Un recurso/concesión alterado deja fuera solo su paquete. Se conserva admisión estricta/reservada y B24; el mensaje de finalización deja de mencionar exclusivamente A1 para servir también a A2 propuesto. B28 excluye también el nuevo verificador compartido y detecta IDs B32 en payloads. Más unidades necesitarán autorización independiente; este cambio no autoriza automáticamente una carpeta nueva. [Expediente](../contenido_personal_b32/README.md).

## Bloque 2 — tutor de texto local mínimo en Windows (10/12/2026)

Puerto `TutorService` en código compartido (sin HTTP ni procesos; Android recibe `UnavailableTutor`). En Windows, `LlamaServerTutor` habla con llama-server en 127.0.0.1:8080 (`/v1/chat/completions`, SSE), con tiempo de espera de cabeceras y de inactividad, cancelación real (cierra el cuerpo HTTP e interrumpe la lectura) e identificador de turno que descarta respuestas tardías. La app arranca el servidor solo si se pulsa «Iniciar tutor» (`-ngl 99 -c 4096 --host 127.0.0.1 --no-webui --log-disable`, ruta `-Deuskera.ia` / `EUSKERA_IA_HOME` / `C:\Users\USUARIO\Documents\Euskera\_ia`) y lo detiene al cerrar solo si lo lanzó ella. Sin runtime o sin modelo, mensaje claro y el estudio sigue igual.

Compensación de lo visto en el ensayo (Latxa corrige bien pero inventa gramática y conversa en español): el contexto solo admite material visible de práctica (`ContentRepository`; el banco reservado B18 no implementa ese puerto), la explicación del dossier entra solo cuando el alumno ya respondió, y las fichas B22 solo en la lectura B20 que declaran como alcance. El modelo debe citar literalmente un fragmento; la app comprueba la cita contra el material entregado, muestra aparte «lo que dice el curso (cita comprobada)» y avisa cuando no hay cita comprobable. La conversación usa instrucciones en euskera, un ejemplo y un reintento si la respuesta parece español. Nada se guarda: ni conversaciones ni salidas en SQLite, ni como evaluación o error confirmado; sin migraciones; el servidor no escribe log. Prueba real: `:desktop:tutorRealCheck` (fuera de la CI). Evidencia: [evidencias/tutor_2026-12-10](../prototipo_b07n/evidencias/tutor_2026-12-10/).

## Bloque 2b — «Solo lo comprobado» en dudas y «Explícame esto» (10/12/2026)

Decisión de Juan (tarjeta del 10/12/2026, opción «Solo lo comprobado»), porque la prueba real mostró que el modelo se inventa explicaciones gramaticales aunque cite. Sustituye la parte de citas comprobadas del bloque 2: en «Pregúntale al tutor» y «Explícame esto» ya no se muestra ningún texto escrito por la IA. El modelo solo elige identificadores de fragmento (`F2, F3` o `NINGUNO`, temperatura 0, 24 tokens como máximo); `TutorSelector` descarta cualquier salida que no sea una lista desnuda de ids conocidos, y la pantalla muestra esos fragmentos tal cual salen del contenido (dossier, explicación de la lección, enunciado, fichas B22), con su fuente. Si no queda ninguno: «El curso no cubre esta duda todavía», sin texto generado. La salida del modelo nunca entra en el estado de la pantalla (`TutorController.select`; `run` rechaza ASK/EXPLAIN).

Dos reglas deterministas compensan que Latxa 8B elige mal (en la prueba real escogió el horario para «¿cómo digo que mi autobús sale a las ocho y media?» y `NINGUNO` cuando sí había explicación del dossier): «Explícame esto» siempre empieza por la explicación del dossier del ejercicio, si existe; y en una duda, un fragmento elegido se muestra solo si comparte una palabra de contenido (raíz de 5 letras) con la pregunta. Ambas solo pueden quitar o anclar material del curso, nunca añadir texto. Coste aceptado: algunas dudas que el curso sí cubre con otras palabras saldrán como «no cubre». «Corrígeme» y «Practicar conversación» siguen como antes, marcados como generados por IA. Evidencia: `evidencias/tutor_2026-12-10/respuestas_solo_comprobado.md`.

## Bloque 3 — voz de lectura con la voz Antton (10/12/2026)

Juan eligió en el ensayo la voz `itzune/antton-tts` (`eu-antton-medium.onnx`, Apache-2.0, original HiTZ/Aholab) con el binario portable `rhasspy/piper 2023.11.14-2` (MIT, archivado; el sucesor piper1-gpl es GPL y solo wheel de Python). Nada se instala: la app usa `<IA>/piper/piper/piper.exe` y `<IA>/voces/`, con la misma raíz que el tutor (`-Deuskera.ia` / `EUSKERA_IA_HOME` / `C:\Users\USUARIO\Documents\Euskera\_ia`); `-Deuskera.voz` cambia el archivo de voz.

Puerto `SpeechSynthesizer` en código compartido (Android: `UnavailableSpeech`, sin botones). En Windows, `PiperSpeech` mantiene un proceso piper vivo con la voz cargada y le envía una línea JSON por frase (`--json-input`, `output_file` propio; piper imprime la ruta al terminar), así que solo la primera frase paga el arranque (~0,9–1,2 s; después 0,25–0,5 s por frase). Si una frase se cancela, su WAV tardío se borra al llegar; si piper muere, error claro y se relanza en la siguiente frase. Los WAV van a una carpeta temporal propia (`%TEMP%/euskera-voz-*`, fuera del perfil y de las copias) y se borran al leerlos; la carpeta se borra al cerrar y las huérfanas de más de 6 h al arrancar.

Reproducción: se reutiliza B13 (`AudioSession` + `DesktopAudio`, con su validación estricta y su parada), con una sesión propia para no tocar la referencia del alumno. Como el perfil WAV local es 16 kHz y piper da 22 050 Hz, se remuestrea con un filtro sinc enventanado (sin aliasing) y se limita el pico a −0,2 dBFS en vez de recortar. Coste: se pierde la banda de 8–11 kHz, que algo aporta a las sibilantes (s/z/x); queda para que Juan lo valore al escuchar. Frases de más de 220 caracteres se trocean por oraciones (cada clip < 30 s) y se encadenan.

Normalización (`BasqueSpeechText`, código compartido, sin IA): horas en reloj de 12 h (en punto, y cuarto, y media, menos cuarto y minutos sueltos en nominativo; locativo solo en punto y y media: «8:30ean» → «zortzi eta erdietan»), cardinales 0–9999 vigesimales, sufijos pegados a números con reglas seguras (-an/-ean, -etan, -ko/-eko, -tik, -ra, -a/-ak; hiru/lau con -r- solo en -ak/-etan) y fechas AAAA-MM-DD y D/M/AAAA. Lo que no está claro (locativo de «y cuarto», «menos cuarto» y otros minutos; horas 0 y 13–23; otros sufijos; más de 4 cifras) se lee dígito a dígito en vez de inventarse, y está anotado en la tabla de `SpeechTests`.

UI: botón «🔊 Escuchar / ■ Parar» junto al texto en euskera del paso de la lección, del modelo de la lección, de la última respuesta del tutor en la conversación y de la frase corregida por «Corrígeme». La primera vez se avisa de que es voz sintética. Si falta piper o la voz, el botón explica qué falta y el estudio sigue. Minimizar la ventana para la lectura. Pruebas: `SpeechTests` (proceso piper falso) y `:desktop:ttsRealCheck` (piper real, fuera de la CI). Evidencia: [evidencias/voz_2026-12-10](../prototipo_b07n/evidencias/voz_2026-12-10/).
