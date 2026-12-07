# B29 · recorrido Windows de la guía · 07/12/2026

Alcance: prueba de primer uso y B16 con el MSI B28 existente y datos inventados. No es una instalación por una persona nueva independiente, ni otra cuenta Windows/VM, ni una suite de regresión. [Checkpoint](RESULTADOS.md) · [Guía](../../../documentacion_tecnica/GUIA_INSTALACION_PRIMER_USO_COPIAS.md).

## Preparación y aislamiento

MSI disponible, **67.428.564 bytes**, SHA-256 `b7989a2f9cc5fcb17ec1a3e6805fb17a607f25aa99b3427bc170de58a1c72e67`, coincidente con B28/PACKAGES.json; Authenticode `NotSigned`. APK disponible y SHA coincidente, sin instalarlo. [Mediciones](VERIFICACION_LOCAL.json).

Lectura de tablas del MSI mediante WindowsInstaller.OpenDatabase, modo 0: ProductCode `{A2B2FB8E-A19C-3F30-A016-74D8ED444C8F}`, ProductVersion `0.28.1`, INSTALLDIR `wakmvevo|EuskeraB28TrialApp`. No se reconstruyó ni modificó el instalador.

Desde la raíz del repositorio se ejecutó:

```powershell
$b29Root = Join-Path (Get-Location).Path 'prototipo_b07n\build\b29-guia'
New-Item -ItemType Directory -Path $b29Root -ErrorAction Stop | Out-Null
$b29Msi = (Resolve-Path '.\prototipo_b07n\entrega\B28\Windows\EuskeraB28Trial-0.28.1.msi').Path
$b29App = Join-Path $b29Root 'app'
$b29Install = Start-Process msiexec.exe -ArgumentList @('/i', ('"' + $b29Msi + '"'), '/qn', '/norestart', ('INSTALLDIR="' + $b29App + '"'), 'JP_INSTALL_DESKTOP_SHORTCUT=0', 'JP_INSTALL_STARTMENU_SHORTCUT=0', '/L*v', ('"' + (Join-Path $b29Root 'install.log') + '"')) -Wait -PassThru -WindowStyle Hidden
$b29Install.ExitCode
```

Resultado **1638**, `APP_EXISTS=False`. Error exacto: «Ya está instalada otra versión de este producto. La instalación de esta versión no puede continuar. Para configurar o quitar la versión existente de este producto, use Agregar o quitar programas del Panel de control.» El log termina con `MainEngineThread is returning 1638`. No se hizo reparación, desinstalación ni cambio de ProductCode. La consulta inicial de HKCU no mostró una entrada coincidente, pero el resultado real de Windows Installer prevalece: la ausencia de esa entrada no demuestra ausencia del producto. **Instalación nueva: BLOCKED**. Asistente gráfico/SmartScreen/accesos directos: **NOT_RUN**.

Se añadió a la guía la incidencia real. Para continuar el ensayo funcional se extrajo el **mismo MSI verificado**, sin registrar una nueva instalación:

```powershell
$b29Extract = Join-Path $b29Root 'extraido'
$b29Extraction = Start-Process msiexec.exe -ArgumentList @('/a', ('"' + $b29Msi + '"'), '/qn', ('TARGETDIR="' + $b29Extract + '"'), '/L*v', ('"' + (Join-Path $b29Root 'extract.log') + '"')) -Wait -PassThru -WindowStyle Hidden
$b29Extraction.ExitCode
```

Resultado **0**. Launcher único: `build/b29-guia/extraido/EuskeraB28TrialApp/EuskeraB28Trial.exe`. Los **212 archivos** del payload extraído coinciden por SHA-256 con `b28/PAYLOAD_FILES.json`. Solo se hizo esa comparación de inventario; no se repitieron auditores/suites B28.

## Apertura con perfiles nuevos

Se usó el override real de la variante B28, solo en el entorno del proceso. Ejemplo del procedimiento ejecutado, con la ruta extraída anterior:

```powershell
$b29Start = [System.Diagnostics.ProcessStartInfo]::new((Join-Path $b29Extract 'EuskeraB28TrialApp\EuskeraB28Trial.exe'))
$b29Start.UseShellExecute = $false
$b29Start.WindowStyle = [System.Diagnostics.ProcessWindowStyle]::Hidden
$b29Start.Environment['EUSKERA_B28_DATA_HOME'] = Join-Path $b29Root 'perfil-origen'
$b29Process = [System.Diagnostics.Process]::Start($b29Start)
```

La primera apertura desde sandbox no produjo ventana y el proceso ya no estaba activo al comprobarlo; sin código de salida capturado, no se afirma su causa ni PASS. El reintento autorizado fuera de sandbox arrancó correctamente (PID19252); usó además redirección de stdout/stderr para diagnosticar una eventual salida temprana. La ventana se activó con Computer Use para verla y operar. Después se cerró por `Alt+F4`, se abrió con `perfil-restaurado` nuevo (PID6100) y, tras restaurar/cerrar, se reabrió **ese mismo destino** (PID23472). No hubo procesos simultáneos sobre un perfil.

Las dos rutas **Almacenamiento:** se observaron en el pie de la UI y pertenecían a `build/b29-guia/`. No se abrió el perfil personal `%LOCALAPPDATA%/EuskeraB07N` ni el predeterminado B28. El flujo personal usa `EUSKERA_DATA_HOME` / `euskera.data`; B28 usa `EUSKERA_B28_DATA_HOME` / `euskera.b28.data`. No se alteraron variables persistentes, firewall, permisos de micro ni datos existentes.

Para repetir en otro turno, elige una raíz **nueva** si `b29-guia` ya existe; no borres estos datos. No cambies perfiles mediante un selector inexistente. Una extracción administrativa permite probar el payload, pero **no sustituye la aceptación de una instalación MSI completa**.

## Pasos observados por interfaz

Se usó la habilidad Computer Use (`node_repl` + `@oai/sky`). Los controles Compose no expusieron un árbol accesible completo en esta ejecución: se inspeccionaron capturas y se pulsaron coordenadas observadas. Los selectores nativos sí ofrecieron campos accesibles. Sin FilePort inyectado, SQL para aprobar el resultado ni fixtures de lecciones. [Observaciones de sesión](OBSERVACIONES_WINDOWS.json); las referencias de captura de ese archivo son identificadores de sesión, no imágenes conservadas.

1. Apertura con runtime del paquete: **Listo. Datos locales · sin cuenta ni conexión.** No se ejecutó Gradle ni se arrancó cuenta/gateway. **Licencias de esta copia local** abrió el panel con **Euskera B28 · 0.28.1 · COPIA LOCAL DE PRUEBA, SIN FIRMA DE DISTRIBUCIÓN**.
2. Se observó el mensaje inicial **Sin lecciones incluidas para esta copia…**. Tras pulsar **Actualizar lecciones**, cambió a **No hay lecciones aprobadas disponibles.** Se corrigió esa distinción en la guía.
3. En **Texto original**, se escribió `B29 · prueba de copia · Kaixo, Irati!` y se pulsó **Guardar texto**. UI: un texto; UUID `7c1a945f-8578-45a9-b8b1-dcd735d60435`.
4. **Exportar ZIP…** → diálogo nativo **Exportar copia propia** → archivo nuevo `build/b29-guia/euskera-2026-12-07-01.zip` → **Guardar**. Estado visible: **Copia v2 exportada sin cifrar al archivo elegido**. Se cerró el origen.
5. Se abrió `perfil-restaurado` nuevo. **Importar ZIP…** → diálogo nativo **Importar copia propia** → mismo ZIP → **Abrir**. Vista **Revisar antes de importar**: compatible; 1 evento técnico, 0 borrados, 0 medios, 0 eventos educativos y 0 tarjetas; avisos sin cifrar/firma/catálogo/aprobaciones y borrados posteriores desconocidos. No se canceló esta importación.
6. **Confirmar importación** → estado **Importación completada sin duplicar UUID. Puedes repetirla para comprobarlo.** El texto y el UUID originales se observaron en el destino.
7. Se cerró y reabrió `perfil-restaurado`; UI: **1 textos guardados**, mismo texto y UUID. Se cerró la ventana normalmente y se comprobó que no quedaban ventanas de esta app de ensayo.

ZIP de **2.377 bytes**: formato2/snapshot lógico3, ocho entradas, hashes/tamaños internos contrastados posteriormente en lectura. Esta copia contiene solo el texto técnico inventado: no demuestra un roundtrip nuevo de progreso educativo, tarjetas, FSRS, voz o contenido B20. Para esos ámbitos se conserva la evidencia previa B16/B25/B26; no se reejecutó ni amplió aquí.

## Límites de esta ejecución

- **PASS acotado:** primer uso, licencias/catálogo vacío, exportación con selector Windows real, previsualización/confirmación en perfil nuevo y persistencia tras reapertura; inventario/hash de binarios y payload.
- **BLOCKED:** instalación nueva MSI por error1638. **NOT_RUN:** asistente gráfico, avisos de seguridad, accesos, usuario nuevo independiente, Android/SAF/Moto, micrófono/audio, cancelación/conflictos/doble importación en este recorrido.
- Red del equipo **sin alterar**: se observó arranque sin cuenta/gateway y sin necesidad de descargar contenido. **No se hizo una nueva prueba de red bloqueada ni desconexión física**; el ensayo de reapertura con red restringida pertenece a B28 y se cita con su límite original.
- Perfiles, ZIP y logs completos quedan en `build/b29-guia/`, ignorado por Git; no se borraron datos. No se reutiliza el texto sintético como material educativo.
