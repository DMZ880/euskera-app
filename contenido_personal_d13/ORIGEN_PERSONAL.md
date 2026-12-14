> **Licencia:** este contenido se publica bajo MIT; ver [LICENCIA_CONTENIDO.md](../LICENCIA_CONTENIDO.md). Las referencias a «uso personal» o «permiso privado» describen la puerta técnica de la app, no una restricción de licencia.

# Procedencia D13 · Cita médica · 14/12/2026

## Encargo y procedencia

El usuario encarga crear la siguiente unidad A1/A2 con el kit de unidades (esquema v2) a partir del índice de materiales de `materiales_locales/busqueda_a1_a2_2026-12-11/` (candidata R15): entender y decir lo básico en la recepción de un centro de salud. La IA (Claude) redacta las consignas en español, explicaciones, soluciones, variantes, negativas y la selección de vocabulario. No hay revisor humano ni dictamen profesional. El nivel A1 es una propuesta de diseño; no es certificación. El identificador exacto del modelo no se registra: queda declarado como evidencia ausente en el manifiesto.

Se genera con `prototipo_b07n/evidencias/d13/create-unit.py` sobre el kit `prototipo_b07n/evidencias/unit_kit/`. La generación es determinista y comprueba antes de escribir que **todo el euskera** (glosario, consignas, respuestas, variantes y huecos) aparece, línea por línea, en el corpus de frases cortas literales de las dos fuentes. Las unidades anteriores no se tocan.

### Fuentes (no se copia el material)

Los materiales de terceros viven solo en `materiales_locales/` (ignorada por Git). El repositorio contiene únicamente frases cortas como modelo, con su cita.

| Id | Fuente | Dónde se consultó | Condiciones | Consulta |
|---|---|---|---|---|
| R15 (`OSATEK`) | Osakidetza / OSATEK, *Guía de recepción en los centros de OSATEK* (versión actualizada), apartados «B) Recepción presencial a pacientes en los centros» y «C) Cómo responder a llamadas» (pp. impresas 20-23), con traducción al castellano. | https://www.osakidetza.euskadi.eus/contenidos/informacion/osk_ostk_uso_euskera_osatek/es_def/adjuntos/guia-de-recepcion-en-los-centros-de-Osatek-version-actualizada.pdf | PDF guardado el 11/12/2026 solo en `materiales_locales/` (SHA-256 `a23cc67f…017c`); no se descargó nada nuevo y no se incorpora al repositorio. No declara licencia abierta para este uso; se enlaza y se citan frases cortas. | 14/12/2026 |
| MODELS | Gobierno Vasco, *Modelos de conversaciones: castellano-euskera* (*Hizketa-ereduak*, 1.ª ed. 2015): «08. Dar las gracias», «Recibir al cliente / proveedor» y saludos sueltos. | https://www.euskadi.eus/contenidos/informacion/6503/es_2415/adjuntos/ModelosdeConversaciones_CAST.pdf | PDF ya guardado en `materiales_locales/` el 11/12/2026 (D07, D09, D11 y D12); no se descargó nada nuevo y no se incorpora al repositorio. | 14/12/2026 |

## Permiso y límites

Material original creado para la práctica personal solicitada, en la vía `source_checked_personal`. Las fuentes se consultan y enlazan; no se incorporan sus textos completos. Cantidad citada: 11 frases cortas de la guía de OSATEK (de las decenas que contiene) y 5 del PDF del Gobierno Vasco; ninguna pasa de una frase.

La guía de OSATEK está escrita **para el personal de recepción**: casi todas las frases son del personal hacia el paciente. Por eso la unidad las practica sobre todo para **entenderlas** (tareas de traducción al español) y solo escribe las más simples (saludos, gracias y entregar un papel). No se usan las frases clínicas (marcapasos, contraste, colonoscopia), las de quejas ni las de llamadas por cambio de cita.

**No hay frases en euskera inventadas.** Adaptaciones de lectura documentadas:

- donde la guía da dos opciones separadas por barra se toma la primera: `hitzordua/zita` → `hitzordu`, `ostirala/barikua` → `ostirala`, `hitzordurik/zitarik` → `hitzordurik`; `Karneta/Nortasun-agiria` son dos palabras distintas y se deja literal. La guía mezcla batua con variantes occidentales (`zita`, `barikua`) y se prefiere `hitzordu`;
- `Egun on.`, `Arratsalde on.` y `Eskerrik asko.` se admiten con punto final (en la guía llevan coma o van seguidos de más texto);
- `Hemen duzu ziurtagiria` es literal, sin punto final, como en la guía;
- los huecos de las tareas 12 y 13 se rellenan con `pisatzen`, `altuera`, `zaitezke` y `ziurtagiria`, palabras que salen de las propias frases;
- los títulos de glosario son los de las fuentes.

Criterios de selección y contraste (resumen por frase):

- **Confirmadas literalmente por la segunda fuente** (OSATEK y PDF coinciden): `Egun on.`, `Arratsalde on.` y `Eskerrik asko.`.
- **Estructura o palabra confirmada, no la frase:** `Karneta/Nortasun-agiria utziko didazu, mesedez?` (el PDF da `NANa utziko didazu, mesedez?`) e `Itxarongelara joan zaitezke.` (el PDF solo trae `itxarongelara` en `Pasa itxarongelara bitartean, arren.`).
- **Una sola fuente (OSATEK):** `Izen-abizenak, mesedez?`, `Zenbat pisatzen duzu?`, `Zein altuera duzu?`, `Baduzu hitzordurik emaitzak jasotzeko?`, `Hemen duzu ziurtagiria` y `Hitzordua duzu azaroaren 7an, ostirala, 12:00etan, Zumarragako Ospitalean.`. Cada explicación lo indica.
- **needs_review:** la producción libre (tarea 14), siempre.
- **Traducciones propias:** sinónimos españoles como «Me deja el DNI, por favor», «¿Cuánto pesas?», «¿Qué altura tienes?» o «Puedes ir a la sala de espera» son del autor, no de la guía (marcados en el manifiesto). Las traducciones principales son las de la guía.

Reglas de corrección:

- Euskera aceptado: la frase de la fuente y la misma frase sin el signo final. Cualquier otra formulación queda `needs_review`, no «incorrecta».
- Se rechazan solo alternativas documentadas con otro significado (carnet/tarjeta, peso/altura, sala de espera/consulta, buenos días/buenas tardes, hueco invertido).
- Español aceptado: la traducción de la guía o la propia declarada, con y sin signos de apertura/cierre y con y sin tildes.
- La producción libre (tarea 14) siempre queda `needs_review`, aunque coincida con el modelo.

## Limitación declarada

Sin revisor humano, la fiabilidad se limita a lo comprobable en documento. Lo que cada fuente no documenta (otras formas de tratamiento, otras personas del verbo, otras formas dialectales, otro orden de palabras) queda fuera de la unidad o como respuesta pendiente de revisión, nunca como «incorrecto». La guía mezcla batua con variantes occidentales y no es una norma de la lengua. El esquema de personal admite solo el objetivo `reading`; por eso el manifiesto lo declara así aunque se teclee. Solo la lógica y la interfaz se comprueban con pruebas automáticas; no se ha contrastado con audio ni con hablantes. **Esta unidad es práctica de frases, no asesoramiento médico ni administrativo.**
