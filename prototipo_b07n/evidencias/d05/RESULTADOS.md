# D04/D05 · Nombre y residencia · 08/12/2026

## Resultado y base

Se recuperó la conversación **Auditar y finalizar la aplicación**, incluido el informe guardado en `documentacion_tecnica/INFORME_PLAN_DESARROLLO_2026-12-07.md`. Se ejecuta su §7.2: baseline, secuencia y siguiente unidad original útil. Base local `a900ec50eaefa6f5e977d66700490f679a025b18`, rama `fix/experiencia-estudio-windows`, árbol inicialmente limpio. Se conserva el arreglo posterior del arranque Windows; no se repite la auditoría de las 29 ramas. Cambios en árbol de trabajo, sin commit/push en este incremento.

**Nombre y residencia**: nueve pasos, siete actividades, tres expresiones de vocabulario, explicaciones/fuentes por respuesta, variantes expresas, producción libre pendiente y ficha de otra pareja con datos nuevos. Paquete personal `euskera.personal.datos@1.0.0`, A1 propuesto, sin revisión profesional. [Ficha y uso](../../../contenido_personal_d05/README.md), [mapa de cinco destrezas](../../../contenido_personal_d05/SECUENCIA.md), [procedencia](../../../contenido_personal_d05/ORIGEN_PERSONAL.md).

Se mantiene Kotlin/Compose, SQLite4, ZIP2, FSRS, perfiles e identificadores anteriores. No se modifican los bytes B20/B32. Se añade autorización por huellas independiente; un paquete inválido no habilita ni oculta los demás. El orden educativo del catálogo se fija en presentación → datos personales → autobús, conservando el acceso libre a las tres unidades.

Cada URL de corrección mantiene su texto copiable y añade **Abrir fuente** con el manejador URI de la plataforma, aviso de apertura/fallo y respuesta conservada. Estudiar no requiere abrir el navegador ni tener conexión.

## Validación

Perfiles sintéticos: JVM temporales y Windows `build/d05-packaged-profile-final`. La aceptación Android final usa `.uxtest` en un AVD propio del proyecto, `EuskeraD05Api36`, API36 x86_64, páginas de 4096 bytes y RAM 4096 MB, emulador `emulator-5560`, sin ventana, audio ni snapshots. Se usa una imagen SDK ya instalada; no se descarga nada ni se cambia el AVD del usuario. [Entorno observado](ANDROID_ENTORNO_API36.txt). No se instala ni se borra nada en un móvil físico o perfil del alumno. El emulador propio se cierra al terminar.

| Caso | Estado y evidencia |
|---|---|
| Lógica, admisión, progreso, copias, variantes y regresión | PASS: 263 casos, 0 fallos, 0 errores, 0 omitidos. Incluye las tres pruebas D05: respuestas, actualización/conservación y retirada del origen de tarjeta alterado. [Resumen por suite](LOGICA.json), [salida final](LOGICA_FINAL.txt). |
| D05 Windows, main normal, tres procesos | PASS final: siete actividades, rechazo específico, aceptadas/variantes, desconocido y producción pendientes, fuentes, tarjeta→repaso, cierre y recuperación de completado/fecha. [Resultado](windows/result.txt), [compilación y recorridos](CANDIDATO_FINAL.txt). |
| Navegación Windows | PASS final: borrador entre secciones, vacío/blancos bloqueados, tarjeta/FSRS/reapertura, ventana estrecha y texto 200 %. [Registro](CANDIDATO_FINAL.txt). |
| B32 Windows y smoke estricto | PASS final: B20/B32 independientes y smoke completo, incluido negativo controlado de tarjeta ausente detectado. [Registro final](REGRESION_FINAL.txt). La prueba de copias del smoke no sustituye los selectores nativos D07. |
| Android compilación e instrumentación | PASS APK normal y APK de instrumentación aislado; lint 0 errores, 4 advertencias y 5 hints. [Compilación/lint](CANDIDATO_FINAL.txt), [detalle lint](LINT.txt), [entrega final](EMPAQUETADO_FINAL.txt). No se silencian avisos. |
| Android Activity real, D05 y reapertura | PASS final: [d05-ui](ANDROID-d05-ui.txt) guarda el checkpoint; [d05-ui-reopen](ANDROID-d05-ui-reopen.txt) recupera, recorre variantes/producción/transferencia, guarda vocabulario, valora repaso y completa la unidad. Fuentes disponibles mediante controles reales. |
| Android navegación y escala | PASS final: [study-ui](ANDROID-study-ui.txt) conserva borrador/tarjeta/valoración y checkpoint; [study-ui-reopen](ANDROID-study-ui-reopen.txt) conserva paso/fecha y permite estudiar con texto al 200 %. No se concede permiso de audio. |
| Paquetes reales | PASS final: 97 archivos idénticos en JAR Windows y APK Android: 39 B20, 27 B32, 31 D05. [Comparación y huellas](VERIFICACION_PAQUETES.json), [inventario completo](PAQUETES.json). |
| Ejecutable con runtime | PASS de observación nativa: EXE personal 0.3.0 abre sin Gradle; catálogo final B20→D05→B32 y progreso restaurado en perfil sintético. Se abrió una fuente real en Brave y al regresar se conservó la respuesta. Esta observación complementa los recorridos automáticos; no es aceptación física independiente. |

Los PASS automáticos de interfaz usan controles reales y el main/Activity de producto, sin autoridades o respuestas inyectadas. Son validación del desarrollador, no prueba independiente de usabilidad ni dictamen docente. Las capturas complementan las aserciones; no prueban audibilidad ni sustituyen el recorrido.

Capturas finales inspeccionadas: [diálogo Windows](windows/input.png), [diálogo Android](android/input.png), [fuentes al final de transferencia Android](android/transfer.png) y [texto Android al 200 %](android/text-200.png). Son ventanas/posiciones de scroll concretas, no capturas de toda la unidad. Los registros históricos con fallos se conservan; los registros denominados finales y los cuatro `.txt` Android de la tabla son la aceptación de este candidato.

## Incidencias y correcciones

- Gradle estándar restringido: comunicación de workers con loopback denegada. La ejecución alternativa también quedó bloqueada. Se detienen exclusivamente los procesos propios y se ejecuta el worker estándar fuera del sandbox; se conservan todos los casos.
- Dos pruebas históricas fijaban el número de paquetes en dos o exigían que al revocar B20 quedase solo B32. Se comprueban los conjuntos autorizados/restantes y el aislamiento de cada pin; no se elimina la prueba de revocación.
- El arnés D05 intentaba leer el título desde el texto del botón, que dice Empezar/Continuar lectura. Se corrige el esperado de ese control manteniendo el selector único del título y el presupuesto de arranque de 90 segundos. El input se comprueba por su texto completo/prefijo correspondiente.
- La captura Android se producía antes de terminar el cambio de paso. Se espera al nuevo texto y al botón habilitado; no se adelanta estado ni se aceptan pantallas transitorias.
- La inspección del EXE detecta que el orden por hash de directorio situaba D05 antes de B20. El anfitrión comparte una secuencia explícita por los pins ya admitidos y se añade aserción de orden con los tres paquetes reales.
- Una repetición de `studyExperienceWindows` detecta que tres acciones consecutivas del arnés podían contar un clic ignorado mientras la app seguía ocupada. Se espera al texto real de input y observación antes de la acción siguiente; se conserva la aserción del primer ejercicio y todos los pasos posteriores.
- B32 tenía la misma secuencia rápida de tres clics y se corrige con las mismas comprobaciones intermedias; su repetición aislada pasa.
- Repetición Android con enlaces: ANR real al entrar en Repaso después de guardar Ni; se conserva `ANDROID_ANR.txt`. El registro muestra frames bloqueados de 15–24 s. La composición leía y verificaba repetidamente los paquetes para las tarjetas. Se traslada esa comprobación a `Dispatchers.IO`, se oculta el contenido mientras se comprueba y se espera a la admisión antes de pedir foco. Revelar/proyección/tarjeta renuevan la comprobación; seleccionar sesión y valorar verifican de nuevo antes de escribir. La prueba de bytes/acepción alterados preserva la tarjeta personal y rechaza su origen. Los cuatro recorridos finales pasan tras la corrección.
- El recorrido Windows D05 podía iniciar Repaso mientras aún se guardaba la tarjeta. Se espera al control de la tarjeta y a la pregunta de repaso reales; no se sustituye el estado ni se relajan las aserciones.
- El AVD previo `Medium_Phone`, API36.1 con páginas de 16 KB y 2 GB, presentó además ANR de System UI y terminación del proceso de prueba por LMKD (SIGKILL, sin excepción Java); conservar `ANDROID_MEMORIA_2GB.txt` y `ANDROID_SISTEMA_BLOQUEADO.txt`. Aumentarlo temporalmente a 4 GB no bastó. La aceptación final se repite en el AVD propio API36/4 KB/4 GB descrito arriba, con todos los modos PASS. No se afirma aceptación del entorno anterior de 16 KB ni del Moto a partir de este resultado.
- El runner Android registra y rechaza `shortMsg`, `longMsg`, ANR y código de fallo, y limita cada modo a 180 s. Un timeout detiene exclusivamente `.uxtest` y conserva la salida como FAIL.

## Reproducir

Desde `prototipo_b07n`, con el entorno local fijado por los scripts existentes:

```powershell
./evidencias/d05/run-checks.ps1 -Block Logic
./evidencias/d05/run-checks.ps1 -Block Windows
./evidencias/d05/run-checks.ps1 -Block Android
# En otro proceso, usando exclusivamente la imagen API36 ya instalada:
./evidencias/d05/start-emulator.ps1
# Esperar al arranque; el serial predeterminado del AVD propio es emulator-5560.
./evidencias/d05/run-checks.ps1 -Block Emulator -AndroidSerial emulator-5560
# Cerrar el AVD propio antes de empaquetar para liberar memoria del equipo.
./evidencias/d05/run-checks.ps1 -Block Package
python evidencias/d05/audit-delivery.py
```

Windows ejecuta `personalDataWindows`, `studyExperienceWindows`, `busA2Windows` y `uiSmoke`. El emulador solo admite un serial `emulator-N` explícito, instala `.uxtest` y limpia exclusivamente ese perfil de prueba. Package comprueba applicationId y versión 0.3.0/versionCode5 antes de copiar a `entrega/Personal-0.3.0`; la entrega 0.2.0 se conserva aparte. El lanzador raíz `Abrir-Euskera.cmd` apunta a la nueva entrega. Huellas en `PAQUETES.json` y comparación de contenido en `VERIFICACION_PAQUETES.json`.

La sesión final compiló `.uxtest` antes de abrir el AVD para evitar competir por memoria y después ejecutó `run-android-ui.py emulator-5560 <modo>` para los cuatro modos, deteniendo `.uxtest` entre procesos y limpiándolo solo entre los escenarios D05 y B20. `capture-android.py emulator-5560` conserva las capturas D05; la de escala se extrajo del mismo caché sintético después de `study-ui-reopen`. Los scripts no descargan SDK ni modelos. `start-emulator.ps1` mantiene sus archivos únicamente en `.tools/d05-avds/`.

## Entrega identificada

- Windows: `entrega/Personal-0.3.0/Windows/Euskera/Euskera.exe`, runtime incluido; lanzador raíz `Abrir-Euskera.cmd`.
- Android personal: `entrega/Personal-0.3.0/Android/Euskera-0.3.0-personal-debug.apk`, applicationId `eu.euskera.prototype`, versión 0.3.0/code5. No es el APK `.uxtest` ni la distribución pública B28.
- JAR de la app: SHA256 `17ea947befc8f855f034ef5139008a9b9aaf83482338d4d2730c1f70509afc9a`.
- APK personal: SHA256 `47aac3232a713d4619f7ec7e192ac0a6d137744209a20a1140ec2406537d35b3`.
- [Snapshot de fuentes modificadas](FUENTES_COMPILACION.json): base `a900ec5`, árbol de trabajo D05. Los binarios están generados localmente y excluidos de Git. No se ha hecho commit/push en este incremento; las huellas identifican los archivos revisables.
- Antes de actualizar un perfil personal, exportar una copia privada desde Ajustes y datos. El ZIP no está cifrado. [Guía de primer uso y copias](../../../documentacion_tecnica/GUIA_INSTALACION_PRIMER_USO_COPIAS.md).

## Pendientes que siguen abiertos

- D06: Moto real, audibilidad/captura/permisos físicos y Narrador/TalkBack hablado. No había móvil conectado; el emulador temporal no sustituye estas pruebas.
- D07: selectores nativos, cancelación, actualización limpia independiente, volumen y poco espacio. Persistencia/copia automatizada sigue probada, aceptación nativa global pendiente.
- R15: tres unidades no forman un curso A1–B2; escucha y oral no se han incorporado a D05. Siguiente unidad del mapa: lugares y una necesidad cotidiana con input contrastado y tarea nueva.
- Tutor real, conversación oral, corrección escrita libre y sincronización PC–Moto segura siguen sin implementar/validar. Se conservan D13–D16 del informe original, sin llamarlos terminados por sus fallbacks.
- Revisión profesional de contenido, eficacia, retención diferida y piloto de cuatro semanas pendientes. La ficha final D05 es práctica visible, no evaluación reservada.

Se entrega un incremento educativo verificable; la aplicación completa solicitada continúa pendiente.
