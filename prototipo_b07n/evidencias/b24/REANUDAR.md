# Reanudación B24 · primer recorrido útil

Checkpoint obtenido el 06/12/2026 a las **11:40 Europe/Madrid** (10:40 UTC), después del primer recorrido útil Windows normal con catálogo B20 de producto: propuesta sin confirmar, fragmento/motivo/fuentes exactas, confirmación personal explícita, recuperación antes de revelar, valoración Bien, fecha guardada y cierre normal. [Salida íntegra](PRIMER_RECORRIDO.txt), [lanzamiento exitoso](PRIMER_WINDOWS_CORREGIDO.txt), [copia sintética y hora exacta](CHECKPOINT_PRIMER_RECORRIDO.txt). Fallo anterior de selector accesible conservado; no fue un fallo de evidencia lingüística.

La copia ZIP B16 de datos **sintéticos** permanece en `prototipo_b07n/desktop/build/reports/errors-windows/first-useful-*.zip`; el archivo de checkpoint identifica el nombre exacto de la primera. El directorio temporal de ejecución se cerró y eliminó; no contiene datos del perfil personal. Para retomar ese estado, abrir la app B24 con un perfil aislado e importar esa copia; el main instala B20 por separado, sin exportar su autoridad. Verificar confirmado=1 y valoraciones=1; después retractar y comprobar confirmado activo=0. No sustituir una SQLite abierta.

Para repetir automáticamente desde cero en esta misma copia/rama, desde `prototipo_b07n`:

```powershell
./evidencias/b24/run-checks.ps1 -Block First
./evidencias/b24/run-checks.ps1 -Block Windows
./evidencias/b24/run-checks.ps1 -Block Regression
./evidencias/b24/run-checks.ps1 -Block Android
```

`First` comprueba solo el primer recorrido y crea otra copia sintética. `Windows` comprueba el ciclo B24 completo en tres JVMs y ejecuta los cuatro checks Windows previos intactos. `Regression` incluye toda la batería anterior y B24. No efectuar fetch, cambio de rama/copia, commit, push, PR ni merge. No hay proveedor que arrancar. [Contrato y límites](../../../documentacion_tecnica/B24_ERRORES_CONFIRMADOS.md).

En este punto estaban pendientes de ejecución la reapertura/retractación y regresión ampliada/Android; su resultado posterior se añade a [RESULTADOS](RESULTADOS.md) sin convertir este checkpoint en aceptación global. R13/G5 y ejecución Moto siguen abiertos; no iniciar B25 ni las cuatro semanas B20.
