# B30 · Evaluación automática de la pronunciación en euskera

Fecha: 07/12/2026, Europe/Madrid. Rama: `px/b30-investigacion-capt-eu`.

## Decisión

**NO-GO para señalar automáticamente errores concretos o dar una nota de pronunciación en euskera. Ningún contraste queda validado para la app. B30 queda RESUELTO COMO INVESTIGACIÓN**, por la salida «informe NO-GO» prevista en el backlog. R16/F43–F46 no se dan por cumplidos y G6 no se declara superado.

La evidencia específica eu justifica investigar, pero no permite afirmar que las correcciones individuales sean suficientemente fiables. Encontrar un alineador eu corrige una incertidumbre técnica del informe inicial; no resuelve la validación del diagnóstico. La capacidad de ejecutarlo localmente tampoco elimina los falsos positivos.

Alternativa conservada: escuchar referencias autorizadas, grabarse y compararse sin nota, diagnóstico, inferencia articulatoria ni progreso fonético automático. Se mantiene el alcance y las limitaciones físicas de B13/B25; esta decisión documental no aprueba nuevas grabaciones educativas ni modifica la interfaz.

## Base, contrato y procedencia local

Base local verificada: `ad866866c968b8e0f9f51a677ac55f7efa35ec50`, HEAD y origin/main, merge de B29/PR #28. Árbol limpio al comenzar; rama ya creada por el usuario, conservada sin fetch. Ruta: `C:\Users\USUARIO\Documents\Euskera\EUSKERA_PAQUETE_REVISADO_CODEX`. La aceptación independiente de B29 sigue pendiente y no bloquea esta investigación; no se altera su trabajo.

| Entrada examinada | Consecuencia para B30 |
|---|---|
| [AGENTS](../AGENTS.md), [HANDOFF](HANDOFF_CODEX.md), [PEDAGOGY](PEDAGOGY.md), [informe inicial](../INFORME_VIABILIDAD.md) | No convertir ASR o similitud en evaluación fonética; respetar derechos y variedades. El encargo actual autoriza investigación y una prueba pequeña solo si es viable y pertinente. |
| [B30 y dependencias B01/B05/B08](BACKLOG.md), [R16](REQUIREMENTS.md), [F43–F46](../MATRIZ_VIABILIDAD.md) | La salida NO-GO satisface la investigación, sin cerrar el requisito experimental. |
| [Plan de fase 0](../revision_ingenieria_2026-12-02/PLAN_FASE_0.md), B01.N/P/A | Fixtures del núcleo y práctica personal no constituyen un corpus CAPT con errores reales y acuerdo entre evaluadores. No se encontró un expediente local de B01.A que cumpla G6. |
| B05, [G4/G6](TESTING.md), [AI_AND_VOICE](AI_AND_VOICE.md) | No hay una voz TTS aprobada por G4 que pueda tratarse como verdad fonética; sintetizar referencias no valida G6. |
| [B08.N](DECISION_B08_N.md) y B08.IA | Continuidad del núcleo con alcance reducido; sin aprobación heredada de modelos, TTS o CAPT. No repetir sus suites. |

También se leyeron los registros originales externos `..\revision_ingenieria_2026-12-02\registro_estados.json` y `HARDWARE_Y_HERRAMIENTAS.md`, sin modificarlos. SHA-256 respectivos: `2c3454314aade6eebe24cf32f6d55f1ffffb87258ccdc58fb3026992d0d369ab` y `ed60a9718c6c1a1323394563833f4752499f763b0480d872a88fded3a9fea1b0`. Son antecedentes del 02/12, no mediciones nuevas ni estados actuales de todos los hitos. El registro histórico mantiene G4/G6 sin ejecutar. El inventario informa i5-12500H, RTX 4060 Laptop de 8.188 MiB y unos 15,73 GiB de RAM utilizable; la memoria disponible de entonces no se presume disponible hoy.

## Qué aporta cada etapa

| Operación | Resultado comprobable | Lo que faltaría para corregir al alumno |
|---|---|---|
| Transcripción ASR | Palabras/grafemas reconocidos | Conservar errores reales en vez de normalizarlos; distinguir fallo del ASR de fallo del hablante. WER/CER no miden pronunciación. |
| Fonemización/G2P | Pronunciación esperada a partir del texto | Saber qué se realizó acústicamente. Una secuencia esperada no es una anotación de lo oído. |
| Alineamiento forzado | Ubicación temporal condicionada por texto/lexicón | Detectar que la secuencia impuesta no se produjo; medir fronteras, omisiones, inserciones y alternativas. |
| Reconocimiento de phones | Hipótesis acústica de segmentos | Calibrar errores del propio reconocedor en eu/L2 y cada variedad; reconocer no equivale a juzgar aceptabilidad. |
| GOP/detector supervisado | Evidencia estadística o una decisión | Etiquetas reales independientes, umbrales por contraste, abstención y validación G6. Un GOP bajo no identifica por sí solo qué corrección procede. |
| Diagnóstico e instrucción | Error localizado y consejo individual | Validar además la dirección de confusión y el consejo. El audio por sí solo no justifica afirmar la posición exacta de lengua o mandíbula. |

## Protocolo previo a cualquier nueva prueba acústica

Este protocolo se fija antes de ejecutar modelos o evaluar audios en B30. Leer publicaciones y recalcular sus tablas es análisis documental, no una prueba acústica ni validación G6.

- Unidad de decisión: realización de un contraste en una palabra/frase y contexto definidos; diagnóstico de sustitución, omisión o inserción separado de mera detección. El positivo es un **error real**. Una pronunciación legítima es un negativo, nunca un error por diferir de una sola grabación.
- Referencias: varias voces y realizaciones válidas por objetivo/registro/variedad, documentadas con fuentes y derechos. No convertir EBAZ en única pronunciación válida de todo el euskera. Indeterminado, mala captura o variedad no cubierta implican abstención.
- Datos: voces reales de aprendices con L1/nivel/variedad y condiciones acústicas conocidas; etiquetas por segmento, error y realización observada. Pares manipulados, TTS, transcripciones sintéticas y texto fonemizado automáticamente no sustituyen estas etiquetas.
- Anotación: dos evaluadores competentes, independientes y ciegos al sistema; tercero adjudica desacuerdos. Conservar etiquetas originales, rúbrica y adjudicación. Acuerdo previo a adjudicar: Cohen κ como operacionalización propuesta del objetivo de acuerdo 0,7 de G6. No inventar esos participantes ni contratarlos en este encargo; sin un recurso ya anotado que lo documente, el requisito permanece abierto.
- Separación: desarrollo, calibración y prueba sin hablantes compartidos; separar textos/ítems para medir generalización, registrar variedades por partición y demostrar ausencia de contaminación. Umbrales y abstención se congelan en calibración; nunca se ajustan mirando el test. No utilizar el banco reservado de la app.
- Métricas por contraste, dirección de confusión, variedad y subgrupo: TP, FP, TN, FN; precisión TP/(TP+FP), sensibilidad TP/(TP+FN), falsos rechazos FP/(FP+TN). Añadir cobertura/abstenciones y errores de alineamiento. La sensibilidad sobre todos los errores cuenta las abstenciones como no detectados; informar también el resultado condicionado a casos decididos para evitar un sistema que parece preciso por callar siempre.
- Incertidumbre: intervalos del 95% mediante bootstrap por hablante, conservando juntos sus segmentos; documentar seed, repeticiones y tamaño. Propuesta reproducible futura: 10.000 remuestreos, seed 30. Si faltan individuos o clases, indicar no estimable. Wilson por tokens solo puede ser una aproximación exploratoria expresamente condicionada a independencia, nunca el intervalo poblacional exigido por G6.
- Criterios G6: acuerdo al menos 0,7, precisión de diagnóstico al menos 90% y sensibilidad al menos 80% por contraste soportado, intervalos y falsos rechazos de variantes legítimas. Treinta casos por clase/contraste son solo piloto; hacen falta varias personas y cobertura real. Una media general o un accuracy alto no compensa un contraste fallido.
- Propuesta adicional de seguridad para una futura liberación: exigir límites inferiores del 95% de precisión/sensibilidad por encima de 90%/80% y límite superior del 95% de falsos rechazos como máximo 5% en cada variedad admitida. Es un criterio conservador de B30 propuesto para reabrir, no un umbral ya contenido en TESTING ni un gate superado. El diseño muestral deberá permitir estimarlo antes de ensayar.
- Reproducibilidad futura: corpus/partición/permiso/hash, modelo/revisión/hash, vocabulario/G2P/variantes, runtime y dependencias, precisión numérica, decodificación, seed, audio original y preprocesamiento, dispositivo y condiciones. Cambiar frontend, pesos o cuantización exige revalidación; el hardware apto no demuestra precisión lingüística.

Antes de probar se exige una muestra pequeña permitida, etiquetas pertinentes y artefactos de tamaño compatible con el encargo. Sin ese conjunto, registrar `NOT_RUN`; no sustituirlo por una demo sintética.

## Comparación de candidatos locales

Prioridad de investigación futura, no autorización de instalación ni ranking de precisión. **Ninguno aporta actualmente validación G6 reproducida para este proyecto.** Las licencias de fichas se registran como declaraciones publicadas; no se han auditado binarios descargados.

| Prioridad / candidato y versión documental | Evidencia específica eu y cobertura | Aprendices/anotación y carencia decisiva | Licencias y requisitos/coste |
|---|---|---|---|
| 1. MFA + `basque_cv` acústico y diccionario **v2.0.0**, compatibles según ficha con MFA 2.0.0 [S04–S06] | Alineamiento GMM-HMM/MFCC; CV7, 91 h, 842 voces. Inventario distingue s̺/s̻/ʃ y r/ɾ; africadas pueden representarse como secuencias. Variedad: N/A. | No aporta benchmark de errores L2 ni precisión por contraste. Tiene utilidad como infraestructura; un TextGrid no valida correcciones. | Fichas específicas: CC0 para ambos; catálogo general de diccionarios indica CC BY 4.0: discrepancia pendiente de resolver por artefacto. Motor MIT. CPU/Kaldi; integración Windows y dependencias por fijar, sin instalación. Hipótesis local de menor carga que Transformers; RTF/RAM no medidos. |
| 2. GOP HMM/AhoSR **LREC 2012**, ampliación **tesis 2019** [S01–S03] | Línea eu directa, no extrapolación; análisis histórico cuantitativo debajo. | Datos y anotaciones de autores no disponibles aquí con permiso y paquete reproducible. No satisface el esquema de evaluadores G6. | Licencias/versión desplegable de AhoSR, pesos, lexicón y etiquetas: no verificadas. No se declara coste cero ni distribución autorizada. CPU plausible por arquitectura; Windows, memoria y velocidad pendientes. Reentrenar queda fuera de B30. |
| 3. CTC fonético `facebook/wav2vec2-xlsr-53-espeak-cv-ft`, revisión `2c733782da5604684829819a5eb744c193fe9398` [S07–S08] | Reconoce etiquetas fonéticas a 16 kHz. Paper v1/2021 incluye eu en test; PER eu 13,7% con n-gram y 20,8% Viterbi en tabla 8. Referencias fonemizadas desde texto con eSpeak, no errores de aprendices escuchados. | Sin diagnóstico eu por contraste/variedad ni etiquetas G6. Los resultados del paper no se asignan automáticamente al checkpoint ni a otro decodificador. | Ficha Apache-2.0; frontend eSpeak y runtime requieren auditoría separada. Archivo de pesos anunciado ~1,26 GB. CPU o GPU como hipótesis de ensayo; buffers, entorno Torch/Transformers y rendimiento local sin verificar. |
| 4. CTC grafémico `gttsehu/wav2vec2-xls-r-300m-bp1-es_eu`, revisión `199a7ba4538288b87d2ce8903a031057abab0be3` [S09] | Basque Parliament, WER publicado 0,0367; vocabulario inspeccionado contiene letras, no inventario fonético. | Texto parlamentario, sin benchmark L2 fonético ni cobertura dialectal diagnóstica documentada. No basta reinterpretar logits de letras como GOP fonémico. | Apache-2.0 en ficha; ~1,26 GB de pesos. CPU/GPU factibles como hipótesis; no se midieron. Adaptación fonémica requeriría trabajo/datos nuevos, no autorizado aquí. |
| 5. Whisper eu como **control de transcripción**: small-eu revisión `d18280337b13312fdcdda6aabfd599ff94c4a7c5`; large-v3-eu, ficha consultada 07/12 [S10–S11] | small: WER publicado 7,63 en CV18; large: 10,62% en CV13. Son evaluaciones distintas, sin comparación directa. | Sin etiquetas de error fonético real ni resultados por s/z/x, ts/tz/tx, r/rr. Transcripción correcta no prueba pronunciación correcta. | Fichas Apache-2.0. small anuncia GGML ~488 MB o safetensors ~967 MB; priorizaría CPU/small como control. large compite más por recursos, sin estimar VRAM libre ni aprobar descarga. Conversión/runtime/equivalencia pendientes. |
| Comparador diferido: Allosaurus **1.0.2**, modelo **uni2005** [S12] | Reconocedor universal de phones; no se identificó evaluación diagnóstica eu/L2 por contraste. Inventario nominal multilingüe no prueba cobertura acústica. | No hay corpus de errores eu anotados que permita calibrarlo aquí. No se utiliza el rendimiento de otros idiomas como evidencia eu. | Código GPL-3.0; licencia/procedencia de pesos a verificar aparte. CPU por defecto, GPU opcional según documentación. Tamaño y carga concretos pendientes; descarga automática no ejecutada. |

Para MFA, el inventario no demuestra separación acústica efectiva: una africada escrita como dos phones exige verificar fronteras y oposición con una secuencia o fricativa. Añadir variantes al diccionario puede mejorar alineamiento, pero también ocultar un error; decidirlo requiere etiquetas y rúbrica. La ficha advierte que el alineamiento debe encajar todos los phones previstos y puede desplazar fronteras cuando la realización es reducida [S05].

Las revisiones HF anteriores son identificadores observados de repositorio, **no hashes verificados de los pesos**. No se descargó ninguno. `main`, `latest` o el nombre del modelo no bastarían para un ensayo futuro. MFA necesitaría fijar release/binarios y dependencias compatibles; no se presume que un runtime 3.x sea intercambiable con la compatibilidad 2.0.0 de las fichas. Para large-v3-eu no se congeló revisión de pesos porque queda descartado como diagnóstico y no se ejecutará.

El Python disponible es MSYS 3.14.3: se utilizó solo su biblioteca estándar. Su presencia no acredita compatibilidad con Torch/Kaldi. No se instalaron dependencias ni se consultaron modelos privados. En rutas con licencias abiertas no hay API de pago obligatoria; siguen existiendo costes de cómputo, preparación y anotación, sin presupuesto ni contratación en este encargo.

### Fonemas, prosodia y articulación: resultados que no son intercambiables

| Alcance R16 | Evidencia disponible y límite | Decisión |
|---|---|---|
| F43: s↔z, s/z↔x | Hay inventarios y estudios eu, pero no matriz direccional G6 para la app ni falsos rechazos por variedad legítima. | NO-GO para cada oposición/dirección. |
| F43: ts↔tz↔tx y fricativa↔africada | El inventario y los resultados por familia no son validación de cada contraste. | NO-GO para cada oposición/dirección. |
| F43: r↔rr | La presencia de r/ɾ en un lexicón no aporta etiquetas de realizaciones aceptables en sus contextos. | NO-GO. |
| F44: sílabas | Fronteras/duración del alineador dependen del lexicón y de reducciones legítimas. Sin referencia multivariante ni anotación del error silábico. | NO-GO para corregir o puntuar. |
| F44: ritmo, fluidez, entonación | F0, energía, pausas, velocidad o DTW describen semejanzas; falta relacionarlas con errores reales eu, registro y accesibilidad. | NO-GO para diagnóstico; ni siquiera se añaden descriptores a la app. |
| F45: articulación precisa | Los candidatos analizan señal acústica, sin validación de inferencia articulatoria individual. | NO-GO; no indicar dónde puso el alumno la lengua. |
| F46: evolución y repaso | Repetir una medida no validada puede registrar aprendizaje del detector. Autoevaluación separada puede servir, sin dominio automático. | Mantener escucha/grabación/comparación; sin curva de nota fonética ni nuevos datos de progreso. |

La norma 87 EBAZ, actualizada formalmente el 19/12/2025, es referencia para habla cuidada y complemento de las hablas existentes. Reconoce diversidad; no autoriza a rechazar una realización legítima por no coincidir con una referencia única [S13]. Las decisiones anteriores son inferencias de seguridad del proyecto a partir de esa diversidad y de las carencias de validación, no afirmaciones de que todo contraste sea imposible de detectar.

## Corpus y posibilidad de una prueba pequeña

| Recurso / versión | Voces y anotaciones observadas | Permiso, acceso y utilidad para G6 |
|---|---|---|
| Speecon-like eu / artículos 2012 y 2014, tesis 2019 [S01–S03] | Incluye voces L2; su existencia no implica que las etiquetas CAPT usadas por los autores acompañen al corpus ASR. | «No público en 2012» es un dato histórico, no una afirmación de inaccesibilidad perpetua. La tesis posterior lo describe como disponible; no se verificó aquí descarga, licencia de las etiquetas y particiones listas para G6. No obtener datos por contacto ni inferir permiso. |
| Common Voice eu **27.0**, `cv-corpus-27.0-2026-09-11` [S14] | Audio leído/texto y metadatos de acento autodeclarados; no error fonético L2 adjudicado. | CC0 declarado, con condiciones de acceso que prohíben reidentificar y volver a alojar/compartir el dataset. Paquete anunciado 14,49 GB, no descargado. Puede ayudar a estudiar cobertura, no reemplaza G6. |
| OpenSLR **76**, publicación 2020 [S15] | Frases eu de voluntarios, WAV y texto; control de calidad con errores posibles. No certifica L1 ni errores CAPT anotados. | CC BY-SA 4.0. ZIPs anunciados de 1,6/1,4 GB, no descargados. Una muestra podría probar carga/alineamiento, pero no validar sensibilidad con errores reales etiquetados. |
| HiTZ-Aholab Basque TTS **1.0**, Zenodo 17952596, 16/12/2025 [S16] | Habla leída de profesionales nativos para síntesis; no aprendices ni etiquetas de diagnóstico. | Se verificó descripción, no se cerró licencia por archivo: no admitir para ensayo/redistribución sin esa auditoría. Candidato de referencia futura, no prueba G6. |
| MentorIA, póster **v1**, 03/12/2026, DOI 10.5281/zenodo.24778856 [S17] | Propone errores sintéticos de transcripción para lectura infantil eu; alineación palabra/carácter. | CC BY 4.0 declarada para el póster. No es un corpus acústico L2 anotado por fonema ni valida G6. Tampoco se confunde su población infantil con el uso adulto de la app. |

**Resultado de búsqueda: no se localizó un conjunto pequeño ya autorizado que reúna audio eu de aprendices, etiquetas de errores reales, múltiples referencias/variedades, evaluadores y particiones G6 junto con un detector reproducible sin entrenamiento ni descarga pesada.** Esto describe los recursos inspeccionados; no demuestra inexistencia de cualquier corpus privado o futuro.

Por ello, la prueba acústica local queda **NOT_RUN**, con preparación/aceptación bloqueadas por esas carencias. No hay latencia, memoria pico, precisión o sensibilidad local medidas. Una prueba de carga sin etiquetas podría funcionar técnicamente y seguir sin resolver B30; no se hace para aparentar validación. No se subió voz personal, no se utilizó el banco reservado y no se entrenó nada.

## Qué permiten concluir los resultados publicados

### Evidencia CAPT eu 2012

[S01], §§2–3, pp. 4123–4125: corpus de 230 voces (149 nativas; 56 L2 alto; 25 L2 bajo). Umbrales con errores simulados; entrenamiento final de 76 nativas orientales y 13 reservadas. Test 3: un experto anota 14 aprendices y dos phones, sin acuerdo entre evaluadores. La tabla 2 da CA/CR/FA/FR, no confusiones direccionales ni cobertura G6 de todos los contrastes.

Se mantienen los códigos SAMPA de la publicación, `ts` y `s` seguidos de acento grave; no se asignan automáticamente a letras modernas porque el enlace histórico al inventario no resultó accesible. No equivale a medir «ts contra tz».

### Ampliación eu 2019

[S02], §10.4.2 y tablas 10.3/10.6, pp. impresas 144–147 (PDF 174–177): 30 usuarios, 78 archivos, 1.269 phones y 29 errores reales etiquetados; anotación manual sin acuerdo documentado. Resultados por familias, no por contraste. Fricativas: 13 errores y 125 correctos; africadas: 10 y 83. Datos sin perfiles completos, licencia de etiquetas ni splits G6 reproducibles aquí. El ensayo escolar de 20 estudiantes de §6.6 evalúa WWSV por palabra; no se toma su resultado como precisión fonémica.

### Reanálisis retrospectivo ejecutado localmente

Se define **error como positivo**: TP=CR, FP=FR, TN=CA, FN=FA. Accuracy/SA no es precisión de diagnóstico. En 2012 las celdas son aproximaciones enteras reconstruidas desde porcentajes y tamaños publicados, con posibles diferencias de centésimas por redondeo/truncamiento; no se recuperaron anotaciones originales. En 2019 se reconstruyen desde tasas por clase de tabla 10.6 y tamaños de tabla 10.3. No se mezclan denominadores entre publicaciones.

| Publicación / unidad | TP / FP / TN / FN reconstruidos | Precisión de error, % [Wilson 95%] | Sensibilidad, % [Wilson 95%] | Falso rechazo entre correctos, % [Wilson 95%] |
|---|---|---|---|---|
| 2012, phone «ts + acento grave» | ≈355 / 108 / 267 / 83 | ≈76,67 [72,61; 80,30] | ≈81,05 [77,12; 84,44] | ≈28,80 [24,45; 33,58] |
| 2012, phone «s + acento grave» | ≈393 / 262 / 458 / 235 | ≈60,00 [56,20; 63,68] | ≈62,58 [58,73; 66,28] | ≈36,39 [32,96; 39,97] |
| 2019, familia fricativas | 11 / 40 / 85 / 2 | 21,57 [12,49; 34,63] | 84,62 [57,77; 95,67] | 32,00 [24,46; 40,61] |
| 2019, familia africadas | 8 / 42 / 41 / 2 | 16,00 [8,34; 28,51] | 80,00 [49,02; 94,33] | 50,60 [40,06; 61,09] |

**Son cálculos propios sobre tablas históricas, no resultados de inferencia local.** Los intervalos suponen tokens independientes y solo ilustran incertidumbre condicional; faltan datos por hablante para intervalos válidos de generalización. No cuantifican falsos rechazos por variedad legítima: esa métrica sigue no estimable. Tampoco permiten reconstruir las confusiones por contraste. Las precisiones de estas unidades están por debajo del objetivo G6; no se concluye que todo modelo futuro falle igual ni que G6 haya sido ejecutado y fallado en esta máquina.

El cálculo y su comando están conservados abajo. No se calculan intervalos ficticios para WER, PER o contrastes sin sus denominadores. Para s↔z, s/z↔x, ts↔tz↔tx y r↔rr: precisión/sensibilidad/intervalos G6 por contraste **no estimables** con los recursos inspeccionados.

## Contraste final con G6

| Condición | Evidencia para esta app | Estado |
|---|---|---|
| Audio real L2, errores y múltiples referencias permitidas | Existen antecedentes publicados; no un lote admisible completo disponible aquí. | BLOCKED para preparar ensayo. |
| Dos evaluadores ciegos, tercero y acuerdo ≥0,7 | No documentado para un conjunto reproducible utilizable en este encargo. | No acreditado; no inventar evaluadores. |
| Calibración/test separados por hablante/texto, variedades legítimas | No se puede auditar para un lote G6 y los checkpoints candidatos. | No acreditado. |
| Precisión ≥90%, sensibilidad ≥80% por contraste | Reanálisis histórico insuficiente y sin métricas direccionales. | No acreditado; sin contraste aprobado. |
| Intervalos por hablante y falsos rechazos por variedad | No disponibles; Wilson orientativo no los reemplaza. | No estimable. |
| Prueba acústica local pertinente | No existe la combinación admisible de datos/etiquetas/modelo dentro del alcance. | NOT_RUN. |
| Decisión de investigación B30 | NO-GO documentado, alternativa y reapertura definidas. | RESUELTO, sin PASS de G6/R16. |

No contratar un profesional no se convierte en un requisito cumplido. Las fuentes públicas pueden justificar una explicación general, pero no generan etiquetas perceptivas independientes de grabaciones que nadie ha evaluado. La excepción B20 para lectura personal no se amplía al diagnóstico de voz.

## Reapertura y alternativa educativa

Reabrir solo ante evidencia nueva concreta: corpus permitido ya anotado que documente el proceso humano exigido por G6, acceso a referencias y variantes, particiones auditables y detector/pesos/frontend/runtime fijados. Si no existen esos datos y no se contará con evaluadores, mantener el NO-GO; no iniciar contratación ni recoger voz del usuario como sustituto.

El siguiente encargo tendría que elegir un **único contraste/contexto/registro** con suficiente evidencia y congelar el protocolo anterior antes del test. Primero auditar licencias, inventarios y tamaños; después un ensayo externo a la app en un entorno aislado, sin entrenar ni tocar el banco reservado. Medir errores del alineador y del detector por separado; revisar umbrales, cobertura, acuerdo, intervalos y falsos rechazos. Solo los contrastes que realmente superen el criterio podrían recibir un GO limitado; los demás conservarían abstención y NO-GO. No aprobar F44/F45 por éxito de F43.

Mientras tanto: referencia humana autorizada con variedad/registro indicados, escucha y repetición, grabación efímera y comparación secuencial bajo los controles existentes. Puede conservarse autoevaluación explícita cuando exista un flujo autorizado, sin transformarla en diagnóstico objetivo. La síntesis se identifica como tal y conserva G4; ninguna nota, semáforo fonético ni consejo articulatorio generado se habilita con esta decisión. No se implementa una función nueva en B30 ni se inicia B31/B32.

## Registro de ejecución y comandos

Fecha de ejecución documental: 07/12/2026. Herramientas observadas: Git `2.45.1.windows.1`, PowerShell `7.7.0`, Python stdlib `3.14.3`. No versiones de runtimes ML ejecutados porque no hubo inferencia. `rg` no estaba disponible; se utilizaron `git grep`, `git ls-files`, `Select-String` y lecturas acotadas, sin instalar herramientas.

Comandos de base ejecutados desde la raíz de la copia:

```powershell
git status --short --branch
git rev-parse --show-toplevel HEAD origin/main
git merge-base --is-ancestor ad866866c968b8e0f9f51a677ac55f7efa35ec50 HEAD
git log -3 --oneline
```

Resultados: rama B30, ninguna entrada de cambios iniciales, HEAD/origin/main iguales al SHA autorizado; comprobación de ancestro exit 0. No fetch, creación de rama, cambio de copia, commit, push, PR ni merge en esta reanudación. El fallo de fetch de la intervención anterior no se repitió y no condiciona la verificación local expresamente autorizada.

Reanálisis ejecutado fuera de la app, sin dependencias externas (entrada/stdout en la sesión, sin añadir código al repositorio):

```powershell
@'
import sys, math
print('Python', sys.version.split()[0])

def wilson(x, n):
    z=1.959963984540054
    p=x/n
    d=1+z*z/n
    c=(p+z*z/(2*n))/d
    h=z*math.sqrt(p*(1-p)/n+z*z/(4*n*n))/d
    return f'{100*p:.2f}% [{100*(c-h):.2f}, {100*(c+h):.2f}]'

# 2012: recuentos aproximados compatibles con las tablas publicadas.
# 2019: reconstruccion desde tasas por clase y tamanos de tabla 10.3.
for name, tp,fp,tn,fn in [
    ('2012 ts`',355,108,267,83),
    ('2012 s`',393,262,458,235),
    ('2019 fricativas',11,40,85,2),
    ('2019 africadas',8,42,41,2),
]:
    print(name, 'TP FP TN FN:',tp,fp,tn,fn)
    print('precision',wilson(tp,tp+fp))
    print('sensibilidad',wilson(tp,tp+fn))
    print('falso_rechazo',wilson(fp,fp+tn))
'@ | python -
```

Salida: Python 3.14.3, valores de la tabla de reanálisis. No es una prueba sintética de pronunciación ni reproducción de los modelos históricos. Inferencia, captura/subida de voz, entrenamiento, descargas de pesos/corpus, TTS/ASR/alineamiento local, suites JVM/Android/CI/UI: **no ejecutados**. Solo se comprueba documentación y aritmética pertinente a B30.

## Fuentes primarias y límites de consulta

Todas consultadas el 07/12/2026. Se abrieron publicaciones/fichas originales, no se usó una reseña secundaria como evidencia técnica. Se registran versiones cuando son observables; consulta de una ficha no equivale a verificación de pesos ni permisos por archivo.

| ID | Fuente y localizador | Uso y límite |
|---|---|---|
| S01 | [Odriozola et al., LREC 2012, PDF](https://aclanthology.org/L12-1488.pdf), §§2–3, tabla 2, pp. 4123–4125 | CAPT eu y tabla histórica; original S22 del proyecto. |
| S02 | [Odriozola, tesis 2019, PDF de Aholab](https://aholab.ehu.eus/aholab/public/PhD/OdriozolaPhD.pdf?_t=1626189501), §§6.6 y 10.4, tablas 10.3/10.6 | Ampliación y límites de unidades/métricas. No se incorpora corpus ni etiquetas. |
| S03 | [Odriozola et al., LREC 2014, PDF](https://aclanthology.org/L14-1583.pdf), §§2 y 2.6 | Descripción posterior de Speecon-like; no concede licencia CAPT por citarlo. |
| S04 | [Basque CV acoustic model v2.0.0](https://mfa-models.readthedocs.io/en/latest/acoustic/Basque/Basque%20CV%20acoustic%20model%20v2_0_0.html), Model/Training corpora | Existencia y metadatos del alineador eu. |
| S05 | [Basque CV dictionary v2.0.0](https://mfa-models.readthedocs.io/en/latest/dictionary/Basque/Basque%20CV%20dictionary%20v2_0_0.html), Phones/Performance Factors | Inventario, limitaciones y licencia específica declarada. |
| S06 | [Catálogo de diccionarios](https://mfa-models.readthedocs.io/en/latest/dictionary/index.html) y [licencia del motor MFA](https://github.com/MontrealCorpusTools/Montreal-Forced-Aligner/blob/main/LICENSE) | Discrepancia CC BY 4.0/CC0; MIT del motor no cubre automáticamente cada modelo/diccionario. |
| S07 | [Meta, checkpoint fonético y ficha](https://huggingface.co/facebook/wav2vec2-xlsr-53-espeak-cv-ft), [revisión](https://huggingface.co/facebook/wav2vec2-xlsr-53-espeak-cv-ft/commit/2c733782da5604684829819a5eb744c193fe9398) | Salida fonética y licencia, sin calibración CAPT. |
| S08 | [Xu et al., arXiv:2109.11680, PDF consultado v1](https://arxiv.org/pdf/2109.11680), §§3.1–3.2, tabla 8 | Evidencia eu de reconocimiento fonético; las referencias derivan de texto. |
| S09 | [GTTSEHU, ficha ASR](https://huggingface.co/gttsehu/wav2vec2-xls-r-300m-bp1-es_eu), [revisión](https://huggingface.co/gttsehu/wav2vec2-xls-r-300m-bp1-es_eu/commit/199a7ba4538288b87d2ce8903a031057abab0be3), [vocabulario](https://huggingface.co/gttsehu/wav2vec2-xls-r-300m-bp1-es_eu/blob/main/vocab.json) | Grafemas y resultados ASR; no inferencia fonémica. |
| S10 | [Whisper small-eu, ficha](https://huggingface.co/xezpeleta/whisper-small-eu), [revisión](https://huggingface.co/xezpeleta/whisper-small-eu/commit/d18280337b13312fdcdda6aabfd599ff94c4a7c5) | Control ASR y tamaños publicados en Files. |
| S11 | [HiTZ Whisper large-v3-eu](https://huggingface.co/HiTZ/whisper-large-v3-eu), Evaluation/License | Control ASR de mayor carga; sin pesos fijados o descargados. |
| S12 | [Allosaurus, autores](https://github.com/xinjli/allosaurus), Models/Device, [setup.py](https://github.com/xinjli/allosaurus/blob/master/setup.py) | Versión 1.0.2/uni2005; sin validación eu diagnóstica identificada. |
| S13 | [Euskaltzaindia, norma 87 EBAZ](https://www.euskaltzaindia.eus/dok/arauak/Araua_0087.pdf), preámbulo y diversidad, pp. 1–2 | Norma formal actualizada 19/12/2025; respetar hablas legítimas. |
| S14 | [Mozilla, Common Voice eu 27.0](https://mozilladatacollective.com/datasets/cmu5xc07l00e6o10740qugb6a), licencia/uso/metadatos | Habla leída ASR, acceso y condiciones; no anotación G6. |
| S15 | [OpenSLR 76](https://www.openslr.org/76/), License/About | Audio humano transcrito; CC BY-SA 4.0 y limitación de etiquetas. |
| S16 | [HiTZ-Aholab Basque TTS 1.0](https://zenodo.org/records/17952596), descripción; [Maider](https://huggingface.co/HiTZ/TTS-eu_maider), licencias de recurso/modelo | Descripción del corpus; ficha Maider declara Apache-2.0 y recurso vocal CC BY 4.0. No se transfiere automáticamente esa licencia a cada archivo del depósito. B05/G4 siguen abiertos. |
| S17 | [Macicior y Pérez-Goya, MentorIA, póster v1](https://zenodo.org/records/24778856), Description/Files | Evidencia reciente de propuesta sintética; no benchmark acústico validado. |

Búsquedas representativas: «Basque pronunciation assessment CAPT mispronunciation detection learner speech corpus phoneme»; «Basque pronunciation assessment mispronunciation detection dataset 2024 2025 2026»; «Basque forced alignment phoneme models Montreal forced aligner wav2vec2 pronunciation assessment»; «site.ehu.eus CAPT corpus euskera pronunciación evaluación automática». Se amplió la búsqueda primaria para comprobar carencias de cobertura y publicaciones recientes, sin interpretar ausencia de resultados como prueba universal de inexistencia.

Incidencias de consulta: el enlace histórico SAMPA `https://aholab.ehu.es/sampa_basque.html` y su variante `.eus` no fueron accesibles; ESSV 2012 devolvió verificación web; fallaron algunos enlaces raw/HTML/instalación y el PDF descargable del póster. Se usaron el PDF original LREC, la tesis y fichas de autor accesibles. Se inspeccionaron las tablas de la tesis por texto y captura; no se necesitó ejecutar ningún código remoto ni descargar modelos. No se declara leída una fuente inaccesible ni se copian materiales de terceros al repositorio.

## Cierre y siguiente paso exacto

Investigación y decisión completadas. Publicado: métodos/recursos con evidencia eu y límites anteriores. Comprobado localmente: base, contratos, aritmética histórica y comprobaciones documentales; **ningún rendimiento acústico**. Pendiente: conjunto G6 autorizado y anotado, auditoría de artefactos, validación por contraste y hardware con modelos reales. No hay tarea automática de implementación siguiente.

Si se interrumpe la entrega antes de verificarla, el siguiente paso es ejecutar únicamente `git diff --check`, comprobar los enlaces locales del informe y las referencias B30 añadidas, y revisar que el diff contiene solo documentación y conserva el SHA/base. Si esas comprobaciones ya constan debajo, B30 no necesita más trabajo hasta que aparezca evidencia que permita reabrirlo. No tocar B29 ni iniciar B31/B32.

### Verificación documental de entrega

- `git diff --check`: sin errores. El archivo nuevo también se comprobó expresamente: sin espacios finales, Unicode de sustitución ni cercas de código desequilibradas.
- 17 enlaces locales comprobados: los 11 del informe y las seis referencias nuevas desde documentos existentes; ninguno ausente. URLs externas contrastadas mediante las fuentes primarias anteriores, con sus incidencias declaradas.
- Solo siete archivos Markdown de `documentacion_tecnica` cambiados: este informe, BACKLOG, REQUIREMENTS, AI_AND_VOICE, TESTING, DECISIONS y RISKS. Ninguna modificación/eliminación ajena ni archivo staged; HEAD/base conservados.
- Comparación con HEAD: sección B29 y secciones desde B31 del backlog idénticas. Los párrafos originales de G6 y la definición original R16 se conservan; se añadieron notas de resultado, sin convertirlos en PASS.
- La verificación es documental; no se repitieron suites ni se ejecutó audio. Siguiente paso: ninguno para cerrar B30 como investigación. Para reabrir el diagnóstico, aportar primero la evidencia nueva definida arriba.
