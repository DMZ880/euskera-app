# B19 — resultados y pendientes

05/12/2026, Europe/Madrid. Misma ruta/rama/base autorizadas: `C:/Users/USUARIO/Documents/Euskera/EUSKERA_PAQUETE_REVISADO_CODEX`, `p2/b19-panel-progreso`, `fa1e226423dd19b2a4c02d53fda10f2942d40d01`. Árbol inicialmente limpio; comprobación local de ancestro salida 0. [Registro inicial](INITIAL_CHECKS.txt). Sin fetch, copia alternativa, recreación de rama, commit, push, PR ni merge. No se abrió la BD personal ni se instalaron dependencias/permisos/drivers/ajustes globales.

[Contrato B19 y pasos Windows](../../../documentacion_tecnica/B19_PANEL_PROGRESO.md).

## Comandos ejecutados

Desde `prototipo_b07n`, PowerShell; wrappers existentes utilizan JBR 21.0.8, SDK/caché ya presentes y `--offline`. TEMP/TMP solo de proceso al temporal ya autorizado; no cambios globales. El nuevo wrapper enumera las mismas clases anteriores y añade ProgressDashboardTests; no sustituye tests ni altera el CI hospedado.

```powershell
# Primeras compilaciones y batería específica
./evidencias/b13/run-checks.ps1 -Tasks @(':desktop:compileTestKotlin', ':androidApp:compileDebugKotlin')
$env:TEMP='C:/Users/USUARIO/AppData/Local/Temp'
$env:TMP=$env:TEMP
./evidencias/b13/run-checks.ps1 -Tasks @(':desktop:b13RestrictedTests', '--args=eu.euskera.prototype.ProgressDashboardTests')

# Regresión, smoke y compilación/lint Android
./evidencias/b19/run-checks.ps1

# Intento con workers estándar, separado del runner directo
./evidencias/b13/run-checks.ps1 -Tasks @(':desktop:test', ':androidApp:assembleDebugAndroidTest', '--continue')

# Detección de dispositivo; sin instalar ni ejecutar APK
& 'C:/Users/USUARIO/AppData/Local/Android/Sdk/platform-tools/adb.exe' devices -l
```

Desde la raíz del repositorio:

```powershell
$env:PYTHONUTF8='1'
python -m unittest discover -s contenido_b09 -v
python contenido_b09/validate_manifest.py contenido_b09/piloto
python contenido_b09/validate_manifest.py contenido_b12/piloto
git diff --check
```

## Resultados observados

| Comprobación | Resultado final observado |
|---|---|
| JVM Windows, fuentes finales | **PASS 180/180**, 16 B19 + 164 regresiones previas; cero fallos/omisiones. JavaExec/JUnit existente con las mismas clases compiladas que descubre el task estándar. [FINAL.txt](FINAL.txt), salida de proceso 0 |
| Smoke real Windows | **PASS**, nueve sesiones positivas y detección de fallo controlado exacto `UI_ASSERT[REOPEN_CARD]` (salida 1 esperada), sin rebajar aserciones anteriores. [Resultado](UI_RESULT.txt); logs `UI_*.txt` |
| B19 UI | Estado vacío, navegación a práctica, dos intentos independientes (un rechazo), tiempo medido real, primer review sin falsa retención, resumen reservado por destreza, restauración/reapertura offline con mismo tiempo |
| B16/B17/B18 | PASS: copias anteriores, doble restore/reapertura, copia antigua no resucita corrección retirada, refuerzo B17 deja de usarla, ausencia de banco no bloquea y ZIP sin secretos/material B18 |
| APK principal Android | **PASS de compilación** `assembleDebug`, fuentes finales; hash/tamaño en [COMPROBACIONES_B19.json](COMPROBACIONES_B19.json) |
| Kotlin de instrumentación Android | **PASS/UP-TO-DATE**, no ejecución de tests Android ni aceptación de ciclo de vida en Moto |
| Lint Android | **PASS**, 0 errores, 5 warnings y 3 hints; sin baseline/supresiones nuevas. [Informe](LINT_ANDROID.xml) |
| Workers estándar desktop:test / APK de instrumentación | **BLOCKED** por loopback; no se atribuye PASS al task estándar ni se considera ejecutada la instrumentación |
| Android/emulador/Moto/SAF | **NOT_RUN**, ADB no inicia servidor. No hay prueba en dispositivo por compilar |
| B13 físico | **57 celdas NOT_RUN**, matriz y fuentes de audio sin diff frente a HEAD |

[Registro estructurado y SHA-256 de fuentes/APK](COMPROBACIONES_B19.json). La ejecución previa [FINAL_BEFORE_EDGE.txt](FINAL_BEFORE_EDGE.txt) también terminó BUILD SUCCESSFUL con 179/179 JVM, smoke y compilación/lint Android; la final incorpora las últimas pruebas de novedad histórica/abstención, exclusión de intentos futuros y copia anterior sobre retirada.

- Primeros 13 tests B19: PASS, [UNIT_INITIAL.txt](UNIT_INITIAL.txt). Se añadieron posteriormente batching/fallo IO y límites de transferencia.
- Primera regresión: 177 tests JVM y smoke positivo/fallo controlado PASS; lint FAIL por SuspiciousIndentation en la nueva línea de validación SQLite. [REGRESSION.txt](REGRESSION.txt). Se corrigió la sangría, sin baseline ni supresión.
- Workers estándar: BLOCKED, no ejecutan la batería; `Permission denied: getsockopt` en loopback/127.0.0.1. APK de instrumentación bloqueado en compileDebugAndroidTestJavaWithJavac por el mismo worker. [STANDARD_WORKERS.txt](STANDARD_WORKERS.txt). No se pidió ni cambió permiso alguno para eludirlo.
- ADB: salida 1, no inicia servidor (`could not read ok from ADB Server`, `failed to start daemon`). [ADB.txt](ADB.txt). No se infiere presencia/ausencia de Moto.
- Python B09: 28/28 PASS, [B09_TESTS.txt](B09_TESTS.txt). Pilotos B09/B12: salida 2 y quarantined esperadas ([B09](B09_QUARANTINE.json), [B12](B12_QUARANTINE.json)); no se habilitan para estudio.

## Cobertura y límites

Fixtures sintéticos propios: no aprueban contenidos ni revisores reales. Medición opcional con UTC/monotónico, sin señales textuales/acústicas adicionales; historiales anteriores conservan tiempo desconocido. Copias B16 v1 previas y v2 sin B19 se conservan; las nuevas incluyen intervalos/retractaciones, no banco/autoridad B18. Sigue faltando banco A1 real autorizado/revisado.

NOT_RUN: ejecución Android/emulador/Moto/SAF, instalador/Windows limpio, desconexión física, lector de pantalla/accesibilidad completa, eficacia pedagógica, carga grande y concurrencia entre procesos. La resolución Gradle offline y reapertura de fixtures sin servicios de red no son una desconexión física de dispositivo. Compilar APK o fuentes de instrumentación no ejecuta Android.

Las **57 celdas físicas B13 permanecen NOT_RUN**; no se modifican audio, matriz ni evidencias B13, no se cierra B13/R04 ni G7/G8 completos. Sin B20, tutor IA, sync, nota global, nivel asignado ni certificado.

## Comprobación final del alcance

HEAD y rama permanecen iguales a los iniciales. `git diff --check` salida 0. No hay diff en la matriz/evidencias B13 ni en Audio/AudioSession/DesktopAudio/AndroidAudio; sus 19 × 3 celdas siguen NOT_RUN. Los hosts Windows/Android solo añaden callbacks para medir actividad. Las pruebas finales usan todos los cambios Kotlin listados con hash; después solo se consolidó documentación/evidencia.

Para abrir manualmente, desde `prototipo_b07n` con el entorno indicado en el [contrato](../../../documentacion_tecnica/B19_PANEL_PROGRESO.md): `.\gradlew.bat :desktop:run --offline --console=plain` y pulsar **Progreso**. Iniciar medición de estudio es opcional; requiere interacción educativa y se pausa al abrir el panel. El estado vacío es el esperado sin contenido admitido. Se mantiene el límite previo B16 de **1.000 eventos educativos por copia**, sin omisión silenciosa de los intervalos.
