# B13 — Matriz manual de audio

04/12/2026. **Todos los escenarios físicos: NOT_RUN.** No se ha conectado, instalado ni usado el Moto o un micrófono/auricular real durante B13. Los PASS JVM e históricos 0.1.1 no rellenan esta matriz. Aceptación física: BLOCKED hasta evidencia. No cambiar ajustes globales ni drivers durante la ejecución asistida de estas pruebas.

Anotar antes de cada sesión: observador, fecha/hora, commit y SHA-256 del APK/build, modelo/SO, salida/entrada y conexión de auriculares, volumen moderado y ruta mostrada por la app. Cada resultado necesita comportamiento observado y evidencia; dejar NOT_RUN lo no ejecutado. Fallo observado → FAIL; impedimento identificado → BLOCKED. No convertir una compilación en PASS físico.

| ID | Escenario y criterio observable | Windows + auriculares | Moto altavoz/micrófono | Moto + auriculares |
|---|---|---|---|---|
| M01 | Tono propio 5 y 30 s: inicio, audio audible, pausa sin reiniciar, reanudar, parar sin sonido residual. Comparar posición/tiempo real. | NOT_RUN | NOT_RUN | NOT_RUN |
| M02 | Confirmar captura en contexto; grabar 10 s de voz propia. Indicador, tiempo, nivel y entrada correctos. Escuchar archivo; no afirmar corrección de voz por ver la barra. | NOT_RUN | NOT_RUN | NOT_RUN |
| M03 | Referencia autorizada y captura alternadas; pausar ambas y borrar captura. No usar el piloto en cuarentena como referencia aprobada. | NOT_RUN | NOT_RUN | NOT_RUN |
| M04 | Denegar acceso antes de capturar: error legible, micro cerrado, sin WAV listo; texto disponible. En Windows observar denegación ya existente, sin cambiar ajustes globales. | NOT_RUN | NOT_RUN | NOT_RUN |
| M05 | Denegación permanente o revocación del permiso antes/durante captura; interrupción y limpieza. Requiere usuario y dispositivo preparado para el escenario. | NOT_RUN | NOT_RUN | NOT_RUN |
| M06 | Silencio o entrada desconectada/silenciada: no anunciar voz grabada correctamente. Bajo nivel puede ser detectado o insuficiente; registrar el resultado sin inventar VAD. | NOT_RUN | NOT_RUN | NOT_RUN |
| M07 | Cancelar con diálogo de permiso abierto y entregar concesión tardía: no reabrir el micro. Volver a grabar requiere otra confirmación. | NOT_RUN | NOT_RUN | NOT_RUN |
| M08 | Cancelar en mitad de captura y volver a grabar enseguida: sin archivo parcial ni callback que cambie la nueva captura. | NOT_RUN | NOT_RUN | NOT_RUN |
| M09 | Minimizar/cambiar app/bloquear pantalla durante captura, pausa y reproducción: detener y limpiar. Al volver, sin captura/reproducción automáticas. | NOT_RUN | NOT_RUN | NOT_RUN |
| M10 | Suspender/reanudar el equipo durante captura y reproducción: verificar liberación nativa, limpieza y nueva acción explícita. | NOT_RUN | NOT_RUN | NOT_RUN |
| M11 | Cerrar pantalla/app durante espera de permiso, captura, pausa y reproducción: sin sonido/micro activo ni archivos conocidos al volver. | NOT_RUN | NOT_RUN | NOT_RUN |
| M12 | Matar proceso y abrir: OS libera recursos; la app elimina los dos temporales conocidos antes de una nueva sesión. No prometer borrado mientras no se ejecuta. | NOT_RUN | NOT_RUN | NOT_RUN |
| M13 | Conectar/desconectar auriculares durante reproducción y captura; comprobar ruta/indicador y cancelación ante salida ruidosa en Android. Sin cambios de volumen global. | NOT_RUN | NOT_RUN | NOT_RUN |
| M14 | 0,75×: referencia de duración conocida, medir aproximadamente duración/0,75; comparar altura tonal con 1× por escucha y, si disponible, medición acústica. | NOT_RUN | NOT_RUN | NOT_RUN |
| M15 | 1×: duración y altura de referencia; grabación inteligible por escucha humana sin evaluar pronunciación. | NOT_RUN | NOT_RUN | NOT_RUN |
| M16 | 1,25×: medir aproximadamente duración/1,25; misma altura que 1×. Si el dispositivo rechaza la petición, mostrar limitación y registrar el resultado real. | NOT_RUN | NOT_RUN | NOT_RUN |
| M17 | Grabar/borrar y exportar respaldo con/sin medios: comprobar que la voz privada no se incluye. Sin envío de red ni audio en logs. | NOT_RUN | NOT_RUN | NOT_RUN |
| M18 | Descartar medio alterado/sin permiso/revisión/consentimiento, incluyendo referencia pausada revocada antes de reanudar. | NOT_RUN | NOT_RUN | NOT_RUN |
| M19 | Probar error de salida/entrada ocupada, cerrar y reintentar: controles coherentes, sin recursos retenidos. Revisar legibilidad y accesibilidad en pantalla pequeña. | NOT_RUN | NOT_RUN | NOT_RUN |

M14/M16 en Windows no pueden pasar con esta implementación: UI deshabilitada y limitación visible; el criterio de tres velocidades queda FAIL por no implementación. Las celdas permanecen NOT_RUN porque no se ha hecho una sesión física. En Android las tres opciones están implementadas como petición al SO, sin aceptación acústica acreditada.

No hay grabaciones de voz humana autorizadas/revisadas suministradas por este cambio. M03 puede comprobarse con un paquete de tonos de prueba propio y autoridad hipotética aislada, dejando claro que es prueba técnica; no aprobar el registro de producción ni el piloto para poder ejecutar una prueba. La voz propia de M02 solo se captura con consentimiento en esa sesión y se elimina al finalizar.

Plantilla por caso: `ID / build-hash / equipo-ruta / fecha-observador / pasos / esperado / observado / PASS|FAIL|BLOCKED|NOT_RUN / evidencia`. No hay filas rellenadas con resultados inventados.
