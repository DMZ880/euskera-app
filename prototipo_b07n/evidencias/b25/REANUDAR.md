# Reanudar B25 tras el primer recorrido Android

El emulador API 36 completó la primera tarea B20, guardó «Ni → yo», valoró un repaso y reabrió en «2 · Completar mi presentación». El primer AVD de 2 GB expulsó la app por memoria baja. Un segundo arranque del mismo AVD con 2560 MiB temporales completó Progreso, ausencia de banco, SAF (exportación, dos importaciones, copia inválida), Unicode original, rotación, segundo plano y denegación del micro. La fecha FSRS sigue `2026-12-09T12:31:27.619Z`; hay 1 tarjeta y 1 texto guardado. La prueba sintética B13 falló con el emulador sin audio; sus 57 casos físicos siguen NOT_RUN.

1. En el Moto, instalar la APK indicada en `ARTEFACTO.txt` y ejecutar la guía de `RESULTADOS.md` con modo avión activo. Registrar el primer recorrido y comparar datos antes/después de cerrar y restaurar.
2. Ejecutar la migración in situ desde una versión anterior con progreso personal real (N02), y repetir N01/N03/N05 con el selector del Moto. Probar permisos de micro concedido, denegado y revocado, rutas de auriculares, rotación, segundo plano y 20 minutos sostenidos; completar la matriz física B13 caso a caso.
3. Si se dispone de emulador API 23–25, probar específicamente exportación/importación SAF y recuperación. El lint sin `NewApi` no reemplaza esa ejecución. Investigar el fallo del runner sintético B13 solo en un emulador con ruta de audio habilitada; no extrapolar desde el arranque `-no-audio`.

B25/paridad completa y G8 continúan abiertos hasta la validación física. No convertir la práctica B20 en banco reservado ni levantar las cuarentenas B09/B12.

No hacer commit, push, PR ni merge por este encargo.
