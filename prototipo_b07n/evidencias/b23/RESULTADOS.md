# B23 · Resultados y límites · 06/12/2026

Entrega **Práctica guiada por turnos** por texto, sin conversación generativa/voz ni cierre G5/R12. [Contrato/uso](../../../documentacion_tecnica/B23_PRACTICA_POR_TURNOS.md). Copia/rama/HEAD iniciales verificados, árbol inicialmente limpio; [estado inicial](ESTADO_INICIAL.json). Sin fetch/cambio de copia/commit/push/PR/merge.

## Primer recorrido útil y reanudación

PASS en Windows normal con catálogo B20 de producto, perfil temporal y cuatro respuestas distintas, contexto completo y ayuda B22 al final de sesión. Checkpoint real `2026-12-06T01:33:59.773083200Z`. [Log y comando](PRIMER_RECORRIDO.txt), [proceso](PRIMER_WINDOWS.txt), [resultado](PRIMER_RESULTADO.txt), [reanudación guardada tras el recorrido](REANUDAR.md). Sin proveedor ni UI/autoridad sustituidos; no se abrió navegador en First.

## Pruebas JVM

**211/211 PASS** (202 previas + 9 B23), JUnit directo existente con las mismas clases/dependencias locales; tiempo observado 127,231 s, bloque `BUILD SUCCESSFUL in 2m 30s`. Comando: `./evidencias/b23/run-checks.ps1 -Block Regression`; [salida completa](REGRESION.txt). Sin sustituir el motor, deshabilitar pruebas o atribuir PASS al worker estándar no ejecutado.

9/9 nuevas también pasaron antes del primer recorrido: [salida Unit](UNIT.txt). Cubren originales/Unicode/espacios y límites, cuatro objetivos distintos, elecciones explícitas, propuestas independientes del significado, ayuda SESSION/TURN/NONE, duplicados/acciones antiguas, cancelación/reinicio con UUID distinto y consulta B22 sin ampliar su cobertura. Son pruebas técnicas; no evaluación lingüística ni G5.

Después de la regresión se recompila/verifica B23 Windows con los últimos ajustes exclusivos de UI (autorrevisión explícita al terminar y no borrar un borrador nuevo por un evento antiguo rechazado). **PASS final**, `BUILD SUCCESSFUL in 1m 13s`, con esos ajustes compilados: [comando/salida](B23_WINDOWS_FINAL.txt), [proceso y aserciones](B23_WINDOWS_PROCESO.txt). Se conserva aparte el bloque Windows completo anterior y su resultado.

## Windows, gateway y cancelación

Primer Windows ampliado B23 PASS para SESSION/TURN/NONE, cancelar borrador/consulta y reabrir sin texto/ayuda antigua; [log](B23_PRIMER_WINDOWS_AMPLIADO.txt). Ese bloque agregado FALLÓ después en B22 al abrir la fuente por restricción sandbox: fallback con URL copiable observado, sin falsificar PASS. [Salida fallida conservada](WINDOWS_FALLO_SANDBOX.txt), [proceso B22](B22_FALLO_SANDBOX.txt). Repetición con escritorio normal **PASS, salida 0** (`BUILD SUCCESSFUL in 3m 5s`): [salida completa](WINDOWS.txt). B23, B22 con handler real de navegador, smoke íntegro con su negativo esperado y B20 en tres JVMs terminan correctamente. [B23](WINDOWS_B23_result.txt), [B22](WINDOWS_B22_result.txt), [B20](WINDOWS_B20_result.txt), [smoke](WINDOWS_SMOKE_result.txt), [negativo esperado](SMOKE_NEGATIVO_ESPERADO.txt).

| Comportamiento | Resultado observado |
|---|---|
| Respuestas propias variadas | Cuatro envíos distintos aceptados como texto sin evaluar; no se exige frase exacta |
| Contexto | Todos los originales anteriores siguen visibles, con situación/objetivo y selección de consignas |
| Ayuda por defecto SESSION | Ausente antes de completar; B22/fuentes disponibles al terminar |
| Ayuda TURN | Disponible tras cada envío y retirada al avanzar, con consulta nueva sin resultados del paso anterior |
| Ayuda NONE | Ausente durante todos los pasos y también al terminar |
| Cancelar borrador | Reabrir en turno 1, campo vacío, sin transcripción ni consulta antiguas |
| Cancelar con consulta abierta | Retira ficha y originales; nueva sesión sin ayuda o resultados antiguos |
| Continuar B20 | Conserva paso original; abrir B23 marca conservadoramente con ayudas el intento B20 activo |
| B22 después de B23 | Consulta normal supported con fuentes; cierre limpio |
| Audio B23 | No existe captura, síntesis, reproducción ni cola de audio de turnos; carpeta efímera sin archivos en perfil de prueba |
| Persistencia B23 | Sin eventos nuevos atribuibles a los turnos; en el recorrido ampliado solo los tres checkpoints B20 explícitamente avanzados |

**Incidencia histórica conservada:** el smoke imprime `connection is closed` en un refresco asíncrono de `ReviewPanel` al cerrar un Store, ya registrado en B21/B22. Las aserciones/procesos del harness y el bloque terminan con su resultado esperado. No se suprime ni se corrige fuera de alcance. El `REOPEN_CARD` de la sesión negativa es deliberado, y debe fallar para que el smoke pase.

Los tokens/estados rechazando acciones antiguas son pruebas técnicas de dominio local, no una prueba con modelo ni medición audible. No hay un sustituto de proveedor en los recorridos Windows. [Archivos anteriores conservados sin cambios](ALCANCE_CONSERVADO.json): reproductor/grabadora, B22 y verificadores Windows existentes; matriz física B13 intacta.

Gateway sin arrancar; no listener 8765 observado con netstat. Sin cliente de proveedor en B23 y sin ASR/TTS/audio/micro; [comprobación](PUERTO_B21.txt). Desconexión a mitad de turno, recuperación por texto y reconexión de proveedor: NO APLICABLE a este producto sin proveedor, NOT_RUN para cascada real. No se inventa una prueba real a partir de sustituto.

## Android y pruebas físicas

**PASS**, salida 0, `BUILD SUCCESSFUL in 1m 34s`: `./evidencias/b23/run-checks.ps1 -Block Android` ejecuta `assembleDebug`, `compileDebugAndroidTestKotlin` y `lintDebug`. [Salida](ANDROID.txt), [informe lint](LINT_ANDROID.txt). Lint: 0 errores, 5 advertencias y 3 sugerencias. Se conserva el aviso del entorno sobre métricas sin acceso a `.android` y las advertencias del informe; no se modifican permisos ni se afirma ausencia global de advertencias. No se instala ni se ejecuta APK/instrumentación. Ejecución Android/Moto NOT_RUN, 57 casos físicos B13 NOT_RUN; no se cambia su matriz. G5/B06/B08.IA/R12 pendientes, sin B24/sync/rediseño/piloto B20.


## Inspección visual y cierre

**PASS** observación adicional del `:desktop:run` normal con perfil aislado: configuración legible, foco/edición/envío reales, primer original visible en segundo turno, consignas distintas, ayuda final de sesión, Escape y cierre por X. [Observación y límites](OBSERVACION_WINDOWS.md), [lanzamiento/cierre](VISUAL_WINDOWS.txt). El primer arranque visual bloqueado por la caché Skiko en sandbox se conserva [aquí](VISUAL_FALLO_SANDBOX.txt); el mismo código fuera de esa restricción pasa, sin cambiar ajustes ni sustituir UI.

Todos los builds usan Gradle offline y cachés/herramientas ya disponibles. Sin instalaciones globales, descargas de pesos o servicios de inferencia remotos. No se arrancó B21; netstat final sigue sin listener 8765. Abrir la fuente B22 en la regresión Windows es la única salida voluntaria al navegador, mediante URL fija sin respuesta del alumno. No se afirma desconexión física.

La integridad se registra en [INTEGRIDAD](INTEGRIDAD.json), el [árbol final](ARBOL_FINAL.txt), [estado final](ESTADO_FINAL.json) y el [resumen de comprobaciones](COMPROBACIONES_B23.json). `git diff --check` pasa. Ningún commit nuevo: rama preparada y HEAD inicial conservados. No fetch, cambio de copia, push, PR ni merge.

Consignas nuevas originales españolas para este encargo privado; no son nuevas explicaciones lingüísticas eu ni material de curso aprobado. Catálogo B20, fuentes/permiso B22 y 57 casos físicos B13 conservados. Sin errores confirmados B24, sync, rediseño, piloto o evaluación de eficacia/nivel. **B06/B08.IA/G5/R12 permanecen abiertos**. Reconexión con proveedor real y cancelación audible NOT_RUN; no se presentan acciones antiguas de un fixture de dominio como evidencia integrada.
