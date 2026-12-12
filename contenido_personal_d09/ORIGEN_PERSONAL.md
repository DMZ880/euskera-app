> **Licencia:** este contenido se publica bajo MIT; ver [LICENCIA_CONTENIDO.md](../LICENCIA_CONTENIDO.md). Las referencias a «uso personal» o «permiso privado» describen la puerta técnica de la app, no una restricción de licencia.

# Procedencia D09 · Qué me gusta y cómo estoy · 12/12/2026

## Encargo y procedencia

El usuario encarga crear la siguiente unidad A1/A2 con el kit de unidades (esquema v2) a partir del índice de materiales de `materiales_locales/busqueda_a1_a2_2026-12-11/` (candidata R12): gustos, preferencias y estados. La IA (Claude) redacta las consignas en español, explicaciones, soluciones, variantes, negativas y la selección de vocabulario. No hay revisor humano ni dictamen profesional. El nivel A1 es una propuesta de diseño; no es certificación. El identificador exacto del modelo no se registra: queda declarado como evidencia ausente en el manifiesto.

Se genera con `prototipo_b07n/evidencias/d09/create-unit.py` sobre el kit `prototipo_b07n/evidencias/unit_kit/`. La generación es determinista y comprueba antes de escribir que **todo el euskera** (glosario, consignas, respuestas, variantes y huecos) aparece en el corpus de frases cortas literales de las dos fuentes. D05, D06, D06b, D07, D08, B20 y B32 no se tocan.

### Fuentes (no se copia el material)

Los materiales de terceros viven solo en `materiales_locales/` (ignorada por Git). El repositorio contiene únicamente frases cortas como modelo, con su cita.

| Id | Fuente | Dónde se consultó | Condiciones | Consulta |
|---|---|---|---|---|
| R12 (`LIKES`) | HABE / Ikasbil, *Frase a frase*, categoría «Características- Situaciones- Preferencias» (16148721): unas 40 entradas con traducción al castellano y al francés. | https://www.ikasbil.eus/es/esaldiz-esaldi/-/categories/16148721?p_r_p_categoryId=16148721 | Página web leída en el navegador; **no se descargó ningún archivo**. No se localizó licencia por artefacto; se enlaza y se citan frases cortas. | 12/12/2026 |
| R01 (`MODELS`) | Gobierno Vasco, *Modelos de conversaciones: castellano-euskera* (Hizketa-ereduak), edición digital en castellano. | https://www.euskadi.eus/contenidos/informacion/6503/es_2415/adjuntos/ModelosdeConversaciones_CAST.pdf | PDF ya guardado en `materiales_locales/` el 11/12/2026 (D07); no se descargó nada nuevo y no se incorpora al repositorio. Condiciones L1: sin licencia abierta verificada. | 12/12/2026 |

## Permiso y límites

Material original creado para la práctica personal solicitada, en la vía `source_checked_personal`. Las fuentes se consultan y enlazan; no se incorporan sus textos completos. Cantidad citada: 12 frases de R12 (de unas 40 entradas) y 3 de R01 (páginas impresas 56, 61 y 63; visor del PDF 57, 62 y 64); ninguna pasa de una frase.

**No hay frases en euskera inventadas.** Adaptaciones de lectura documentadas:

- las frases de R12 llevan punto final en la lista; se aceptan con y sin él;
- los huecos de la tarea 4 se rellenan con `gustatzen` y `Nahiago`, palabras que salen de esas mismas frases;
- los títulos de glosario son los de las fuentes.

Criterios de selección y contraste:

- **Contraste parcial.** R01 es independiente de HABE, pero solo confirma la **estructura** (verbo en `-tzea` + `gustatzen` + forma de `zait`, y `nahiago` + auxiliar), con frases de trato formal o de tercera persona (`zaio`, `duzu`). **No confirma las frases literales en primera persona** de R12. Está dicho en la fuente `MODELS` del dossier.
- **Estados y lo demás, una sola fuente.** `Gose naiz`, `Egarri naiz`, `Hotz naiz`, `Bero naiz`, `Oso ondo nago`, `Ez nago oso ondo`, `Zaila da`, `Erraza da`, `Hiri hau gustatzen zait` y `Paseatzea gustatuko litzaidake` solo los respalda R12. Cada explicación lo indica («Esta frase solo la respalda la lista de HABE»). Tampoco se afirma ninguna regla general.
- **No usadas por dudosas:** `Badaukat gogoa` (la traducción castellana de la lista, «Ya tengo ganas», contradice la francesa, «Je n'ai pas envie») y `Lanak ematen dizkit`/`Lan handiak ematen dizkit` (traducción poco clara). La fila `Zaila ematen du` tampoco.
- **Traducciones al francés** de la lista: no se usan.
- `Egarri naiz` enlaza con `Egarri zara?` de D08 (otra persona del mismo verbo), pero D08 no se modifica ni se usa como fuente de esta unidad.
- Frases complementarias de R01 no usadas: `Zaila izango da` (la frase está partida entre columnas en el PDF y no se pudo extraer completa con certeza).

Reglas de corrección:

- Euskera aceptado: la frase de la fuente y la misma frase sin el punto final. Cualquier otra formulación queda `needs_review`, no «incorrecta».
- Se rechazan solo alternativas documentadas con otro significado (hambre/sed, frío/calor, bien/no bien, fácil/difícil, gustar/preferir intercambiados, «me gusta» frente a «me gustaría»).
- Español aceptado: la traducción de la lista o del PDF, con y sin signos de apertura/cierre y con y sin tildes.
- La producción libre (tarea 14) siempre queda `needs_review`, aunque coincida con el modelo.

## Limitación declarada

Sin revisor humano, la fiabilidad se limita a lo comprobable en documento. Lo que cada fuente no documenta (otras personas del verbo, otras flexiones, otro orden de palabras, otras variantes dialectales) queda fuera de la unidad o como respuesta pendiente de revisión, nunca como «incorrecto». El esquema de personal admite solo el objetivo `reading`; por eso el manifiesto lo declara así aunque se teclee. No se ha probado en la interfaz de Windows con una persona; solo la lógica por pruebas automáticas. No se ha contrastado con audio ni con hablantes.
