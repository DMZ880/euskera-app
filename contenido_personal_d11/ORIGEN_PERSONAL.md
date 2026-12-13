> **Licencia:** este contenido se publica bajo MIT; ver [LICENCIA_CONTENIDO.md](../LICENCIA_CONTENIDO.md). Las referencias a «uso personal» o «permiso privado» describen la puerta técnica de la app, no una restricción de licencia.

# Procedencia D11 · Mi familia · 13/12/2026

## Encargo y procedencia

El usuario encarga crear la siguiente unidad A1/A2 con el kit de unidades (esquema v2) a partir del índice de materiales de `materiales_locales/busqueda_a1_a2_2026-12-11/` (candidata R13): los nombres de los parientes más cercanos. La unidad prevista sobre la cafetería (R09) se descartó porque la ficha ya estaba agotada en D08 (9 de sus 10 filas utilizables se usan allí). La IA (Claude) redacta las consignas en español, explicaciones, soluciones, variantes, negativas y la selección de vocabulario. No hay revisor humano ni dictamen profesional. El nivel A1 es una propuesta de diseño; no es certificación. El identificador exacto del modelo no se registra: queda declarado como evidencia ausente en el manifiesto.

Se genera con `prototipo_b07n/evidencias/d11/create-unit.py` sobre el kit `prototipo_b07n/evidencias/unit_kit/`. La generación es determinista y comprueba antes de escribir que **todo el euskera** (glosario, consignas, respuestas, variantes y huecos) aparece, línea por línea, en el corpus de frases cortas literales de las dos fuentes. B20, B32, D05, D06, D06b, D07, D08, D09 y D10 no se tocan.

### Fuentes (no se copia el material)

Los materiales de terceros viven solo en `materiales_locales/` (ignorada por Git). El repositorio contiene únicamente frases cortas como modelo, con su cita.

| Id | Fuente | Dónde se consultó | Condiciones | Consulta |
|---|---|---|---|---|
| R13 (`FAMILY`) | HABE / Ikasbil, *Dokuteka*, «Familia-izenak (Ingura A1)» (ficha 40018472, A1, ficha fechada 03/11/2026): transcripción con traducción paralela al castellano, inglés y francés. | https://www.ikasbil.eus/es/dokutekako-fitxa?articleId=40018472 | Página web leída en el navegador (transcripción desplegada); **no se descargó ningún archivo** y no se usa el vídeo enlazado. No se localizó licencia por artefacto; se enlaza y se citan frases cortas. | 13/12/2026 |
| MODELS | Gobierno Vasco, *Modelos de conversaciones: castellano-euskera* (*Hizketa-ereduak*, 1.ª ed. 2015): «Preguntar por alguien» (p. impresa 19) y «Parientes» (pp. impresas 20-21; visor del PDF 20-22). | https://www.euskadi.eus/contenidos/informacion/6503/es_2415/adjuntos/ModelosdeConversaciones_CAST.pdf | PDF ya guardado en `materiales_locales/` el 11/12/2026 (D07 y D09); no se descargó nada nuevo y no se incorpora al repositorio. | 13/12/2026 |

## Permiso y límites

Material original creado para la práctica personal solicitada, en la vía `source_checked_personal`. Las fuentes se consultan y enlazan; no se incorporan sus textos completos. Cantidad citada: 9 de los 10 enunciados de R13 (se omiten el título y la línea con posible errata) y 9 entradas o frases cortas del PDF del Gobierno Vasco; ninguna pasa de una frase.

**No hay frases en euskera inventadas.** Adaptaciones de lectura documentadas:

- las frases de R13 llevan punto o signo final en la ficha; se aceptan con y sin él;
- las palabras sueltas del Gobierno Vasco (`Aita`, `Ama`, `Gurasoak`, `Aitona-amonak`, `Izeba`, `Osaba`, `Lehengusua`, `Lehengusu-lehengusinak`) son entradas de su lista de parientes, tal como están impresas, y entran al corpus como líneas propias; `Zer moduz (dago) zure aita?` es la frase de «Preguntar por alguien», con el paréntesis del original: la tarea 11 pide escribirla tal cual;
- los huecos de las tareas 12 y 13 se rellenan con `arreba`, `gurasoak`, `neba` y `zer`, palabras que salen de las propias frases de R13;
- los títulos de glosario son los de las fuentes.

Criterios de selección y contraste:

- **Contraste parcial.** El PDF del Gobierno Vasco es independiente de HABE y confirma los **nombres** (`Aita`, `Ama`, `Gurasoak`, `Aitona-amonak`, `Izeba`, `Osaba`, `Lehengusua`, `Lehengusu-lehengusinak`) y la pregunta de cortesía por el padre. **No confirma las frases completas de HABE** (las preguntas con `nor da` y `zer dira`, ni la estructura «el hermano de nuestra madre»).
- **`neba`, una sola fuente y con aviso.** HABE usa `neba` para «el hermano de nuestra madre» (`Eta gure amaren neba?`). El PDF lo lista, para «hermano», como forma bizkaina (`Neba (Bizk.)`) y da `anaia` como forma general; no contrasta, pues, ese uso. La explicación de la tarea 13 lo dice. `Eta gure amaren neba?` no se pide teclear completa; solo el hueco `neba`.
- **Tareas de una sola fuente.** Las preguntas con `nor da`, `zer dira` y `Eta gure gurasoen gurasoak?` solo las respalda R13, y `Zer moduz (dago) zure aita?` y `Lehengusu-lehengusinak` solo el PDF. Cada explicación lo indica («una sola fuente»).
- **Traducciones de la ficha.** `Gure aitaren arreba, nor da?` se traduce en la ficha «La hermana de nuestro padre, ¿qué es?» («qué es» por «quién es»); se aceptan las dos. `Lehengusuak dira.` y `Aitona-amonak dira.` se traducen «Nuestras/os primas/os» y «Son nuestras/os abuelas/os», formas libres con barra: la consigna usa una paráfrasis más natural, se acepta también la forma de la ficha y se declara en la explicación. `Izeba da.` y `Osaba.` se traducen con «nuestra / nuestro», que viene de la pregunta anterior.
- **Traducciones propias.** Sinónimos como «Es tía», «Son primos» o «padres» por «progenitores» son del autor, no de la ficha (marcados en el manifiesto). La traducción de `Zer moduz (dago) zure aita?` reúne dos líneas del PDF.
- **No usado:** la línea `Gu beren semea-alabak gara.` de R13 (posible errata «semea-alabak»; ni siquiera como contraste), el título de la ficha, la fila de `Neba (Bizk.)` como forma general, el resto del vocabulario de parientes del PDF y las traducciones al inglés y al francés.

Reglas de corrección:

- Euskera aceptado: la frase de la fuente y la misma frase sin el signo final. Cualquier otra formulación queda `needs_review`, no «incorrecta».
- Se rechazan solo alternativas documentadas con otro significado (tía/tío, primos/abuelos, hermano/hermana, padre/madre, hueco invertido).
- Español aceptado: la traducción de la ficha o la propia declarada, con y sin signos de apertura/cierre y con y sin tildes.
- La producción libre (tarea 14) siempre queda `needs_review`, aunque coincida con el modelo.

## Limitación declarada

Sin revisor humano, la fiabilidad se limita a lo comprobable en documento. Lo que cada fuente no documenta (otros parientes, otras personas del verbo, otras formas dialectales, otro orden de palabras) queda fuera de la unidad o como respuesta pendiente de revisión, nunca como «incorrecto». El esquema de personal admite solo el objetivo `reading`; por eso el manifiesto lo declara así aunque se teclee. No se ha probado en la interfaz de Windows con una persona; solo la lógica por pruebas automáticas. No se ha contrastado con audio ni con hablantes.
