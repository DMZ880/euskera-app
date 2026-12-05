# Regresión de interfaz Windows

## Extensión B16 — 05/12/2026

Se conserva el recorrido B12/B14/B15 y la detección negativa `UI_ASSERT[REOPEN_CARD]`. Se añade exportación de producto desde el botón existente, importación/confirmación dos veces en un directorio de perfil inicialmente ausente, y otra JVM que verifica desde accesibilidad el mismo siguiente paso, tarjeta/acepción/frase y texto exacto de fecha UTC B15. La autoridad del fixture se instala por separado; el ZIP no otorga permisos. Solo la selección de archivo se inyecta con una ruta temporal determinista; se ejecutan FilePort, IO, vista previa/preflight, confirmación y transacción de producto. No se prueba el diálogo nativo del SO ni SAF. Logs `restore.log` y `restored-reopen.log` junto a los anteriores; [evidencia B16](../prototipo_b07n/evidencias/b16/RESULTADOS.md). Esta extensión prevalece sobre las exclusiones históricas de exportación/repaso.

## Extensión B15 vigente (04/12/2026)

El mismo task/check incorpora ahora la tarjeta creada por el recorrido existente a una sesión limitada a una tarjeta: comprueba pregunta sin valoraciones disponibles, revela, valora Bien y exige una fecha futura mostrada. Captura ese texto desde accesibilidad y lo compara exactamente al reabrir en otra JVM, junto con cero pendientes. Conserva todas las aserciones previas y el mismo verificador negativo que debe fallar en `UI_ASSERT[REOPEN_CARD]`. No se introduce ruta alternativa de producto ni lectura SQLite en el recorrido positivo. [Resultados y logs B15](../prototipo_b07n/evidencias/b15/RESULTADOS.md). Esta ampliación prevalece sobre la exclusión histórica de repaso de la entrega inicial de este documento. Mantiene sus límites de teclado/lector completo, apariencia, Android, red física y pedagogía; los pilotos siguen en cuarentena.

## Base y alcance

Rama `ci/check-interfaz-windows`, creada con árbol limpio directamente desde `origin/main`, SHA **`01943755592857593dc49abb2070acf965bdfe66`** (merge B14). Base exacta autorizada por el usuario tras fallar el acceso de red; no se repitió fetch ni se afirma una consulta remota nueva. Se consultaron AGENTS, CI, TESTING, UI_UX, B12, B14 y el workflow existente.

La copia `EUSKERA_DEMO_PRESENTACIONES`, rama `demo/presentaciones-windows`, tiene cambios propios sin integrar. Su recorrido documentado sirve de referencia: ejercicio, corrección, tarjeta y reapertura. No se copiaron sus fuentes ni se prueba su pantalla. Este check abre **la ventana real del prototipo** mediante el mismo `runDesktop` que llama el entry point normal, con `PrototypeApp`, `LessonPanel`, evaluador, importador y SQLite actuales. No hay rediseño.

## Ejecutar en Windows

Con JDK **21.0.8**, SDK y dependencias del repositorio disponibles, desde `prototipo_b07n`:

```powershell
$env:EUSKERA_PACKAGE_JAVA = $env:JAVA_HOME
.\gradlew.bat :desktop:uiSmoke --rerun-tasks --console=plain
if ($LASTEXITCODE -ne 0) { throw 'Falló la regresión de interfaz Windows.' }
```

Se puede añadir `--offline` si todas las dependencias ya están en caché. No requiere dependencias nuevas, paquetes globales, Python, un controlador externo de ratón ni permisos de micrófono. Requiere una sesión gráfica Windows: abre y cierra ventanas reales, no usa modo headless. No conviene interactuar con esas ventanas durante la prueba. No prueba el instalador ni el empaquetado nativo.

## Comportamientos protegidos

| Etapa | Acciones y aserciones desde la interfaz real |
|---|---|
| Abrir | Actualizar catálogo, abrir la lección de prueba y continuar por situación/input hasta práctica. |
| Corregir | Introducir una respuesta distinta de la solución y comprobar feedback de rechazo; enviar `kaixo` y comprobar el feedback de coincidencia. |
| Tarjeta | Seleccionar la palabra, elegir acepción, introducir una frase Unicode propia, guardar y comprobar que la tarjeta aparece. |
| Progreso | Continuar después del intento; comprobar que se muestra el siguiente paso. |
| Cerrar/reabrir | Enviar el cierre normal de la ventana y esperar la salida del proceso. Otro proceso JVM abre exactamente el mismo perfil; desde la interfaz se abre la lección y se comprueba que sigue en el siguiente paso. |
| Datos de tarjeta | Comprobar la forma, revelar la acepción y abrir la edición para verificar la frase guardada tras reabrir. |
| Fallo controlado | Tras el recorrido positivo, borrar solo las tarjetas del perfil temporal y ejecutar **el mismo verificador de reapertura** en un tercer proceso. Debe fallar específicamente con `UI_ASSERT[REOPEN_CARD]`; otro fallo no sirve para aprobar esta comprobación. |

Los pasos positivos no leen SQLite ni llaman a los repositorios para responder, guardar o comprobar resultados. La única escritura SQL directa del arnés es la **inyección negativa explícita** posterior al recorrido positivo; no forma parte del recorrido del alumno. No hay una rotura introducida en código de producto.

Las acciones usan `AccessibleAction.CLICK` y `AccessibleEditableText`, y leen el texto renderizado de `AccessibleText`. Los selectores son las propiedades `contentDescription` explícitas de los controles; deben conservar su significado al rediseñar. Los textos de estado conservan su contenido en la descripción accesible; se localizan por un prefijo estable. No dependen de coordenadas, posición, tamaño, color, capturas ni orden del árbol. Un temporizador consulta la disponibilidad/estado de accesibilidad cada 50 ms, con plazo máximo de 20 s por operación: no se duerme un tiempo fijo suponiendo que la pantalla esté lista. Una acción se ejecuta una sola vez cuando el control está habilitado. Un proceso que no termina en 150 s falla y se finaliza.

Los mensajes `UI_ASSERT[ACCEPTED_FEEDBACK]`, `UI_ASSERT[REOPEN_PROGRESS]`, `UI_ASSERT[REOPEN_CARD]`, etc., identifican el comportamiento roto. Los logs completos de las tres sesiones quedan en `desktop/build/reports/ui-smoke/`; `result.txt` solo se escribe tras superar recorrido y detección negativa. Los informes anteriores de ese directorio se eliminan al empezar para evitar un PASS obsoleto.

## Aislamiento y admisión

`UiSmokeFixture` genera desde cero un paquete mínimo `test.ui.smoke` en un directorio temporal nuevo. No lee ni cambia `contenido_b09/piloto`, `contenido_b12/piloto`, libros, audios o el catálogo del usuario. Pasa por el `DirectoryContentRepository` y su esquema, hashes, cuerpos, revisión de definición y autoridad externa existentes. Sin autoridad el fixture debe quedar en cuarentena; con el snapshot hipotético de test puede admitirse. Es el mecanismo de pruebas de B12, no una aprobación editorial real ni validación de euskera/nivel. Se incluyen las cinco fases exigidas por el contrato, aunque el smoke solo llega al inicio de producción.

El fixture y su autoridad están únicamente en fuentes de test; no se incluyen en la aplicación empaquetada. El anfitrión normal sigue usando autoridad vacía por defecto. El arnés inyecta una ruta explícita nueva, sin consultar el perfil por defecto, `EUSKERA_DATA_HOME` ni `euskera.data`. Catálogo, SQLite y carpeta de runtime están dentro del temporal. El DLL Skiko y su ICU se extraen sin modificar del JAR ya fijado/verificado, juntos en ese temporal, evitando rutas largas del loader y escrituras en el home del usuario. No se cambian JDK, drivers o preferencias globales. La eliminación valida ruta canónica, padre temporal y prefijo antes de borrar recursivamente.

## CI y límites

Nombre exacto del nuevo check: **`Euskera UI Smoke (Windows)`**. Job `ui-smoke-windows`, workflow `Integracion continua`, runner `windows-2025`. Se ejecuta en los PR hacia `main`, push a `main` y ejecución manual. Reutiliza checkout y setup-java oficiales fijados por los mismos SHA, JDK 21.0.8, wrapper Gradle 9.6.0, lockfiles y verificación del job existente. Conserva **`Euskera CI`** y no modifica protecciones de ramas. No hay fallback a compilación: ausencia de escritorio, error nativo o incapacidad para accionar un control produce FAIL.

No comprueba apariencia, ratón/teclado físico, navegación por foco, lector de pantalla completo, ventanas de permiso, audio físico, Android, instalador, red realmente desconectada, catálogo publicado ni calidad pedagógica. La automatización por acciones de accesibilidad protege conexiones entre controles, dominio y persistencia; no certifica que todo control sea alcanzable con cada dispositivo de entrada. Las tareas abiertas, el resto de tipos de ejercicio, finalización completa de la lección y B15/repaso quedan fuera de este smoke corto. El piloto A1 permanece en cuarentena.

La primera ejecución hospedada debe confirmar que `windows-2025` permite abrir la ventana y recorrer su árbol de accesibilidad con Temurin. Un job configurado no constituye evidencia de ejecución en Actions. Tras subir y comprobar su primera ejecución, el usuario podrá seleccionar el nombre exacto de arriba como obligatorio; esta tarea no hace push, PR ni merge.

## Validación de esta entrega

Windows local, JBR **21.0.8**, caché existente, sin descargas de dependencias ni cambios de lockfiles. Resultados del 04/12/2026:

| Comprobación | Resultado observado |
|---|---|
| Ventana real, respuesta rechazada/aceptada, tarjeta, siguiente paso, cierre normal y reapertura en otra JVM | **PASS**; aserciones de UI, incluidas forma, acepción y frase Unicode después de reabrir. |
| Eliminación controlada de tarjeta temporal y mismo verificador | **PASS de detección**: la sesión negativa sale con 1 y falla en `UI_ASSERT[REOPEN_CARD]`. El arnés exige esa línea de excepción exacta; un mensaje de PASS anterior o un fallo posterior diferente no valen. |
| Regresión JVM completa mediante JUnit directo existente | **PASS, 104/104**, incluidas las cuatro B14. Usa las mismas clases compiladas por Gradle; no se presenta como PASS del worker estándar. |
| Script directo B14, recompilando fuentes actuales | **PASS, 70/70**, dominio/importador/persistencia y regresión incluida por ese script. |
| `:desktop:test --rerun-tasks` | **BLOCKED** en el worker por `Could not connect to server ... /127.0.0.1`, `Permission denied: getsockopt`. Compiló fuentes y tests antes de ese bloqueo; cero PASS atribuidos a este task. |
| Python B09 y pilotos | **PASS, 28/28**; B09 y B12 verificados con JSON `status=quarantined` y salida 2. |
| YAML | **PASS de parseo YAML 1.2**, con claves duplicadas prohibidas; comparación semántica confirma triggers, permisos, concurrencia y job `checks` idénticos a la base. No sustituye el validador hospedado de Actions. |
| APK Android principal | **PASS**, `:androidApp:assembleDebug`, con los cambios compartidos de accesibilidad. No implica ejecución Android. |
| APK de instrumentación | **BLOCKED** en `compileDebugAndroidTestJavaWithJavac`: worker localhost, `Permission denied: getsockopt`. Kotlin de instrumentación compilado; no se generó un APK nuevo de pruebas ni se ejecutó Android/Moto. |
| GitHub Actions / Temurin / runner Windows hospedado | **NOT_RUN**, pendiente de su primera ejecución tras publicar la rama por decisión posterior del usuario. |

Comandos locales realmente utilizados desde `prototipo_b07n` (el wrapper B13 fija las rutas de JBR/SDK y el caché local, ejecuta Gradle en el proceso lanzador y permite trabajar sin conexión al daemon):

```powershell
.\evidencias\b13\run-checks.ps1 -Tasks ':desktop:uiSmoke'
.\evidencias\b13\run-checks.ps1 -Tasks @(':desktop:test', '--rerun-tasks')
$classes = @('CoreTests','AudioSignalTests','ProgressTests','EvaluationTests',
    'ContentTests','AudioSessionTests','DesktopAudioTests','PitchPreservingTempoTests',
    'VocabularyTests') | ForEach-Object { 'eu.euskera.prototype.' + $_ }
.\evidencias\b13\run-checks.ps1 -Tasks @(':desktop:b13RestrictedTests',
    ('--args=' + ($classes -join ' ')))
.\evidencias\b14\verificar-jvm.ps1
.\evidencias\b13\run-checks.ps1 -Tasks @(':desktop:uiSmoke',
    ':androidApp:assembleDebug', ':androidApp:assembleDebugAndroidTest')
```

El lanzador JUnit directo no sustituye el test visual: el recorrido se ejecuta por separado mediante `:desktop:uiSmoke`. Tampoco sustituye la primera ejecución del job estándar en Actions. Las evidencias históricas no se reescriben.

Incidencias resueltas del arnés: escritura inicial de Skiko fuera del espacio permitido, y búsqueda fallida de ICU al cargar desde una ruta temporal larga; se usan recursos nativos intactos juntos en el temporal. También se evita inicializar el adaptador de texto accesible mientras un campo esté deshabilitado: esta versión de Compose lo conserva de forma perezosa y podía dejarlo como solo lectura. Se corrigió el arnés; no se simula la edición ni se alteran las reglas de respuesta. Una invocación auxiliar de Python sin `PYTHONUTF8=1` falló al decodificar stdout; la comprobación de ambos pilotos se repitió correctamente con esa variable, como hace CI.

## Ampliación B17 — 05/12/2026

El mismo task/check incorpora sesión `adaptive` con dos unidades hipotéticas: una respuesta independiente válida cambia la actividad propuesta, una producción pendiente permite continuar y se abre la alternativa por el botón real. Se comprueba también motivo reconstruido tras B16. Se conservan las aserciones positivas y el fallo controlado original de tarjeta ausente, sin SQL como verificación positiva. [Evidencia B17](../prototipo_b07n/evidencias/b17/RESULTADOS.md).

## Ampliación B19 — 05/12/2026

Se conserva el smoke anterior y su fallo controlado exacto UI_ASSERT[REOPEN_CARD]. Añade proceso `progress-empty` con perfil vacío y acceso a práctica desde el panel, y comprobaciones en create/reopen/restore/restored-reopen sobre intentos/tiempo medido conservado, primer repaso sin falsa retención y resumen reservado por destreza en sesiones B18. Aserciones positivas exclusivamente desde ventana/accesibilidad; no SQL ni métricas inyectadas. [Evidencia B19](../prototipo_b07n/evidencias/b19/RESULTADOS.md).
