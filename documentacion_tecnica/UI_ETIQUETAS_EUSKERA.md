# Etiquetas en euskera de la interfaz

14/12/2026. El menú principal muestra el nombre de cada sección en euskera, con el castellano debajo. Estas etiquetas **no tienen fuente citada**: las propuso la sesión de diseño y están pendientes de revisión, igual que una frase de «una sola fuente». No forman parte de ninguna unidad, no se corrigen ni se puntúan y no pasan a tarjetas.

| Sección | Euskera (pendiente de revisión) | Castellano | Nombre accesible (no cambiar) |
|---|---|---|---|
| Inicio | Gaur | Hoy | Ir a inicio |
| Unidades | Ikasi | Unidades | Ir a estudiar |
| Repaso | Errepasoa | Repaso | Ir a repaso |
| Progreso | Aurrerapena | Progreso | Abrir progreso |
| Más | Gehiago | Audio, materiales y ajustes | Ir a más |

Dónde están: `StudyDestination` en `prototipo_b07n/shared/src/main/kotlin/eu/euskera/prototype/StudyTheme.kt` (campo `basque`). Cambiar una etiqueta allí no afecta a las pruebas, que pulsan el nombre accesible.

Para quien revise (por ejemplo, en el hilo de Reddit): basta con confirmar o corregir cada palabra como nombre de sección de una aplicación de estudio.

Las frases grandes de la pantalla Hoy y de las portadas **sí** salen del contenido: son la `form` del vocabulario de cada unidad y, cuando lo hay, su ejemplo literal (`meaning_es` → «…; en *Ejemplo*»), sin modificar el euskera.
