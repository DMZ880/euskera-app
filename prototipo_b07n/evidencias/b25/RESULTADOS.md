# B25 · paridad Android offline — 06/12/2026

## Base y alcance

Ruta `C:/Users/USUARIO/Documents/Euskera/EUSKERA_PAQUETE_REVISADO_CODEX`, rama `p4/b25-paridad-android-offline`, árbol inicial limpio y `HEAD` exacto `2d56019aa6134b244a3f3389c02313107e60d178` (ancestro verificado). Sin fetch, cambio de copia, commit, push, PR ni merge. No se altera `minSdk=23`, la autoridad editorial, los pilotos en cuarentena ni B07.N.

Android empaqueta los 39 recursos originales de la unidad personal B20 desde el mismo directorio que Windows. El adaptador repite los hashes fijados, el dossier, el permiso por artefacto y la admisión `source_checked_personal`; no crea revisión profesional ni banco reservado. La unidad original carece de entradas B14: Android ofrece solo la pareja «Ni → yo» tomada literalmente de su paso `input`, exclusivamente si coincide el hash del manifiesto B20. No se modifica la unidad ni su versión. La ruta privada de Android se canoniza para satisfacer las comprobaciones existentes de audio y catálogo.

## APK y compilación

APK: `../../entrega/b25/euskera-b25-0.1.2-debug.apk` (archivo y SHA-256 en `ARTEFACTO.txt`). Versión `0.1.2` (`versionCode=3`), debug, `minSdk=23`, `targetSdk=36`. Compilación y lint finales se registran en `COMPILACION.txt`. El fallo histórico `NewApi` de exportación API 23–25 en B08.N fue corregido previamente en B16; el lint actual se contrasta con aquel registro, sin convertirlo en uso probado en Android 23–25. Solo hay emulador API 36.1 disponible.

## Ejecución en emulador

AVD `Medium_Phone`, modelo `sdk_gphone16k_x86_64`, x86_64, Android 36.1/API 36, RAM configurada 2048 MiB. La primera sesión tuvo expulsiones por memoria; se reinició el mismo AVD con 2560 MiB solo como parámetro de esa ejecución, sin editar su configuración. Se inició con `-no-audio`, por lo que no se acreditan reproducción audible ni captura real. ADB y el worker Gradle precisaron ejecutarse fuera del sandbox; no se cambiaron drivers, permisos ni ajustes globales. Se limpió únicamente el perfil de prueba de `eu.euskera.prototype` antes del primer recorrido en una compilación previa al cambio de número de versión; el APK final 0.1.2, con el mismo código funcional, se instaló sobre ese perfil y ejecutó la recuperación, SAF, Progreso, Evaluaciones, Unicode, rotación, segundo plano y permiso denegado.

| Comprobación | Estado observado |
|---|---|
| Primer arranque sin cuenta/gateway | **PASS parcial**: arranque en frío, aviso «Datos locales · sin cuenta ni conexión»; B20 apareció sin servicio de PC. El APK solo solicita `RECORD_AUDIO`, no `INTERNET`; no se hizo desconexión física de red. Dos fallos iniciales `TEMP_PATH` y `CATALOG_LINK` se reprodujeron y se corrigieron mediante rutas canónicas Android; el siguiente arranque quedó activo. |
| B20 → ejercicio | **PASS**: se abrió la unidad con aviso «práctica personal contrastada con fuentes · sin revisión profesional». Tras los tres pasos introductorios, «Nahia» en «1 · Leer quién habla» mostró explicación y fuentes HABE/Euskaltzaindia. |
| Guardar vocabulario → repasar | **PASS**: «Ni → yo» produjo `Tarjetas personales (1)` y `Pendientes: 1`; revelación antes de valorar «Bien» programó `2026-12-09T12:31:27.619Z`, luego `Pendientes: 0`. No se atribuye dominio lingüístico a FSRS. |
| Cerrar y reabrir | **PASS**: tras `am force-stop` y nueva apertura, el plan volvió a B20 y el paso activo fue «2 · Completar mi presentación», después de enviar la primera respuesta y continuar. La fecha FSRS exacta se volvió a leer en la segunda sesión y tras otra reapertura: `2026-12-09T12:31:27.619Z`. |
| Progreso offline y Evaluaciones sin banco | **PASS**: Progreso abrió sin gateway, mostró 1 intento de lectura y recuerdo diferido «datos insuficientes»; Evaluaciones mostró «No hay evaluaciones disponibles» y no creó nivel/resultado. |
| Rotación y segundo plano | **PASS acotado**: `adb emu rotate` llevó la jerarquía a rotación 3, con tarjeta y Unicode visibles, y tres giros la devolvieron a 0; el proceso siguió activo. Home → reapertura conservó 1 tarjeta y la misma fecha. No mide uso prolongado ni otras densidades. |
| Permiso de micro desde la app | **PASS denegación**: consentimiento contextual «Grabar ahora» → diálogo Android «Allow ... to record audio?» → «Don’t allow» → mensaje «Permiso denegado» con app activa. Concesión, revocación y captura real **NOT_RUN**. |

### N01 · persistencia y recuperación

**PASS acotado API 36** para la lección, tarjeta, repaso, cierre/reapertura y restauración SAF en el perfil de prueba. La instrumentación `learning` pasó `journeyAndReopen`/`checkpointReplay`; B16 pasó 16 escenarios de respaldo. Falta Moto y recuperación de datos personales reales.

### N02 · migración y rollback

**PASS técnico API 36 con fixtures**: `learning` pasó `b10RollbackAndBackup`; B16 pasó `rollback-sql` y `rollback-files`. **NOT_RUN** como instalación de versión anterior con progreso personal real y actualización in situ en Android. No se afirma que la batería técnica cubra esa ruta.

### N03 · Unicode original

**PASS UI API 36**: se guardó el texto predefinido `Kaixo! Zer moduz? Ñ ñ · Etxea · aguŕ`, se importó dos veces la copia anterior, se rechazó una copia inválida, se cerró y reabrió. La jerarquía mostró 1 texto guardado y el original; el sufijo conservó `U+0061 U+0067 U+0075 U+0072 U+0301`. `learning` pasó además `b11Unicode`. Falta Moto.

### N05 · selector SAF, duplicado y copia inválida

**PASS UI API 36**: `CreateDocument` guardó `euskera-backup.zip` en Descargas (10 149 bytes); `OpenDocument` mostró vista previa compatible «6 eventos educativos y 1 tarjeta». Se confirmó la importación dos veces. El recuento quedó en 1 tarjeta y la fecha UTC idéntica; el texto Unicode creado después de la exportación permaneció. Un archivo de 9 bytes `euskera-invalid.zip` elegido con el mismo selector fue rechazado antes del commit con «Directorio ZIP ausente», sin diálogo de confirmación. Tras reapertura persistieron texto, tarjeta y fecha. El catálogo B20 no viaja en el ZIP; la APK lo instala por separado con su autoridad. `ANDROID_B16.txt` aporta 16/16 escenarios del motor, incluidos `double-import`, `corrupt`, `recovery`, `rollback-sql` y `rollback-files`. Falta repetir en Moto y API 23–25.

### Instrumentación y audio

`am instrument -w -e mode b16 ...`: **PASS 16/16** [log](ANDROID_B16.txt). `mode learning`: **PASS 27/27** [log](ANDROID_LEARNING.txt); son escenarios técnicos en el dispositivo, incluidos Unicode, rollback y reapertura, sin datos personales ni UI SAF. El runner sintético `mode b13` **FAIL** en la aserción de `MediaPlayer` PLAYING (línea 71) dentro del AVD iniciado con `-no-audio`; no acredita un defecto de audibilidad física ni se corrigió fuera de B25. [Resultado](ANDROID_B13_SYNTHETIC.txt) y [stacktrace](ANDROID_B13_CRASH.txt).

El emulador registró `lowmemorykiller` con el proceso de la app en primer plano y expulsiones repetidas de servicios del sistema durante las cargas de la primera sesión de 2 GB. La segunda sesión con 2560 MiB completó los controles anteriores; no se interpreta como PASS de estabilidad sostenida. La matriz B13 de 19 escenarios × 3 rutas conserva **57 NOT_RUN**: no se añade evidencia física de escucha, micro o auriculares.

Capturas de la APK final: [B20 reabierta en paso 2](ANDROID_B20_REOPEN.png), [tarjeta/fecha recuperadas](ANDROID_REOPEN.png), [Evaluaciones sin banco](ANDROID_NO_BANK.png) y [permiso denegado](ANDROID_MICRO_DENIED.png). Son pantallas del perfil sintético del emulador.

## Windows y comparación

`./evidencias/b24/run-checks.ps1 -Block Regression`: **PASS 225/225** con las clases anteriores, incluido B24; [log](REGRESION_WINDOWS.txt). El bloque Windows B24/B23 pasó; B22 quedó bloqueado en sandbox por el handler de URL. Repetidos B22, `uiSmoke` y B20 fuera del sandbox: **PASS**, con el mismo negativo controlado `REOPEN_CARD`. [Detalles](COMPILACION.txt), [smoke](SMOKE_WINDOWS.txt), [B24](B24_WINDOWS.txt), [B20](B20_WINDOWS.txt). No se rebajó ni editó el smoke.

## Moto pendiente y guía reproducible

**NOT_RUN** en Moto. Instalar el APK de `entrega/b25` desde Archivos, abrir sin cuenta y con modo avión activo. Registrar modelo/Android/RAM/espacio/batería/temperatura. Pulsar «Practicar recomendación» (o «Actualizar lecciones» y B20); comprobar el aviso de estado; en el paso de lectura elegir «Ni» → «yo» → «Añadir acepción al vocabulario». Avanzar al primer ejercicio, responder «Nahia», verificar explicación/fuentes; abrir «Repaso espaciado», revelar antes de valorar, anotar fecha. Cerrar desde recientes, reabrir y comprobar la tarea siguiente y la misma fecha. Abrir «Progreso» y «Evaluaciones» sin conexión: registrar datos reales y ausencia de banco, sin inventar nivel. Guardar un original con `Ñ`, `ñ` y secuencia descompuesta `agur\u0301`; reabrir y comparar el original. Hacer copia ZIP con el selector de Android, importar dos veces, y probar un ZIP inválido; comparar recuentos/fecha antes y después. Probar rotación, segundo plano y micro concedido/denegado/revocado desde la app, luego completar cada una de las 57 celdas B13 solo con evidencia observada.

Punto de reanudación exacto en [REANUDAR.md](REANUDAR.md).
