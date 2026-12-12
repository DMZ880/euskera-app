> **Licencia:** este contenido se publica bajo MIT; ver [LICENCIA_CONTENIDO.md](../LICENCIA_CONTENIDO.md). Las referencias a «uso personal» o «permiso privado» describen la puerta técnica de la app, no una restricción de licencia.

# Procedencia D06b · 11/12/2026

## Encargo y procedencia

El usuario encarga mejorar el esquema de las unidades: D06 («Lugares y servicios») se resuelve casi siempre eligiendo una letra (acierto al azar del 33–50 %) y sus variantes están casi vacías. D06b añade, sobre **las mismas dos fuentes públicas de D06**, actividades en las que se **escribe** la respuesta, con variantes y respuestas rechazadas explícitas. D06 no se modifica: su hash está en cada paso completado y en cada tarjeta guardada, así que cambiarla habría invalidado el progreso existente.

La IA (Claude) redacta las consignas en español, explicaciones, soluciones, variantes, negativas y la selección de vocabulario. No hay revisor humano ni dictamen profesional. El nivel A1 es una propuesta de diseño; no es certificación. Cada artefacto JSON del manifiesto declara `generated_ai`, SHA-256, bytes y relaciones. El identificador exacto del modelo no se registra en el manifiesto; queda declarado como evidencia ausente.

Se genera con `prototipo_b07n/evidencias/d06b/create-unit.py` sobre el kit `prototipo_b07n/evidencias/unit_kit/` (esquema v2). La generación es determinista y comprueba antes de escribir que **todo el euskera** (glosario, consignas, respuestas, variantes y huecos) aparece literalmente en el corpus de las fuentes.

## Permiso y límites

Material original creado para la práctica personal solicitada, en la vía `source_checked_personal`. Las fuentes se consultan y enlazan; no se incorporan su PDF ni su hoja. **No hay diálogos ni frases en euskera inventados:** todo el euskera es literal de las dos fuentes (la única adaptación es leer la barra de «eskuinetara/ezkerretara» como dos frases, una por lado, igual que D06). No se generalizan reglas.

- Euskera aceptado: la frase de la fuente y la misma frase sin el signo final. Cualquier otra formulación queda `needs_review`, no «incorrecta».
- Se rechazan solo alternativas documentadas con otro significado (otro lugar, la dirección contraria, ir/estar invertidos, cerca/lejos).
- Español aceptado: la traducción oficial de AISA 2 (p.42) y, para las demás frases, traducciones propias (la tabla de Hizketan es euskera-alemán), con y sin signos de apertura/cierre y con y sin tildes. Los sinónimos españoles añadidos a mano («queda lejos/cerca») son criterio del autor, no de las fuentes.
- La producción libre (tarea 10) siempre queda `needs_review`, aunque coincida con el modelo.
- Las dos fuentes son las que consultó D06 el 11/12/2026; para D06b no se han vuelto a descargar ni a comprobar contra el PDF.

## Limitación declarada

Sin revisor humano, la fiabilidad se limita a lo comprobable en documento. Lo que cada fuente no documenta (otros lugares, otras flexiones, otro orden de palabras) queda fuera de la unidad o como respuesta pendiente de revisión, nunca como «incorrecto». El esquema de personal admite solo el objetivo `reading`; por eso el manifiesto lo declara así aunque se teclee: es escritura guiada de frases modelo, no expresión libre.
