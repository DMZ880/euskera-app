# Prototipo mínimo B07.N

## Extensión de persistencia B10 · 03/12/2026

El código compartido incorpora un puerto educativo sin UI (`ProgressRepository`), eventos de intento/repaso y replay determinista. `Store` migra a esquema SQLite 2, con copia consistente previa y rollback transaccional; los datos técnicos B07.N permanecen sin reclasificación. [Contrato y resultados B10](../documentacion_tecnica/B10_EVENTOS_MIGRACIONES.md): 17 pruebas JVM PASS Windows y compilación Android PASS; ejecución B10 en Moto pendiente. No cambia la UI ni los paquetes de entrega históricos.

El ZIP v1 descrito abajo sigue siendo técnico: si hay eventos educativos B10, exportar ese ZIP falla para evitar omitirlos. `Store.backupDatabase(archivoNuevo)` crea una copia completa de la BD, sin medios externos y sin cifrado; el formato portátil de producto queda para B16. No sustituir una BD abierta con una copia ni abrir el esquema 2 con una versión antigua del programa. La copia previa permite volver al esquema anterior con la app cerrada.

## Actualización de audio Android · 0.1.1

La APK corregida está en `entrega/Android/EuskeraB07N-0.1.1-audio-debug.apk`. Instálala como actualización de la anterior, sin desinstalar ni borrar datos. La pantalla debe indicar Android v0.1.1. Los resultados y límites de las pruebas están en `AUDIO_0.1.1.md`.

Para repetir la prueba: pulsa **Preparar grabación…**, autoriza y concede el permiso de Android si aparece. Habla cerca del teléfono durante los 10 segundos indicados. La barra de nivel debe moverse. **Escuchar grabación** se activa al terminar y solo si hay una captura válida. El aviso aparece junto a los botones de audio. Si no entra señal, la app informa del silencio o del bloqueo en lugar de presentar la captura como correcta. Anota el mensaje exacto si sigue fallando. El adaptador intenta usar el micrófono integrado y muestra la entrada realmente asignada por Android.

La grabación continúa siendo temporal y local; no se incluye en el respaldo. La nueva versión no cambia el esquema de datos ni los formatos de exportación. La confirmación de audibilidad en el teléfono sigue correspondiendo a la siguiente prueba del usuario.

Este trabajo implementa únicamente el núcleo autorizado el 02/12/2026. La base técnica está resumida en [`../documentacion_tecnica`](../documentacion_tecnica) y las correcciones C01–C12 en [`DECISIONES.md`](DECISIONES.md). Los materiales y la documentación de origen se conservan fuera de este prototipo. No contiene curso completo, tutor, ASR, TTS, FSRS, sincronización ni servidor.

## Crear y abrir en Windows

1. Desde esta carpeta, ejecuta `.\construir.ps1` en PowerShell. El script compila Windows y Android y crea los paquetes en `entrega`; Gradle puede descargar dependencias en la primera ejecución. Requiere Android Studio con JDK 21, Android SDK instalado y un JDK con `jpackage` (indícalo mediante `EUSKERA_PACKAGE_JAVA` si no está en `PATH`).
2. Abre `entrega/Windows/EuskeraB07N.exe` con doble clic. Conserva junto al EXE las carpetas `app` y `runtime`. Incluye Java y no necesita Android Studio, cuenta ni conexión para funcionar.
3. Escribe un texto como `Kaixo! Ñ ñ · Etxea · ¿Zer moduz?` y pulsa **Guardar texto**.
4. Cierra con la X y vuelve a abrir. El texto debe aparecer exactamente igual.
5. Con volumen moderado, pulsa **Tono 5 s** y **Detener / cancelar**. El sonido es un tono técnico propio, no una voz.
6. Pulsa **Preparar grabación…**. Lee el aviso y elige **Autorizo grabar ahora** solo si deseas probar el micrófono. Habla durante 10 segundos; después pulsa **Escuchar grabación**. **Detener / cancelar** borra el archivo temporal. Denegar debe permitir seguir usando texto.
7. Pulsa **Exportar ZIP…**, elige una ubicación y después impórtalo. Revisa las cantidades y confirma. Repite la importación: el número de textos no debe aumentar. La casilla de medios solo incluye los tonos técnicos, nunca tu grabación temporal.

Los datos se guardan en `%LOCALAPPDATA%\EuskeraB07N`, separados del código y del ejecutable. En Android se usa el almacenamiento privado de la aplicación. La base es `euskera.sqlite`; no copies este archivo mientras la app esté abierta: utiliza **Exportar ZIP**. Los respaldos son ZIP sin cifrar y sin firma y contienen tus textos. Usa solo copias propias de confianza. Una copia en otro lugar no se borra al eliminar un texto de la aplicación.

Para pruebas aisladas, establece `EUSKERA_DATA_HOME` al directorio que elijas antes de iniciar el EXE. No abras dos instancias sobre el mismo directorio. La aplicación es personal y no implementa gestión de perfiles: solo admite su perfil técnico fijo y rechaza otro perfil/epoch. En un equipo nuevo un respaldo antiguo no permite conocer borrados posteriores; no es una herramienta de sincronización.

## Qué falta comprobar contigo

La audibilidad real, el micrófono y las combinaciones de permisos/dispositivos necesitan tu participación. No cambies ajustes de privacidad globales para hacer pasar una prueba; si el sistema deniega acceso, anota el resultado. La reproducción Windows está limitada a 1×. Las velocidades 0,75× y 1,25× conservando altura y la medición de latencia UI de 100 acciones siguen pendientes.

El APK de `entrega/Android/EuskeraB07N-debug.apk` es una compilación de desarrollo. No se ha instalado en el Moto. Para probarlo, abre esta carpeta `prototipo_b07n` en Android Studio, conecta el Moto y autoriza tú la depuración si quieres utilizarla; selecciona el teléfono y ejecuta la app. También puedes transferir el APK e instalarlo manualmente. Cualquier permiso o aviso del teléfono debes resolverlo tú. No se han iniciado adb ni cambiado drivers.

Después, repite los pasos de texto, cierre/reapertura, audio y respaldo en el Moto. Las pruebas en Android no se consideran superadas por haber generado un APK. La matriz exacta está en `evidencias/MATRIZ_MANUAL.md` y los resultados en `RESULTADOS.md`.

## Compilar y repetir las pruebas

En PowerShell, desde esta carpeta:

```powershell
.\construir.ps1
```

El script configura solo variables del proceso y guarda cachés en `.tools`. Ejecuta los tests Windows y genera Windows/Android. No instala en dispositivos ni acepta licencias Android. La primera ejecución del wrapper puede descargar Gradle y las dependencias normales. Los tests no usan ni modifican tus datos personales: crean bases temporales. Los paquetes generados se ignoran en Git.

## Límites deliberados

- Fixtures técnicos propios, sin corrección lingüística ni calificaciones de nivel. Los intentos son `needs_review`.
- Original exacto y clave NFC separada; no se eliminan tildes ni espacios.
- Respaldos v1: máximo 16 MiB comprimidos/descomprimidos, 4 MiB por archivo, 100 entradas y 1.000 eventos; límites más estrictos que la propuesta general. Preview, comprobación de hashes, rutas permitidas, claves JSON duplicadas, relaciones y commit transaccional.
- Borrados dominan importaciones anteriores. Se conserva un recibo de evento con UUID/hash y texto eliminado vacío. No hay compactación de tombstones ni epochs distribuidos.
- Audio de micrófono efímero; no hay botón de guardado permanente ni inclusión en exportaciones. Solo se abre tras acción y confirmación explícitas.
- No se promete borrado forense, sincronización, autenticidad del remitente de un ZIP ni soporte de paquetes externos.
