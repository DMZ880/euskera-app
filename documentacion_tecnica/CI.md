# Integración continua

## Configuración vigente · 12/12/2026

El único job obligatorio sigue siendo **Euskera CI** (`checks`). En Windows 2025, con límite de 50 minutos (subido desde 35 el 13/12/2026: con 11 unidades de situaciones cotidianas el recorrido completo ya rondaba los 33 minutos y se cancelaba por tiempo, sin fallos de prueba), prepara Python 3.14.3 y Temurin 21.0.8. Se conservan los eventos de PR, incluso en borradores, el push a main, la ejecución manual y la cancelación de ejecuciones reemplazadas. No se filtran rutas. En el repositorio público la protección de rama de main aún no está configurada (pendiente: exigir ese nombre).

1. El checkout debe coincidir con `GITHUB_SHA` al inicio y al final. No se aceptan directorios previos de resultados. La identidad incluye el intento y distingue el merge de prueba del head y la base de la PR.
2. [El ejecutor Python](../ci/run_python_checks.py) registra B09, el verificador y el kit de unidades. Se validan SHA, suite, run e intento. El piloto exige simultáneamente salida 2 y estado `quarantined`.
3. Una invocación de Gradle comparte la compilación entre `:desktop:test` y los tres recorridos de ventana real en PR hacia main, push a main y ejecución manual. En PR hacia otra base solo se ejecuta la parte lógica. Se conservan el init de B11 y `--rerun-tasks`. Con `--no-build-cache` no se reutilizan resultados de tareas. `--continue` permite intentar tareas independientes tras un fallo y se propaga el código de salida.
4. [El verificador](../ci/verify_test_results.py) exige que el job hospedado incluya todas las suites JVM y Python del [inventario](../ci/required_checks.json), sus mínimos y casos obligatorios. Rechaza ausencias, informes antiguos, errores, fallos y omisiones sin excepción. JUnit se atribuye al checkout mediante compilación limpia, timestamp interno y fecha de archivo, con 5 segundos de tolerancia. El XML no firma el SHA. Cada recorrido UI aplicable exige además su propio `result.txt` con PASS. El fallo de UI bloquea el check obligatorio.
5. Se ejecuta `git diff --exit-code HEAD -- .` incluso tras fallos. Los informes JVM, resúmenes e informes de UI se conservan 14 días. El resumen de Actions enumera las cinco suites JVM más lentas cuando hay resultados satisfactorios.

### Caché y medición

Solo se restauran `~/.gradle/wrapper/dists` y `~/.gradle/caches/modules-2` mediante actions/cache v6.1.0 fijada por SHA. Solo publica un push verde a main con clave nueva. Se incluyen SO, arquitectura, JDK, propiedades, Gradle Kotlin DSL, lockfiles, wrapper y metadatos de verificación en la clave. Para invalidar manualmente la caché hay que incrementar el prefijo gradle-v1. Se mantienen los checksums y el bloqueo de versiones. El daemon puede seguir desactivado.

La primera ejecución sin clave será fría. Para medir el ahorro hospedado, comparar tiempos de jobs completos y aciertos de caché en PR equivalentes tras el primer push verde a main. Verificar que test y los tres JavaExec aplicables ejecutan realmente y que los artefactos llevan el intento correcto. La medición local de compilación y el coste estimado no acreditan un PASS hospedado.

El commit `557d4dd` retiró androidApp y gateway B21. El control de presencia del SDK Android 36 y Build Tools 36.1.0 se conserva. La configuración actual solo incluye desktop y no compila Android ni genera lint ni APK. Los modelos y datos personales siguen fuera del workflow.

Local: `./evidencias/d05/run-checks.ps1 -Block Logic` ejecuta `:desktop:test --rerun-tasks` (antes podía quedar UP-TO-DATE y dar verde sin ejecutar) y pasa por el mismo verificador con el trabajo `logic-local` (solo JVM). `GRADLE_USER_HOME`/`ANDROID_USER_HOME` de los scripts locales se pueden cambiar con `EUSKERA_GRADLE_USER_HOME`/`EUSKERA_ANDROID_USER_HOME`; por defecto siguen en `C:/Users/USUARIO/Documents/Euskera/prototipo_b07n/.tools`, fuera del repositorio.

Pendiente (no cubierto por este cambio): ejecución de instrumentación Android, circuito «Euskera Package Acceptance» automatizado y verificación de escenarios UI con el mismo esquema de resumen.

### Validación local del 12/12/2026

En Windows con JBR y Gradle offline, el verificador aceptó 305 pruebas JVM y 74 Python en 31 suites sin fallos ni omisiones. Piloto en cuarentena con salida 2. Se rechazaron JUnit antiguo, intento Python ajeno, SHA ausente, inventario incompleto e informe UI ausente. El YAML pasó actionlint 1.7.12.

La invocación conjunta compiló una vez cada conjunto Kotlin y terminó con código 1 a los 15 min 41 s. El recorrido uiSmoke falló en B17_NO_EVIDENCE al aparecer el mensaje de error del cálculo del plan. StudyExperienceWindows y personalDataWindows completaron sus recorridos. El control de PASS rechazó la ausencia del informe de uiSmoke. Una repetición independiente de `:desktop:uiSmoke --rerun` pasó en 1 min 26 s, incluido el negativo de tarjeta ausente. La causa del fallo inicial sigue sin determinarse. No se combinan los resultados de ambos intentos ni se reintenta automáticamente en CI. Pendiente de medición hospedada.

## Historial de CI

Los apartados siguientes documentan versiones anteriores. Prevalece la configuración vigente descrita arriba. Cualquier referencia a Android (lint, APK, instrumentación, dispositivos) es solo historia: el proyecto es solo Windows. El plugin `com.android.application` sigue declarado con `apply false` en `prototipo_b07n/build.gradle.kts` porque quitarlo cambia la resolución del classpath de Gradle (pasa a requerir `error_prone_annotations-2.27.0`, que no está en `verification-metadata.xml`); retirarlo exige regenerar y contrastar esos hashes.

## Corrección de espera inicial del recorrido de estudio (07/12/2026)

En el [PR #31, ejecución 47930892460](https://github.com/DMZ880/euskera/actions/runs/47930892460/job/147018692786),
`Euskera CI` pasó y `Euskera UI Smoke (Windows)` falló en
`:desktop:studyExperienceWindows`: `UI_ASSERT[AUTOMATIC_CATALOG]` agotó los
20 segundos con `ComposeWindow(showing=false, displayable=true)`. El fallo
`REOPEN_CARD` anterior en el log es la detección negativa esperada de `uiSmoke`.

La primera lectura del catálogo automático permite ahora hasta 90 segundos,
igual que la espera inicial existente de `WindowsUiSmoke`. Sigue consultando el
control real cada 50 ms y continúa en cuanto aparece; las operaciones posteriores
conservan sus 20 segundos y cada proceso su límite de 150 segundos. No se cambian
las aserciones, el catálogo ni el workflow. Las comprobaciones quedan a cargo del
usuario por petición expresa: no se han ejecutado pruebas, compilaciones ni
reintentos de Actions para este arreglo; su resultado sigue pendiente.

## Corrección B26: rutas temporales Windows (06/12/2026)

El [PR #25, ejecución 47691766129](https://github.com/DMZ880/euskera/actions/runs/47691766129/job/146215666397?pr=25)
ejecutó 243 pruebas JVM con 18 fallos, todos de `EventSyncTests`, al preparar
`UiSmokeFixture` (`IllegalStateException` en los puntos de entrada 49, 75 y 261).
El smoke Windows pasó. Los tres directorios temporales B26 no se resolvían con
`canonicalFile`, a diferencia de los fixtures previos. Una ruta temporal con un
alias Windows 8.3 o componentes `..` no satisface las comprobaciones canónicas del
importador; el fixture falla antes de ejercitar la sincronización.

Se resuelven únicamente esas tres raíces temporales antes de construir perfiles.
Se conservan las comprobaciones de rutas/enlaces del importador y todas las
aserciones B26. Sin cambios en aplicación, workflow, dependencias o permisos.

Reproducción local: un init script en `prototipo_b07n/build/ci-integration-check`
asigna a `java.io.tmpdir` una ruta existente con `temp-parent/../temp`. Con las
fuentes anteriores, JUnit directo reproduce **18/18 fallos** en
`UiSmokeFixture.repository`; con la corrección, **18/18 PASS** usando la misma
ruta, clases y dependencias. La ruta deliberadamente no canónica reproduce la
precondición del fallo sin depender de que el equipo tenga habilitados alias 8.3.
Logs locales en `build/ci-integration-check/before.txt` y `after.txt`.

Regresión final con el worker estándar `:desktop:test`, init B11 y el mismo caso
de ruta no canónica bajo `C:/Users/USUARIO/Documents/Euskera/.ci-b26-temp`:
**243/243 PASS**, 19 suites, cero fallos/errores/omitidos (1 min 31 s).
Log local: `build/ci-integration-check/full-regression-short-temp.txt`.
El intento dentro del sandbox quedó bloqueado por `Permission denied: getsockopt`;
se ejecutó fuera. La primera pasada completa con la ruta diagnóstica más larga
dio 242/243 por un `CATALOG_COMMIT` al renombrar un fixture; no se ha determinado
su causa ni se presenta esa pasada como PASS. No se repitieron Android ni UI:
el cambio solo afecta a preparación de tests JVM. La confirmación hospedada
corresponde a la nueva ejecución del PR.

## Extensión B16 — 05/12/2026

`Euskera CI` incorpora `:androidApp:lintDebug` antes de compilar las APK: conserva minSdk23 y evita reintroducir NewApi en el respaldo API23–25. Sin baseline ni supresión de errores. Discovery estándar incluye `BackupTests` (16 métodos nuevos); el check de UI Windows existente incorpora exportación/restauración/reapertura manteniendo su aserción negativa. No hay fallback de Actions ni cambios de protección de ramas. [Evidencia local y límites](../prototipo_b07n/evidencias/b16/RESULTADOS.md): workers estándar locales pueden quedar BLOCKED por loopback; el lanzador JUnit directo existente prueba las mismas fuentes/clases y se informa aparte. Android/SAF requieren ejecución independiente. No se ha ejecutado CI hospedado desde esta rama.

## Extensión B15 (04/12/2026)

Se mantienen sin cambios el workflow, los nombres **Euskera CI** y **Euskera UI Smoke (Windows)**, sus condiciones y el worker estándar. Discovery incluye `CardReviewTests` y sus recursos oficiales. El smoke conserva todas las aserciones y el fallo controlado de tarjeta ausente; añade recuerdo/revelado/valoración y fecha FSRS exacta tras nueva JVM. Los únicos ajustes Gradle empaquetan el aviso MIT compartido, sin dependencias nuevas. [Ejecución local real, bloqueos y límites](B15_REPASO_FSRS.md). No se ha ejecutado Actions desde esta sesión; JUnit directo local no sustituye el check hospedado.

## Regresión de interfaz Windows (04/12/2026)

El job independiente **`Euskera UI Smoke (Windows)`** ejecuta `:desktop:uiSmoke` sobre la ventana real del prototipo, en los PR hacia `main`, push a `main` y ejecución manual. Conserva el job `Euskera CI`. [Recorrido, aislamiento, fallo controlado, comandos y resultados](UI_SMOKE_WINDOWS.md). Requiere escritorio Windows; un fallo de UI no se sustituye por compilación. No se han modificado reglas de protección ni se ha ejecutado Actions desde esta sesión.

El workflow [ci.yml](../.github/workflows/ci.yml) añade el check **`Euskera CI`**. Complementa las revisiones de Copilot y humana. Se ejecuta al abrir, actualizar, reabrir o pasar a listo un PR, con cualquier nombre de rama y sin filtros de rutas; también con cada push a `main` y mediante ejecución manual. En PR se comprueba el commit de integración que obtiene `actions/checkout` por defecto. Una ejecución más reciente cancela la anterior de la misma referencia.

## Comprobaciones y procedencia

| Paso | Comando o condición | Fuente y alcance |
|---|---|---|
| Contrato B09 | `python -m unittest discover -s contenido_b09 -v` | [TESTING](TESTING.md), [README B09](../contenido_b09/README.md): biblioteca estándar, fixtures hipotéticos de aceptación/rechazo, integridad y permisos/revisión ausentes. |
| Piloto B09 | `python contenido_b09/validate_manifest.py contenido_b09/piloto` | [CONTENT_MANIFEST](CONTENT_MANIFEST.md): se exige simultáneamente salida **2** y JSON `status=quarantined`. Salida 0, 1, otro código o JSON inválido hacen fallar el check. |
| Batería JVM completa | `:desktop:test` con el init script existente | [B11](B11_EVALUACION_DETERMINISTA.md) y [B10](B10_EVENTOS_MIGRACIONES.md): evaluador, eventos, migraciones, respaldo, Unicode, procesos JVM y señal de audio sintética. Compila también las fuentes desktop/compartidas. No aplica filtros de clases ni usa el fallback parcial de 39 tests. |
| Compilación Android | `:androidApp:assembleDebug :androidApp:assembleDebugAndroidTest` | Comandos existentes en [AUDIO_0.1.1](../prototipo_b07n/AUDIO_0.1.1.md): compila aplicación y runner de instrumentación. **No ejecuta** la APK ni sus pruebas en Android. |
| Integridad del checkout | `git diff --exit-code HEAD -- .` | Incluso tras un fallo, detecta modificaciones de archivos versionados durante los checks. No actualiza evidencias para conseguir verde. |

Los pasos son secuenciales: un fallo impide ejecutar los siguientes, salvo la comprobación final del checkout. Los logs identifican el paso y su error; las comprobaciones omitidas no cuentan como superadas. No se toma el recuento histórico de 45 JVM/28 Python como resultado actual: se vuelve a ejecutar la batería completa. Si se añaden tests, discovery los incorpora.

La cuarentena es el **caso negativo esperado**, no aceptación editorial. No se aporta registro de aprobaciones. Si el piloto se aprueba legítimamente en el futuro, habrá que revisar expresamente este caso y su documentación; no se debe aceptar cualquier salida para mantener verde el workflow.

## Entorno y reproducibilidad

- `windows-2025`: `CoreTests` usa `bin/java.exe` y el lockfile desktop contiene artefactos Windows. No se presume que esa batería funcione en Linux.
- Python **3.14.3**, versión ya probada en B09; su mínimo documentado es 3.12. No hay paquetes Python externos ni caché pip.
- JDK **21.0.8**, establecido en [TECH_STACK](TECH_STACK.md) y [decisiones B07.N](../prototipo_b07n/DECISIONES.md). En Actions se usa Temurin, frente al JBR local; esa distribución debe confirmarse en el primer PR. Las fuentes declaran toolchain/compatibilidad Java 21.
- Wrapper versionado **Gradle 9.6.0**, URL y SHA-256 en `prototipo_b07n/gradle/wrapper/gradle-wrapper.properties`; no se usa el Gradle global. Se conservan lockfiles y hashes previos de `gradle/verification-metadata.xml`, sin regenerarlos automáticamente ni desactivar verificación. Cualquier entrada faltante se revisa individualmente, como se documenta más abajo.
- SDK/target **36** y Build Tools **36.1.0**, según `androidApp/build.gradle.kts`. La [imagen oficial Windows 2025](https://github.com/actions/runner-images/blob/main/images/windows/Windows2025-Readme.md) los incluye al consultar el 03/12/2026. El workflow verifica su presencia y falla si faltan; no instala SDK ni acepta licencias. Revisar la imagen/componentes si deja de ofrecerlos.
- `EUSKERA_PACKAGE_JAVA` apunta al JDK del job para evitar la ruta local predeterminada de Compose. No se invocan tareas de empaquetado nativo ni se valida el runtime 25.0.1 utilizado históricamente para distribuir Windows.
- Sin caché de dependencias entre ejecuciones en esta primera versión. El runner limpio resuelve las dependencias fijadas y verifica sus hashes; `--rerun-tasks` fuerza los tests/compilaciones. No se usa `--offline` en Actions porque no existe la caché privada del usuario. Fallos de descarga, resolución o verificación son fallos del check, sin fallback a resultados antiguos.

Solo se utilizan acciones oficiales, fijadas por SHA a [checkout 7.0.0](https://github.com/actions/checkout/releases/tag/v7.0.0), [setup-python 7.0.0](https://github.com/actions/setup-python/releases/tag/v7.0.0) y [setup-java 6.0.0](https://github.com/actions/setup-java/releases/tag/v6.0.0), verificadas el 03/12/2026. Usan Node 24, con runner mínimo 2.327.1 según sus README; se emplean runners hospedados actuales. Las versiones de acciones y la imagen pueden necesitar mantenimiento independiente del stack de la app.

`GITHUB_TOKEN` tiene únicamente `contents: read`; checkout no conserva credenciales. Se usa `pull_request`, sin `pull_request_target`, secretos adicionales, despliegues ni escrituras remotas. No se suben artefactos: los logs usan fixtures del repositorio, nunca bases personales, grabaciones, corpus privados ni registros editoriales privados. El coste/cuota de Actions depende del plan y visibilidad del repositorio; no se contratan servicios.

## Reproducir en Windows

Desde la raíz, con Python 3.14.3, JDK 21.0.8 y el SDK ya disponibles (variables solo del proceso):

```powershell
$env:PYTHONUTF8 = '1'
python -m unittest discover -s contenido_b09 -v
python contenido_b09/validate_manifest.py contenido_b09/piloto
$pilotExit = $LASTEXITCODE
if ($pilotExit -ne 2) { throw "Se esperaba cuarentena con salida 2; salida real: $pilotExit" }
```

El JSON debe tener además `status=quarantined`. La comprobación automática de ambas condiciones está en el paso Python del YAML y puede copiarse a un archivo temporal y ejecutarse con `python`; no basta con buscar la palabra en el log.

```powershell
# JAVA_HOME debe apuntar al JDK 21.0.8 instalado; ANDROID_HOME al SDK instalado.
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$env:EUSKERA_PACKAGE_JAVA = $env:JAVA_HOME
Push-Location prototipo_b07n
try {
    .\gradlew.bat :desktop:test --init-script evidencias/b11/regresion.init.gradle --rerun-tasks --console=plain
    if ($LASTEXITCODE -ne 0) { throw 'Fallaron las pruebas JVM.' }
    .\gradlew.bat :androidApp:assembleDebug :androidApp:assembleDebugAndroidTest --rerun-tasks --console=plain
    if ($LASTEXITCODE -ne 0) { throw 'Fallo de compilación Android.' }
} finally { Pop-Location }
```

Con todas las dependencias previamente disponibles se puede añadir `--offline` para diagnóstico local, como en B11; no es el modo del runner limpio. Si se usa la caché aislada antigua, indicar `GRADLE_USER_HOME` solo en el proceso. El bloqueo local conocido de conexión al daemon no equivale a que los tests pasen.

El init script de B11 dirige las nuevas evidencias a `prototipo_b07n/build/evidencias-b11-regresion`; informes JVM en `desktop/build/test-results/test` y `desktop/build/reports/tests/test`. No se ejecuta `contenido_b09/check_b09.py`, porque reescribe su JSON histórico; discovery cubre su batería sin ese efecto. El diff final no debe incluir evidencias, código de aplicación, lockfiles ni metadatos de verificación alterados.

## Fuera del check y bloqueos conservados

- **Lint Android:** no se ejecuta. Hay un FAIL documentado de `:androidApp:lintDebug` por `NewApi` en exportación API23–25, seguimiento B16/B25. No se silencia con baseline ni se declara resuelto por compilar. Incorporarlo como check obligatorio exige tratar ese defecto en su encargo propio.
- **Dispositivos e instalación:** Moto/emulador, instrumentación ejecutada, micrófono, audibilidad, permisos físicos, desconexión, Windows limpio, empaquetado/distribución, UX, accesibilidad y rendimiento no se validan aquí. [Matriz manual](../prototipo_b07n/evidencias/MATRIZ_MANUAL.md).
- **Contenido:** no se validan competencia del revisor, titularidad/licencias reales, calidad del euskera, variantes, nivel ni eficacia pedagógica. La referencia prueba reglas del contrato, no acredita permisos externos. El piloto sigue en cuarentena.
- **Integración editorial:** faltan importador/ContentRepository y cuerpos B09 ejecutables completos, según B11; no se simulan. Tampoco se validan IA, FSRS, sync ni gates G0–G8 completos.
- **Primer PR:** debe confirmar la ejecución real de las acciones fijadas, descargas desde cero, Temurin, tests JVM completos y ambos APK. La configuración no es por sí sola evidencia de PASS.

Todas las rutas documentales pedidas existen bajo `documentacion_tecnica/`. Los enlaces de AGENTS a `HANDOFF_CODEX.md`, `PEDAGOGY.md` y `TESTING.md` en la raíz están desactualizados: se consultaron sus equivalentes en esa carpeta; el informe está en `INFORME_VIABILIDAD.md` en la raíz. No se modifican esas instrucciones.

## Validación local de esta implementación (03/12/2026)

Base de código `27ec7f0`, sin cambios previos sin commit al comenzar. No se han modificado lógica, pruebas, versiones, lockfiles, manifiesto piloto ni evidencias históricas.

| Comprobación ejecutada | Resultado real |
|---|---|
| Discovery Python B09 | **PASS, 28/28**, Python 3.14.3. |
| Paso Python de cuarentena extraído del YAML, con `PYTHONUTF8=1` como en el job | **PASS del caso negativo**: salida 2 y JSON `quarantined`. Una primera llamada local sin esa variable falló al decodificar la salida; no se atribuye ese fallo al validador editorial. |
| YAML con SnakeYAML Engine ya instalado en Android Studio | Parseo **YAML 1.2 correcto**, claves duplicadas prohibidas; revisados los 9 pasos, triggers, permisos y acciones oficiales fijadas por SHA. No equivale al validador completo de GitHub Actions. |
| `:desktop:test` y, por separado, ambos `assembleDebug`/`assembleDebugAndroidTest`, con `--rerun-tasks --offline --console=plain` y la caché existente | **BLOCKED antes de las tareas**: `Could not connect to the Gradle daemon`. No hay nuevo PASS de batería Gradle completa ni compilación Android. |
| Script existente `.\evidencias\b11\verificar-jvm.ps1`, desde el prototipo | **PASS, 39/39**, recompilando fuentes: 28 B11 + 9 B10 + 2 AudioSignal. Comprobación auxiliar local; no ejecuta CoreTests ni sustituye los comandos del workflow. |
| Diff, formato y enlaces locales nuevos | Sin errores de whitespace/enlaces; código, pruebas y evidencias previas intactos. |

La ejecución hospedada no se ha lanzado desde esta sesión. El primer PR debe confirmar los puntos indicados arriba; la comprobación auxiliar local no se utiliza para aprobar ese check.

## Incidencia B09 en la primera ejecución del PR

El log `Markdown pegado.md` aportado por el usuario registra 28 pruebas con 13 fallos: los cinco artefactos del piloto producen `FILE: tamaño no coincide o excede límite`, de modo que predomina `rejected` sobre la cuarentena esperada. Se reprodujo el mismo resultado extrayendo `contenido_b09` mediante `git archive` del commit `62b2e37`, sin modificar el checkout del usuario.

La causa es una inconsistencia previa del manifiesto: `bytes` y `sha256` describen los JSON con finales CRLF del directorio local, pero los blobs versionados tienen LF, tal como exige `.gitattributes`. Los tamaños declarados/reales versionados son `unit: 132/128`, `exercise: 156/151`, `solution: 118/114`, `variant: 190/183`, `rubric: 230/223`. Esto explica el PASS local anterior y el FAIL de un checkout limpio. No basta con cambiar opciones de Git en Actions: el manifiesto ya discrepa de los bytes almacenados en el repositorio.

Tras autorización explícita del usuario se corrigieron exclusivamente esos cinco pares `bytes`/`sha256` en el manifiesto real para describir los blobs LF existentes. También se ajustaron los saltos de línea de las copias locales de los cinco artefactos a esos mismos blobs, sin diferencias de contenido versionado. Resultado local: **28/28 pruebas**, y el paso de cuarentena del propio YAML verifica **`quarantined`, salida 2**. Una segunda ejecución aislada con los artefactos extraídos de Git y el manifiesto corregido repite **28/28** y **cuarentena/salida 2**. No se modificaron textos, tests, reglas del validador, estados editoriales ni resultados históricos. Se conserva la versión del borrador: la corrección describe los mismos artefactos versionados, sin liberar contenido ni conceder permisos. La confirmación en Actions, Gradle y Android siguen pendientes de ejecución hospedada posterior.

## Incidencia de verificación de dependencias en el runner limpio

Tras corregir B09, la siguiente ejecución llegó a Gradle 9.6.0 y falló configurando `classpath`, antes de ejecutar tests, por dos metadatos sin SHA-256 autorizado. `org.junit:junit-bom:5.11.0-M2` ya tenía registrado su POM, pero faltaba su `.module`; no existía entrada para el POM de `org.jetbrains.kotlinx:kotlinx-coroutines-bom:1.8.0`. No se reemplazó un hash discrepante ni se cambió una versión.

Se calcularon los SHA-256 de los dos archivos presentes en la caché local y se contrastaron directamente con las sumas publicadas por Maven Central vía HTTPS el 03/12/2026:

| Artefacto exacto | SHA-256 y fuente contrastada |
|---|---|
| `org.junit:junit-bom:5.11.0-M2`, `junit-bom-5.11.0-M2.module` | `86477abcf490d6ca059aa9973cb108d22a506f49d1a5569bb32cc6cbf43c2cce` — [checksum publicado](https://repo.maven.apache.org/maven2/org/junit/junit-bom/5.11.0-M2/junit-bom-5.11.0-M2.module.sha256). |
| `org.jetbrains.kotlinx:kotlinx-coroutines-bom:1.8.0`, `kotlinx-coroutines-bom-1.8.0.pom` | `1239e9dbe1397cd5971342956b2511bc3ace7b641842e4372a088dcfa8b9ad55` — [checksum publicado](https://repo.maven.apache.org/maven2/org/jetbrains/kotlinx/kotlinx-coroutines-bom/1.8.0/kotlinx-coroutines-bom-1.8.0.pom.sha256). |

Se añaden únicamente esas dos declaraciones en `prototipo_b07n/gradle/verification-metadata.xml`, con origen de comprobación explícito. Validación local: XML bien formado, dos altas exactas, hashes de ambos archivos coincidentes y todas las entradas/políticas anteriores intactas. `verify-metadata` sigue activado; no se añaden excepciones, comodines, artefactos confiables sin hash ni modos `off`/`lenient`. El workflow no ejecuta `--write-verification-metadata`: una descarga futura diferente debe seguir fallando.

La batería Gradle completa y Android requieren confirmación en la siguiente ejecución hospedada. El bloqueo local de conexión al daemon ya documentado sigue limitando la validación completa en esta sesión; verificar los checksums no constituye un PASS de tests o compilación. Si aparecen otros artefactos sin verificar, revisar sus coordenadas y procedencia por separado antes de añadirlos.

## Protección de main (configuración manual pendiente)

Nombre exacto del check que se debe exigir: **`Euskera CI`** (job `checks`, workflow `Integracion continua`).

1. Subir los cambios y abrir un PR que incluya el workflow; revisar su primera ejecución y resolver cualquier fallo real antes de mergear.
2. En GitHub: **Settings → Branches → Branch protection rules**, editar la regla de `main` o usar **Add classic branch protection rule** con patrón `main`.
3. Activar **Require status checks to pass before merging**, buscar y seleccionar **Euskera CI**. Se recomienda **Require branches to be up to date before merging** para volver a validar la integración con la base actual.
4. Guardar la regla, manteniendo las revisiones humanas/Copilot que correspondan. Si el check aún no aparece en el selector, esperar a que su primera ejecución se registre.

[Guía oficial de protección de ramas](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-protected-branches/managing-a-branch-protection-rule). Este cambio no modifica reglas remotas: el merge no queda bloqueado por este check hasta configurar esa exigencia.
