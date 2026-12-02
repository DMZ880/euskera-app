# Transferencia principal a Codex
Actualizado: 03/12/2026. Investigación inicial del 02/12/2026, incluido el apartado 26. **B07.N cerrado/mergeado; B08.N completado: continuar con alcance reducido.** Existe prototipo técnico; el producto educativo sigue pendiente. Fuente vigente: [DECISION_B08_N](DECISION_B08_N.md).

**Siguiente encargo inequívoco: B09, «Diseñar manifiesto de contenido»**. Está listo por B08.N favorable y no se inicia en esta rama. [Dependencias y aceptación](BACKLOG.md#b09-diseñar-manifiesto-de-contenido). No volver a la rama B07.N ni repetir sus pruebas aprobadas.

## Qué se pretende
Aplicación instalable Windows/Android que organice aprendizaje intensivo de euskera desde cero, con profundidad gramatical, tareas comunicativas, adaptación, repaso, tutor y conversación libre por voz. Uso personal primero; publicación posible. Coste recurrente de servicios contratados: 0 €. B1 funcional en doce meses como meta educativa, B2 condicionado.

## Conclusión que debes conservar
GO para validación experimental y núcleo offline. Candidatos concretos eu justifican ensayar tutor y cascada oral, pero no están aprobados como docentes. Pronunciación fonética precisa, IA móvil autónoma y paridad con ChatGPT Voice no son promesas demostradas.

El usuario autorizó y cerró B07.N; hay fuentes, dependencias fijadas y resultados de un spike Windows/Android mergeados en `2a627fa`. Esta rama autoriza solo la decisión B08.N y su documentación. Las capacidades IA no se aceptan por el éxito del núcleo y no son requisito de B09.

## Qué se investigó
Prompt ampliado recuperado íntegro, plan/informe previo, inventario de carpeta, contenido real de PDF y solucionarios por muestras, medios y GPU. Fuentes oficiales de currículo/norma, modelos y licencias, papers de Latxa y CAPT eu, escritura HABE–HiTZ C1, runtimes y plataformas. [SOURCES](../SOURCES.md) registra accesos y límites.

Hallazgo que evita un error futuro: UT-02_Componentes_Interfaz_de_Usuario.pdf es en realidad Gramatika eta ariketak I. Los dos libros son refuerzo y no están autorizados aquí para redistribuir. Los medios son una parte de AISA1. No hay un curso digital A1–B2 ya preparado.

## Lectura necesaria
1. [Informe](../INFORME_VIABILIDAD.md) y [matriz](../MATRIZ_VIABILIDAD.md).
2. [AGENTS](../AGENTS.md), [REQUIREMENTS](REQUIREMENTS.md), [DECISIONS](DECISIONS.md).
3. [PEDAGOGY](PEDAGOGY.md), [EDUCATIONAL_RESOURCES](EDUCATIONAL_RESOURCES.md).
4. [ARCHITECTURE](ARCHITECTURE.md), [TECH_STACK](TECH_STACK.md), [DATA_MODEL](DATA_MODEL.md).
5. [AI_AND_VOICE](AI_AND_VOICE.md), [TESTING](TESTING.md), [SECURITY_AND_PRIVACY](SECURITY_AND_PRIVACY.md).
6. [UI_UX](UI_UX.md), [ROADMAP](ROADMAP.md), [BACKLOG](BACKLOG.md), [RISKS](RISKS.md).

## Decisiones justificadas
Núcleo offline; arquitectura híbrida con PC propio; progreso por eventos; contenido propio/licenciado; separación dominio/IA; repaso convencional; práctica de grabación sin nota fonética falsa; evaluación por destreza sin certificado. B08.N mantiene Kotlin/Compose y AndroidX sqlite-bundled 2.7.1 en el ámbito probado por B07.N; no hay causa para cambiar framework. Versiones y límites en la decisión.

## Límites que debe conservar el siguiente encargo

- PASS: stack Windows y compilación Android; persistencia/migración SQLite, Unicode y 12 escenarios de respaldo en Windows; audio/permisos automatizados 0.1.1 en emulador. [Matriz completa y JSON enlazados](DECISION_B08_N.md#evaluación-por-área-y-ámbito).
- No extrapolar a Moto: faltan evidencias físicas 0.1.1 y baterías Android completas. El uso comunicado de 0.1.0 y sus tonos audibles sí se conserva; la grabación inaudible es resultado histórico de esa versión.
- FAIL concreto: UI solo 1× y lint de exportación API26 con minSdk23. Captura física, paridad Android y exportación API23–25 restringidas para aceptación; seguimientos acotados B13/B16/B25, sin reabrir B07.N ni bloquear B09.
- IA, rendimiento integrado, modelos, revisión lingüística y permisos editoriales siguen sus gates propios. No convertir ausencia de evidencia en PASS ni resultados aprobados en pendientes.

## Próximo trabajo: B09

Diseñar el manifiesto versionado y sus validaciones de procedencia, permisos, revisión y referencias, con ejemplos propios de una unidad piloto mínima. Dependencia crítica B08.N favorable ya satisfecha; R02/R08, DATA_MODEL, PEDAGOGY y EDUCATIONAL_RESOURCES son entradas. Publicar contenido sí requiere derechos y revisión; diseñar su manifiesto no depende de IA.

Seguir los [criterios de aceptación B09](BACKLOG.md#b09-diseñar-manifiesto-de-contenido) y el [plan vigente](../revision_ingenieria_2026-12-02/PLAN_FASE_0.md). No iniciar B10, curso completo, IA ni tareas de cierre físico como sustituto de B09. El resultado B08.N permite continuar con alcance reducido, sin declarar cerrado todo P0.

## Restricciones innegociables
No API de pago ni suscripción obligatoria. No Plus como API. No copiar libros/Elhuyar/AISA como si fueran dominio público. No acceso remoto abierto por defecto. No confundir ASR con fonética. No decir B1 porque hay un contador. No usar evaluaciones C1 como prueba de calidad A1–B2. No depender de esta conversación: anotar toda decisión y evidencia nueva en el paquete.

## Orden de implementación posterior
P0.N/B08.N→P1→P2; P3 exige además gates IA propios; P4 conserva los gates pertinentes; P5 tras derechos y piloto. Android tiene spike temprano. Mantener plan de estudio en paralelo. Estimación global y exclusiones en ROADMAP; no prometer fecha de entrega sin descomponer tareas y conocer dedicación.

## Criterio de salida hacia producto
Una unidad completa que enseñe algo verificable, conserve progreso, funcione offline y admita feedback honesto vale más que una demo de muchas funciones sin revisión. La aprobación técnica exige pruebas y las funciones lingüísticas exigen evaluación específica eu, no solo compilación.

