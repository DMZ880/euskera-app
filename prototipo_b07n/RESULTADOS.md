# Resultados B07.N · 02/12/2026

## Seguimiento de audio Android · versión 0.1.1

El usuario ha instalado la APK original y comunica que tonos de 5/30 s y demás botones funcionan, sin cuelgues ni cierres; la reproducción de su grabación es inaudible aunque aparece el indicador de micrófono. Es un resultado comunicado por el usuario, sin acceso a los PCM, ajustes ni logs de su teléfono. La captura original aceptaba un WAV de silencio como correcto y no mostraba progreso local ni impedía escuchar durante la captura. La corrección y sus resultados están detallados en `AUDIO_0.1.1.md`; las conclusiones de la entrega 0.1.0 que siguen son históricas, no la evidencia de esta nueva versión.

Prototipo ejecutable Windows y APK debug generados localmente en `entrega`; los binarios no se versionan. Se ha seguido la documentación técnica del repositorio y las correcciones C01–C12, sin repetir viabilidad ni modificar los documentos de origen. **N01–N05 no están aprobadas globalmente para ambas plataformas.** La ejecución en Moto y la matriz completa de audio siguen pendientes. El usuario probará el micrófono después; no se ha capturado su voz.

## N01 · Apertura, cierre y persistencia

**PASS en el alcance Windows observado.** EXE portátil con runtime incluido: tres ciclos completos de guardar/cerrar/reabrir, seis aperturas visibles, con uno/dos/tres textos conservados. Se cerró mediante Alt+F4, que ejecuta la misma ruta de cierre de la ventana. Además, el test ejecutó tres ciclos de procesos JVM independientes con seis aperturas y comprobación del snapshot (`evidencias/automaticas/N01-process.json`). Las capturas locales no se versionan.

El empaquetado final se comprobó de nuevo mediante `--probe` y SQLite sobre los tres textos de UI. El código de aplicación se conserva; el último ajuste del paquete fija codificación de diagnóstico UTF-8 y acceso JNI explícito. Se documentó el hash del código y del artefacto. EXE sin Authenticode; no hay instalador. No se solicitaron privilegios de administrador/UAC. No se requiere cuenta ni servidor. La prueba no incluyó desconexión física de la red ni otro PC Windows limpio.

**Android: compilación PASS; instalación y ciclos NOT_RUN.** APK para minSdk 23 / target 36; firma debug verificada con apksigner. Incluye arm64-v8a, armeabi-v7a, x86 y x86_64; ABI/Android real del Moto aún no observados. No se ejecutó adb ni se instaló en emulador/Moto.

## N02 · SQLite, transacciones y migración

**PASS del motor Windows; Android NOT_RUN.**

- 100 eventos únicos esperados; 10 reenvíos idénticos sin duplicación.
- 5/5 entradas inválidas rechazadas, snapshot anterior intacto; dos controles negativos de FK adicionales.
- Cinco procesos terminados abruptamente con Runtime.halt en cinco puntos dentro de transacciones. Al reabrir: snapshot anterior idéntico, integrity_check y FK correctos; cero intentos o feedback parciales. Los cinco puntos son anteriores al commit; el estado posterior se comprueba mediante guardados normales, no se afirma un corte posterior a commit no realizado.
- Migración transaccional del fixture v0→v1 preserva original y NFC; copia previa consistente leída con integrity_check. Una migración con UUID inválido falla y conserva tabla/contenido v0 y user_version0.

Evidencia: `evidencias/automaticas/N02.json`, `N02-migration.json` y los seis tests JUnit sin fallos en la ejecución registrada. La versión real SQLite se consulta desde el driver de la aplicación y se registra en N02; no se sustituye por la versión del CLI/Python del equipo.

## N03 · Unicode

**PASS del motor Windows; Android NOT_RUN.** 24/24 cadenas propias conservadas exactamente tras SQLite→ZIP→importación: NFC/NFD, ñ, combinados, signos, espacios, RTL, emoji, vacío y límite de 4096. Dos pares de equivalencia NFC coinciden; ocho pares distintos no colapsan. La UI también muestra Ñ/ñ y un carácter combinado después de reabrir. Esto es conservación técnica de texto, no revisión lingüística.

Evidencia: `evidencias/automaticas/N03.json`. Un diagnóstico inicial por consola usó una página de códigos de Windows incompatible; no se tomó esa representación como corrupción de BD. El resultado se verificó independientemente contra los puntos de código de la BD y el ZIP, y la ejecución final fuerza UTF-8.

## N04 · Audio y permisos

**FAIL del requisito de velocidades disponibles; matriz completa NOT_RUN.** La UI observada solo permite 1×. No se afirma que el resto de escenarios haya fallado: siguen pendientes de ejecución real.

PASS limitado: fixtures WAV propios de 5 y 30 s, PCM16 mono16kHz, tamaños/hashes/duraciones digitales exactas; 100 cancelaciones en reposo sin error. Desde la UI Windows se inició el tono5s a 1× y el adaptador devolvió éxito. No se escuchó ni midió la salida acústica; audibilidad/duración por altavoz o auriculares siguen NOT_RUN. Captura: **NOT_RUN, pendiente del usuario**. Los permisos concedido/denegado/revocado y cancelación/suspensión/cierre durante captura requieren prueba real.

Falta implementar/validar reproducción0,75/1,25× con altura conservada en Windows; la UI solo ofrece1×. Latencia UI p95 de100 acciones: NOT_RUN, sin cifras inventadas. La matriz24 escenarios no se considera superada. El código prepara la captura con confirmación, pero no se presenta como prueba de funcionamiento del micrófono.

Evidencia: `evidencias/automaticas/N04-fixtures.json` y `evidencias/MATRIZ_MANUAL.md`.

## N05 · Respaldo e importación

**PASS de los12 escenarios del motor Windows; Android NOT_RUN.** Se usa una copia de124 eventos (100 N02+24 N03) y un WAV propio seleccionado. Se verifica snapshot lógico y bytes del medio; importar dos veces conserva124 UUID y contenido. Casos: ida/vuelta; duplicado; versión 0 rechazada; ZIP truncado; hash/claves JSON alterados; rutas hostiles/enlace; límites/razón; versión futura/perfil ajeno; cancelación parcial; conflicto UUID; borrado y copia antigua; exclusión de secretos/efímeros y medios por defecto.

Los escenarios incluyen controles múltiples, no representan124casos de usuario ni24/24 en ambas plataformas. La migración de SQLite v0 está en N02; el formato de backup v0 no se migra: se rechaza explícitamente.

La UI Windows exportó un ZIP propio de3 eventos, mostró el preview y lo importó sin aumentar los3 textos. La repetición de importación se verificó en el motor, no dos veces desde el diálogo. Evidencia: `evidencias/automaticas/N05.json`; capturas y ZIP de UI locales no se versionan. Se rechazan conflictos con rollback; un hash dentro del ZIP no autentica a su remitente. El respaldo tiene límites reducidos y perfil único; no constituye sync.

## Fallos encontrados y correcciones

1. El JBR21 disponible no tenía jpackage: el empaquetado falló. Se resolvió utilizando jpackage/runtime de un JDK25 existente.
2. Las fuentes Kotlin compartidas no se incluyeron con la configuración Android inicial; se corrigió según el esquema de Kotlin integrado de AGP9.
3. AGP9.0.1 generó avisos D8 sobre metadatos Kotlin. Se cambió a 9.4.1 y la compilación terminó sin esos avisos.
4. El build Android indica que no pudo quitar símbolos de dos librerías nativas y las empaqueta tal cual. No es fallo de compilación; aumenta tamaño y no valida ejecución. No se instala NDK ni se cambia el SDK para ocultar el aviso.
5. Quedan advertencias de deprecación/valores no usados del build y advertencias apksigner sobre entradas META-INF/v1. Se conserva salida completa; firma APK v1 y v2 verificadas; v3/v4 no presentes. No es un paquete de publicación.

## Entrega, evidencia y siguiente paso

Los seis métodos JUnit terminaron sin fallos en la ejecución registrada. El script `construir.ps1` se ejecutó con wrapper fijado y también con `-Offline` tras descargar dependencias. Los logs, XML y el manifiesto detallado con rutas locales se conservan fuera del repositorio; se incluyen los JSON de resultados relevantes. `gradle/verification-metadata.xml` y lockfiles fijan dependencias. La entrega original no tenía historial Git; esta copia se incorpora en la rama `feat/prototipo-b07n`.

No se han descargado modelos ni usado materiales originales para fixtures; no hay cambios de drivers/configuración global. El runtime Oracle25 conserva sus términos NFTC en `entrega/Windows/runtime/legal`. Esta entrega es personal; la publicación y auditoría exhaustiva de licencias transitivas quedan fuera de alcance.

Recomendación: **cerrar N04 con micrófono/altavoz/auriculares reales y completar N01–N05 en el Moto antes de decidir B08.N**. Resolver después las velocidades y la medida de latencia. Mantener IA y curso A1 completo diferidos. Las instrucciones sencillas están en `LEEME.md`.
