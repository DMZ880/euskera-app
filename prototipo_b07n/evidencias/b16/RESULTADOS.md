# Resultados B16 — 05/12/2026

Rama `p1/b16-exportacion-importacion`, HEAD/base al inicio
`d5c3e9d17300887bd4992dbaa14e7f2d71f17e8e`, misma copia autorizada,
árbol inicialmente limpio. Sin fetch repetido, cambio de copia, push, PR ni merge.
[Contrato del producto y límites](../../../documentacion_tecnica/B16_EXPORTACION_IMPORTACION.md).

| Comprobación | Resultado observado |
|---|---|
| JUnit Windows, fuentes actuales y lanzador directo existente | **PASS 126/126**: 16 B16 y 110 de regresión, incluidos N05 y vectores FSRS B15. No equivale al task estándar bloqueado. |
| B16 roundtrip SQLite/archivos/reapertura | **PASS**: originales exactos, eventos B10/checkpoint B12, identidad/nota/frase B14, valoraciones/configuración B15, memoria/fecha/pausa/aplazamiento y WAV N05 conservados. Catálogo/voz efímera excluidos. |
| Doble importación | **PASS**: sin duplicados y `total_changes()` inalterado; ninguna escritura de datos en la segunda importación. |
| v1 | **PASS**: subconjunto técnico importado dos veces tanto en perfil vacío como sobre perfil con B10/B14/B15; no inventa eventos/tarjetas/repasos ni elimina los existentes. |
| Corrupto/futuro/límites/rutas/referencias/medios | **PASS**: truncado, cuerpo inválido, proyección alterada, versión futura, límite de archivo, ruta ajena, tarjeta/medio ausente, bytes de WAV cambiados, inventario distinto. Exportación incompleta rechazada. |
| Conflictos | **PASS**: UUID educativo, edición de tarjeta, identidad equivalente con otro UUID, historial de repaso local divergente y archivo previo alterado; destino intacto. |
| Rollback SQL y archivos | **PASS**: fallo SQL al actualizar proyección y cancelación después de publicar WAV antes de commit; datos/archivos previos intactos y reintento posterior válido. |
| Recuperación de interrupción | **PASS** sobre artefactos simulados de journal antes/después de commit: elimina WAV no confirmado y conserva confirmado. No es un apagón físico ni prueba de muerte real del proceso en esos puntos. |
| Publicación | **PASS**: archivo ZIP previo no sustituido; exige nombre nuevo. No se sustituye una BD abierta. |
| Smoke Windows real | **PASS**: exportar desde botón → importar/confirmar dos veces en perfil temporal vacío → cerrar → nueva JVM → mismo progreso, tarjeta/acepción/frase y **texto exacto de fecha UTC B15**. |
| Regresión negativa del smoke | **PASS de detección**: el mismo verificador rechaza una tarjeta eliminada con `UI_ASSERT[REOPEN_CARD]`, salida 1 esperada. |
| Android `lintDebug`, minSdk23 | **PASS**, 0 errores, **0 NewApi**, 5 warnings y 1 hint conservados; sin supresiones ni cambios de mínimo. |
| Android aplicación | **PASS** `assembleDebug`, APK principal generado con código compartido actual. No es una ejecución Android. |
| Kotlin de instrumentación Android | **PASS** `compileDebugAndroidTestKotlin`, incluidos `BackupRegression` y los 16 escenarios compartidos. |
| APK completo de instrumentación | **BLOCKED** `compileDebugAndroidTestJavaWithJavac`: worker no conecta a localhost, `java.net.SocketException: Permission denied: getsockopt`. No se reutiliza una APK antigua. |
| `:desktop:test` estándar | **BLOCKED** al conectar Gradle Test Executor con `127.0.0.1`, mismo error. Sin sustituir el check de Actions ni atribuirle PASS. |
| Android/SAF en emulador | **BLOCKED / NOT_RUN**: AVD `Medium_Phone` listado, pero `adb devices -l` no consigue arrancar daemon; no hay dispositivo accesible. Cero pruebas Android ejecutadas. |
| Moto físico | **NOT_RUN**, no conectado ni instalado. Las **57 celdas físicas B13 siguen NOT_RUN**. |
| Python/editorial | **PASS 28/28**; validadores de ambos pilotos B09/B12 devuelven 2 y `quarantined`, caso negativo esperado. No concede permisos/revisión editorial. |
| Lanzadores independientes anteriores | **PASS** B11 39 métodos y B14 4; se actualizan sus listas de fuentes por las nuevas dependencias del codec, sin alterar sus pruebas. |

El selector nativo Windows no está automatizado: el smoke inyecta únicamente una
elección determinista de `portable.zip` dentro del temporal. El FilePort, formato,
IO, vista previa/preflight, confirmación, importación y paneles son reales. El
catálogo hipotético de test está disponible por instalación independiente: no viaja
en el ZIP ni concede aprobación al piloto. Las aserciones positivas se leen desde
accesibilidad de la ventana, sin consultar SQL para aprobar progreso/tarjeta/fecha.

## Comandos ejecutados

Desde `prototipo_b07n`, con JBR21.0.8, SDK/caché ya existentes y variables solo del
proceso. El wrapper B13 fija `--offline`, init script existente y memoria; no se
instalan dependencias ni se cambia el entorno global.

```powershell
$classes = @('BackupTests','CardReviewTests','VocabularyTests','ProgressTests',
    'EvaluationTests','ContentTests','CoreTests','AudioSignalTests','AudioSessionTests',
    'DesktopAudioTests','PitchPreservingTempoTests') |
    ForEach-Object { 'eu.euskera.prototype.' + $_ }
.\evidencias\b13\run-checks.ps1 -Tasks @(':desktop:b13RestrictedTests',
    ('--args=' + ($classes -join ' ')), ':desktop:uiSmoke', ':androidApp:lintDebug',
    ':androidApp:assembleDebug', ':androidApp:compileDebugAndroidTestKotlin')

# Intento estándar y APK de instrumentación, con --continue para obtener también lint:
.\evidencias\b13\run-checks.ps1 -Tasks @(':desktop:test', ':androidApp:lintDebug',
    ':androidApp:assembleDebug', ':androidApp:assembleDebugAndroidTest', '--continue')

# Última comprobación después de actualizar los mensajes heredados v1:
.\evidencias\b13\run-checks.ps1 -Tasks @(':desktop:b13RestrictedTests',
    ('--args=' + ($classes -join ' ')), ':androidApp:assembleDebug')

.\evidencias\b11\verificar-jvm.ps1
.\evidencias\b14\verificar-jvm.ps1 -OnlyB14

& 'C:/Users/USUARIO/AppData/Local/Android/Sdk/platform-tools/adb.exe' devices -l
& 'C:/Users/USUARIO/AppData/Local/Android/Sdk/emulator/emulator.exe' -list-avds
```

Desde la raíz, también ejecutados:

```powershell
python -m unittest discover -s contenido_b09 -v
python contenido_b09/validate_manifest.py contenido_b09/piloto
python contenido_b09/validate_manifest.py contenido_b12/piloto
git diff --check
```

Se realizó una primera batería de 124 métodos y smoke, después 126 al añadir
recuperación/journal y fallo SQL. En revisión se separó la limpieza posterior al
commit de la rama de rollback: un fallo al borrar el journal no puede borrar WAV ya
confirmado. Tras ese ajuste se recompilaron y repitieron JUnit/smoke/lint/APK principal
con las fuentes finales. Se actualizaron también los dos mensajes heredados del exportador técnico v1 para dirigir a v2 y se volvió a compilar/ejecutar JUnit completo y assembleDebug. No se rebajaron aserciones ni se ocultaron errores.

Logs completos de desarrollo en `build/b16-validation/`; resultados finales, hashes y extractos en [COMPROBACIONES_B16.json](COMPROBACIONES_B16.json),
[GRADLE_FINAL.txt](GRADLE_FINAL.txt), [LINT_ANDROID.txt](LINT_ANDROID.txt),
[BLOCKERS.txt](BLOCKERS.txt) y logs UI adjuntos. N05 original y B15 originales se
conservan; N05 de esta regresión se guarda por separado.

## Comandos pendientes Android y SAF

**No ejecutados** por el bloqueo ADB/worker. En un emulador de prueba aislado, una vez
accesible y con APK principal/instrumentación recién compiladas:

```powershell
# Sustituir EMULATOR_SERIAL por el serial de un emulador de prueba, nunca un Moto personal.
adb -s EMULATOR_SERIAL install -r androidApp/build/outputs/apk/debug/androidApp-debug.apk
adb -s EMULATOR_SERIAL install -r androidApp/build/outputs/apk/androidTest/debug/androidApp-debug-androidTest.apk
adb -s EMULATOR_SERIAL shell am instrument -w -e mode b16 eu.euskera.prototype.test/eu.euskera.prototype.AudioRegressionInstrumentation
adb -s EMULATOR_SERIAL shell am start -n eu.euskera.prototype/.MainActivity
```

SAF manual pendiente: en un perfil de prueba vacío y catálogo de fixture admitido
por separado, crear progreso/tarjeta/repaso; exportar con CreateDocument a almacenamiento
**local** elegido; abrir otro perfil temporal limpio, seleccionar el ZIP con
OpenDocument, comprobar resumen/avisos, confirmar dos veces, cerrar/reabrir y comprobar
progreso/frase y fecha exacta. Repetir cancelación del selector, rechazo de corrupto/
futuro/conflicto y fallo del proveedor sin éxito aparente. Ejecutar en API23/25 y
API26+; dejar NOT_RUN lo no observado. El modo `b16` comprueba SQLite/archivos y no
automatiza SAF; no presentarlo como aceptación del picker.

Pendientes: ejecución Android/SAF, API23–25 en runtime, Moto, desconexión física,
concurrencia entre procesos, apagón físico, grandes perfiles, accesibilidad completa
e instalador. Sin paridad global ni cierre R07/NF02/G7/G8. Copia privada sin cifrar ni
firma; curso/autoridad se reinstalan por separado. Sin B17, IA, sync ni cambios de audio.
