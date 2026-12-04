# Resultados B15 — 04/12/2026

Rama `p1/b15-repaso-fsrs`, base exacta `2336fb15d03eb3a98014ffe3089c4b0e190d11c2`, misma copia autorizada, árbol inicialmente limpio. Sin fetch repetido, push, PR ni merge. [Contrato y comandos reproducibles](../../../documentacion_tecnica/B15_REPASO_FSRS.md), [registro con hashes](COMPROBACIONES_B15.json).

| Comprobación | Resultado observado |
|---|---|
| JUnit completo mediante lanzador directo existente, con clases compiladas de las fuentes finales | **PASS 110/110**, seis métodos B15 y 104 regresión; [salida completa](JUNIT_FINAL.txt). |
| Vectores oficiales FSRS 5.0, ts-fsrs 4.1.0 LongTermScheduler | **PASS**, cinco secuencias / 45 transiciones, intervalos exactos y tolerancia absoluta 1e-8 en estabilidad/dificultad; origen y blobs en [provenance](reference/PROVENANCE.json). |
| Windows: guardar tarjeta real B14 → sesión de una tarjeta → recordar/revelar → valorar Bien → fecha futura | **PASS**, ventana real, controles de accesibilidad y código actual. [Crear y valorar](UI_CREATE.txt). |
| Cerrar normalmente y abrir el mismo perfil en otra JVM | **PASS**, misma fecha exacta mostrada, cero pendientes, frase y progreso B12 intactos. [Reapertura](UI_REOPEN.txt). |
| Fallo controlado original del smoke | **PASS de detección**, tercer proceso rechaza tarjeta borrada con `UI_ASSERT[REOPEN_CARD]`; el mismo verificador se mantiene. [Fallo esperado](UI_NEGATIVE_EXPECTED.txt). |
| Primer repaso, olvido, pausa, aplazamiento, límite, DST, replay, duplicados, reapertura offline, preservación y rollback | **PASS**, pruebas `CardReviewTests` con SQLite real y datos propios. SQLite 3 sin DDL nuevo. |
| `:desktop:test --rerun-tasks` | **BLOCKED**: workers no conectan con `127.0.0.1`, `java.net.SocketException: Permission denied: getsockopt`. No se atribuye PASS al task estándar. |
| `:androidApp:assembleDebug` final | **PASS**, APK principal generado con B15 y aviso MIT; SHA-256/tamaño en JSON. Compilar no es ejecutar Android. |
| `:androidApp:assembleDebugAndroidTest` | Kotlin de instrumentación **compilado**; APK de instrumentación **BLOCKED** en `compileDebugAndroidTestJavaWithJavac`, mismo error de worker localhost. |
| Ejecución Android/emulador/Moto | **NOT_RUN**, cero pruebas Android ejecutadas en B15. |
| Python B09 y pilotos | **PASS 28/28**; ambos pilotos B09/B12 conservan `quarantined`, salida 2. |
| Aviso MIT empaquetado desktop y APK Android | **PASS**, comparación byte a byte con la licencia oficial archivada. Sin nuevas dependencias. |
| Fuentes oficiales archivadas | **PASS**, SHA Git de cada blob calculado y comparado con la respuesta de GitHub. Fuentes fijadas; no se necesita red al ejecutar. |
| B13 físico | **57 celdas NOT_RUN**, sin cambios de audio ni nueva aceptación física. |

Ejemplo capturado **desde la UI** en la última ejecución: `kaixo: 2026-12-07T23:15:26.79485+01:00 / UTC 2026-12-07T22:15:26.794850Z`. Tras cerrar/reabrir, `FSRS_REOPEN_EXACT_DATE` compara ese mismo texto, sin consultar la BD. Es una tarjeta sintética del fixture exclusivo de test; no autoriza el piloto A1.

Los comandos del informe principal se ejecutaron con el wrapper existente B13 (JBR 21.0.8, SDK/caché existentes, `--offline`, sin cambios globales). Logs completos de los dos bloqueos en `prototipo_b07n/build/b15-validation/standard-jvm.log` y `android-build.log`; [extractos de errores reales](BLOCKERS.txt). La ejecución final `:desktop:uiSmoke :androidApp:assembleDebug` termina `BUILD SUCCESSFUL`, al igual que la posterior JUnit completa final. Logs Gradle de esa ejecución en `build/b15-validation/final-ui-android.log`.

Se corrigió un fallo inicial de fixture: intentaba crear dos tarjetas con la misma identidad B14, por lo que la deduplicación devolvía correctamente una. Se cambió únicamente la segunda acepción del test. Tras las verificaciones iniciales se ajustó el orden de limpieza del identificador de reintento UI y se incluyó el recurso de licencia; después se recompiló, se repitió el smoke/APK principal y se volvieron a ejecutar los 110 métodos desde las clases finales. No se ocultaron fallos de producto ni se rebajó una aserción.

No se ejecutó Actions hospedado, no se cambió su workflow y no se usa un fallback para aprobarlo. No se ha medido teclado/foco/lector completo, rendimiento de gran historial, escritores concurrentes, instalador ni eficacia pedagógica. La app y los fixtures SQLite/UI funcionan sin llamadas de red; `--offline` acredita dependencias en caché, **no** desconexión física del adaptador. No se abrió una BD personal, no hay B16/B17 ni cierre global de R05/NF02/G7/G8. Los pilotos continúan en cuarentena.
