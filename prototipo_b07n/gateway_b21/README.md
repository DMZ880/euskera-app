# B21 · gateway personal en localhost (servicio SIMULADO)

Implementación Windows local del transporte/autenticación, independiente de Kotlin/Compose y SQLite. Python **3.14.3**, solo biblioteca estándar ya disponible. No requiere instalar paquetes, GPU, Docker, firewall ni modelos. La app no lo inicia ni espera a que responda; el estudio no tiene un cliente de red en su camino crítico. B08.N favorable no aprueba B08.IA: **ningún modelo está conectado**.

Desde `prototipo_b07n`, en una terminal local interactiva:

```powershell
python gateway_b21/serve.py
```

Escucha solo `127.0.0.1:8765` (`--port 0` para efímero). No admite dirección LAN. `serve_local.py` conserva el bloque 1 reproducible: salud y procesamiento denegado incluso con un token arbitrario. Ambos son procesos opcionales; `Ctrl+C`/`salir` los apaga, sin cambiar el arranque normal de estudio `:desktop:run`.

## Emparejamiento local y acceso

1. En la consola del gateway, `emparejar`: muestra un código de **8 cifras**, un uso, **120 s**, **5 intentos globales**. No se puede abrir otra ventana antes de 120 s. El código solo se muestra ahí, sin log HTTP; el servidor rechaza entrada/salida redirigidas.
2. En otra terminal del **mismo Windows**, `python gateway_b21/client.py pair`. Introducir el código mediante entrada oculta. El cliente muestra `request_id` y `device_id`, nunca el ticket ni el token.
3. En el gateway, `pendiente`. Comparar **ambos UUID completos** con el cliente, después `confirmar <request_id>` y escribir **CONFIRMAR**. No aprobar solicitudes inesperadas. No hay endpoint HTTP de confirmación, alta de código ni administración. Hasta este paso, recoger credencial devuelve `202`, sin token.
4. El cliente recoge la credencial **una sola vez** y la guarda protegida por DPAPI del usuario Windows. `python gateway_b21/client.py access` comprueba acceso. `python gateway_b21/client.py rotate` cambia la credencial, invalida inmediatamente la anterior y guarda la nueva. `dispositivos` lista IDs y estado en el operador; `revocar <device_id>` persiste la revocación y cancela sus tareas.

Servidor: `%LOCALAPPDATA%/EuskeraGatewayB21/authority.dpapi`; cliente: `client.dpapi` en ese directorio. Overrides `--state` y `--vault` para perfiles aislados; **no usar el mismo archivo**. No pasan secretos por argumentos, URLs, variables de entorno ni logs. Solo hashes SHA-256 de tokens aleatorios de 256 bits en el estado servidor; el estado completo y la credencial cliente usan DPAPI de usuario, con integridad del SO, sin fallback en claro. Reemplazo atómico/fsync y exclusión de otra instancia sobre el mismo almacén. Revocaciones se conservan al reiniciar. Códigos, tickets y solicitudes pendientes desaparecen al apagar.

Credenciales con caducidad de **30 días**, máximo **32 IDs** (incluidos revocados, sin alta del mismo ID). Si se pierde la respuesta de rotación o falla el guardado cliente después de persistir servidor, el token viejo permanece inválido: revocar ese ID desde la consola, elegir un **nuevo archivo `--vault`** y emparejar de nuevo con otro ID. No restaurar un almacén viejo para recuperar acceso. No se borra ni resetea estado ante corrupción. Un alta aprobada pero no recogida puede dejar un ID huérfano: revocarlo. Sin renovación de sesiones ni recuperación remota.

## Contrato HTTP v1 acotado

Todas las llamadas usan Host exacto `127.0.0.1:<puerto>`, sin `Origin`; sin CORS, cookies, redirecciones, chunked, compresión ni HTTP persistente. Errores JSON estables sin reflejar entrada; respuestas `no-store`. No usar navegador para emparejar. **HTTP únicamente sobre loopback**, sin promesa de cifrado de red.

| Ruta | Autorización/resultado |
|---|---|
| `GET /v1/health` | Pública: versión, simulación, modelos no aprobados, LAN falsa y capacidades offline. Sin datos personales. |
| `POST /v1/pair/request` | JSON exacto `{code,device_id}`; consume el código, devuelve ticket secreto efímero y solicitud pendiente. |
| `POST /v1/pair/claim` | JSON exacto `{request_id,ticket}`; 202 pendiente / 200 con credencial una vez / 401 rechazada. |
| `GET /v1/access` | `Authorization: Bearer <token>`; identifica únicamente su propio dispositivo. |
| `POST /v1/credentials/rotate` | Bearer vigente; persiste token nuevo antes de responder, cancela tareas del anterior. |
| `POST /v1/jobs` | Bearer, `X-Request-Id` UUID canónico, `Content-Type: audio/wav`, longitud única; 202 tarea **simulada**. |
| `GET /v1/jobs/<UUID>` | Bearer del propietario: estado/metadatos sin audio/respuesta personal. |
| `DELETE /v1/jobs/<UUID>` | Bearer del propietario: cancelación cooperativa del temporizador simulado. |

WAV canónico con cabecera de 44 bytes, PCM16 mono 16 kHz, entre una muestra y **30 s**, **960.044 bytes** como máximo. Tamaños RIFF/data exactos, alineación y parámetros comprobados; se rechazan MP3, estéreo, otra tasa/bits, chunks extra o truncamientos. La longitud declarada se limita antes de leer el cuerpo. No hay decodificador, remuestreo ni ASR. El buffer validado se sobrescribe y no se conserva en las tareas; Python/SO pueden mantener copias temporales en memoria: no se promete borrado forense.

Ejemplo con un WAV sintético/propio autorizado: `python gateway_b21/client.py submit ruta.wav`; devuelve UUID de tarea. `status <UUID>` y `cancel <UUID>` consultan/cancelan. El servicio solo espera un temporizador y devuelve `simulated=true`, `model=null`; no transcribe ni interpreta audio.

Límites: 8 conexiones/cola 8, timeout inactivo del socket 3 s, cuerpo con plazo total **3 s**, JSON 2 KiB, una tarea simulada en estado running, 32 metadatos/60 s; UUID repetido devuelve 409 durante esa ventana (sin garantía idempotente tras reinicio). Simulación normal 50 ms, plazo de tarea 2 s, cancelación observada por el temporizador cada ≤10 ms. Son parámetros de implementación, no métricas de modelos ni garantía bajo carga. Cierre cancela y libera trabajos. Rechazo anticipado: respuesta primero, después descarta hasta 64 KiB/100 ms para evitar reset TCP de Windows; nunca se envía al simulador.

## Validación y límites pendientes

Desde `prototipo_b07n`, `./evidencias/b21/run-checks.ps1 -Block Gateway` ejecuta las pruebas reales localhost/DPAPI con datos sintéticos en temporales. Otros bloques: Windows (smoke y unidad B20), Regression (JUnit existente), Android (compilación/lint), All. Salidas nuevas en `build/reports/b21`; evidencia conservada en [B21](../evidencias/b21/RESULTADOS.md).

Backend pequeño de infraestructura personal, **sin aceptación para exposición de red ni servicio público**. `http.server` ofrece controles básicos; la implementación añade límites y rechazo de orígenes, pero no sustituye un servidor/canal auditado para LAN. [Python 3.14](https://docs.python.org/3.14/library/http.server.html). DPAPI vincula la protección al usuario/SO; no protege frente al usuario administrador, malware de la misma sesión, inspección de memoria, reloj alterado, borrado o restauración maliciosa de archivos antiguos. [Contrato Microsoft DPAPI](https://learn.microsoft.com/en-us/windows/win32/api/dpapi/nf-dpapi-cryptprotectdata).

**LAN deshabilitada y no validada**: antes de ampliar harán falta TLS, identidad/pinning, rechazo de certificados incorrectos y ensayo real PC/móvil. **No hay cliente Android, Keystore ni ejecución Moto**; compilar la app compartida no comprueba autenticación móvil. Pruebas de confirmación llaman al método local como operador de test; no equivalen a una sesión manual con un humano. No hay tutor, conversación, ASR/TTS, sincronización/R14 completa, acceso al banco reservado, cambio de modelo ni piloto de cuatro semanas B20 iniciado.
