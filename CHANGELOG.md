# Historial de cambios

07/12/2026. Resumen de cambios que afectan a uso, mantenimiento y datos; no es una lista de releases públicas. Las fechas son las de la documentación/evidencia de cada hito. Los códigos Bxx son hitos, **no números de versión de la app**. [Cómo actualizar](documentacion_tecnica/GUIA_MANTENIMIENTO.md) · [Backlog](documentacion_tecnica/BACKLOG.md).

## 0.5.0 · primera versión pública para descargar · 20/12/2026

Primera versión pensada para que otras personas la descarguen y la usen. Contenido: las 12 unidades actuales y la interfaz F1–F4 con las mejoras de uso diario.

- Versión `0.5.0` en el paquete de Windows y en el texto que copia «Señalar un fallo».
- Nuevo `evidencias/personal_0.5.0/package-windows.ps1`: genera `entrega/Personal-0.5.0` y el zip de release `entrega/Euskera-0.5.0-windows-x64.zip` (con su `.sha256`), con un LEEME para el público: abrir sin instalar, aviso de SmartScreen, datos solo en el equipo, tutor y voz no incluidos y cómo señalar fallos. `run-checks.ps1 -Block Package` lo usa en lugar del de 0.4.0.
- README reescrito para quien llega de fuera: descarga, qué trae, qué no trae, aviso de que no hay revisión profesional y cómo avisar de un fallo. La parte de desarrollo pasa al final.
- `Abrir-Euskera.cmd` apunta a la entrega 0.5.0.

## Sin versionar · interfaz: mejoras del uso diario (lección, progreso, ajustes, menos texto) · 20/12/2026

Respuesta a cuatro quejas del autor tras usar la app: la tarjeta de lección apelotonada, los ajustes en una franja anticuada, un progreso gris y con mucho texto y demasiado texto de relleno en general. No se añade ningún texto en euskera.

- **Lección.** Arriba, una banda con el color de la unidad y chips (← Unidades, Explicación y modelo, Repetir un ejercicio, Medir el tiempo); la medición de estudio pasa de Progreso a ese chip. Cada paso lleva su etiqueta de fase y el euskera va en grande junto al altavoz. Se ocultan los criterios genéricos de rúbrica. El resultado sale en una banda verde (aceptada), roja (aún no) o azul (pendiente de revisión) con mensajes cortos (`LessonFeedback`). Las fuentes de la corrección son chips con el dominio; la URL completa queda en la descripción accesible. El tutor no aparece si no está disponible, el vocabulario va en chips y «Siguiente paso →» toma el color de la unidad. Piezas nuevas en `LessonLayout.kt`.
- **Ajustes de pantalla.** El engranaje abre un menú desplegable a la derecha, bajo el propio engranaje, en lugar de la franja de arriba.
- **Progreso.** Dos indicadores de color (tiempo de estudio y palabras que recuerdas), la recomendación, una línea por destreza y el resto plegado tras «Ver detalle», también los recuentos del banco reservado. La barra y «N de M tareas» de cada destreza solo salen si las unidades asignan tareas a esa destreza (antes se veía «0 de 0 tareas» con la barra vacía), y la línea ya no repite el nombre de la destreza.
- **Anillo de foco.** Toma el color del texto que rodea: dentro de una banda de resultado ya no dibuja un recuadro blanco.
- **Menos texto.** Se recortan explicaciones de relleno en Ajustes y datos, Mi plan, Evaluación, Materiales y Tutor.
- Pruebas: las comprobaciones de Windows se adaptan a los textos nuevos (constantes de `LessonFeedback`, fuentes por descripción accesible, textos de Progreso; `WindowsUiSmoke` abre «Ver detalle» antes de leer el banco reservado) sin dejar de comprobar lo mismo.

## Sin versionar · interfaz F4: señalar fallos, diferencia al fallar, Escuchar y repetir, primera vez y modo concentración · 16/12/2026

Lo aprobado en la maqueta F4, para cerrar la interfaz antes del paquete 0.5.0. No se añade ningún texto en euskera: todo lo nuevo está en castellano y las frases que se escuchan salen tal cual de las unidades.

- **Señalar un fallo.** Al pie de cada paso (y en *Escuchar y repetir*) hay un enlace con una bandera. Abre un diálogo: qué ocurre (el euskera de la app está mal, mi respuesta también vale, la explicación confunde, el audio se oye mal, otra cosa), un comentario opcional de hasta 500 caracteres y la casilla «Incluir mi respuesta», **desmarcada al empezar**. Debajo se ve el texto exacto que se copia: versión de la app, unidad y versión, paso, tarea y versión, tipo y, solo si se marcan, la respuesta y el comentario. Sin nombre, rutas ni fecha. Cada línea va sangrada con cuatro espacios para pegarla como bloque de código en Reddit o en un issue. «Guardar y copiar» la guarda en el equipo y la pone en el portapapeles. **No se envía nada.**
- **Más › Fallos señalados.** Lista de lo guardado, con «Copiar todos», «Guardar como .txt…» y Copiar/Borrar en cada uno. Se guardan en `content-reports.json` dentro del perfil (máximo 200; un archivo dañado se rechaza, no se reemplaza en silencio). No entran en la copia de seguridad y el borrado del perfil también los borra.
- **Diferencia al fallar.** Una respuesta rechazada muestra al momento tu respuesta encima de la respuesta contrastada más parecida: lo que cambia aparece tachado en la tuya y resaltado en la otra, letra a letra si la palabra es casi igual. Si queda pendiente de revisión no hay rojo ni tachado: la comparación espera tras el botón «Comparar con la respuesta contrastada», subraya en azul y ofrece «Mi respuesta también vale», que abre el diálogo de fallo con ese tipo elegido. Solo se muestra; la evaluación no cambia. Mayúsculas y NFC siguen la regla de comparación de la tarea.
- **Escuchar y repetir** sustituye a *Escuchar y grabar*. Una frase en grande de la unidad abierta por última vez (líneas en euskera de sus textos de lectura, sin cabeceras de fuente, tablas ni nombres de quien habla), tres botones grandes (Escuchar con la voz Antton, Grabarme hasta 10 s con el aviso de siempre, Escucharme), velocidad 0,75×/1×/1,25× para la voz y la grabación, y la lista «Más frases de esta unidad». Desaparecen el tono técnico y los detalles WAV. El audio propio de una lección sigue disponible como botón secundario. No hay traducción de cada frase porque las unidades no la traen por línea.
- **Icono de altavoz único.** Todos los botones «Escuchar … con voz sintética» pasan a ser el mismo botón redondo con un altavoz dibujado en código (un cuadrado mientras suena, para parar). Iconos nuevos `SpeakerIcon`, `MicIcon` y `FlagIcon`, sin conjuntos de terceros.
- **Primera vez.** En un perfil nuevo o borrado, antes de los menús, una pantalla con cuatro avisos (todo se queda en el equipo; el euskera está contrastado con fuentes pero sin revisión profesional; cómo señalar un fallo; las respuestas imprevistas quedan pendientes, no son error), «Empezar» y «Por qué existe esta app». Se marca con el archivo `first-run-seen` del perfil; borrar el perfil la vuelve a mostrar en el siguiente arranque.
- **Modo concentración.** Con una lección abierta, o durante una sesión de repaso, desaparecen el menú, las subsecciones y el pie. La cabecera muestra «Salir», el título de la unidad, «paso N de M» y un segmento por paso; el engranaje sigue ahí. «Salir» vuelve a Hoy y la lección se queda donde estaba. Se quita de la lección el «Paso N de M» y la barra que ahora están en la cabecera.
- Pruebas: nueva `ContentReportTests` (10, en `ci/required_checks.json`): texto del fallo sin datos personales y sin respuesta salvo marcada, límites, archivo dañado, fuera de la copia ZIP, marca de primera vez, diferencia por palabras y por letras, respuesta contrastada más cercana, frases de la unidad y `APP_VERSION` igual a `packageVersion`. `WindowsUiSmoke` comprueba la cabecera de concentración, la diferencia rechazada y pendiente, el diálogo con el portapapeles real, la lista de fallos (persistencia, borrado y ausencia tras restaurar la copia) y el panel de audio; pasa la pantalla de primera vez y sale del modo concentración al navegar. `StudyExperienceWindowsCheck` comprueba la pantalla de primera vez y que no vuelve a salir, y usa «Salir de la lección» antes de navegar; `PersonalDataWindowsCheck`, igual.

## Sin versionar · arranque: Hoy ya no se queda en «Cargando tus unidades» · 15/12/2026

Al reabrir un perfil con las 12 unidades, la app tardaba unos dos minutos en arrancar y en mostrar las unidades de Hoy; a veces la prueba de Windows (límite de 90 s) se quedaba esperando. No era un bloqueo, era lentitud: casi todo el tiempo se iba en comprobar rutas de archivo en Windows.

- **Reabrir sin reimportar.** Si el paquete fijado ya está instalado con el mismo hash de manifiesto (que fija todos sus archivos), no se vuelve a importar; antes, cada uno de los 12 se comparaba otra vez con los 12 instalados. Un paquete instalado que se haya modificado en disco sigue rechazándose igual.
- **Paquetes fijados verificados una vez.** La autoridad de contenido verifica los paquetes incluidos en la app una vez por catálogo, no en cada lectura de lecciones, unidad o vocabulario. Cada lectura del catálogo sigue validando su paquete instalado.
- **Cada archivo del catálogo se comprueba una vez** (ruta canónica y sin enlaces), no cuatro veces con la misma condición.
- Medido con el catálogo real en un perfil temporal: reabrir 80 s → 2 s; lista de lecciones 11 s → 1,5 s; unidades de Hoy 40 s → 3,5 s.
- Si la lectura de unidades falla tres veces, Hoy y Aprender dejan de mostrar la barra de carga sin fin: dicen «No se han podido leer tus unidades. Tu progreso sigue guardado.» y ofrecen «Volver a intentarlo».
- Pruebas nuevas en `PersonalPracticeTests` (mínimo 11 → 14): reabrir sirve las mismas lecciones sin reimportar, los paquetes fijados se verifican una vez y una copia instalada alterada se sigue rechazando.

## Sin versionar · interfaz: menos aire de plantilla · 15/12/2026

Cambios elegidos por el autor (A–E) tras revisar guías sobre cómo evitar el aspecto genérico de las interfaces generadas con IA. No se ha descargado nada: sonidos, trazos y sello se generan en código y las fuentes son las de Windows.

- **A · Sonidos propios.** Al corregir suenan dos notas ascendentes si la respuesta se acepta y una nota grave y suave si aún no (sin zumbido de error); al terminar una unidad, un arpegio corto. Las respuestas pendientes de revisión no suenan. Se sintetizan en `StudySounds.kt` (notas punteadas con dos armónicos, ataque de 4 ms, caída exponencial, fundido final, pico al 22 % de la escala) y nunca son el único aviso. Interruptor «Sonidos al corregir» en el engranaje (encendido; vale para la sesión, como el modo y el tamaño).
- **B · Tipografía de cartel.** Números de unidad, frases de las portadas, «paso N de M» y el contador de repaso usan Bahnschrift Condensed (incluida en Windows 10/11; en otro sistema, la fuente de títulos).
- **C · Menos tarjetas.** `StudyCard` deja de ser una caja con borde: es un filete negro grueso sobre el bloque, como un cuaderno impreso. El resumen de repaso de Hoy, igual. Portadas y frase de Hoy pasan a esquinas rectas y sin borde; los controles conservan un radio pequeño.
- **D · Detalles a mano.** Subrayado de trazo irregular (determinista por semilla, con una segunda pasada de tinta) bajo la sección activa del menú y bajo la frase de Hoy. Sello girado con el número de la unidad y una marca, sin texto, en las portadas de unidades terminadas y al terminar una lección.
- **E · Voz propia.** Nuevo bloque «Por qué existe esta app» en *Ajustes y datos*, en primera persona. **Es un borrador para que el autor lo reescriba con sus palabras**: solo recoge hechos de `VISION_PRODUCTO.md` y no lleva nombre. El filtro de portadas sin resultados dice algo concreto según el filtro.
- Pruebas nuevas `StudyCraftTests` (5, en `ci/required_checks.json`): duración, volumen máximo, inicio y final sin chasquido y determinismo de cada sonido; trazo a mano estable por semilla y dentro de su franja.

## Sin versionar · interfaz: engranaje de pantalla y menú plegable · 15/12/2026

- La cabecera deja de mostrar los botones de tamaño de texto y modo claro/oscuro. En su lugar, un **engranaje** («Ajustes de pantalla», con estado desplegado/plegado) despliega bajo la cabecera un panel con el tamaño del texto (100/150/200 %), un interruptor claro/oscuro y el botón «Borrar respuestas, progreso y tarjetas…». Ese botón abre el **mismo** borrado del perfil que *Ajustes y datos*, directamente en el paso de confirmación (sigue haciendo falta marcar «Entiendo el alcance…»); el resultado se muestra en un aviso encima del contenido. Escape pliega el panel y devuelve el foco al engranaje; los controles conservan sus nombres accesibles («Tamaño de texto 100/150/200», «Modo oscuro»). Engranaje y flechas se dibujan en código: no se añade ningún conjunto de iconos.
- Menú lateral: **Aurrerapena/Progreso** y **Gehiago/Más** llevan una flecha («Subsecciones de Progreso», «Subsecciones de Más») que solo despliega o pliega sus subsecciones (*Mi plan*; *Escuchar y grabar*, *Materiales*, *Ajustes y datos*), sin navegar. Así *Mi plan* sigue abriéndose sin pasar por el panel de Progreso, que pausa la medición. El grupo de la subsección abierta aparece desplegado. En ventana estrecha no cambia nada.
- El diálogo de borrado del perfil se extrae a `PrivacyEraseDialog` y `eraseProfile` (mismo texto y comportamiento) para usarlo desde los dos sitios. Color nuevo `HeaderPanel` con su contraste en `StudyThemeTests`.
- Pruebas: `WindowsUiSmoke` despliega el grupo con su flecha (o, sin menú lateral, abre la sección) y abre el engranaje para los ajustes de pantalla; `StudyExperienceWindowsCheck` despliega los grupos antes de *Mi plan* y *Ajustes y datos*, abre el engranaje para el 200 % y comprueba que el borrado desde el engranaje exige la confirmación y que cancelar conserva los datos.

## Sin versionar · interfaz F2+F3: menú y pantalla Hoy · 14/12/2026

- La app arranca en **Hoy**: la frase de la unidad en curso en grande, con su significado, el botón para escucharla y uno solo para seguir; al lado, cuántas palabras toca repasar hoy y tres de ellas; debajo, las 12 unidades como portadas de color en cuadrícula, con filtro (todas, empezadas, sin empezar) y la unidad en curso marcada. Las frases salen del vocabulario de cada unidad, sin alterar el euskera.
- Menú de 5 secciones sin numerar, con el euskera delante: Gaur/Hoy, Ikasi/Unidades, Errepasoa/Repaso (con el número de tarjetas pendientes), Aurrerapena/Progreso y Gehiago/Más. *Mi plan* pasa a ser subsección de Progreso; *Escuchar y grabar*, *Materiales* y *Ajustes y datos*, de Más. En ventana ancha las subsecciones se ven bajo su sección en el menú lateral (así *Mi plan* no pasa por el panel de Progreso, que pausa la medición del tiempo); en ventana estrecha, como pestañas encima del contenido. Las etiquetas en euskera están [pendientes de revisión](documentacion_tecnica/UI_ETIQUETAS_EUSKERA.md). Se conservan todos los nombres accesibles anteriores y se añaden «Ir a inicio» e «Ir a más».
- La cabecera muestra los días de esta semana con estudio. Se quitan los titulares de relleno («Hoy es un buen día…», «Cada práctica cuenta»…), la ruta «TU ESPACIO / …» y las etiquetas en mayúsculas; los avisos de privacidad quedan en una línea al pie. Títulos y portadas usan Bahnschrift (fuente de Windows; en otro sistema, la del sistema) y los botones dejan la monoespaciada. La ventana se llama «Euskera».
- Pruebas: nueva `TodayPanelTests` (5, en `ci/required_checks.json`). El enrutado de `WindowsUiSmoke` abre la sección principal si una subsección no está a la vista.

## Sin versionar · interfaz F1: tema · 14/12/2026

- Nuevo tema: fondo marfil (`#FFFAF0`), texto `#121212` y cabecera negra con el lauburu en amarillo, dibujado con arcos de circunferencia (no se copia ninguna ilustración). Sin fuentes nuevas: se usa la del sistema, con numeración monoespaciada.
- Modo oscuro nuevo y tamaño de texto (100/150/200 %) siempre a mano en la cabecera. El modo oscuro arranca según el sistema; los dos ajustes valen para la sesión. El tamaño de texto sale de *Ajustes y datos* y conserva sus etiquetas de accesibilidad («Tamaño de texto 100/150/200»).
- Cada unidad tiene su color (12 tonos, en el orden del catálogo), visible en la lista de lecturas y en la lección abierta.
- Prueba nueva `StudyThemeTests` (7, en `ci/required_checks.json`): contraste AA del texto en claro y oscuro, cabecera, bordes y los 12 tonos de unidad.

## Sin versionar · unidad D13 «Cita médica» · 14/12/2026

- Nueva unidad **D13 · Cita médica** (`euskera.personal.cita`, [procedencia](contenido_personal_d13/ORIGEN_PERSONAL.md)): entender lo que se oye en la recepción de un centro de salud (nombre, carnet/DNI, peso, altura, cita para resultados, certificado, sala de espera, fecha y lugar de la cita) y escribir saludos, gracias y la entrega de un papel, 15 actividades, todas tecleadas (0 % de acierto al azar), una de ellas `review` (producción libre). Fuente principal: la guía de recepción de Osatek (Osakidetza), ya guardada en `materiales_locales/`; no se descargó nada nuevo y no se incorpora al repositorio. Se añade `www.osakidetza.euskadi.eus` a los dominios de fuente admitidos.
- Segunda fuente, parcial y con límite declarado: los *Modelos de conversaciones* del Gobierno Vasco confirman literalmente `Eskerrik asko.`, `Egun on.` y `Arratsalde on.`, la estructura de `… utziko didazu, mesedez?` (con `NANa`) y solo la palabra `itxarongela`. El resto (peso, altura, cita, certificado, nombre y apellidos, fecha y lugar) es de **una sola fuente**. La guía es para el personal de recepción y mezcla batua con variantes occidentales (`zita`, `barikua`): donde da dos opciones se usa la primera (`hitzordu`, `ostirala`, `hitzordurik`). La producción libre es siempre `needs_review`.
- Pruebas nuevas `PersonalAppointmentTests` (3, en `ci/required_checks.json`): respuestas, variantes y rechazos; recarga de progreso y tarjetas; y que el progreso y las tarjetas guardados de D06, D11 y D12 siguen intactos (con las huellas fijadas). Las listas exactas de lecciones de `PersonalDataTests` (12), `PersonalPlacesWriteTests`, `PersonalHoursTests`, `PersonalDrinksTests`, `PersonalLikesTests`, `PersonalMorningsTests`, `PersonalFamilyTests` y `PersonalWeatherTests` incluyen ahora D13. Las unidades anteriores no cambian.

## Sin versionar · unidad D12 «El tiempo» · 13/12/2026

- Nueva unidad **D12 · El tiempo** (`euskera.personal.tiempo`, [procedencia](contenido_personal_d12/ORIGEN_PERSONAL.md)): decir qué tiempo hace (llover, nevar, viento, nubes, niebla, frío, calor, buen y mal tiempo) y preguntar por el tiempo de hoy, 15 actividades, todas tecleadas (0 % de acierto al azar), una de ellas `review` (producción libre). Fuentes: la lista pública de HABE *Frase a frase: Eguraldia* (leída en el navegador, no se descargó nada; 11 de sus 17 expresiones) y los *Modelos de conversaciones* del Gobierno Vasco («04. Eguraldia»), ya guardados en `materiales_locales/`.
- Segunda fuente, con límite declarado: el PDF confirma literalmente `Haizea dabil`, `Behe-lainoa dago` y `Zer eguraldi dago gaur?` (HABE escribe `Ze`; se aceptan las dos), y solo la **estructura** de `ari du`, `egiten du` y `Eguraldi … dago`. `Elurra ari du`, `Hodeituta dago` (el PDF da `Lainotuta`) y `Eguraldi txarra dago gaur` son de una sola fuente; `Euria hasi du` solo está en el PDF. Cada explicación lo dice.
- Pruebas nuevas `PersonalWeatherTests` (3, en `ci/required_checks.json`): respuestas, variantes y rechazos; recarga de progreso y tarjetas; y que el progreso y las tarjetas guardados de D06 y D11 siguen intactos (con las huellas de D06, D10 y D11 fijadas). Las listas exactas de lecciones de `PersonalDataTests` (11), `PersonalPlacesWriteTests`, `PersonalHoursTests`, `PersonalDrinksTests`, `PersonalLikesTests`, `PersonalMorningsTests` y `PersonalFamilyTests` incluyen ahora D12. Las unidades anteriores no cambian.
## Sin versionar · unidad D11 «Mi familia» · 13/12/2026

- Nueva unidad **D11 · Mi familia** (`euskera.personal.familia`, [procedencia](contenido_personal_d11/ORIGEN_PERSONAL.md)): nombrar a los parientes más cercanos (padres, tía, tío, primos, abuelos) y preguntar por ellos, 15 actividades, todas tecleadas (0 % de acierto al azar), una de ellas `review` (producción libre). Fuentes: la ficha pública de HABE *Familia-izenak* (*Dokuteka*, Ingura A1; leída en el navegador, no se descargó nada) y los *Modelos de conversaciones* del Gobierno Vasco, ya guardados en `materiales_locales/`. La unidad prevista sobre la cafetería (R09) se descartó: D08 ya usa 9 de las 10 filas utilizables de esa ficha.
- Segunda fuente, con límite declarado: el PDF del Gobierno Vasco confirma los **nombres** de los parientes y una pregunta de cortesía por el padre, no las frases completas de HABE. `neba` («el hermano de nuestra madre») solo lo respalda HABE: el PDF lo da como forma bizkaina de «hermano». Se descarta la línea `Gu beren semea-alabak gara.` (posible errata). Varias traducciones de la ficha son libres (con barra: «nuestras/os primas/os») y la consigna lo avisa.
- Pruebas nuevas `PersonalFamilyTests` (3, en `ci/required_checks.json`): respuestas, variantes y rechazos; recarga de progreso y tarjetas; y que el progreso y las tarjetas guardados de D06, D09 y D10 siguen intactos. Las listas exactas de lecciones de `PersonalDataTests`, `PersonalPlacesWriteTests`, `PersonalHoursTests`, `PersonalDrinksTests`, `PersonalLikesTests` y `PersonalMorningsTests` incluyen ahora D11. Las unidades anteriores no cambian.
## Sin versionar · unidad D10 «Mi mañana y mis horarios» · 13/12/2026

- Nueva unidad **D10 · Mi mañana y mis horarios** (`euskera.personal.mananas`, [procedencia](contenido_personal_d10/ORIGEN_PERSONAL.md)): contar qué haces por la mañana, cuándo empiezas a trabajar y hasta qué hora haces algo, 15 actividades, todas tecleadas (0 % de acierto al azar), una de ellas `review` (producción libre). Fuentes: el diálogo público de HABE *Eskolen ordutegia* (*Comienza a hablar*; leído en el navegador, no se descargó nada) con los turnos que D07 no usa, y la norma 203 de Euskaltzaindia, ya guardada en `materiales_locales/`.
- Segunda fuente, con límite declarado: la norma 203 confirma que `arte` marca el límite de una hora (`Zer ordu arte?`, `ordu bata arte`) y la forma `ordu biak`, no las frases completas del diálogo. La rutina, el desayuno y el turno solo los respalda HABE y cada explicación lo dice. Algunas traducciones de la ficha son libres y la consigna lo avisa; las de `ordu bata arte` y `Zer ordu arte?` son propias.
- Pruebas nuevas `PersonalMorningsTests` (3, en `ci/required_checks.json`): respuestas, variantes y rechazos; recarga de progreso y tarjetas; y que el progreso y las tarjetas guardados de D06 y D09 siguen intactos. Las listas exactas de lecciones de `PersonalDataTests`, `PersonalPlacesWriteTests`, `PersonalHoursTests`, `PersonalDrinksTests` y `PersonalLikesTests` incluyen ahora D10. Las unidades anteriores no cambian.
## Sin versionar · unidad D09 «Qué me gusta y cómo estoy» · 12/12/2026

- Nueva unidad **D09 · Qué me gusta y cómo estoy** (`euskera.personal.gustos`, [procedencia](contenido_personal_d09/ORIGEN_PERSONAL.md)): decir qué te gusta y qué prefieres y describir cómo estás (hambre, sed, frío, calor, bien, mal, fácil, difícil), 15 actividades, todas tecleadas (0 % de acierto al azar), una de ellas `review` (producción libre). Fuentes: la lista pública de HABE *Frase a frase: características, situaciones, preferencias* (leída en el navegador; no se descargó nada) y los *Modelos de conversaciones* del Gobierno Vasco, ya guardados en `materiales_locales/`.
- Segunda fuente, con límite declarado: el PDF del Gobierno Vasco confirma la **estructura** de gustar y preferir con frases de trato formal o de tercera persona, no las frases literales en primera persona de HABE. Los estados (`Gose naiz`, `Hotz naiz`…) y el resto solo los respalda HABE y cada explicación lo dice. Se descartan `Badaukat gogoa` (traducciones contradictorias) y `Lanak ematen dizkit`.
- Pruebas nuevas `PersonalLikesTests` (3, en `ci/required_checks.json`): respuestas, variantes y rechazos; recarga de progreso y tarjetas; y que el progreso y las tarjetas guardados de D06 y D08 siguen intactos. Las listas exactas de lecciones de `PersonalDataTests`, `PersonalPlacesWriteTests`, `PersonalHoursTests` y `PersonalDrinksTests` incluyen ahora D09. D05, D06, D06b, D07 y D08 no cambian.
## Sin versionar · unidad D08 «¿Qué quieres beber?» · 11/12/2026

- Nueva unidad **D08 · ¿Qué quieres beber?** (`euskera.personal.bebidas`, [procedencia](contenido_personal_d08/ORIGEN_PERSONAL.md)): ofrecer y entender bebidas y pedir cafés, 15 actividades, todas tecleadas (0 % de acierto al azar), una de ellas `review` (producción libre). Fuentes: dos fichas públicas de HABE (Ingura A1), *Edarien izenak* y *Zer kafe eskatuko duzu?*, leídas en el navegador; no se descargó ningún archivo.
- Limitación declarada: no hay una segunda fuente normativa que contraste estas frases (a diferencia de D07); las dos fichas son del mismo editor y solo respaldan sus propias frases. La fila inicial en castellano de la segunda ficha no se usa como traducción.
- Pruebas nuevas `PersonalDrinksTests` (3, en `ci/required_checks.json`): respuestas, variantes y rechazos; recarga de progreso y tarjetas; y que el progreso y las tarjetas guardados de D06 y D07 siguen intactos. Las listas exactas de lecciones de `PersonalDataTests`, `PersonalPlacesWriteTests` y `PersonalHoursTests` incluyen ahora D08. D05, D06, D06b y D07 no cambian.

## Sin versionar · mantenimiento: kit en la CI y secuencia · 12/12/2026

- Los 10 tests Python del kit de unidades (`prototipo_b07n/evidencias/unit_kit`) entran en la CI: nuevo paso en el workflow y `unit_kit` en `python_suites` de `ci/required_checks.json` (`min_tests: 10`).
- `contenido_personal_d05/SECUENCIA.md` refleja ya D06, D06b, D07 y D08.
- Revisión de texto de terceros en los paquetes personales: B20, D05 y B32 son textos y diálogos originales con fuentes enlazadas y paráfrasis; D06, D06b, D07 y D08 usan solo frases cortas literales con cita, y el kit rechaza euskera fuera del corpus citado. No se detectó copia extensa; no se modificó ningún paquete publicado.

## Sin versionar · unidad D07 «¿A qué hora abre y cierra?» · 11/12/2026

- Nueva unidad **D07 · ¿A qué hora abre y cierra?** (`euskera.personal.horarios`, [procedencia](contenido_personal_d07/ORIGEN_PERSONAL.md)): horas y horarios, 14 actividades, todas tecleadas (0 % de acierto al azar). Fuentes: Gobierno Vasco, *Modelos de conversaciones* (pp. impresas 22-25), contrastada con la norma 203 de Euskaltzaindia (§14, CC BY-NC-SA 3.0 ES) y con un diálogo de HABE. Solo frases cortas como modelo; los PDF viven en `materiales_locales/` (no en Git). Aparece después de D06b y antes de B32.
- Contraste documentado: no se usan las lecturas de 24 horas de la fuente principal (la norma las considera poco habituales), ni `ordubata` (posible errata), y la grafía `gutxi gora behera` / `gutxi gorabehera` queda pendiente de revisión.
- Pruebas nuevas `PersonalHoursTests` (3, en `ci/required_checks.json`): respuestas, variantes y rechazos; recarga de progreso y tarjetas; y que el progreso y las tarjetas guardados de D06 y D06b siguen intactos. D06 y D06b no cambian.

## Sin versionar · esquema v2 de unidades y D06b · 11/12/2026

- Nuevo kit de creación de unidades (`prototipo_b07n/evidencias/unit_kit`, [guía](prototipo_b07n/evidencias/unit_kit/LEEME.md)): actividades de escribir en euskera, de traducir al español y de huecos, con variantes automáticas, respuestas rechazadas explícitas, informe de acierto al azar y una guarda que impide euskera que no sea literal de las fuentes citadas. Lo no contrastado se deja en `needs_review`.
- Nueva unidad **D06b · Lugares y servicios: escribir** (`euskera.personal.lugares-escritura`, [procedencia](contenido_personal_d06b/ORIGEN_PERSONAL.md)): 11 actividades, todas tecleadas (0 % de acierto al azar), sobre las mismas dos fuentes públicas de D06. Aparece justo después de D06 en el catálogo.
- D06 no cambia (mismos bytes y huella): su progreso y sus tarjetas guardadas siguen válidos; la prueba `savedD06ProgressAndCardsSurviveTheArrivalOfD06b` lo comprueba.

## Sin versionar · limpieza solo Windows · 11/12/2026

- Nuevo [VISION_PRODUCTO.md](VISION_PRODUCTO.md): meta, alcance y decisiones; sustituye al backlog y a las especificaciones anteriores como guía de desarrollo.
- Retirados del repositorio `androidApp` y el gateway B21 simulado, con sus pasos de CI y scripts. Copia previa disponible en la etiqueta `backup/pre-limpieza-2026-12-11`. El sync interno de borrados y copias se conserva (lo usan privacidad y B16).
- Voz de lectura definitiva: Antton.
- Carpeta local `materiales_locales/` (ignorada por Git) para materiales de terceros; aviso de privacidad actualizado a solo Windows.

## Personal 0.4.0 · tutor y voz locales · 11/12/2026

- Solo Windows (Android fuera de alcance desde el 10/12). Tutor de texto local (Latxa con llama.cpp; citas solo de fragmentos comprobados del curso) y voz de lectura en euskera (piper, voz Antton), ambos en el PC y sin nube. Requieren la carpeta `_ia`; sin ella, el estudio funciona igual.
- Runtime empaquetado con `java.net.http`. Mismo perfil y base que 0.3.0 (SQLite4, ZIP2): se abre sin migración. Entrega en `prototipo_b07n/entrega/Personal-0.4.0`; la 0.3.0 se conserva. [Paquete, hashes y pruebas](prototipo_b07n/evidencias/personal_0.4.0/README.md).
- CI: verificador de resultados por ejecución (`ci/`), artefactos de diagnóstico y bloque `Logic` local que ya no puede dar verde sin ejecutar. [Detalle](documentacion_tecnica/CI.md).

## Personal 0.3.0 · D04/D05 · 08/12/2026

- Unidad original Nombre y residencia: siete actividades, variantes contrastadas, producción abierta pendiente, ficha nueva de transferencia y tres expresiones guardables en FSRS.
- Catálogo en orden educativo y botón para abrir cada fuente de una corrección, con respuesta conservada y aviso si el navegador no puede abrirla.
- Comprobación de origen de tarjetas en segundo plano: evita leer y verificar paquetes durante el dibujado del repaso. Estado de espera, revalidación al revelar y comprobación actual antes de valorar.
- Catálogo compartido Windows/Android, autorización por huellas independiente y pruebas de actualización desde catálogo anterior, reapertura y conservación de tarjetas/progreso. SQLite4 y ZIP2 se mantienen; B20/B32 no cambian de bytes ni versión.
- [Fuentes, procedencia, cobertura y límites](contenido_personal_d05/README.md); [resultados y paquetes](prototipo_b07n/evidencias/d05/RESULTADOS.md). El proyecto completo y la aceptación física siguen pendientes.

## Personal 0.2.0 · corrección de experiencia · 07/12/2026

- Catálogo automático, navegación y tema propios, lectura central con progreso, tablas legibles, modelo consultable, bloqueo de respuestas vacías y vocabulario→repaso.
- Corrige etiqueta A1 errónea de B32, navegación de Progreso y foco del repaso. Ajustes reúne copias, privacidad, texto y notas; Materiales enlaza recursos verificados.
- Entrega Windows personal con runtime y APK Android personal; nuevas pruebas de navegación/reapertura/escala y Android aislado. [Resultados exactos](prototipo_b07n/evidencias/ux/RESULTADOS.md).
- SQLite4/ZIP2/eventos/FSRS y bytes/permisos de las dos lecturas conservados. No completa curso A1–B2, IA/voz ni sync por red; no actualiza la prueba pública B28.

## Sin publicar · B29 · 07/12/2026

- Tanda1: guía de instalación, primer uso y B16; entrada desde README. MSI/APK contrastados por SHA con B28. Windows aislado: copia/restauración/reapertura desde payload extraído; instalación nueva bloqueada por 1638.
- Tanda2: guía de actualización/compatibilidad, opciones reales de backend, trazabilidad sin secretos y límites; backlog actualizado con evidencia reutilizada.
- Cambios **solo documentales**. No cambia versión de app, esquema, formato ZIP, código, CI ni empaquetado. Sin reconstrucción/suites nuevas. Instalación por usuario independiente y aceptación completa B29 pendientes. [Checkpoint](prototipo_b07n/evidencias/b29/RESULTADOS.md).

## Entrega local de prueba 0.28.1 · B28 · 07/12/2026

- MSI Windows x64 por usuario con runtime incluido; directorio final de programa `EuskeraB28TrialApp` separado del perfil `EuskeraB28Trial`. APK con ID `eu.euskera.prototype.b28trial`, versionCode 281 y versionName 0.28.1-local-trial.
- Catálogo público vacío explícito; exclusión de B20/textos derivados privados, cuarentena y fixtures. Auditoría de payload/tablas/streams/avisos y fuentes correspondientes; R8 reduce recursos Android no usados. No elimina el flujo personal.
- Actualización observada de un registro sintético: Windows 0.2.8→0.28.1 y Android 28→281 en emulador. No equivale a migrar todos los datos personales ni a aceptación Moto.
- MSI `NotSigned`, APK firmado Android Debug. Sin publicación final; permisos/términos/firma y aceptación pendientes. [Paquetes exactos y SHA](prototipo_b07n/evidencias/b28/PACKAGES.json), [resultados y límites](prototipo_b07n/evidencias/b28/RESULTADOS.md).
- Integrado mediante PR#27, merge `74f549f6348c5f582b98aa48d8a9e3c9fcda3b7e`, base verificada al comenzar B29. Los «sin commit/merge» del informe B28 describen su entrega original, no el estado posterior de integración.

## Datos y acceso · B25–B27 · 06–07/12/2026

- B25: paridad offline Android comprobada en ámbitos concretos de emulador; sin aceptación física global. [Resultados B25](prototipo_b07n/evidencias/b25/RESULTADOS.md).
- B26: esquema SQLite físico4 para motor de eventos, diario/identidad/cursores y borrados terminales; replay b26-1. B16 conserva ZIP 2/snapshot lógico3, sin pares/diario. **LAN deshabilitada**, sin sincronización PC↔Moto aceptada. [Contrato B26](documentacion_tecnica/B26_SYNC_EVENTOS.md).
- B27: foco/teclado/semántica y gestión explícita de datos privados; marca `private_data_erased` b27-1 y limpieza de datos/copias internas. Sin cambiar SQLite 4 ni ZIP 2. Una app anterior no garantiza aplicar esa protección de borrado. Lectores y aceptación física siguen pendientes. [Contrato B27](documentacion_tecnica/B27_ACCESIBILIDAD_PRIVACIDAD.md).

## Práctica personal y herramientas locales · B17–B24 · 05–06/12/2026

- Plan/métricas con incertidumbre y evaluaciones reservadas separadas; B20 ofrece la unidad personal contrastada con fuentes, sin revisión profesional ni piloto longitudinal iniciado.
- B21: gateway localhost simulado/autenticación DPAPI Windows. B22: consulta preescrita con fuentes. B23: turnos escritos predefinidos, sin inferencia ni voz. B24: selección personal de errores acotados, sin corrector general. No son un tutor o interlocutor IA aprobado.
- [Uso personal B20](contenido_personal_b20/README.md), [B21](prototipo_b07n/gateway_b21/README.md), [B22](documentacion_tecnica/B22_CONSULTA_GUIADA.md), [B23](documentacion_tecnica/B23_PRACTICA_POR_TURNOS.md), [B24](documentacion_tecnica/B24_ERRORES_CONFIRMADOS.md).

## Progreso, tarjetas y copias · B10–B16 · 03–05/12/2026

- Eventos versionados conservan originales y trazas; recorrido vinculado a versión/hash del contenido, sin reevaluación retroactiva. Tarjetas/notas y FSRS con versiones/fechas originales. Contenido ausente no borra historia ni crea aprobación editorial.
- B16 incorpora copia portátil personal ZIP v2, previsualización, confirmación, conflictos y restauración idempotente; v1 solo subconjunto técnico. Catálogo/autoridad/modelos/credenciales/audio efímero fuera. La versión física actual y extensiones B26/B27 prevalecen sobre descripciones históricas de esquema.
- [B10](documentacion_tecnica/B10_EVENTOS_MIGRACIONES.md), [B12](documentacion_tecnica/B12_LECCION_A1.md), [B15](documentacion_tecnica/B15_REPASO_FSRS.md), [B16 y pruebas](documentacion_tecnica/B16_EXPORTACION_IMPORTACION.md).
