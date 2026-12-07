# Experiencia de usuario

## Experiencia personal 0.2.0 · 07/12/2026

Se sustituye la columna técnica por navegación Estudiar/Repaso/Progreso/Mi plan/Materiales/Audio/Ajustes. Catálogo automático y orden por nivel declarado, tarjetas con Empezar/Continuar y pasos recorridos; una actividad central con explicación, fuentes y acción siguiente. Ayuda/modelo y ejercicios anteriores consultables, tablas de horarios legibles y respuestas vacías bloqueadas. Borrador conservado al cambiar de sección, vocabulario→repaso directo; copias/privacidad/notas/licencias en Ajustes. Ventana amplia con sidebar y composición adaptable a ancho/escala. [Pruebas y alcance](../prototipo_b07n/evidencias/ux/RESULTADOS.md). No presenta recursos externos como lecciones integradas ni completa el curso pendiente.

## B27 — accesibilidad acotada — 06/12/2026

Foco visible en controles y textos de lectura, entrada al paso/corrección, estados seleccionados y anuncios polite; privacidad/borrado con Cancelar inicial y retorno del foco. Texto 100/150/200 % de sesión y scroll, sin rediseño ni cambio global de navegación. La acepción de lectura sigue accesible después de responder con su origen real. [Contrato y evidencia](B27_ACCESIBILIDAD_PRIVACIDAD.md).

## Flujo B15 (04/12/2026)

En la pantalla existente se muestra carga pendiente, máximo por sesión (1–100) e inicio de repaso. La tarjeta pide recordar antes de revelar y entonces habilita las cuatro valoraciones; al guardar muestra próxima fecha. Todas las tarjetas conservan fecha futura visible tras reabrir, estado de pausa y acción de reanudar. Aplazar al próximo día no es valorar ni olvidar. Carga/pausa no penalizan dominio lingüístico; contenido sin admisión no se muestra ni se valora. No se rediseñan tema ni navegación. [Contrato y evidencia](B15_REPASO_FSRS.md).

## Flujo B14

En una lección admitida, seleccionar la forma asociada al paso, ver acepciones, elegir una, editar la frase y guardar. Las tarjetas muestran forma antes de revelar significado/contexto y ofrecen edición de frase/nota. Si el origen deja de estar admitido, se indica que no está disponible y no se muestra su texto. [Límites de validación](B14_VOCABULARIO.md).
Objetivo: estudiar con claridad y continuidad en Windows y Android. No mostrar detalles del runtime en el flujo de una lección salvo que ayuden a decidir disponibilidad, privacidad o tiempo de espera.

## Pantallas
| Pantalla | Acción principal | Información necesaria |
|---|---|---|
| Inicio | Continuar sesión | Próxima tarea, tiempo realista, repasos pendientes y estado IA discreto. |
| Plan | Elegir/reordenar trabajo | Competencias, prerrequisitos, ajuste de carga y razón de recomendación. |
| Unidad/lección | Comprender y practicar | Objetivo, explicación breve, ejemplos y progreso de tarea. |
| Respuesta/feedback | Revisar y repetir | Qué fue válido, qué revisar, fuente y opción impugnar. |
| Escucha | Entender audio | Repetición, pausa, velocidad, transcripción revelable después del intento. |
| Pronunciación | Escuchar/grabarse/comparar | Referencia/variedad, permiso micro, reproducción y borrado. Sin score fonético falso. |
| Conversación | Hablar libremente | Turno activo, terminar/cancelar, transcripción editable, modo de corrección. |
| Tutor | Resolver duda | Respuesta, fuente abrible, incertidumbre y consulta de seguimiento. |
| Diccionario | Consultar/añadir tarjeta | Acepción, ejemplo, forma/lemma y origen. |
| Repaso | Recuperar antes de revelar | Tarjeta, audio opcional, valoración de recuerdo y carga ajustable. |
| Evaluación | Realizar tarea nueva | Instrucción, ayudas permitidas, cobertura por destreza y limitaciones de estimación. |
| Progreso | Decidir refuerzo | Retención diferida, tareas nuevas, errores confirmados, tiempo activo. |
| Materiales | Consultar/importar | Privado/público, procedencia, licencia y disponibilidad offline. |
| Ajustes/datos | Controlar privacidad y conexión | Audio guardado, borrado/exportación, PC emparejado, revocación y accesibilidad. |

## Flujos
- Primera apertura: objetivo y carga → elegir contenido inicial → aviso claro de almacenamiento local → primera tarea. Descargar modelos no es obligatorio.
- Lección: escuchar/leer → responder → feedback → segundo intento → tarea de transferencia → repaso seleccionado.
- Palabra: seleccionar → consultar acepción contextual → añadir tarjeta → confirmación editable.
- Grabación: pulsar grabar → permiso en contexto → indicador visible → detener → comparar → guardar voluntariamente o descartar.
- Conversación: ver si PC disponible → iniciar → pulsar/soltar o terminar → confirmar transcripción si hace falta → oír respuesta → resumen de correcciones configurado.
- Sincronización: emparejar con código temporal → confirmar identidad del PC → intercambiar eventos → ver último éxito/conflictos → poder revocar.

## Estados de fallo
PC apagado: indicar qué funciones necesitan conexión y ofrecer continuar la lección. ASR dudoso: editar/regrabar sin calificación. Tutor sin evidencia: reconocer duda y enlazar referencia. Micrófono denegado: modo texto y explicación de permiso. Audio que tarda: cancelar y repetir. Contenido con permiso desconocido: consulta privada o enlace según acciones autorizadas; no botón de publicación activo.

## Windows y Android
Windows: navegación lateral, lectura y ejercicio simultáneos si cabe; atajos y foco visible. Android: navegación inferior, una tarea principal por pantalla, controles grandes de voz, teclado que no tape respuesta y reanudación tras suspensión. Guardar intento antes de cambio de orientación/ciclo de vida.

Fuentes escalables, contraste adecuado, feedback por texto además de color/sonido, subtítulos/transcripciones, controles etiquetados para lector, hit targets cómodos y ausencia de penalización temporal automática. El euskera debe renderizar sin truncar sufijos importantes.

## Métricas que evitar
No presentar una racha como competencia, porcentaje de unidades como nivel ni WER como pronunciación. Panel por destreza con muestras y fecha. No usar castigos, vidas o paywalls; gamificación opcional y secundaria.

## B19 — Progreso (05/12/2026)

Acceso Progreso junto a lecciones, en el tema y recorrido existentes. Muestra periodo de 30 días/fecha, tiempo medido por fechas, recuerdo con muestras, predicción separada, cinco destrezas con ayudas/pendientes/retiradas, transferencia y resumen reservado mínimo. Actualizar progreso recalcula; Practicar esta recomendación abre la propuesta explicable B17 y mantiene alternativas. Medición opcional desactivada al abrir, Iniciar/Pausar medición de estudio; abrir Progreso pausa. Impugnar corrección de práctica retira evidencia tras confirmación, sin alterar respuesta original ni fabricar confirmación. Sin banco/datos hay estado vacío útil. [Cómo comprobar Windows y límites](B19_PANEL_PROGRESO.md).
