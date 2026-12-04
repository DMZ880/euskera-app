# B13 - Estado vigente tras cierre técnico, 04/12/2026

Rama `fix/b13-cierre-audio`, creada desde B13 local `135de65`, árbol inicialmente limpio. `git fetch origin` vuelve a fallar con `getaddrinfo() thread failed to start`; no se afirma remoto actualizado ni merge.

**FAIL técnico Windows resuelto para el perfil WAV admitido; aceptación B13 física e instrumentación Android BLOCKED.** Windows reproduce 0,75×/1×/1,25× mediante WSOLA en memoria, conservando 16 kHz, sin dependencias ni archivos temporales nuevos. Fixtures verifican duración por muestras (redondeo ≤0,5 muestra), tono con tolerancia explícita del 1 %, armónicos, silencio, límites y rechazo de formatos. Mayor error observado en los 15 tonos: 0,075233 %. Pausa/reanudación y posición usan la duración real de salida; 30 s de entrada a 0,75× producen 40 s de reproducción. La aceptación acústica no se deduce de esos datos digitales.

**Resultados actuales:** 100/100 métodos JVM PASS por el lanzador JUnit existente, task JVM estándar BLOCKED por loopback. Python B09 28/28 PASS y pilotos B09/B12 `quarantined` con salida 2. Kotlin Android principal compilado y APK de aplicación generado; Kotlin de instrumentación verificado UP-TO-DATE. Unitarios Android NO-SOURCE (NOT_RUN, cero pruebas). APK de instrumentación y ejecución conectada BLOCKED en worker localhost `Permission denied: getsockopt`; ADB no inicia servidor. No hay tests Android ejecutados ni pruebas físicas acreditadas en este cierre.

Informe y comandos detallados: [cierre/RESULTADOS.md](../prototipo_b07n/evidencias/b13/cierre/RESULTADOS.md). Salidas exactas, hashes y estados: [JSON de cierre](../prototipo_b07n/evidencias/b13/cierre/COMPROBACIONES_CIERRE_B13.json). [Matriz física e instrucciones](../prototipo_b07n/evidencias/b13/MATRIZ_MANUAL.md): 57 celdas NOT_RUN; faltan auriculares/Moto, captura y permisos reales, escucha/tiempos/tono, suspensión/cierre/cancelación y limpieza/respaldo. La aceptación permanece BLOCKED hasta evidencia observada.

Se conservan consentimiento en contexto, grabación efímera, liberación del micro, comparación secuencial, validación de medios y exclusión de capturas de respaldos. Sin cambio del piloto A1 `draft`/cuarentena ni de sus gates editoriales; sin B14, ASR/TTS, evaluación fonética, sincronización o tutor IA. R04 completo/G7/G8 no se cierran. No se ha hecho merge.

## Informe histórico original de B13 en 135de65

El bloque siguiente se conserva byte por byte como historia (incluidos sus literales de formato originales). Sus referencias a Windows solo 1×, 93 pruebas y pendientes de implementación corresponden a aquella entrega y quedan sustituidas para el estado actual por el resumen y evidencia de cierre anteriores. No se modifican los resultados históricos ni se convierten sus FAIL/NOT_RUN en PASS retrospectivos.

# B13 — Reproductor y grabadora de audio local\r
\r
04/12/2026, Europe/Madrid. Rama `p1/b13-audio-reproductor-grabadora`; base local limpia `a55986b` (B12), sobre `3a0460f` (CI y B09/B10/B11). `git fetch origin` quedó BLOCKED: `getaddrinfo() thread failed to start`. No se acredita que el remoto esté actualizado ni que B12 esté mergeado allí. Se continúa desde la rama local con las dependencias presentes, sin copiar otras ramas. No se hace merge.\r
\r
**Implementación parcial y aceptación física BLOCKED.** El flujo local y sus pruebas técnicas están implementados. Windows ofrece solo 1×; 0,75×/1,25× conservando altura no están implementadas. Android solicita las tres velocidades con altura fija, pendiente de ejecución y escucha reales. El piloto A1 conserva `draft`/cuarentena: esta entrega no concede derechos, revisión de euskera ni aprobación pedagógica.\r
\r
## Funciones y fronteras\r
\r
`AudioPort` incorpora pausa/reanudación y `PlaybackSnapshot`: detenido, reproduciendo, pausa, finalizado y error, posición/duración en ms y velocidad. Windows usa Java Sound `Clip`; Android usa `MediaPlayer`. Parar libera el reproductor. Pausar conserva posición y recurso hasta reanudar, parar o abandonar la pantalla. Las llamadas asíncronas de finalización/error actualizan el estado; no se deduce audibilidad de ellas.\r
\r
`AudioSession` coordina referencia, captura y comparación A/B secuencial. `AudioPanel` muestra permisos pendientes, estado de captura, tiempo hasta 10 s, nivel de señal, errores y controles para escuchar referencia/grabación, pausar, reanudar, parar y cancelar/borrar. Las velocidades se seleccionan para el próximo inicio; cambiar selección detiene la reproducción y no inicia una captura. No hay mezcla simultánea de referencia y grabación. `LessonPanel` permite seleccionar los medios enlazados de una lección admitida. La autoridad predeterminada sigue vacía; no hay audio de estudio aprobado instalado automáticamente. Los tonos sintéticos propios de 5/30 s se conservan como diagnóstico independiente del contenido lingüístico y no se guardan desde este panel.\r
\r
La petición de micrófono ocurre tras confirmar el diálogo de finalidad de esta captura. Android solicita `RECORD_AUDIO` si falta y lo verifica durante la lectura; un resultado tardío sin petición activa se ignora. Windows no dispone en Java Sound de un diálogo de permiso Android: el consentimiento de la app precede al acceso y los bloqueos del sistema se notifican, sin abrir ni modificar ajustes. El usuario puede denegar sin perder el flujo de texto. Android usa la ruta de entrada del sistema y muestra la entrada observada; no fuerza el micrófono del teléfono cuando hay auriculares.\r
\r
Ambos adaptadores capturan PCM16 mono16k, máximo 10 s, con nivel y limpieza ante error. El umbral es pico absoluto 32 (~−60 dBFS), no VAD ni detección de voz: ruido también puede superarlo. Silencio/nivel casi nulo no crea una grabación lista; tampoco se afirma voz correcta al detectar señal. La sesión verifica además que el WAV completado tenga 10 s y supere el umbral. Windows cierra una entrada estancada mediante watchdog; Android comprueba silenciamiento, errores nativos, ausencia de datos (2 s) y tiempo total (13 s). La entrada se libera antes de publicar la finalización normal/error; cancelar detiene la lectura y el worker realiza su cierre final. Tokens de generación y cola de callbacks evitan resultados obsoletos y bloqueos entre la UI y los monitores nativos.\r
\r
Al cancelar, borrar, disponer la pantalla o cerrar la app se detiene el audio y se eliminan sus dos archivos conocidos. Android cancela en `onStop`, cierra el worker en `onDestroy` y cancela ante desconexión de salida (`AUDIO_BECOMING_NOISY`). Windows cancela al minimizar o perder la ventana activa. Un salto de más de 2 s del pulso UI cancela al retomar ejecución, como protección adicional ante suspensión; la respuesta real del SO al suspender está NOT_RUN. Volver a primer plano no reinicia ni captura ni reproducción: se requiere otra acción. No se promete eliminación durante un proceso matado sin ejecutar código: el SO libera los recursos y los restos conocidos se eliminan en la siguiente apertura. No hay borrado forense.\r
\r
## Velocidades\r
\r
| Plataforma | Implementación | Estado de validación |\r
|---|---|---|\r
| Windows | Solo 1×. Se rechazan 0,75×/1,25× antes de abrir la salida; UI deshabilitada y limitación visible. No se cambia frecuencia de muestreo para simular conservación tonal. | Selección/rechazo/pause/resume con salida sintética PASS. Criterio completo de tres velocidades: FAIL por alcance no implementado, no por una escucha realizada. |\r
| Android API23+ | `PlaybackParams.setSpeed(0.75/1/1.25).setPitch(1)`, fallback `AUDIO_FALLBACK_MODE_FAIL`. Lectura de vuelta de speed/pitch antes de declarar inicio; rechazo o error visible si el sistema no los admite. No se cambia a otra velocidad silenciosamente. | Compilación PASS. Ejecución instrumentada BLOCKED y escucha/altura acústica NOT_RUN. No se certifica el comportamiento del Moto por compilar. |\r
\r
Contrato oficial consultado: [PlaybackParams](https://developer.android.com/reference/android/media/PlaybackParams). Solicitar pitch=1 y comprobar parámetros no sustituye medir duración ni escuchar la salida real. El soporte Windows de cambio temporal con altura fija queda pendiente; B13/R04 completo no se cierra.\r
\r
## Perfil local de contenido\r
\r
No se modifica el manifiesto B09 1.0.0 ni se altera ningún paquete piloto. Se amplía únicamente el lector local de B12:\r
\r
- `kind=media`, extensión `.wav`, `media.mime=audio/wav`, origen `human`/`synthetic`, transcripción `null` y relaciones de salida vacías. Los medios se enlazan mediante relaciones `media` desde unidad/ejercicio; los cuerpos de texto siguen en versión 1.0.0. No se interpreta un WAV como JSON.\r
- WAV RIFF canónico de cabecera fija de 44 bytes, PCM sin comprimir, signed16 little endian, mono, 16000 Hz; de 1 ms a 30 s, hasta 960044 bytes. Sin MP3/AAC/OGG, estéreo, otros rates, metadatos/chunks WAV adicionales o transcripciones. Formatos fuera del perfil se rechazan.\r
- Se conservan las comprobaciones B12 de ruta canónica/no enlaces/entradas especiales, inventario exacto, límites por archivo/paquete, tamaño declarado, SHA-256, versión, relaciones y referencias. El audio debe pertenecer a la unidad seleccionada. Cambiar el origen después de importar no modifica la instantánea admitida; alterar el catálogo hace fallar la siguiente lectura.\r
- Se requieren `consult`, derechos y revisión vigentes demostrados por `ContentAuthority`, además del resto de admisión de la lección. Para audio humano se exige `MediaConsent(packageRef, artifactRef, sha256, evidenceRef)` en la autoridad externa; copiar una referencia de consentimiento dentro del paquete no lo acredita. El origen sintético no puede presentarse como humano ni aportar un consentimiento humano ficticio. Registro vacío por defecto.\r
- `audioBytes` renueva la autoridad y revalida el paquete completo antes de cada inicio. La reanudación de una referencia pausada también consulta su loader y exige los mismos bytes. Recursos rechazados/en cuarentena nunca se exponen al reproductor de estudio.\r
\r
## Privacidad y almacenamiento\r
\r
Solo `recording.wav` y `reference.wav` en el directorio de sesión. Android: `cacheDir/b13-audio`; Windows: directorio privado `ephemeral`, separado de `Store.media`. Se recuperan restos conocidos al abrir, incluidos los antiguos temporales B12 de Android. No se insertan capturas en SQLite, catálogo, biblioteca o lista de medios exportables; no existe un botón de conservación o envío en B13. El ZIP técnico incluso con medios seleccionados y las copias SQLite excluyen la voz temporal. Android conserva `allowBackup=false`. No hay permisos de red ni transporte nuevo, telemetría, ASR, TTS, evaluación fonética, sincronización ni tutor.\r
\r
Los directorios privados y la autoridad deben estar protegidos por el anfitrión, igual que en B12. No se afirma resistencia a un atacante concurrente con control de esos directorios, cierre físico abrupto del disco ni eliminación de copias externas. Un fallo de borrado muestra error y permite reintentarlo; no se anuncia borrado exitoso cuando falla.\r
\r
## Resultados observados y comandos\r
\r
Los resultados de esta versión están en [COMPROBACIONES_B13.json](../prototipo_b07n/evidencias/b13/COMPROBACIONES_B13.json); los de B07.N/B10/B11/B12 se conservan como históricos.\r
\r
| Comprobación | Estado | Evidencia y límite |\r
|---|---|---|\r
| Regresión JVM Windows | PASS | 93/93 métodos JUnit: 66 previos, 6 de medios, 13 de sesión y 8 del adaptador Java Sound con extremos sintéticos. Sin abrir hardware. [Log](../prototipo_b07n/evidencias/b13/final-tests.txt). |\r
| Task JVM estándar | BLOCKED | `:desktop:test`: conexión del Gradle Test Executor a localhost denegada; ninguna aserción ejecutada por ese task. [Log](../prototipo_b07n/evidencias/b13/jvm-standard.txt). |
| APK de aplicación actual | PASS | `:androidApp:assembleDebug` en el mismo log; solo compilación/ensamblado. |\r
| Fuentes Kotlin de instrumentación | PASS | `:androidApp:compileDebugAndroidTestKotlin`, incluidos escenarios compartidos y modo B13. No equivale a ejecución Android. |\r
| Unit tests Android | NOT_RUN | `:androidApp:testDebugUnitTest` termina `NO-SOURCE`. No hay aserciones ejecutadas en ese task; los escenarios compartidos sí se ejecutan en JVM. |\r
| APK de instrumentación | BLOCKED | Reintentado `:androidApp:assembleDebugAndroidTest`; `compileDebugAndroidTestJavaWithJavac`: worker localhost `Permission denied: getsockopt`. [Log](../prototipo_b07n/evidencias/b13/android-build.txt). |\r
| Ejecución instrumentada Android | BLOCKED | `connectedDebugAndroidTest` solicitado en modo sintético B13; no alcanza el runner por el bloqueo de empaquetado. ADB tampoco inicia su servidor. [Log](../prototipo_b07n/evidencias/b13/android-connected.txt), [ADB](../prototipo_b07n/evidencias/b13/adb-devices.txt). Cero tests Android acreditados. |\r
| Contrato Python B09 y pilotos | PASS | 28/28; B09 y B12 siguen `quarantined` con salida 2 esperada. [Log](../prototipo_b07n/evidencias/b13/python-b09.txt), [pilotos](../prototipo_b07n/evidencias/b13/pilotos.json). |\r
| Captura/permisos reales, acústica, rutas, velocidades, suspensión/cierre/UI | NOT_RUN | [Matriz Windows/auriculares y Moto](../prototipo_b07n/evidencias/b13/MATRIZ_MANUAL.md); aceptación física BLOCKED hasta evidencia observada. |\r
\r
Las pruebas cubren inicio/pausa/reanudación/parada/finalización, selección y rechazo de velocidad, comparación referencia/captura, consentimiento pendiente, denegación/revocación simuladas, silencio/nivel bajo, lectura fallida o sin datos, cancelación en lectura, callbacks tardíos, cierre, recuperación de temporales, exclusión de respaldos y admisión/rechazo/cuarentena de audio. Los endpoints Java Sound y el micro Android de tests son sintéticos; no acreditan permisos reales ni reproducción acústica.\r
\r
Desde `prototipo_b07n`, en un entorno normal:\r
\r
```powershell\r
.\gradlew.bat :desktop:test --init-script evidencias/b11/regresion.init.gradle --console=plain\r
.\gradlew.bat :androidApp:assembleDebug :androidApp:assembleDebugAndroidTest :androidApp:testDebugUnitTest --console=plain\r
.\gradlew.bat :androidApp:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.mode=b13 --console=plain\r
```\r
\r
En este entorno se usa el lanzador alternativo de B12 adaptado a todas las clases actuales, sin el protocolo loopback del Gradle Test Executor:\r
\r
```powershell\r
.\evidencias\b13\run-checks.ps1 -Tasks ':desktop:b13RestrictedTests',':androidApp:assembleDebug',':androidApp:compileDebugAndroidTestKotlin',':androidApp:testDebugUnitTest'\r
```\r
\r
[Script reproducible](../prototipo_b07n/evidencias/b13/run-checks.ps1), [init de JUnit](../prototipo_b07n/evidencias/b13/restricted.init.gradle). Variables de proceso locales, mismos JDK/cachés/SDK que B12; offline, sin nuevas dependencias, cambios globales o drivers. El modo B13 no concede permisos del SO ni abre el micro real. Con ambos APK instalados y un dispositivo/emulador seleccionado se puede ejecutar:\r
\r
```powershell\r
adb -s SERIAL shell am instrument -w -e mode b13 eu.euskera.prototype.test/eu.euskera.prototype.AudioRegressionInstrumentation\r
adb -s SERIAL shell am instrument -w -e mode learning eu.euskera.prototype.test/eu.euskera.prototype.AudioRegressionInstrumentation\r
```\r
\r
`learning` incluye ahora los 6 escenarios compartidos de medios además de la regresión B12. Los modos históricos de audio 0.1.1 se conservan; su modo nativo por defecto presupone un emulador preparado sin señal del host, y no se lanza en el Moto como si fuera una prueba sintética. Ningún PASS histórico se reescribe como resultado B13.\r
\r
## Pendientes\r
\r
Escucha y captura observadas en Windows/auriculares y Moto, permiso real denegado/revocado, liberación del micro ante suspensión/cierre, tiempos y altura tonal en Android, UI/accesibilidad y rutas reales. Windows 0,75×/1,25× requiere una implementación de cambio temporal con altura fija y su validación específica. No se cierra el FAIL histórico de lint de exportación Android API23–25 (B16/B25), R04 completo, paridad de dispositivos ni gates G7/G8. La lección y sus variantes siguen pendientes de derechos y revisión competente.\r
