# Euskera: documentación para desarrollo posterior

**Entrada vigente, 08/12:** [informe completo de continuidad y cierre efectivo](INFORME_CONTINUIDAD_CIERRE_2026-12-08.md). Estado real de 0.3.0 en `ac3bc01`, requisitos pendientes, secuencia C01–C12, condiciones de cierre y reglas contra desarrollo sin uso. Actualiza el orden del plan anterior: D05 ya está entregada; no repetirla ni iniciar otra auditoría general.

**Incremento 08/12 · personal 0.3.0:** [Nombre y residencia, fuentes y cobertura](../contenido_personal_d05/README.md); [resultados por plataforma y paquetes](../prototipo_b07n/evidencias/d05/RESULTADOS.md). Ejecuta D04/D05 del informe, manteniendo las carencias generales abiertas.

**Plan operativo solicitado el 07/12:** [informe de pendientes, mejoras, tareas, cronograma y aceptación estricta](INFORME_PLAN_DESARROLLO_2026-12-07.md). Parte del commit `6fa0364`; conserva como pendientes el contenido suficiente, tutor/voz/corrector reales, sync y aceptación física. El siguiente bloque de desarrollo está en su sección 7.2.

**Estado actual 07/12:** [auditoría integral y pendientes](AUDITORIA_ENTREGA_2026-12-07.md), [entrada de la aplicación personal](../README.md) y [validación estricta](../prototipo_b07n/evidencias/ux/RESULTADOS.md). Los estados Bxx siguientes son históricos.

**Uso y mantenimiento:** [Instalación en Windows/Android y copias](GUIA_INSTALACION_PRIMER_USO_COPIAS.md) · [Actualización, compatibilidad, backends y limitaciones](GUIA_MANTENIMIENTO.md) · [Historial de cambios](../CHANGELOG.md). [B29: checkpoint de las tandas 1 y 2](../prototipo_b07n/evidencias/b29/RESULTADOS.md); documentación preparada, aceptación independiente pendiente.

Actualizado: 03/12/2026. **B07.N cerrado y mergeado; B08.N completado: continuar con alcance reducido; B09 completado en diseño y validación de referencia. B10 y B11 implementados en sus alcances técnicos con validación parcial JVM Windows y compilación Android.** [Resultados B11 y bloqueos de integración](B11_EVALUACION_DETERMINISTA.md), [resultados B10](B10_EVENTOS_MIGRACIONES.md), [dependencias y aceptación pendiente](BACKLOG.md#b11-motor-de-evaluación-determinista). Ejecución Android de B10/B11, R03 de producto, R07/NF02 y G7/G8 completos no se dan por cerrados. [Decisión B08.N](DECISION_B08_N.md), [manifiesto B09](CONTENT_MANIFEST.md): piloto propio en cuarentena, sin aprobación de unidad A1; las funciones IA conservan sus gates.

Aplicación personal instalable para Windows y Android. Objetivo: apoyar un programa de euskera batua desde cero hacia B1 funcional en doce meses y ampliar a B2 según desempeño. No sustituye interlocutores, revisión competente ni acreditación oficial.

## Alcance y restricciones
Coste recurrente de API/servidores contratados: 0 €. Núcleo offline, datos propios, sin cuenta cloud obligatoria. Posible publicación con recursos autorizados. No prometer IA móvil autónoma completa, diagnóstico fonético profesional ni paridad con ChatGPT Voice.

## Documentos y orden de lectura
1. [Informe](../INFORME_VIABILIDAD.md), [matriz de 58 prestaciones](../MATRIZ_VIABILIDAD.md), [fuentes](../SOURCES.md).
2. [HANDOFF_CODEX](HANDOFF_CODEX.md), [AGENTS](../AGENTS.md), [requisitos](REQUIREMENTS.md).
3. [Arquitectura](ARCHITECTURE.md), [tecnologías](TECH_STACK.md), [datos](DATA_MODEL.md).
4. [Pedagogía](PEDAGOGY.md), [IA y voz](AI_AND_VOICE.md), [materiales](EDUCATIONAL_RESOURCES.md).
5. [UI/UX](UI_UX.md), [seguridad](SECURITY_AND_PRIVACY.md), [pruebas](TESTING.md).
6. [Roadmap](ROADMAP.md), [backlog](BACKLOG.md), [decisiones](DECISIONS.md), [riesgos](RISKS.md).
7. [Manifiesto de contenido B09](CONTENT_MANIFEST.md), [esquema, piloto y pruebas](../contenido_b09/README.md).

## Funcionamiento previsto
Estudiar contenidos locales, responder y revisar, practicar escucha y grabación, consultar vocabulario y programar repaso. La IA del PC es opcional; el móvil informa de su disponibilidad. La primera unidad debe ser útil incluso con backend apagado.

## Requisitos para validar
PC del usuario: Windows 11, i5-12500H declarado, RTX 4060 Laptop observada con 8.188 MiB. RAM y disco libre pendientes. Moto G56 5G declarado, variante RAM/OS y mediciones pendientes. B07.N ya acredita compilación y ejecución parcial; no repetir el hito. La evidencia distingue Windows, emulador Android y uso comunicado de APK 0.1.0; no acredita toda la matriz Moto ni audio físico 0.1.1. B08.N permite B09 sin esperar IA; las restricciones específicas permanecen en la decisión.

