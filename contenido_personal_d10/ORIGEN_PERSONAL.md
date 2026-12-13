> **Licencia:** este contenido se publica bajo MIT; ver [LICENCIA_CONTENIDO.md](../LICENCIA_CONTENIDO.md). Las referencias a «uso personal» o «permiso privado» describen la puerta técnica de la app, no una restricción de licencia.

# Procedencia D10 · Mi mañana y mis horarios · 13/12/2026

## Encargo y procedencia

El usuario encarga crear la siguiente unidad A1/A2 con el kit de unidades (esquema v2) a partir del índice de materiales de `materiales_locales/busqueda_a1_a2_2026-12-11/` (candidata R02): la rutina de la mañana y los horarios. La IA (Claude) redacta las consignas en español, explicaciones, soluciones, variantes, negativas y la selección de vocabulario. No hay revisor humano ni dictamen profesional. El nivel A1 es una propuesta de diseño; no es certificación. El identificador exacto del modelo no se registra: queda declarado como evidencia ausente en el manifiesto.

Se genera con `prototipo_b07n/evidencias/d10/create-unit.py` sobre el kit `prototipo_b07n/evidencias/unit_kit/`. La generación es determinista y comprueba antes de escribir que **todo el euskera** (glosario, consignas, respuestas, variantes y huecos) aparece, línea por línea, en el corpus de frases cortas literales de las dos fuentes. D05, D06, D06b, D07, D08, D09, B20 y B32 no se tocan.

### Fuentes (no se copia el material)

Los materiales de terceros viven solo en `materiales_locales/` (ignorada por Git). El repositorio contiene únicamente frases cortas como modelo, con su cita.

| Id | Fuente | Dónde se consultó | Condiciones | Consulta |
|---|---|---|---|---|
| R02 (`ROUTINE`) | HABE / Ikasbil, *Comienza a hablar*, «Eskolen ordutegia» (ficha 16278364, A1): diálogo de 9 turnos con traducción paralela al castellano y al francés. | https://www.ikasbil.eus/es/hasi-hizketan-fitxa?articleId=16278364 | Página web leída en el navegador; **no se descargó ningún archivo** y no se usa el audio enlazado. No se localizó licencia por artefacto; se enlaza y se citan frases cortas. | 13/12/2026 |
| R05 (`NORM`) | Euskaltzaindia, *EBO (VI). Zenbakizko adierazpenak* (norma 203), apartado 14.3. | https://www.euskaltzaindia.eus/dok/arauak/Araua_0203.pdf | PDF ya guardado en `materiales_locales/` el 11/12/2026 (D07); no se descargó nada nuevo y no se incorpora al repositorio. Licencia de *Arauak*: CC BY-NC-SA 3.0 España. | 13/12/2026 |

## Permiso y límites

Material original creado para la práctica personal solicitada, en la vía `source_checked_personal`. Las fuentes se consultan y enlazan; no se incorporan sus textos completos. Cantidad citada: 6 turnos de R02 (de 9; D07 ya usa otros dos de esta misma ficha, la hora de levantarse y su respuesta, que aquí **no se repiten**) y 4 fragmentos de R05 (visor del PDF pp. 52-53, tabla de preguntas y horario escolar); ninguno pasa de una frase.

**No hay frases en euskera inventadas.** Adaptaciones de lectura documentadas:

- las frases de R02 llevan punto o signo final en la ficha; se aceptan con y sin él;
- `Erosketak egitera joaten naiz ordu biak arte` y `ordu biak arte` son fragmentos literales del turno completo de R02, inscritos como líneas propias del corpus para los huecos y la tarea de escribir «hasta las dos»;
- `ordu bata arte` es la alternativa que R05 da entre corchetes para el horario escolar;
- los huecos de las tareas 4 y 9 se rellenan con `joaten`, `arte`, `dutxatu` y `duzu`, palabras que salen de esas mismas frases;
- los títulos de glosario son los de las fuentes.

Criterios de selección y contraste:

- **Contraste parcial.** R05 es independiente de HABE, pero solo confirma dos cosas: que `arte` marca el límite de una hora (`Zer ordu arte?`, `ordu bata arte`) y que con el dos se usa `ordu` (`ordu biak`), con `ordu bata` como excepción. **No confirma las frases completas del diálogo de HABE** ni los verbos de la rutina. Está dicho en la fuente `NORM` del dossier.
- **Rutina y trabajo, una sola fuente.** `Eta gosaldu?`, `Segidan egiten dut, dutxatu eta jantzi ondoren`, `Eta zer egiten duzu gero, goizean zehar?`, `Erosketak egitera joaten naiz ordu biak arte, orduan bazkaltzen dut` y `Arratsaldeko txanda daukat` solo los respalda R02. Cada explicación lo indica («una sola fuente»). `Eta zer ordutan hasten zara lanean?` se apoya en R02 y, solo en su arranque `Zer ordutan?`, en R05.
- **Traducciones de la ficha.** `Eta gosaldu?` se traduce en la ficha «¿Y cuándo desayunas?» (el «cuándo» lo da el hilo del diálogo) y `Segidan egiten dut, dutxatu eta jantzi ondoren` «Una vez de ducharme y vestirme, en seguida», poco natural; la consigna usa una paráfrasis y lo dice. Se admite también «¿Y desayunas?» como sinónimo propio del autor, no de la fuente.
- **Traducciones propias.** Las de `ordu bata arte` y `Zer ordu arte?` son orientativas y propias (la norma no las traduce); están marcadas en el manifiesto y en la explicación.
- **No usado:** el turno final de R02 (`9:00etatik 11:00etara…`, `eskolak beti garaiz hasten direla`), la pareja de la hora de levantarse (ya en D07) y las traducciones al francés.

Reglas de corrección:

- Euskera aceptado: la frase de la fuente y la misma frase sin el signo final. Cualquier otra formulación queda `needs_review`, no «incorrecta».
- Se rechazan solo alternativas documentadas con otro significado (desayunar/comer, mañana/tarde, la una/las dos, hasta/a, `joaten` y `arte` intercambiados).
- Español aceptado: la traducción de la ficha o la propia declarada, con y sin signos de apertura/cierre y con y sin tildes.
- La producción libre (tarea 14) siempre queda `needs_review`, aunque coincida con el modelo.

## Limitación declarada

Sin revisor humano, la fiabilidad se limita a lo comprobable en documento. Lo que cada fuente no documenta (otras personas del verbo, otras flexiones, otro orden de palabras, otras variantes dialectales) queda fuera de la unidad o como respuesta pendiente de revisión, nunca como «incorrecto». El esquema de personal admite solo el objetivo `reading`; por eso el manifiesto lo declara así aunque se teclee. No se ha probado en la interfaz de Windows con una persona; solo la lógica por pruebas automáticas. No se ha contrastado con audio ni con hablantes.
