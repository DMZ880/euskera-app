> **Licencia:** este contenido se publica bajo MIT; ver [LICENCIA_CONTENIDO.md](../LICENCIA_CONTENIDO.md). Las referencias a «uso personal» o «permiso privado» describen la puerta técnica de la app, no una restricción de licencia.

# Procedencia D07 · ¿A qué hora abre y cierra? · 11/12/2026

## Encargo y procedencia

El usuario encarga crear la siguiente unidad A1/A2 con el kit de unidades (esquema v2) a partir de un material de `materiales_locales/`: horas, horarios y «abre/cierra». La IA (Claude) redacta las consignas en español, explicaciones, soluciones, variantes, negativas y la selección de vocabulario. No hay revisor humano ni dictamen profesional. El nivel A1 es una propuesta de diseño (la unidad roza A2 en `gutxi` y en los intervalos); no es certificación. El identificador exacto del modelo no se registra: queda declarado como evidencia ausente en el manifiesto.

Se genera con `prototipo_b07n/evidencias/d07/create-unit.py` sobre el kit `prototipo_b07n/evidencias/unit_kit/`. La generación es determinista y comprueba antes de escribir que **todo el euskera** (glosario, consignas, respuestas, variantes y huecos) aparece en el corpus de frases cortas literales de las tres fuentes. D06, D06b y las demás unidades no se tocan.

### Fuentes (fichas; no se copia el material)

Los materiales de terceros viven solo en `materiales_locales/` (ignorada por Git). El repositorio contiene únicamente frases cortas como modelo, con su cita.

| Id | Fuente | Dónde se consultó | Condiciones | Consulta |
|---|---|---|---|---|
| R01 (`HOURS`) | Gobierno Vasco, *Modelos de conversaciones: castellano-euskera* (*Hizketa-ereduak*), 1.ª ed. 2015, ISBN 978-84-457-3388-2. Apartado «03. El tiempo cronológico» y «La hora», páginas impresas 22-25 (en el visor del PDF son las 23-26: el visor va una por delante). | PDF `ModelosdeConversaciones_CAST.pdf` (1.295.319 bytes), descargado el 11/12/2026 a `materiales_locales/busqueda_a1_a2_2026-12-11/`. Ficha: https://www.euskadi.eus/gobierno-vasco/-/libro/hizketa-ereduak-euskara-gaztelania-modelos-de-conversaciones-castellano-euskera/ | La ficha ofrece la descarga digital; el aviso legal del sitio no concede una licencia abierta. Solo se citan frases cortas. | 11/12/2026 |
| R05 (`NORM`) | Euskaltzaindia, *EBO (VI). Zenbakizko adierazpenak*, norma 203, §14 «Ordua adieraztea», pp. 48-60. | PDF `Araua_0203.pdf` (1.270.797 bytes), descargado el 11/12/2026 a `materiales_locales/busqueda_a1_a2_2026-12-11/`. Aviso: https://www.euskaltzaindia.eus/lege-oharra | Arauak: CC BY-NC-SA 3.0 España (atribución, uso no comercial, compartir igual). Las frases citadas conservan esa atribución y esa licencia. | 11/12/2026 |
| R02 (`SCHOOL`) | HABE, *Comienza a hablar*, ficha «Eskolen ordutegia» (A1), https://www.ikasbil.eus/es/hasi-hizketan-fitxa?articleId=16278364 | Página web, leída el 11/12/2026. No se descarga ni se usa su audio. | No se localizó licencia por artefacto; se enlaza y se cita una pareja de frases. | 11/12/2026 |

## Permiso y límites

Material original creado para la práctica personal solicitada, en la vía `source_checked_personal`. Las fuentes se consultan y enlazan; no se incorporan sus PDF, sus tablas ni su audio. Cantidad citada: 20 frases o fragmentos de R01 (de las cuatro páginas consultadas), 13 de R05 y 3 de R02; ninguno pasa de una frase.

**No hay frases en euskera inventadas.** Adaptaciones de lectura documentadas, como la barra de D06:

- la tabla «¿A qué hora cierra la taquilla / la peluquería / el restaurante / el bar?» se lee como cuatro preguntas completas, una por fila;
- en R01, `(Goizeko) zortzietatik…`: el paréntesis marca texto opcional y se admite con y sin él;
- `Hirurak bost gutxi dira.` se toma sin el `Bai,` inicial del PDF;
- en R05, `bederatzietatik ordu batera. [edo: ordu bata arte]`: se leen las dos alternativas que da la propia norma.

Criterios de selección y contraste (R01 con R05):

- R01 y R05 **coinciden** en los patrones usados (`eta erdiak`, `eta laurden`, `gutxi`, parte del día delante de la hora, `-etatik` / `-etara`).
- Las lecturas de **24 horas** de R01 (p. ej. 16:05 y 22:10) **no se usan**: la norma 203 las considera poco habituales, la lectura ordinaria es de 12 horas.
- `Eguerdiko ordubata da.` (R01, 13:00) **no se usa**: `ordubata` en una palabra parece errata frente a `ordu bata` (R05) y frente al propio R01 en otro punto (`ordu bat eta erdietara`).
- Las líneas con `gutxi(ago)` entre paréntesis (R01, 11:40, 11:45, 17:45 y 23:45) **no se usan**; sí `Hirurak bost gutxi dira.`
- R02 escribe `gutxi gora behera` en tres palabras y R01 `gutxi gorabehera` en una: se respeta la grafía de R02 y la otra queda `needs_review`; no se afirma cuál es la correcta.
- `Zer ordutan?` (¿a qué hora?) y `Zer ordu da?` (¿qué hora es?) son preguntas distintas y se rechazan entre sí; lo mismo `irekitzen` (abren) e `ixten` (cierran).

Reglas de corrección:

- Euskera aceptado: la frase de la fuente y la misma frase sin el signo final, más las alternativas que la propia fuente da (con `mesedez`; con y sin `Goizeko`; con `arte` en R05; solo `Zazpietan`). Cualquier otra formulación queda `needs_review`, no «incorrecta».
- Se rechazan solo alternativas documentadas con otro significado (otra hora, otro lugar, abrir/cerrar invertidos).
- Español aceptado: la traducción de R01 y de R02 y, donde se indica, una forma con cifras tomada de la misma tabla de R01 (`De 10:00 a 14:00 y de 16:00 a 22:00`); con y sin signos de apertura/cierre y con y sin tildes.
- La producción libre (tarea 13) siempre queda `needs_review`, aunque coincida con el modelo.

## Limitación declarada

Sin revisor humano, la fiabilidad se limita a lo comprobable en documento. Lo que cada fuente no documenta (otras horas, otros lugares, otras flexiones, otro orden de palabras) queda fuera de la unidad o como respuesta pendiente de revisión, nunca como «incorrecto». El esquema de personal admite solo el objetivo `reading`; por eso el manifiesto lo declara así aunque se teclee: es escritura guiada de frases modelo, no expresión libre. No se ha probado en la interfaz de Windows con una persona; solo la lógica por pruebas automáticas. No se ha contrastado con audio ni con hablantes: las variantes dialectales y las formas habladas no están cubiertas.
