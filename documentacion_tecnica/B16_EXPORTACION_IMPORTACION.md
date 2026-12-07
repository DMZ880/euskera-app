# B16: exportación e importación local

Para el recorrido de usuario con los nombres de botones y selectores actuales, consulta [Hacer una copia](GUIA_INSTALACION_PRIMER_USO_COPIAS.md#5-hacer-una-copia-b16) y [Restaurar y comprobar](GUIA_INSTALACION_PRIMER_USO_COPIAS.md#6-restaurar-y-comprobar). La guía distingue respaldo de datos y catálogo autorizado; este documento conserva el contrato técnico y los resultados históricos.

## Extensión B26 · 06/12/2026

B16 sigue siendo una copia manual, sin fusión de historiales ni transporte de sincronización. SQLite física actual 4; ZIP2 conserva **schema_version=3 como contrato del snapshot lógico portátil** (las tablas nuevas de identidad/diario/pares/cursores quedan fuera). Sobre B10 v1/proyección v1 sin cambio de versión. Conserva marcador replay_version=b26-1 y tombstones vocabulary_deleted en learning.jsonl. Referencias de repaso a tarjeta terminalmente borrada son históricas válidas; una copia anterior al borrado se rechaza íntegra en un destino que ya conoce el tombstone. Copia posterior conserva esa protección al restaurarse en perfil nuevo. Lector anterior puede rechazar nueva proyección/referencia: usar la versión B26 para interpretar esa semántica. Lector v1 y límites B16 intactos. [Detalle, límites de copia antigua y migración](B26_SYNC_EVENTOS.md), [regresión observada](../prototipo_b07n/evidencias/b26/RESULTADOS.md).

05/12/2026, Europe/Madrid. Rama `p1/b16-exportacion-importacion`, base exacta
`d5c3e9d17300887bd4992dbaa14e7f2d71f17e8e`, merge B15. Ruta verificada:
`C:/Users/USUARIO/Documents/Euskera/EUSKERA_PAQUETE_REVISADO_CODEX`. HEAD coincidía,
árbol inicialmente limpio; no fetch repetido, cambio de copia ni recreación de rama.
Sin push, PR ni merge. La autorización expresa B16 prevalece sobre la restricción
documental histórica de AGENTS.

Implementación de respaldo **personal**, sin red, cuenta, sincronización, IA,
optimización FSRS, B17 ni cambios de reproductor/grabadora. Pilotos A1 B09/B12
permanecen en cuarentena; **57 casos físicos B13 NOT_RUN**.

## Contrato de formato

ZIP UTF-8. `format_version=2` identifica el contrato portátil; `schema_version=3`
identifica la SQLite fuente, **no la versión del ZIP ni de los eventos**. Evento B10
v1, cuerpos B12 1.0.0, proyección B10 v1 y configuración FSRS conservan sus propias
versiones. Solo se admiten las parejas ZIP1/SQLite1 y ZIP2/SQLite3; versiones futuras
del paquete/esquema se rechazan antes de escribir. No hay SQL ni BD ejecutables dentro
del ZIP. En v1, `schema_version=1` mantiene el significado técnico histórico del subconjunto; no describe toda la BD actual desde la que se exportó. Una SQLite copiada sin sus medios externos no se presenta como copia portátil.

El manifiesto conserva exactamente las claves v1: `format_version`, `schema_version`,
`profile_id`, `profile_epoch`, `export_id`, `created_at`, `files`. Cada elemento de
`files` declara `path`, `bytes` y `sha256` de un archivo distinto del manifiesto.
Inventario y archivos deben coincidir exactamente. Perfil namespace técnico `PROFILE`
y epoch 1; restaurar en otro perfil significa **otro directorio local/instalación**,
sin remapear identidades ni fusionar cuentas ajenas. La aplicación todavía no tiene
gestor de múltiples cuentas.

| Archivo v2 obligatorio | Contenido |
|---|---|
| `events.jsonl` | Eventos técnicos B07.N, digest original y marca de redacción; conserva borrados/tombstones. No se convierten en eventos educativos. |
| `learning.jsonl` | Un `{event,digest}` por evento B10/B12/B15; sobre y payload completos, original, contexto/traza de evaluación, checkpoint, productores, UUID, relojes y fechas originales. SHA del JSON canónico del evento. |
| `cards.jsonl` | Un objeto por tarjeta, claves exactas de `ProductBackup.CARD_COLUMNS`: UUID, origen/versiones/huella, forma, lema, acepción, categoría/contexto y frase/nota personal exactas. Opcionales B14 codificados como cadena vacía, igual que SQLite. |
| `review.json` | Proyección de comprobación: progreso B10, memoria FSRS completa (estabilidad, dificultad, última fecha, próxima fecha, intervalo, repasos/olvidos), pausa, aplazamiento, bloqueos/incidencias. Se exige igualdad con replay determinista del historial; no se usa el reloj actual. |
| `media.json` | Inventario `{sha256,bytes}` de todos los medios registrados en la tabla `media`. Debe corresponder exactamente a los WAV presentes. |
| `media/<sha256>.wav` | Bytes íntegros por hash, perfil WAV validado por `Wav.durationMs`. Incluye los tonos guardados de N05; medio ausente, cambiado o no admitido bloquea la exportación completa. |
| `preferences.json` | Preferencias implementadas fijas `locale=es`, `timezone=Europe/Madrid`. Límite/cola de sesión y estado de pantalla no son preferencias persistidas. |
| `content.json` | Referencia fija del fixture técnico B07.N, igual que v1; no contiene un curso ni una aprobación editorial. |

`parameters_version` conserva el JSON íntegro de FSRS, pesos/retención/modalidad/zona
y versión del algoritmo en los eventos originales. El replay usa sus instantes
históricos, sin desplazar vencimientos al importar. La proyección exportada detecta
incompatibilidades; historias FSRS desconocidas conservadas por B15 siguen bloqueadas,
con recuento en la previsualización, sin inventar memoria. Las referencias B15 a
tarjetas deben resolverse dentro del paquete. Las referencias históricas a contenido
curricular se conservan aunque ese contenido no esté instalado.

Excluidos: SQLite/WAL/SHM brutos, copias premigración, catálogo curricular y sus medios,
libros, piloto en cuarentena, registros de autoridad/revisores/consentimiento, modelos,
claves, credenciales, cachés y audio efímero B13. No existe guardado de voz personal en
la biblioteca actual. Los medios respaldados son los registrados bajo el contrato
técnico local `media`, no archivos encontrados recursivamente en el equipo.
Las tarjetas conservan su instantánea histórica personal, no redistribuyen paquetes
de curso ni otorgan permisos a terceros. La copia es para restauración privada; no es
un formato para publicar contenido curricular.

El destino conserva progreso e historial aun sin catálogo. Para volver a mostrar las
fuentes o estudiar una lección, debe instalarse por separado la misma versión autorizada
y renovarse su admisión externa B12. Importar un backup nunca crea aprobaciones ni
habilita el piloto. El smoke instala su fixture hipotético de test por separado.

## Límites, validación y compatibilidad v1

Se mantienen 16 MiB de ZIP y total descomprimido, 4 MiB por archivo, 100 entradas,
ratio máximo 100:1; hasta 1.000 eventos técnicos, 1.000 educativos y 1.000 tarjetas.
Líneas educativas/tarjetas hasta 64 KiB, técnicas hasta 16 KiB, manifiesto hasta 1 MiB;
parser estricto, claves JSON duplicadas rechazadas, profundidad 12 y arrays hasta 2.000.
Ante exceso se rechaza la copia, nunca se trunca ni se omite una parte para aparentar éxito.

Allowlist exacta; se rechazan rutas relativas/absolutas ajenas, ADS, colisiones de
nombres, directorios, symlinks/reparse ZIP y archivos especiales, entradas duplicadas,
ZIP cifrado, tamaños/hashes incorrectos e inventarios incompletos. No se extrae a rutas
aportadas por el ZIP: solo bytes en memoria y nombres locales generados/hash validados.
Se verifican referencias, UUID y unicidad de identidad B14. Fuente ausente en B15 se
rechaza; referencias históricas B10 incompletas continúan con sus incidencias originales.

El lector v1 sigue admitiendo exactamente el ZIP técnico anterior y únicamente importa
sus eventos/borrados y medios seleccionados. No inventa intentos B10, checkpoints,
tarjetas ni repasos. Su descripción advierte que es un subconjunto, incluso si se
importa en un perfil que ya tiene datos de producto. `Backup.export` permanece como
exportador técnico para regresión; la UI Windows/Android usa `ProductBackup.export` v2.
N05 y las evidencias históricas no se reescriben.

## Transacción y conflictos

Lectura/validación completa antes de modificar el destino. La confirmación muestra
contenido, falta de cifrado/firma/catálogo y conflictos encontrados en una comprobación
de solo lectura. Se repite la comprobación bajo `BEGIN IMMEDIATE` al restaurar.

- UUID idéntico y cuerpo idéntico: no-op. Doble importación sin cambios locales produce
  **cero escrituras** verificadas con `total_changes()`, además de no duplicar filas.
- UUID de evento/tarjeta con datos diferentes: rechazo de toda la importación.
  También se rechaza una identidad B14 equivalente con UUID diferente; nunca se
  cambia el ID ni se sobrescriben frase/nota personales.
- Historial local de una tarjeta ya repasada diferente al entrante: conflicto,
  incluidos eventos adicionales con IDs distintos. No es una fusión ni una
  sincronización. Usar un perfil vacío o una copia correspondiente al destino.
- Los borrados técnicos locales dominan copias antiguas, como en N05. En otro equipo
  no se pueden conocer borrados posteriores a la copia: aviso antes de confirmar.

Inserción de tarjetas, log, proyección, eventos técnicos y metadatos de medios en una
sola transacción de la conexión abierta. No se anidan repositorios transaccionales ni
se sustituye el archivo SQLite abierto. Nuevo WAV: staging local, escritura y `fsync`,
renombrado, registro SQL; ante excepción/cancelación se revierte SQL y se eliminan
solo los archivos nuevos de esta operación. Archivo previo siempre intacto; medio
previo registrado pero ausente o con contenido distinto es conflicto, no reparación.

Un journal local privado `.b16-import-<uuid>.json`, publicado íntegro antes del primer
medio, permite recuperar restos al abrir: hashes confirmados en SQLite se conservan,
los no confirmados se eliminan tras verificar ruta/hash. Temporales `.b16-<uuid>.tmp`
se recogen al abrir. Se prueba recuperación de artefactos simulados antes/después de
commit; no se declara un corte eléctrico físico. No se garantiza concurrencia con
otros procesos/escritores externos sobre el mismo perfil ni durabilidad del hardware.

Exportación: snapshot lógico bajo el bloqueo/transacción del Store, ZIP temporal,
autovalidación con el lector público y publicación mediante `File.renameTo` a un
**archivo nuevo** del mismo directorio. Un destino existente se rechaza con mensaje,
sin borrarlo; se debe seleccionar otro nombre. Así se elimina NIO `Files.move/toPath`
API26 de `Backup.kt` manteniendo minSdk23 y sin supresiones de lint.

## Interfaz y privacidad

Se reutilizan los botones y flujo de selección explícita: FileDialog Windows;
CreateDocument/OpenDocument (SAF) Android. Vista previa y confirmación; incompatible
con destino deshabilita confirmar. Tras éxito se recargan paneles de lección/tarjeta/
repaso desde SQLite, sin reiniciar la app. Sin red ni logs de respuestas/notas/audio.

**ZIP sin cifrar y sin firma. Hash = integridad, no autenticidad ni privacidad.**
Los datos siguen siendo privados y las copias externas no se borran desde el perfil.
Una selección SAF de proveedor remoto queda bajo el control explícito del usuario;
la app no hace peticiones de red ni selecciona un servicio remoto automáticamente.
No se garantiza escritura atómica en un DocumentProvider externo: se prepara primero
un ZIP válido en cache, se copia al URI elegido y solo se informa éxito tras cerrar
la salida; un fallo del proveedor puede dejar un documento parcial que el lector rechazará.

## Validación reproducible

[Resultados y comandos reales](../prototipo_b07n/evidencias/b16/RESULTADOS.md).
`BackupScenarios` comparte fixtures entre JUnit Windows y modo `b16` de instrumentación
Android. No abre datos del usuario. `BackupTests` se descubre por el CI existente.
El smoke conserva sus aserciones y fallo negativo y amplía a exportar → importar
dos veces en directorio vacío → reabrir en otra JVM → comprobar desde UI progreso,
tarjeta, frase y próxima fecha exacta de B15.

Solo el selector de archivos del smoke tiene una elección determinista inyectada
(`portable.zip` dentro del temporal). El FilePort, IO, codec, vista previa, confirmación,
transacción y paneles son los de producto. No se automatiza el diálogo nativo de Windows
ni se usa una copia SQLite o una aserción SQL para aprobar el recorrido positivo.
Android/SAF, API23–25 en dispositivo, Moto, desconexión física y lector/foco completo
se informan por separado; compilar y lint no acreditan ejecutarlos.

## Compatibilidad B17 — 05/12/2026

B17 no modifica el formato ni las tablas. El campo opcional B10 `assistance` viaja en el payload íntegro de `learning.jsonl`; no hay proyección persistente nueva que pueda omitirse. Foco/vista del plan son de sesión, indicado en UI. Prueba B17 compara eventos y plan a fecha fija después de dos importaciones y reapertura; sin contenido admitido preserva historia y no habilita pilotos. Smoke Windows conserva restauración previa y comprueba la recomendación reconstruida. [Evidencia B17](../prototipo_b07n/evidencias/b17/RESULTADOS.md).

## Compatibilidad B18

El ZIP v2 preserva eventos mínimos assessment_exposed/assessment_result con version=b18-1; no transporta preguntas, respuestas reservadas, claves, rúbricas, traceJson ni audios del banco. Allowlist estricta en lector/escritor; datos extra B18 se rechazan incluso con hashes actualizados. La autoridad/banco se reinstalan por separado; sin ellos historia visible pero no admisible. [Contrato B18](B18_EVALUACIONES_RESERVADAS.md).

## Compatibilidad B19 — 05/12/2026

ZIP v2 conserva intervalos de actividad y retiradas b19-1 en learning.jsonl, con allowlist estricta, sin nuevos archivos/cachés/DDL ni material reservado. Lectura de copias anteriores sin B19 intacta; medición histórica desconocida. Doble restore/reapertura a fecha fija conserva métricas y retiradas; banco/autoridad siguen fuera. Se mantiene límite de 1.000 eventos educativos por copia, sin truncado silencioso: los intervalos agregados consumen esa capacidad. [Contrato y pruebas B19](B19_PANEL_PROGRESO.md).
