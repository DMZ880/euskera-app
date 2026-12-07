# B27 — resultados y pendientes

Trabajo iniciado el 06/12/2026 y retomado el **07/12/2026**, Europe/Madrid. **Implementación y regresión JVM terminadas; aceptación B27 abierta. La rama sirve para revisión en borrador, no para un PR de cierre ni para dar G7/G8 por superados.** Falta repetir el smoke Windows después del último ajuste de foco y completar las pruebas manuales indicadas abajo.

## Copia y alcance

Ruta `C:/Users/USUARIO/Documents/Euskera/EUSKERA_PAQUETE_REVISADO_CODEX`, rama `p4/b27-accesibilidad-seguridad`, HEAD conservado en `4504ab72ac9ebed4d04cf4467d9298e89ac62987` (merge B26, ancestro comprobado). El árbol estaba limpio al comenzar B27; esta reanudación conserva los cambios guardados. Sin fetch, cambio/recreación de rama, cambio de copia, commit, push, PR ni merge. Sin B28, nube, IA, rediseño, cambios de firewall/drivers/permisos globales ni habilitación de LAN.

Revisados AGENTS, B27/NF03/NF05, UI_UX, SECURITY_AND_PRIVACY, DATA_MODEL, G7/G8 y contratos/evidencias B13/B16/B21/B25/B26. El desarrollo está autorizado por el encargo expreso. [Mapa real de datos, controles y límites](../../../documentacion_tecnica/B27_ACCESIBILIDAD_PRIVACIDAD.md). [Recuentos, huella de fuentes y APK](COMPROBACIONES_B27.json).

## Prueba de identidad

**PASS 1/1**, ejecutada primero al retomar. La expectativa guardada ya rechazaba la identidad alterada, pero apareció un segundo error del ejemplo: `practice` no existe en la unidad B20 y el repositorio devolvía `VOCAB_STEP_OUTSIDE_UNIT`. Se usa el paso real `read-name` para comprobar ausencia de vocabulario, y se exige además el rechazo exacto del paso ajeno. La prueba conserva el caso positivo de procedencia/guardado y exige `IllegalArgumentException` con **`LESSON_IDENTITY`** al alterar la huella y **`VOCAB_STEP_OUTSIDE_UNIT`** al consultar el paso inexistente. No se debilitó la admisión ni se modificó contenido para aceptar entradas alteradas.

Primer fallo de esta reanudación en [REANUDACION_PRUEBA_IDENTIDAD.txt](REANUDACION_PRUEBA_IDENTIDAD.txt); resultado corregido en [REANUDACION_PRUEBA_IDENTIDAD_CORREGIDA.txt](REANUDACION_PRUEBA_IDENTIDAD_CORREGIDA.txt).

## Regresión automática de escritorio

**PASS 256/256**, 20 suites, cero fallos, errores u omitidos, mediante el runner estándar `:desktop:test`. Incluye los 243 casos previos, **12 de privacidad B27** y el caso de vocabulario/procedencia. Incluye los 16 escenarios B16, B26, migraciones, FSRS, Unicode, audio sintético y núcleo offline. La evidencia definitiva del código actual es [REANUDACION_FOCO_FINAL.txt](REANUDACION_FOCO_FINAL.txt); no se atribuye el resultado al runner alternativo.

Las pruebas B27 usan directorios temporales y canarias generadas en ejecución. Comprueban eliminación de tarjeta o perfil y derivados; conservación de datos no afectados; SQLite/WAL y copias premigración sin la canaria UTF-8/UTF-16LE; reapertura; rechazo de backup antiguo y lotes atrasados; traslado del marcador con B16/restauración doble; rollback antes del commit con triggers e identidad conservados; recuperación de una interrupción simulada después del commit; archivo que impide completar la limpieza; escrituras tardías de repositorios retirados; y mensajes/logs de error sin el valor privado ni sus causas. El escaneo de evidencia y reportes JUnit encontró **0 coincidencias de las canarias privadas**; no se registran sus valores. No es un apagón físico ni una promesa de borrado forense.

## Smoke de Windows

**PASS** al retomar con la prueba corregida y antes de las últimas correcciones de teclado/foco: [REANUDACION_ESCRITORIO_SMOKE.txt](REANUDACION_ESCRITORIO_SMOKE.txt), `BUILD SUCCESSFUL`. Conserva respuesta/corrección, vocabulario, repaso, B16 exportar/importar dos veces, reapertura en otra JVM y el negativo controlado `REOPEN_CARD`. Ese negativo esperado sigue siendo obligatorio.

Durante el recorrido con teclado se observaron dos barreras adicionales: el editor consumía Tab y, después de guardar, el foco regresaba al inicio. Se añadió manejo de Tab/Shift+Tab antes de los editores, sin convertir Tab en contenido, y retorno a Iniciar repaso; abrir/revelar/valorar/aplazar el repaso tiene destinos de foco explícitos. Sin nueva navegación global.

Un smoke posterior al primer ajuste **FAIL** en `B19_MEASURED_ACTIVE` mientras se solapaba con otra ventana de prueba interactiva: [REANUDACION_FINAL_TABULACION.txt](REANUDACION_FINAL_TABULACION.txt). No se convierte en PASS ni se rebaja la aserción. La medición B19 se pausa al perder el primer plano. Se separó la validación posterior de las sesiones interactivas.

**Smoke del código final tras el último ajuste de foco: NOT_RUN.** El usuario necesitaba usar el ordenador y se detuvieron las comprobaciones interactivas. Es la primera comprobación que debe repetirse, sin otra sesión de teclado en paralelo. El PASS anterior no se presenta como PASS de ese último ajuste.

El recorrido B20 por main normal y tres JVMs ya pasó con fuentes de producto: sesiones first/resume/completed en [FINAL_VERIFIED.txt](FINAL_VERIFIED.txt). Aquel comando global falló por la prueba JVM de identidad, no por esos recorridos ni por Android. Se reutiliza esa evidencia acotada; no demuestra el nuevo retorno de foco.

## Teclado observado en Windows

**Evidencia parcial, no aceptación completa con lector.** Con el perfil aislado `build/reports/b27-keyboard/profile`, main normal y catálogo B20 se observaron Tab/Shift+Tab, borde de foco, privacidad → Cancelar inicial → Escape → retorno al origen; texto al 200 % con ajuste de líneas y desplazamiento al control; lectura y avance hasta la primera pregunta. En la reanudación, después de corregir Tab, se pudo escribir y enviar desde teclado, leer la corrección con foco, recorrer sus dos fuentes, seleccionar palabra/acepción y guardar vocabulario sin ratón. Se observó entonces la pérdida de foco al terminar el guardado y se corrigió.

**Último retorno Guardar → Iniciar repaso → Revelar: pendiente de observación interactiva.** La comprobación se cerró antes de ocupar más el ordenador. No se atribuye al teclado la ejecución completa automatizada del smoke ni se afirma haber completado manualmente toda la unidad de 20–30 minutos. Las observaciones proceden de las capturas del control de Windows en este chat; no se fabrican capturas locales o una escucha que no se hizo.

## Lector de pantalla en Windows

**BLOCKED / pendiente.** Narrador estaba instalado y se intentó observarlo el 06/12; el controlador informó de un nivel de integridad superior al suyo. No se cambiaron permisos para sortearlo ni se verificó la salida hablada. La accesibilidad Java utilizada por el smoke y los atributos de Compose no equivalen a una prueba manual con Narrador/NVDA. Debe comprobarse lectura de pregunta, corrección, estados y diálogos con un lector real antes de cerrar NF05/G8.

## Android: compilación y lint

**PASS** con las fuentes finales: `assembleDebug`, `assembleDebugAndroidTest` y `lintDebug`, APK de aplicación y de instrumentación; **0 errores, 5 advertencias y 4 hints**, sin NewApi. [REANUDACION_FOCO_FINAL.txt](REANUDACION_FOCO_FINAL.txt). Se corrigieron los usos de `File.toPath`/`Files.isSymbolicLink` detectados en el primer lint: se comprueban archivo y padre canónicos con API compatible, sin subir `minSdk=23` ni añadir supresiones. Los fallos iniciales se conservan en `FINAL_OUTSIDE_SANDBOX.txt`.

Para aislar datos se compiló con `-Pb27TestProfile`: paquetes verificados por aapt `eu.euskera.prototype.b27test` y `eu.euskera.prototype.b27test.test`. Comparten fuentes de producto; el sufijo evita sustituir la instalación habitual. No se entrega este APK como actualización de la app habitual. Huellas/tamaños en el JSON. La compilación normal y lint del 06/12 también pasaron en `FINAL_VERIFIED.txt`, pero preceden a las dos últimas correcciones de foco/Tab.

## Emulador, TalkBack y Moto

- **Emulador:** arrancó `Medium_Phone`, API 36, en modo `-read-only -no-snapshot -no-audio`, 2560 MiB solo para esa sesión; se observó `sys.boot_completed=1`. **Ejecución B27, semántica y escala de la UI en el emulador: NOT_RUN.** No se instaló sobre el perfil habitual. Al terminar la sesión ya no se pudo conectar al puerto del emulador; no se atribuye una causa ni se convierte ese estado en una prueba de la app.
- **Instrumentación Android B27:** el runner `mode=b27` con tres escenarios sintéticos está compilado, **0 ejecutados**. B16 instrumentado no se repitió en esta reanudación. Los PASS históricos B25 siguen en su evidencia propia, no se trasladan a B27.
- **TalkBack manual:** **NOT_RUN**, separado de inspección de semántica, compilación y pruebas de almacenamiento.
- **Moto real:** **NOT_RUN**. G8 y las **57 celdas físicas B13** permanecen abiertas, sin escucha, micro, permisos o estabilidad física nuevos.

## Datos y red

Borrado explícito distingue ocultar/pausar de eliminar del perfil con derivados y retirar copias automáticas internas. El commit y la limpieza posterior tienen recuperación; un fallo no se anuncia como borrado completo. Se conservan solo marcas compatibles para impedir reintroducir datos conocidos. Los ZIP/SQLite manuales previos, copias de SO, papelera, RAM/portapapeles y almacén DPAPI B21 están fuera de ese control, explicado en la UI. Al retirar diarios B26 con texto se revocan pares/cursores locales y se renueva el origen; los datos de producto no afectados se conservan.

Sin telemetría ni guardado permanente de voces; no se abrió el micrófono real. No se inició el gateway, se observaron **0 listeners en 8765**, `LanSync.enabled=false` y no se cambió bind/firewall/permisos. Las pruebas usan únicamente perfiles sintéticos.

## Reproducir

Desde `prototipo_b07n`, con el wrapper offline existente. Ejecutar secuencialmente:

```powershell
# Primera prueba y rechazos exactos:
./evidencias/b13/run-checks.ps1 -Tasks @(':desktop:test','--tests','eu.euskera.prototype.PersonalPracticeTests.b27ReadingWordHasTheSamePinnedSourceOnWindowsAndAndroid')
# Regresión completa; el smoke necesita escritorio disponible y primer plano:
./evidencias/b13/run-checks.ps1 -Tasks @(':desktop:test',':desktop:uiSmoke')
# Compilación aislada, sin instalar sobre datos habituales:
./evidencias/b13/run-checks.ps1 -Tasks @(':androidApp:assembleDebug',':androidApp:assembleDebugAndroidTest',':androidApp:lintDebug','-Pb27TestProfile')
# Recorrido observado, únicamente cuando el ordenador esté disponible:
./evidencias/b13/run-checks.ps1 -Tasks @(':desktop:b27KeyboardWindows','--init-script','evidencias/b27/checks.init.gradle')
```

El último comando abre el perfil de prueba B27; no usar la app habitual para comprobar borrado. El smoke no debe solaparse con esa ventana, otros recorridos interactivos o acciones que le retiren el primer plano. Los workers y ventanas se ejecutaron fuera del sandbox cuando fue necesario, sin alterar configuración global.

## Recorrido de dos minutos en un perfil de prueba

Con el lanzador anterior y sin lector todavía aprobado: Tab hasta Practicar recomendación → Enter; avanzar los pasos introductorios si el perfil está vacío. En la primera pregunta, escribir la respuesta del material, Tab → Enviar → Enter; comprobar foco visible en explicación y fuentes. Tab hasta la palabra/acepción, elegir con Enter, atravesar la frase con Tab y guardar. **Comprobar específicamente** que el foco llega a Iniciar repaso y que Enter abre la tarjeta; revelar y leer antes de valorar. Este último tramo es el pendiente, no un resultado ya observado.

Cerrar/reabrir el perfil de prueba; abrir Privacidad y datos con teclado, leer el alcance y las copias externas, entrar en confirmación, comprobar Cancelar y el reconocimiento del alcance antes de borrar. Reabrir de nuevo: no deben volver respuestas/tarjetas/medios; una copia anterior conocida debe rechazarse sin resurrección. Nunca ejecutar ese borrado en el perfil habitual. Las pruebas automáticas cubren la reapertura/backup; la aceptación de este recorrido completo con teclado/lector sigue abierta.

## Siguiente paso y preparación de PR

**B27 no está cerrado.** Primera tarea: smoke del código final y recorrido Guardar → Repaso con ordenador disponible. Después: Narrador/NVDA, semántica/escala Android y TalkBack, Moto y matriz física B13, además de los pendientes G7/G8 heredados. No iniciar B28.

La rama está preparada **solo para revisión en borrador**, con este límite declarado. No se considera lista para un PR de cierre/aceptación hasta validar el último foco. No se ha creado ningún PR, commit, push ni merge.
