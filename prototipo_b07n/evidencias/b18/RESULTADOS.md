# B18 — resultados reproducibles

05/12/2026, Europe/Madrid. Ruta/rama/base verificadas localmente; árbol inicialmente limpio. Sin fetch ni cambio de copia. HEAD inicial/final `1cc2882efdae32fcf80b344ea2c0753bbed223e1`, rama `p2/b18-banco-a1-evaluaciones-reservadas`. Sin commit, push, PR ni merge.

**Aceptación técnica parcial por plataforma. Banco A1 real/revisión editorial y pedagógica BLOQUEADOS.** El producto normal tiene autoridad vacía y muestra «No hay evaluaciones disponibles». Las ejecuciones positivas usan exclusivamente contenido sintético mecánico, no preguntas de euskera ni aprobaciones reales.

| Comprobación | Resultado observado |
|---|---|
| JVM Windows, fuentes finales | **PASS 164/164**: 142 regresiones + 22 B18, mismas clases JUnit mediante JavaExec existente; [FINAL.txt](FINAL.txt) |
| UI real Windows | **PASS**: ocho sesiones positivas en JVMs separadas y fallo negativo esperado de tarjeta ausente; se conservan todas las aserciones anteriores |
| B18 UI | Acceso separado, tres tareas sintéticas contestadas mediante controles reales, lectura con dos muestras, escritura pendiente incluso coincidente, tres destrezas sin evidencia, nueva JVM offline y ausencia de banco sin bloquear práctica |
| B16/B17 | PASS: ZIP personal mínimo sin preguntas/claves/medios reservados, doble restore sin duplicados, reapertura, historial de exposición, cero admisibilidad sin banco/autoridad y B17 sin inferencia de nivel ni cambio de práctica por pendientes |
| Python B09 | **PASS 28/28**; [salida](B09_TESTS.txt) |
| Pilotos B09/B12 | **PASS negativo**: ambos `quarantined`, salida 2 esperada; [B09](B09_QUARANTINE.json), [B12](B12_QUARANTINE.json) |
| APK principal Android | **PASS**, `:androidApp:assembleDebug` en las fuentes finales |
| Kotlin de instrumentación Android | **PASS/UP-TO-DATE** en la comprobación final; compila las pruebas existentes, no acredita ejecución B18 en dispositivo |
| Lint Android | **PASS**, 0 errores; 5 warnings y 3 hints. Sin NewApi; advertencia de métricas por `.android` no escribible conservada |
| Worker estándar desktop:test | **BLOCKED** por conexión a 127.0.0.1: `Permission denied: getsockopt`; no se presenta como PASS. Intento anterior a la última corrección de objetivos, sin ejecución de tests; [log](STANDARD_WORKERS.txt) |
| APK de instrumentación | **BLOCKED** en `compileDebugAndroidTestJavaWithJavac`: worker no conecta a localhost; [log](STANDARD_WORKERS.txt) |
| Ejecución Android/emulador/Moto | **NOT_RUN/BLOCKED**: ADB no inicia servidor; [salida](ADB.txt). No hubo pruebas de UI, SAF, micrófono o evaluación B18 ejecutadas en Android |
| B13 físico/R04 | **57 escenarios NOT_RUN**, sin cambios de audio ni cierre de B13/R04 |
| Banco A1 publicable | **BLOCKED**: sin artefactos autorizados y revisión competente por destreza. B18 no queda aceptado en su totalidad |

## Comandos ejecutados

Desde `prototipo_b07n`, comprobación final con JBR 21, SDK/cache locales existentes y sin descargas:

```powershell
.\evidencias\b18\run-checks.ps1 *> evidencias/b18/FINAL.txt
```

Salida **0**. El script fija TEMP/TMP corto permitido para evitar la sensibilidad histórica de la publicación de catálogos a rutas temporales largas. Reutiliza `evidencias/b13/run-checks.ps1` y su init script; no cambia dependencias, permisos, CI, test runner ni pruebas anteriores. Ejecuta las 13 clases JUnit, `:desktop:uiSmoke`, `:androidApp:assembleDebug`, `:androidApp:compileDebugAndroidTestKotlin`, `:androidApp:lintDebug`, `--continue`, con `--offline --no-daemon --console=plain` del lanzador existente.

Intento estándar separado, salida **1** por ambos workers bloqueados:

```powershell
$env:TEMP='C:\Users\USUARIO\AppData\Local\Temp'
$env:TMP=$env:TEMP
.\evidencias\b13\run-checks.ps1 -Tasks @(':desktop:test', ':androidApp:assembleDebugAndroidTest', '--continue')
```

Desde la raíz, sin sobrescribir evidencia histórica B09:

```powershell
$env:PYTHONUTF8='1'
python -m unittest discover -s contenido_b09 -v
python contenido_b09/validate_manifest.py contenido_b09/piloto
python contenido_b09/validate_manifest.py contenido_b12/piloto
& 'C:\Users\USUARIO\AppData\Local\Android\Sdk\platform-tools\adb.exe' devices -l
```

Salidas **0, 2, 2, 1**. Manifiestos versionados encontrados: únicamente los dos pilotos de práctica, ambos draft/proposed. No se halló paquete reservado/registro de autoridad real; no se generan aprobaciones.

## Evidencia UI

[Creación](UI_create.txt), [reapertura](UI_reopen.txt), [restauración](UI_restore.txt), [reapertura restaurada](UI_restored-reopen.txt), [adaptación](UI_adaptive.txt), [evaluación reservada](UI_assessment.txt), [reapertura de evaluación](UI_assessment-reopen.txt), [ausencia de banco](UI_assessment-empty.txt), [fallo esperado](UI_controlled-failure.txt).

Son ventanas Compose reales del lanzador de producto con acciones/lecturas de accesibilidad Java. Las aserciones positivas se basan en la ventana, no en SQL ni en un resultado inyectado. Solo el selector nativo B16 recibe una ruta determinista temporal; codecs, preview, confirmación y transacción son reales. Catálogos/autoridad sintéticos exclusivos de test no se incluyen en el empaquetado. Sin screenshots de preguntas/claves ni logs de respuestas reservadas. La búsqueda de sentinelas reservados en logs/JSON encontró **0 coincidencias**; además las pruebas comprueban todas las entradas del ZIP e inyección de campos prohibidos incluso con digests actualizados.

## Incidencias y revisión final

- Primera ejecución exploratoria: 14 métodos B18, 1 fallo en el helper de un test negativo: intentaba parsear la mezcla inválida para construir su autoridad antes de entregarla al importador. Se permite renovar hashes/revisiones del fixture sin parsear ese cuerpo inválido. No se cambió la validación del producto para aceptarlo. El resultado actual verifica rechazo completo.
- [INITIAL_CHECKS.txt](INITIAL_CHECKS.txt): 14/14 B18 PASS; el primer smoke B18 falló porque el test esperaba el contador sin la etiqueta visible «Lectura:». La ventana mostraba ya los valores correctos. Se corrigió el selector/valor esperado del test conservando la UI y las aserciones anteriores.
- [REGRESSION.txt](REGRESSION.txt): 162 métodos, una expectativa incorrecta entre versiones (3 pendientes esperados frente a 4 reales: producción pendiente antigua más los 3 ítems ya conocidos). Se corrigió el test para preservar también el pendiente antiguo. UI completa, Android APK y lint pasaron en ese intento; no se presenta la ejecución completa como PASS.
- [BEFORE_OBJECTIVES.txt](BEFORE_OBJECTIVES.txt): 163/163 y UI/Android PASS. La revisión posterior detectó que varios objetivos de la misma destreza debían deduplicarse antes de seleccionar la destreza; se corrigió y añadió el método 22. También se fija una composición explícita versionada para los IDs opacos de oferta. **FINAL.txt** es la ejecución definitiva de las fuentes actuales: 164/164, UI, APK y lint PASS.

No se silencian warnings ni se solicita elevación. No se acreditan Actions hospedado, instalación limpia, accesibilidad completa/lector externo, interacción física manual, desconexión física, cortes eléctricos, volumen/concurrencia multiproceso, lingüística ni eficacia.

## Qué puede probarse y qué falta

Se puede reproducir admisión/aislamiento, mezcla/integridad/revisión inválidas, colisiones en ambas direcciones y entre versiones, renombrados, primera exposición/abandono/repetición, cobertura desigual, ayuda/antigüedad/futuro, pendiente abierto, resultado local/reapertura, ZIP mínimo y ausencia de banco sin bloquear B17. SQLite sigue en 3 y ZIP en 2; no hay DDL nuevo. Las migraciones/rollback B10/B14 y las regresiones B12/B16/B17 siguen pasando.

Para publicar faltan derechos/autorización por artefacto y alcance, revisores competentes/dictámenes reales por destreza, mapeo A1 a descriptores, soluciones/variantes/rúbricas, auditoría humana de similitud y suficientes tareas nuevas. El perfil actual admite lectura cerrada y escritura abierta pendiente; no hay formato de evaluación auditiva/oral ni dictamen humano posterior. Las producciones reservadas no se conservan para revisión: resultado mínimo deliberado para impedir que el backup exponga el banco. Ampliar esa capacidad exige un flujo separado y explícito de captura/consentimiento/revisión.

[Contrato completo y límites](../../../documentacion_tecnica/B18_EVALUACIONES_RESERVADAS.md). Sin B19/B20, IA, sincronización, certificado ni cambios de audio.
