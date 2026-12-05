# B19 — Panel de progreso

05/12/2026, Europe/Madrid. Ruta autorizada `C:/Users/USUARIO/Documents/Euskera/EUSKERA_PAQUETE_REVISADO_CODEX`, rama `p2/b19-panel-progreso`; HEAD inicial `fa1e226423dd19b2a4c02d53fda10f2942d40d01`, exactamente la base autorizada que integra B18. Árbol inicial limpio, ancestro verificado (salida 0). Sin fetch, cambio de copia, recreación de rama, commit, push, PR ni merge. El encargo expreso autoriza desarrollar sobre la limitación documental histórica de AGENTS.

Se revisaron las rutas reales de AGENTS/HANDOFF, informe/matriz, backlog B19 (B10/B17), R06/R10/F41, modelo, arquitectura, pedagogía, UI, privacidad, testing y contratos/evidencias B10/B15/B16/B17/B18. Algunos enlaces antiguos de AGENTS apuntan a la raíz; sus documentos están en `documentacion_tecnica`.

## Abrir y comprobar en Windows

Desde `prototipo_b07n`, con el JDK/caché existentes:

```powershell
$env:JAVA_HOME = 'C:/Program Files/Android/Android Studio/jbr'
$env:GRADLE_USER_HOME = 'C:/Users/USUARIO/Documents/Euskera/prototipo_b07n/.tools/gradle-home'
.\gradlew.bat :desktop:run --offline --console=plain
```

Pulsar **Progreso**, junto a las lecciones, sin cambiar el tema ni el resto de recorridos. El panel muestra los últimos 30 días, fecha de cálculo, fechas civiles Europe/Madrid, muestras, límites y recomendación B17. **Actualizar progreso** recalcula al instante actual. **Practicar esta recomendación** abre la lección por el recorrido existente; las demás opciones del plan siguen disponibles.

En un perfil vacío se muestran «Sin medición de tiempo activo», «Datos insuficientes», ceros por destreza y ausencia de banco; esto no bloquea la app. Para medir, cerrar el panel, pulsar **Iniciar medición de estudio** e interactuar con una lección/tarjeta/evaluación admitida. Iniciar la medición sin interacción educativa no cuenta tiempo. **Pausar medición** o abrir Progreso guarda los tramos confirmados y detiene la medición. Cerrar y reabrir conserva los intervalos guardados, con medición desactivada. No se habilita el piloto para realizar esta comprobación: sin contenido admitido, se comprueba el estado vacío; el smoke usa exclusivamente fixtures sintéticos de test.

## Fuente y significado de cada indicador

| Indicador | Fuente y regla | Lo que no afirma |
|---|---|---|
| Tiempo activo | Nuevo evento `study_active_interval`, unión de intervalos confirmados, recorte al periodo y partición civil | No estima tiempos previos, ni mide atención, comprensión o estudio fuera de la app |
| Recuerdo diferido observado | B15 `review_recorded` válido, algoritmo/configuración exactos; ≥24 h desde valoración anterior de la misma tarjeta; grado 2–4 = recuerdo, grado 1 = no recuerdo | Autorreporte tras recuerdo mental; no evaluación lingüística. Excluye primer repaso e intradía |
| Predicción FSRS | Estado B15 reconstruido al instante consultado; media de `R=(1+(19/81)*floor(díasUTC)/S)^(-0.5)` de las tarjetas con memoria válida | No usa el 90 % objetivo como resultado, ni sustituye recuerdo observado o dominio |
| Práctica por destreza | Intentos B10/B12 vinculados por B17 al contenido actualmente admitido, con fecha real y traza/definición coherentes | Catálogo disponible, no todo A1. Sin vínculo actual se contabiliza aparte sin inventar destreza, ayudas ni fecha |
| Independientes recientes | Confirmados, mapeados, independencia declarada y fecha dentro del periodo | No vigilancia de consultas externas; no equivale por sí solo al umbral de dominio B17 |
| Transferencia nueva | Primera identidad de tarea en el historial vinculado, marcada editorialmente para transferencia, contexto no visto previamente en ese paquete, independiente y confirmada | No convierte toda tarea nueva, repetición ni fase REVIEW en transferencia. No acredita dominio/nivel |
| Reservadas | `AssessmentService.report`, resúmenes personales por destreza: nuevas admisibles, enviadas históricas, pendientes y última fecha | No muestra preguntas, claves, rúbricas, respuestas ni medios. Sigue faltando banco A1 real autorizado/revisado |
| Refuerzo | Primera recomendación explicable B17 calculada con evidencia efectiva | Nunca penaliza hipótesis, ASR/IA ni pendientes, ni bloquea práctica |

El periodo educativo es `[at-30*86400s, at]`; no depende de la zona implícita de JVM. Fechas desconocidas/futuras no se sustituyen por `recorded_at`. Para tiempo se usan intervalos `[start,end)`, recortados y unidos globalmente entre productores/dispositivos; los solapamientos no se suman dos veces. Cada medianoche se calcula con ZoneId, incluidos días de 23/25 horas. El total se presenta en segundos completos (los milisegundos se conservan).

Recuerdo y transferencia muestran numerador/denominador; con menos de **5 observaciones** se indica «Datos insuficientes» sin porcentaje. Es un mínimo de presentación provisional, no significación estadística ni umbral calibrado. Las valoraciones de recuerdo pueden repetir tarjeta. Las predicciones muestran su propia cantidad de tarjetas y no alimentan B17; la UI también exige cinco tarjetas para presentar su media porcentual. Intentos con ayuda/desconocida y pendientes son categorías que pueden solaparse; los contadores no son puntos ni sumandos de una nota.

Identidad de tarea B19: paquete estable + `task_id` (sin renovar novedad por versión o unidad). Repeticiones se separan de primeros contactos. Para transferencia se consulta todo el historial vinculado anterior al periodo; ayudas y pendientes previos también consumen novedad/contexto. Si hay intentos anteriores sin vínculo verificable o con fecha desconocida, se abstiene de acreditar novedad de transferencia. No puede demostrar desconocimiento fuera de esta instalación o reconstruir exposiciones ausentes de una copia antigua. B17 conserva su política provisional de ocasiones/dominio; B19 no la reemplaza por un porcentaje de aciertos.

## Medición local mínima

`StudyActivityTracker` es independiente de Compose/SQLite: recibe repositorio, reloj UTC y reloj monotónico inyectables. La UI ofrece activación explícita de sesión, desactivada al abrir. Una señal de interacción en el área educativa (presencia de acción/tecla/desplazamiento, sin su contenido) inicia/renueva una ventana de **60 segundos**. Acciones educativas accesibles también producen esa señal. Se descartan movimientos del puntero sin acción. Los controles técnicos de texto, copias y audio independientes del recorrido no generan señales educativas nuevas. Una ventana ya iniciada solo confirma su margen de hasta 60 s; pausar al dejar de estudiar evita atribuir ese margen a otra tarea.

Un latido de la composición cada segundo confirma solo el par anterior/actual, mientras la ventana permanece activa y en primer plano. No persiste latidos ni cada entrada; agrega tramos continuos hasta un minuto y guarda al cortar/pausar/cerrar. Si transcurren más de **2.500 ms** entre latidos, el reloj retrocede o UTC y monotónico difieren más de **250 ms**, no cuenta ese hueco y exige interacción nueva. Esta tolerancia es instrumental, no pedagógica. Así una suspensión o un callback tardío nunca reconstruye minutos entre intentos.

Windows enlaza desactivación, pérdida de foco, minimización y cierre; Android enlaza pausa, foco y destrucción. Recuperar foco no inicia un tramo: exige interacción. Abrir Progreso pausa la medición para que leer el panel no se trate como estudiar. Pausa explícita, inactividad, segundo plano, suspensión y cierre terminan el tramo; una reapertura nunca recupera una sesión abierta. Muerte abrupta pierde como máximo el tramo aún no guardado (aproximadamente un minuto), sin añadir tiempo ficticio. Fallo de escritura pausa la medición, conserva UUID para reintento y permite continuar estudiando. Los tramos previamente confirmados se conservan. No hay servicio de fondo, red, telemetría ni sensores adicionales.

Se trata de **tiempo de interacción verificable**, una medida conservadora: lectura/escucha pasiva prolongada, estudio en otras apps o sin señal no se miden. No hay prueba de atención ni ajuste retrospectivo mediante el espacio entre intentos. El campo histórico opcional B10 `duration_active_ms` carece de protocolo de intervalos/foco: no se suma ni mezcla con esta medición.

## Eventos, retractación y compatibilidad

SQLite **3**, sobre B10 **1**, proyección B10 **1**, ZIP B16 **2** sin cambio. No DDL, tabla, migración ni downgrade nuevos: se aprovecha el log versionado opaco. La proyección B10 preserva ambos tipos en `pendingEvents`; B19/B17 aplican sus efectos por separado. Append/proyección siguen siendo una transacción B10.

| kind | Payload exacto `version=b19-1` | Invariantes |
|---|---|---|
| `study_active_interval` | `version,start,end` | UTC canónico, `occurred_at=end`; duración positiva ≤62.500 ms para acotar un tramo de minuto más su último latido; sin textos, claves, coordenadas ni contadores de teclas |
| `attempt_evaluation_retracted` | `version,attempt_event_id` | UUID de evento de práctica, solo efecto si existe `attempt_recorded` con fecha conocida no posterior a la retirada; efecto a partir de su fecha real |

El panel permite **Impugnar corrección de práctica** y confirmar **Retirar corrección**. Es una declaración personal que retira la confianza, **no un dictamen humano competente ni una nueva corrección**. La respuesta/traza originales permanecen append-only; la evidencia efectiva pasa a pendiente, queda visible como retirada y no cuenta como rechazo ni muestra independiente/transferencia/dominio. B17 usa la misma evidencia efectiva: tampoco recomienda refuerzo por esa corrección. No hay acción para fabricar errores confirmados, volver a confirmar retiradas o impugnar ítems reservados. Un intento posterior genuino conserva su propia identidad/resultado. Consultar una fecha anterior a la retirada mantiene el significado histórico.

Validación estricta de campos/versiones en productor, append SQLite y lector/escritor B16. Tipos/versiones desconocidos no producen métricas en B19. Los lectores anteriores preservan eventos opacos y copias anteriores sin B19 siguen leyéndose: tiempo desconocido, nunca cero horas demostradas. Versiones anteriores de la app no aplican retractación B19 a sus recomendaciones; conservar la versión nueva para interpretar la evidencia efectiva. No existe rollback DDL necesario. Las pruebas conservan migraciones/rollback históricos y rollback de append ante error SQL.

B16 conserva intervalos y retiradas íntegros sin exportar catálogos/autoridad ni ampliar el perfil mínimo reservado B18. Doble restauración/reapertura reconstruyen los mismos datos a fecha fija; sin banco la admisibilidad reservada pasa a cero y el estudio continúa. Se mantienen los límites B16: **1.000 eventos educativos por copia**, sin truncado silencioso. La medición por minuto consume esa capacidad junto al resto del historial; al exceder límites se rechaza la copia explícitamente. Ampliar/versionar ese formato queda fuera de B19; no se promete historial ilimitado. Los respaldos siguen sin cifrar/firmar y no autentican al productor.

## Implementación y pruebas

`ProgressDashboardProjection` calcula la unión temporal, recuerdo, predicción y cobertura sin UI, red ni reloj implícito. `ProgressDashboardService` reutiliza el adaptador B17 y recibe exclusivamente el resumen B18. `ProgressPanel` añade acceso/descripciones/acciones en la UI actual. El cálculo admite catálogo vacío y no instala contenido.

`ProgressDashboardTests` usa relojes/fixtures sintéticos propios y SQLite real para actividad/inactividad, pausa, fondo/cierre/reapertura, salto UTC/suspensión, unión/duplicados/conflictos, fechas/DST/periodo, historia sin señales, muestras escasas, independencia/ayudas/pendientes/repetición/transferencia, separación FSRS/dominio, retirada y refuerzo B17, eventos malformados, rollback, copias anteriores, doble restauración, ausencia de banco y exclusión de secretos B18 del ZIP. El smoke conserva las aserciones anteriores y el fallo controlado de tarjeta; añade panel vacío/con datos, tiempo medido, resúmenes B18, navegación a práctica, restauración y nueva JVM offline.

[Comandos, resultados reales y pendientes](../prototipo_b07n/evidencias/b19/RESULTADOS.md). Compilación Android no es ejecución Android/emulador/Moto. Las 57 celdas físicas B13 permanecen **NOT_RUN**, sin cambios de audio ni cierre B13/R04. Sin B20, piloto pedagógico, tutor IA, sync, nivel asignado ni certificado.
