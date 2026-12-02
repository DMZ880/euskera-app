# Casos manuales del prototipo

Seguimiento 0.1.1: el usuario comunica que en 0.1.0 los tonos de 5/30 s se oyen y la grabación no. No se marca la matriz física como PASS. La nueva evidencia automatizada (emulador sin audio del PC y señal sintética) está en `automaticas/N04-audio-0.1.1.json`; audibilidad y rutas/permisos reales de 0.1.1 en el Moto quedan pendientes de la nueva prueba del usuario.

Casos de audio fijados antes de su ejecución manual. No marcar PASS sin observación; anotar plataforma, fecha UTC, versión/hash, salida, dispositivo de entrada/salida y permiso. Usar voz propia voluntaria; no enviar grabaciones.

| Caso | Acción y resultado esperado | Windows | Moto |
|---|---|---|---|
| N04-01 | Abrir y no confirmar micrófono: ninguna captura | NOT_RUN | NOT_RUN |
| N04-02 | Rechazar el aviso propio: sigue texto, sin captura | NOT_RUN | NOT_RUN |
| N04-03 | Permiso SO denegado: error legible, texto disponible | NOT_RUN | NOT_RUN |
| N04-04 | Conceder y grabar 10 s; WAV PCM16 mono16k; duración ±100 ms | NOT_RUN | NOT_RUN |
| N04-05 | Revocar permiso: captura interrumpida/no reabierta automáticamente | NOT_RUN | NOT_RUN |
| N04-06 | Cancelar durante captura: detiene y borra efímero; callback antiguo no reaparece | NOT_RUN | NOT_RUN |
| N04-07 | Minimizar/segundo plano durante captura: detiene y borra efímero | NOT_RUN | NOT_RUN |
| N04-08 | Cerrar durante captura y reabrir: sin captura ni efímero retenido | NOT_RUN | NOT_RUN |
| N04-09 | Tono 5 s por altavoz; detener; duración audible ±100 ms | NOT_RUN | NOT_RUN |
| N04-10 | Tono 30 s y voz propia por auriculares, detener/cambiar de turno | NOT_RUN | NOT_RUN |
| N04-11 | 0,75/1/1,25× sin cambio intencionado de altura | NOT_RUN: Windows solo 1× | NOT_RUN: adaptador admite PlaybackParams, UI solo 1× |
| N04-12 | 100 acciones locales tras calentamiento; p95≤200 ms; registrar extremos | NOT_RUN | NOT_RUN |

La inspección de código o las duraciones calculadas de los fixtures no sustituyen a la prueba audible o a la medida de latencia. La matriz conserva los 12 escenarios por plataforma; el alcance automatizado se informa aparte.

## N01

Por plataforma: abrir, guardar texto único, cerrar normalmente y reabrir para verificar el original; repetir tres ciclos. Registrar privilegios, firma y necesidad real de red. Windows se prueba con el EXE y runtime incluido. Android exige Moto real, sin sustituirlo por emulador.

## N05

Los 12 escenarios de motor están fijados en `desktop/src/test/kotlin/eu/euskera/prototype/CoreTests.kt`, método `N05_twelveBackupScenarios`. En cada plataforma repetir el flujo visible de elegir destino, exportar, elegir origen, revisar, cancelar, confirmar e importar dos veces, además de los negativos automatizados. Android permanece NOT_RUN hasta dispositivo. Un test de motor Windows no equivale a 24/24 en las dos plataformas.
