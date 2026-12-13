> **Licencia:** este contenido se publica bajo MIT; ver [LICENCIA_CONTENIDO.md](../LICENCIA_CONTENIDO.md). Las referencias a «uso personal» o «permiso privado» describen la puerta técnica de la app, no una restricción de licencia.

# Procedencia D12 · El tiempo · 13/12/2026

## Encargo y procedencia

El usuario encarga crear la siguiente unidad A1/A2 con el kit de unidades (esquema v2) a partir del índice de materiales de `materiales_locales/busqueda_a1_a2_2026-12-11/` (candidata R17): decir qué tiempo hace y preguntar por él. La IA (Claude) redacta las consignas en español, explicaciones, soluciones, variantes, negativas y la selección de vocabulario. No hay revisor humano ni dictamen profesional. El nivel A1 es una propuesta de diseño; no es certificación. El identificador exacto del modelo no se registra: queda declarado como evidencia ausente en el manifiesto.

Se genera con `prototipo_b07n/evidencias/d12/create-unit.py` sobre el kit `prototipo_b07n/evidencias/unit_kit/`. La generación es determinista y comprueba antes de escribir que **todo el euskera** (glosario, consignas, respuestas, variantes y huecos) aparece, línea por línea, en el corpus de frases cortas literales de las dos fuentes. B20, B32, D05, D06, D06b, D07, D08, D09, D10 y D11 no se tocan.

### Fuentes (no se copia el material)

Los materiales de terceros viven solo en `materiales_locales/` (ignorada por Git). El repositorio contiene únicamente frases cortas como modelo, con su cita.

| Id | Fuente | Dónde se consultó | Condiciones | Consulta |
|---|---|---|---|---|
| R17 (`WEATHER`) | HABE / Ikasbil, *Frase a frase: Eguraldia* («Tiempo atmosférico», categoría 16215039): título y 17 expresiones con traducción al castellano y al francés. | https://www.ikasbil.eus/es/esaldiz-esaldi/-/categories/16215039?p_r_p_categoryId=16215039 | Página web leída en el navegador; **no se descargó ningún archivo**. No se localizó licencia por artefacto; se enlaza y se citan frases cortas. | 13/12/2026 |
| MODELS | Gobierno Vasco, *Modelos de conversaciones: castellano-euskera* (*Hizketa-ereduak*, 1.ª ed. 2015): «04. El tiempo (meteorológico) / 04. Eguraldia» (pp. impresas 27-29; visor del PDF 28-30). | https://www.euskadi.eus/contenidos/informacion/6503/es_2415/adjuntos/ModelosdeConversaciones_CAST.pdf | PDF ya guardado en `materiales_locales/` el 11/12/2026 (D07, D09 y D11); no se descargó nada nuevo y no se incorpora al repositorio. | 13/12/2026 |

## Permiso y límites

Material original creado para la práctica personal solicitada, en la vía `source_checked_personal`. Las fuentes se consultan y enlazan; no se incorporan sus textos completos. Cantidad citada: 11 de las 17 expresiones de R17 (se omiten el título y seis expresiones) y 6 frases cortas del PDF del Gobierno Vasco; ninguna pasa de una frase.

**No hay frases en euskera inventadas.** Adaptaciones de lectura documentadas:

- las frases de R17 llevan punto o signo final y se aceptan con y sin él; la pregunta de R17 va precedida en la página de un guion de diálogo que no se copia;
- `Behe-lainoa dago.` y `Zer eguraldi dago gaur?` del PDF se reúnen de las alternativas que el PDF imprime en columnas (`Lainoa / Behe-lainoa dago`; `Zer eguraldi egiten du / dago gaur?`), como se hizo con la pregunta por el padre en D11;
- los huecos de las tareas 12 y 13 se rellenan con `egiten`, `ari`, `txarra` y `eguraldi`, palabras que salen de las propias frases;
- los títulos de glosario son los de las fuentes.

Criterios de selección y contraste (resumen por frase):

- **Confirmadas literalmente por la segunda fuente** (HABE y PDF coinciden): `Haizea dabil.`, `Behe-lainoa dago.` y `Zer eguraldi dago gaur?` (HABE escribe `Ze`, forma coloquial; las dos se aceptan en la tarea 9).
- **Estructura confirmada, no la frase:** `Euria ari du.` y `Elurra ari du.` (el PDF da `Zirimiria ari du`), `Hotz egiten du.` y `Bero handia egiten du.` (el PDF da la tabla `Gaur hotz/bero (apur bat/handia/gutxi) egiten du`; es combinación de la tabla, no una línea impresa) y `Eguraldi ona dago gaur.` (el PDF da `Gaur eguraldi ederra dago`, con otro adjetivo).
- **Una sola fuente:** `Elurra ari du.`, `Eguraldi txarra dago gaur.` y `Hodeituta dago.` solo las respalda R17 (para «está nublado» el PDF da `Lainotuta`, otra palabra); `Euria hasi du.` solo el PDF (tarea 10). Cada explicación lo indica.
- **needs_review:** la producción libre (tarea 14), siempre.
- **No usado:** el título de la lista y `Oskarbi dago`, `Hezetasuna dago`, `Ekaitza dago`, `Eguzkitsu dago` y `Eguraldi idorra dago` (el PDF da `lehorra`, no `idorra`, para «seco»); `Hotz handia egiten du.` solo como respuesta rechazada de la tarea 8; la traducción francesa y el resto del PDF (relámpagos, granizo, bochorno).
- **Traducciones propias:** sinónimos españoles como «Llueve», «Nieva», «Hay viento», «Hay bruma» y «¿Qué tiempo hay hoy?» son del autor, no de la lista (marcados en el manifiesto). `Euria hasi du` («ha empezado a llover») y `Zer eguraldi dago gaur?` llevan la traducción del PDF.

Reglas de corrección:

- Euskera aceptado: la frase de la fuente y la misma frase sin el signo final. Cualquier otra formulación queda `needs_review`, no «incorrecta».
- Se rechazan solo alternativas documentadas con otro significado (frío/calor, lluvia/nieve, buen/mal tiempo, empezar a llover/estar lloviendo, hueco invertido).
- Español aceptado: la traducción de la lista o la propia declarada, con y sin signos de apertura/cierre y con y sin tildes.
- La producción libre (tarea 14) siempre queda `needs_review`, aunque coincida con el modelo.

## Limitación declarada

Sin revisor humano, la fiabilidad se limita a lo comprobable en documento. Lo que cada fuente no documenta (otras expresiones del tiempo, otras personas del verbo, otras formas dialectales, otro orden de palabras) queda fuera de la unidad o como respuesta pendiente de revisión, nunca como «incorrecto». El esquema de personal admite solo el objetivo `reading`; por eso el manifiesto lo declara así aunque se teclee. Solo la lógica y la interfaz se comprueban con pruebas automáticas; no se ha contrastado con audio ni con hablantes.
