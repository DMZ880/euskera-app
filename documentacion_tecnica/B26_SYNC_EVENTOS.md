# B26 · motor de eventos, LAN deshabilitada

06/12/2026, Europe/Madrid. Trabajo autorizado en la copia
`C:/Users/USUARIO/Documents/Euskera/EUSKERA_PAQUETE_REVISADO_CODEX`, rama preparada
`p4/b26-sync-eventos-lan`. HEAD inicial exacto
`cde8cfce77746cc20bbd350998d6542bb6ea59d3`, árbol limpio, ancestro comprobado sin
fetch ni recreación de rama. La autorización de desarrollo B26 prevalece sobre el
límite documental histórico de AGENTS. Sin commit, push, PR ni merge.

Se implementa el **motor local compartido JVM/Android** y un recorrido reproducible
con dos directorios aislados. No hay transporte LAN, botones nuevos de conexión,
cuenta, nube, IA ni rediseño. B21 conserva su bind literal `127.0.0.1`; la app no
necesita iniciarlo para estudiar. **No es sincronización PC↔Moto**. El merge B25 no
es aceptación física: G7/G8 completos y las **57 celdas físicas B13** siguen abiertos.

## Frontera de datos

| Se intercambia en este motor | Continúa local |
|---|---|
| Intentos escritos B12/B20 con original, identidad, contexto/versiones/hash y metadatos de evaluación del contrato reconocido; checkpoints de lección | Eventos técnicos B07.N, audio/medios de cualquier clase, catálogo/curso/soluciones/rúbricas, banco y resultados reservados B18 |
| Tarjetas guardadas B14, instantánea de procedencia, frase y nota guardadas del vocabulario | Borradores y práctica efímera B23, consulta B22, actividad B19, observaciones/repasos B24, futuros tipos/versiones desconocidos |
| Valoraciones B15 y políticas pausa/reanudación/aplazamiento con configuración íntegra y fechas originales | Credenciales, claves, almacenes DPAPI/Keystore, autoridades editoriales/consentimientos, configuración de dispositivo, cola/foco/pantalla |
| Tombstones mínimos de tarjetas: UUID, hash de identidad natural, versión | Aprobación editorial o competencia: recibir metadatos nunca instala una autoridad |

Allowlist exacta también en objetos anidados de traza; no se transportan objetos
opacos ni definiciones de respuestas. `assessment_*`, trazas sin wrapper B12,
ASR/IA y entradas no reconocidas no son elegibles. Los originales de intentos y las
notas guardadas son datos personales; no se registran en los logs de pruebas.
Catálogo admitido se instala por separado en cada dispositivo. Sin él se conserva
historia, pero no se habilitan lecciones ni fuentes.

El motor captura historia preexistente elegible al preparar/recibir lotes y registra
nuevas escrituras elegibles junto al append/edición local. Los eventos locales
excluidos permanecen íntegros en la BD y en el respaldo B16 correspondiente; no se
presenta esta primera allowlist como sincronización de todo el perfil.

## Protocolo 1 y persistencia

`EventSync` recibe/devuelve bytes UTF-8 de JSON estricto (claves duplicadas,
profundidad >12, arrays >2.000 y UTF-8 inválido rechazados). Lote:

```json
{"version":1,"sender":"UUID","receiver":"UUID","operations":[
  {"version":1,"device":"UUID-origen","sequence":1,"clock":1,
   "kind":"learning o card","entity":"UUID-estable","data":{}}
]}
```

El ejemplo muestra la forma del sobre; UUID/data deben ser valores válidos completos.
Máximos: **64 operaciones, 96 KiB por operación, 256 KiB por lote**, incluidos
sobres. Los eventos educativos mantienen 64 KiB. Las tarjetas conservan 4.096
caracteres por campo y el límite de bytes del protocolo. Se devuelven más lotes
hasta agotar el prefijo pendiente; nunca se confirma una truncación como historia
completa. No se envían estados FSRS ni agregados sumables.

Identidad aleatoria de instalación persistida en `sync_identity`, independiente de
ruta, hardware o hora. La identidad histórica `LearningEvent.device_id` se conserva;
puede diferir del origen del diario al capturar una copia B16. La PK del diario es
`(device,sequence)`; cada nueva escritura incrementa secuencia y reloj Lamport
persistidos dentro de la misma transacción. Al recibir se observa el máximo lógico.
El UUID original del intento/repaso nunca se reemplaza por el del transporte.

`SyncReceipt(receiver,batchDigest,cursors)` contiene SHA-256 de los bytes recibidos
y un cursor **contiguo por origen**, reconstruido del diario confirmado. Recibir
secuencia 3 antes que 1/2 no confirma 3 como prefijo. `acknowledge` verifica lote y
destinatario, limita a prefijos conocidos y guarda posiciones crecientes por par y
origen. No hay marca de tiempo como cursor. Se pueden retransmitir operaciones de
otro origen; las identidades originales siguen intactas.

Validación completa de forma/versiones/tamaños antes de escribir; autorización
local, coherencia de reloj lógico, conflictos y relaciones con el destino se
comprueban bajo `BEGIN IMMEDIATE`. Diario, tarjetas, log educativo y proyección B10
se confirman juntos (`WAL`, `synchronous=FULL`). El recibo solo se construye después
de que COMMIT retorne. Misma PK/cuerpo es no-op; cuerpo distinto, UUID divergente,
origen clonado o fuente de tarjeta contradictoria rechazan el lote completo.
Una cancelación/excepción antes del commit revierte también los cursores derivados.
Si se pierde el acuse después del commit, reapertura y reenvío no duplican progreso.
Los cursores del emisor solo avanzan con el acuse explícito.

`authorizeLocalPeer` es una **precondición del harness local confiable**, sin
autenticación de red ni interfaz de emparejamiento. Su revocación se prueba como
control interno, sin atribuirle revocación criptográfica/TLS.

## Concurrencia y FSRS

Se conservan todos los eventos con IDs distintos. Dos valoraciones y dos intentos
offline son dos hechos, aunque tengan la misma hora. Checkpoints se reconstruyen
por el orden lógico B12 y no saltan fases. La ausencia temporal de tarjeta/intento
por entrega invertida conserva la referencia y la resuelve al recibir su dependencia.

Nuevas tarjetas creadas por `VocabularyService` usan UUID determinista del namespace
`b26-card:` + JSON canónico `[paquete,versión,forma,acepción]`. Se mantienen UUID de
tarjetas existentes. Las ediciones guardan la pareja frase/nota como una versión
atómica: gana el máximo `(clock Lamport, UUID dispositivo, secuencia)`, sin consultar
UTC. Ambas versiones quedan en el diario para auditoría; no hay UI de historial
nueva. Una edición causal posterior observa el reloj recibido y supera a ambas.
Metadatos de fuente inmutables: discrepancia se rechaza, nunca se fusiona el curso.

**Límite legado:** si dos perfiles anteriores ya guardaron la misma acepción con
UUID distintos, se rechaza todo el lote con `SYNC_LEGACY_CARD_ID_CONFLICT`. No se
remapean referencias de repaso ni se pierde una historia para aparentar éxito.
Las tarjetas nuevas comparten ID; la conciliación interactiva de dos identidades
legadas no está implementada. B16 sigue permitiendo conservar cada copia por separado.

Nuevos repasos/políticas llevan `replay_version=b26-1`. Para cada tarjeta que contiene
esa marca, `CardReviewReplay` reproduce **todo** su historial por
`(logical_time,device_id,event_id)`. La fecha efectiva para FSRS es el máximo de la
UTC original y la última fecha de memoria ya reconstruida; conserva el original
inmutable y no pierde una valoración por un reloj que retrocede. Las horas todavía
determinan días transcurridos y vencimientos: un reloj adelantado puede producir
fechas lejanas, pero no decide el ganador de conflictos. Historias sin esa marca
mantienen el replay B15 anterior para conservar copias previas. Algoritmo/pesos y
vectores FSRS 5.0 no cambian. Nunca se suman estabilidad, dificultad o contadores de
dos snapshots. Las fechas derivadas tras unir dos historiales pueden cambiar.

## Borrado y copias antiguas

`EventSync.deleteCard` emite `vocabulary_deleted`, payload exacto
`{version:b26-1,card_id,identity}`. Es terminal tanto por UUID como por hash de identidad
natural; domina edición simultánea, réplica atrasada y entrega antigua con otro UUID.
Retira la tarjeta de la tabla activa y su ganador, conserva intentos/valoraciones
históricos. No hay re-alta silenciosa de la misma acepción ni recolección de
tombstones. Borrado de intentos/lecciones no es una operación nueva de este alcance.
Se mantienen además los tombstones técnicos B07.N existentes.

El tombstone solo contiene identificadores, sin frase/nota. El diario append-only,
historial y copias externas anteriores pueden conservar texto; **no es borrado
forense**. No eliminar manualmente el diario para compactarlo: se romperían los
prefijos confirmados y la protección frente a réplicas antiguas.

Una restauración B16 anterior al borrado se rechaza íntegra si el destino conoce
el tombstone. Una copia posterior lo conserva en `learning.jsonl`, permite referencias
históricas de repaso a tarjeta borrada y vuelve a rechazar la copia antigua tras
restaurarla en un perfil nuevo. Un perfil vacío que solo posee una copia anterior
no puede conocer una eliminación futura: al reconciliar con el par actualizado el
tombstone vuelve a retirar la tarjeta y no se resucita en el par actualizado.

No clonar identidades restaurando una SQLite vieja como otro dispositivo activo:
alta local con el mismo ID se rechaza; una rama divergente de la misma secuencia
devuelve `SYNC_ORIGIN_FORK` sin sobrescritura. Una instalación nueva restaurada por
B16 obtiene identidad nueva; conserva IDs históricos y recibe los borrados conocidos.
Si se pierden todos los tombstones y solo queda una copia antigua, el sistema no
puede deducir borrados que no contiene.

## Migración y B16

SQLite física **4**: migración aditiva v3→v4 con `sync_identity`, `sync_operations`,
`sync_peers`, `sync_cursors`, `sync_card_winners`, índice primario y triggers append-only.
Pasos previos y marcador final se confirman juntos, con copia consistente previa
verificada. Fallos antes/después del DDL y tras escribir versión revierten esquema,
datos y versión; pruebas abren de nuevo y comparan datos, y comprueban la copia v3.
No hay downgrade automático; recuperación de fallo usa la copia previa aislada.

**B16 sigue siendo respaldo manual ZIP v2**, no transporte de sincronización.
Se conserva el esquema lógico portátil 3 de ese contrato y lector v1; el campo
`schema_version=3` del ZIP identifica ese snapshot lógico, ya no la SQLite física 4.
Diario, identidad, pares y cursores no viajan en B16. Sí se conservan el marcador
de replay y tombstones mínimos como eventos B10 v1. Un lector anterior que no
entienda ese replay/borrado puede rechazar la proyección o referencia faltante;
usar esta versión para esas copias, sin prometer downgrade semántico. La importación
manual continúa rechazando historiales de repaso divergentes: no se convierte en merge.

## Bloqueo exacto de LAN

`LanSync.enabled=false`; `connect()` falla de forma cerrada. No hay sockets en este
motor. B21 HTTP no se cambia ni se expone. Faltan un transporte TLS mutuo verificado,
verificación/pinning de identidad del par, emparejamiento explícito unido a esa
identidad, rechazo medido de certificados incorrectos y revocación ligada al canal,
así como cliente Android y claves/credenciales en Keystore + almacén seguro Windows.
La base DPAPI/localhost B21 no demuestra esos requisitos. No se crean secretos de
LAN en archivos de texto ni se relajan validaciones. Sin cambios globales, firewall,
permisos o dependencias nuevas. Pruebas TLS/certificado/par no autorizado por red y
revocación de transporte: **BLOCKED por ausencia del transporte**, no PASS por los
controles de peer del motor.

[Comandos, resultados reales y recorrido corto](../prototipo_b07n/evidencias/b26/RESULTADOS.md).
