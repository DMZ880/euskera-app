# B21 · punto de reanudación

05/12/2026, Europe/Madrid. Copia autorizada: `C:/Users/USUARIO/Documents/Euskera/EUSKERA_PAQUETE_REVISADO_CODEX`.
Rama `p3/b21-gateway-personal`; HEAD inicial `227f34a95d506193fef2f9b98fee9d3020a04677`, árbol inicialmente limpio, ancestro comprobado (salida 0).
Sin fetch, cambio de rama/copia, commit, push, PR ni merge.

## Bloque 1: localhost y degradación

- `gateway_b21/transport.py`: transporte opcional independiente del dominio Kotlin/SQLite. No lee catálogo, historial, banco reservado ni modelos.
- `gateway_b21/serve_local.py`: `python gateway_b21/serve_local.py`, escucha solo `127.0.0.1:8765`; `--port 0` elige puerto efímero. `--host` distinto de `127.0.0.1` falla antes de abrir socket. No hay interruptor LAN.
- `/v1/health` informa de simulación y capacidades offline. Procesamiento denegado por defecto (`DenyAll`); ningún endpoint de modelo real.
- WAV canónico PCM16 mono 16 kHz, máximo 30 s/960.044 bytes, sin metadatos ni chunks adicionales. Validación previa, sin archivos de audio; simulador de temporizador sin decodificación ni respuesta personal.
- Una tarea simulada simultánea; 32 registros de metadatos/60 s, 8 conexiones, cuerpo con plazo total de 3 s, simulación con timeout de 2 s y cancelación cooperativa. Cierre cancela tareas. Sin logging HTTP ni cuerpos.
- `BLOQUE1_TRANSPORTE_LOCALHOST.txt`: seis pruebas PASS con conexiones reales localhost. El sandbox impedía conectar (`WinError 10013`); repetidas mediante ejecución autorizada fuera del sandbox. Sin firewall ni interfaces externas. La primera expectativa de conexión rechazada se ajustó al timeout TCP de Windows, verificando también socket cerrado.
- Windows: **PASS**, salida 0, `BUILD SUCCESSFUL in 2m 22s`: `:desktop:uiSmoke` (incluye vocabulario, FSRS, restauración/reapertura y mismo fallo controlado) y `:desktop:personalPracticeWindows` (unidad real, `main` normal, tres JVMs). Servicio B21 apagado, fuentes anteriores intactas y perfiles aislados. `BLOQUE1_WINDOWS.txt`, `BLOQUE1_SMOKE_result.txt` y `BLOQUE1_PERSONAL_result.txt`.

## Antes de continuar

Bloque 1 completado y comprobado antes de editar autenticación. Se puede continuar al bloque de emparejamiento/rotación/revocación. El lanzador `serve_local.py` conserva el comportamiento deny-all reproducible.

Comandos desde `prototipo_b07n`:

```powershell
python -m unittest discover -s gateway_b21 -p test_transport.py -v
./evidencias/b13/run-checks.ps1 -Tasks @(':desktop:uiSmoke', ':desktop:personalPracticeWindows')
```

En un entorno que permita sockets, no hace falta elevar privilegios. El simulador es infraestructura de prueba explícita; B08.IA sigue sin decisión aprobatoria. B10 permanece independiente de red; R14 no queda implementado (sincronización fuera de alcance). B20 conserva práctica personal contrastada sin revisión profesional; piloto de cuatro semanas no iniciado.

## Bloque 2 completado después del punto anterior

Código de 8 cifras/120 s/5 intentos, aprobación exclusivamente en consola local y credenciales aleatorias por dispositivo implementados. DPAPI nativo Windows, reemplazo atómico, bloqueo de instancia y fallo cerrado. Rotación/revocación cancelan tareas; revocación verificada con servidor nuevo en otro proceso. Cliente de referencia guarda tokens en DPAPI, sin secretos en argumentos/logs. **20/20 gateway**, **190/190 JVM**, ambos recorridos Windows y compilación/lint Android PASS. [Comandos, incidencias y matriz](RESULTADOS.md).

Para retomar en esta misma copia/rama: verificar primero `git status`, HEAD/ancestro; no resetear cambios. Desde `prototipo_b07n`, `./evidencias/b21/run-checks.ps1 -Block Gateway` o `-Block All`. Uso local en dos terminales: `python gateway_b21/serve.py` y `python gateway_b21/client.py pair`; confirmar únicamente desde consola gateway tras comparar IDs. `serve_local.py` sigue disponible para reproducir el primer bloque deny-all.

No queda trabajo de los dos bloques Windows/localhost solicitado sin documentar. Quedan fuera de aceptación: LAN (rechazada), TLS/pinning, cliente Android/Keystore y ejecución PC↔Moto, confirmación manual humana, modelos sujetos a decisión B08.IA. No habilitar LAN ni conectar modelos al retomar sin sus contratos/decisiones y evidencia. R14/sync no implementado, B20 sin piloto iniciado. Ningún commit/push/PR/merge creado; dejar cambios revisables en el árbol.
