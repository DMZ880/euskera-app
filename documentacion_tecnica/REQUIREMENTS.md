# Requisitos y trazabilidad
Ver [matriz](../MATRIZ_VIABILIDAD.md) para F01–F58; esos IDs son requisitos funcionales estables. Prioridad P1 = núcleo; P2 = extensión tras gate; P3 = opcional/investigación. No hay requisito «obligatorio» que obligue a fingir una capacidad sin evidencia.

## Obligatorios del núcleo
- R01: Windows y Android instalables; contenido y progreso local, sin cuenta obligatoria. F01–F03/F49.
- R02: unidades con objetivo comunicativo, prerrequisitos, explicación, ejemplo, práctica, producción y evaluación. F03–F15.
- R03: admitir variantes correctas de traducción, flexión y orden; las dudosas quedan pendientes. F05–F11.
- R04: reproductor con pausa/repetición/velocidad, grabación voluntaria, comparación y borrado. F12–F18/F42.
- R05: vocabulario contextual, selección→consulta→repaso, historial de revisiones y errores confirmados. F29–F32/F36.
- R06: plan modificable por dominio y destreza; evaluación nueva antes de recomendar nivel. F29/F39/F41.
- R07: exportar/importar copia versionada, sin pérdida ni duplicados. F52.
- R08: metadatos de licencia/revisión por recurso; distinguir texto/audio humano y sintético. F53–F55.
- R09: explicar qué está disponible offline y qué depende del PC, sin bloquear estudio por fallo IA.
- R10: no emitir acreditación; autoevaluación y métricas con cobertura visible.

## Objetivos obligatorios del producto ampliado, condicionados a prueba
- R11: tutor con fuentes, explicaciones iniciales en español y ejemplos eu; abstenerse sin base. F26–F28.
- R12: conversación libre por voz, mantener contexto, vocabulario ajustado y modos de corrección. F19–F24.
- R13: corrección escrita de ortografía, concordancia, casos, verbos, orden y naturalidad; separar regla normativa de preferencia. F16/F34.
- R14: sincronizar progreso PC/móvil sin servidor contratado; resolver duplicados, conflictos y borrado. F51–F52.
- R15: itinerario A1–B2 por destreza con contenido revisado suficiente; no confundir motor con curso terminado. F37–F40.

## Experimentales
R16: diagnóstico por fonema, sílaba, ritmo/entonación, articulación y registro de evolución calibrado. F43–F46.
R17: streaming con interrupción natural y eco. F23–F24.
R18: modelos autónomos en Moto sin PC. F50.
R19: estimación automática integral de nivel. F40.
R20: noticias adaptadas y generación de ejercicios sin revisión previa no se publicarán hasta evaluación.

## Opcionales
Gamificación, sinonimia amplia, sincronización remota fuera de LAN, variantes dialectales adicionales, nuevos sistemas operativos y distribución pública. La práctica básica de pronunciación sigue siendo P1 aunque el diagnóstico sea experimental.

## No funcionales
| ID | Requisito | Criterio |
|---|---|---|
| NF01 | Economía | Ningún flujo esencial exige API o servicio contratado; auditoría de dependencias y prueba offline. |
| NF02 | Integridad | Migración reversible con copia, transacciones y validación de paquetes; cero pérdida en batería de importaciones. |
| NF03 | Privacidad | Sin telemetría por defecto; audio no persistido salvo elección; borrado verificable. |
| NF04 | Rendimiento UI | Meta propuesta: interacciones de estudio p95 ≤200 ms con paquete local representativo; medir por dispositivo. |
| NF05 | Accesibilidad | Teclado, foco, tamaño de texto, lector de pantalla y feedback no dependiente del color. |
| NF06 | Trazabilidad | Resultado IA registra modelo/revisión/prompt/recurso; no almacena secretos. |
| NF07 | Voz | Metas y banco eu en TESTING; no fijar calidad a partir de otros idiomas. |
| NF08 | Mantenibilidad | Dominio sin inferencia; adaptadores sustituibles; contratos/migraciones versionados. |
| NF09 | Actualización | Cambiar modelo o contenido no invalida progreso sin migración explícita. |
| NF10 | Instalación | Sin privilegios admin innecesarios; permisos micro en contexto y backend personal optativo. |

## Política de aceptación
Un ejercicio cerrado se evalúa con soluciones revisadas; uno abierto puede devolver accepted/rejected/needs_review. El tiempo de respuesta no penaliza por sí solo: puede reflejar accesibilidad, interrupción o micrófono. R16/R19 no son bloqueos para liberar el MVP honesto. Ver [TESTING](TESTING.md) y [DECISIONS](DECISIONS.md).

