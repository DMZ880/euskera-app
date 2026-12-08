# Instalación, primer uso y copias

## Copia personal 0.3.0 · actualización del 08/12

Para estudiar en Windows, ejecuta [Abrir-Euskera.cmd](../Abrir-Euskera.cmd), que abre la entrega personal con runtime en `prototipo_b07n/entrega/Personal-0.3.0/Windows/Euskera/`. Las tres unidades aparecen automáticamente en orden: presentación, Nombre y residencia y autobús. Pulsa Empezar lectura o Continuar lectura. Usa Comprobar respuesta y Siguiente paso. Puedes consultar la explicación inicial, guardar expresiones de la lectura y abrir Repaso. Cada corrección permite abrir sus fuentes. El cierre conserva el último paso confirmado; un borrador no enviado solo se conserva durante la sesión. Los contadores indican recorrido, no nivel.

En Ajustes y datos están tamaño de texto, Exportar ZIP/Importar ZIP, privacidad y notas. Conservan los límites y la confirmación de copia B16 descritos abajo. El perfil Windows habitual sigue siendo `%LOCALAPPDATA%\EuskeraB07N`; no es el perfil B28. El APK personal local se entrega en `prototipo_b07n/entrega/Personal-0.3.0/Android/Euskera-0.3.0-personal-debug.apk`; es Debug, no una publicación de tienda. Usa un perfil de prueba para aceptar instalación/actualización y conserva antes tu copia personal.

[Pruebas ejecutadas y limitaciones](../prototipo_b07n/evidencias/d05/RESULTADOS.md). La entrega personal 0.2.0 se conserva aparte. Los apartados históricos siguientes describen B28/0.28.1, cuyo catálogo vacío es deliberado y no corresponde a esta entrega personal.

07/12/2026 · B29, **tanda 1 de 2**. Entrega local B28 **0.28.1** y copia manual B16. [Comprobaciones y pendientes](../prototipo_b07n/evidencias/b29/RESULTADOS.md). La tanda2 está en [Actualización, compatibilidad, backends y limitaciones](GUIA_MANTENIMIENTO.md), con [historial de cambios](../CHANGELOG.md).

## 1. Elegir la copia

| Necesidad | Copia adecuada | Qué esperar |
|---|---|---|
| Probar instalación y datos locales en Windows | `EuskeraB28Trial-0.28.1.msi`, Windows x64 | Runtime incluido: no necesita Java, Gradle, Android Studio, cuenta ni gateway para abrir. MSI **sin firma**. |
| Probar en Android | `EuskeraB28Trial-0.28.1-local-debug.apk`, Android 6/API23 o posterior | ID `eu.euskera.prototype.b28trial`; firma Android Debug, **APK de prueba**. Todas las versiones y Moto no están validados. |
| Estudiar la unidad personal B20 | Flujo personal del proyecto, separado de B28 | [Quién es quién en el taller](../contenido_personal_b20/README.md): práctica contrastada con fuentes, sin revisión profesional. Ese README explica el arranque con el entorno de desarrollo existente; no se entrega instalador personal B20 verificado. |

Busca los binarios en `prototipo_b07n/entrega/B28/Windows/` y `prototipo_b07n/entrega/B28/Android/`. Git no los incluye: si faltan, solicítalos al responsable. Los ZIP auxiliares `wix3-wix3112rtm-source.zip` y `desugar_jdk_libs-2.1.5-source.zip` son fuentes de terceros por licencias, no curso. [Inventario y condiciones B28](B28_LICENCIAS_INSTALADORES.md).

Comprueba el SHA-256 antes de instalar (PowerShell, desde la raíz del proyecto):

```powershell
Get-FileHash -Algorithm SHA256 .\prototipo_b07n\entrega\B28\Windows\EuskeraB28Trial-0.28.1.msi
Get-FileHash -Algorithm SHA256 .\prototipo_b07n\entrega\B28\Android\EuskeraB28Trial-0.28.1-local-debug.apk
```

| Archivo | Bytes | SHA-256 esperado |
|---|---:|---|
| MSI 0.28.1 | 67.428.564 | `b7989a2f9cc5fcb17ec1a3e6805fb17a607f25aa99b3427bc170de58a1c72e67` |
| APK 0.28.1 | 17.507.705 | `72935d878eeb03e42639eba9fd02facb34a87461c02c6b2ee5537e82332bd4cc` |

Referencia: [PACKAGES.json](../prototipo_b07n/evidencias/b28/PACKAGES.json). Si difiere el hash, detente. Coincidir acredita integridad respecto a esa referencia, no autenticidad del editor.

## 2. Instalar y abrir en Windows

1. Abre el MSI verificado desde el Explorador, revisa los términos de prueba local y sigue el asistente por usuario. El directorio predeterminado del programa es `%LOCALAPPDATA%\EuskeraB28TrialApp`; los datos van por separado a `%LOCALAPPDATA%\EuskeraB28Trial`. No selecciones el directorio de datos como destino de instalación.
2. El MSI no está firmado: Windows puede mostrar editor desconocido o bloquearlo. No desactives protecciones para continuar; detén ese recorrido y registra el aviso si ocurre. No necesita elevación administrativa de rutina.
3. Abre `EuskeraB28Trial.exe` en el directorio instalado o el acceso de **Euskera B28 prueba local**. Puede seguir mostrando la cabecera histórica **Euskera · prototipo B07.N**; comprueba la entrega 0.28.1 en **Licencias de esta copia local**.
4. Comprueba **Listo. Datos locales · sin cuenta ni conexión.** No hay registro de cuenta ni servicio que arrancar. Puedes abrir y conservar datos sin conexión; consultar enlaces externos de fuentes sí requiere red. El micrófono solo se necesita si eliges grabar; no es necesario para este primer recorrido.

Para soporte: [perfiles nuevos aislados](../prototipo_b07n/evidencias/b29/RECORRIDO_WINDOWS.md); no hay selector de perfiles dentro de la app. Ante **1638** («Ya está instalada otra versión de este producto»), detente. En esta tanda ese error bloqueó la instalación nueva; se ensayaron primer uso y copias desde el MSI extraído, sin reparar ni desinstalar lo existente.

## 3. Instalar y abrir en Android

1. Usa un dispositivo/perfil de prueba. Copia el APK verificado a almacenamiento local y ábrelo desde su gestor de archivos. Revisa que se ofrece **Euskera B28 · prueba local**. Si Android exige autorizar esa fuente para instalar, esa decisión se hace manualmente en el dispositivo; si la política lo bloquea, registra el bloqueo.
2. Instala y abre la app. Su ID B28 separado evita sustituir la app habitual `eu.euskera.prototype`; no desinstales la habitual ni borres sus datos. No hay publicación final en tienda ni firma de distribución.
3. Comprueba el estado local y las licencias como en Windows. No necesitas cuenta, PC, gateway ni conexión para abrir. No concedas micrófono para probar texto o copias. Guarda las copias con el selector de archivos de Android en una ubicación local que puedas encontrar después.

**Android/SAF, Moto y usuario independiente: NOT_RUN en esta tanda.** Los ensayos anteriores de B28 en emulador API36 tienen su propio alcance.

## 4. Primer uso: por qué no aparecen lecciones

La prueba pública B28 muestra inicialmente **Sin lecciones incluidas para esta copia. Actualiza el catálogo para consultar contenido admitido.** Tras pulsar **Actualizar lecciones**, muestra **No hay lecciones aprobadas disponibles.** El catálogo vacío es deliberado: no se incluyen libros, audio didáctico, pilotos B09/B12 en cuarentena, banco reservado ni textos personales B20 y derivados B22/B23/B24/B25 sin permiso de redistribución. Conectarse no lo rellena; un ZIP de respaldo tampoco instala un curso autorizado.

Prueba el guardado con un texto inventado en **1. Texto y SQLite** → **Guardar texto**, cierra y reabre. Es una función técnica, sin evaluación lingüística; sirve para ensayar la copia.

En el flujo personal, **Actualizar lecciones** permite abrir **Quién es quién en el taller · lectura inicial**: sigue su [guía](../contenido_personal_b20/README.md). B28 no activa ese modo; un respaldo conserva historia pero no instala fuentes/autorizaciones. La práctica y los contadores no acreditan nivel.

## 5. Hacer una copia B16

1. En **3. Copia de seguridad**, pulsa **Exportar ZIP…** (nombre accesible: **Exportar copia local**).
2. Elige un archivo **nuevo**, por ejemplo `euskera-2026-12-07-01.zip`, en una carpeta privada fuera del perfil. Windows abre **Exportar copia propia** y rechaza destinos existentes; Android usa CreateDocument del sistema. Usa otro nombre para cada copia.
3. Espera **Copia v2 exportada sin cifrar al archivo elegido** en Windows; en Android, **ZIP exportado al documento elegido**. Ante fallo no des la copia por hecha. Comprueba su restauración con datos de prueba.

El ZIP **no está cifrado ni firmado**: quien lo lea verá tus textos/notas. Los hashes no autentican al remitente. Elige almacenamiento local para mantener el recorrido offline; un proveedor remoto Android controla su transporte y puede dejar un archivo parcial si falla.

| Incluye | No incluye |
|---|---|
| Textos/eventos técnicos; intentos e historial educativo, continuidad, ayudas, errores confirmados y retiradas/borrados persistidos; tarjetas con acepción, frase y nota; historial/configuración FSRS, fechas, pausa/aplazamiento y proyección del progreso. | Catálogo ni medios curriculares, libros, unidad B20, preguntas/respuestas reservadas, permisos, revisores o autoridad editorial. Se reinstalan/admiten por separado para estudiar sus fuentes. |
| WAV registrados en la biblioteca local técnica (incluidos tonos N05), inventariados por hash. Preferencias implementadas: `locale=es`, `timezone=Europe/Madrid`. | Grabación efímera del micrófono: no hay guardado de voz personal en la biblioteca actual. Tampoco SQLite/WAL/SHM brutos, copias premigración, modelos, claves/credenciales, cachés ni identidad/pares/cursores de sincronización B26. Foco, pantalla y cola/límite de sesión no se restauran. |

Límites: **16 MiB** por ZIP y total descomprimido, **4 MiB** por archivo, **100 entradas**, hasta **1.000 eventos técnicos, 1.000 educativos y 1.000 tarjetas**; ratio máximo 100:1. Ante exceso se rechaza completa, sin recortes. [Contrato B16](B16_EXPORTACION_IMPORTACION.md).

## 6. Restaurar y comprobar

1. Para ensayar sin tocar datos habituales, usa un [perfil nuevo aislado](../prototipo_b07n/evidencias/b29/RECORRIDO_WINDOWS.md); para datos existentes haz primero otra copia con nombre nuevo. No borres el perfil para resolver un conflicto.
2. En **3. Copia de seguridad**, pulsa **Importar ZIP…** (nombre accesible: **Importar copia local**) y selecciona tu ZIP. Windows abre **Importar copia propia**; Android usa OpenDocument.
3. Lee **Revisar antes de importar**: resumen de contenido, compatibilidad y avisos. Hasta confirmar solo se lee/valida. **Cancelar** conserva los datos anteriores. Ante incompatibilidad no se permite confirmar.
4. Si es tu copia y el destino es compatible, pulsa **Confirmar importación** (nombre accesible: **Confirmar importación local**). Espera **Importación completada sin duplicar UUID. Puedes repetirla para comprobarlo.** Los paneles se recargan sin reiniciar.
5. Comprueba el texto sintético; cierra, abre el mismo perfil y comprueba que sigue allí. En una copia personal comprueba también continuidad, tarjeta/frase y fecha de repaso, siempre que su catálogo autorizado esté instalado por separado. Sin catálogo se conserva la historia, pero no se habilitan lecciones ni evaluaciones.

No sincroniza ni fusiona historiales: UUID con datos distintos, identidad de tarjeta incompatible o repasos divergentes rechazan **toda** la importación. Repetir sin cambios locales no duplica datos. Los borrados conocidos por el destino prevalecen; un equipo nuevo desconoce borrados posteriores al ZIP. No sustituyas manualmente una SQLite abierta.

## Evidencia y pendientes

El [checkpoint B29](../prototipo_b07n/evidencias/b29/RESULTADOS.md) distingue este ensayo de [B28](../prototipo_b07n/evidencias/b28/RESULTADOS.md) y [B16](../prototipo_b07n/evidencias/b16/RESULTADOS.md). **B29 sigue abierto**; sus pruebas pendientes no se convierten en realizadas por leer esta guía.
