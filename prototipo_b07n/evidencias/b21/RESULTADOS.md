# B21 · gateway personal y autenticación en localhost

05/12/2026, Europe/Madrid. **Implementado y comprobado en Windows/localhost con servicio SIMULADO.** No es integración/aprobación de modelos ni aceptación móvil/LAN. [Uso y contrato completo](../../gateway_b21/README.md), [punto de reanudación](REANUDAR.md), [registro estructurado](COMPROBACIONES_B21.json).

Copia `C:/Users/USUARIO/Documents/Euskera/EUSKERA_PAQUETE_REVISADO_CODEX`, rama `p3/b21-gateway-personal`. Inicio: árbol limpio y HEAD exactamente `227f34a95d506193fef2f9b98fee9d3020a04677`; `git merge-base --is-ancestor <SHA> HEAD` devolvió 0. No fetch, cambio de rama/copia, recreación, commit, push, PR ni merge. No se abrió la BD personal ni se cambió firewall. Se preservaron originales/materiales/recursos B20 y todas las aserciones/fallo controlado del smoke.

## Contratos y alcance

Leídos AGENTS, B21/B08.N/B08.IA/B10 de BACKLOG, R09/R14/NF03, ARCHITECTURE, SECURITY_AND_PRIVACY, AI_AND_VOICE y TESTING; también handoff, informe, pedagogía, decisiones y evidencia B20. El encargo expreso autoriza desarrollar B21 pese a límites históricos de autoría documental/B20; no concede permiso editorial ni aprobación IA. B08.N favorable con alcance reducido y B10 están disponibles. **B08.IA no tiene decisión aprobatoria de modelos.** Solo temporizador de simulación, sin pesos/runtime, tutor, conversación, ASR/TTS, sincronización ni acceso a datos educativos. La unidad B20 conserva `source_checked_personal`; no se inicia el piloto de cuatro semanas.

## Bloque 1 cerrado antes de autenticación

`transport.py` + `serve_local.py`: loopback literal obligatorio, salud con identificación `simulated`, procesamiento deny-all, validador WAV y tareas simuladas con timeout/cancelación/cuotas. **6/6 PASS** en [BLOQUE1_TRANSPORTE_LOCALHOST](BLOQUE1_TRANSPORTE_LOCALHOST.txt), HTTP real. Se comprueba socket cerrado y conexión no disponible tras apagado. Windows puede devolver timeout TCP en lugar de rechazo inmediato; ambas respuestas significan ausencia de servicio, con socket local cerrado verificado.

Después de terminar esos servidores de prueba se ejecutaron los dos recorridos Windows, **sin gateway en funcionamiento** y antes de escribir autenticación: [log íntegro](BLOQUE1_WINDOWS.txt), salida 0, `BUILD SUCCESSFUL in 2m 22s`. [Smoke](BLOQUE1_SMOKE_result.txt): vocabulario, FSRS, respaldo/restauración/reapertura y mismo fallo controlado. [Unidad B20](BLOQUE1_PERSONAL_result.txt): `main` normal, contenido real de producto, primera sesión y dos reaperturas en JVMs nuevas con progreso conservado. Se guardó `REANUDAR.md` con este resultado antes de continuar al bloque 2. El lanzador deny-all se conserva para repetirlo.

## Bloque 2 y comprobación final

Código de 8 cifras, un uso/120 s/5 intentos globales, comparación de UUIDs y confirmación local explícita, ticket de recogida único, token de 256 bits por dispositivo/caducidad 30 días. Rotación/revocación persistidas antes de confirmar éxito y cancelación de sus trabajos. DPAPI **nativo Windows** para estado servidor y vault cliente, servidor solo con hashes de token, reemplazo atómico/fsync/bloqueo de instancia y fallo cerrado. Consola administrativa rechaza redirección; sin endpoint de aprobación remota. [Implementación](../../gateway_b21/README.md).

| Comprobación | Resultado observado |
|---|---|
| Gateway con HTTP localhost, DPAPI y cliente Windows de referencia | **PASS 20/20**; [FINAL_GATEWAY](FINAL_GATEWAY.txt), sin ResourceWarning |
| Credencial/código | Acceso válido tras acción local; 202 sin token antes de confirmar; rechazo sin credencial, código caducado/reutilizado/agotado/concurrente, ticket incorrecto, doble recogida y pending caducado |
| Rotación/revocación/reinicio | Token anterior 401, token nuevo válido, revocado 401 e incapaz de rotar; otro dispositivo sigue válido. Proceso Python nuevo abre DPAPI y servidor localhost nuevo: estados **401/401/200** para anterior/revocado/otro activo |
| Persistencia segura/fallos | Roundtrip DPAPI/vault cliente real, corrupción y segunda instancia rechazadas; fallo de write/replace no se anuncia como éxito ni modifica estado válido; ningún temporal en claro |
| Audio/HTTP antes de simulación | Máximo 30 s/960.044 bytes aceptado; exceso anunciado rechazado antes de leer; parámetros/tamaños WAV, compresión y Content-Type duplicado/ajeno rechazados; chunked/longitud duplicada y cuerpo detenido rechazados; sin trabajos creados por entradas inválidas |
| Cuotas/timeout/cancelación | Un running/32 metadatos/8 conexiones por implementación; pruebas de busy, UUID reutilizado, timeout simulado, cancelación HTTP, aislamiento entre propietarios y revocación de tarea |
| Privacidad | Sin logging HTTP; captura stdout/stderr vacía en prueba sensible; códigos/tickets/tokens/audio/respuesta sintética ausentes del estado descifrado (solo hashes/ID/caducidad/revocación). Asserts no imprimen secretos al fallar |
| Regresión JVM Windows | **PASS 190/190**, lanzador JUnit directo existente sobre fuentes actuales; no atribuido al worker `:desktop:test`. [FINAL](FINAL.txt) |
| Smoke Windows final | **PASS**, todas las aserciones previas y fallo controlado de tarjeta ausente conservados; añade `B21_OFFLINE_CORE`. [Resumen](FINAL_SMOKE_result.txt) |
| Unidad B20 Windows final | **PASS**, tres JVMs mediante `main` normal, explicación/fuentes visibles, pendientes sin falsa nota, progreso al reabrir; aviso offline comprobado. [Resumen](FINAL_PERSONAL_result.txt) |
| Android | **PASS de compilación** `assembleDebug` y `compileDebugAndroidTestKotlin`; lint PASS, [informe](LINT_ANDROID.txt). No contiene cliente B21/Keystore ni unidad personal B20 por defecto |
| Android/emulador/Moto, canal PC↔Moto | **NOT_RUN**, cero pruebas ejecutadas/ningún emparejamiento físico atribuido |
| LAN/modelos | **Deshabilitada y NO VALIDADA** / ningún modelo aprobado o conectado; no se intentó abrir interfaz externa |
| CI | Paso Windows de gateway añadido; ejecución hospedada **NOT_RUN**, sin push/PR |

`FINAL.txt`: 19 pruebas gateway de la versión anterior + 190 JVM, Windows y Android, salida 0, `BUILD SUCCESSFUL in 3m 34s`. Tras añadir prueba del cliente real y endurecer errores de formato, **la evidencia definitiva Python de las fuentes finales es `FINAL_GATEWAY.txt` (20/20)**. Fuentes Kotlin finales ya incluidas en `FINAL.txt`; cambios posteriores solo Python/documentación.

## Comandos ejecutados y reproducción

Desde `prototipo_b07n`:

```powershell
python -m unittest discover -s gateway_b21 -p test_transport.py -v
./evidencias/b13/run-checks.ps1 -Tasks @(':desktop:uiSmoke', ':desktop:personalPracticeWindows')
python -W error::ResourceWarning -m unittest discover -s gateway_b21 -v
./evidencias/b21/run-checks.ps1 -Block All
./evidencias/b21/run-checks.ps1 -Block Gateway
```

`All` usa el runner offline/lockfiles de B13/B20 para `b13RestrictedTests` con las 15 clases de B20, `uiSmoke`, `personalPracticeWindows`, `assembleDebug`, `compileDebugAndroidTestKotlin` y `lintDebug`. Logs nuevos reproducibles en `build/reports/b21`; estas copias conservadas documentan la ejecución observada. Se usó Python 3.14.3 existente, JBR21/caché Gradle existente; sin nuevas instalaciones ni descargas de modelos. Las pruebas crean sus propios perfiles/almacenes temporales y cierran los servidores.

## Incidencias y límites sin ocultar

- [Primer intento sandbox](BLOQUE1_TRANSPORTE.txt): dos pruebas puras PASS; conexiones localhost bloqueadas con WinError 10013. Repetición mediante ejecución autorizada fuera del sandbox: PASS; sin cambiar firewall/permisos remotos. En un entorno sin esta restricción basta el comando ordinario.
- [Expectativa inicial de apagado](BLOQUE1_CONEXION_CERRADA_INICIAL.txt): Windows devolvía timeout TCP; se ajustó a ausencia de conexión y socket cerrado, sin simular un servidor operativo.
- [Bloque 2 inicial](BLOQUE2_INICIAL.txt): dos errores descubiertos, fallo IO cerraba sin JSON y lectura del lock ocupado escapaba sin cerrar descriptor. Corregidos con respuesta genérica 503 y cierre/mensaje seguro de almacén ocupado.
- [Segunda ejecución](BLOQUE2_SEGUNDA.txt): reset TCP ocasional al rechazar un cuerpo sin consumir en Windows. Corregido enviando/flushing respuesta, half-close y descarte limitado posterior. [19/19 intermedio](BLOQUE2_FINAL.txt) y 20/20 final PASS. No se rebajan criterios de acceso.
- `FINAL.txt` conserva avisos/stack de descarte Compose y el fallo controlado esperado `UI_ASSERT[REOPEN_CARD]`; el runner verificó el fallo específico y terminó con salida 0. No son resultados Android ni evidencia de usuario real.

Pruebas de caducidad usan reloj monotónico inyectado; la aprobación se invoca como **operador de test local**, sin ruta HTTP administrativa. No se observó interacción humana manual en consola, micro/audio físico, instalación limpia, carga prolongada, canal seguro LAN ni Android/Keystore. No se declara cerrado G7/G8/NF03/R14 completos. Persisten los 57 casos físicos B13 y demás gates históricos. La base personal con `http.server` queda restringida a localhost; no sustituye un transporte de red auditado.

Antes de LAN: decidir/implementar TLS/identidad/pinning y probar certificado incorrecto, acceso y revocación en PC↔dispositivo real; después adaptar cliente/almacén Android Keystore y ejecutar Moto. Antes de inferencia: decisión B08.IA por modelo/licencia/calidad. Ninguna de esas ampliaciones está activada aquí. Recuperación por token perdido, límites de 32 IDs/30 días y amenazas de mismo usuario/rollback están en el contrato; no exportar/restaurar estados antiguos. **B20 sigue sin piloto iniciado.**
