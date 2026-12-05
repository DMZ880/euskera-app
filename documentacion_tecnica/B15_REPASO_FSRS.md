# B15: repaso espaciado local

## Base y alcance

04/12/2026. Misma copia `C:/Users/USUARIO/Documents/Euskera/EUSKERA_PAQUETE_REVISADO_CODEX`, rama `p1/b15-repaso-fsrs`, árbol inicialmente limpio. `HEAD` y `origin/main`: **2336fb15d03eb3a98014ffe3089c4b0e190d11c2**, merge del check de interfaz con B14 y B10 presentes. Se verificaron localmente ruta, rama y ancestro. El usuario actualizó la referencia y activó la rama; no se repitió fetch, no se recreó ni cambió de copia. Sin push, PR ni merge.

Se consultaron AGENTS y sus documentos equivalentes bajo `documentacion_tecnica` (algunos enlaces de AGENTS apuntan todavía a la raíz), informe, backlog B15, R05/NF02, pedagogía, arquitectura, modelo, B10/B14, privacidad, pruebas, CI y smoke. La autorización expresa de desarrollo B15 prevalece sobre la restricción histórica de entrega documental de AGENTS.

Implementación técnica Windows y código compartido Android. Usa las tarjetas B14 del perfil local; no introduce curso, aprobaciones editoriales, IA, sincronización, cambios de audio, exportación/restauración B16 ni adaptación B17. **FSRS estima memoria de tarjetas; no mide dominio lingüístico ni acredita nivel.** Pilotos A1 en cuarentena; las 57 celdas físicas B13 permanecen NOT_RUN.

## Algoritmo verificable y licencia

Se porta a Kotlin **FSRS 5.0, `LongTermScheduler` de ts-fsrs 4.1.0**, sin pasos intradía ni fuzz. Es una modalidad oficial explícita (`enable_short_term=false`), no una aproximación propia ni la versión actual más reciente de FSRS. Se elige para disponer de un perfil pequeño, fijo, reproducible y contrastable con cinco secuencias oficiales completas. `Otra vez` inicia un intervalo de al menos un día en este perfil; no introduce un paso de reaprendizaje de minutos.

- [Referencia oficial fijada](https://github.com/open-spaced-repetition/ts-fsrs/tree/v4.1.0), árbol Git `e25151b694d2ce6a0f42845e89401918b8f0883b`.
- [Ecuaciones](https://github.com/open-spaced-repetition/ts-fsrs/blob/v4.1.0/src/fsrs/algorithm.ts), [scheduler](https://github.com/open-spaced-repetition/ts-fsrs/blob/v4.1.0/src/fsrs/impl/long_term_schduler.ts), [parámetros generales](https://github.com/open-spaced-repetition/ts-fsrs/blob/v4.1.0/src/fsrs/default.ts).
- Licencia **MIT, Copyright (c) 2024 Open Spaced Repetition**. Copia íntegra y fuentes/vectores originales en [reference](../prototipo_b07n/evidencias/b15/reference/PROVENANCE.json), con SHA de cada blob. Aviso incorporado al código y recurso `third-party/ts-fsrs-LICENSE.txt` compartido por los empaquetados desktop/Android.
- La shell no pudo resolver raw.githubusercontent.com; las fuentes oficiales se obtuvieron por el conector GitHub. No se descargan dependencias, pesos, runtimes ni paquetes globales. La ejecución normal no consulta esas fuentes ni requiere red.

Configuración `b15-general-1`: retención **0,90**; máximo nominal 36.500 días; fuzz desactivado; modalidad de largo plazo; los 19 pesos generales de `default.ts`:

```text
[0.4072,1.1829,3.1262,15.4722,7.2102,0.5316,1.0651,0.0234,1.616,
 0.1544,1.0824,1.9813,0.0953,0.2975,2.2042,0.2407,2.9466,0.5034,0.6567]
```

`Fsrs5` conserva redondeos intermedios a ocho decimales y redondeo de intervalos de TypeScript. Conserva la ordenación estricta de los cuatro intervalos del scheduler de referencia (incluido su comportamiento de añadir hasta tres días sobre el máximo nominal al ordenar intervalos saturados). No se entrenan ni se cambian pesos por usuario. El constructor con otros pesos existe para contrastar los vectores oficiales; el productor de la app siempre registra y utiliza la configuración general fija.

## Arquitectura e historial

`Fsrs5.kt` contiene cálculo puro, sin SQLite, Compose, reloj actual, IA ni red. `CardReviewReplay` reconstruye memoria y políticas a partir del log B10; `CardReviewService` selecciona tarjetas B14 y escribe mediante `ProgressRepository`. `ReviewPanel` añade controles en la pantalla existente, con el mismo tema y sin rediseñar la navegación.

Se conserva **SQLite 3**: no hay DDL nuevo, migración ni downgrade en B15. La programación es una proyección reconstruida; no existe una segunda caché persistida que pueda discrepar del historial. Los tests comprueban preservación de tarjetas, frase/nota Unicode, eventos previos B10 y datos técnicos, versión de esquema 3 y rollback de evento/proyección B10 ante fallo SQL. La regresión incluye las migraciones versionadas anteriores y su rollback; no se inventa una migración B15 innecesaria.

Cada valoración usa `review_recorded` v1 existente: UUID de evento y de revisión, productor local, orden lógico, `recorded_at` y `occurred_at` UTC reales, ID de tarjeta, `grade` 1–4, `grade_origin=user`, `attempt_id=null`, `algorithm_version=FSRS-5.0/ts-fsrs-4.1.0-long-term/kotlin-1`. **`parameters_version` contiene el JSON canónico completo** de `ReviewConfiguration`, incluida versión, pesos, retención, modalidad, redondeo y zona; no depende de preferencias actuales o de un recurso remoto mutable. Esto conserva los campos y proyección B10 sin ampliarlos. La valoración es autorreporte tras recuerdo mental; no se recoge una respuesta textual adicional ni se fabrica un intento lingüístico B11.

Replay:

1. Valida sobres y conflictos con `LearningReplay` B10. UUID idéntico/cuerpo idéntico es no-op; mismo UUID/cuerpo diferente falla sin escribir. Dos eventos para una misma entidad de revisión siguen la elección estable B10 por `(logicalTime,deviceId,id)`; los demás permanecen pendientes en su proyección. El productor B15 rechaza otra entidad de revisión ya utilizada.
2. Ordena los eventos aplicables por **instante real parseado**, y en empates por `(logicalTime,deviceId,id)`. No usa la hora de consulta ni el orden de llegada. Los intentos B10/B12 y reviews anteriores de otros algoritmos no se reinterpretan como FSRS.
3. Versión FSRS, configuración o fecha desconocidas/inválidas quedan registradas con incidencia; su tarjeta se excluye del repaso automático, conservando el log. No se inventan fechas ni se cambia silenciosamente de algoritmo.
4. Calcula estabilidad, dificultad, número de repasos/olvidos, último instante e intervalo; `due=occurred_at+intervalo*86400s`. Los días transcurridos se calculan con `floor` sobre segundos UTC, como `date_diff` de ts-fsrs. Las cuatro valoraciones son **Otra vez (olvido), Difícil, Bien, Fácil**; solo la primera incrementa olvidos en una tarjeta ya repasada.

La identidad de productor es local a la instalación, sin identificador de hardware. UI conserva los IDs/instantes para reintentar la misma valoración si no puede confirmar el resultado. Una lectura fallida después del append no debe generar una segunda valoración al reintentar con la misma opción. No se promete escritura concurrente entre procesos, importación pública o sincronización.

## Carga, pausa y calendario

Las tarjetas nuevas están pendientes sin inventar una fecha histórica de creación. La sesión selecciona las vencidas a `due <= instante de inicio`, primero las nuevas y después por fecha/ID estable; limita de 1 a 100 y conserva todas las demás pendientes. La disponibilidad editorial se comprueba antes de aplicar el límite y otra vez antes de valorar. El límite y la cola son de sesión, no modifican memoria ni descartan filas; tras cerrar se reconstruyen los pendientes desde el log. Al guardar una tarjeta B14 se actualiza la carga.

`fsrs_policy_changed` v1, preservado opacamente por B10 como pendiente de esa proyección, registra `card_id`, operación, `until` UTC/null y zona. Es un evento de política, **no un review**:

- Aplazar al próximo día usa el inicio del siguiente día civil en **Europe/Madrid** y nunca adelanta una fecha FSRS posterior. No cambia estabilidad, dificultad, olvidos, último recuerdo ni número de repasos. Una valoración real posterior elimina el aplazamiento.
- Pausar excluye la tarjeta de la selección hasta reanudar; ambas operaciones conservan el historial. No se convierte la pausa en olvido.
- La UI muestra próxima fecha con offset local y UTC, y el estado de pausa; funciona tras reapertura. `Actualizar pendientes` recalcula la carga si ha avanzado el tiempo.

Los límites civiles se calculan con `ZoneId`, no con la zona implícita de la JVM ni sumando 24 h. El día del cambio de marzo de 2026 dura 23 h; el de octubre dura 25 h en Madrid. Esto afecta a aplazar/calendario, no cambia la aritmética UTC de FSRS. Un reloj del dispositivo mal ajustado puede registrar una hora incorrecta: B15 conserva la declaración real del productor y no incorpora un servicio de tiempo o corrección por red.

## Pruebas y ejecución

`CardReviewTests`: seis métodos JUnit, con cinco vectores oficiales (45 transiciones) en el primer método. Fuente: [tests oficiales long-term](https://github.com/open-spaced-repetition/ts-fsrs/blob/v4.1.0/__tests__/impl/long-term_schduler.test.ts), blob `265ec7945232468ac0682e343f1f206b2fff7a74`. El JSON de recursos contiene solo extracción de valores oficiales; nunca se genera con nuestro scheduler. Los pesos de esos vectores difieren de los generales y se inyectan explícitamente. Intervalos y fechas: igualdad exacta; estabilidad/dificultad: tolerancia absoluta **1e-8** por los redondeos a ocho decimales. No se afirma tolerancia cero entre libm de runtimes distintos.

Cobertura: cuatro primeras valoraciones, repaso tardío/olvido, repetición desordenada del historial, duplicados/UUID conflictivo y entidad repetida, empates de fecha, versiones/configuración desconocidas, fecha null, DST 23/25 h y zona JVM distinta, carga limitada, aplazamiento/pausa/reanudación sin alterar memoria, SQLite offline/reapertura, textos originales preservados y rollback ante fallo en proyección B10.

El smoke **`Euskera UI Smoke (Windows)`** conserva todas las aserciones anteriores y el mismo fallo controlado `UI_ASSERT[REOPEN_CARD]`. Se amplía el recorrido real: guardar tarjeta B14, iniciar sesión de una tarjeta, comprobar que no existe valoración antes de revelar, revelar/valorar Bien, verificar fecha futura mostrada, cerrar normalmente y reabrir en otra JVM, y comparar **el texto exacto de la próxima fecha y cero pendientes**. El resultado capturado viene de accesibilidad de la UI, no de consultar SQLite ni inyectar una programación. Fixture editorial hipotético exclusivo de test; la app normal mantiene autoridad vacía y no habilita pilotos.

Desde `prototipo_b07n`, JBR 21.0.8 y caché/SDK existentes, sin nuevas dependencias:

```powershell
# Lanzador existente que evita la conexión al daemon local; no cambia el CI estándar.
$classes = @('CardReviewTests','VocabularyTests','ProgressTests','EvaluationTests',
    'ContentTests','CoreTests','AudioSignalTests','AudioSessionTests',
    'DesktopAudioTests','PitchPreservingTempoTests') | ForEach-Object { 'eu.euskera.prototype.' + $_ }
.\evidencias\b13\run-checks.ps1 -Tasks @(':desktop:b13RestrictedTests', ('--args=' + ($classes -join ' ')), ':desktop:uiSmoke')
.\evidencias\b13\run-checks.ps1 -Tasks @(':desktop:test','--rerun-tasks')
.\evidencias\b13\run-checks.ps1 -Tasks @(':desktop:processResources',':androidApp:assembleDebug',':androidApp:assembleDebugAndroidTest')
# Comprobación final tras ajuste del reintento UI y recurso de licencia:
.\evidencias\b13\run-checks.ps1 -Tasks @(':desktop:uiSmoke',':androidApp:assembleDebug')
```

`run-checks.ps1` mantiene `--offline`, JBR/SDK y variables solo del proceso. En un Windows sin la restricción de workers, usar los comandos normales de [CI](CI.md): `:desktop:test` y `:desktop:uiSmoke`; el discovery estándar incluye `CardReviewTests`. No se añade fallback a Actions ni se debilita ningún check. Los cambios Gradle solo incluyen el recurso de licencia en ambos destinos.

## Resultados y límites

- JVM JUnit directo existente: **PASS 110/110**, seis B15 y 104 de regresión; vectores oficiales coincidentes. Un fallo inicial del fixture B15 esperaba dos tarjetas aunque ambas tenían identidad B14 idéntica: se corrigió la segunda acepción del fixture; no se cambió la deduplicación del producto ni se ocultó el fallo.
- Smoke Windows real: **PASS**, ciclo completo, próxima fecha futura y exacta tras nueva JVM, cero pendientes y detección negativa original. Logs y evidencia específicos en [B15](../prototipo_b07n/evidencias/b15/RESULTADOS.md).
- `:desktop:test --rerun-tasks`: **BLOCKED** al conectar Gradle Test Executor con `127.0.0.1`, `java.net.SocketException: Permission denied: getsockopt`. Compiló fuentes/tests; no se atribuye PASS a ese worker. No se modifican sandbox, permisos globales o CI para sortearlo.
- Android Kotlin principal y de instrumentación compilados; empaquetado de instrumentación **BLOCKED** en `compileDebugAndroidTestJavaWithJavac`, mismo error de loopback. Resultado del APK principal final y hashes en la evidencia. **Ejecución Android/Moto: NOT_RUN**; compilar no es ejecutar.
- Python B09: **PASS 28/28**. Ambos pilotos B09/B12 conservan JSON `quarantined` y salida 2 esperada.
- SQLite y UI usan perfil/paquete sintéticos locales y no requieren servicio ni red; resolución Gradle offline. No se tocó una BD personal, no se desconectó físicamente el adaptador de red ni se ejecutó el instalador. Volumen, múltiples escritores, accesibilidad por teclado/lector completa y eficacia de retención/transferencia: NOT_RUN.
- Copias locales siguen sin cifrar. El ZIP técnico v1 conserva su rechazo si omitiría tarjetas/eventos; no se implementa B16, política de borrado, restauración portátil ni respaldo completo de catálogo/medios.

R05 se amplía con historial/programación de memoria; errores lingüísticos confirmados siguen pendientes. NF02 tiene evidencia técnica de preservación y transacciones, sin cierre multiplataforma/global ni G7/G8 completos. No se reescriben evidencias históricas ni se acepta B13 físico por esta regresión.

## Lectura B19 — 05/12/2026

Panel distingue recuerdo observado (autorreporte a ≥24 h desde revisión anterior), predicción actual del modelo y retención objetivo configurada. No modifica scheduler, parámetros ni políticas; no convierte valoraciones en dominio B17. [Periodo/muestras/límites B19](B19_PANEL_PROGRESO.md).
