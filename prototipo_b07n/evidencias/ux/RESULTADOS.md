# Experiencia personal 0.2.0 · resultados del 07/12/2026

La auditoría y los requisitos pendientes están en [AUDITORIA_ENTREGA](../../../documentacion_tecnica/AUDITORIA_ENTREGA_2026-12-07.md). Esta corrección no declara terminado el curso ni las funciones IA/sync ausentes.

## Resultados observados

| Comprobación | Resultado |
|---|---|
| Worker estándar `:desktop:test`, fuentes recompiladas | **260/260 PASS**, 21 suites, cero fallos/errores/omitidos. |
| Siete tareas Windows | **PASS**: navegación directa, B20, B32, smoke, consulta con fuente real, turnos y errores confirmados. |
| Smoke de datos | **PASS**: migración/progreso, FSRS, exportación, doble importación, reapertura y fecha exacta. La misma comprobación rechaza la tarjeta borrada deliberadamente; ese FAIL es el negativo esperado. |
| Foco tras las correcciones | **PASS** en recorrido directo y smoke final; el controlador rechaza explícitamente un FocusRequester sin adjuntar. Se conserva la pasada anterior con avisos como historial. [B32 y navegación tras la corrección](CONTROLES_FINALES.txt) rechazan también peticiones de foco de una vista que ya se ha cerrado. |
| Controles y alcance A2 | **PASS**: dos unidades conservan progreso independiente; A2 no ofrece el botón vacío de ayuda disponible solo para B20. |
| Compilación APK personal y lint | **PASS**, 0 errores, 4 advertencias y 4 sugerencias; sin suprimir comprobaciones. Paquete normal `eu.euskera.prototype`, versionCode4/0.2.0. |
| Android real en emulador API36.1 | **PASS**: catálogo automático, respuesta vacía, borrador entre secciones, corrección, tarjeta, revelación/valoración y mismo paso/tarjeta/fecha después de forzar cierre y abrir otro proceso; texto 200 %. APK `.uxtest` separado. |
| Android, contenido y copias existentes | **27/27 learning + 16/16 B16 PASS** en emulador. Son escenarios técnicos con repositorios sintéticos; no equivalen a interacción con SAF ni audio físico. |
| Ejecutable Windows entregado | **PASS de apertura/inspección**: EXE real con runtime, perfil sintético, catálogo A1/A2 y paso inicial→input observados sin Gradle. El JAR empaquetado coincide byte a byte con el JAR compilado. |
| Originales/contratos | Bytes de B20/B32, FSRS, Store/SQLite4 y ZIP2 conservados; no se usan los datos personales del alumno en las pruebas. |

Resumen verificable: [VERIFICACION.json](VERIFICACION.json). Consolas: [JVM y siete recorridos](JVM_Y_RECORRIDOS.txt), [foco y smoke final](FOCO_Y_SMOKE_FINAL.txt), [últimos controles y empaquetado](CONTROLES_FINALES.txt), [APK/lint](ANDROID_COMPILACION_LINT.txt), [UI Android inicial](ANDROID_RECORRIDO.txt), [sesión con feedback visible](android/study-ui.txt) y [reapertura final](android/study-ui-reopen.txt). [Contenido Android](android/learning.txt) · [B16 Android](android/b16.txt). Los errores de tarjeta ausente de las consolas pertenecen al control negativo exigido, no a una sesión positiva.

## Abrir la entrega

Windows: [Abrir-Euskera.cmd](../../../Abrir-Euskera.cmd), o `prototipo_b07n/entrega/Personal/Windows/Euskera/Euskera.exe`. Runtime incluido; conserva toda esa carpeta. Android: `prototipo_b07n/entrega/Personal/Android/Euskera-0.2.0-personal-debug.apk`. [210 archivos y SHA-256](PAQUETES.json), 139,9 MiB entre ambas entregas locales. No se instalan ni publican automáticamente en el móvil o para terceros. La prueba B28 anterior permanece separada y vacía.

## Reproducir

Cierra la app antes de `Package`/`All`: esos bloques reemplazan únicamente la imagen de programa dentro de la entrega local y actualizan sus hashes; los perfiles se almacenan aparte.

Comandos desde `prototipo_b07n`: `./evidencias/ux/run-checks.ps1 -Block Logic`, `-Block Windows`, `-Block Android`, `-Block Package` y `-Block Emulator -AndroidSerial emulator-5554`. Emulator instala/limpia exclusivamente el ID sintético `.uxtest` en un emulador seleccionado; no apunta al móvil personal. El emulador de esta revisión usa `-memory 2560 -no-window -no-audio -no-snapshot -read-only`.

El bloque completo recompilado se ejecutó como `./evidencias/b13/run-checks.ps1 -Tasks @(':desktop:test',':desktop:studyExperienceWindows',':desktop:busA2Windows',':desktop:uiSmoke',':desktop:personalPracticeWindows',':desktop:guidedConsultationWindows',':desktop:guidedTurnPracticeWindows',':desktop:errorObservationWindows',':desktop:createDistributable','--rerun-tasks')`. Después se repitieron exclusivamente los recorridos afectados por foco y disponibilidad de controles, y se reconstruyó el paquete final. No se transforman resultados físicos pendientes en PASS por esas repeticiones.

## Evidencia visual Android

![Corrección en el perfil sintético](android/study-correction.png)

![Lectura con texto 200 %](android/study-text-200.png)

## Incidencias detectadas y tratadas

- Worker Gradle dentro del sandbox: loopback denegado. Se repite el worker estándar con acceso normal, sin sustituir ni desactivar casos.
- Navegación repetida a Progreso cerraba la sección. Se cambia a navegación estable.
- Comprobación de ausencia inmediatamente después de clic: se espera a la nueva sección real, manteniendo la aserción.
- Aviso A1 fijo en la lectura A2. Se obtiene el nivel del manifiesto verificado; aserciones nuevas con el paquete real.
- Al abrir una unidad ya terminada se publicaba «Recorrido enviado» antes de finalizar la apertura. Ahora se requiere la unidad seleccionada y fin de operación antes de mostrarlo.
- Foco pedido antes de adjuntar el control y petición aún pendiente al volver al catálogo: se espera el layout, se comprueba de nuevo que la vista siga activa y se cancelan las peticiones del paso al cerrarlo. Los verificadores de navegación, B32 y smoke rechazan ese aviso.
- Lint detectó una sangría ambigua en App. Se corrige el formato, sin supresiones. Se añade icono vectorial original a Android.
- El foco en la explicación larga podía desplazar el resultado fuera del viewport Android. Ahora se enfoca el resultado breve; la explicación sigue consultable. La búsqueda de los controles del arnés recorre el área visible en ambos sentidos, manteniendo las comprobaciones de contenido y persistencia.
- La caché de accesibilidad Android conservaba nodos con texto previo al avanzar; el arnés consulta el árbol actualizado y acciona el ancestro real del control etiquetado.
- El primer arnés Android pretendía leer el texto desde el nodo de acción del botón y no contemplaba el viewport. Se cambia a presencia/estado del botón y búsqueda mediante scroll real de accesibilidad; no se inyecta estado ni se relajan aserciones educativas.

- El detector inicial de la consola Android confundía `failures=0` con un fallo por buscar la subcadena FAIL. Se corrige para exigir una línea FAIL o error de instrumentación; los 27+16 escenarios mantienen sus comprobaciones.

## Pendientes que estas pruebas no convierten en aprobados

Moto real; audibilidad/captura/permisos físicos B13; Narrador/TalkBack hablado; curso A1–B2 suficiente y revisión pedagógica completa; piloto longitudinal; tutor/ASR/TTS/conversación reales; corrección libre; LAN segura; instalación limpia por usuario independiente y distribución pública firmada. Los paquetes B28 previos se conservan; sus aprobaciones de fuentes no se actualizan automáticamente por este cambio de producto personal.
