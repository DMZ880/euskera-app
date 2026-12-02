# Fuentes y registro de evidencia

Consulta: 2 de diciembre de 2026. Las referencias S se utilizan en todo el paquete. «Verificado documentalmente» significa que se consultó la ficha, documentación o artículo; no que se ejecutó el modelo. Las cifras de los autores se identifican como tales. No se descargaron pesos ni se ejecutaron benchmarks. Las propuestas y umbrales de aceptación son decisiones de este estudio.

| ID | Fuente primaria consultada | Evidencia y límite |
|---|---|---|
| S01 | [HEOC, HABE/Gobierno Vasco](https://www.euskadi.eus/helduen-euskalduntzearen-oinarrizko-curriculuma-heoc/web01-s2oga/eu/) | Currículo adulto y tablas horarias; marco, no garantía individual. |
| S02 | [AISA, ficha oficial](https://www.ikasbil.eus/es/oinarrizkoak-fitxa?articleId=16156838) | A1; PDF alumno/docente y medios de 20 unidades. Los nombres de los siete medios locales aparecen en unidad 1. No se acredita licencia general para adaptar todo el catálogo. |
| S03 | [Modelos de exámenes HABE](https://www.ikasbil.eus/es/azterketa-ereduak) | Banco oficial para diseñar tareas y contrastar criterios. Consulta no equivale a permiso de redistribución. |
| S04 | [Euskaltzaindia, norma 87 EBAZ](https://www.euskaltzaindia.eus/dok/arauak/Araua_0087.pdf) | Pronunciación cuidada; actualización formal 19/12/2025. No sustituye a los dialectos. |
| S05 | [Euskaltzaindia, s/z](https://www.euskaltzaindia.eus/index.php?Itemid=392&id=1252&lang=eu&option=com_ebe&task=bilaketa&view=bilaketa) | Contrastes s/z y ts/tz en registro cuidado. |
| S06 | [Latxa, ACL 2024](https://aclanthology.org/2024.acl-long.799/) | Modelos y benchmarks específicos. Son mayoritariamente tareas cerradas, no certificación como docente. |
| S07 | [Latxa Instruct, estudio completo v3](https://arxiv.org/html/2506.07597v3) | Adaptación e instrucciones en euskera y evaluación humana. Distinguir resultados de 8B y 70B. |
| S08 | [Latxa 3.1 8B Instruct](https://huggingface.co/HiTZ/Latxa-Llama-3.1-8B-Instruct) | Candidato conversacional específico de euskera; castellano pedagógico sin validar. |
| S09 | [Licencia real de Latxa, revisión identificada](https://huggingface.co/HiTZ/Latxa-Llama-3.1-8B-Instruct/blob/1c5b400941581218a960b328d579e87e141292cc/LICENSE) | Acuerdo Llama–Latxa; atribución «Built with Llama and Latxa», condiciones adicionales. No es Apache/MIT. Antes de distribuir, fijar revisión y conservar texto completo. |
| S10 | [Salamandra 7B Instruct](https://huggingface.co/BSC-LT/salamandra-7b-instruct) | Apache-2.0; incluye euskera y BasqueBench. Alternativa multilingüe para comparar, sin garantía de corrección docente. |
| S11 | [Salamandra 2B Instruct](https://huggingface.co/BSC-LT/salamandra-2b-instruct) | Apache-2.0; candidato reducido. Tamaño permite explorar móvil, no demuestra calidad/velocidad en Moto. |
| S12 | [Whisper large-v3-eu, HiTZ](https://huggingface.co/HiTZ/whisper-large-v3-eu) | Apache-2.0, WER publicado 10,62% Common Voice 13 evaluación. Ficha excluye baja latencia sin optimización. |
| S13 | [Conformer Transducer eu, HiTZ](https://huggingface.co/HiTZ/stt_eu_conformer_transducer_large) | Apache-2.0, ~119M parámetros. Autores: WER 2,79 CV16.1 test, 3,83 Parliament test. No comparar directamente con S12. |
| S14 | [Whisper small-eu, X. Ezpeleta](https://huggingface.co/xezpeleta/whisper-small-eu) | Apache-2.0; WER publicado 7,63 CV18 y 9,5479 validación composite; descripción de split requiere reproducibilidad. |
| S15 | [wav2vec2 XLS-R 300M bilingüe, EHU](https://huggingface.co/gttsehu/wav2vec2-xls-r-300m-bp1-es_eu) | Apache-2.0; adaptación Parliament. CTC produce grafemas, no diagnóstico fonético. |
| S16 | [Maider, HiTZ](https://huggingface.co/HiTZ/TTS-eu_maider) | Voz eu VITS/ONNX; ficha Apache-2.0 y recurso de voz CC-BY-4.0. |
| S17 | [Antton, HiTZ](https://huggingface.co/HiTZ/TTS-eu_antton) | Segunda voz eu, mismas capas de licencia publicadas. |
| S18 | [aHoTTS VITS, código](https://github.com/hitz-zentroa/aHoTTS) | Apache-2.0; herramientas de síntesis. Incluye biblioteca Linux .so: portar frontend/runtime a Windows no está probado. |
| S19 | [Maider Piper, Itzune](https://huggingface.co/itzune/maider-tts) | Derivado de terceros, ONNX y fonemización espeak-ng eu. Validar fidelidad y procedencia por separado. |
| S20 | [Piper mantenido](https://github.com/OHF-Voice/piper1-gpl) | Motor GPL-3.0; no atribuirle MIT por la licencia de un repositorio antiguo. |
| S21 | [MMS TTS eus, Meta](https://huggingface.co/facebook/mms-tts-eus) | Compatible nominalmente con eu; CC-BY-NC-4.0. Comparador no comercial, no primera elección pública. |
| S22 | [Odriozola y cols., LREC 2012, artículo completo](https://aclanthology.org/L12-1488.pdf) | CAPT/GOP real en eu. Corpus usado no era público entonces; errores simulados y variación dialectal limitan generalización. No es paquete actual listo para integrar. |
| S23 | [Montreal Forced Aligner, alineamiento](https://montreal-forced-aligner.readthedocs.io/en/latest/user_guide/workflows/alignment.html) | Requiere modelo acústico y diccionario compatibles. No se verificó un paquete eu completo listo para este proyecto. |
| S24 | [HABE–HiTZ C1, artículo LREC 2026](https://aclanthology.org/2026.lrec-1.54.pdf) | Estudio especializado de escritura, 3.200 ensayos C1. No valida A1–B2. |
| S25 | [SFE Latxa 8B](https://huggingface.co/EkhiAzur/SFE_Latxa_8B) | Gated; condiciones visibles: investigación solamente. Ficha advierte mal rendimiento esperado fuera de C1. |
| S26 | [Dataset HABE–HiTZ C1](https://huggingface.co/datasets/EkhiAzur/HABE-HiTZ_C1_Dataset) | Acceso condicionado, investigación solamente; no descargado ni redistribuible por inferencia. |
| S27 | [IXA POS y lematización](https://github.com/ixa-ehu/ixa-pipe-pos) | Código Apache-2.0 y modelo eu; verificar licencia de cada binario/corpus. |
| S28 | [Catálogo CLARIN EHU](https://ixa2.si.ehu.eus/clarin-es/es/recursos) | Eustagger, Maltixa, Xuxen, ixaKat. Catálogo no concede licencia ni disponibilidad offline. |
| S29 | [Xuxen, CLARIN](https://ixa2.si.ehu.eus/clarin-es/es/node/42) | Herramienta ortográfica/gramatical eu real. Sin API abierta y redistribución del módulo elegida verificadas. |
| S30 | [Elhuyar](https://hiztegiak.elhuyar.eus/) | Consulta de diccionario disponible. No se verificó permiso para descargar su base y empaquetarla. |
| S31 | [OpenSLR 76](https://www.openslr.org/76/) | Audio eu humano transcrito; CC-BY-SA-4.0, control de calidad con posibles errores. No es curso graduado. |
| S32 | [BGE-M3](https://huggingface.co/BAAI/bge-m3) | MIT, recuperación multilingüe; sin evidencia específica suficiente de recuperación gramatical eu en esta investigación. Candidato experimental, no dependencia obligatoria. |
| S33 | [llama.cpp](https://github.com/ggml-org/llama.cpp) | MIT, GGUF, cuantización y ejecución C/C++, CPU/GPU. Conversión concreta de Latxa pendiente. |
| S34 | [faster-whisper](https://github.com/SYSTRAN/faster-whisper) | MIT, CTranslate2, CPU/GPU; requisitos CUDA/cuDNN deben fijarse con versión. Benchmarks del repositorio no son del hardware del usuario. |
| S35 | [whisper.cpp](https://github.com/ggml-org/whisper.cpp) | MIT; ejecución móvil/escritorio; verificar equivalencia tras convertir fine-tuning eu. |
| S36 | [Silero VAD](https://github.com/snakers4/silero-vad) | MIT, detector de voz ONNX. No clasifica pronunciación ni conoce fin semántico de turno. |
| S37 | [Compose, compatibilidad](https://kotlinlang.org/docs/multiplatform/compose-compatibility-and-versioning.html) | Página consultada describe Compose 1.13.0; Windows/Android y JDK17+ para empaquetar. |
| S38 | [KMP, matriz](https://kotlinlang.org/docs/multiplatform/multiplatform-compatibility-guide.html) | Página consultada: Kotlin 2.5.0, Gradle 8.14–9.8.1, AGP 8.8.2–9.4.1. Rango documental, no combinación compilada aquí. |
| S39 | [Flutter, plataformas](https://docs.flutter.dev/reference/supported-platforms) | Windows y Android. Alternativa viable; página consultada describe Flutter 3.50. |
| S40 | [.NET MAUI](https://learn.microsoft.com/en-us/dotnet/maui/supported-platforms) | Windows/Android soportados; C# y bindings adicionales. |
| S41 | [Tauri 2](https://v2.tauri.app/start/) | Windows/Android mediante WebView y Rust/plugins; compatibilidad del micro/audio requiere integración. |
| S42 | [Room KMP](https://developer.android.com/kotlin/multiplatform/room) | SQLite compartible; ejemplo actual usa Room3 alpha: no copiar versiones alpha por defecto. |
| S43 | [SQLite, usos](https://www.sqlite.org/whentouse.html) y [FTS5](https://www.sqlite.org/fts5.html) | Almacenamiento embebido y búsqueda textual. No sincronizar archivos de BD vivos entre equipos. |
| S44 | [ONNX Runtime Java](https://onnxruntime.ai/docs/get-started/with-java.html) | Bindings JVM/Android. Que un archivo sea ONNX no garantiza frontend, operadores y rendimiento compatibles. |
| S45 | [FSRS Kotlin](https://github.com/open-spaced-repetition/FSRS-Kotlin) | MIT, implementación FSRS6 JVM; comprobar commonMain/java.time antes de usarla como KMP universal. |
| S46 | [SM-2 original](https://www.super-memory.com/english/ol/sm2.htm) | Alternativa simple; no confundir algoritmo con licencia de código de terceros. |
| S47 | [Kim y Webb, metaanálisis](https://onlinelibrary.wiley.com/doi/10.1111/lang.12479) | Evidencia de espaciamiento en L2; resumen editorial consultado, sin trasladar resultados como ensayo de euskera. |
| S48 | [Karpicke y Roediger](https://pubmed.ncbi.nlm.nih.gov/18276894/) | Recuperación activa; experimento no demuestra un curso A1–B2 de euskera. |
| S49 | [LPI, BOE](https://www.boe.es/buscar/act.php?id=BOE-A-1996-8930) | Reproducción, transformación y copia privada condicionadas. Poseer PDF no acredita origen lícito ni permiso público. |
| S50 | [RGPD oficial](https://www.boe.es/doue/2016/119/L00001-00088.pdf) | Privacidad, minimización, derechos y seguridad. Distinguir uso doméstico de tratamiento por un servicio publicado. |
| S51 | [OpenAI, Plus](https://help.openai.com/en/articles/6950777-what-is-chatgpt-plus) | API facturada separadamente. No forma parte de arquitectura gratuita. |
| S52 | [Google Play, alta](https://support.google.com/googleplay/android-developer/answer/6112435?hl=en) | 25 USD una vez; no necesario para pruebas personales. |
| S53 | [Android Developer Console, distribución](https://support.google.com/android-developer-console/answer/16640817?hl=en) | Página distingue limitada gratuita (20 dispositivos) de completa con cuota; verificar vigencia/territorio antes de publicar. No prometer distribución pública ilimitada a 0 €. |
| S54 | [Syncthing Android oficial](https://github.com/syncthing/syncthing-android/blob/main/README.md) | Descontinuado; no adoptarlo como solución mantenida automática. |
| S55 | [HABE, ejemplo de licencia ND](https://www.ikasten.ikasbil.eus/mod/habecms/view.php/irakasbil/argitalpenak/oa_sustatzeko_urrats_berriak_habek) | Algunos libros OA son BY-NC-ND; no extrapolar esa licencia a AISA ni al catálogo completo. |

## Materiales anteriores recuperados

- [Prompt exacto con apartado 26](fuentes_previas/PROMPT_ORIGINAL.md), fichero original «Texto pegado(1).txt», 42.910 bytes de origen, recuperado íntegro: 975 líneas declaradas por lector.
- [Informe y plan anterior](fuentes_previas/PLAN_ANTERIOR_2026-11-30.md), «Informe_euskera_12_meses.md», 85.279 bytes de origen, 727 líneas declaradas, recuperado íntegro. Sus referencias S tienen su propio ámbito y no corresponden a esta tabla.
- El prompt anterior sin ampliación también fue localizado. Se usa la versión ampliada como especificación autorizada.

## Búsquedas negativas y accesos incompletos

Hiru no pudo abrirse con el lector web; no se inspeccionó su sesión autenticada. No se verificaron licencias de redistribución generales de Elhuyar, Xuxen, los dos libros ni los medios AISA. Apertium eu fue localizado, pero el repositorio canónico no se abrió; queda como alternativa pendiente, sin recomendar integración. No se halló y verificó un servicio gratuito de evaluación fonética eu de calidad docente listo para este producto. Esto no demuestra inexistencia universal. No se aceptaron condiciones gated ni se contactó con autores.

## Jerarquía de confianza

1. Archivo local/ejecución observada: identidad, bytes, GPU.
2. Documentación técnica y licencia consultadas: existencia/capacidad declarada.
3. Métrica de autores en corpus identificado: evidencia en ese dominio solamente.
4. Propuesta de arquitectura, memoria calculada y esfuerzo: estimación propia.
5. Rendimiento conversacional, pedagógico o móvil: hipótesis hasta fase 0.
