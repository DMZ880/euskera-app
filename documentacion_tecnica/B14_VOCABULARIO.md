# B14: vocabulario y tarjetas locales

## Extensión posterior B15 - 04/12/2026

[B15](B15_REPASO_FSRS.md) añade historial y programación FSRS a estas mismas tarjetas, sin cambiar su identidad, origen, frase/nota, tabla o deduplicación. Cuatro valoraciones tras revelar, fecha visible tras reapertura, carga limitada, pausa/aplazamiento separados. Se conserva admisión editorial y cuarentena. El perfil Windows real de prueba ahora verifica también fecha exacta tras una nueva JVM; los resultados B14 originales de debajo son históricos y no se reescriben.

## Base y alcance

Rama `p1/b14-vocabulario-tarjetas`, creada desde `origin/main` `f63bfe44bbbe828866ca58c216e0f73ae0effe5d` (04/12/2026). Árbol limpio antes de cambiar de rama; B10 y B12 comprobados en código. Sin push, PR ni merge.

Una unidad admitida puede declarar entradas opcionales `vocabulary` en su cuerpo 1.0.0. Cada entrada enlaza a un paso con `text_eu` que contiene exactamente la forma; dispone de ID estable, lema/categoría opcionales y acepciones con ID y texto. El importador aplica los mismos hashes, permiso, revisión y autoridad externa que B12; el piloto A1 en borrador/cuarentena no se habilita. La interfaz permite seleccionar una entrada del texto de la lección, consultar acepciones, elegir una, editar la frase y guardar. Las tarjetas muestran primero la forma y luego revelan acepción/contexto; si deja de admitirse el origen, no muestran esos datos. Frase y nota personal pueden editarse sin alterar el paquete.

La identidad de duplicado incluye perfil, paquete/versión, forma exacta e ID de acepción. Dos entradas equivalentes en pasos distintos reutilizan la tarjeta y no sobrescriben frase/nota. El importador rechaza acepciones contradictorias para una misma identidad; el repositorio comprueba también significado, lema y categoría antes de reutilizar. Cambiar forma, acepción o versión crea otra identidad. Se preserva Unicode sin quitar tildes; el lema no decide la identidad. SQLite v3 añade la tabla `vocabulary_cards` mediante migración transaccional, copia previa y rollback. La copia SQLite completa incluye las tarjetas; el ZIP técnico v1 bloquea exportación con tarjetas porque las omitiría. No incluye historial de revisión, FSRS, adaptativo, métricas, red, tutor, ASR/TTS o sincronización.

## Comprobación reproducible

Desde `prototipo_b07n`, `./evidencias/b14/verificar-jvm.ps1` compila el dominio, repositorios e importador desde fuentes actuales con JAR locales y ejecuta JUnit: `VocabularyTests`, `ProgressTests`, `EvaluationTests`, `AudioSignalTests` y `ContentTests`. El fixture B14 es enteramente propio en memoria, con acepciones etiquetadas «de prueba» sin afirmar traducción, separado del catálogo real; no acredita derechos ni correcciones lingüísticas. La regresión B12 mantiene sus fixtures hipotéticos y el piloto en cuarentena.

Para el flujo visual Windows con un paquete de prueba propio que haya sido admitido mediante autoridad externa de test, arrancar `:desktop:run` y cargarlo por la API del anfitrión, abrir la lección, seleccionar la forma de un paso, elegir acepción, editar frase y guardar. Cerrar la app, desconectar la red, reabrir el mismo perfil y comprobar frase, nota y tarjeta; volver a añadir la misma combinación y comprobar que conserva la edición. No usar el piloto en cuarentena como si estuviese aprobado. Esta secuencia requiere un paquete de prueba admitido y una aplicación Compose compilada; si no existen en el entorno de ejecución, registrar NOT_RUN, sin extrapolar las pruebas JVM.

## Resultados y límites observados

- `./evidencias/b14/verificar-jvm.ps1`: PASS 70/70 JUnit (cuatro pruebas B14 y 66 de regresión), desde fuentes actuales del núcleo. Después se ajustó la identidad para deduplicar entradas equivalentes de distintos pasos y se recompiló el núcleo con `-OnlyB14`: PASS 4/4 B14. La regresión completa no se repitió tras ese ajuste acotado.
- `:desktop:compileTestKotlin --offline --console=plain --no-daemon`: BLOCKED antes de tareas por `Could not connect to the Gradle daemon` (escucha localhost, entorno restringido). No acredita compilación Compose ni Android.
- Flujo visual Windows con cierre/reapertura sin conexión: NOT_RUN; núcleo SQLite y servicio sí verificados en JVM con directorio temporal local.
- `:androidApp:assembleDebug --offline --console=plain --no-daemon`: BLOCKED por el mismo error del daemon antes de tareas. APK B14 no compilado; ejecución Android/Moto: NOT_RUN. No se alteraron permisos, drivers ni ajustes globales.
- B13: 57 celdas físicas de auriculares/Moto siguen NOT_RUN; B13 y R04 no aceptados físicamente. Evidencias y código de audio no modificados por B14.

R05 se cubre solo para consulta contextual, captura de acepción y tarjeta manual. Historial de revisiones, errores confirmados y calendario de repaso permanecen pendientes. Copias de SQLite contienen texto personal sin cifrar; exportación portátil/B16 y borrado de tarjetas quedan pendientes.
