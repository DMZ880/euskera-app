# Hoja de ruta con gates

**B21 · 05/12/2026:** por encargo explícito se verifica infraestructura independiente Windows/localhost con servicio simulado, sin pasar el gate B08.IA ni conectar modelos. Autenticación/DPAPI/revocación tras reinicio y estudio B20 sin servicio probados; LAN/Android/Keystore y canal seguro siguen pendientes. [Alcance y evidencia](../prototipo_b07n/evidencias/b21/RESULTADOS.md). No inicia el piloto B20 ni autoriza tutor/voz/sync.

Reorganiza las fases sugeridas en el prompt para validar incertidumbres temprano. Horas de trabajo propias estimadas, sin garantía de productividad Codex. [Backlog](BACKLOG.md), [pruebas](TESTING.md).

| Fase | Objetivo, funciones y resultado | Tecnología/conocimientos | Dependencias | Dificultad / riesgo | Esfuerzo | Criterio de salida |
|---|---|---|---|---|---|---|
| P0 Validación | Corpus eu, candidatos, memoria/latencia, licencia y spike Windows/Android; informe reproducible | LLM/ASR/TTS, audio, metodología de evaluación, Kotlin | Revisión del usuario y datos autorizados | Alta; calidad falsa y hardware | 40–80 h | G0–G5 evaluados; decisión por componente, sin exigir CAPT. |
| P1 Base y MVP | Paquetes, SQLite, ejercicio, grabación, repaso, exportación; una unidad usable | Compose/Kotlin, SQL, accesibilidad, pruebas | B08.N favorable para base; contenido propio y gate editorial, sin esperar IA | Media; pérdida de progreso y variación de respuestas | 120–220 h | G7/G8 núcleo, una unidad revisada sin IA. |
| P2 Contenido y evaluación inicial | Autoría A1 piloto, plan adaptativo, lectura/escucha y perfil por destreza | Pedagogía, edición y rúbricas | P1 y revisión competente | Alta; cuello de botella de contenido | 100–180 h | Piloto cuatro semanas y contenidos sin errores graves. |
| P3 Tutor y voz | RAG, conversación libre por turnos y corrección configurable | Inferencia, audio, contratos y privacidad | P0 gates IA, P1 | Alta; latencia/falsas correcciones | 100–200 h | G1–G5 integrados, fallback sin IA. |
| P4 Android y sincronización | Paridad del núcleo, PC servidor personal y eventos LAN | Android ciclo de vida, TLS, conflictos | P1; P3 para IA móvil remota | Alta; desconexión y duplicados | 100–180 h | G7/G8 con Moto real y PC apagado. |
| P5 Publicación | Licencias, instaladores, privacidad, restauración y documentación de usuario | Distribución, seguridad y mantenimiento | P2–P4 y artefactos autorizados | Alta; derechos y condiciones de canal | 60–120 h | Revisión pública y derechos completos; sin servidor central obligatorio. |
| PX CAPT | Investigar fonemas/ritmo/entonación y calibración | Fonética eu, acústica, anotación L2 | Datos/evaluadores/licencias y G6 | Investigación; no hay checkpoint aceptado | Sin compromiso; no incluido en total | G6 por contraste/variedad o retirada de score. |

La prueba Android empieza en P0 y el esqueleto de UI puede compartirse desde P1; P4 significa completar paridad y sync, no aplazar todo el móvil hasta el final.

## Estado vigente al 03/12/2026

B07.N está cerrado y mergeado en `2a627fa`. **B08.N completado: continuar con alcance reducido**, conforme a la [decisión por área y evidencia](DECISION_B08_N.md). La base offline conserva los PASS de stack/SQLite/Unicode/respaldo Windows y compilación/regresión automatizada Android. Audio/permisos físicos y aceptación de paridad/respaldo Android conservan las restricciones específicas; no se reabre el spike.

**B09 completado en diseño y validación de referencia**: manifiesto 1.0.0 con procedencia, permisos, revisión, referencias, variantes, hashes y casos positivos/negativos. [Formato, pruebas y límites](CONTENT_MANIFEST.md). Piloto propio en cuarentena, con derechos/revisión pendientes; no es una unidad A1 aprobada ni cierra el gate P1. **B10 y B11 implementados en alcance técnico mínimo/acotado**, pruebas JVM Windows y compilación Android PASS; ejecución Android y aceptación global pendientes. [B11: reglas, resultados y bloqueos de integración de contenido](B11_EVALUACION_DETERMINISTA.md), [B10: eventos y migraciones](B10_EVENTOS_MIGRACIONES.md). El siguiente punto secuencial B12 no se inicia en esta entrega; requiere contenido revisado y resolver las dependencias de integración, sin dar por cerrado el gate P1.

El gate P0.N permite avanzar el diseño/base P1 sin esperar B03–B06/B08.IA. El gate P0.IA mantiene evaluación independiente para habilitar P3. Esto no cierra P0 completo, ni acepta G7/G8 completos, FSRS, curso o publicación. B10/B13/B16/B25 ampliarán y validarán el producto en su alcance, preservando la evidencia ya aprobada. [Plan de seguimiento](../revision_ingenieria_2026-12-02/PLAN_FASE_0.md).

## Coste temporal
P0–P5: 520–980 h para ingeniería y paquete inicial, sin curso completo A1–B2 ni CAPT. A 10 h/semana: 52–98 semanas activas. La autoría revisada hasta B2 puede añadir 400–1.000 h o más; estimación de planificación que exige descomponer contenidos antes de comprometer calendario. No sumar estas horas como horas de estudio del autor.

## MVP y extensiones
MVP: una unidad A1, ejercicios no solo test, audio autorizado, grabación/comparación, vocabulario, repaso, errores, evaluación básica y exportación. La IA sigue siendo objetivo importante, pero se integra solo tras pasar gates.

Después: tutor fundamentado, conversación por turnos, ampliación A2/B1, sincronización, evaluación más representativa y B2 condicionado. Streaming con interrupciones, IA autónoma móvil, diccionario completo y CAPT son posteriores por incertidumbre.

## Decisiones de continuar o recortar
B08.N ya decide continuar con el alcance reducido documentado; los siguientes criterios se mantienen para la ruta IA, sin reabrir B07.N ni bloquear B09. Tras 80 h P0: si no hay combinación fiable de voz, conservar núcleo y conversación textual o turnos más lentos. Si falla tutor, explicaciones curadas y revisión de borradores. Si solo falta revisor gratuito, declarar bloqueado el gate lingüístico: no poner PASS porque no se encontró a nadie.

El objetivo de aprender en doce meses sigue el plan anterior. El desarrollo no debe detener el estudio ni justificar promesas de calendario imposibles.


## Actualización B12 — 04/12/2026

B12 avanza parcialmente en `p1/b12-leccion-a1` sobre `main` local `3a0460f`, que ya contiene B09/B10/B11. Se implementan importador/cuerpos ejecutables, catálogo offline, puente B11/B10 y recorrido con progreso conservado; [alcance y evidencia](B12_LECCION_A1.md). El piloto propio sigue en cuarentena por permisos/procedencia/revisión pendientes y carece de input humano autorizado. No cierra el gate P1 ni acredita lección revisada, R04, paridad Android o eficacia. B13 y tareas posteriores no se implementan. Esta actualización sustituye la indicación histórica de no iniciar B12 del estado al 03/12.
