# Euskera: informe de pendientes y plan de desarrollo

**Actualización de continuidad, 08/12/2026:** el [informe de cierre efectivo](INFORME_CONTINUIDAD_CIERRE_2026-12-08.md) recoge la entrega 0.3.0 en `ac3bc01` y el orden vigente C01–C12. D04/D05 ya se han ejecutado; no repetir el siguiente bloque de la sección 7.2. Este documento conserva los requisitos, el diagnóstico y T01–T30 como referencia histórica y de aceptación.

**Fecha de corte:** 7 de diciembre de 2026, después de la entrega personal 0.2.0.

**Fecha objetivo solicitada:** 8 de diciembre de 2026 por la tarde, hora de Madrid.

**Base de código examinada:** `6fa0364afa27191d703ad33a4ff928416de0bebb`, rama `fix/experiencia-estudio-windows`.
**Naturaleza del informe:** diagnóstico y plan ejecutable. Las propuestas y pruebas pendientes de este documento no se presentan como realizadas.

## 1. Dictamen y encargo que debe cumplirse

La aplicación ha mejorado respecto a la pantalla de prototipo anterior, pero **el producto completo no está terminado**. Existe un núcleo de estudio y persistencia probado; todavía no hay un curso suficientemente desarrollado, tutor generativo, conversación oral, corrector libre ni sincronización PC–móvil operativa. La aceptación física y parte de la accesibilidad siguen abiertas.

El encargo del usuario exige revisar las ramas y sus informes, contrastar la documentación con la aplicación real, mejorar de forma sustancial su estética y facilidad de uso, comprobar la utilidad y suficiencia del contenido y sus fuentes, desarrollar lo pendiente con eficiencia y terminar con una **prueba funcional estricta que permita detectar y corregir los fallos**. El objetivo temporal es mañana por la tarde. No basta con producir informes, sumar PR o conseguir compilaciones correctas.

La meta educativa original es apoyar el aprendizaje desde cero hacia **B1 funcional**, con **B2 condicionado al desempeño**. R15 contempla un itinerario A1–B2 por destreza; dos lecturas no lo cumplen. La meta de aprendizaje en doce meses tampoco es un plazo de desarrollo ni una acreditación que pueda emitir la app. Véanse [requisitos](REQUIREMENTS.md), [pedagogía](PEDAGOGY.md) y [viabilidad original](../INFORME_VIABILIDAD.md).

**Decisión operativa propuesta:** continuar sobre la base actual, cerrar primero una experiencia educativa completa y utilizable, ampliar contenido con trazabilidad y resolver los huecos funcionales por incrementos verificables. Conservar todos los requisitos pendientes. Una entrega personal estabilizada para el 8 de diciembre debe describirse como tal; no sustituye, por cambio de nombre, la aplicación completa solicitada.

No hay evidencia que permita garantizar todas las prestaciones pendientes para el 8 de diciembre. El cronograma de la sección 8 es una propuesta para obtener el mayor avance comprobable dentro del plazo y detectar pronto cualquier incumplimiento, sin ocultarlo hasta la entrega.

### Lectura y uso del informe

1. [Estado real](#2-estado-real-de-partida), [carencias](#3-qué-falta-para-cumplir-los-requisitos) y [mejoras de interfaz](#4-qué-debe-mejorar-en-interfaz-y-facilidad-de-uso).
2. [Contenido y utilidad](#5-contenido-qué-ampliar-y-cómo-comprobar-su-utilidad) y [suficiencia de fuentes](#6-fuentes-suficiencia-carencias-y-trabajo-necesario).
3. [Tareas y siguiente bloque](#7-backlog-operativo-y-prioridades), [cronograma del 8 de diciembre](#8-plan-para-el-8-de-diciembre-por-la-tarde) y [ruta de terminación](#9-ruta-posterior-para-terminar-el-producto).
4. [Prueba estricta](#10-prueba-funcional-estricta), [criterios de terminado](#11-criterios-para-decir-terminado) y [entregables](#12-entregables-que-deben-quedar-al-cerrar-cada-incremento).
5. [Reglas contra el estancamiento](#13-reglas-para-que-el-desarrollo-no-vuelva-a-estancarse), [riesgos](#14-riesgos-y-respuestas-prácticas) y [evidencias](#15-evidencia-consultada-y-límites-de-este-informe).

## 2. Estado real de partida

### 2.1 Repositorio y ramas

La auditoría anterior examinó 29 referencias remotas, los cuerpos de 30 PR y la documentación pertinente: 1.326 referencias históricas y 315 versiones documentales distintas. Las ramas B09/B12 que no eran ancestros exactos de main contenían merges históricos, sin implementación propia pendiente de recuperar. No se encontró una aplicación completa o un rediseño terminado oculto en otra rama. El detalle verificable está en la [auditoría integral](AUDITORIA_ENTREGA_2026-12-07.md), [índice de informes](../prototipo_b07n/evidencias/ux/INFORMES_RAMA.json) e [inventario de revisión](../prototipo_b07n/evidencias/ux/REVISION.json).

La mejora de experiencia está subida en la [PR #31](https://github.com/DMZ880/euskera/pull/31), en borrador al cierre del desarrollo anterior. Ambos controles de GitHub pasaron para `6fa0364`: [ejecución de CI](https://github.com/DMZ880/euskera/actions/runs/47915977617). Este informe comprueba el estado local y usa aquella evidencia; no implica una nueva consulta del estado remoto ni una nueva ejecución de las pruebas.

No se deben repetir las 29 ramas en cada sesión. Basta revisar el delta desde este commit, cambios de requisitos y fallos nuevos. Las limitaciones «sin iniciar el siguiente hito» de los encargos históricos no deben interpretarse como una orden actual de detener el desarrollo autorizado.

### 2.2 Qué puede utilizarse ahora

| Área | Capacidad existente | Límite que debe quedar visible |
|---|---|---|
| Entrega Windows personal | EXE con runtime y lanzador directo, sin necesitar Gradle para estudiar | Apertura inspeccionada con perfil sintético; falta aceptación limpia independiente y uso sostenido |
| Android personal | APK debug 0.2.0, aplicación `eu.euskera.prototype` | Emulador probado; no instalado ni aceptado en el Moto por esta revisión |
| Interfaz | Estudiar, Repaso, Progreso, Mi plan, Materiales, Audio y Ajustes; catálogo automático | El rediseño mejora estructura y legibilidad; su facilidad real para una persona sin instrucciones debe medirse |
| Contenido | B20: presentación/identificación, 9 ejercicios y 12 pasos; B32: horarios/avisos de autobús, 6 actividades y 8 pasos | Solo dos lecturas personales; A1/A2 propuestos, sin curso completo ni revisión profesional inventada |
| Respuestas | Soluciones y variantes contrastadas, explicación, fuentes y pendientes ante respuestas no cubiertas | No es un corrector general de euskera |
| Vocabulario y repaso | Tarjeta contextual Ni→yo, notas, historial y FSRS 5.0 | Cobertura muy pequeña; memoria de tarjeta no equivale a dominio lingüístico |
| Plan y progreso | Recomendaciones explicables, muestras y cobertura; progreso conservado | Poco contenido y ningún banco real suficiente impiden una adaptación rica o asignación de nivel |
| Datos | SQLite4, copias ZIP2, migraciones, deduplicación, recuperación y controles de privacidad | Faltan escenarios nativos/volumen/uso sostenido y aceptación física completa |
| Consulta | Seis fichas locales con citas y abstención | No es un tutor generativo conectado |
| Turnos | Cuatro consignas escritas con texto del usuario | No interpreta la respuesta; no es conversación libre ni oral |
| Audio | Reproducción, pausa, velocidades, grabación voluntaria y comparación técnica | Faltan referencias educativas integradas y validación física de audibilidad/captura |
| Sincronización | Motor por eventos entre perfiles aislados | LAN deshabilitada; faltan canal seguro y cliente Android |

La entrega pública B28 0.28.1 contiene **cero lecciones**. No debe ofrecerse como actualización educativa de la versión personal 0.2.0. Sus audiencias y numeraciones son distintas.

### 2.3 Evidencia técnica disponible

Los [resultados consolidados](../prototipo_b07n/evidencias/ux/RESULTADOS.md) y [VERIFICACION.json](../prototipo_b07n/evidencias/ux/VERIFICACION.json) registran:

- 260/260 pruebas JVM, sin fallos, errores ni omisiones.
- Siete recorridos Windows: experiencia directa, unidad B20, unidad B32, smoke de datos, consulta, turnos y errores confirmados.
- Android: 27 pruebas de contenido y 16 de copias; recorrido de UI en emulador API36.1 con cierre forzado, nuevo proceso, persistencia y texto al 200 %.
- APK y lint correctos: cero errores, cuatro advertencias y cuatro sugerencias, sin suprimir comprobaciones.
- Apertura del EXE entregado y catálogo/primer paso observados; JAR empaquetado idéntico al compilado; inventario SHA-256 de 210 archivos de entrega.
- Moto, audio físico y lectores de pantalla hablados: **NOT_RUN**.

Estos resultados evitan rehacer trabajo ya demostrado. No demuestran utilidad pedagógica a largo plazo, accesibilidad hablada, una sesión real en Moto ni capacidades IA que no existen.

## 3. Qué falta para cumplir los requisitos

Estados: **parcial** = hay implementación útil pero falta alcance o aceptación; **ausente** = la prestación solicitada no está conectada; **experimental** = solo puede ofrecerse tras validación específica. No se asigna un porcentaje de avance: no se ha acordado una ponderación de requisitos que lo justifique.

### 3.1 Requisitos funcionales R01–R20

| ID | Estado al corte | Trabajo pendiente y criterio de cierre |
|---|---|---|
| R01 Windows/Android | Parcial | Instalación y actualización personales claras, prueba limpia sin herramientas de desarrollo y recorrido físico Moto sin pérdida de estado |
| R02 Unidades completas | Parcial | Secuencia con objetivo, prerrequisitos, explicación, ejemplo, práctica, producción y evaluación; todas las actividades deben tener una finalidad comprobable |
| R03 Variantes y corrección | Parcial | Ampliar repertorio contrastado; revisar errores de aceptación/rechazo; desconocido pendiente, nunca incorrecto por simple falta de coincidencia |
| R04 Audio y grabación | Parcial | Referencias autorizadas, transcripción cuando proceda, escucha/comparación útil y aceptación de permisos, rutas, velocidades, audibilidad y limpieza en equipos reales |
| R05 Vocabulario y errores | Parcial | Más acepciones y ejemplos contextualizados, selección útil en unidades nuevas y errores confirmados con fundamento; conservar FSRS e historial |
| R06 Adaptación | Parcial | Catálogo suficiente, tareas nuevas por destreza, ajustes de carga y razón de cada recomendación; comprobar que no bloquea el aprendizaje por falta de datos |
| R07 Copias | Parcial | Flujo nativo Windows/Android con exportación/importación real, cancelaciones, poco espacio y perfil representativo; mantener idempotencia y rollback |
| R08 Procedencia y licencias | Parcial | Procedencia, acciones permitidas, estado de validación y autoría por cada nuevo artefacto; separar siempre audiencia personal y pública |
| R09 Offline y disponibilidad | Parcial | Repetir recorridos del paquete final sin red y con PC/servicio ausente; indicar dependencias de cada prestación sin bloquear estudio local |
| R10 Autoevaluación honesta | Parcial | Cobertura y muestras visibles; separar envíos, recuerdo, práctica asistida y transferencia; no emitir nivel por completar unidades |
| R11 Tutor con fuentes | Ausente como tutor real | Runtime/modelo permitido, recuperación autorizada, explicación es/eu y citas que respalden lo dicho; evaluación G2/G3 y abstención |
| R12 Conversación libre oral | Ausente | ASR, contexto, interlocución y TTS reales, transcripción editable, turnos/cancelación y modos de corrección; aceptación G1/G4/G5 |
| R13 Corrección libre escrita | Ausente como corrector general | Categorías soportadas explícitas, banco con frases correctas y errores, variantes y distinción norma/estilo; ninguna penalización automática de casos dudosos |
| R14 Sincronización PC–móvil | Parcial, sin transporte | TLS/identidad/emparejamiento, cliente y almacén seguro Android, revocación, reconexión y convergencia real en dos equipos |
| R15 Itinerario A1–B2 | Incompleto | Mapa curricular, autoría/contraste, cinco destrezas, transferencia y banco nuevo; B1 es meta principal y B2 condicionado, sin ocultar huecos |
| R16 Diagnóstico fonético | Experimental, NO-GO actual | Mantener sin puntuación. Solo reabrir con datos L2 permitidos, anotación y calibración G6; escuchar/grabarse sigue siendo útil |
| R17 Streaming/interrupción | Experimental | Después de conversación por turnos estable: VAD, interrupción, eco y cancelación medidos, sin colas obsoletas |
| R18 IA autónoma en Moto | Experimental | Verificar hardware, candidato, calidad eu, memoria, temperatura y latencia; no es requisito para estudiar offline |
| R19 Nivel integral automático | Experimental | Evidencia nueva por destreza y validación; mantener autoevaluación limitada mientras no exista |
| R20 Noticias/ejercicios generados | Experimental | Fuentes autorizadas y revisión antes de admitir contenido; los borradores generados no entran directamente al catálogo |

Gamificación, sinonimia amplia, otros sistemas operativos y publicación pública son secundarios frente al uso educativo. F25, equivalencia con ChatGPT Voice, y F54, redistribución sin permiso, no son promesas aceptables según la [matriz original F01–F58](../MATRIZ_VIABILIDAD.md). No se invierte tiempo de la entrega inmediata en aparentarlas.

### 3.2 Requisitos no funcionales

| ID | Pendiente concreto | Evidencia necesaria para aceptarlo |
|---|---|---|
| NF01 Economía | Mantener independencia de API y servidores contratados | Recorridos esenciales sin cuenta ni servicio externo; inventario de dependencias |
| NF02 Integridad | Nativos, fallos de espacio, volumen y continuidad entre versiones | Eventos y contenido preservados; doble importación sin duplicados; fallo revierte sin escrituras parciales |
| NF03 Privacidad | Aceptación real del micro, borrado y límites de copias externas | Micro/archivos liberados, voz excluida por defecto, sin respuestas ni secretos en logs; límites descritos |
| NF04 Rendimiento | Medir en dispositivos de destino, no estimar por sensación | p50/p95 y condiciones; meta propuesta de interacción local p95 ≤200 ms con contenido representativo |
| NF05 Accesibilidad | Teclado completo, lector hablado, TalkBack y escalas reales | Recorridos terminables sin ratón; foco/orden/etiquetas correctos y sin controles ocultos al 200 % |
| NF06 Trazabilidad IA | No hay resultados reales IA todavía | Modelo, revisión, prompt, fuentes y configuración vinculados a cada resultado; sin secretos |
| NF07 Voz | Calidad y tiempos eu sin medir de extremo a extremo | G1/G4/G5 por componente e integración; no extrapolar desde otros idiomas |
| NF08 Mantenibilidad | Mantener separación dominio/UI/adaptadores al ampliar | Contratos y cambios localizados; regresión pertinente; evitar reglas lingüísticas ad hoc en UI |
| NF09 Actualización | Nuevas unidades/versiones/modelos sin reinterpretar historia | Progreso anterior legible, referencias/versiones estables y migración explícita cuando haga falta |
| NF10 Instalación | Instalación/actualización limpia y permisos en contexto | Windows sin SDK y Android físico; sin privilegios innecesarios, conflicto de firma documentado si aparece |

## 4. Qué debe mejorar en interfaz y facilidad de uso

La nueva navegación, el catálogo automático, el borrador conservado y el feedback visible ya están implementados. Deben conservarse. Las siguientes son **mejoras y comprobaciones propuestas**, no una afirmación de que todos esos defectos se hayan observado en la versión 0.2.0.

| Zona | Mejora o comprobación | Aceptación observable |
|---|---|---|
| Primera apertura | Presentar qué se puede estudiar, una acción principal y almacenamiento local en lenguaje breve | Persona sin instrucciones abre la primera tarea en ≤60 s, sin tocar diagnósticos ni actualizar catálogo |
| Inicio | Destacar Continuar y explicar la siguiente tarea; evitar que siete secciones compitan visualmente | Identifica dónde retomar y cómo volver al catálogo sin ayuda |
| Catálogo | Objetivo, nivel propuesto, duración orientativa si se ha medido y cobertura real | Elige por lo que aprenderá; no confunde una lectura con un nivel completo |
| Actividad | Una consigna clara, input legible, controles consistentes y acción siguiente visible | Responde, entiende el feedback y continúa sin buscar un control fuera de pantalla |
| Respuesta pendiente | Explicar qué falta comprobar y qué puede hacer el alumno | Una variante no prevista no aparece como error ni reduce dominio |
| Ayuda y fuentes | Ayuda relevante al paso; fuente abrible con contexto suficiente | No hay botones vacíos; puede revisar la explicación y volver sin perder respuesta |
| Navegación móvil | Evaluar la navegación actual con teclado abierto y texto ampliado antes de cambiarla | Sección y acción principal accesibles; si la reorganización actual falla, simplificar con componentes existentes |
| Repaso | Aclarar recordar, revelar y valorar; explicar qué ocurre si no hay pendientes | Puede terminar sesión y entender la próxima fecha sin confundirla con una nota |
| Plan/progreso | Proponer una acción útil a partir de datos disponibles y mostrar lo que falta | No hay porcentajes o barras que aparenten dominio sin muestras; una recomendación abre la actividad correcta |
| Materiales | Distinguir referencia externa, contenido integrado y descarga autorizada | El usuario sabe qué necesita Internet y qué progreso registra la app |
| Audio | Entrada/salida, permiso, grabación y descarte claros; estados visibles | Puede cancelar, oírse y borrar sin intervención técnica; micro nunca se activa al volver por sí solo |
| Ajustes/datos | Copia/restauración con previsualización, progreso y resultado entendibles | Identifica archivo elegido, cancelación, conflicto y recuperación sin leer claves internas |
| Coherencia visual | Consolidar tema, tipografía, espacios, botones y estados; revisar capturas de todas las secciones | Sin estilos inconexos, recortes ni texto técnico en el recorrido ordinario; el color nunca es la única señal |
| Accesibilidad | Etiquetas, orden de Tab, foco visible, lector y 100/150/200 % | Todo el recorrido esencial es operable y los anuncios de resultado no desplazan información necesaria |

**Prueba de usabilidad propuesta:** una persona que no haya diseñado la pantalla realiza abrir→empezar→responder→comprender resultado→guardar tarjeta→repasar→cerrar/reabrir, sin indicaciones. Registrar tiempos, intervenciones, errores y puntos de duda. Meta inicial: recorrido en ≤10 minutos, cero bloqueos y cero ayudas para localizar acciones esenciales. Es un criterio operativo de producto, no una norma pedagógica ni una medición ya realizada. Una prueba con el propio desarrollador es preliminar y debe etiquetarse así.

La estética se valida junto a la tarea: lectura cómoda, jerarquía clara, controles consistentes y capturas sin defectos en ambas plataformas. No dedicar otra tanda a cambiar colores o iconos si continúan fallando el recorrido, el contenido o la restauración.

## 5. Contenido: qué ampliar y cómo comprobar su utilidad

### 5.1 Carencia principal

El motor admite más de lo que el catálogo enseña. Las dos unidades actuales trabajan lectura; no cubren de manera suficiente comprensión oral, producción escrita, producción oral e interacción. Añadir enlaces externos mejora el acceso a referencias, pero no incorpora actividades, feedback ni progreso educativo local.

El siguiente incremento debe ser una **unidad completa con una tarea comunicativa nueva**, vocabulario útil y transferencia, integrada en Windows/Android. No otra demostración técnica del motor ni una colección de frases sin secuencia. La cantidad de ejercicios por sí sola no determina la calidad.

### 5.2 Primera secuencia propuesta

La siguiente secuencia orienta la autoría; los niveles de las unidades nuevas son propuestas que deben contrastarse. No hay contenido nuevo admitido por escribir esta tabla.

| Orden | Objetivo comunicativo | Situación actual / siguiente incremento |
|---|---|---|
| 1 | Identificarse y comprender una presentación | Reutilizar B20, revisar entrada y salida de la unidad |
| 2 | Preguntar y comprender datos personales sencillos | Siguiente candidata para una unidad original; preguntas y respuestas con variantes respaldadas |
| 3 | Ubicar lugares y resolver una necesidad cotidiana | Contenido nuevo con lectura práctica y producción breve; evitar salto gramatical sin explicación |
| 4 | Comprender horarios y organizar una acción sencilla | Preparar prerrequisitos numéricos/horarios; situar B32 A2 cuando sean suficientes |
| 5 | Comprar o pedir algo con una finalidad concreta | Contenido nuevo y escucha autorizada; no solo traducción de vocabulario aislado |
| 6 | Describir rutinas, experiencias y planes | Construcción progresiva hacia A2 y después B1, con nuevas tareas y revisión de cobertura |

Cada fila debe mapearse a objetivos del currículo y cinco destrezas, indicando **cubierto / parcial / ausente**, prerrequisitos y actividad de transferencia. La primera secuencia no se rotula «A1 completo». La ampliación hacia B1 y B2 requiere descomposición posterior, evidencias por destreza y revisión, no rellenar automáticamente una tabla de niveles.

### 5.3 Ficha obligatoria antes de admitir una unidad

1. Identificador y versión, objetivo comunicativo y nivel propuesto con fundamento.
2. Prerrequisitos y relación con las unidades anterior y siguiente.
3. Explicación comprensible en español, ejemplos eu y consignas coherentes.
4. Lectura/escucha autorizada, práctica guiada, producción y tarea nueva de transferencia.
5. Soluciones, variantes previstas, negativos explícitos justificados y tratamiento de respuestas no cubiertas.
6. Feedback que explique la decisión y enlace al apartado de la fuente que la respalda.
7. Vocabulario con acepción y ejemplo contextual; no convertir automáticamente cada palabra en tarjeta.
8. Procedencia, generación si la hubo, acciones permitidas, estado de validación, revisor real cuando exista y hashes por artefacto.
9. Recorrido completo y reapertura en ambas plataformas, sin alterar progreso previo.
10. Limitaciones visibles. Contraste personal con fuentes y revisión profesional son estados diferentes.

Reutilizar el contrato editorial y el mecanismo de admisión existentes. No eliminar controles de procedencia para acelerar. La vía personal contrastada debe tener evidencia por artefacto y conservar las incertidumbres; no admite inventar revisores, permisos, soluciones o aptitud profesional. Un paquete incompleto queda fuera del catálogo de estudio y no bloquea el resto del trabajo de interfaz/datos.

### 5.4 Evaluación, adaptación y eficacia

- Separar completar una actividad, recordar una tarjeta y resolver una tarea nueva: son evidencias distintas.
- Crear tareas de transferencia que no reutilicen literalmente ejemplos ni soluciones de práctica.
- Mantener el banco reservado fuera de tutor/recuperación y de la selección de prompts.
- Usar tareas nuevas por destreza antes de recomendar avances de nivel; mostrar muestra, fecha, ayudas y cobertura.
- No rebajar una competencia por una variante pendiente, fallo de micrófono o mala transcripción.
- Mantener el piloto de cuatro semanas y retención diferida como evaluación longitudinal pendiente. No puede completarse durante la aceptación de mañana.

## 6. Fuentes: suficiencia, carencias y trabajo necesario

La investigación previa existe: fuentes iniciales, dossiers posteriores, muestras de libros y recursos oficiales. **Lo insuficiente es su transformación en contenido educativo contrastado y su validación de uso**, además de las capacidades IA no ensayadas. No se debe repetir toda la investigación general antes de producir el siguiente incremento.

| Recurso o expediente | Qué aporta según la revisión existente | Carencia / acción concreta |
|---|---|---|
| HABE/HEOC | Marco de objetivos y destrezas | Convertir descriptores pertinentes en mapa de unidades y tareas nuevas; no tratarlo como un curso importado |
| B20/B32 y sus dossiers | Respaldo concreto para las respuestas y variantes de las dos lecturas | Usar el mismo nivel de trazabilidad en cada ampliación; revisar que todas las respuestas están cubiertas |
| AISA y Bagoaz/Ikasbil | Material de iniciación y actividades audiovisuales de referencia | Seleccionar ficha y medio concretos, escuchar/revisar/transcribir según permiso; enlazar mientras no se pueda incorporar |
| Euskaltzaindia | Norma concreta; números/horas en la unidad A2 | Citar apartado y alcance exactos; no derivar reglas más amplias que lo que la fuente sostiene |
| Elhuyar | Consulta externa de significados | Mantener enlace; no hay una base offline autorizada demostrada para copiar |
| Dos libros locales | Gramática y ejercicios inspeccionados por muestras | No están revisados íntegros ni autorizados aquí para redistribución; no realizar OCR masivo como prerrequisito de toda la app |
| Medios locales AISA | Inventario de formatos, nombres y duraciones | Falta escucha/transcripción completa y validación del uso; inventariar no equivale a validar didácticamente |
| Hiru/Ikasten | Recurso del plan del usuario | Sesión autenticada no verificada; no depender de extracción ni afirmar que el curso está integrado |
| Modelos y estudios eu | Candidatos y evidencia documental de factibilidad | Faltan ejecución local, licencias por artefacto y bancos específicos; una ficha de modelo no acredita calidad docente |

Las URLs y localizadores comprobados en la revisión anterior están en la [auditoría](AUDITORIA_ENTREGA_2026-12-07.md), [SOURCES](../SOURCES.md) y [recursos educativos](EDUCATIONAL_RESOURCES.md). Este informe no añade una verificación web nueva de esos servicios ni recomienda una versión actual de modelo sin comprobarla.

**Proceso eficiente por actividad nueva:** fijar objetivo → localizar dos o más apoyos cuando sea necesario resolver una ambigüedad → redactar material original o autorizado → contrastar cada respuesta y variante → registrar el fundamento → integrar → recorrer y corregir. Dos fuentes no son una cuota suficiente por sí misma: lo decisivo es que respalden todas las afirmaciones pertinentes. Si hay discrepancia, dejar el punto pendiente o limitar el ejercicio.

Para audio: derechos de texto y voz, origen humano/sintético, transcripción y condiciones de uso por separado. Un tono de prueba demuestra una ruta técnica; no sustituye una referencia de habla educativa.

## 7. Backlog operativo y prioridades

Prioridades de este plan: **A, entrega y uso inmediato**; **B, completar el núcleo educativo**; **C, producto ampliado**; **X, investigación u opciones**. No sustituyen la clasificación histórica P1/P2/P3 de requisitos.

Los responsables son funciones del trabajo: Desarrollo ejecuta e integra; Validación registra lo observado; Contenido contrasta material. No implican personas contratadas, delegación ni agentes adicionales. Si lo realiza una sola persona/agente, las tareas se ejecutan secuencialmente y la validación independiente queda identificada cuando no esté disponible.

| ID / prioridad | Trabajo y responsable funcional | Dependencia | Criterio de aceptación y evidencia |
|---|---|---|---|
| D01 / A | Fijar baseline y entrada de entrega. Desarrollo | Commit actual | Abrir paquete correcto, verificar versión/hash, identificar delta y conservar perfil; sin volver al B28 vacío |
| D02 / A | Observar primer uso y corregir bloqueos principales. Desarrollo + Validación | D01 | Recorrido de sección 4 sin guía; registrar problemas antes/después, sin nueva arquitectura de navegación salvo necesidad observada |
| D03 / A | Cerrar adaptación visual, teclado y foco. Desarrollo + Validación | D02 | Windows estrecho y Android con teclado, 100/150/200 %, sin recortes; lector hablado separado y con resultado real |
| D04 / A | Fijar primera secuencia y objetivo de la unidad siguiente. Contenido | R02/R15 y unidades actuales | Mapa de objetivo/destreza/prerrequisito, huecos visibles y una candidata definida, sin reabrir investigación general |
| D05 / A | Crear e integrar una unidad original útil con vocabulario. Contenido + Desarrollo | D04 y evidencia por artefacto | Ficha completa de sección 5.3; soluciones/variantes contrastadas, transferencia y recorrido en ambos hosts. No publicarla si queda incompleta |
| D06 / A | Aceptar Moto, audio y accesibilidad física. Validación + Desarrollo | Paquete candidato, equipo disponible y referencia permitida | Matriz física con observador/versión/ruta y resultados reales. Corregir fallos; lo no ejecutado sigue abierto |
| D07 / A | Probar copias nativas y actualización. Validación + Desarrollo | D01, perfil sintético representativo | Exportar/importar mediante selectores reales, repetir, cancelar, reabrir y actualizar sin pérdida; prueba de poco espacio aislada |
| D08 / A | Congelar candidato, ejecutar batería estricta y corregir. Desarrollo + Validación | Cambios admitidos D02–D07 | Sección 10 sobre el mismo candidato, cero críticos/mayores abiertos en flujos declarados y evidencia ligada al paquete |
| D09 / A | Empaquetar y entregar con límites exactos. Desarrollo | D08 | Lanzador/APK adecuados, hashes, guía breve, estado de requisitos y fallos conocidos; ninguna función ausente presentada como terminada |
| D10 / B | Ampliar secuencia y catálogo progresivamente. Contenido + Desarrollo | D05 y revisión de cobertura | Cada unidad admite vocabulario/transferencia; matriz por cinco destrezas avanza con material real, no con enlaces |
| D11 / B | Banco nuevo, plan útil y medición de estudio. Contenido + Desarrollo | D10, autoridad real del banco | Tareas reservadas independientes, cobertura suficiente, recomendaciones explicables y tiempo real medido sin fabricar datos |
| D12 / B | Datos y rendimiento representativos. Desarrollo + Validación | Perfil sintético/volumen declarado | Pruebas de interrupción, espacio, versiones, privacidad, p95 y sesión Moto de 20 min; datos originales conservados |
| D13 / C | Tutor textual y corrección de categorías limitadas. Desarrollo + Contenido | Datos/artefactos permitidos, modelo/runtime evaluables | Recuperación y citas reales; G2/G3, abstención, variantes y comparación de fallos; R11/R13 siguen parciales fuera de cobertura |
| D14 / C | ASR y TTS eu reales por separado. Desarrollo + Validación | Datos/voz/modelos permitidos y hardware conocido | G1 y G4, silencio/ruido/errores L2; texto editable y síntesis identificada, sin diagnóstico fonético |
| D15 / C | Conversación real por turnos. Desarrollo + Validación | D13/D14 aceptados en su alcance | G5 integrado, contexto, corrección configurable, cancelación y servicio caído; núcleo offline intacto |
| D16 / C | Transporte seguro PC–Moto. Desarrollo + Validación | Motor B26, identidad/TLS/cliente Android | Emparejar/revocar, reintentar, conflicto/borrado y convergencia real. Nunca habilitar LAN insegura como solución provisional |
| D17 / C | Aceptación educativa sostenida y expansión hacia B1/B2. Contenido + Validación | D10/D11 y tareas nuevas | Piloto, retención/transferencia y huecos por destreza; no declarar causalidad ni acreditación con un caso |
| D18 / X | Distribución pública y experimentales. Desarrollo + Validación | Derechos y gates pertinentes | Firma/canal/paquetes públicos cuando proceda; CAPT/streaming/IA móvil solo con evidencia propia, fuera del camino inmediato |

### 7.1 Dónde realizar los cambios

- UI compartida: `prototipo_b07n/shared/src/main/kotlin/eu/euskera/prototype/`, especialmente `App.kt`, `StudyTheme.kt`, `LessonPanel.kt`, `ReviewPanel.kt`, `PlanPanel.kt`, `ProgressPanel.kt`, `AudioPanel.kt` y `StudyResourcesPanel.kt`.
- Contenido: partir de `contenido_personal_b20/`, `contenido_personal_b32/` y sus dossiers; integrar explícitamente la nueva versión en los catálogos de ambos hosts y en `PersonalPracticePackages.kt`. No basta añadir un JSON o actualizar hashes de material modificado sin recontraste.
- Persistencia/repaso: reutilizar `ProductBackup.kt`, `EventSync.kt`, `Store.kt` y `Fsrs5.kt`. Migración solo cuando la necesidad esté demostrada; preservar SQLite4/ZIP2 si no cambia el contrato.
- Comprobación: ampliar los recorridos pertinentes de `desktop/src/test/` e instrumentación Android; usar `evidencias/ux/run-checks.ps1` y guardar evidencia nueva separada del historial.
- Tutor/voz/sync: respetar puertos y adaptadores descritos en [arquitectura](ARCHITECTURE.md), [IA/voz](AI_AND_VOICE.md) y [B26](B26_SYNC_EVENTOS.md). No convertir UI en un motor lingüístico ni reutilizar el servicio simulado como prueba de modelo real.

### 7.2 Primer bloque al retomar desarrollo

Ejecutar D01, después D04 y D05; intercalar solo bloqueos de uso encontrados en D02/D03. La navegación 0.2.0 ya está implementada: no comenzar otro rediseño general. El próximo resultado principal debe ser una unidad nueva útil y contrastada, integrada y recorrida, junto a la corrección de los fallos que impidan usarla. Iniciar pronto D06 si el dispositivo está disponible; no dejar su disponibilidad para el final.

## 8. Plan para el 8 de diciembre por la tarde

**Hipótesis de planificación:** una línea de ejecución, jornada de 09:00 a 18:00 en Madrid; se usa 18:00 como corte operativo propuesto porque el usuario no fijó una hora exacta. Son nueve horas de calendario, con una pausa/margen de treinta minutos. Las ventanas son límites de inversión y puntos de decisión, no estimaciones de que todo el producto quepa en ese tiempo.

| Hora Madrid | Trabajo | Resultado exigido al terminar la ventana |
|---|---|---|
| 09:00–09:30 | D01, revisar delta, abrir entrega, comprobar equipo disponible | Baseline y paquete identificados; lista corta de bloqueos reales; empezar inmediatamente el trabajo autorizado |
| 09:30–10:00 | D04 y observación breve D02 | Objetivo de una unidad nueva, cobertura/prerrequisitos y fallos de uso prioritarios definidos |
| 10:00–12:00 | D05: contenido, variantes, explicación, vocabulario e integración | Incremento recorrido si cumple admisión. Si no alcanza calidad, borrador trazado y carencia explícita; no fingir una unidad terminada |
| 12:00–12:45 | D02/D03: arreglos acotados del recorrido y coherencia visual | Resolver los obstáculos observados, con comprobación directa y capturas Windows/Android |
| 12:45–13:15 | Pausa y margen de contingencia | Proteger el tiempo de pruebas; no abrir una nueva función |
| 13:15–13:45 | Congelar alcance y generar candidato D08 | Código/versión/paquete identificados, copia de prueba y matriz preparada |
| 13:45–16:15 | D06/D07/D08: batería automática y aceptación manual del candidato | Resultados estrictos por plataforma; priorizar pérdida de datos, offline, reanudación, audio/permisos y accesibilidad |
| 16:15–17:15 | Corregir fallos críticos/mayores y repetir lo afectado | Candidato corregido y pruebas pertinentes repetidas; si persiste un bloqueo, se declara en la entrega |
| 17:15–18:00 | D09: paquete final, comprobación de apertura y acta de entrega | Archivos reales, hashes y estado honesto. No declarar aceptación de una matriz que quedó sin ejecutar |

La ventana manual no garantiza ejecutar las 57 celdas físicas de audio, lectores, copias, actualización y resto de matriz. Deben iniciarse cuanto antes con el candidato disponible y registrar cobertura. Si no caben o faltan equipos, la aceptación global permanece abierta. No se reduce silenciosamente la prueba para cumplir la hora.

**A las 12:00 y 16:15 se comunica una desviación material:** qué requisito peligra, qué resultado sí existe y qué se sigue ejecutando. No esperar al cierre para reconocer que tutor, conversación, sync o curso siguen ausentes. No sustituir el objetivo completo por esta entrega parcial sin dejar la diferencia explícita.

### Resultado mínimo de avance útil que debe perseguirse

- La entrega personal correcta se abre y permite terminar el recorrido de estudio con claridad.
- Se incorpora una unidad nueva solo si cumple las condiciones documentales y funcionales; el catálogo deja explícita su cobertura real.
- Se corrigen obstáculos observados de UI y se conserva la continuidad de estudio y repaso.
- Se prueba el candidato final con la matriz y se documentan fallos/no ejecutados por plataforma.
- Los pendientes del producto ampliado tienen siguiente acción y prueba de salida; no quedan abandonados bajo la etiqueta «finalizado».

Este mínimo es una base para aceptar un avance, **no el criterio de terminación del encargo completo**. Si falta contenido suficiente o funciones exigidas, el informe final debe decirlo.

## 9. Ruta posterior para terminar el producto

No reutilizar las estimaciones originales de toda la ingeniería como horas restantes: ya existe mucha implementación. Tampoco inventar una nueva fecha global sin medir los siguientes incrementos.

| Hito | Alcance que debe cerrar | Cómo evitar que se prolongue sin resultado |
|---|---|---|
| H1 Núcleo personal aceptado | D02–D12, primera secuencia coherente, audio útil y dispositivo real | Entregar cada unidad integrada y cada recorrido reparado; no esperar a tener todo el curso para probar |
| H2 Tutor textual fundamentado | D13 y categorías concretas de R13 | Un candidato y baseline reproducibles antes de ampliar; si falla, clasificar fallos y acotar, sin añadir modelos sucesivamente sin criterio |
| H3 Voz por turnos | D14/D15 | Aceptar ASR/TTS por separado antes de acoplar; medir etapas y degradación; sin streaming hasta tener turnos estables |
| H4 PC–Moto seguro | D16 | Dos equipos reales, canales autenticados, pruebas de convergencia; no confundir motor local con sincronización terminada |
| H5 Cobertura educativa y cierre | D10/D11/D17, R15 y validación sostenida | Matriz de destrezas y tareas nuevas, versiones admitidas y huecos visibles; B2 según evidencia |
| H6 Distribución y experimentales | D18 cuando corresponda | Solo lo autorizado y validado; no retrasar el uso personal por publicar un paquete sin contenido |

Al cerrar la siguiente unidad y la primera batería física, registrar tiempo real por autoría, contraste, integración y corrección. Reestimar el trabajo restante por unidades/capacidades concretas, indicando dependencias externas y rango. Las cuatro semanas del piloto son tiempo de observación real y no se comprimen en horas de programación.

Los protocolos de aceptación IA existentes no se relajan para cumplir fecha: G2 propone 200 casos de tutor/corrección y G3 100 consultas de recuperación, con referencias y revisión apropiadas. G1/G4/G5 requieren su propia evidencia eu. Los umbrales de [TESTING](TESTING.md) son metas de cribado propuestas, no resultados conseguidos ni garantía universal. Una demostración de una respuesta acertada no cierra un hito.

## 10. Prueba funcional estricta

### 10.1 Reglas de ejecución y evidencia

1. Probar **el candidato que se entrega**, registrando commit, versión, hash del paquete, SO, dispositivo, perfil y fecha. No presentar el build anterior como aceptación del actual.
2. Usar perfiles sintéticos y copias. No borrar, importar ni modificar el perfil del alumno para preparar fallos.
3. Resultado por caso y plataforma: **PASS**, **FAIL**, **BLOCKED** con causa identificada, o **NOT_RUN**. Un caso no ejecutado no es PASS; una función ausente no se valida mostrando su fallback.
4. Cada PASS necesita esperado, observado y evidencia adecuada. Captura visual no demuestra audio audible; compilación no demuestra ejecución ni pantalla accesible.
5. Tras corregir: repetir el caso, sus efectos de persistencia y los recorridos afectados. Repetir todo solo ante cambios transversales o al validar el candidato final.
6. Mantener el control negativo: la prueba debe detectar una tarjeta eliminada deliberadamente del perfil de prueba. Su fallo esperado no se cuenta como fallo de un recorrido positivo.
7. Si la batería falla, corregir la causa; no desactivar la aserción, rellenar estado internamente ni aceptar un control que la persona no pueda utilizar.

### 10.2 Matriz de aceptación

Estado inicial de esta matriz: se conserva la evidencia previa de sección 2.3; los casos sobre **el siguiente candidato** deben ejecutarse y registrarse de nuevo según el impacto. No se rellenan resultados nuevos por escribir el plan.

| ID | Caso y pasos esenciales | Criterio estricto | Entorno necesario |
|---|---|---|---|
| T01 | Instalación limpia y abrir con lanzador/ícono | Catálogo personal correcto sin SDK, terminal, cuenta ni refresco manual | Windows limpio o usuario aislado; Android físico |
| T02 | Primer uso sin instrucciones | Encuentra tarea y completa recorrido de sección 4 sin ayuda esencial | Observación de persona no autora cuando sea posible |
| T03 | Abrir ambas unidades, continuar y volver al catálogo | Paso/nivel/objetivo correctos; no banner de completado prematuro | Windows y Android |
| T04 | Intentar enviar vacío, espacios y ordenación incompleta | Control deshabilitado o validación clara, sin intento guardado | Windows y Android |
| T05 | Respuesta correcta, variante, negativo cercano y desconocida | Resultado documentado exacto; desconocida pendiente, fuente y explicación coherentes | Paquetes reales admitidos |
| T06 | Consultar modelo, ayuda, fuente y ejercicio anterior | Controles pertinentes, explicación recuperable y retorno sin perder respuesta | Windows y Android; navegador para enlace |
| T07 | Escribir borrador y cambiar repetidamente de sección | Borrador de sesión conservado; navegación estable y sin envíos duplicados | Windows y Android |
| T08 | Guardar palabra, consultar acepción, editar y repasar | Tarjeta correcta, recordar antes de revelar, valoración/fecha coherentes | Ambos hosts, reapertura incluida |
| T09 | Cerrar y abrir otro proceso; alternar dos unidades | Mismo checkpoint, historial y próxima fecha; progresos independientes | Windows y Android; cierre forzado adicional |
| T10 | Recorrer la unidad nueva y su transferencia | Todo el material admitido funciona, sin saltos, respuestas sin respaldo ni fuentes rotas | Ambos hosts |
| T11 | Proponer/confirmar/retractar error respaldado | No confirma por defecto; retira efecto activo sin borrar tarjetas independientes ni recalificar historia | Recorrido B24 y reapertura |
| T12 | Plan/progreso vacíos y con datos; abrir recomendación | Acción útil, cobertura real y ausencia de nivel inventado | Ambos hosts |
| T13 | Exportar/importar con selectores reales; importar otra vez | Previsualización, mismo estado al reabrir y cero duplicados; cancelar no escribe | Windows y Android SAF |
| T14 | Archivo corrupto, versión futura, ruta hostil y espacio insuficiente | Rechazo legible, sin escrituras parciales ni pérdida; recuperación comprobada | Perfil y almacenamiento de prueba |
| T15 | Actualizar desde versión anterior con progreso y contenido versionado | Historia, tarjetas y datos intactos; rollback/migración según contrato | Copia de perfil y paquetes identificados |
| T16 | Sin red, PC apagado y gateway ausente | Lectura, respuesta, repaso y copias locales utilizables; enlaces/IA informan limitación | Desconexión observada, no solo mock |
| T17 | Audio, grabación y comparación con referencia permitida | Audible e inteligible, pause/reanuda/borra, velocidades coherentes; sin nota fonética | Windows y Moto, rutas reales |
| T18 | Denegar/cancelar/revocar permiso y respuesta tardía | Micro cerrado; texto disponible; no captura posterior automática | Matriz física B13 |
| T19 | Suspensión, bloqueo, cierre, proceso muerto y auriculares | Recursos liberados, sin sonido residual ni temporales conocidos tras recuperación | Matriz física B13 |
| T20 | Solo teclado y lector hablado | Orden lógico, foco visible, etiquetas/feedback correctos y recorrido terminable | Windows Narrador y Android TalkBack |
| T21 | 100/150/200 %, pantalla estrecha, teclado y orientación | Consigna, respuesta, resultado y acción principal accesibles sin recortes | Windows y Android |
| T22 | Moto durante 20 minutos con reapertura y cambios de app | Sin cierres ni degradación que vuelva inusable la tarea; hardware/OS/condiciones registrados | Moto real |
| T23 | Privacidad: grabar/descartar, borrar y revisar copias/logs | Sin voz por defecto en exportación ni datos sensibles en logs; límites externos visibles | Perfil de prueba; inspección adecuada |
| T24 | Medir interacciones locales representativas | Reportar p50/p95, tamaño y equipo; contrastar meta NF04 sin inventar medición | Windows y Moto |
| T25 | Verificar entrega final e inventario | Versión/hash correctos, runtime Windows completo, abrir EXE/APK correctos | Paquetes realmente entregados |
| T26 | Control negativo de tarjeta ausente | El arnés detecta exactamente la pérdida preparada; no puede dar un falso PASS | Perfil sintético desechable |
| T27 | Tutor/corrector real, cuando exista | G2/G3: citas pertinentes, variantes, abstención y falsas correcciones medidas | Modelo real y banco reservado permitido |
| T28 | Voz/conversación real, cuando exista | G1/G4/G5; silencio, ruido, edición, contexto, cancelación y servicio caído | Componentes reales y observadores pertinentes |
| T29 | Sync real, cuando exista | Dos equipos convergen con duplicados, desconexión, conflictos y borrado; revocación impide acceso | PC y Moto, transporte seguro |
| T30 | Retención/transferencia diferidas | Tareas nuevas por destreza y límites del estudio de caso, sin contaminación | Piloto longitudinal, no sustituible por CI |

T27–T30 no son pruebas aprobadas del producto actual. Su ausencia impide aceptar los requisitos correspondientes aunque T01–T26 pasen. Para la aceptación física de audio se mantiene la [matriz B13 de 19 escenarios por tres rutas, 57 celdas](../prototipo_b07n/evidencias/b13/MATRIZ_MANUAL.md); T17–T19 resumen áreas y no la reemplazan.

### 10.3 Comandos existentes y sus límites

Desde `prototipo_b07n`, con el entorno local ya documentado:

```powershell
./evidencias/ux/run-checks.ps1 -Block Logic
./evidencias/ux/run-checks.ps1 -Block Windows
./evidencias/ux/run-checks.ps1 -Block Android
./evidencias/ux/run-checks.ps1 -Block Emulator -AndroidSerial emulator-5554
```

`Emulator` requiere un emulador disponible con ese serial, compila e instala exclusivamente el perfil sintético `.uxtest` y ejecuta el recorrido inicial/reapertura. No apunta al móvil personal ni sustituye las 43 pruebas de dominio/copias ya registradas o una sesión física. `Android` compila APK/instrumentación y ejecuta lint; no ejecuta todas las pruebas Android por compilar.

Con la aplicación cerrada, para empaquetar el candidato:

```powershell
./evidencias/ux/run-checks.ps1 -Block Package
```

`Package` reemplaza la imagen de programa de la entrega y recalcula su inventario. `All` agrupa lógica, recorridos Windows, compilación/lint y empaquetado; **no** incluye la ejecución Emulator ni aceptación física. No interpretarlo como «toda la app comprobada». Los comandos anteriores existen; este informe no afirma haberlos ejecutado nuevamente.

### 10.4 Plantilla de registro de prueba y de defecto

Prueba: `Txx / requisito / commit / hash-paquete / equipo-SO-ruta / perfil / fecha-observador / pasos / esperado / observado / PASS-FAIL-BLOCKED-NOT_RUN / evidencia / defecto asociado`.

Defecto: `id / severidad / requisito / pasos mínimos / esperado-observado / versión / evidencia / causa / corrección / prueba de regresión / resultado / paquete corregido`.

Severidades: **crítico**, pérdida/corrupción de datos, exposición o uso imposible; **mayor**, flujo esencial roto sin alternativa sencilla o corrección educativa gravemente falsa; **menor**, problema acotado con alternativa clara. Un problema visual que oculta el botón siguiente es mayor por su efecto, aunque su corrección sea CSS/Compose.

## 11. Criterios para decir «terminado»

### Aceptación de una tarea

Debe cumplir su objetivo y requisito, funcionar en el recorrido normal, conservar datos, tener prueba pertinente y degradación clara, accesibilidad aplicable, documentación mínima y procedencia/licencias cuando corresponda. Se identifica qué versión la contiene y cuál fue probada. Un PR o una prueba con datos inyectados no bastan.

### Aceptación de una entrega personal

1. Paquetes correctos y abribles sin herramientas de desarrollo, con versión y hashes.
2. Todos los flujos que se ofrecen como disponibles son terminables y conservan sus datos.
3. Cero defectos críticos/mayores abiertos en esos flujos; menores enumerados con impacto.
4. Matriz aplicable ejecutada por plataforma; cualquier falta de prueba limita expresamente la aceptación.
5. Contenido realmente integrado, objetivo y alcance visibles; ausencia de funciones no disimulada.
6. Copia/recuperación y actualización verificadas con perfil aislado representativo.

### Aceptación de la aplicación completa solicitada

Además de lo anterior, deben satisfacerse los requisitos obligatorios del núcleo y los objetivos de producto ampliado que sigan acordados, con contenido suficiente y evidencia pertinente. Los experimentales mantienen sus condiciones; no es necesario inventar CAPT ni paridad con ChatGPT Voice para una entrega honesta. R11–R15 no se cierran cambiando el nombre de fichas, consignas, enlaces o motor de eventos.

Si una función sigue ausente, una prueba relevante no se ha ejecutado o el catálogo no cubre el itinerario, el resultado es **entrega parcial con pendientes**, no «proyecto finalizado». La diferencia debe aparecer en la primera pantalla de la documentación de entrega y en el informe final, sin obligar al usuario a buscarla en notas históricas.

## 12. Entregables que deben quedar al cerrar cada incremento

- Aplicación abrible y cambio concreto que el usuario pueda comprobar.
- Commit y paquete identificados; al subir cambios, PR con problema, resultado y validación pertinentes.
- Contenido admitido y dossier cuando se amplíe el catálogo; nada de paquetes sin respuestas/fuentes verificables.
- Registro de resultados por plataforma y lista corta de defectos abiertos con siguiente acción.
- Inventario/hash del paquete final; guía de apertura y copia/restauración.
- Actualización breve de requisitos/backlog/decisiones/riesgos cuando cambien, enlazando evidencia sin copiar otra vez todos los informes.

En esta fase se mantiene la distribución personal separada de la pública. No mezclar sus perfiles, paquetes o permisos. No subir voces, conversaciones ni material privado para justificar una prueba.

## 13. Reglas para que el desarrollo no vuelva a estancarse

El historial muestra muchos cierres técnicos parciales y documentación con estados de distintas fechas. Eso explica el desfase entre «hitos completados» y producto utilizable; no permite atribuir horas exactas de trabajo improductivo ni intención a quien desarrolló. Se corrige el método con estas reglas:

1. **Un resultado de usuario por bloque.** Formular «puede terminar esta unidad y retomarla», en lugar de «se implementó otro contrato». Cada bloque termina con algo abrible o una decisión técnica que desbloquee ese resultado.
2. **Una tarea principal en curso.** No abrir tutor, voz, sync y otro rediseño a la vez. Un impedimento externo se registra y se avanza a una tarea independiente ya autorizada.
3. **Investigar una duda concreta.** Para el siguiente incremento, limitar el diagnóstico inicial a 30–45 minutos; después implementar/probar. Una investigación IA mayor tiene pregunta, candidato, banco y condición de parada propios.
4. **No repetir aprobaciones ni fases cerradas.** Continuar dentro del encargo vigente; pedir intervención solo ante información/acción externa necesaria o cambio material de alcance. Las notas históricas no son un freno automático.
5. **No eliminar controles para correr.** Mantener integridad, variantes, permisos y seguridad; simplificar alcance del incremento y declarar lo pendiente cuando una evidencia falte.
6. **Prueba desde el primer cambio.** Recorrer la pantalla normal y la reapertura antes de añadir la siguiente función. La última tarde se reserva a aceptación, no al primer intento de usarlo todo.
7. **Reutilizar lo ya hecho.** Mantener Kotlin/Compose, contratos, FSRS, SQLite y backups salvo necesidad demostrada. No cambiar stack, dependencias o algoritmo por estética o por un fallo no diagnosticado.
8. **Documentación proporcional.** Este informe es el plan operativo; requisitos y backlog enlazan a él. Evidencia por incremento y correcciones breves; evitar crear otro plan general en cada chat.
9. **Actualizaciones por resultado.** Comunicar avance comprobado, fallo material, dependencia real o desviación temporal; no rellenar tiempo con narraciones de tareas sin resultado.
10. **Cerrar el ciclo de los fallos.** Observado → reproducido → corregido → repetido → empaquetado. No bajar severidad para cerrar el tablero.
11. **Medir valor real.** Contar recorridos esenciales aceptados, unidades admitidas con transferencia, cobertura por destreza y críticos/mayores abiertos. No usar número de commits, líneas o tests como porcentaje de producto terminado.
12. **No detener todo por un gate independiente.** Falta de voz/modelo/revisor no impide mejorar lectura, copias, UI o repaso. Tampoco autoriza a presentar como validado el componente bloqueado.

Tras dos bloques consecutivos sin resultado utilizable, revisar tamaño de tarea y dependencia: dividir, reproducir el obstáculo y elegir la siguiente acción concreta. No responder con otro informe general ni iniciar otra rama temática para aplazar el problema.

## 14. Riesgos y respuestas prácticas

| Riesgo prioritario | Señal | Respuesta que permite avanzar |
|---|---|---|
| El plazo se interpreta como permiso para aparentar funciones | Fichas llamadas tutor o enlaces contados como curso | Mantener nombres/estado reales, entregar incremento usable y conservar requisitos abiertos |
| La documentación vuelve a desplazar el desarrollo | Otro plan sin unidad o recorrido nuevo | Usar D01–D09 y registrar solo delta, fallo y aceptación |
| Contenido nuevo incorrecto o demasiado escaso | Variantes sin respaldo, actividades repetidas, salto de nivel | Reducir la unidad a un objetivo contrastable; comprobar transferencia; dejar borradores fuera del catálogo |
| Se llega al cierre sin dispositivo | Moto/lector/micrófono no disponibles | Detectarlo al iniciar; completar pruebas independientes y conservar aceptación física abierta |
| La prueba usa otro build o ayudas internas | Candidato sin hash, navegación automática o estado inyectado | Identificar paquete y ejecutar recorrido normal antes de aceptar |
| Regresión de progreso o copia | Eventos/fechas cambiados al reabrir o actualizar | Parar entrega, recuperar perfil de prueba, corregir y repetir integridad |
| Se habilita LAN o IA sin validación | HTTP expuesto, pesos sin evidencia o corrector confiado | Mantener componente deshabilitado; trabajar contrato/cliente y prueba segura aislada |
| Cambios visuales continuos sin beneficio | Colores/iconos cambian pero la tarea sigue fallando | Congelar tema, observar recorrido y resolver el obstáculo funcional |
| Se promete B1/B2 sin cobertura | Progreso de tarjetas convertido en nivel | Muestras nuevas y matriz de destrezas; cobertura y límites visibles |

## 15. Evidencia consultada y límites de este informe

Fuentes principales del repositorio:

- [Auditoría integral del 7 de diciembre](AUDITORIA_ENTREGA_2026-12-07.md), [índice histórico](../prototipo_b07n/evidencias/ux/INFORMES_RAMA.json) y [revisión de referencias](../prototipo_b07n/evidencias/ux/REVISION.json).
- [Resultados de experiencia 0.2.0](../prototipo_b07n/evidencias/ux/RESULTADOS.md), [resumen verificable](../prototipo_b07n/evidencias/ux/VERIFICACION.json), [inventario de paquetes](../prototipo_b07n/evidencias/ux/PAQUETES.json) y [script existente](../prototipo_b07n/evidencias/ux/run-checks.ps1).
- [Requisitos R01–R20/NF01–NF10](REQUIREMENTS.md), [matriz funcional F01–F58](../MATRIZ_VIABILIDAD.md), [handoff](HANDOFF_CODEX.md), [backlog histórico](BACKLOG.md), [roadmap histórico](ROADMAP.md), [decisiones](DECISIONS.md) y [riesgos](RISKS.md).
- [Pedagogía](PEDAGOGY.md), [recursos](EDUCATIONAL_RESOURCES.md), [fuentes iniciales](../SOURCES.md), [B20](../contenido_personal_b20/README.md) y [B32](../contenido_personal_b32/README.md).
- [UI/UX](UI_UX.md), [arquitectura](ARCHITECTURE.md), [IA/voz](AI_AND_VOICE.md), [pruebas y gates](TESTING.md), [matriz física de audio](../prototipo_b07n/evidencias/b13/MATRIZ_MANUAL.md), [B26 sync](B26_SYNC_EVENTOS.md) y [B30 pronunciación](B30_CAPT_EU.md).
- Código actual de recursos, admisión de paquetes personales y soporte de vocabulario, junto a la estructura de UI y recorridos de prueba existentes.

La preparación de este informe no modifica código, paquetes, contenido educativo ni datos personales, no ejecuta otra vez la batería de la app y no equivale a una nueva aceptación de GitHub o de dispositivos. Se han contrastado los documentos con el commit local indicado y con las evidencias del desarrollo anterior. Las mejoras propuestas, ventanas de trabajo, metas de usabilidad y pruebas futuras están identificadas como planificación. El siguiente paso de desarrollo queda definido en la sección 7.2.
