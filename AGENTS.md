# Instrucciones para agentes (Codex y Claude)

## Alcance vigente · 11/12/2026 (prevalece sobre todo lo que sigue)

La guía de desarrollo es [VISION_PRODUCTO.md](VISION_PRODUCTO.md). Solo Windows; sin sincronización PC–móvil, Android, reconocimiento de voz, exámenes ni B2. Las secciones siguientes son historia, salvo las reglas de procedencia, licencias, privacidad y fuentes. Materiales de terceros: solo en `materiales_locales/` (no versionada).

## Ajuste de alcance del usuario · 10/12/2026 (prevalece sobre el apartado siguiente)

Aplicación personal **solo para Windows**. Android, la compatibilidad con móvil, la sincronización PC–móvil y su canal seguro quedan fuera del proyecto: el código existente se conserva en el repositorio pero no se desarrolla ni se mantiene. La IA se implementa en versión mínima para ayudar al usuario (tutor local y, según la opción que elija el usuario, voz); conversación hablada, corrector por categorías, B1/B2, CAPT y publicación quedan aplazados hasta que el MVP personal demuestre que funciona. Objetivo: un MVP personal usable lo antes posible (estimación en el documento de análisis del 10/12).

## Alcance vigente por petición expresa del usuario · 10/12/2026

Esta decisión prevalece sobre la reducción del 08/12/2026 (que se conserva abajo solo como historia) y sobre las reservas de reutilización anteriores. El objetivo es la aplicación original completa: Windows y Android, lecciones y correcciones fiables, progreso, vocabulario/FSRS, copias, tutor real con fuentes, STT/ASR de euskera, modelo conversacional, TTS, conversación libre por voz por turnos y sincronización PC–móvil segura. Prioridad: cerrar pronto un recorrido real de voz de extremo a extremo desde la UI normal. B1 es la meta de aprendizaje; B2, CAPT, streaming/dúplex, IA autónoma en el móvil y publicación se presupuestan aparte, sin prometerlos ni descartarlos.

Se mantienen: núcleo offline, sin API de pago/nube/suscripción obligatoria en el funcionamiento (el PC puede ser servidor personal), privacidad y datos del alumno, originales PDF/audio intactos, licencias por artefacto y NO-GO B30 de diagnóstico fonético. Simuladores, contratos, fichas o compilaciones no cierran una prestación que necesita un componente real (B21 simulado, B22 fichas, B23 turnos escritos, B26 sin LAN).

El usuario autoriza corregir, reorganizar, eliminar/recrear ramas locales y remotas, sustituir módulos o rehacer el proyecto si el análisis lo justifica, sin pedir permiso por cada paso, siempre que antes exista una copia recuperable comprobada. No autoriza borrar el repositorio o la cuenta, hacerlo público, costes nuevos ni perder los únicos datos del alumno. Los checks pueden reescribirse pero no rebajar sus garantías (ver traspaso_claude_2026-12-10/03_CHECKS_Y_VALIDACION.txt).

Referencias de traspaso: traspaso_claude_2026-12-10/ (01 proyecto, 02 GitHub y autorizaciones, 03 checks). Respaldo previo a cambios: C:\Users\USUARIO\Documents\Euskera\_RESPALDO_2026-12-10 (LEEME.txt).

## Histórico · alcance del 08/12/2026 (sustituido el 10/12/2026)

Esta decisión posterior prevalece sobre las prioridades y obligaciones históricas de este archivo y de los informes anteriores. Aplicación personal de estudio: A1 y después A2. B1/B2 y publicación quedan fuera de esta versión. Conservar contenido, ejercicios/correcciones contrastadas, progreso local, vocabulario, repaso y copias; reutilizar Windows/Android sin abrir una matriz de aceptación multidispositivo.

Tutor IA, conversación mediante IA, ASR/TTS y sincronización PC–móvil están eliminados del alcance, no pendientes de cierre. No desarrollar ni crear contratos, simuladores, infraestructura, pruebas o documentación para ellos. No bloquear el curso por sus gates, equipo Moto, modelos o aceptación en muchos dispositivos. El audio humano educativo sigue siendo distinto de ASR/TTS; comprobar procedencia y permiso antes de incorporarlo.

Siguiente trabajo educativo: Lugares y servicios, mediante el motor y admisión personal existentes; respuestas contrastadas, variantes, vocabulario y tarea con datos nuevos. No declarar un nivel por completar unidades o tarjetas. La corrección libre conserva modelo y autoevaluación sin dictamen automático inventado. No generar/publicar un curso completo sin contraste por actividad. Véase [decisión y estimación](documentacion_tecnica/DECISIONS.md#cambio-de-rumbo-personal-a1--a2--08122026).

Trabajar por bloques que dejen material estudiable; registrar tiempo real, resultado y siguiente bloque. No repetir auditorías generales. Antes de borrar o reemplazar archivos, ramas, datos, paquetes o historial: copia recuperable, comparación concreta y aprobación expresa del usuario. Mantener el trabajo previo del árbol.
Ámbito: todo el repositorio de Euskera. Estas reglas aplican al desarrollo de la aplicación y complementan las instrucciones superiores que puedan aplicarse al proyecto.

## Contexto y objetivo
Lee [HANDOFF_CODEX](documentacion_tecnica/HANDOFF_CODEX.md), el [informe](INFORME_VIABILIDAD.md) y [PEDAGOGY](documentacion_tecnica/PEDAGOGY.md). Usuario con formación DAM/DAW y Kotlin. Meta principal B1 funcional; B2 condicionado. El aprendizaje tiene prioridad sobre la cantidad de funciones.

## Continuidad y trabajo efectivo · 08/12/2026

Para encargos de desarrollo autorizados, seguir el [informe de continuidad y cierre](documentacion_tecnica/INFORME_CONTINUIDAD_CIERRE_2026-12-08.md) y el estado vigente del handoff. Revisar solo el delta; no reiniciar la auditoría general ni recrear unidades ya entregadas.

- Una tarea principal activa, expresada como resultado de usuario desde la aplicación normal.
- Reutilizar contratos, motores y adaptadores existentes. Un contrato, mock, simulador, botón futuro o compilación no cierra una prestación que necesita un componente real.
- Conectar y probar pronto el recorrido completo; corregir el fallo antes de ampliar. Evidencia por plataforma, recuperación y paquete identificado cuando corresponda.
- No encadenar nuevas lecturas, rediseños o informes para aplazar tutor, voz o sincronización pendientes.
- Ante una dependencia externa, nombrarla y avanzar en trabajo independiente autorizado; no dar por superado su gate ni repetir permisos ya concedidos.
- Mantener los requisitos hasta cumplirlos. Ninguna reducción de alcance ni aprobación lingüística ficticia para declarar el proyecto terminado.

Estas reglas no solicitan desarrollar durante un encargo limitado a documentación. La restricción histórica siguiente no anula una autorización posterior expresa de desarrollo del usuario.

## Límites
- El desarrollo está autorizado desde el 10/12/2026 (ver alcance vigente). Descargas grandes de modelos, instalaciones globales o costes nuevos se preparan y confirman con el usuario.
- Sin API de pago, nube obligatoria ni free tiers como dependencia esencial. No usar credenciales Plus como API.
- No modificar originales PDF/audio. No incorporar contenidos o modelos sin permiso y licencia por artefacto.
- No convertir ASR, similitud acústica o una puntuación LLM en evaluación fonética profesional.
- No declarar nivel oficial. No suponer que un LLM multilingüe funciona en eu.
- No instalar dependencias globales, descargar grandes pesos o cambiar drivers sin autorización aplicable. Usar entornos aislados cuando proceda.

## Arquitectura y convenciones propuestas
Kotlin/Compose, dominio educativo independiente de UI y de inferencia. SQLite mediante adaptadores, servicio personal opcional y contratos versionados. Nombres de símbolos en inglés, documentación y UI inicial en español; contenido eu con Unicode NFC. Identificadores estables, UTC en persistencia y zona del usuario para calendarios. Evitar reglas lingüísticas ad hoc dentro de componentes de UI.

Definir puertos para ContentRepository, ProgressRepository, Scheduler, SpeechRecognizer, SpeechSynthesizer, Tutor, Recorder y SyncTransport. La ausencia de cualquiera de los servicios IA nunca inutiliza el contenido offline.

## Calidad y modificaciones
Antes de editar: revisar instrucciones aplicables, estado del repositorio y documentación del módulo. Cambios pequeños y verificables; no reescribir decisiones pendientes como aprobadas. Registrar tradeoffs en DECISIONS. No borrar trabajo del usuario. Mantener migraciones y compatibilidad de exportaciones.

No generar automáticamente un curso completo para producción. Todo ejercicio publicado debe tener procedencia, revisor, nivel, soluciones/variantes y estado de validación. Separar material privado del distribuible. La salida IA es borrador con versión de modelo y evidencia.

## Práctica personal contrastada con fuentes (B20)

El encargo expreso del usuario del 05/12/2026 autoriza una primera unidad original de lectura en Windows sin profesional externo. Admitirla solo por la capacidad separada `source_checked_personal`, con procedencia/generación y sus incertidumbres declaradas, permiso de uso personal por artefacto, hashes e integridad, dossier de fuentes públicas exactas que cubra cada respuesta y variante y explicaciones visibles. Sin inventar revisor, competencia ni dictamen profesional. Una respuesta fuera del repertorio contrastado queda pendiente; solo alternativas negativas expresamente justificadas pueden rechazarse. No publicar como curso revisado, no inferir nivel ni evidencia competente de dominio. El banco reservado mantiene sus requisitos profesionales; B09/B12 históricos siguen en cuarentena. Esta excepción no autoriza aprobar otros paquetes, iniciar las cuatro semanas ni funciones B21.

## Pruebas y definición de terminado
Seguir [TESTING](documentacion_tecnica/TESTING.md). Probar lógica de progreso, respuestas alternativas, FSRS, migraciones, importación idempotente y conflictos. Cambios de audio exigen dispositivos reales. Cambios de modelo, prompt, cuantización o frontend requieren revalidar el banco eu afectado.

Una función termina cuando cumple criterios de su tarea, tiene pruebas pertinentes, degradación sin IA, accesibilidad básica, documentación y auditoría de licencias. No basta una demostración que funciona una vez. Informar fallos y resultados no medidos. No subir voces/conversaciones a servicios externos por defecto.

Al finalizar cada hito: actualizar requisitos, decisiones, riesgos, backlog y evidencia experimental; comparar con baseline para evitar regresiones. No inventar comandos de prueba: documentar los que realmente existan en el futuro repositorio.

