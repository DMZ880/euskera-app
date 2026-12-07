# B32 · primera entrega, 07/12/2026

## Base y alcance

Copia: `C:/Users/USUARIO/Documents/Euskera/EUSKERA_PAQUETE_REVISADO_CODEX`. Rama preparada `b32/primera-unidad-a2`; HEAD inicial `f269f09a9d35fd3503ee0cdfddd63e9a3ddfeec8`, merge B30, árbol inicial limpio y comprobación local de ascendencia con salida 0. Sin fetch, recreación de rama, cambio de copia, commit, push, PR o merge. No se usa el perfil real del alumno.

Leídos AGENTS, HANDOFF, B32/B20 del backlog, R15 y matriz F37–F40, informe §§5/18/21, pedagogía, manifiesto, recursos, pruebas y admisión B20 Windows/Android, exclusiones B28. El encargo expreso B32 autoriza esta primera entrega personal, sin extender a contenido formal el permiso B20 histórico.

## Abrir la unidad

Desde la carpeta exacta `C:/Users/USUARIO/Documents/Euskera/EUSKERA_PAQUETE_REVISADO_CODEX/prototipo_b07n`, con el entorno habitual:

```powershell
$env:JAVA_HOME = 'C:/Program Files/Android/Android Studio/jbr'
$env:GRADLE_USER_HOME = 'C:/Users/USUARIO/Documents/Euskera/prototipo_b07n/.tools/gradle-home'
.\gradlew.bat :desktop:run --offline --console=plain
```

**Actualizar lecciones → ¿Qué autobús me conviene? · lectura A2 propuesta**. B20 («Quién es quién en el taller · lectura inicial») sigue en el mismo catálogo personal. Lee situación/input, pulsa Continuar y responde las seis actividades. Enviar muestra resultado, explicación y fuentes. Cierra por la ventana y abre de nuevo para retomar el siguiente paso no completado. Estudio/corrección/progreso offline, sin cuenta ni gateway; abrir URLs externas requiere conexión.

Paquete `euskera.personal.autobus@1.0.0`, unidad `b32.personal.bus.unit@1.0.0`. Se conserva esquema/eventos/SQLite/ZIP. B20 no cambia sus bytes ni su concesión. El texto general de finalización deja de referirse exclusivamente a A1.

## Fuentes, descriptor y correcciones

[Mapa completo y localizadores](../../../contenido_personal_b32/REFERENCIAS.md), [procedencia/permiso](../../../contenido_personal_b32/ORIGEN_PERSONAL.md), [dossier por respuesta y fingerprint](../../desktop/src/main/resources/personal-practice/bus-a2-checks.json).

HEOC HABE 2015, anexo **A2 Objetivos, Comprensión lectora**, página interna **77**, PDF/BOPV **85/236**, viñetas 3, 8 y 10: paráfrasis de localizar datos de horarios y comprender avisos/información práctica pública. [Enlace exacto](https://www.euskadi.eus/bopv2/datos/2015/07/1503391a.pdf#page=85). Descriptor → `notice`/`guided`/`transfer` → elegir servicio E no cancelado, llegada 10:55 anterior a cita 11:10 y parada delante de biblioteca, descartando cancelado/tardío/parada errónea. Mapeo **proposed**, sin acreditación.

La norma 203 §14 de Euskaltzaindia respalda las formas numéricas, especialmente §§14.1–14.3.1, pp.48–51. La ficha HABE de horarios, articleId=16278364, es referencia comunicativa **A1**; no aval A2. Se contrastaron además Egunak del banco de modelos del Gobierno Vasco y la locución de cancelación en Arejita/Euskaltzaindia, *Faktoriako geziak*, p.113/PDF130. Los horarios, avisos, lugares y opciones son originales; su dato exacto justifica cada aceptación/negativa. No hay obras externas incorporadas.

Seis actividades: horas A1, fila/columna guiada, sentido del aviso, combinación guiada, explicación libre siempre pendiente y combinación final de textos nuevos. La respuesta final difiere del ejemplo. Solo negativas enumeradas y justificadas; desconocidos/variantes libres `needs_review` sin penalización ni inferencia de nivel. Revisión `pending`, derechos `private/consult` por artefacto, sin revisor inventado ni concesión tomada del paquete.

## Resultados ejecutados

| Comprobación | Resultado y alcance real |
|---|---|
| `run-checks.ps1 -Block Logic` | **PASS, 41/41 JUnit**: BusA2, práctica B20 real, errores B24 y consulta B22. Dos concesiones, ausencia/alteración de una, derechos, manipulación de manifiesto/artefacto/dossier, respuestas aceptadas/rechazadas/desconocidas, explicación libre pendiente, progreso/reapertura y ausencia de evidencia competente. Log `LOGICA.log`. |
| `run-checks.ps1 -Block Windows` | **PASS**, main normal en **tres JVMs**, perfil temporal. Ambas unidades desde catálogo normal, negativa/aceptada/dudosa y fundamentos/fuentes visibles, tarea final completa, cierre normal y reapertura de unidad completada, paso B20 conservado y nuevas respuestas B20; Evaluaciones vacío. `WINDOWS.log` y `windows/{first,resume,completed}.log`, `windows/result.txt`. |
| Admisión estricta/reservada | **PASS**: la autoridad personal no admite a estudio estricto ninguno de los dos paquetes. El perfil reservado conserva cuarentena B20 y rechaza A2 por ser un perfil A1, sin catálogo disponible. No se altera su comportamiento para satisfacer una expectativa del test. |
| Código Kotlin Android personal | **PASS** `:androidApp:compileDebugKotlin` en `ANDROID.log`. Ambos anfitriones usan el mismo verificador/pins. No equivale a compilar una APK completa. |
| Recursos Android personales | **PASS** `python evidencias/b32/audit-packages.py personal-assets`: bytes exactos de ambos paquetes, manifiestos, dossiers y artefactos en assets fusionados; `ANDROID_ASSETS.log`. |
| APK Android personal / Kotlin de instrumentación | **BLOCKED**: `compileDebugJavaWithJavac` falla al iniciar worker Gradle por `java.net.SocketException: Permission denied: getsockopt` en loopback. Segundo intento con `options.fork=false` conserva el mismo bloqueo (`ANDROID.log`); **no APK nueva atribuida ni instrumentación compilada atribuida**. El primer intento está en `primera-prueba.log`. |
| Emulador Android | **NOT_RUN**: `adb devices -l` no consigue iniciar su daemon, `could not read ok from ADB Server`, `failed to start daemon`, `cannot connect to daemon`. No se instala ni se toca un perfil Android. |
| Móvil físico | **NOT_RUN**, sin pruebas atribuidas al Moto. |
| `run-checks.ps1 -Block Public` | **PASS**, nuevo JAR Windows público y fusión de assets Android públicos, sin construir nuevos instaladores. `PUBLICO.log`. |
| Exclusión B28 actual | **PASS** `python evidencias/b32/audit-packages.py public`: JAR público sin originales/concesiones/verificador personal/IDs B20-B32; fuentes y assets públicos Android sin contenido personal. `B28_EXCLUSION.log`. |
| Gates y paquetes B28 existentes | **PASS** `python packaging/verify_public.py --inputs`: fuentes/dependencias/avisos/archivos fuente coinciden. APK B28 existente: **135** entradas exactas aprobadas; payload Windows ya extraído: **212** archivos aprobados. `B28_INPUTS.log`, `B28_PAQUETES_EXISTENTES.log`. No nueva instalación MSI ni release/reaprobación de binarios. |
| Integridad editorial | **PASS** 25 artefactos B32, UTF-8/NFC, hashes/tamaños exactos, revisión pending, private/consult. B20 original/dossier, cuarentenas B09/B12 y PersonalErrorSupport B24 sin cambios. `git diff --check` sin errores. |

Primer intento lógico: 40/41 PASS, una expectativa nueva de cuarentena era incorrecta para el perfil reservado A1, que rechaza A2 antes del gate de revisión. Se corrigió la expectativa y la ejecución final dio 41/41; no se modificó la admisión. La extracción final del lector compartido conserva esas mismas rutas y se compiló/ejecutó en Windows después. No se repiten audio/FSRS/gateway ni otras suites ajenas.

La variante B28 excluye también `PersonalPracticePackages.kt` en ambos anfitriones y su verificador detecta IDs B32 en payloads. Solo se actualiza un hash aprobado de fuente pública tras revisar el cambio de texto de finalización (A1 → nivel neutro); no se renueva aprobación binaria ni se agregan fuentes personales a esa lista.

## Huellas B32 y autorización

- Manifiesto SHA-256: `53985431987d702db31afdc94101eda35737909d13ba209506da2ad06749fa9a`.
- Dossier SHA-256: `9426c2319758475dc6b2ca282264f7b1f94ad0693e1f104b9b038abb3a592389`.
- Concesión propia sobre `euskera.personal.autobus@1.0.0` en la lista cerrada del anfitrión; ninguna revisión profesional ni DefinitionReview fabricada. Cada corrección verifica la huella B11 de toda la definición, y cada recurso el hash/tamaño del manifiesto.
- Pins B20 preservados: manifiesto `2ee3c2eb710f842da786b2b5835937b509332cba288ed182ceaa759733eed9a4`, dossier `9d8bd19534ab13ba7b739b29574bbf15e754a7d99e1a9a7efb81afe39727a1e8`.

## Estado de reanudación

Entrega Windows utilizable y pruebas acotadas completadas. Bloqueo restante de plataforma: worker Java/ADB del entorno restringido; no es un resultado de dispositivo. Para continuar en un entorno que permita esas conexiones locales, desde `prototipo_b07n` ejecutar `./evidencias/b32/run-checks.ps1 -Block Android`; solo tras APK nueva correcta ejecutar `python evidencias/b32/audit-packages.py personal`, y comprobar el recorrido en un **perfil Android aislado**, registrando por separado emulador y móvil. No usar `adb install` sobre el perfil personal existente. No iniciar otra unidad para resolver este bloqueo.

## Pendientes que esta entrega no cierra

B32 y R15 siguen abiertos: más unidades y cobertura, revisión externa para aceptación formal, niveles B1/B2, escritura/escucha/oral, retención y transferencia diferidas, eficacia educativa y validación de nivel. Sin B31, IA/audio nuevos, piloto de cuatro semanas, cambio B24, promoción al banco reservado o distribución de contenido personal en B28. Las pruebas usan únicamente perfiles temporales.
