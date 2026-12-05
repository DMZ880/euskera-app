# B10 · Eventos de aprendizaje y migraciones

## Productor B15 - 04/12/2026

[B15](B15_REPASO_FSRS.md) reutiliza `review_recorded` v1 sin modificar el adaptador, las reglas/proyección B10 ni SQLite 3 actual. Conserva configuración FSRS íntegra en `parameters_version`, versión e instante real UTC; otra proyección pura calcula memoria/fecha. `fsrs_policy_changed` permanece opaco/pendiente para B10 y lo proyecta B15 como política de selección/aplazamiento, sin review ni olvido. Pruebas preservan eventos previos, tarjetas B14 y texto técnico, con reapertura y rollback de append/proyección si falla SQL. Resultados históricos de debajo se conservan; no se acepta Android/Moto ni B16 por esta extensión.

03/12/2026. Rama `p1/b10-eventos-migraciones`, base `47a3578` (B09), sin merge. **Alcance mínimo implementado, validación parcial:** JVM Windows y compilación Android; no cierre global de B10 multiplataforma, R07/NF02 ni G7/G8. [Contrato y políticas](DATA_MODEL.md#subconjunto-persistido-b10--esquema-sqlite-2), [decisión D21](DECISIONS.md#d21--persistencia-mínima-b10-validación-parcial).

## Cambios

- `Progress.kt`: puerto, eventos v1, entidades de intento/repaso y replay puro. Originales exactos; UTC y fecha desconocida null; orden lógico estable; procedencia y resultados `accepted`/`rejected`/`needs_review`. Entradas incompletas/semánticamente inválidas conservadas con incidencias; tipos/versiones desconocidos quedan pendientes. Sobres inválidos y conflictos de UUID fallan sin acuse.
- `SqliteProgressRepository.kt`: log append-only y caché reconstruible; duplicados idénticos no-op. Evento y proyección en una transacción. No usa UI, red, reloj actual o inferencia.
- `Store.kt`: esquema 2, migración v1→v2 aditiva, pasos pendientes/marcadores en una sola transacción, copia consistente verificada antes de modificar una BD existente y cierre de conexión al fallar. Los textos técnicos y borrados B07.N permanecen en sus tablas; no se reinterpretan como evaluaciones educativas.
- `Backup.kt`: evita exportar un ZIP v1 que perdería los eventos B10. `Store.backupDatabase` copia toda la BD, incluyendo WAL; no incluye medios externos. No se crea un formato portátil de producto ni un importador B16.
- `ProgressTests.kt` y `schema_v1.sql`: pruebas de contrato y SQLite real con datos sintéticos propios. El DDL anterior se congela desde `Store.kt` de `47a3578`, sin crear la versión anterior usando el migrador actual.

## Persistencia y duplicados

**PASS JVM Windows.** Reapertura, textos descompuestos/espacios intactos, tres resultados diferenciados, repaso vinculado, copia SQLite completa recuperada en un directorio aislado. Reintento idéntico o con claves reordenadas no duplica; UUID/cuerpo diferente revierte. Triggers impiden editar/borrar el nuevo log. Fallo SQL en la escritura de caché revierte el evento.

## Replay determinista

**PASS JVM Windows.** Ocho órdenes de llegada con empates por reloj, distintos dispositivos/IDs, duplicados y entidades repetidas producen el mismo estado. Evento desconocido/versionado se conserva pendiente. Un vínculo recibido antes de su intento no pierde relación; vínculo ausente queda señalado. Caché ausente o corrupta se reconstruye. No se calcula calendario FSRS ni competencia educativa.

## Migración anterior y rollback

**PASS JVM Windows con fixture v1.** Se conservan original descompuesto, eventos, feedback, tombstone y metadatos de medio. La copia previa se abre y compara en v1; al reabrir v2 no se migra otra vez. Tres fallos inyectados (antes del DDL v2, tras el DDL y tras escribir la versión) dejan esquema, datos y versión anteriores intactos; el reintento posterior funciona. Una BD de versión futura se rechaza sin modificarla. La regresión del fixture v0 también pasa.

No se ha migrado la BD personal del autor ni se valida una migración real en Moto. La prueba de rollback es fallo controlado, no un corte físico de alimentación durante la migración B10. Las cinco interrupciones de proceso del test técnico N02 vuelven a pasar en Windows y se mantienen como evidencia de ese ámbito.

## Intento incompleto y resultados inciertos

**PASS JVM Windows.** Respuesta vacía, fecha desconocida, referencia ausente, tipo erróneo, duración negativa y resultado desconocido quedan conservados sin inventar datos. IA/ASR no se convierten en resultado confirmado por sí solos. En los casos positivos, `human`/`rule` y referencias son declaraciones sintéticas del test: no acreditan revisor real, corrección lingüística, aprobación del piloto B09 ni motor B11.

## Comandos y entorno observados

Desde `prototipo_b07n`, PowerShell; variables solo de proceso, caché existente dentro del workspace:

```powershell
$env:JAVA_HOME = 'C:/Program Files/Android/Android Studio/jbr'
$env:GRADLE_USER_HOME = 'C:/Users/USUARIO/Documents/Euskera/prototipo_b07n/.tools/gradle-home'
$env:ANDROID_USER_HOME = 'C:/Users/USUARIO/Documents/Euskera/prototipo_b07n/.tools/android-user'
$env:ANDROID_HOME = "$env:LOCALAPPDATA/Android/Sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
.\gradlew.bat :desktop:test :androidApp:assembleDebug --offline --console=plain
```

Se utilizan las tareas existentes del proyecto; sin cambiar versiones, lockfiles, scripts o dependencias, sin instalaciones ni descargas. **BUILD SUCCESSFUL**, 17 pruebas JVM, cero fallos/omitidas: 9 B10 + 6 CoreTests + 2 AudioSignalTests. Android `assembleDebug` PASS (compilación y APK debug), sin instalación/ejecución. No se regeneró un paquete Windows ni se ejecutó lint. Avisos de dependencias Compose obsoletas, expresiones sin uso y bibliotecas nativas no despojadas de símbolos: no impidieron compilar; no se alteraron componentes ajenos a B10.

Primera comprobación: Gradle no pudo conectar con su proceso local dentro del sandbox; se ejecutó después fuera de esa restricción manteniendo `--offline`. La primera batería filtrada tuvo 3 fallos del lector del fixture, que separaba sentencias por un punto y coma dentro del texto del prompt. Corregido a una sentencia por línea; la ejecución completa posterior pasa. No se ocultaron fallos de migración de producto tras ese error del test.

[Evidencia compacta](../prototipo_b07n/evidencias/b10/COMPROBACIONES_B10.json): nombres/resultados, hashes de fuentes/fixture y APK. Los reportes Gradle completos están localmente en `prototipo_b07n/desktop/build/test-results/test` y `prototipo_b07n/desktop/build/reports/tests/test` (ignorados en Git). Se conservan los JSON históricos B07.N sin reemplazar su fecha o alcance por esta regresión.

## Límites y trabajo no incluido

- Ejecución del nuevo repositorio/migraciones en Android/Moto o emulador: **NOT_RUN**. Compilar no demuestra paridad. Tampoco instalación limpia o desconexión física; `--offline` acredita resolución de dependencias sin red y el código no usa red.
- Migración de datos personales, carga grande y corte físico de alimentación B10: **NOT_RUN**. Replay completo por escritura; sin optimización de volumen ni política de compactación.
- Sin UI de ejercicios, gestión de tarjetas/vocabulario, evaluador B11, sync, servidor, importación de contenido, FSRS completo, tutor IA o puntos posteriores.
- Perfil técnico único; IDs y reloj lógico los proporciona un productor estable. No existe aún el productor educativo de UI ni servicio de identidad/revisor.
- Copia SQLite local sin cifrado; medios externos y exportación/restauración portátil de producto pendientes B16. El formato ZIP técnico v1 y sus restricciones Android API23–25 conservan su ámbito anterior. Una app antigua no abre esquema 2: para volver atrás se conserva la copia previa v1, con la app cerrada.
- Borrado/retención educativa no expuestos en este alcance; la UI de borrado B07.N sigue afectando solo a sus datos técnicos. [Privacidad](SECURITY_AND_PRIVACY.md#persistencia-b10).

El backlog registra **implementación con validación parcial**, sin dar por completados requisitos de producto a partir de fixtures o una plataforma.

## Productor B12 — 04/12/2026

[B12](B12_LECCION_A1.md) integra contenido admitido/evaluación B11 con `ProgressRepository`, sin modificar SQLite 2, sobres v1 ni replay/proyección B10. Añade el tipo de evento `lesson_step_completed`, preservado opacamente por B10 en `pendingEvents` y proyectado por B12. Intentos siguen `attempt_recorded`, originales exactos y traza/contexto en `evaluation_ref`. La copia SQLite completa incluye estos registros; no incluye catálogo de contenido. La nueva evidencia ejecuta regresión y conservación/reapertura/copia con fixtures propios. No sustituye ni reescribe los resultados históricos B10, ni acredita prueba física/migración real en Moto.

## Consumidor/productor B19 — 05/12/2026

Se conserva sobre/proyección B10 y SQLite 3 actual. Dos tipos opacos `study_active_interval` y `attempt_evaluation_retracted`, payload b19-1, son proyectados por B19/B17 fuera de LearningReplay. Sin DDL; append/transacción/deduplicación/rollback B10 intactos. Duraciones antiguas no se reinterpretan como medición verificable. [Contrato B19](B19_PANEL_PROGRESO.md).
