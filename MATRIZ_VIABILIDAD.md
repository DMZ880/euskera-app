# Matriz completa de viabilidad

Fecha: 02/12/2026. Volver al [informe](INFORME_VIABILIDAD.md). Fuentes en [SOURCES](SOURCES.md). Evaluación de factibilidad, no resultado de una implementación. Se separan variantes para no esconder la incertidumbre tras un nombre amplio.

## Clasificación y economía

- **V**: Viable y suficientemente demostrada.
- **L**: Viable con limitaciones.
- **E**: Requiere validación experimental.
- **P**: Poco viable en condiciones actuales.
- **N**: No viable con los requisitos establecidos.

**Economía de todas las filas:** 0 € de API/servicio contratado en el diseño local; se excluyen energía, conexión, trabajo y posibles tasas de distribución. «Cond.» significa que calidad y revisión gratuita no están garantizadas; no propone servicios de pago.

**Hardware:** Ambos = estudio convencional en PC y móvil, sin modelos pesados. PC IA = GPU observada 8 GB más RAM aún no comprobada; presupuestos en AI_AND_VOICE. Móvil IA = variante de RAM y rendimiento del Moto pendientes. **Dificultad:** baja para registro/UI simple; media para contenido curado/adaptación; alta para IA/sync; investigación para CAPT.

## Valoración funcional

| ID | Funcionalidad | Viabilidad técnica | Viabilidad económica | Calidad esperada / eu | Disponibilidad de recursos | Evidencias |
|---|---|---|---|---|---|---|
| F01 | Instalación Windows | V | Sí | Alta con contenido revisado; eu compatible por datos | Componentes disponibles | S37 |
| F02 | Instalación Android | V | Sí | Alta con contenido revisado; eu compatible por datos | Componentes disponibles | S37 |
| F03 | Niveles, unidades y lecciones | V | Sí | Alta con contenido revisado; eu compatible por datos | Componentes disponibles | S01 |
| F04 | Explicaciones, ejemplos y gramática | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S01 |
| F05 | Traducción castellano a euskera | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S01,S02 |
| F06 | Traducción euskera a castellano | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S01,S02 |
| F07 | Construcción de frases | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S01 |
| F08 | Ordenación de palabras | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S01 |
| F09 | Completar espacios | V | Sí | Alta con contenido revisado; eu compatible por datos | Componentes disponibles | S02 |
| F10 | Conjugación verbal | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S01,S27 |
| F11 | Declinaciones | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S01,S27 |
| F12 | Dictados | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S02,S31 |
| F13 | Comprensión auditiva | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S02,S31 |
| F14 | Identificar errores gramaticales | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S01 |
| F15 | Corregir frases cerradas | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S01 |
| F16 | Redacción y respuesta abierta | E | Cond. | Calidad eu por medir | Candidatos disponibles; datos de validación pendientes | S07,S24,S25 |
| F17 | Lectura en voz alta | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S02,S04 |
| F18 | Repetición de palabras y expresiones | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S04,S31 |
| F19 | Conversación contextualizada | E | Cond. | Calidad eu por medir | Candidatos disponibles; datos de validación pendientes | S08,S12–S18 |
| F20 | Conversación libre por voz | E | Cond. | Calidad eu por medir | Candidatos disponibles; datos de validación pendientes | S07–S18 |
| F21 | Contexto y nivel de conversación | E | Cond. | Calidad eu por medir | Candidatos disponibles; datos de validación pendientes | S07,S08 |
| F22 | Corrección inmediata o diferida | E | Cond. | Calidad eu por medir | Candidatos disponibles; datos de validación pendientes | S07,S24 |
| F23 | Streaming y silencios | E | Cond. | Calidad eu por medir | Candidatos disponibles; datos de validación pendientes | S34–S36 |
| F24 | Interrupción natural y eco | E | Cond. | Calidad eu por medir | Candidatos disponibles; datos de validación pendientes | S34–S36 |
| F25 | Paridad con ChatGPT Voice | N | Cond. | Promesa no aceptable | Sin solución validada para esta promesa | S07,S12 |
| F26 | Tutor gramatical con citas | E | Cond. | Calidad eu por medir | Candidatos disponibles; datos de validación pendientes | S07–S11,S43 |
| F27 | Explicación inicial en castellano | E | Cond. | Calidad eu por medir | Candidatos disponibles; datos de validación pendientes | S08,S10 |
| F28 | Generación de ejercicios personalizados | E | Cond. | Calidad eu por medir | Candidatos disponibles; datos de validación pendientes | S07,S24 |
| F29 | Plan adaptativo y prerrequisitos | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S01 |
| F30 | Repaso espaciado | V | Sí | Alta con contenido revisado; eu compatible por datos | Componentes disponibles | S45–S48 |
| F31 | Registro de errores recurrentes | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S01 |
| F32 | Diccionario de vocabulario propio | V | Sí | Alta con contenido revisado; eu compatible por datos | Componentes disponibles | S43 |
| F33 | Diccionario completo externo | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S30 |
| F34 | Lemas y formas flexionadas | E | Cond. | Calidad eu por medir | Candidatos disponibles; datos de validación pendientes | S27–S29 |
| F35 | Sinónimos, expresiones y definiciones | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S30 |
| F36 | Seleccionar palabra y añadir repaso | V | Sí | Alta con contenido revisado; eu compatible por datos | Componentes disponibles | S43,S45 |
| F37 | Lecturas graduadas e historias | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S01,S03 |
| F38 | Noticias adaptadas | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S49 |
| F39 | Exámenes internos A1 A2 B1 B2 | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S01,S03 |
| F40 | Nivel integral automático fiable | E | Cond. | Calidad eu por medir | Candidatos disponibles; datos de validación pendientes | S01,S24,S25 |
| F41 | Estadísticas y tiempo de estudio | V | Sí | Alta con contenido revisado; eu compatible por datos | Componentes disponibles | S43 |
| F42 | Pronunciación con audio humano | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S04,S31 |
| F43 | Diagnóstico de fonemas s z x ts tz tx r rr | E | Cond. | Calidad eu por medir | Candidatos disponibles; datos de validación pendientes | S04,S05,S22,S23 |
| F44 | Sílabas, ritmo, fluidez y entonación | E | Cond. | Calidad eu por medir | Candidatos disponibles; datos de validación pendientes | S22,S23 |
| F45 | Articulación precisa desde audio | P | Cond. | Insuficiente evidencia para calidad exigida | Sin solución validada para esta promesa | S22 |
| F46 | Evolución y repaso de pronunciación | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S04,S45 |
| F47 | TTS dinámico educativo | E | Cond. | Calidad eu por medir | Candidatos disponibles; datos de validación pendientes | S16–S21 |
| F48 | ASR para estudiantes | E | Cond. | Calidad eu por medir | Candidatos disponibles; datos de validación pendientes | S12–S15 |
| F49 | Funcionar offline sin IA | V | Sí | Alta con contenido revisado; eu compatible por datos | Componentes disponibles | S43 |
| F50 | IA offline completa en Moto | P | Cond. | Insuficiente evidencia para calidad exigida | Sin solución validada para esta promesa | S11,S35,S44 |
| F51 | PC como servidor móvil | E | Cond. | Calidad eu por medir | Candidatos disponibles; datos de validación pendientes | S33–S36 |
| F52 | Sincronización sin servicio contratado | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S43,S54 |
| F53 | Importar PDF y medios personales | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S49 |
| F54 | Redistribuir libros y AISA sin permiso | N | Cond. | Promesa no aceptable | Sin solución validada para esta promesa | S49,S55 |
| F55 | Publicar app con recursos propios | L | Cond. | Útil con límites y revisión eu | Autoría/permisos pendientes | S09,S49,S52,S53 |
| F56 | Gamificación opcional | V | Sí | Alta con contenido revisado; eu compatible por datos | Componentes disponibles | S01 |
| F57 | Sincronización remota siempre disponible a 0 € | P | Cond. | Insuficiente evidencia para calidad exigida | Sin solución validada para esta promesa | S43,S54 |
| F58 | Accesibilidad y UI adaptada | V | Sí | Alta con contenido revisado; eu compatible por datos | Componentes disponibles | S37 |

## Implementación, dependencias y riesgos

| ID | Tecnología recomendada o alternativa honesta | Dificultad | Dependencias | Hardware | Coste recurrente contratado | Riesgos | Prioridad | Fase |
|---|---|---|---|---|---|---|---|---|
| F01 | Compose Desktop | Baja/media | Esquema de datos y autoría revisada | PC | 0 € | Empaquetado y permisos | P1 | MVP |
| F02 | Compose Android | Baja/media | Esquema de datos y autoría revisada | Móvil | 0 € | Audio y ciclo de vida | P1 | MVP |
| F03 | Motor de contenido revisado | Baja/media | Esquema de datos y autoría revisada | Ambos | 0 € | Autoría insuficiente | P1 | MVP |
| F04 | Contenido propio revisado | Media | Esquema de datos y autoría revisada | Ambos | 0 € | Revisión lingüística | P1 | MVP |
| F05 | Variantes revisadas + rúbrica | Media | Esquema de datos y autoría revisada | Ambos | 0 € | Respuestas válidas no previstas | P1 | MVP |
| F06 | Variantes revisadas + rúbrica | Media | Esquema de datos y autoría revisada | Ambos | 0 € | Equivalencias semánticas | P1 | MVP |
| F07 | Patrones y conjuntos válidos | Media | Esquema de datos y autoría revisada | Ambos | 0 € | Orden flexible | P1 | MVP |
| F08 | Órdenes aceptados explícitos | Media | Esquema de datos y autoría revisada | Ambos | 0 € | No imponer único orden universal | P1 | MVP |
| F09 | Plantillas revisadas | Baja/media | Esquema de datos y autoría revisada | Ambos | 0 € | Errores de soluciones | P1 | MVP |
| F10 | Tablas revisadas | Media | Esquema de datos y autoría revisada | Ambos | 0 € | Combinatoria y alomorfía | P1 | MVP |
| F11 | Tablas y contextos revisados | Media | Esquema de datos y autoría revisada | Ambos | 0 € | Flexión sin contexto | P1 | MVP |
| F12 | Audio humano y variantes | Media | Núcleo + contenido/permisos | Ambos | 0 € | Derechos y puntuación | P2 | Contenido |
| F13 | Preguntas sobre audio humano | Media | Esquema de datos y autoría revisada | Ambos | 0 € | Audio no graduado | P1 | MVP |
| F14 | Ejemplos curados | Media | Núcleo + contenido/permisos | Ambos | 0 € | Aceptar construcciones legítimas | P2 | Contenido |
| F15 | Soluciones curadas | Media | Núcleo + contenido/permisos | Ambos | 0 € | Múltiples correcciones | P2 | Contenido |
| F16 | Rúbrica + revisión + tutor candidato | Alta | Fase 0 + banco eu y licencia de artefacto | PC IA | 0 € | Falsas correcciones A1–B2 | P2 | Tutor |
| F17 | Grabación + referencia | Media | Esquema de datos y autoría revisada | Ambos | 0 € | No implica diagnóstico | P1 | MVP |
| F18 | Reproductor y grabadora | Media | Esquema de datos y autoría revisada | Ambos | 0 € | Referencia no revisada | P1 | MVP |
| F19 | ASR eu + LLM + TTS | Alta | Fase 0 + banco eu y licencia de artefacto | PC IA | 0 € | Calidad y turnos | P2 | Voz |
| F20 | Cascada modular | Alta | Fase 0 + banco eu y licencia de artefacto | PC IA | 0 € | Latencia y errores acumulados | P2 | Voz |
| F21 | Historial acotado + instrucciones | Alta | Fase 0 + banco eu y licencia de artefacto | PC IA | 0 € | Desviación de nivel | P2 | Voz |
| F22 | Política de feedback configurable | Alta | Fase 0 + banco eu y licencia de artefacto | PC IA | 0 € | Interrupción y feedback falso | P2 | Voz |
| F23 | VAD + buffers + segmentación | Alta | Fase 0 + banco eu y licencia de artefacto | PC IA | 0 € | VAD no detecta intención | P2 | Voz |
| F24 | Cancelación + control de sesión | Alta | Fase 0 + banco eu y licencia de artefacto | PC IA | 0 € | Eco y cola obsoleta | P3 | Avanzado |
| F25 | Sin tecnología validada equivalente | Alta | Fase 0 + banco eu y licencia de artefacto | PC IA | 0 € | Promesa sin evidencia | P3 | Fuera de compromiso |
| F26 | RAG autorizado + Latxa/Salamandra | Alta | Fase 0 + banco eu y licencia de artefacto | PC IA | 0 € | Citas sin respaldo | P2 | Tutor |
| F27 | Salamandra/Latxa comparados | Alta | Fase 0 + banco eu y licencia de artefacto | PC IA | 0 € | Eu bueno no prueba español docente | P2 | Tutor |
| F28 | Plantillas primero; generación revisada | Alta | Fase 0 + banco eu y licencia de artefacto | PC IA | 0 € | Ejercicios imposibles | P2 | Tutor |
| F29 | Reglas de dominio por destreza | Media | Esquema de datos y autoría revisada | Ambos | 0 € | Modelo de dominio mal calibrado | P1 | MVP |
| F30 | FSRS6 con parámetros generales | Baja/media | Esquema de datos y autoría revisada | Ambos | 0 € | Confundir recuerdo con nivel | P1 | MVP |
| F31 | Taxonomía y evidencia confirmada | Media | Esquema de datos y autoría revisada | Ambos | 0 € | Registrar ASR como error alumno | P1 | MVP |
| F32 | SQLite + ejemplos revisados | Baja/media | Esquema de datos y autoría revisada | Ambos | 0 € | Cobertura reducida | P1 | MVP |
| F33 | Enlace Elhuyar; base solo con permiso | Media | Núcleo + contenido/permisos | Ambos | 0 € | Redistribución no verificada | P2 | Contenido |
| F34 | IXA + tablas revisadas | Alta | Fase 0 + banco eu y licencia de artefacto | PC IA | 0 € | Licencia del modelo y ambigüedad | P2 | Tutor |
| F35 | Entradas propias revisadas | Media | Núcleo + contenido/permisos | Ambos | 0 € | Escasez de entradas autorizadas | P2 | Contenido |
| F36 | Selección + tarjeta con contexto | Baja/media | Esquema de datos y autoría revisada | Ambos | 0 € | Tarjeta sin significado contextual | P1 | MVP |
| F37 | Textos propios revisados por nivel | Media | Núcleo + contenido/permisos | Ambos | 0 € | Generación no graduada | P2 | Contenido |
| F38 | Texto original con fuentes y permiso | Media | Núcleo + contenido/permisos | Ambos | 0 € | Derechos y dificultad | P3 | Contenido |
| F39 | Banco reservado + rúbricas | Media | Núcleo + contenido/permisos | Ambos | 0 € | No equivalen a acreditación | P2 | Evaluación |
| F40 | Validación por destreza y evaluadores | Alta | Fase 0 + banco eu y licencia de artefacto | PC IA | 0 € | Sesgo y falta de calibración | P3 | Evaluación |
| F41 | Eventos y agregados locales | Baja/media | Esquema de datos y autoría revisada | Ambos | 0 € | Tiempo inactivo inflado | P1 | MVP |
| F42 | Escuchar, grabar y comparar | Media | Esquema de datos y autoría revisada | Ambos | 0 € | Derechos y variedad | P1 | MVP |
| F43 | CAPT/GOP calibrado en eu | Investigación | Fase 0 + datos L2 anotados y permisos | PC IA | 0 € | Datos L2 y falsos rechazos | P3 | CAPT |
| F44 | Alineamiento + medidas calibradas | Investigación | Fase 0 + datos L2 anotados y permisos | PC IA | 0 € | No equivalencia con calidad lingüística | P3 | CAPT |
| F45 | Feedback orientativo revisado | Investigación | Fase 0 + datos L2 anotados y permisos | PC IA | 0 € | Inferencia acústica insuficiente | P3 | CAPT |
| F46 | Autoevaluación; score solo validado | Media | Núcleo + contenido/permisos | Ambos | 0 € | Tendencia de métrica inválida | P2 | Contenido |
| F47 | Maider/Antton | Alta | Fase 0 + banco eu y licencia de artefacto | PC IA | 0 € | Contrastes y frontend | P2 | Voz |
| F48 | small-eu / large-v3-eu / Conformer | Alta | Fase 0 + banco eu y licencia de artefacto | PC IA | 0 € | Acento L2 no cubierto | P2 | Voz |
| F49 | Paquetes locales y SQLite | Baja/media | Esquema de datos y autoría revisada | Ambos | 0 € | Contenido no descargado | P1 | MVP |
| F50 | 2B cuantizado + ASR/TTS pequeños | Alta | Fase 0 + banco eu y licencia de artefacto | Móvil IA | 0 € | Calor, RAM, calidad sin medir | P3 | Avanzado |
| F51 | Servicio personal con TLS | Alta | Fase 0 + banco eu y licencia de artefacto | PC IA | 0 € | PC apagado y conexión | P2 | Android/sync |
| F52 | Eventos LAN / exportación | Alta | Núcleo + contenido/permisos | Ambos | 0 € | Conflictos y borrado | P2 | Android/sync |
| F53 | Catálogo; OCR solo con revisión | Media | Núcleo + contenido/permisos | Ambos | 0 € | Origen y permiso | P2 | Contenido |
| F54 | Enlaces o nuevo contenido | Media | Núcleo + contenido/permisos | Ambos | 0 € | Derechos no acreditados | P3 | Publicación |
| F55 | Paquetes autorizados y backend usuario | Media | Núcleo + contenido/permisos | Ambos | 0 € | Distribución y soporte | P3 | Publicación |
| F56 | Logros subordinados a tareas | Baja/media | Núcleo + contenido/permisos | Ambos | 0 € | Métrica superficial | P3 | Avanzado |
| F57 | Exportación o red configurada usuario | Alta | Fase 0 + banco eu y licencia de artefacto | PC IA | 0 € | CGNAT, PC apagado e infraestructura | P3 | Avanzado |
| F58 | Compose + pruebas lector/teclado | Baja/media | Esquema de datos y autoría revisada | Ambos | 0 € | Regresiones por plataforma | P1 | MVP |

Las etiquetas no son permisos para implementar inmediatamente: [HANDOFF_CODEX](documentacion_tecnica/HANDOFF_CODEX.md) ordena validar antes de construir. Las F43–F45 no se desbloquean por transcribir bien, y F39 no autoriza afirmar F40. Las fuentes respaldan componentes/currículo; la clasificación y prioridad son juicio de este estudio.


## Seguimiento B17 — 05/12/2026

F29: implementación técnica de recomendaciones offline con razones/alternativas, prerrequisitos revisados y umbral provisional; validación pedagógica pendiente. F39: no asigna nivel sin evaluación nueva admisible; banco reservado B18 no implementado. F41: evidencia por destreza y fecha, sin inventar tiempo activo ni cerrar todas las estadísticas. [Contrato](documentacion_tecnica/B17_PLAN_ADAPTATIVO.md) y [evidencia por plataforma](prototipo_b07n/evidencias/b17/RESULTADOS.md). Se mantienen las condiciones editoriales y de eficacia de las filas originales.

## Actualización B18 — 05/12/2026

F39/R06/R15: capacidad técnica de evaluación reservada con cobertura explícita por destreza. Sin banco A1 real admitido/revisado, F39 de producto y B18 pedagógico siguen bloqueados. F40 (nivel integral fiable) no se implementa ni se acredita por aciertos internos. F29/F41 conservan reglas B17; sin panel B19. [Contrato y evidencia](documentacion_tecnica/B18_EVALUACIONES_RESERVADAS.md).

## Actualización B19 — 05/12/2026

F41/R06/R10: panel local implementado con tiempo de interacción verificable, recuerdo diferido autorreportado, predicción FSRS y evidencia B17 separados, cobertura por destreza con muestras y refuerzo explicable. Historial sin medición no recibe minutos inventados; corrección retirada deja de contar. No representa todo A1 ni concede nivel/certificado. Resumen B18 sin banco real autorizado/revisado, sin bloquear estudio. Validación técnica por plataforma, aceptación de eficacia y límites B16 en [contrato B19](documentacion_tecnica/B19_PANEL_PROGRESO.md) y [resultados reales](prototipo_b07n/evidencias/b19/RESULTADOS.md). No cierre global F41/G7/G8 ni B13/R04; 57 físicos B13 NOT_RUN.
