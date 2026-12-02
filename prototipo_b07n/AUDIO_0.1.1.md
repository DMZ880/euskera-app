# Corrección de grabación Android 0.1.1

Fecha: 02/12/2026, Europe/Madrid. Incidencia: tonos audibles, grabación de voz inaudible, sin cuelgues, según prueba del usuario con 0.1.0. No se ha accedido al teléfono ni recogido su voz.

## Hallazgos y cambios

- El código anterior guardaba 10 s de ceros como una grabación lista. Ahora se comprueban señal de entrada y silencio impuesto por Android. Una captura sin señal suficiente no produce un archivo reproducible ni un mensaje de éxito.
- La lectura anterior usaba byte[] para PCM16 (API obsoleta); ahora usa short[] y serializa los valores con signo en little-endian. El WAV mantiene el mismo formato que los tonos comprobados por el usuario.
- Se verifica el permiso al abrir, estado de inicialización/grabación y errores de lectura; si no llegan muestras durante 2 s o se supera un límite de 13 s se cancela con un mensaje visible. No se reintenta ni abre el micrófono sin otra acción del usuario.
- Se prefiere el micrófono integrado para esta prueba local y se informa de la ruta efectiva. No se alteran ajustes globales ni se fuerza el volumen del dispositivo.
- La pantalla muestra cuenta atrás y nivel de señal junto a los controles. Escuchar permanece deshabilitado hasta completar una captura válida; tonos y selectores de archivo no interrumpen la grabación. Cancelar/minimizar borra el audio temporal e invalida callbacks antiguos.
- La captura se publica después de cerrar la entrada, y los trabajadores se serializan para evitar que una grabación nueva se solape con la liberación de la anterior.
- versionCode 2 / versionName 0.1.1; mismo applicationId, esquema SQLite y formato de respaldo. Se conserva la clave debug local para actualizar la instalación anterior.

No se ha demostrado una causa única del silencio en el teléfono. El indicador de micrófono significa acceso activo, pero no garantiza señal: Android puede silenciar una captura por su política de concurrencia. La versión anterior no distinguía ese estado del audio válido.

## Validación reproducible

Las pruebas usan señal senoidal propia, silencio o fakes; ninguna usa voces personales. El emulador existente se inicia con `-no-window -no-audio -no-snapshot -read-only` y puerto 5580, sin persistir sus cambios ni usar el micrófono del PC. Los comandos de adb apuntan exclusivamente a `emulator-5580`.

Desde la carpeta del prototipo, con las variables Java/SDK y caché del script `construir.ps1`:

```powershell
.\gradlew.bat :androidApp:assembleDebug :androidApp:assembleDebugAndroidTest :desktop:test --offline --console=plain
adb -s emulator-5580 install -r androidApp/build/outputs/apk/debug/androidApp-debug.apk
adb -s emulator-5580 install -r androidApp/build/outputs/apk/androidTest/debug/androidApp-debug-androidTest.apk
adb -s emulator-5580 shell pm grant eu.euskera.prototype android.permission.RECORD_AUDIO
adb -s emulator-5580 shell am instrument -w eu.euskera.prototype.test/eu.euskera.prototype.AudioRegressionInstrumentation
adb -s emulator-5580 shell pm revoke eu.euskera.prototype android.permission.RECORD_AUDIO
adb -s emulator-5580 shell am instrument -w -e mode denied eu.euskera.prototype.test/eu.euskera.prototype.AudioRegressionInstrumentation
```

Los resultados ejecutados se registran en `evidencias/automaticas/N04-audio-0.1.1.json`. Logs completos locales: `audio_fix_tests_final.log`, `audio_android_instrumentation.log`, `audio_android_permission.log`. El manifiesto de evidencia vincula APK y fuentes mediante SHA-256. Los manifiestos de la entrega original describen 0.1.0.

Resultados: 8/8 métodos JVM (los 6 originales y 2 nuevos de PCM), 10/10 comprobaciones de instrumentación con permiso concedido y 2/2 con permiso denegado/cancelado. El AudioRecord real del emulador entrega silencio cuando el audio del anfitrión está desactivado; la app lo rechaza correctamente. El WAV sintético recuperado es idéntico byte a byte al tono esperado de 10 s y se abre/inicia con MediaPlayer. Esto verifica captura/decodificación digitales, no audibilidad física.

Se ejecutó también `:androidApp:lintDebug`. El problema de permiso señalado inicialmente en la apertura del nuevo adaptador se corrigió y ya no aparece. El análisis completo sigue fallando por 5 errores `NewApi` preexistentes en `Backup.kt:83` (Files.move/toPath/StandardCopyOption requieren API26; minSdk23). Ese archivo no se modifica en este arreglo. También hay 5 advertencias previas de SDK/dependencias/manifiesto. No se silencian estos hallazgos con un baseline ni se declara lint superado. Pendiente independiente: resolver y probar las exportaciones en Android 6/7, o revisar el soporte mínimo en una tarea posterior.

La APK se comprueba con `apksigner verify --print-certs`: mismo certificado SHA-256 que 0.1.0 (`7f364170f304bd5d5f3146bdc67a58cba08b5d3d772c9a98f5c65b1770660307`). `aapt2 dump badging` confirma versionCode2/versionName0.1.1 y el permiso RECORD_AUDIO. Se conserva el original como `EuskeraB07N-0.1.0-original-debug.apk` junto a la nueva entrega.

## Comprobación pendiente en el teléfono

Instalar `entrega/Android/EuskeraB07N-0.1.1-audio-debug.apk` como actualización sin borrar datos. Preparar/autorización/permiso, hablar 10 s y observar la barra; después escuchar. Si no funciona, comunicar el texto exacto del estado, si se mueve la barra y la entrada que muestra. Probar también cancelar durante captura y volver a grabar; minimizar debe detener la captura y borrar el archivo. No dar por superada audibilidad, permisos, rutas de auriculares/Bluetooth o compatibilidad de otro Android a partir de resultados del emulador.

## Referencias oficiales consultadas

- [AudioRecord: read short[] y estado de captura](https://developer.android.com/reference/android/media/AudioRecord).
- [Concurrencia y capturas silenciadas por Android](https://developer.android.com/media/platform/sharing-audio-input).
- [MediaPlayer y atributos de reproducción](https://developer.android.com/reference/android/media/MediaPlayer).
