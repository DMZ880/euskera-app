# Hoja de ruta con gates
Reorganiza las fases sugeridas en el prompt para validar incertidumbres temprano. Horas de trabajo propias estimadas, sin garantía de productividad Codex. [Backlog](BACKLOG.md), [pruebas](TESTING.md).

| Fase | Objetivo, funciones y resultado | Tecnología/conocimientos | Dependencias | Dificultad / riesgo | Esfuerzo | Criterio de salida |
|---|---|---|---|---|---|---|
| P0 Validación | Corpus eu, candidatos, memoria/latencia, licencia y spike Windows/Android; informe reproducible | LLM/ASR/TTS, audio, metodología de evaluación, Kotlin | Revisión del usuario y datos autorizados | Alta; calidad falsa y hardware | 40–80 h | G0–G5 evaluados; decisión por componente, sin exigir CAPT. |
| P1 Base y MVP | Paquetes, SQLite, ejercicio, grabación, repaso, exportación; una unidad usable | Compose/Kotlin, SQL, accesibilidad, pruebas | P0 para stack; contenido propio | Media; pérdida de progreso y variación de respuestas | 120–220 h | G7/G8 núcleo, una unidad revisada sin IA. |
| P2 Contenido y evaluación inicial | Autoría A1 piloto, plan adaptativo, lectura/escucha y perfil por destreza | Pedagogía, edición y rúbricas | P1 y revisión competente | Alta; cuello de botella de contenido | 100–180 h | Piloto cuatro semanas y contenidos sin errores graves. |
| P3 Tutor y voz | RAG, conversación libre por turnos y corrección configurable | Inferencia, audio, contratos y privacidad | P0 gates IA, P1 | Alta; latencia/falsas correcciones | 100–200 h | G1–G5 integrados, fallback sin IA. |
| P4 Android y sincronización | Paridad del núcleo, PC servidor personal y eventos LAN | Android ciclo de vida, TLS, conflictos | P1; P3 para IA móvil remota | Alta; desconexión y duplicados | 100–180 h | G7/G8 con Moto real y PC apagado. |
| P5 Publicación | Licencias, instaladores, privacidad, restauración y documentación de usuario | Distribución, seguridad y mantenimiento | P2–P4 y artefactos autorizados | Alta; derechos y condiciones de canal | 60–120 h | Revisión pública y derechos completos; sin servidor central obligatorio. |
| PX CAPT | Investigar fonemas/ritmo/entonación y calibración | Fonética eu, acústica, anotación L2 | Datos/evaluadores/licencias y G6 | Investigación; no hay checkpoint aceptado | Sin compromiso; no incluido en total | G6 por contraste/variedad o retirada de score. |

La prueba Android empieza en P0 y el esqueleto de UI puede compartirse desde P1; P4 significa completar paridad y sync, no aplazar todo el móvil hasta el final.

## Coste temporal
P0–P5: 520–980 h para ingeniería y paquete inicial, sin curso completo A1–B2 ni CAPT. A 10 h/semana: 52–98 semanas activas. La autoría revisada hasta B2 puede añadir 400–1.000 h o más; estimación de planificación que exige descomponer contenidos antes de comprometer calendario. No sumar estas horas como horas de estudio del autor.

## MVP y extensiones
MVP: una unidad A1, ejercicios no solo test, audio autorizado, grabación/comparación, vocabulario, repaso, errores, evaluación básica y exportación. La IA sigue siendo objetivo importante, pero se integra solo tras pasar gates.

Después: tutor fundamentado, conversación por turnos, ampliación A2/B1, sincronización, evaluación más representativa y B2 condicionado. Streaming con interrupciones, IA autónoma móvil, diccionario completo y CAPT son posteriores por incertidumbre.

## Decisiones de continuar o recortar
Tras 80 h P0: si no hay combinación fiable de voz, conservar núcleo y conversación textual o turnos más lentos. Si falla tutor, explicaciones curadas y revisión de borradores. Si solo falta revisor gratuito, declarar bloqueado el gate lingüístico: no poner PASS porque no se encontró a nadie.

El objetivo de aprender en doce meses sigue el plan anterior. El desarrollo no debe detener el estudio ni justificar promesas de calendario imposibles.

