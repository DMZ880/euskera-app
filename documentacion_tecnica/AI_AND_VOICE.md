# Especificación de IA y voz

**B23, 06/12/2026:** se entrega [Práctica guiada por turnos](B23_PRACTICA_POR_TURNOS.md), texto libre del alumno con consignas preescritas elegidas explícitamente, contexto textual y consulta B22 al final del turno/sesión o sin ayuda (defecto: sesión). No interpreta ni corrige respuestas, no usa B21/modelo/ASR/TTS/micro ni simula un interlocutor. B06/B08.IA/G5/R12 siguen abiertos; la política de ayuda no es corrección generativa. La gestión oral descrita más abajo sigue siendo diseño condicionado.
Estado: candidatos documentados, ninguno aprobado experimentalmente. Consultar [informe](../INFORME_VIABILIDAD.md), [fuentes](../SOURCES.md) y [TESTING](TESTING.md).

**B21, 05/12/2026:** solo infraestructura localhost/autenticación Windows con `SimulatedService`, temporizador que devuelve `simulated=true`, `model=null`. No carga pesos, transcribe, sintetiza, conversa ni evalúa. El merge B20 y B08.N no conceden aprobación B08.IA. [Contrato](../prototipo_b07n/gateway_b21/README.md), [evidencia](../prototipo_b07n/evidencias/b21/RESULTADOS.md). Mantener este simulador hasta decisión específica y evidencia/licencia por componente; ningún runtime/modelo real seleccionable por petición.

## Tutor

**B22, 06/12/2026:** [Consulta guiada local](B22_CONSULTA_GUIADA.md) desde B20: fichas originales preescritas, búsqueda textual es/eu y fuentes concretas por afirmación, con estado supported/uncertain/abstain. Sin inferencia, cliente del gateway ni simulación docente. Correspondencia documental en [FUENTES](../prototipo_b07n/evidencias/b22/FUENTES.md); no equivale a dictamen profesional. B04/B08.IA/G2/G3 siguen pendientes para un modelo real. El diseño generativo siguiente continúa condicionado, no describe una capacidad conectada.
Roles separados: tutor explica y fundamenta; conversador mantiene interacción. Un mismo runtime puede atenderlos, con políticas distintas. Latxa 8B y Salamandra 7B se comparan sobre euskera, explicación española, concordancia, casos, verbos, alternativas válidas y abstención.

Flujo: pregunta → nivel/tema → recuperación de fragmentos autorizados → construcción de contexto → respuesta estructurada → verificar existencia de citas → presentar supported/uncertain/abstain. Verificar una cita existente no demuestra respaldo: la evaluación humana comprobará también correspondencia. Si no hay fuente adecuada, ofrecer consulta de referencia y no inventar una regla.

Base RAG: fragmentos propios revisados con source_id, página/ficha, concepto y nivel; búsqueda textual/metadatos primero. Añadir lemas y después embeddings solo si mejora Recall@k eu/es. Separar documentos privados y públicos, no entrenar ni indexar material prohibido. Evitar que solucionarios o preguntas de examen reservado contaminen evaluación.

Contexto reducido y resúmenes explícitos para conversación larga. Los resúmenes no deben convertir una conjetura de error en hecho. Registrar cambios de prompt/modelo; temperatura baja puede mejorar reproducibilidad, no garantiza verdad. Generación de ejercicios produce borradores, no publicación automática.

## ASR
Ensayar small-eu, large-v3-eu y Conformer eu; control wav2vec2 si aporta utilidad. Preprocesamiento PCM16 mono 16 kHz para los candidatos que lo requieran; no confundir frecuencia original MP3 con entrada esperada. Conservar audio original durante ensayo y documentar remuestreo.

Segmentos y texto se muestran editables. Preservar idioma eu en decodificación cuando proceda y medir detección errónea de español. Distinguir métricas con normalización ortográfica de métricas estrictas. Un ASR puede arreglar el error del alumno: medir ese fenómeno con pares controlados.

## TTS
Primera comparación: Maider/Antton originales. Alternativa Piper solo con auditado de frontend, voz y motor. Preparar batería con cifras, abreviaturas, flexión, nombres y sibilantes. Etiquetar synthetic=true y no presentar voz sintética como nativa grabada.

El frontend de aHoTTS oficial incluye supuestos de entorno Linux que deben verificarse en Windows. ONNX no garantiza compatibilidad del conjunto. Mantener parametrización, símbolos, normalización, sample rate y tratamiento de texto. Separar la licencia del recurso vocal de la del motor.

## Gestión de conversación
Modo inicial pulsar para hablar, después detección de silencios. Estados: idle, listening, transcribing, generating, speaking, cancelled, error. Un turn_id y generation_id impiden reproducir fragmentos viejos. Cancelación se propaga a modelo y reproducción. Timeouts retornan control, no bloquean la sesión.

VAD detecta actividad acústica, no fin de intención: una pausa de aprendiz no debe cortar siempre el turno. Ofrecer botón «terminé». Streaming de transcripción se marca provisional; no corregir antes de consolidar. Hablar encima del TTS requiere eco/cancelación o auriculares; no prometer dúplex transparente inicialmente.

Modos de corrección: inmediata opcional, fin de turno, fin de sesión. Por defecto fin de sesión, con dos o tres observaciones prioritarias. Respuesta natural breve; vocabulario objetivo visible; permitir repetición y ritmo más lento.

## Presupuesto de hardware: estimaciones de diseño
| Componente | Reserva inicial orientativa | Acción de validación |
|---|---|---|
| LLM 8B Q4 | ~4,5–5,5 GiB pesos más caché/buffers | Medir pico con 2k/4k de contexto y turnos repetidos. |
| ASR small | Menor carga que large; runtime/precisión cambian memoria | Medir CPU y GPU con LLM residente. |
| ASR large | Puede competir fuertemente por VRAM | No asumir coexistencia; medir offload y recargas. |
| TTS/VAD CPU | Reservar CPU y RAM sin cifra garantizada | Comprobar RTF y audio sin cortes. |
| Móvil autónomo | Memoria/temperatura desconocidas | Candidato 2B solo tras establecer baseline eu y consentimiento de instalación. |

GPU observada: 8.188 MiB. RAM PC no verificada; Moto no inspeccionado. 16 GB de RAM es umbral de ensayo propuesto y 32 GB preferibles, no recomendación de compra. No se inventan tokens/s ni NPU compatible.

LLM y ASR pueden serializarse dentro de un turno, pero si hay que cargar pesos cada vez empeora latencia. Priorizar ASR CPU/small o Conformer exportado si funciona, TTS CPU y contexto limitado. No entrenar modelos grandes de cero.

## Pronunciación

**B30 — 07/12/2026: NO-GO para diagnóstico automático; investigación resuelta.** [Expediente, protocolo, fuentes y condiciones de reapertura](B30_CAPT_EU.md). Se verificó documentalmente la existencia del modelo acústico/diccionario MFA `basque_cv` v2.0.0, antes no verificados en el estudio inicial, y evidencia eu de reconocimiento fonético. Esto no valida detección de errores reales: ningún contraste aprobado, G6 local NOT_RUN y R16 abierto. No se conectan modelos ni se añaden notas/consejos fonéticos. Se mantiene escuchar, grabarse y compararse sin diagnóstico, con permisos y límites físicos existentes.

Tres productos distintos:
1. Práctica válida ahora: referencia humana, discriminación, grabación, reproducción, autoevaluación y explicación revisada.
2. Experimento: G2P eu con variantes, alineamiento, posterior acústico/GOP, umbrales por fonema y calibración con evaluadores.
3. Promesa excluida: score profesional universal o articulación exacta deducida con certeza desde audio.

Whisper no devuelve diagnóstico fonético. CTC grafémico tampoco equivale a fonemas; alinear ortografía puede forzar una secuencia «correcta» que no se dijo. DTW, embeddings, duración o pitch no se convierten por sí solos en una nota lingüística.

El artículo S22 demuestra una línea CAPT eu, con límites históricos de acceso a corpus y distribución dialectal. Reproducir su método requiere nuevos datos, derecho de uso, modelos y anotación. No se identificó un paquete contemporáneo eu completo y verificable listo para producción.

Trabajar contrastes como esker/ezker, atso/atzo en contexto revisado; cubrir x/tx y r/rr con ejemplos seleccionados por especialista. Mantener variedad de referencia y aceptar variantes legítimas. Entonación y fluidez se informan como medidas descriptivas hasta calibración; nunca penalizar tartamudez o pausas como fallo gramatical.

## Criterios de elección
Solo después de la batería de TESTING decidir checkpoint, cuantización y runtime. Cada resultado guardará versión, hash, micrófono, condiciones, seed, prompt y normalización. Si el tutor no es fiable, conservar explicaciones curadas. Si la cascada no alcanza latencia, ofrecer turnos más lentos y texto. Si CAPT falla, retirar puntuación y conservar práctica.

