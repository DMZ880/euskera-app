# Tecnologías y alternativas
Selección inicial del 02/12/2026, actualizada tras B07.N/B08.N el 03/12/2026. **Existe stack compilado con lockfiles y evidencia mergeada.** B08.N decide continuar con alcance reducido; no actualizar versiones ni repetir el spike. [Versiones verificadas B07.N](../prototipo_b07n/DECISIONES.md#tecnología-y-adaptaciones-verificadas), [decisión y límites B08.N](DECISION_B08_N.md). [Fuentes iniciales S08–S46](../SOURCES.md).

Núcleo medido: Kotlin/Compose Compiler 2.5.0, Compose Multiplatform 1.13.0, Material3 1.9.0, Gradle 9.6.0, AGP 9.4.1 y AndroidX sqlite-bundled 2.7.1 (motor Windows 3.50.1). Java 21.0.8 para build y JDK/runtime 25.0.1 para paquete Windows, sin exigir instalación global nueva. Fuentes compartidas JVM/Android, sin afirmar commonMain/Native. Android minSdk23/target36 compila, pero el FAIL NewApi de respaldo restringe aceptación de exportación API23–25; paridad/audio físico no extrapolados desde compilación o emulador. Las demás familias/candidatos de la tabla conservan su condición experimental.

| Componente | Candidato recomendado | Licencia declarada | Alternativa / justificación |
|---|---|---|---|
| Lenguaje/UI | Kotlin + Compose Multiplatform | Apache-2.0 | Flutter BSD-3-Clause si spike audio/empaquetado falla; aprovechar Kotlin del usuario. |
| Persistencia | SQLite y adaptadores multiplataforma | Dominio público del motor; wrapper aparte | Room estable si se valida JVM/Android, o interfaces con adaptadores explícitos. |
| Servicio personal | Kotlin/Ktor o servicio mínimo con runtime externo | Ktor Apache-2.0; confirmar dependencias al fijar | Evitar incorporar Python completo al cliente final sin necesidad. Python aislado aceptable en laboratorio autorizado. |
| LLM runtime | llama.cpp | MIT | Ollama como herramienta personal opcional, sin acoplar producto a su API. |
| LLM | Latxa 3.1 8B Instruct | Acuerdo Llama–Latxa | Salamandra 7B Apache-2.0; comparar eu y explicación española. |
| Bajo consumo | Salamandra 2B Instruct | Apache-2.0 | No adoptarlo en Moto antes de probar calidad/batería. |
| ASR | small-eu Xezpeleta | Apache-2.0 | HiTZ large-v3-eu, Conformer y wav2vec2 bilingüe como comparadores. |
| ASR runtime | faster-whisper / CTranslate2 | MIT, revisar transitivas | whisper.cpp MIT para portabilidad; conversión fine-tuning pendiente. |
| TTS | Maider/Antton HiTZ + aHoTTS | Apache-2.0 y CC-BY-4.0 según capa | Piper Maider de terceros, motor GPL; MMS NC solo comparador. |
| ONNX | ONNX Runtime JVM/Android | MIT | Compatibilidad del frontend/modelo por probar. |
| VAD | Silero ONNX | MIT | Pulsar para hablar como control determinista y fallback. |
| Repaso | FSRS6, FSRS-Kotlin | MIT | SM-2 simple. Auditar vectores de referencia, calendario y uso java.time. |
| Búsqueda | SQLite FTS5 + metadatos/lemmas | Motor dominio público | BGE-M3 MIT solo si mejora recuperación eu medida. |
| Morfología | IXA POS/lemma, tablas propias | Código Apache-2.0; artefactos separados | Eustagger/Xuxen requieren permiso y disponibilidad verificables. |

Ktor se propone por afinidad Kotlin; no se ha congelado su versión ni probado como servicio empaquetado. No se depende de una característica exclusiva de su versión actual.

## Versiones documentadas y congelación
S37 describe Compose 1.13.0; S38 enumera Kotlin 2.5.0 y rangos de Gradle/AGP. Eran información documental en el estudio inicial; la combinación realmente compilada posteriormente es la de B07.N citada arriba. Lo siguiente conserva el criterio de congelación para cambios futuros. El empaquetado desktop necesita JDK17+ según documentación. Para fase 0 elegir una combinación estable de la intersección oficial y registrar números exactos, fecha y hashes. Verificar además soporte de herramientas Android y compatibilidad de plugins; no escoger extremos de rangos automáticamente.

S42 muestra Room3 alpha: **no adoptarla como base estable**. Es preferible una rama estable validada o un adaptador SQLite sencillo. FSRS se fija por versión del algoritmo, no por una etiqueta latest.

Para modelos fijar repo + commit SHA + archivo + hash + tokenizer/chat template + cuantización + parámetros. No se ha fijado un SHA ejecutable de pesos en esta investigación. Para llama.cpp/whisper.cpp fijar commit y opciones de compilación. Para CTranslate2 registrar CUDA/cuDNN y driver realmente utilizados. No copiar versiones de entrenamiento de una model card como matriz de inferencia moderna.

## Comparación de plataformas
Compose y Flutter comparten UI y necesitan adaptadores para audio. Android Kotlin nativo ofrece control de permisos y AudioRecord; Windows puede usar Java Sound o backend específico que debe validarse. MAUI añade C#; Tauri añade WebView/Rust/plugins. Ninguno aporta corrección de eu por sí solo.

## Prohibiciones de selección
No usar SFE C1 gated como corrector general; no suponer que MMS NC permite cualquier publicación; no adoptar el motor Piper bajo una licencia antigua; no sustituir revisión de contenido por «el modelo soporta 100 idiomas». La versión distribuida de cada dependencia determina sus obligaciones, no esta tabla preliminar.

