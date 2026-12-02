# Decisiones del prototipo B07.N

## Corrección Android 0.1.1 · 02/12/2026

El usuario autoriza investigar y corregir la APK después de observar tonos audibles y grabación muda. Se conserva AudioRecord/WAV PCM16 mono16k y se sustituye la lectura byte[] de PCM16, obsoleta en Android, por short[] con serialización explícita little-endian. Se valida permiso en el punto de apertura, inicialización, estado de captura, códigos de lectura, entrega de datos, silencio del sistema y pico de señal. El pico mínimo de 32/32768 (aproximadamente -60 dBFS) detecta entrada prácticamente nula; no distingue voz, ruido ni pronunciación. No se aplica ganancia automática ni se modifica el volumen global.

La prueba local prefiere el micrófono integrado cuando existe; se informa de la ruta efectiva. La reproducción usa atributos multimedia. Capturas serializadas evitan abrir un micrófono nuevo antes de liberar el anterior. Cancelar invalida callbacks pendientes, borra capturas parciales y notifica a la UI; publicar una captura ocurre después de liberar la entrada. La UI muestra nivel/tiempo, estado al lado de los controles y bloquea escuchar/tonos/diálogos de archivos durante captura. También se adapta el contrato de progreso en Windows; no se entrega un nuevo EXE en este arreglo Android.

Se añade un runner de instrumentación Android sin dependencias externas para probar el adaptador con señal sintética, silencio y cancelación, además del AudioRecord/MediaPlayer del emulador sin audio del anfitrión. La prueba física del Moto y su ruta de audio no se sustituyen por el emulador. El síntoma comunicado no permite establecer todavía una causa exclusiva en el teléfono.

Fecha: 02/12/2026. Alcance autorizado: prototipo mínimo Windows y compilación Android; N01–N05 con resultados parciales donde falte intervención. No se repite el estudio de viabilidad. Solo se escribe bajo esta carpeta nueva.

## Tecnología y adaptaciones verificadas

- Kotlin y plugin Compose Compiler **2.5.0**; Compose Multiplatform **1.13.0**; Material3 resuelto **1.9.0**. Las versiones transitivas reales están en los lockfiles, no se presume que todos los componentes tengan el mismo número.
- Dos módulos Gradle: `desktop` JVM y `androidApp` Android con Kotlin integrado de AGP. Comparten fuentes de dominio/UI compatibles con ambos entornos JVM en `shared/src/main/kotlin`. Es una decisión limitada al spike Windows/Android: no se presenta como módulo KMP commonMain/Native ni como portabilidad a iOS validada. Los adaptadores de audio y archivos permanecen separados.
- SQLite AndroidX **sqlite-bundled 2.7.1**, sin ORM ni versión alpha. Se usa el mismo código de Store y respaldo en las dos compilaciones; la ejecución solo está validada en Windows. La versión real del motor Windows queda en `evidencias/automaticas/N02.json`.
- **Gradle 9.6.0**, instalado previamente, en lugar del candidato 9.1.0; wrapper fijado y checksum oficial conservado. Caché local aislada `.tools/gradle-home`.
- Java **21.0.8** de Android Studio para Gradle/compilación; JDK Oracle **25.0.1** existente para jpackage y runtime incluido. Se observó fallo real `jpackage.exe is missing` al intentar empaquetar con el JBR21. No se instaló otro Java ni se cambiaron variables globales.
- AGP **9.4.1** sustituye al candidato 9.0.1 después de observar avisos D8 al leer metadatos de Kotlin2.5. El nuevo build termina sin esos avisos. El resultado previo y la corrección se resumen en `RESULTADOS.md`; los logs completos locales no se versionan. Las fuentes Kotlin adicionales usan `android.sourceSets.main.kotlin`, requerido por Kotlin integrado de AGP9.
- SDK/target **36**, Build Tools **36.1.0**, minSdk **23**, desugar_jdk_libs **2.1.5**. No se descargan SDK adicionales ni se aceptan licencias automáticamente. La firma debug se genera en el entorno aislado; no es una firma de publicación.
- El ejecutable portátil Windows incluye runtime. No se crea instalador ni se registra la app en el sistema. EXE sin Authenticode. La prueba no equivale a certificar funcionamiento en otro Windows limpio.

Referencias técnicas consultadas solo para implementar la combinación, no para reabrir viabilidad: [compatibilidad Compose](https://kotlinlang.org/docs/multiplatform/compose-compatibility-and-versioning.html), [matriz Kotlin/Gradle/AGP](https://kotlinlang.org/docs/gradle-configure-project.html), [Kotlin integrado AGP9 y fuentes](https://developer.android.com/build/migrate-to-built-in-kotlin), [D8/R8 y Kotlin](https://developer.android.com/build/kotlin-support). El build y sus logs son la evidencia de esta combinación concreta.

## Datos y respaldo del spike

Esquema v1 mínimo: perfil técnico, ejercicio inmutable propio, eventos, intentos, feedback pendiente, tombstones y referencias de medios. Los campos educativos de un producto completo quedan fuera de alcance. UTC observado no es reloj confiable ni tiempo causal. No hay cálculo de memoria, notas lingüísticas o sincronización.

El texto original se guarda exactamente; la clave NFC se calcula por separado. Intento, feedback y evento se escriben en la misma transacción; FK por conexión, unicidad y validaciones de dominio. El fixture v0 tiene `legacy_attempts(id, original)`; se toma copia SQLite consistente con VACUUM INTO y se verifica su lectura antes de migrar. No se afirma compatibilidad con esquemas históricos que no existían.

ZIP propio v1 sin firma, preferencias técnicas fijas, referencia del fixture y eventos JSONL. Límites más estrictos que el contrato general: 16 MiB de ZIP y total descomprimido, 4 MiB por archivo, 100 entradas, 1.000 eventos; 16 KiB por evento, profundidad12 y razón100:1. Solo nombres exactos permitidos. Se revisa el directorio central para rechazar cifrado, enlaces y archivos especiales; se leen datos acotados en memoria, sin extraer rutas de terceros a disco. El preview conserva los bytes ya validados y la importación no vuelve a leer un ZIP que pudiera cambiar entre confirmación y commit.

Mismo UUID/cuerpo idéntico es no-op; mismo UUID/cuerpo diferente es conflicto con rollback. El tombstone domina intentos anteriores/concurrentes y borra texto local derivado. El respaldo conserva recibos opacos de eventos redactados (UUID/hash) y el evento de borrado, sin recuperar el texto. No hay compacción de tombstones ni política distribuida de epochs. Perfil técnico ajeno o epoch distinto se rechaza; crear/importar perfiles separados es ampliación futura, no se fusiona por nombre.

Los medios son archivos inmutables por hash; únicamente los tonos seleccionados se incluyen en el ZIP. Un import fallido revierte BD y elimina los archivos nuevos creados durante ese intento. Un cierre abrupto entre publicación de un blob y commit puede dejar un blob huérfano sin referencia; nunca se exporta sin fila autorizada. Recuperación/limpieza exhaustiva de huérfanos queda pendiente. No se promete borrado forense.

## Audio y permisos

Windows usa Java Sound, Android usa AudioRecord/MediaPlayer. La UI solicita consentimiento antes de abrir el micrófono; Android solicita además RECORD_AUDIO en contexto. No se automatizan permisos del sistema. Windows conserva los controles de privacidad del SO existentes. Audio efímero, límite10s, generaciones de cancelación y detención al minimizar/cerrar/segundo plano. Las carreras y el comportamiento con hardware real siguen sujetos a N04, no se aceptan por inspección estática.

La UI solo permite reproducción1×. Java Sound aún no tiene un adaptador validado para 0,75/1,25× conservando altura. Android tiene PlaybackParams con pitch1 en el adaptador, pero sus velocidades tampoco se exponen ni se han validado en Moto. Esta carencia impide cerrar N04. No se introduce una biblioteca DSP sin probar para aparentar el cumplimiento.

## Correcciones de ingeniería aplicadas

| Corrección | Aplicación en esta entrega |
|---|---|
| C01 | Sin S45 ni FSRS. N06 fuera de alcance. |
| C02 | Sin synthesize.py, TTS ni lanzadores de shell con textos. |
| C03 | B07.N independiente de corpus/modelos; sin gate de calidad IA inventado. |
| C04 | Sin adaptación/estadísticas educativas avanzadas; solo registro técnico. |
| C05 | Respaldo local separado de sincronización y de tutor/corrección abierta. |
| C06 | No se declara cerrado P0/B08 por haber construido este spike. |
| C07 | Fixtures propios y artefactos normales fijados; sin descargas IA. |
| C08 | Sin unidad A1 de producción ni evaluación editorial implícita. |
| C09 | UTC observado, recibos/tombstones e idempotencia; no se usa un contador para inferir elapsed. Sync/concurrencia distribuida diferidos. |
| C10 | Sin libros/audios de terceros. Manifiestos/licencias de dependencias conservados; publicación no autorizada ni auditada aquí. |
| C11 | PASS limitado al alcance ejecutado; Moto, captura y latencia pendientes explícitos. |
| C12 | Lockfiles, hashes de dependencias/entrega/fuentes y logs reales. Hashes propios son baseline de integridad, no autenticación del editor. |
