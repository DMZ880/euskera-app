from pathlib import Path
import json,xml.etree.ElementTree as ET
r=Path('.').resolve();e=r/'evidencias/b28'
packages=json.loads((e/'PACKAGES.json').read_text(encoding='utf-8'))
rows='\n'.join(f"| `{i['path']}` | {i['bytes']:,} | {i['MiB']:.2f} | `{i['sha256']}` |" for i in packages)
issues=ET.parse(r/'androidApp/build-public-trial/reports/lint-results-debug.xml').getroot().findall('issue')
counts={s:sum(i.get('severity')==s for i in issues) for s in ('Error','Fatal','Warning','Information')}
text='''# B28 · licencias e instaladores locales

07/12/2026, Europe/Madrid. **Entregados MSI y APK locales de prueba 0.28.1; no publicados ni firmados para distribución.** Catálogo público vacío. Se mantiene B20 personal y no se cierran los gates educativos/físicos pendientes.

## Base y alcance real

Copia `C:/Users/USUARIO/Documents/Euskera/EUSKERA_PAQUETE_REVISADO_CODEX`, rama `p5/b28-licencias-instaladores`, base/HEAD `bb504a4559b6e7c98895440eeac479c2528377ac` (merge PR26 de B27). Árbol inicialmente limpio en B27; no existía B28. El primer fetch del sandbox falló exactamente con `error: cannot open '.git/FETCH_HEAD': Permission denied`; el reintento autorizado `git fetch origin main` terminó correctamente y actualizó `4504ab7..bb504a4`. Se verificó `git merge-base --is-ancestor 754310b origin/main` con salida0 y se creó la rama desde `origin/main`, no desde B27. No se repitió el fetch después de comprobarlo. No hay commit, push, PR, merge ni publicación.

Leídos AGENTS, HANDOFF/PEDAGOGY/informe, B28/R08/NF10, CONTENT_MANIFEST, EDUCATIONAL_RESOURCES, SECURITY_AND_PRIVACY, TESTING e informes B20/B27. El encargo expreso B28 permite este trabajo aunque los informes históricos B27 conservaran «no iniciar B28»; no concede aceptación a sus pendientes.

## Paquetes y fuentes de terceros

Rutas relativas a `prototipo_b07n`. Los binarios están en `entrega/`, ignorado por Git; las huellas y evidencias quedan versionables aquí.

| Archivo | Bytes | MiB | SHA-256 |
|---|---:|---:|---|
'''+rows+'''

Versión Windows0.28.1, x64, runtime Oracle25.0.1+8-LTS-27 incluido. MSI `NotSigned`. Android `eu.euskera.prototype.b28trial`, versionCode281, versionName0.28.1-local-trial, minSdk23/target36, cuatro ABI. Firma exclusivamente Android Debug, v1/v2; sin SourceStamp ni firma de distribución. Certificado SHA256 `7f364170f304bd5d5f3146bdc67a58cba08b5d3d772c9a98f5c65b1770660307`. No se guarda ninguna clave en el repositorio. [Manifiesto legible por máquina](PACKAGES.json).

El MSI final separa el directorio de programa predeterminado `%LOCALAPPDATA%/EuskeraB28TrialApp` del perfil `%LOCALAPPDATA%/EuskeraB28Trial`. El perfil de ensayo fue `build/b28-install-profile`; la instalación de ensayo, `build/b28-installed`. Android usa un ID diferente de la app habitual, sin tocar su perfil. No se desinstaló ni borró el perfil personal.

## Qué entra y qué se excluye

- [Inventario por categoría](INVENTORY.json), [118 entradas únicas de dependencias resueltas y sus POM/hash/licencia/decisión](DEPENDENCIES_UNIQUE.json), [347 archivos reales instalados/empacados](PAYLOAD_FILES.json), [52 avisos originales del runtime](RUNTIME_LEGAL.json), [componentes nativos y atribuciones](NATIVE_NOTICES.json), [10 streams ejecutables/gráficos del MSI](INSTALLER_STREAMS.json). Se verificaron también los **12 streams crudos** del MSI, incluido Data.cab y SummaryInformation.
- 54 JAR Windows contrastados contra los archivos resueltos; las transformaciones de Compose se comprobaron por entradas (extracción nativa y filtrado de otros SO). Skiko Windows e ICU coinciden byte a byte con0.156.1; Skia fijada m156-6416302ae5. Los avisos nativos incluyen un superset conservador para componentes opcionales; no se afirma que cada aviso sea una DLL separada. SQLite conserva Apache2 para el adaptador y la condición de dominio público del núcleo ([fuente oficial](https://sqlite.org/copyright.html)).
- [85 exclusiones con hash y causa](EXCLUSIONS.json): los 39 JSON/dossier B20 solo acreditan uso personal; fuentes públicas de contraste no conceden redistribución. Se excluyen del compilado público los catálogos B20, fichas B22, turnos B23, vocabulario añadido B25 y el fragmento B24, además de Probe. Originales y flujo personal permanecen. B09/B12 siguen en cuarentena; reservado, tests, fixtures, libros, AISA, Ikurrina.ico, voces, modelos, perfiles y credenciales quedan fuera de los roots de empaquetado.
- No se incluyen lecciones, audio didáctico, fuentes tipográficas externas ni imágenes educativas. Windows usa icono predeterminado Compose/Apache2; el MSI incorpora arte de WiX/MS-RL. Los iconos/recursos UI transitivos Android se eliminaron cuando no se usaban. La inspección encontró dos layouts de test de AndroidX; R8 + reducción de recursos en la variante pública los eliminaron: el APK final tiene **0 entradas res/**. No se usaron fixtures como sustituto de contenido. Los tonos técnicos generados siguen siendo una función diagnóstica propia, sin audio de terceros ni aceptación física B13.
- Avisos completos dentro de ambos paquetes, accesibles desde «Licencias de esta copia local» sin red. Windows instala también `legal/THIRD_PARTY_NOTICES.txt`, `legal/DEPENDENCIES.json` y todo `runtime/legal`. WiX/MS-RL y desugar/GPL2+Classpath tienen fuentes junto a los binarios; sus archivos son auxiliares de cumplimiento, no contenido instalado del curso.

El código propio se empaqueta bajo la autorización local del encargo, con derechos reservados; no se ha asignado una licencia pública nueva ni atribuido autoría ficticia. El runtime Oracle NFTC permite redistribución sin cobrar por el producto/servicio que lo incluye, sujeto a sus términos ([licencia](https://www.oracle.com/downloads/licenses/no-fee-license.html), [FAQ oficial sobre jlink](https://www.oracle.com/java/technologies/javase/jdk-faqs.html)). La fuente desugar procede del commit público que prepara2.1.5; no se ha demostrado una reconstrucción binaria idéntica del JAR de Google. Antes de liberar a terceros, confirmar esa correspondencia y cerrar términos del código propio/firma/avisos para el binario definitivo.

## Verificación ejecutada y límites

| Comprobación | Resultado real |
|---|---|
| Compilación Windows app-image/MSI y APK público | PASS desde fuentes con toolchain existente y caché offline; sin instalar dependencias globales |
| Regresión personal JVM estándar | **256/256 PASS**, 20 suites; flujo personal B20 preservado; [log](09_PERSONAL_REGRESSION.txt) |
| Lint público del código final reducido | PASS; '''+str(counts)+''' ([log](41_PUBLIC_RESOURCE_SHRINK.txt)) |
| Contenido real MSI/APK | **212 archivos Windows +135 entradas APK**, 10 streams ejecutables/gráficos y 12 streams crudos admitidos; sin recursos de test Android |
| Controles negativos sobre copias de paquetes reales | **6/6 PASS**: asset desconocido, ruta privada B20, texto privado compilado, archivo Windows ajeno, acción MSI nueva y layout upstream de test; [log](55_DELIVERED_NEGATIVE_CONTROLS.txt) |
| Instalación limpia Windows | PASS por usuario, sin admin innecesario, MSI baseline0.2.8 en ruta aislada, 212 archivos inspeccionados; no es una VM/imagen limpia del SO |
| Apertura instalada Windows | PASS ejecutable nativo con su runtime, sin Gradle/cuenta/gateway, catálogo vacío, texto sintético guardado y avisos0.28.1 observados |
| Reapertura Windows | PASS en proceso con red restringida por sandbox; control a8765 devolvió10013; texto/UUID/fecha conservados. No se cambió firewall ni se simula una desconexión física global |
| Actualización Windows | PASS MSI0.2.8→0.28.1, salida0 y registro sintético exacto conservado ([log](34_WINDOWS_UPGRADE.txt)); el último ajuste del directorio predeterminado se verifica por tablas/extracción, sin volver a ocupar ventanas |
| APK inspección/firma | PASS; 135 entradas finales, APK aplicación sin instrumentación ni fixtures; firma de prueba únicamente |
| Instalación/emulador | PASS limpio baseline, reapertura offline, reinstalación-r y actualización28→281. AVD Medium_Phone solo lectura, Android16/API36 x86_64; Wi-Fi/datos0 |
| APK reducido final ejecutado | PASS UI0.28.1/estado Listo/licencias, SQLite y conservación exacta del registro sintético después de instalar/reabrir offline ([UI](45_FINAL_SHRUNK_UI.txt), [perfil](48_FINAL_ANDROID_PROFILE.txt)) |
| Moto físico / lectores / B13 físico / G7-G8 completos / LAN B26 | **NOT_RUN o pendientes heredados, no cerrados** |

No se abrió micro, gateway ni LAN; no se cambiaron firewall, drivers, permisos globales o protecciones. Las ventanas y el emulador de esta tarea se cerraron cuando el usuario pidió recuperar el ordenador. No se conserva una sesión gráfica abierta. La cabecera histórica B07.N de la interfaz se mantiene; las versiones verificadas son las de los paquetes y sus avisos.

## Reproducir

Solo para quien compila; el usuario final abre MSI/APK y no necesita estas herramientas. Desde `prototipo_b07n`:

```powershell
# Comando completo realmente ejecutado: resuelve en caché, verifica entradas,
# compila la audiencia pública, genera y extrae el MSI real y verifica ambos paquetes.
./packaging/build-local.ps1
# Verificación independiente de un MSI ya generado:
./packaging/inspect-msi.ps1 -Msi entrega/B28/Windows/EuskeraB28Trial-0.28.1.msi
python packaging/verify_public.py --inputs --apk entrega/B28/Android/EuskeraB28Trial-0.28.1-local-debug.apk
python packaging/test_public_verifier.py
# Regresión personal y lint público ejecutados:
./evidencias/b13/run-checks.ps1 -Tasks @(':desktop:test','--init-script','evidencias/b27/checks.init.gradle')
./evidencias/b13/run-checks.ps1 -Tasks @(':androidApp:assembleDebug',':androidApp:lintDebug','-PpublicTrial')
```

JBR21.0.8 para Gradle9.6.0; Kotlin2.5.0, Compose1.13.0, AGP9.4.1, Android SDK36/BuildTools36.1.0, desugar2.1.5 y lockfiles existentes; OracleJDK25.0.1 para jlink/jpackage y WiX3.11.2 ya disponible. El runner existente usa `C:/Users/USUARIO/Documents/Euskera/prototipo_b07n/.tools/gradle-home` y Android SDK local. La preparación pública usa `build-public-trial/`, sin reutilizar las salidas personales. El empaquetador prepara un candidato y solo reemplaza los archivos de entrega después de aprobarlo.

Las aprobaciones en `packaging/approved-*.json` son entradas revisadas; **no se regeneran en el build**. Cambios de fuente/dependencia/runtime/aviso/artefacto fallan y requieren nueva auditoría. Los helpers de recuperación de avisos y fuentes documentan los accesos originales; no se ejecutan en el build offline. La reconstrucción MSI puede variar GUIDs de instalación/hash exterior: se preservan payload y tablas admitidas; solo se normalizan IDs generados, rutas que añade el descompilador y el orden semánticamente irrelevante de filas Property/ComponentRef. Se conservan textos/scripts relevantes. Los SHA del manifiesto identifican esta entrega exacta; no se promete bit-reproducibilidad universal desde cualquier checkout/toolchain.

## Incidencias conservadas

Los logs iniciales conservan rutas de comando fallidas, error de sintaxis del primer Sync, permiso de salida jpackage en sandbox y reintento autorizado. La primera auditoría rechazó un texto B20 incrustado en un botón; se generalizó la etiqueta y se aisló el soporte educativo sin debilitar admisión. La auditoría rechazó correctamente candidatos con nueva versión/avisos antes de revisar sus hashes. Una comparación MSI rechazó rutas temporales distintas del extractor; solo se normalizaron esas rutas. El intento de subdirectorio Windows con barra no fue admitido por WiX; se usa un nombre de instalación separado válido. No se presentan esos fallos como PASS. No se sobrescribió evidencia B20/B27.

Los dos jobs de GitHub, **Euskera CI** y **Euskera UI Smoke (Windows)**, se conservan sin cambios. No hubo ejecución remota nueva porque no se hizo push/PR. B27 lectores/foco/aceptación y los demás pendientes mantienen su alcance original; estos ensayos de instalación no los sustituyen.
'''
(e/'RESULTADOS.md').write_text(text,encoding='utf-8')
(r.parent/'documentacion_tecnica/B28_LICENCIAS_INSTALADORES.md').write_text('''# B28 · licencias e instaladores

07/12/2026. Entrega local de prueba **0.28.1**; sin publicación, commit, push, PR ni merge. [Resultados, inventarios, comandos, requisitos, huellas y límites](../prototipo_b07n/evidencias/b28/RESULTADOS.md). [Paquetes exactos](../prototipo_b07n/evidencias/b28/PACKAGES.json).

La variante `-PpublicTrial` excluye contenido personal B20 y los textos B22/B23/B24/B25 incrustados; conserva el flujo personal normal. B09/B12, reservado y fixtures no entran. El catálogo vacío se explica en la interfaz; no se fabrican lecciones.

MSI por usuario con runtime incluido y directorio de programa distinto del perfil. APK con ID propio `eu.euskera.prototype.b28trial`, firma Android Debug y recursos no usados reducidos por R8. Las listas de aprobación de fuentes, dependencias, avisos, fuentes correspondientes y payload real fallan ante cambios no admitidos; el MSI se extrae y se revisan tablas y streams, no solo el app-image.

Antes de distribuir: cerrar términos del código propio, firma/custodia externa, correspondencia de fuentes y revisión final de licencias/aceptación para el mismo binario. Lectores, Moto, G7/G8 completos, 57 físicos B13 y LAN B26 siguen abiertos. No se inicia B29 ni el piloto.
''',encoding='utf-8')
print('Updated B28 report and technical contract')
