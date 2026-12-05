# Instrucciones para Codex
Ámbito: todo el repositorio de Euskera. Estas reglas aplican al desarrollo de la aplicación y complementan las instrucciones superiores que puedan aplicarse al proyecto.

## Contexto y objetivo
Lee [HANDOFF_CODEX](HANDOFF_CODEX.md), el [informe](../INFORME_VIABILIDAD.md) y [PEDAGOGY](PEDAGOGY.md). Usuario con formación DAM/DAW y Kotlin. Meta principal B1 funcional; B2 condicionado. El aprendizaje tiene prioridad sobre la cantidad de funciones.

## Límites
- Esta entrega autoriza documentación, no desarrollo. Comenzar experimentos/desarrollo solo tras la decisión posterior del usuario.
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
Seguir [TESTING](TESTING.md). Probar lógica de progreso, respuestas alternativas, FSRS, migraciones, importación idempotente y conflictos. Cambios de audio exigen dispositivos reales. Cambios de modelo, prompt, cuantización o frontend requieren revalidar el banco eu afectado.

Una función termina cuando cumple criterios de su tarea, tiene pruebas pertinentes, degradación sin IA, accesibilidad básica, documentación y auditoría de licencias. No basta una demostración que funciona una vez. Informar fallos y resultados no medidos. No subir voces/conversaciones a servicios externos por defecto.

Al finalizar cada hito: actualizar requisitos, decisiones, riesgos, backlog y evidencia experimental; comparar con baseline para evitar regresiones. No inventar comandos de prueba: documentar los que realmente existan en el futuro repositorio.

