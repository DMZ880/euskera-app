# Observación de apertura de fuente · 06/12/2026

Después de `:desktop:guidedConsultationWindows --args=first`, ejecutado con escritorio Windows normal, el botón de producto **Abrir fuente · HABE-A1E01** abrió una pestaña Brave titulada `A1E01i.pdf`. Se comprobó mediante Computer Use (`@oai/sky`, selección de la única ventana con ese título) y captura de la ventana del navegador, sin navegar a mano a la URL ni usar un abridor simulado.

La barra mostraba la URL oficial `ikasbil.eus/documents/20928/15578709/A1E01i.pdf/0502112b-830e-4207-b1af-ea4a53bfd4bb#page=2`. El visor indicaba **2 / 3**. Se vio la guía del profesor, §3.1 y los tres patrones de presentación; también §3.2. Coincide con el localizador de la ficha sobre omisión de ni. Esta observación comprueba carga/lectura de la fuente, además de la entrega de URI que verifica la prueba automática.

El árbol de accesibilidad del visor incluía un aviso de fallo en descarga de archivos de extracción de texto, aunque la página se renderizó y el árbol también contenía texto del documento. No se atribuye al visor PDF accesibilidad completa. No se almacena el árbol completo ni la captura en el repositorio para evitar incorporar páginas de la obra y detalles de otras pestañas del usuario. La observación no es dictamen profesional.

El primer intento dentro del sandbox no pudo abrir el navegador y mostró la recuperación prevista; el mismo código fuera de esa restricción completó el recorrido. Logs separados preservan ambos resultados. No se cambió código, navegador predeterminado, registro, permisos o ajustes de seguridad para conseguirlo.

## Inspección final reanudada

Tras una interrupción por Escape, el usuario autorizó expresamente retomar. Completada en el main normal de `:desktop:run` (JDK 25), con perfil aislado `build/b22-visual-profile`: acceso visual desde B20, guía etiquetada, selección de ficha sin ni, explicación/ejemplos/límites/fuente legibles y sin recortes al desplazar. Pulsado el botón de fuente desde la ficha: nueva pestaña Brave con la URL fija y PDF en **2 / 3**, §3.1 visible. De vuelta a la app, confirmación «Fuente enviada al navegador». Cerrada la ventana de prueba por su X. Sin tocar perfil personal ni código; no se copian páginas externas al repositorio.
