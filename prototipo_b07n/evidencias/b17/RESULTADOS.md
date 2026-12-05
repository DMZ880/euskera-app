# B17 — Resultados observados

05/12/2026, Europe/Madrid. Misma copia y rama `p2/b17-plan-adaptativo`, HEAD/base
`93f0675f8d8e725ac6dc90d33c74409c47fe41b1`. Inicialmente limpio, ancestro verificado
localmente (salida 0). No fetch, cambio de copia, recreación de rama, commit, push,
PR ni merge. [Contrato y límites de producto](../../../documentacion_tecnica/B17_PLAN_ADAPTATIVO.md).

## Resultado por ámbito

| Comprobación | Resultado observado |
|---|---|
| JUnit completo desde fuentes finales | **PASS 142/142**, 16 B17 y 126 de regresión; cero fallos/omisiones. JavaExec/JUnit existente, mismas clases que el discovery estándar. [FINAL.txt](FINAL.txt). |
| Casos B17 | Ayudas/desconocidos, outcomes separados de admisibilidad de metadatos, pendientes neutrales, ≥80 %, ocasiones separadas, repetición/primer intento, transferencia/novedad/contexto, evidencia vieja/futura, identidad/conflictos/orden, grafo ausente/cíclico, varias destrezas, foco y FSRS independiente. |
| Adaptadores B10/B11/B12 | PASS con SQLite/catálogo reales en perfiles de fixture: traza/versiones/fingerprint/identidad/autoridad, ausencia de metadatos sin reclasificar aciertos, producción humana pendiente y continuación. Ninguna aprobación real de contenido. |
| B16 y migraciones/rollback anteriores | PASS en la regresión completa. Además, B17 conserva eventos íntegros, mismo plan/fecha tras doble importación y reapertura; sin catálogo no crea actividad ni aprobación. No DDL nuevo. |
| `Euskera UI Smoke (Windows)` local | **PASS**, task `:desktop:uiSmoke`, ventana real/acciones de accesibilidad y procesos JVM separados. Recomendación cambia a otra unidad tras una respuesta independiente válida; producción dudosa deja continuar y elegir alternativa. |
| Smoke B16 conservado | **PASS** exportar/importar dos veces a perfil vacío/reabrir, progreso, tarjeta, acepción, frase y fecha FSRS exacta. La explicación del plan también se reconstruye. |
| Fallo controlado de UI | **PASS de detección**: salida 1 esperada y aserción exacta `UI_ASSERT[REOPEN_CARD]` al faltar la tarjeta. No se convierte cualquier fallo en éxito. |
| `:desktop:test` estándar | **BLOCKED** al conectar Gradle Test Executor con `127.0.0.1`: `java.net.SocketException: Permission denied: getsockopt`. No se atribuye PASS a ese worker. [STANDARD_ANDROID.txt](STANDARD_ANDROID.txt). |
| Android lint final | **PASS**, 0 errores, 0 NewApi, 5 warnings y 3 hints (dos sugerencias nuevas de estado Compose sin boxing), sin supresiones. [LINT_ANDROID.xml](LINT_ANDROID.xml). |
| Android aplicación | **PASS**, Kotlin compartido y APK `assembleDebug` de fuentes finales. Compilar no es ejecutar. |
| Android Kotlin de instrumentación | **PASS**, `compileDebugAndroidTestKotlin`; no ejecuta tests Android ni añade un runner B17 ficticio. |
| Android APK de instrumentación | **BLOCKED** en `compileDebugAndroidTestJavaWithJavac`, mismo error del worker por loopback. Intento íntegro conservado en STANDARD_ANDROID. |
| Android ejecución/SAF/Moto | **NOT_RUN**. ADB intentado: no inicia/conecta servidor. [ADB.txt](ADB.txt). No se infiere presencia/ausencia de dispositivo. |
| Python B09 | **PASS 28/28**, [PYTHON.txt](PYTHON.txt). |
| Pilotos B09/B12 | **PASS del caso negativo esperado**: ambos `quarantined`, salida 2; [B09](pilot-b09.json), [B12](pilot-b12.json). No están habilitados. |
| Audio físico B13 | **57 celdas NOT_RUN** conservadas en la [matriz original](../b13/MATRIZ_MANUAL.md); regresión digital no equivale a escucha/captura física. |

## Comandos ejecutados

Desde la raíz del repositorio:

```powershell
$env:PYTHONUTF8='1'
python -m unittest discover -s contenido_b09 -v
python contenido_b09\validate_manifest.py contenido_b09\piloto
python contenido_b09\validate_manifest.py contenido_b12\piloto
```

Salidas respectivas: 0, 2, 2. Se comprobó además `status=quarantined` en ambos JSON.
No se ejecutó el script que sobrescribe evidencias históricas B09.

Desde `prototipo_b07n`, comprobación final con caché/JBR/SDK existentes, sin red:

```powershell
# Solo variables del proceso; ruta temporal corta, ya autorizada y existente.
$env:TEMP='C:\Users\USUARIO\AppData\Local\Temp'
$env:TMP=$env:TEMP
$classes = @('AdaptivePlanTests','BackupTests','CardReviewTests','VocabularyTests',
  'ProgressTests','EvaluationTests','ContentTests','CoreTests','AudioSignalTests',
  'AudioSessionTests','DesktopAudioTests','PitchPreservingTempoTests') |
  ForEach-Object { 'eu.euskera.prototype.' + $_ }
.\evidencias\b13\run-checks.ps1 -Tasks @(':desktop:b13RestrictedTests',
  ('--args=' + ($classes -join ' ')), ':desktop:uiSmoke', ':androidApp:assembleDebug',
  ':androidApp:compileDebugAndroidTestKotlin', ':androidApp:lintDebug', '--continue')
```

El lanzador existente fija JBR 21, SDK local y caché Gradle del workspace,
`--offline --console=plain --no-daemon`, evitando el protocolo del Test Executor
solo para la tarea JavaExec. No se cambia el test estándar, el CI, permisos, lockfiles,
dependencias, runtimes ni verificaciones de integridad. `--continue` conserva el
código de fallo si alguna tarea falla y permite observar los ámbitos independientes.

El intento estándar/Android previo a la corrección final de clasificación de metadatos:

```powershell
.\evidencias\b13\run-checks.ps1 -Tasks @(':desktop:test', ':androidApp:assembleDebug',
  ':androidApp:compileDebugAndroidTestKotlin', ':androidApp:assembleDebugAndroidTest',
  ':androidApp:lintDebug', '--continue')
& 'C:\Users\USUARIO\AppData\Local\Android\Sdk\platform-tools\adb.exe' devices -l
```

Gradle salió 1 por los dos workers bloqueados, y ADB salió 1. La ejecución final
JavaExec/UI y recompilación Android usan la corrección definitiva. No se presenta
un resultado histórico de B16 como una ejecución nueva de B17.

## Incidencias conservadas

- [JUNIT_INITIAL.txt](JUNIT_INITIAL.txt): primer intento con 12 tests, dos fallos.
  El caso de separación cerca del límite diario detectó insuficiente separación;
  la regla final exige ≥24 h entre muestras efectivas, además del agrupamiento por
  ocasión. Parte de esa corrección se editó durante la primera compilación, por lo
  que esa ejecución no sirve como validación final de fuentes coherentes. El otro
  fallo fue publicación de catálogo `CATALOG_COMMIT` en un temporal de fixture.
  [JUNIT_B17.txt](JUNIT_B17.txt) recompila después y pasa 12/12.
- [JVM_UI.txt](JVM_UI.txt) y [JVM_UI_FINAL.txt](JVM_UI_FINAL.txt): 140 y 141 tests,
  respectivamente, con un fallo de la prueba anterior `ContentTests.checkpointReplay`
  en `CATALOG_COMMIT`. No fallaron sus aserciones de replay: no llegó a instalar el
  fixture. No se modificó esa prueba ni el mecanismo de publicación para ocultarlo.
- El TEMP heredado del entorno contiene una ruta de sandbox larga. Al usar el
  temporal corto permitido, sin cambiar fuentes ni aserciones, la misma batería
  pasa 141/141 y UI: [JVM_UI_SHORT_TEMP.txt](JVM_UI_SHORT_TEMP.txt). Esto apunta a
  sensibilidad del entorno/ruta temporal, sin afirmar una causa de SO diagnosticada
  definitivamente. No se valida aquí compatibilidad universal con rutas largas.
- Revisión final: separar falta de metadatos de `needs_review` y validar campos de
  evidencia/identidad de traza; se añade un caso y se amplía integración. La ejecución
  definitiva es 142/142 en FINAL.txt, con recompilación/UI/Android de esas fuentes.
- No se silencian warnings de métricas Android por acceso a `.android`. No se
  solicita elevación ni se modifican restricciones globales para evitar loopback/ADB.

## Evidencia UI y límites

[Creación](UI_create.txt), [reapertura](UI_reopen.txt), [restauración](UI_restore.txt),
[reapertura restaurada](UI_restored-reopen.txt), [adaptación](UI_adaptive.txt) y
[fallo esperado](UI_controlled-failure.txt). El selector de archivos de test elige
un ZIP temporal; FilePort, formato, preview, confirmación y transacción son reales.
Las aserciones positivas se leen desde la ventana, no desde SQL ni mediante una
proyección de dominio inyectada. Catálogo/autoridad son hipotéticos y exclusivos de
test; no se empaquetan con la app ni aprueban el piloto.

No se ejecutó Actions hospedado ni se publicó una rama. Tampoco instalación limpia,
interacción física con teclado/ratón, auditoría completa de accesibilidad, desconexión
física, pruebas de volumen/concurrencia, validación lingüística/eficacia o acreditación
de nivel. La independencia es declarada y la novedad es relativa al historial local.
La app conserva el fallback si faltan metadatos/catálogo y no incorpora B18+, IA,
sincronización, cambios de audio ni optimización FSRS.

[Registro estructurado y SHA-256 de las fuentes finales/APK](COMPROBACIONES_B17.json).
