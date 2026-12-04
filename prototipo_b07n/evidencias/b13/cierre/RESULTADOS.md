# B13: cierre técnico de audio, 04/12/2026

Rama `fix/b13-cierre-audio`, creada desde `135de65` (`p1/b13-audio-reproductor-grabadora`), árbol inicialmente limpio. La base incluye B12 `a55986b` y B13 completo en su alcance previo. `git fetch origin` falló con `fatal: unable to access 'https://github.com/DMZ880/euskera.git/': getaddrinfo() thread failed to start`. No se acredita actualización del remoto, integración en `main` ni merge. No se ha hecho commit/push/merge en este encargo.

## Resultado y límites

Se resuelve el FAIL técnico de implementación de velocidades Windows para el perfil **WAV RIFF canónico, PCM16 mono little endian a 16000 Hz, 1 ms–30 s**, validado antes de procesar. `PitchPreservingTempo` implementa WSOLA propio en Kotlin sin dependencias nuevas: ventana Hann de 640 muestras (40 ms), salto de síntesis de 160 (10 ms), alineación por correlación normalizada en ±160 muestras alrededor del tiempo absoluto de análisis, búsqueda gruesa/refinada y normalización de solapamientos. Se conservan las muestras a su tasa original; no se cambia el sample rate para variar el tempo. Java Sound recibe PCM procesado a 16 kHz. A 1× los bytes son idénticos al original.

Las tres velocidades disponibles son 0,75×, 1× y 1,25×. La duración de salida es `round(muestras_entrada / velocidad)` muestras, con error máximo de redondeo de 0,5 muestra (0,03125 ms); el indicador de la app usa milisegundos enteros truncados. Un origen de 30 s produce hasta 40 s a 0,75×. Esa salida es exclusivamente de reproducción en memoria: no se persiste ni se admite como nuevo medio de contenido y no relaja el límite de entrada de 30 s. No hay temporales adicionales ni cambios en el archivo fuente.

Fundamento: Driedger y Müller, [TSM Toolbox, DAFx-14, sección 2.2](https://www.audiolabs-erlangen.de/content/resources/MIR/TSMtoolbox/2014_DriedgerMueller_TSM-Toolbox_DAFX.pdf), consultado 04/12/2026. Se utiliza la descripción del método; no se copia ni incorpora el código MATLAB GPL de ese proyecto. El cambio temporal puede alterar transitorios y producir textura audible; no se promete transparencia musical o calidad de voz humana demostrada. Los bordes se rellenan con cero para ventanas parciales y el resultado se recorta a su duración exacta. Los clips muy breves pueden no contener suficientes ciclos para medir tono; no se inventa una frecuencia para silencio o señales sin periodicidad.

**Aceptación física de B13: BLOCKED.** El PASS digital resuelve la ausencia anterior de procesamiento, pero no acredita auriculares, captura/permisos reales, tono acústico/inteligibilidad, suspensión, cierre o Moto. Todas las celdas de la [matriz manual](../MATRIZ_MANUAL.md) siguen NOT_RUN, con instrucciones para ejecutarlas. El FAIL histórico de `135de65` y las evidencias anteriores se conservan; no se reetiqueta aquella ejecución.

## Pruebas y evidencias nuevas

| Comprobación | Estado | Resultado observado |
|---|---|---|
| Regresión JVM por JUnit alternativo existente | PASS | 100/100 métodos: 93 anteriores + 5 del procesador + 2 de integración Java Sound. [Log final](jvm-final.txt). Los extremos de audio son sintéticos; no se abre hardware. |
| Task JVM estándar `:desktop:test` | BLOCKED | No puede conectar Gradle Test Executor al loopback, `java.net.SocketException: Permission denied: getsockopt`; cero aserciones acreditadas mediante este task. [Salida completa](jvm-standard.txt). |
| Kotlin principal Android | PASS | `:androidApp:compileDebugKotlin` ejecutado con el panel actualizado. [Log](android-compile-unit.txt). |
| APK aplicación Android | PASS | `:androidApp:assembleDebug` genera el debug actual; SHA-256/tamaño en [JSON](COMPROBACIONES_CIERRE_B13.json). No instalado ni ejecutado. |
| Kotlin de instrumentación Android | PASS | `:androidApp:compileDebugAndroidTestKotlin` verificado UP-TO-DATE; fuentes de instrumentación sin cambios. No es una nueva ejecución ni un APK de tests generado. |
| Unitarios Android | NOT_RUN | `compileDebugUnitTestKotlin`, `compileDebugUnitTestJavaWithJavac`, `testDebugUnitTest`: NO-SOURCE. Cero pruebas unitarias Android ejecutadas. No se sustituye por el conteo JVM. |
| APK de instrumentación Android | BLOCKED | `:androidApp:assembleDebugAndroidTest` falla en `compileDebugAndroidTestJavaWithJavac`, worker `Permission denied: getsockopt`. [Salida exacta](android-package.txt). No se acredita APK de instrumentación actual. |
| Instrumentación `mode=b13` | BLOCKED | `connectedDebugAndroidTest` no alcanza instalación/runner por el mismo bloqueo de empaquetado. Cero tests ejecutados. [Salida exacta](android-connected.txt). |
| Inventario ADB | BLOCKED | `adb devices -l`: `could not read ok from ADB Server`, `failed to start daemon`, `cannot connect to daemon`. No permite concluir si existe dispositivo conectado. [Salida exacta](adb-devices.txt). |
| Regresión Python B09 | PASS | 28/28, [salida](python-b09.txt). |
| Pilotos B09/B12 | PASS del rechazo esperado | Ambos `quarantined`, salida 2; originales sin cambios. [B09](piloto-b09.json), [B12](piloto-b12.json), [códigos](python-exit-codes.json). No aprobación editorial. |
| Matriz física, 19 casos × 3 rutas | NOT_RUN | Sin escucha, captura de voz, observación de permisos, screenshot ni medición acústica en este cierre. Aceptación BLOCKED. |

Los nuevos fixtures analíticos propios viven en `desktop/src/test/kotlin/eu/euskera/prototype/PitchPreservingTempoTests.kt`: tonos 110/220/440/997/3300 Hz, mezcla armónica 200+600+1000 Hz, secuencia 220 Hz/silencio/440 Hz/330 Hz, silencio, extremos PCM16 y límites 1 ms/30 s. Se comprueba duración real por muestras, cabecera a 16 kHz, identidad a 1×, RMS para evitar salida casi nula, cruces por cero interpolados en tonos y picos DFT independientes en armónicos. Tolerancia explícita de tono: **error relativo ≤1 %** en cada caso/velocidad, excluyendo 200 ms de borde para la medición periódica. El mayor error de los 15 tonos medidos fue **0,075233 %** (997 Hz); no se deriva del botón ni de un parámetro de reproducción. La secuencia con silencio comprueba que cambia la posición temporal del contenido y no solo la longitud mediante relleno. No son fixtures de habla ni una prueba de calidad lingüística.

Los casos negativos incluyen velocidad inválida/NaN/infinita, MP3/OGG ficticios, bytes vacíos/truncados, tamaño incoherente/excesivo, formato float/no PCM16, estéreo, otra tasa y cabeceras/chunks incompatibles. Todos se rechazan antes de abrir salida. Los tests del adaptador observan el PCM entregado a `Clip`, su tasa/duración, pausa/reanudación/parada y fuente/archivos intactos. Se conserva la primera ejecución de 98 métodos en [jvm-inicial-98.txt](jvm-inicial-98.txt), anterior a añadir los dos casos de integración; el resultado final es el de 100 métodos.

## Reproducir

Desde `prototipo_b07n`, usando **primero el script existente** y sus variables de proceso locales (JBR21, SDK y caché previamente instalados, offline):

```powershell
./evidencias/b13/run-checks.ps1 -Tasks ':desktop:test'
./evidencias/b13/run-checks.ps1 -Tasks ':androidApp:assembleDebug',':androidApp:compileDebugAndroidTestKotlin',':androidApp:testDebugUnitTest'
./evidencias/b13/run-checks.ps1 -Tasks ':androidApp:assembleDebugAndroidTest'
./evidencias/b13/run-checks.ps1 -Tasks ':androidApp:connectedDebugAndroidTest','-Pandroid.testInstrumentationRunnerArguments.mode=b13'
& 'C:/Users/USUARIO/AppData/Local/Android/Sdk/platform-tools/adb.exe' devices -l
./evidencias/b13/run-checks.ps1 -Tasks ':desktop:b13RestrictedTests'
```

Cada intento está separado para que el bloqueo de empaquetado no esconda el resultado de compilación/unitarios. El lanzador alternativo usa las mismas clases compiladas y JUnit ya existente, sin worker loopback. `restricted.init.gradle` incorpora la nueva clase a su lista; el task estándar/CI descubre los tests normalmente. Salidas y códigos reales en [exit-codes.json](exit-codes.json). No se cambiaron ajustes globales, drivers, permisos, dependencias, perfiles Android ni se forzó otra ruta ADB.

Desde la raíz, Python (variables solo del proceso):

```powershell
$env:PYTHONUTF8='1'
$env:PYTHONDONTWRITEBYTECODE='1'
python -m unittest discover -s contenido_b09 -v
python contenido_b09/validate_manifest.py contenido_b09/piloto
python contenido_b09/validate_manifest.py contenido_b12/piloto
```

Con ambos APK generados e instalados por el usuario en un entorno donde ADB funcione, repetir los runners existentes (no se ejecutaron aquí):

```powershell
adb -s SERIAL install -r androidApp/build/outputs/apk/debug/androidApp-debug.apk
adb -s SERIAL install -r androidApp/build/outputs/apk/androidTest/debug/androidApp-debug-androidTest.apk
adb -s SERIAL shell am instrument -w -e mode b13 eu.euskera.prototype.test/eu.euskera.prototype.AudioRegressionInstrumentation
adb -s SERIAL shell am instrument -w -e mode learning eu.euskera.prototype.test/eu.euskera.prototype.AudioRegressionInstrumentation
```

Los modos sintéticos no conceden permisos del SO ni prueban captura física. No lanzar el modo histórico nativo de emulador como supuesto test sintético en el Moto.

## Evidencia necesaria para cerrar B13

- Ejecutar instrumentación Android en un entorno que permita worker/ADB y registrar APKs/hashes, dispositivo, runner, conteo y resultados. NO-SOURCE no cierra validación unitaria; la lógica compartida está cubierta en JVM y debe comprobarse también en el runner Android `learning`/`b13` existente.
- Completar la matriz con Windows/auriculares, Moto integrado y Moto/auriculares: voz propia consentida, permiso concedido/denegado/revocado y tardío, ausencia de señal, reproducción acústica, tres velocidades, comparación secuencial, suspensión/cierre/cancelación y limpieza/exclusión de respaldo. Registrar observador, build, ruta, tiempos y evidencia de cada caso; no guardar voces privadas como evidencias por defecto.
- Mantener en cuarentena el piloto A1, la autoridad vacía por defecto y los gates editoriales/pedagógicos pendientes. La prueba técnica no satisface derechos/revisión ni R04/G7/G8 completos. No se amplía a B14, ASR/TTS, evaluación fonética, sincronización ni tutor IA. El FAIL histórico de lint API23–25 queda en sus tareas B16/B25.

Se conservan consentimiento en contexto, captura efímera limitada a 10 s, liberación del micro/callbacks tardíos, medios validados, comparación secuencial y exclusión de capturas de respaldos. No se modifica la captura, el esquema de datos ni el piloto. La limpieza y los tests históricos se conservan; no se promete borrado forense ni ejecución durante muerte abrupta del proceso.
