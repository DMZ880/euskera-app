# B24 · Resultados del 06/12/2026

Implementación acotada del registro de errores confirmados. [Uso, contratos, versiones y límites](../../../documentacion_tecnica/B24_ERRORES_CONFIRMADOS.md), [fundamento concreto y permisos](FUENTES.md), [checkpoint tras primer recorrido útil](REANUDAR.md). No es un corrector general ni revisión profesional. No se conectan B23 o ASR al registro.

## Copia, rama y árbol inicial

**PASS.** [Comandos/datos observados antes de editar](INITIAL_CHECKS.txt): ruta autorizada `C:\Users\USUARIO\Documents\Euskera\EUSKERA_PAQUETE_REVISADO_CODEX`; rama `p3/b24-errores-confirmados`; `git status --short` sin salida; HEAD `246fffd36a4653218e4cd9917c9c4afc56b26dc4`; `git merge-base --is-ancestor ... HEAD` salida 0. No fetch, cambio de copia/rama, recreación, commit, push, PR ni merge. El encargo expreso actual autoriza desarrollar sobre la limitación documental histórica de AGENTS.

Se revisaron AGENTS, HANDOFF/informe, B24/B22/B23, R05/R13, ErrorObservation, pedagogía, privacidad, testing e implementaciones B10/B11/B14/B15/B16/B19. Los enlaces históricos de AGENTS se resolvieron a las rutas reales de esta copia; una lectura inicial desde el padre falló y se corrigió sin editar otra copia.

## Primer recorrido útil y reanudación

**PASS**, Windows normal con catálogo B20 de producto y perfil sintético aislado. Desde `prototipo_b07n`:

```powershell
./evidencias/b13/run-checks.ps1 -Tasks @(':desktop:compileKotlin')
./evidencias/b13/run-checks.ps1 -Tasks @(':desktop:errorObservationWindows','--args=first')
```

[Compilación inicial](COMPILACION_INICIAL.txt), [primera ejecución exitosa](PRIMER_WINDOWS_CORREGIDO.txt), [aserciones del recorrido](PRIMER_RECORRIDO.txt). Situación/lectura/observación B20 → Nahia → hueco Ni Oier ___ con zara → examinar propuesta → pendiente/activo=0 → fragmento/motivo/fuentes → confirmar personalmente → recordar antes de revelar → Bien → fecha guardada → cierre normal. Checkpoint a las **11:40 Europe/Madrid** y copia B16 sintética fuera del perfil personal, con [ruta exacta](CHECKPOINT_PRIMER_RECORRIDO.txt). Se dejó antes de continuar a reapertura/retractación y regresión completa.

## Ciclo completo en la app real Windows

**PASS.** `:desktop:errorObservationWindows` usa el main normal, el catálogo B20 distribuido, una ventana Compose real y acciones/aserciones de accesibilidad Java; sin UI, evaluador, admisión o proveedor sustitutos. Tres JVMs: primera propuesta/confirmación/repaso/cierre; segunda conserva historial/fecha/activo=1 y retracta; tercera conserva historial de una valoración, muestra retirada y activo=0, sin opción de repaso o reconfirmación. [Resultado](B24_WINDOWS_RESULT.txt), [reapertura/retractación](B24_WINDOWS_RETRACTAR.txt), [tercera JVM](B24_WINDOWS_REABRIR_RETIRADO.txt).

Comandos de comprobación final (el segundo vuelve a ejecutar B24 después del ajuste de consulta histórica por fecha):

```powershell
./evidencias/b13/run-checks.ps1 -Tasks @(':desktop:errorObservationWindows',':desktop:b13RestrictedTests','--args=eu.euskera.prototype.ErrorObservationTests')
```

[Primera comprobación final](FINAL_B24.txt), [comprobación posterior del código final y fechas históricas](FINAL_FECHAS.txt). Consultar esas salidas para tiempos/códigos exactos; el historial no se recalifica ni se borra al retirar.

## Variantes, respaldo y transcripción incorrecta

**PASS**, pruebas JVM B24 con contenido B20 real y respuestas/decisiones sintéticas:

- Presentaciones válidas `Xabi`, `Xabi naiz`, `Ni Xabi naiz.`: nunca propuestas B24. Orden no declarado/dudoso, zera y producción libre siguen fuera; tampoco se toma la respuesta de lectura equivocada Iker como error lingüístico.
- Corrección sin explicación/respaldo, fuente sustituida, traza/contexto/dossier alterados y catálogo ausente: no confirmable ni repasable. Elegir guardar no crea evidencia competente: B17 conserva `confirmed=false` para esta práctica personal.
- Caso de transcripción sintética equivocada: dato dicho naiz y transcripción zara, orígenes ASR/IA/human_confirmed. Se excluye sin atribuir error al alumno. No hay servicio ASR, audio o medición de WER; el alcance productivo es texto escrito user.
- Rechazo de propuesta todavía no confirmada: terminal, sin confirmación inventada ni invalidación automática de la evaluación B20. Retirada tras confirmar: aparta efectos activos, conserva original/valoraciones/tarjeta independiente y aparece como retirada efectiva B19/B17. Consultar una fecha anterior conserva sus recuentos históricos.

## Preservación, compatibilidad y recuperación

**PASS**, batería B24 y regresión B10/B14/B15/B16/B19. SQLite3, sobre/proyección B10 v1 y ZIP B16 v2 sin cambio; payloads nuevos estrictos `b24-1`. Identidad estable de observación por intento/regla; reintentos de propuesta/decisión y sello de valoración no duplican. Replay con orden inverso/duplicados conserva resultado. Versiones/campos incompatibles no producen efectos en B24; B10 conserva opacos.

Copia anterior sin B24, roundtrip de eventos/memoria/retirada, doble restauración, prefijo anterior que no resucita retirada local, ausencia de catálogo sin nueva autoridad, historias divergentes rechazadas sin modificación. Fallo SQL en propuesta/confirmación/valoración/retractación y restauración: rollback; reintento posterior exitoso. Tarjeta de vocabulario independiente intacta. Las pruebas generales conservan migraciones/copia previa, compatibilidad ZIP1 y fallos B16.

No se cambia la estructura de archivos del ZIP: B16 transporta los nuevos eventos opacos y el replay B24 reconstruye su memoria con la configuración completa B15 conservada. Los lectores anteriores preservan eventos pero no interpretan B24. Mantener app nueva para aplicar semántica de retirada. Copias sin cifrar/firmar, datos propios de confianza, límite de 1.000 eventos; no se promete protección frente a escritores externos.

## Regresión JVM y cuarentena

**PASS 225/225 JVM** (211 anteriores + 14 B24), salida 0, `BUILD SUCCESSFUL in 2m 36s` en [REGRESSION](REGRESSION.txt):

```powershell
./evidencias/b24/run-checks.ps1 -Block Regression
```

Usa el lanzador JUnit directo existente y las mismas fuentes/dependencias compiladas; no se atribuye ejecución al worker estándar Gradle. [14 B24 revalidadas](FINAL_B24.txt) y [revalidación posterior con recuento histórico](FINAL_FECHAS.txt). Sin dependencias nuevas. Resultado inicial de 11 B24 antes de ampliar casos en [UNIT](UNIT.txt).

**PASS 28/28 Python B09**, salida 0; pilotos B09/B12 `quarantined`, salida 2 esperada, sin conceder derechos o revisión:

```powershell
python -m unittest discover -s contenido_b09 -v
python contenido_b09/validate_manifest.py contenido_b09/piloto
python contenido_b09/validate_manifest.py contenido_b12/piloto
```

[Python](B09_TESTS.txt), [B09](B09_QUARANTINE.json), [B12](B12_QUARANTINE.json).

## Checks Windows anteriores conservados

**PASS** B23 guiado, B22 con fuente entregada al navegador, smoke íntegro con fallo controlado esperado y B20/reapertura en tres JVMs. No se editaron esos verificadores ni se rebajaron aserciones. [Comparación de 62 archivos con base](ALCANCE_CONSERVADO.json), generada por `python prototipo_b07n/evidencias/b24/audit_scope.py` desde raíz: audio, B20, B22/B23, FSRS, Store, vocabulario y verificadores sin cambios.

```powershell
./evidencias/b24/run-checks.ps1 -Block Windows
# Repetición con escritorio normal del check B22 restringido y los dos checks restantes:
./evidencias/b13/run-checks.ps1 -Tasks @(':desktop:guidedConsultationWindows',':desktop:uiSmoke',':desktop:personalPracticeWindows')
```

[Primera salida Windows](WINDOWS.txt) pasa B24/B23 y se detiene por el navegador B22; [repetición con acceso normal al escritorio](WINDOWS_ESCRITORIO.txt) termina con salida 0 y `BUILD SUCCESSFUL in 1m 57s`. [B23](B23_WINDOWS.txt), [B22](B22_WINDOWS.txt), [smoke y negativo esperado](SMOKE_RESULT.txt), [B20](B20_WINDOWS_RESULT.txt). No se arrancó el gateway; [comprobación del puerto 8765 sin coincidencias](PUERTO_B21.txt). Los recorridos no requieren proveedor o inferencia. Abrir la fuente B22 es una acción explícita de su verificador previo, no red nueva en B24.

## Android

**PASS compilación APK, Kotlin de instrumentación y lint**, salida 0, `BUILD SUCCESSFUL in 1m 11s`:

```powershell
./evidencias/b24/run-checks.ps1 -Block Android
```

[Salida](ANDROID.txt), [lint texto](LINT_ANDROID.txt), [lint XML](LINT_ANDROID.xml): **0 errores, 5 advertencias y 3 sugerencias**. Se mantiene el aviso del entorno sobre métricas sin acceso a `.android`, sin cambiar permisos/ajustes. Android comparte el código compilado pero no el catálogo B20 de producto. No se instaló/ejecutó APK, instrumentación, emulador o Moto. **Ejecución Android/Moto NOT_RUN**; compilación no es paridad ni aceptación física.

## Incidencias conservadas

- [UNIT_INICIAL](UNIT_INICIAL.txt): conflicto de importaciones `Test` JUnit/Kotlin; corregido con imports explícitos, recompilado y probado.
- [Primer Windows](PRIMER_WINDOWS.txt), [detalle](PRIMER_WINDOWS_FALLO_SELECTOR.txt): la propuesta se creó, pero el selector de observación no coincidía con su descripción accesible. Se corrigió la etiqueta y pasó el recorrido sin rebajar la aserción.
- [B22 en sandbox](B22_FALLO_SANDBOX.txt): el handler del navegador devuelve aviso de copiar URL; la repetición con acceso normal de escritorio pasa sin cambiar B22. El fallo no se presenta como PASS ni se sustituye el navegador por un stub.
- Warnings deprecados de Compose y permisos de métricas se conservan en salidas. El smoke puede imprimir la incidencia histórica de cierre de ReviewPanel ya documentada por B21/B22/B23; sus aserciones y código de salida son los criterios conservados, sin ocultar el log.

## Límites y estado final

R05 recibe el recorrido acotado de errores/repaso. **R13 integral y G5 permanecen abiertos**: un caso documental y pruebas técnicas/sintéticas no validan corrección general, reconocimiento oral, revisión profesional, eficacia o nivel. No se realizó desconexión física, lector de pantalla o aceptación móvil. **57 celdas físicas B13 NOT_RUN**. Sin B25, cambios de audio, ajustes FSRS, generativo/modelos/proveedor, sincronización, curso nuevo o piloto de cuatro semanas B20. Árbol final revisable sin commit; base/rama conservadas.
