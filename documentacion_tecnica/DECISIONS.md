# Registro de decisiones
Fecha 02/12/2026. Aceptada = decisión de diseño del estudio; no significa implementación aprobada por el usuario.

| ID | Decisión / estado | Alternativas consideradas | Motivo y consecuencia | Reabrir cuando |
|---|---|---|---|---|
| D01 | Núcleo offline, aceptada | Nube obligatoria | Gratuidad y continuidad; IA opcional. | Cambie restricción económica. |
| D02 | Arquitectura C, aceptada | Todo móvil, PC solo, servicio central | PC tiene GPU; móvil puede estudiar sin ella. | P0 demuestre IA móvil equivalente. |
| D03 | Compose/Kotlin, provisional | Flutter, MAUI, Tauri, dos UI nativas | Afinidad de usuario y plataformas documentadas; faltan spike y empaquetado. | Fallo de audio, soporte o mantenibilidad. |
| D04 | SQLite y adaptadores, aceptada; wrapper pendiente | Room alpha, SQLDelight no verificado, servidor SQL | Persistencia local simple; no introducir alpha ni elección sin compilación. | Spike de persistencia. |
| D05 | Latxa8 candidato, no aprobado | Salamandra7/2, LLM general, 70B | Evidencia eu; comparar castellano y coste de licencia. | Banco G2 o distribución. |
| D06 | No integrar SFE C1 | Usarlo de corrector A1–B2 | Nivel y condiciones de investigación incompatibles con promesa. | Permisos nuevos y validación nivel objetivo. |
| D07 | ASR small como primer ensayo | large, Conformer, wav2vec2 | Menor carga; cifras de WER no comparables entre corpus. | G1/G5 elijan mejor combinación. |
| D08 | TTS eu específico a validar | Voz genérica, Piper sin auditoría, MMS | Referencias y licencias por capa; no garantía pedagógica por ficha. | G4 y portabilidad frontend. |
| D09 | Práctica de pronunciación en MVP; diagnóstico experimental | Score por transcripción/DTW | Evitar feedback fonético falso. | G6 supere calibración. |
| D10 | Cascada por turnos | Voz-a-voz de calidad no verificada | Permite medir y sustituir módulos; menor complejidad inicial. | Evidencia eu de alternativa y recursos. |
| D11 | FTS/metadatos primero | RAG solo vectorial | Trazabilidad de conceptos y menor coste; embeddings no demostrados eu. | G3 muestre mejora. |
| D12 | FSRS y reglas, aceptada | LLM decide cada repaso, SM-2 | Memoria reproducible y sin inferencia; FSRS no mide nivel. | Datos indiquen necesidad de ajuste. |
| D13 | Eventos de progreso | Sincronizar archivo SQLite vivo | Idempotencia y conflictos controlables; más implementación. | Requisitos de sync cambien. |
| D14 | Contenido propio y enlaces | Empaquetar PDFs/web públicas | Derechos no establecidos; preservar publicación futura. | Licencia/permiso explícito verificado. |
| D15 | B1 central, B2 condicionado | Prometer B2 en año | Objetivo funcional y evaluación real. | Nuevas muestras y carga sostenible. |
| D16 | No cuenta cloud ni telemetría | Analítica SaaS/freemium | Minimización y coste sostenible. | Usuario cambie requisitos y se analicen consecuencias. |
| D17 | Publicación sin backend central | GPU del autor sirve a todos | Evitar costes proporcionales al número de usuarios. | Exista financiación explícita. |
| D18 | Documentar versiones sin lockfile falso | Copiar latest y matrices no probadas | Compatibilidad documental no es compilación verificada. | Fase 0 fija artefactos y pruebas. |

Fuentes y fundamentos completos: [informe](../INFORME_VIABILIDAD.md) y [SOURCES](../SOURCES.md).

