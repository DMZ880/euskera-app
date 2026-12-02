# Estudio de viabilidad de la aplicación de euskera

**el autor · 2 de diciembre de 2026 · Estado: investigación documental terminada; validación experimental pendiente.**

Leer después [HANDOFF_CODEX](documentacion_tecnica/HANDOFF_CODEX.md). Las referencias [S01]–[S55] remiten a [SOURCES.md](SOURCES.md). Este documento no informa de una aplicación construida ni de modelos ejecutados.

## 1. Resumen ejecutivo

**Veredicto: sí existe una base técnica sólida para iniciar una fase 0 acotada con Codex. No existe evidencia suficiente para comprometer todas las prestaciones ideales con calidad docente, funcionamiento autónomo móvil y coste total nulo.**

La parte organizativa y educativa es realizable: lecciones revisadas, ejercicios variados, audio humano, planificación, repaso espaciado y progreso por destreza. El tutor y la conversación oral tienen candidatos concretos de euskera que justifican experimentar. La evaluación fonética automática precisa es un proyecto de investigación dentro del proyecto; debe quedar fuera de las promesas del MVP.

Recomiendo una aplicación instalable Kotlin/Compose para Windows y Android, datos locales y un servicio personal opcional de IA en el ordenador. El móvil sigue permitiendo estudiar cuando ese servicio no está disponible. Este diseño no necesita comprar API ni contratar servidores. Electricidad, conexión existente, tiempo de autoría y mantenimiento siguen siendo costes reales.

## 2. Alcance y método de la investigación

Se recuperó el prompt completo ampliado, se leyó el informe previo con el plan anual, se inventarió recursivamente la carpeta y se verificó visualmente una muestra de los dos libros, sus índices, introducciones y soluciones. Se consultaron fichas de modelos, licencias, documentación de frameworks, GitHub, artículos completos y recursos institucionales.

Se distinguen tres estados: **D** evidencia documental/observada; **E** requiere experimento; **N** no aceptable con la promesa planteada. No se instalaron dependencias ni se desarrolló la app. Se usaron utilidades temporales de lectura con bibliotecas ya presentes. No se escucharon ni transcribieron íntegramente los medios locales; se verificaron sus formatos/metadatos y correspondencia nominal con AISA. Tampoco se validaron lingüísticamente todas las páginas de los libros.

No se descargaron pesos, no se midieron tokens/s ni latencias y no se probó el Moto. Una ficha de Hugging Face puede contener errores; las métricas publicadas no son nuestras mediciones. Este estudio evita convertir esas cifras en un ranking entre corpus incompatibles.

## 3. Materiales del proyecto y hallazgos

La relación completa figura en [EDUCATIONAL_RESOURCES](documentacion_tecnica/EDUCATIONAL_RESOURCES.md) y el inventario de tamaños y SHA-256 en [evidencias/inventario_original.json](evidencias/inventario_original.json).

| Recurso local | Hallazgo verificado | Consecuencia |
|---|---|---|
| UT-02_Componentes_Interfaz_de_Usuario.pdf, 39.603.943 B | Portada real: **Gramatika eta ariketak I**, Ugarte, Bernaola y Azpiri | El nombre de archivo induce a error. Se conserva original y se registra título real. |
| EG_ariketak_II.pdf, 44.694.120 B | **Gramatika eta ariketak II**, Ugarte, Bernaola y Atxa | Refuerzo avanzado; no secuencia inicial A1. |
| Dos MP3 y cinco FLV | Coinciden con medios de AISA 1, Kaixo | Útiles para catálogo personal con permisos aclarados; no constituyen biblioteca A1–B2. |
| Ikurrina.ico | Archivo icono, procedencia de derechos no documentada | Activo gráfico opcional, fuera del núcleo pedagógico. |
| ico-transfer y caché Python | Utilidades de transferencia de archivos | No son código de la aplicación ni corpus de enseñanza. |
| Informe anterior, recuperado | Programa de 48 semanas, 20 h/semana | Se conserva íntegro como antecedente. |

Los PDF son predominantemente imágenes escaneadas. Se detectaron 304 y 319 objetos JPEG respectivamente; **no se equipara ese recuento al número exacto de páginas**. La extracción de operadores PDF no produce texto de lectura fiable. Convertirlos requeriría OCR eu y revisión, especialmente auxiliares, sufijos, tablas y respuestas. No se realizó digitalización masiva.

## 4. Evaluación pedagógica de los materiales

El volumen I declara 80 fichas y 13 tests; el II, 64 fichas y 14 tests. Se observaron solucionarios en ambos. El I presupone alumnado que ya estudia euskera (menciona un sistema antiguo de niveles de HABE), y el II preparación más avanzada, incluso EGA. **No se asignan equivalencias MCER exactas a esas referencias históricas.**

Son buenos bancos de explicación, contraste y práctica gramatical, con estructura teoría/ejercicios. Sus límites son la carga de lectura en euskera, la escasa interacción oral y la ausencia de evaluación comunicativa integral. Usarlos de principio a fin como curso para un hispanohablante que parte de cero sería una mala elección. Se necesitan tareas de comprensión y producción con andamiaje, referencias auditivas y criterios de nivel.

AISA sirve como inicio comunicativo; BAGOAZ y las actividades graduadas de Ikasbil amplían escucha y tareas. El plan anterior incorpora Primeran A2/Barrendik y, después, Barrene/B1. INGURA abierto y Hiru permanecen como apoyos externos, sujetos a acceso. No se verificó funcionamiento actual completo de Hiru ni permiso para incorporar sus actividades. [S01–S03]

## 5. Método y objetivo anual

Se mantiene B1 funcional como objetivo principal; B2 es ampliación condicionada. El plan anterior establece 960 horas en 48 semanas. La tabla HEOC separa enseñanza y trabajo personal: acumulados orientativos 200 h A1, 500 h A2, 900 h B1 y 1.500 h B2. Esas referencias no convierten una hora de aplicación en una hora tutorizada equivalente. [S01]

La unidad didáctica tendrá situación comunicativa, input comprensible, observación de estructuras, práctica guiada, producción, feedback y reutilización diferida. El repaso ayuda a retener; no sustituye conversación, lectura extensa ni escritura. La evidencia general de recuperación y espaciamiento fundamenta el diseño, sin probar su eficacia específica en esta futura app. [S47–S48]

El desbloqueo debe usar requisitos concretos por competencia y nuevas tareas de transferencia. No bloquear toda la comunicación porque falte una tarjeta. Una respuesta abierta dudosa queda pendiente de revisión; no debe reducir automáticamente el dominio.

## 6. Ecosistema lingüístico del euskera

Hay recursos universitarios reales: HiTZ/IXA para LLM y NLP, Aholab para voz, HABE para currículo y materiales, Euskaltzaindia para norma. La lengua es aglutinante: una búsqueda superficial de palabras y una única traducción de referencia fallarán en formas flexionadas, orden informativo y respuestas equivalentes.

IXA POS ofrece lematización/etiquetado eu; Eustagger, Maltixa e ixaKat son candidatos de análisis más profundo. Xuxen existe, pero no se verificó una API offline redistribuible concreta. Un analizador morfológico tampoco es un corrector pedagógico: que una forma exista no implica que concuerde en la frase. Para conjugaciones y declinaciones del MVP convienen tablas y plantillas revisadas, con análisis opcional posterior. [S27–S30]

Para RAG se recomienda primero búsqueda textual por lema, concepto, nivel y etiqueta, con material autorizado. BGE-M3 queda como candidato de recuperación semántica que debe vencer esa base en preguntas eu/es propias; no se acepta solo por anunciar multilingüismo. RAG mejora trazabilidad, pero no demuestra que la respuesta del modelo sea verdadera. [S32, S43]

## 7. Comparación de modelos de lenguaje

| Modelo concreto | Evidencia específica eu | Licencia/alcance | Decisión |
|---|---|---|---|
| HiTZ/Latxa-Llama-3.1-8B-Instruct | Adaptación eu y trabajo de evaluación específico | Acuerdo Llama–Latxa; pesos disponibles con condiciones | Primer candidato de conversación; probar corrección y explicación en español por separado. |
| BSC-LT/salamandra-7b-instruct | Euskera incluido y evaluación BasqueBench | Apache-2.0 | Comparador y alternativa con licencia permisiva. |
| BSC-LT/salamandra-2b-instruct | Misma familia con eu; menor capacidad | Apache-2.0 | Ensayo de bajo consumo, sin asumir calidad docente móvil. |
| Latxa 70B de la familia estudiada | Investigación con mejores resultados a mayor escala | Condiciones del modelo concreto | No como modelo local de baja latencia en 8 GB. |
| EkhiAzur/SFE_Latxa_8B | Corrección especializada en C1 | Acceso condicionado, investigación solamente | Descartado como dependencia del producto A1–B2; antecedente científico útil. |
| LLM multilingüe genérico sin prueba eu aportada | Insuficiente para este uso | Variable | No seleccionado por popularidad; control opcional solo con misma batería eu. |

[S06–S11, S24–S26]. No se extrapola el éxito de un 70B al 8B ni el acierto en test a explicaciones correctas. El candidato queda separado de la decisión de despliegue. Ninguno está aceptado todavía como profesor autónomo.

## 8. Reconocimiento de voz

| Candidato | Resultado publicado por autores | Qué falta |
|---|---|---|
| HiTZ/whisper-large-v3-eu | WER 10,62%, evaluación Common Voice 13 | Baja latencia, memoria conjunta y estudiantes. |
| xezpeleta/whisper-small-eu | WER 7,63% CV18; 9,5479% validación composite | Reproducir condiciones/splits y comparar sobre nuestro corpus. |
| HiTZ/stt_eu_conformer_transducer_large | WER 2,79% CV16.1 test y 3,83% Parliament test | Exportación/servicio en Windows y comportamiento espontáneo L2. |
| gttsehu/wav2vec2-xls-r-300m-bp1-es_eu | Adaptación eu/es documentada | Mismo benchmark local, ruido y habla de principiantes. |

Son **corpus y protocolos diferentes**. No es lícito concluir que Conformer sea cuatro veces mejor para el autor ni que small supere a large en igualdad de condiciones. Se recomienda small-eu como candidato práctico inicial y large-v3-eu como comparador; Conformer merece un ensayo independiente por su tamaño. Se medirán WER, CER, preservación de errores y comprensión del mensaje, también por subgrupo. [S12–S15]

El ASR puede normalizar un error pronunciado o gramatical y transcribir una frase correcta. El alumno debe confirmar texto cuando importe la corrección. La transcripción incierta no produce penalización. Streaming por ventanas no implica reconocimiento causal real ni conversación dúplex.

## 9. Síntesis de voz

Maider y Antton de HiTZ son los primeros candidatos: recursos eu específicos, VITS y ONNX. Su aHoTTS oficial aporta el frontend, pero la presencia de una biblioteca Linux exige estudiar la adaptación Windows. No basta cargar el tensor ONNX; hay que conservar normalización, fonemización y configuración. [S16–S18]

La versión Piper de Maider es una alternativa de terceros con espeak-ng eu. Se verificará la licencia del motor, de la voz y de la conversión; Piper mantenido es GPL. MMS-eus es comparador no comercial por CC-BY-NC. No se selecciona una voz únicamente porque «suene vasca». [S19–S21]

Naturalidad, entonación, cifras, nombres y los contrastes difíciles necesitan escucha ciega de hablantes competentes. Hasta aprobarla, los ejercicios de pronunciación usarán grabaciones humanas revisadas y etiquetadas. El habla sintética se identificará como tal.

## 10. Pronunciación: resultado específico

Sí hay investigación CAPT/GOP para euskera: Odriozola y colaboradores, 2012. Es una pista técnica sustancial, no una solución instalada. El trabajo emplea alineamiento y probabilidades acústicas, errores simulados y selección de hablantes; su corpus no estaba públicamente disponible. La variación de sibilantes modifica la evaluación. [S22]

No se verificó un checkpoint gratuito actual que diagnostique de manera robusta los fonemas de aprendices hispanohablantes, entonación y articulación en eu. MFA requiere inventario de fonemas y modelos compatibles; alinear dónde debería estar un sonido no prueba que ese sonido sea correcto. DTW/MFCC o similitud de embeddings miden parecido acústico y pueden confundir voz, micrófono y ritmo con pronunciación. [S23]

**Viable ahora:** escuchar referencia, grabarse, alternar audios, practicar contrastes, recibir instrucciones articulatorias revisadas y registrar autoevaluación. **Experimental:** detección de errores por fonema con GOP/modelo acústico calibrado. **No comprometible:** puntuación profesional universal, articulación inferida con certeza solo desde audio, o exactitud para cualquier dialecto. La norma 87 orienta el registro cuidado sin invalidar variedades legítimas. [S04–S05]

## 11. Conversación libre y tiempo real

Es razonable investigar una cascada ASR → LLM → TTS. La conversación puede ser libre aunque se pulse para hablar. El primer objetivo será intercambio por turnos y corrección al finalizar la intervención o sesión. La corrección inmediata se ofrece por elección; no interrumpe obligatoriamente.

Un modelo voz-a-voz general no se acepta sin evidencia eu y condiciones compatibles. No se ha verificado una alternativa local que iguale la experiencia de ChatGPT Voice en el hardware disponible. Interrupción natural, cancelación, eco, buffers y memoria conversacional son problemas adicionales, no detalles cosméticos.

Presupuesto de latencia **objetivo, no medición**: cierre de turno 0,6–1,2 s; ASR 0,3–1,5 s; primer fragmento LLM 0,5–2 s; inicio TTS 0,2–0,8 s; red local 0,05–0,3 s. Total orientativo 1,65–5,8 s bajo condiciones favorables. Con descarga/recarga de modelos, contexto largo o CPU puede ser mucho peor. Fase 0 debe medir distribución p50/p95 y arranque frío.

## 12. Tecnologías de aplicación

| Opción | Windows / Android | Integración y coste de desarrollo | Valoración |
|---|---|---|---|
| Kotlin Android + Windows separado | Sí con dos interfaces | Muy buen control Android; doble UI | Viable, esfuerzo duplicado. |
| Compose Multiplatform | Ambos documentados | Aprovecha conocimientos Kotlin; audio con adaptadores específicos | Recomendación provisional. |
| Flutter | Ambos documentados | Buen FFI y UI compartida; Dart y plugins que auditar | Alternativa equivalente si falla spike Compose. |
| .NET MAUI | Ambos documentados | Integración Windows fuerte; C#/bindings Android | Viable, menor ajuste a experiencia actual. |
| Tauri 2 | Ambos | WebView/Rust; permisos y audio nativo adicionales | Viable, no primera opción para voz intensiva. |

La interfaz no determina el rendimiento lingüístico. Todos pueden mostrar Unicode eu; los modelos y el contenido deciden la compatibilidad educativa. Licencias de frameworks principales: Compose/Kotlin Apache-2.0, Flutter BSD-3-Clause, MAUI MIT, Tauri MIT/Apache-2.0; verificar componentes transitivos al congelar versiones. [S37–S41]

## 13. Arquitecturas posibles

Los cuatro diagramas y sus flujos están en [ARCHITECTURE](documentacion_tecnica/ARCHITECTURE.md).

| Escenario | Recursos y experiencia | Seguridad/coste/escalabilidad | Conclusión |
|---|---|---|---|
| A. Todo en cada dispositivo | PC factible en cuantización; móvil fuerte incertidumbre | Máxima independencia; almacenamiento y calor por equipo | Apto para núcleo; no prometer toda IA autónoma móvil. |
| B. PC servidor personal | GPU para IA; teléfono cliente y PC encendido | Emparejamiento, red segura, un usuario simultáneo; sin alquiler | Buen camino para voz; offline móvil limitado. |
| C. Híbrida con núcleo local | Estudio completo descargado + IA PC opcional | Menor dependencia, estados claros, sincronización por eventos | Elegida. |
| D. Pública con recursos propios | Cada usuario instala backend/modelos | No carga al ordenador del autor; distribución y soporte cuestan tiempo | Evolución posible tras licencias, UX y validación. |

## 14. Hardware y memoria

Se observó con nvidia-smi una RTX 4060 Laptop de **8.188 MiB**. CPU y móvil proceden de requisitos proporcionados. La consulta de RAM por CIM fue denegada; **RAM del PC y variante de RAM del Moto no están verificadas**. No se accedió al teléfono.

Un 8B a FP16 necesita aproximadamente 16 GB decimales solo para pesos. A 4 bits son 4 GB teóricos, más escalas, tablas, KV cache y buffers. Para un GGUF 8B se reserva como hipótesis de planificación 4,5–5,5 GiB de pesos y 1–2 GiB adicionales según contexto/backend; son estimaciones, no tamaños medidos del artefacto seleccionado. Un 70B a 4 bits parte de 35 GB teóricos y queda descartado para una experiencia interactiva centrada en esta GPU.

Con 8 GB de VRAM no se da por hecho que LLM y ASR large quepan simultáneamente. Se probará contexto 2–4k, batch pequeño, ASR small en CPU o GPU, TTS en CPU y caché limitada. Descargar/recargar cada turno puede arruinar la conversación. Sugerencia de capacidad a comprobar: 16 GB RAM como primer umbral de ensayo, 32 GB preferibles; 15–25 GB libres para artefactos y pruebas. No es recomendación de compra ni requisito demostrado.

En el Moto, la app educativa convencional es razonable; LLM 2B y ASR pequeños son experimentos con consumo térmico y batería. No se asigna velocidad a su NPU ni se asume soporte por el nombre del procesador.

## 15. Integración de contenidos

Separar catálogo externo, material privado del usuario y paquetes redistribuibles. Importar inicialmente metadatos/enlaces y ejercicios propios revisados. No extraer automáticamente libros enteros ni copiar solucionarios al paquete público. Cada recurso tendrá autor, URL/procedencia, permiso, nivel, revisión y hash. Los índices RAG también respetarán esa separación.

La conversión privada requeriría resolver derechos y origen, después OCR, segmentación por ficha/ejercicio, vinculación de solución y revisión manual. Para FLV, estudiar copias derivadas MP4/audio tras revisar codecs/licencias, conservando originales. Renombrar una extensión no convierte el archivo. Publicar una aplicación gratuita no elimina derechos de autor. [S49, S55]

## 16. Matriz de funcionalidades

La [matriz completa](MATRIZ_VIABILIDAD.md) evalúa individualmente los componentes solicitados y sus variantes. Distingue viabilidad técnica, económica, calidad, eu, recursos, dependencia, hardware, riesgos, prioridad y fase. Los ejercicios cerrados revisados se consideran viables; respuestas abiertas, tutor y voz tienen condiciones; diagnóstico fonético y nivel automático integral requieren validación específica.

## 17. Economía y sostenibilidad

| Partida | Diseño propuesto | Coste y condición |
|---|---|---|
| Frameworks, BD y runtimes locales | Componentes gratuitos | 0 € de licencias bajo sus condiciones. |
| IA | Pesos locales, sin API comercial | 0 € por llamada; hardware y energía propios. |
| Servidor | Ordenador personal | Sin alquiler; disponibilidad ligada al PC. |
| Sincronización | Exportación e intercambio LAN | 0 € de servicio; desarrollo y conexión existentes. |
| Autoría/revisión | Trabajo propio y revisión competente voluntaria si se consigue | No se garantiza disponibilidad gratuita de especialistas. |
| Distribución Android | Personal primero | Google Play tiene alta de 25 USD. Las condiciones externas también evolucionan; S53 distingue distribución limitada/completa. |
| Distribución Windows | Instalador local | Posible sin tienda; firma reputada y soporte pueden añadir coste. |

Ejemplo **hipotético** de electricidad, sin afirmar tarifa ni potencia medidas: 0,15 kW × 2 h/día × 30 días × 0,25 €/kWh = **2,25 €/mes**; 0,20 kW × 4 h × 30 × 0,25 = **6 €/mes**. La energía incremental depende del uso que ya tuviera el PC. No se exige mantenerlo encendido 24/7.

Planes cloud gratuitos, promociones, Colab y APIs con cupos no sostienen el requisito de gratuidad permanente. ChatGPT Plus no incluye API. [S51–S54]

## 18. Licencias y publicación

Es viable un producto distribuible si el núcleo no incorpora materiales sin permiso. Mantener manifiesto por artefacto. Latxa tiene condiciones propias; Salamandra ofrece alternativa permisiva. La licencia del código no sustituye a la de pesos/dataset/voz. En TTS conservar Apache y atribuciones CC-BY que correspondan; Piper y espeak requieren revisar copyleft en la distribución real. Un proceso separado no resuelve automáticamente toda compatibilidad legal.

MMS NC no debe ser componente predeterminado para una evolución comercial libre. SFE C1 gated no se integra. No se verificó permiso general de empaquetado para Elhuyar, Xuxen, libros o AISA: enlaces y contenido original revisado son la vía inicial. Las decisiones operativas son conservadoras; los derechos concretos deberán resolverse por escrito o mediante licencia explícita antes de distribución. [S09, S16–S21, S25–S26, S29–S31, S49]

## 19. Seguridad y privacidad

Datos locales, sin telemetría por defecto; audio efímero salvo guardado voluntario. El servicio IA escucha solo en loopback hasta emparejar. No exponer llama.cpp/ASR sin autenticación a Internet. Para LAN: conexión cifrada, pinning del servidor, token revocable y límites de archivo. Acceso remoto fuera de LAN es fase posterior y puede requerir configuración de red; no se garantiza atravesar CGNAT gratuitamente sin infraestructura externa.

La importación de documentos no concede permiso para ejecutar instrucciones contenidas en ellos. Los modelos no tendrán ejecución de comandos. Se separan datos de instrucciones; no se incluirán secretos en prompts. El borrado abarcará grabaciones, historial, embeddings y eventos sincronizados mediante tombstones. El RGPD distingue actividad doméstica del tratamiento al ofrecer un servicio; publicar exige analizar el flujo de datos real. [S50]

## 20. Riesgos principales

Los más graves son enseñar errores con confianza, puntuar pronunciación sin calibración, reutilizar material sin derechos, agotar VRAM y convertir meses de desarrollo en pérdida de horas de estudio. Mitigaciones: revisión y abstención, retirar puntuación fonética del MVP, paquetes con licencia, gate de fase 0 y límite de dedicación al desarrollo. [RISKS](documentacion_tecnica/RISKS.md) contiene responsables, disparadores y acciones.

## 21. MVP recomendado

Aplicación personal con una unidad A1 completa y revisada: explicación, vocabulario contextual, práctica escrita variada, un audio autorizado con preguntas, grabación/reproducción, repaso, errores y evaluación formativa. Datos locales y exportación de respaldo. Tiene valor educativo incluso si se desactiva toda IA.

El prototipo técnico separado valida tutor y cascada oral. Solo se integran si superan pruebas. La conversación libre permanece en el objetivo del proyecto, pero no bloquea la primera herramienta útil. Diagnóstico fonético profesional, certificación y automatización total del curso quedan fuera del MVP.

## 22. Hoja de ruta y esfuerzo

[ROADMAP](documentacion_tecnica/ROADMAP.md) detalla objetivos, dependencias, perfiles y criterios. Estimación propia, no productividad garantizada de Codex: fase 0 40–80 h; base y MVP A1 120–220 h; autoría y evaluación inicial 100–180 h; voz/tutor 100–200 h; Android/sync 100–180 h; endurecimiento público 60–120 h. **Total de ingeniería y paquete inicial: 520–980 h**, sin CAPT ni curso completo B2. Con 10 h/semana son 52–98 semanas activas. La autoría revisada A1–B2 puede sumar 400–1.000 h o más y no se puede estimar con precisión sin alcance por nivel. CAPT es un programa aparte sin calendario comprometible.

Codex acelera trabajo repetitivo, pero no sustituye evaluación lingüística, pruebas en dispositivo o selección de contenido. Conviene imponer un límite inicial de 80 h para decidir si avanzar; no invertir meses antes de probar la voz.

## 23. Protocolo experimental

[TESTING](documentacion_tecnica/TESTING.md) especifica datasets, separación por hablante, pruebas de errores, métricas y decisiones. Metas de proyecto, todavía no resultados: precisión de correcciones ≥95% en conjunto experto; cero reglas gravemente inventadas en batería crítica; ASR por subgrupo y objetivo L2 orientativo WER ≤20% sin depender solo de WER; inicio de voz p95 ≤5 s en turnos cortos con modelos calientes; cancelación audible ≤500 ms. Si fallan, se reduce alcance o cambia candidato.

No se prometerá corrección fonética hasta disponer de datos anotados, acuerdo entre evaluadores y validación por contraste/dialecto/hablante no visto. Encontrar voluntarios y derechos de sus grabaciones es una dependencia real.

## 24. Respuestas directas a las preguntas del prompt

| Pregunta | Respuesta fundamentada |
|---|---|
| ¿Es construible? | Sí por fases; no están demostradas todas las prestaciones ideales. |
| ¿Bastan los materiales actuales? | No; aportan gramática y una pequeña parte del audio inicial. |
| ¿Qué falta? | Contenido propio/autorizado graduado, referencias humanas, variantes de respuesta, rúbricas y revisores. |
| ¿Completamente gratis? | Software y servicio contratado pueden ser 0 €; coste total de energía/tiempo/publicación no. |
| ¿Local en PC? | Candidatos razonables; fase 0 para calidad, memoria y velocidad. |
| ¿Correctamente en móvil? | Núcleo sí; IA completa autónoma no demostrada. |
| ¿Conversación libre por voz? | Base sólida para ensayar cascada por turnos; no promesa de paridad con ChatGPT. |
| ¿Pronunciación individual correcta? | Práctica sí; diagnóstico preciso por fonema pendiente de investigación. |
| ¿IA sabe euskera? | Hay evidencia específica en candidatos; insuficiente para asumir competencia docente sin evaluar. |
| ¿Reducir errores del tutor? | Fuentes autorizadas, respuestas citadas, reglas revisadas, abstención y auditoría. |
| ¿Adaptación automática? | Sí con FSRS y reglas de dominio; no necesita LLM para todo. |
| ¿Tecnologías? | Compose/Kotlin, SQLite, backend personal modular; candidatos Latxa/Salamandra, ASR eu, Maider/Antton. |
| ¿Principales dificultades? | Lingüística, licencias, datos L2, latencia y contenido, además del código. |
| ¿Esfuerzo? | 520–980 h iniciales ampliadas, con grandes exclusiones indicadas. |
| ¿Qué primero? | Fase 0, después una unidad útil y datos; no un curso entero generado por IA. |
| ¿Publicable? | Condicional a derechos, validación, empaquetado y requisitos de distribución. |
| ¿Herramienta principal B1/B2? | Puede organizar el estudio; no demuestra ni garantiza el nivel. |
| ¿Qué requiere personas? | Interacción espontánea, pragmática, feedback oral/escrito y verificación de evaluación automática. |
| ¿Merece la pena? | Sí como proyecto personal acotado y herramienta progresiva; para aprender en un año conviene seguir estudiando con recursos existentes mientras se construye. |

## 25. Preparación para Codex

Se entregan los **17 documentos exactos** del apartado 26 en [documentacion_tecnica](documentacion_tecnica/README.md), con requisitos, modelo de datos, interfaces propuestas, backlog verificable y gates. No hay código de producción ni proyecto generado.

## 26. Límites y trazabilidad

Este estudio no inspeccionó todas las actividades autenticadas ni certificó derechos de los archivos del usuario. La inspección de libros fue estructural y por muestras, no una revisión editorial exhaustiva. Las fuentes fallidas se enumeran en SOURCES. La ausencia de una solución fonética encontrada no es una prueba de imposibilidad científica. Ninguna tecnología de IA aparece como aprobada sin su prueba específica eu pendiente.

## 27. Decisión final

**GO para transferencia a Codex e inicio posterior de validación experimental, una vez el usuario revise este paquete. GO para el núcleo educativo offline. GO condicionado para tutor y conversación por turnos. NO-GO para prometer ya diagnóstico fonético profesional, paridad de voz con ChatGPT o IA completa de calidad en el Moto sin PC.**

La fase 0 debe producir evidencia que permita elegir, reducir o descartar componentes antes de invertir en la aplicación completa. La condición de éxito del proyecto es mejorar el aprendizaje del autor con resultados observables, no acumular funciones de IA.
