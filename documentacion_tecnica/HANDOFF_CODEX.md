# Transferencia principal a Codex
Fecha: 02/12/2026. **Producto aún no programado.** Esta documentación es el resultado de la investigación pedida, incluido el apartado 26.

## Qué se pretende
Aplicación instalable Windows/Android que organice aprendizaje intensivo de euskera desde cero, con profundidad gramatical, tareas comunicativas, adaptación, repaso, tutor y conversación libre por voz. Uso personal primero; publicación posible. Coste recurrente de servicios contratados: 0 €. B1 funcional en doce meses como meta educativa, B2 condicionado.

## Conclusión que debes conservar
GO para validación experimental y núcleo offline. Candidatos concretos eu justifican ensayar tutor y cascada oral, pero no están aprobados como docentes. Pronunciación fonética precisa, IA móvil autónoma y paridad con ChatGPT Voice no son promesas demostradas.

No interpretes «GO» como permiso de esta entrega para comenzar desarrollo: el usuario revisará y decidirá el siguiente paso. No hay código de app generado, dependencias instaladas ni pesos descargados.

## Qué se investigó
Prompt ampliado recuperado íntegro, plan/informe previo, inventario de carpeta, contenido real de PDF y solucionarios por muestras, medios y GPU. Fuentes oficiales de currículo/norma, modelos y licencias, papers de Latxa y CAPT eu, escritura HABE–HiTZ C1, runtimes y plataformas. [SOURCES](../SOURCES.md) registra accesos y límites.

Hallazgo que evita un error futuro: UT-02_Componentes_Interfaz_de_Usuario.pdf es en realidad Gramatika eta ariketak I. Los dos libros son refuerzo y no están autorizados aquí para redistribuir. Los medios son una parte de AISA1. No hay un curso digital A1–B2 ya preparado.

## Lectura necesaria
1. [Informe](../INFORME_VIABILIDAD.md) y [matriz](../MATRIZ_VIABILIDAD.md).
2. [AGENTS](AGENTS.md), [REQUIREMENTS](REQUIREMENTS.md), [DECISIONS](DECISIONS.md).
3. [PEDAGOGY](PEDAGOGY.md), [EDUCATIONAL_RESOURCES](EDUCATIONAL_RESOURCES.md).
4. [ARCHITECTURE](ARCHITECTURE.md), [TECH_STACK](TECH_STACK.md), [DATA_MODEL](DATA_MODEL.md).
5. [AI_AND_VOICE](AI_AND_VOICE.md), [TESTING](TESTING.md), [SECURITY_AND_PRIVACY](SECURITY_AND_PRIVACY.md).
6. [UI_UX](UI_UX.md), [ROADMAP](ROADMAP.md), [BACKLOG](BACKLOG.md), [RISKS](RISKS.md).

## Decisiones justificadas
Núcleo offline; arquitectura híbrida con PC propio; progreso por eventos; contenido propio/licenciado; separación dominio/IA; repaso convencional; práctica de grabación sin nota fonética falsa; evaluación por destreza sin certificado. Compose/Kotlin es elección provisional por afinidad y soporte de plataformas.

## Decisiones pendientes
Checkpoint/cuanti/runtime; comportamiento eu de tutor y español explicativo; voz TTS aprobada; frontend Windows; coexistencia RAM/VRAM; rendimiento Moto; wrapper SQLite y versiones compiladas; materiales autorizados; datos L2 y revisores; cualquier módulo CAPT. No debes convertir estas incógnitas en decisiones definitivas por rellenar un template.

## Primer trabajo tras aprobación
Abrir [BACKLOG](BACKLOG.md): B00–B07. Medir hardware restante sin cambiarlo; cerrar corpus/derechos; fijar artefactos de ensayo; ejecutar comparación reproducible y registrar PASS/FAIL/BLOCKED. No iniciar curso completo ni UI extensa antes de comprobar los cuellos de botella. No instalar globalmente ni descargar grandes modelos sin autorización aplicable.

Resultado de fase 0: informe experimental con memoria/latencia, exactitud lingüística, licencias y decisión por candidato. Si falla una función avanzada, recortar honestamente y conservar el núcleo útil. No es necesario resolver CAPT para continuar.

## Restricciones innegociables
No API de pago ni suscripción obligatoria. No Plus como API. No copiar libros/Elhuyar/AISA como si fueran dominio público. No acceso remoto abierto por defecto. No confundir ASR con fonética. No decir B1 porque hay un contador. No usar evaluaciones C1 como prueba de calidad A1–B2. No depender de esta conversación: anotar toda decisión y evidencia nueva en el paquete.

## Orden de implementación posterior
P0→P1→P2; P3/P4 solo con gates pertinentes; P5 tras derechos y piloto. Android tiene spike temprano. Mantener plan de estudio en paralelo. Estimación global y exclusiones en ROADMAP; no prometer fecha de entrega sin descomponer tareas y conocer dedicación.

## Criterio de salida hacia producto
Una unidad completa que enseñe algo verificable, conserve progreso, funcione offline y admita feedback honesto vale más que una demo de muchas funciones sin revisión. La aprobación técnica exige pruebas y las funciones lingüísticas exigen evaluación específica eu, no solo compilación.

