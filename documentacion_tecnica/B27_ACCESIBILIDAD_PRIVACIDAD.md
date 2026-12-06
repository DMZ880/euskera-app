# B27 — accesibilidad y datos locales

06/12/2026. Alcance NF03/NF05 sobre la interfaz existente. Sin B28, nube, IA, cambio de navegación global ni transporte LAN. La petición expresa autoriza desarrollo sobre el límite documental histórico de AGENTS.

## Mapa de datos generado por la aplicación

Perfil Windows: `%LOCALAPPDATA%/EuskeraB07N`, o directorio explícito `euskera.data`/`EUSKERA_DATA_HOME`. Android: `filesDir/EuskeraB07N`; los temporales indicados usan `cacheDir`. La UI muestra la ruta del perfil. Windows permite acceso al usuario y administradores del equipo; Android aplica el espacio privado de la app (build debug accesible por herramientas de desarrollo autorizadas). La app no cifra SQLite/ZIP. `allowBackup=false` en Android; copias de SO/fabricante, administrador, malware o instantáneas externas no están bajo este control.

| Datos reales y momento de escritura | Ubicación / acceso | ZIP B16 | Borrado B27 |
|---|---|---|---|
| Original técnico al pulsar Guardar texto, NFC separado, evento/feedback | SQLite `events`, `attempts`, `feedback` | Sí | Confirmación del texto; limpia original, derivados, páginas/diarios y copias premigración; conserva tombstone compatible |
| Respuesta al enviar B12/B20, ayuda, traza/corrección y checkpoints al continuar | `learning_events`, caché reconstruible `learning_state` | Sí | Borrar perfil los elimina; la retirada B19/B24 conserva historia y **no** equivale a borrar |
| Forma, acepción y procedencia; frase/nota al añadir/editar B14 | `vocabulary_cards`; versiones de edición también en diario B26 | Sí | Borrar tarjeta elimina frase/nota/tarjeta y B15 asociado; conserva intentos independientes y otras tarjetas |
| Valoración, fecha, configuración/políticas FSRS B15, decisiones/repasos B24 | `learning_events`; memoria/fecha derivadas al leer, colas en RAM | Sí | Tarjeta elimina solo su B15; perfil elimina todos los eventos personales y reconstruye proyección |
| Evaluación B18, retirada B19 y medición opcional de intervalos de actividad | `learning_events`; sin teclas, coordenadas ni texto de medición | Sí | Perfil elimina resultados/intervalos/derivados; banco de contenido independiente se conserva |
| UUID origen, relojes, cuerpos de operaciones y ganador de tarjeta; pares/cursores del motor B26 | Tablas `sync_*` | No, salvo eventos de producto y tombstones | Purga todo el diario con texto, ganador y pares/cursores; renueva UUID de origen. Datos de producto no afectados se conservan y se podrán capturar con origen nuevo. LAN continúa bloqueada |
| WAV técnicos registrados/importados por hash; la UI actual no guarda voces | `media/<sha256>.wav` y tabla `media` | Sí | Perfil elimina archivo y metadatos; hashes mínimos impiden reimportación conocida |
| Captura explícita de micro y referencia para reproducción; al reproducir/grabar | Windows `ephemeral/recording.wav`, `reference.wav`; Android `cacheDir/b13-audio` | No | Cancelar/suspender/cerrar los elimina; startup recupera restos. Perfil cancela audio y limpia estos temporales; no hay botón de guardado de grabaciones |
| Consulta B22 y borradores/turnos B23 | Solo RAM de UI | No | Cerrar descarta; purga del perfil desmonta pantallas y limpia borradores. Sin promesa sobre RAM/portapapeles |
| Catálogo B20 y metadatos/autoridad editorial; importación original local | `content-catalog`, recursos temporales `euskera-personal-*`; banco `reserved-assessments` independiente | No | Se conservan: son contenido, no respuestas del perfil. No se toca material original del usuario |
| Instantánea SQLite completa antes de migrar | `pre_migration_<UUID>.sqlite` y posibles sidecars internos | No | Toda eliminación de producto B27 retira estas copias internas completas: pueden conservar el texto eliminado. No restaura una copia sensible como rollback automático |
| Temporal de exportación/importación y diario de medios B16 | Android `cacheDir/(export-|import-|.b16-)<UUID>.zip`; diario de importación interno solo con hashes | No como caché | Cachés ZIP conocidas se retiran al arrancar y al borrar perfil; el diario B16 recupera medios no confirmados. Un documento SAF parcial o ZIP externo sigue en su destino |
| Plan de limpieza B27 | `.b27-cleanup.json`, ID de operación y rutas internas permitidas sin contenido | No | Se retira tras completar archivos/checkpoint/VACUUM; si falla, queda pendiente y se reintenta antes de abrir el perfil |
| Marcas de borrado | Tombstones técnicos/B26 y `private_data_erased` b27-1 en `learning_events` | Sí | Se conservan UUIDs de eventos retirados y hashes de identidad/medios; ningún original, nota, audio o traza. Envoltorio B10 mínimo compatible. Un perfil vacío con solo ZIP anterior no puede conocer el futuro |
| Gateway B21 (solo si se ejecuta por separado) | `%LOCALAPPDATA%/EuskeraGatewayB21/authority.dpapi`; cliente en su archivo DPAPI; usuario Windows | No | Fuera del perfil educativo: revocar con consola B21 y gestionar esos archivos por separado. B27 no lo arranca ni expone |
| ZIP/SQLite manuales, papelera, historial navegador y copias del sistema | Destino elegido, fuera de inventario de la app | Son copias | El usuario debe eliminarlos y revisar sus respaldos en ese destino. No se buscan ni borran archivos arbitrarios |

Sin telemetría ni nuevas solicitudes de red. Abrir una fuente B22 es voluntario, con URL fija y sin respuestas/consultas concatenadas. Logs de producto sin texto personal: errores fijos sin interpolar excepciones de SQLite/audio/proveedores. `--probe` informa solo recuentos, incluso tras guardar; las respuestas no se imprimen. Logs de pruebas no son una exportación de datos: las nuevas canarias se generan en ejecución y sus aserciones usan códigos fijos.

## Contrato de eliminación y recuperación

No cambia el esquema físico SQLite 4, ZIP2/snapshot3 ni el sobre B10. Se usa un evento local estricto `private_data_erased` (`version=b27-1`, `learning_ids`, `media_hashes`, lotes de hasta 200 IDs). B16 lo transporta como evento opaco; B27 valida su significado. Una app anterior puede conservar el evento, pero no aplica esta nueva protección: usar B27 para restaurar perfiles borrados. No se amplía la allowlist LAN de B26.

Antes de la transacción se sincroniza un plan de limpieza con ID sin payload personal. El commit elimina datos y proyecciones, mantiene tombstones terminales B26, registra IDs/hash de lo retirado y renueva origen/revoca pares locales para poder retirar el diario inmutable con texto. Solo esta operación explícita suspende los triggers append-only de borrado, dentro de la misma transacción; fallo antes del commit revierte datos, identidad y triggers y conserva archivos. Los originales técnicos ya retirados se sustituyen por sus tombstones mínimos compatibles.

Después del commit se eliminan únicamente archivos propios permitidos, se exige `wal_checkpoint(TRUNCATE)` sin lectores ocupados, `VACUUM`, nuevo checkpoint truncado e integridad/FK. `secure_delete=ON` se aplica a la conexión. Un fallo de archivo o lector ocupado impide afirmar finalización: el plan permanece y startup termina la limpieza antes de entregar el perfil. Una interrupción tras commit no revierte a una copia con texto personal. No equivale a borrado forense de SSD, RAM o copias ajenas.

El preflight y el commit B16 rechazan eventos/medios ya borrados, tarjetas con tombstone y copias con marcas contradictorias; no se escribe un cuerpo sensible en el diario B26 antes de rechazarlo. Las marcas viajan en el ZIP posterior al borrado. Se conserva restauración doble, datos no afectados y rollback B16. `EventSync.deleteCard` histórico es borrado lógico terminal; la UI B27 utiliza `PrivacyData.erase` con limpieza física de archivos accesibles, no atribuye compactación al API histórico.

## Barreras corregidas

Tab/Shift+Tab se interceptan antes de los editores para mover el foco sin insertar tabuladores en respuestas/notas; Enter conserva su función de edición. Mantienen orden de documento. La apertura/avance lleva el foco al texto del paso; enviar lo lleva a la explicación; las fuentes se pueden recorrer y la acepción de la lectura sigue disponible tras corregir, conservando el paso de procedencia. No se mueve el foco de nuevo al guardar vocabulario. Foco de botones/textos de lectura con borde de 3 dp, además de la indicación Material; selección/ayudas y mensajes se expresan en texto/semántica, con anuncios polite. Valoraciones dicen número y nombre, no solo el número.

Privacidad y confirmaciones abren con Cancelar enfocado; Escape vuelve al origen. Borrado de perfil requiere reconocer el alcance de las copias externas; tarjeta/texto tienen confirmación y retorno a un control que persiste. El diálogo y la pantalla tienen scroll; el tamaño 100/150/200 % es de sesión, respeta además la escala del sistema y no cambia ajustes globales. La fila de copia y los controles de escala se ajustan a varias líneas. Sin cambio de tema o navegación global.

Resultados reales, comandos y separación de automatización/teclado/lector/Android/emulador/Moto en [B27](../prototipo_b07n/evidencias/b27/RESULTADOS.md). G7/G8 completos y las 57 pruebas físicas B13 permanecen abiertos donde falta evidencia.

## Validación al retomar — 07/12/2026

256/256 JVM y compilación/lint Android aislados PASS. La observación de teclado detectó consumo de Tab por el editor y pérdida de foco al terminar el guardado; ambos tienen corrección puntual. El guardado solicita foco en Iniciar repaso, y abrir/revelar/valorar/aplazar el repaso tiene destinos de foco explícitos. **La última corrección de retorno de foco y su smoke todavía no están observados/ejecutados**: se dejó libre el ordenador a petición del usuario. Narrador/TalkBack/Moto y G7/G8 no se dan por aprobados. [Separación de resultados](../prototipo_b07n/evidencias/b27/RESULTADOS.md).
