> **Licencia:** este contenido se publica bajo MIT; ver [LICENCIA_CONTENIDO.md](../LICENCIA_CONTENIDO.md). Las referencias a «uso personal» o «permiso privado» describen la puerta técnica de la app, no una restricción de licencia.

# Procedencia D08 · ¿Qué quieres beber? · 11/12/2026

## Encargo y procedencia

El usuario encarga crear la siguiente unidad A1/A2 con el kit de unidades (esquema v2) a partir del índice de materiales de `materiales_locales/busqueda_a1_a2_2026-12-11/` (candidata R08): pedir y ofrecer bebidas. La IA (Claude) redacta las consignas en español, explicaciones, soluciones, variantes, negativas y la selección de vocabulario. No hay revisor humano ni dictamen profesional. El nivel A1 es una propuesta de diseño; no es certificación. El identificador exacto del modelo no se registra: queda declarado como evidencia ausente en el manifiesto.

Se genera con `prototipo_b07n/evidencias/d08/create-unit.py` sobre el kit `prototipo_b07n/evidencias/unit_kit/`. La generación es determinista y comprueba antes de escribir que **todo el euskera** (glosario, consignas, respuestas, variantes y huecos) aparece en el corpus de frases cortas literales de las dos fuentes. D06, D06b, D07 y las demás unidades no se tocan.

### Fuentes (fichas; no se copia el material)

Los materiales de terceros viven solo en `materiales_locales/` (ignorada por Git). El repositorio contiene únicamente frases cortas como modelo, con su cita. En esta unidad **no se descargó ningún archivo**: las dos fuentes son páginas web que se leyeron en el navegador el 11/12/2026, con la transcripción desplegada.

| Id | Fuente | Dónde se consultó | Condiciones | Consulta |
|---|---|---|---|---|
| R08 (`DRINKS`) | HABE / Ikasbil, Dokuteka, *Edarien izenak (Ingura A1)*, ficha 39830814 (fechada 10/11/2026): título y 8 enunciados con traducción paralela. | https://www.ikasbil.eus/es/dokutekako-fitxa?articleId=39830814 | No se localizó licencia por artefacto; se enlaza y se citan frases cortas. El vídeo enlazado no se usa ni se archiva; no se verificaron derechos de audio. | 11/12/2026 |
| R09 (`COFFEE`) | HABE / Ikasbil, Dokuteka, *Zer kafe eskatuko duzu? (Ingura A1)*, ficha 39984003 (fechada 16/10/2026): 11 filas de transcripción con traducción paralela. | https://www.ikasbil.eus/es/dokutekako-fitxa?articleId=39984003 | Igual que R08. | 11/12/2026 |

## Permiso y límites

Material original creado para la práctica personal solicitada, en la vía `source_checked_personal`. Las fuentes se consultan y enlazan; no se incorporan sus textos completos, su vídeo ni su audio. Cantidad citada: 9 frases de R08 (de 9 filas con el título) y 10 de R09 (de 11 filas); ninguna pasa de una frase.

**No hay frases en euskera inventadas.** Adaptaciones de lectura documentadas:

- las preguntas con signo final (`Zuku bat?`) se aceptan con y sin él; lo demás se acepta literal;
- el hueco de la tarea 4 se rellena con `ur` y `zuku`, palabras que salen de esas mismas frases;
- el título de la ficha, `Edariak`, se usa como encabezado de glosario.

Criterios de selección y contraste:

- **Sin contraste normativo.** A diferencia de D07, no hay una segunda fuente normativa que confirme estas frases: las dos fichas son del mismo editor (HABE) y no se contrastan entre sí; solo respaldan sus propias frases. No se afirma ninguna regla general.
- **Fila inicial de R09 no usada como traducción.** La ficha traduce `Kafea bakarrik?` como «que queremos solo café?» porque continúa una introducción («¿Cómo decimos…»); es un fragmento, no una traducción de la frase. `Kafea bakarrik?` no se pide en ninguna actividad y solo `Kafe hutsa` («Café solo») se usa de ese bloque.
- **Traducciones al inglés y al francés** de las fichas: no se usan (hay erratas en la inglesa, p. ej. «Black coffe»).
- **Sinónimo español propio:** en la tarea 5 se acepta «tal vez» además de «quizás»; es criterio del autor, no de la ficha.
- `Kafesnea` (café con leche) y `Ebakia` (cortado) se distinguen y se rechazan entre sí; lo mismo `ur` (agua) y `zuku` (zumo).
- `Zer edan nahi duzu?` (que aparece en la descripción de R08) **no se usa**: no está en la transcripción y no se contrastó su traducción con la ficha.

Reglas de corrección:

- Euskera aceptado: la frase de la fuente y la misma frase sin el signo final. Cualquier otra formulación queda `needs_review`, no «incorrecta».
- Se rechazan solo alternativas documentadas con otro significado (otra bebida u otro café, agua y zumo invertidos).
- Español aceptado: la traducción de la ficha, con y sin signos de apertura/cierre y con y sin tildes.
- La producción libre (tarea 14) siempre queda `needs_review`, aunque coincida con el modelo.

## Limitación declarada

Sin revisor humano, la fiabilidad se limita a lo comprobable en documento. Lo que cada ficha no documenta (otras bebidas, otras flexiones, otro orden de palabras, la respuesta de quien pide) queda fuera de la unidad o como respuesta pendiente de revisión, nunca como «incorrecto». El esquema de personal admite solo el objetivo `reading`; por eso el manifiesto lo declara así aunque se teclee. No se ha probado en la interfaz de Windows con una persona; solo la lógica por pruebas automáticas. No se ha contrastado con audio ni con hablantes; las variantes dialectales y las formas habladas no están cubiertas.
