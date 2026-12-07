# Auditoría y entrega de Euskera · 7 de diciembre de 2026

El producto completo solicitado **no está terminado**. Hay un núcleo técnico considerable y probado, pero no equivale a una aplicación educativa completa: dos lecturas personales, tutor limitado a fichas, práctica textual preescrita, sin modelos conectados ni sincronización PC–móvil por red. El instalador B28 de prueba contiene cero lecciones. Sus PR integrados y checks verdes no cierran esas carencias.

## Revisión de GitHub y documentación

Repositorio `DMZ880/euskera`, referencias actualizadas por Git y PR consultados con GitHub CLI porque el conector no dispone de acceso. Main actual `2fcf57f4861430271a488313fd6bdbb6038b77a1`: [PR #30](https://github.com/DMZ880/euskera/pull/30) integrado durante esta revisión. La base local `5e0f97a` tiene el mismo árbol de archivos; el desarrollo actual continúa en `fix/experiencia-estudio-windows`. Main no se modifica; la corrección se entrega en una rama separada para revisión.

Se contrastaron informes B07–B30/B32, documentación de requisitos, pedagogía, recursos, fuentes, arquitectura, UI, pruebas, riesgos, backlog y los cuerpos de los 30 PR. Se indexaron también 1.326 referencias históricas y 315 versiones documentales únicas en las 29 ramas ([índice por rama](../prototipo_b07n/evidencias/ux/INFORMES_RAMA.json)). El inventario con hashes y la comprobación de cada referencia están en [REVISION.json](../prototipo_b07n/evidencias/ux/REVISION.json). Las frases «sin merge», «no iniciar el siguiente hito» y «siguiente B09» de documentos anteriores describen aquellos encargos; no representan el estado remoto actual ni invalidan el encargo integral del 07/12.

| Rama remota | Head | Situación frente a main actualizado |
|---|---|---|
| `b32/primera-unidad-a2` | `5e0f97a` | Integrada |
| `ci/check-interfaz-windows` | `095cab0` | Integrada |
| `ci/integracion-continua` | `d6f9992` | Integrada |
| `feat/prototipo-b07n` | `d4136c3` | Integrada |
| `fix/b13-cierre-audio` | `b7798f0` | Integrada |
| `main` | `2fcf57f` | Integrada |
| `p0/b08n-decision-nucleo` | `fb23ad3` | Integrada |
| `p1/b09-manifiesto-contenido` | `7e963fd` | Solo merges propios; sin código pendiente |
| `p1/b10-eventos-migraciones` | `bd448e0` | Integrada |
| `p1/b11-evaluacion-determinista` | `5c2439a` | Integrada |
| `p1/b12-leccion-a1` | `c8f8372` | Solo merges propios; sin código pendiente |
| `p1/b13-audio-reproductor-grabadora` | `135de65` | Integrada |
| `p1/b14-vocabulario-tarjetas` | `606015b` | Integrada |
| `p1/b15-repaso-fsrs` | `dc7bd80` | Integrada |
| `p1/b16-exportacion-importacion` | `2872743` | Integrada |
| `p2/b17-plan-adaptativo` | `649f78b` | Integrada |
| `p2/b18-banco-a1-evaluaciones-reservadas` | `37bb5d9` | Integrada |
| `p2/b19-panel-progreso` | `b87ff17` | Integrada |
| `p2/b20-piloto-cuatro-semanas` | `1a74513` | Integrada |
| `p3/b21-gateway-personal` | `d9e8ae9` | Integrada |
| `p3/b22-tutor-citas-abstencion` | `c912ca0` | Integrada |
| `p3/b23-conversacion-por-turnos` | `f014532` | Integrada |
| `p3/b24-errores-confirmados` | `7ba4c03` | Integrada |
| `p4/b25-paridad-android-offline` | `852eac0` | Integrada |
| `p4/b26-sync-eventos-lan` | `dc4c6db` | Integrada |
| `p4/b27-accesibilidad-seguridad` | `754310b` | Integrada |
| `p5/b28-licencias-instaladores` | `81fb064` | Integrada |
| `p5/b29-documentacion-mantenimiento` | `f410d66` | Integrada |
| `px/b30-investigacion-capt-eu` | `7d6c79a` | Integrada |

Las dos referencias B09/B12 que no son ancestros exactos contienen merges laterales históricos; no tienen commits propios de implementación ausentes de main. No hay un rediseño terminado oculto en otra rama pendiente de recuperar.

## Diferencia entre lo solicitado y lo existente

| Requisito | Código/evidencia disponible | Falta para aceptarlo como terminado |
|---|---|---|
| R01 Windows/Android | Compose compartido, catálogo local, persistencia | Entrega personal ejecutable clara; comprobar nueva UI Android y Moto real. B28 es un ensayo vacío separado. |
| R02/R03 lecciones y correcciones | B20: 9 ejercicios; B32: 6 actividades; huecos, texto, fichas, variantes explícitas y desconocidos pendientes | Cobertura y variedad curricular suficiente; lectura A2 no forma un itinerario progresivo A1–B2. |
| R04 audio | Grabadora/reproductor efímeros y tempo; pruebas digitales | Referencias didácticas integradas, grabación/audibilidad/permisos reales Windows y Moto; matriz física abierta. |
| R05 vocabulario/repaso | Tarjeta contextual Ni→yo; FSRS5, notas, repaso y un tipo de error respaldado | Vocabulario contextual suficientemente amplio; más casos de error con fundamento. |
| R06/R10 plan/progreso | Proyecciones, ayudas, pendientes y muestras; sin nivel inventado | Un catálogo y tareas nuevas suficientes para que la adaptación tenga utilidad educativa. |
| R07 copias | ZIP2/snapshot3, migraciones SQLite4, idempotencia y rollback | Mantener recorrido accesible en la nueva navegación; perfil sostenido y límites de volumen sin validar. |
| R08/R09 fuentes/offline | Dossiers por respuesta, permisos por artefacto, modo personal y ausencia de IA distinguida | Hacer visibles fuentes y recursos; no confundir consulta pública con permiso de redistribución. |
| R11 tutor | Seis fichas locales B22 con citas y abstención | Tutor real no implementado; selección/runtime/modelo eu, recuperación y evaluación específica pendientes. |
| R12 conversación | Cuatro consignas por texto B23 | No hay conversación libre, ASR/TTS ni cascada local. No cerrar cambiando el nombre del fallback. |
| R13 corrección escrita | Negativas específicas de los ejercicios y un caso B24 | Corrector libre gramatical/estilístico sin implementar/validar. |
| R14 sincronización | Motor por eventos y conflictos en perfiles JVM | TLS/identidad/pairing/transporte y cliente Android; LAN sigue deshabilitada. |
| R15 curso A1–B2 | Dos lecturas originales personales, A1/A2 propuestos | Autoría/contraste por unidad, secuencia, suficiente práctica de cinco destrezas y evaluaciones nuevas. |
| R16–R20 experimentales | CAPT investigado con decisión NO-GO | No se convierten en compromisos resueltos con ASR o una puntuación ficticia. |
| NF05 accesibilidad | Foco, Tab y texto escalable; anterior aceptación parcial | Nueva navegación estrecha/200 %, lector de pantalla y TalkBack real. |

## Diagnóstico de interfaz y correcciones aplicadas

La pantalla anterior era una única columna con diagnósticos SQLite, privacidad, copias, progresos, planes, evaluaciones, lecciones y repaso intercalados. Exigía actualizar manualmente el catálogo y localizar un enlace entre controles técnicos. Ventana de 900 px, tema por defecto y nombres B07.N reforzaban su aspecto de prototipo.

Se aplica navegación Estudiar / Repaso / Progreso / Mi plan / Materiales / Escuchar y grabar / Ajustes y datos. Sidebar en Windows amplio y navegación que se reorganiza al estrechar o ampliar texto; lectura central, tarjetas, paleta verde y fondo claro. Catálogo automático con las lecturas ordenadas por nivel declarado, botones Empezar/Continuar y pasos recorridos. Un paso central, respuesta, explicación y acción siguiente; fuentes/ayuda/ejercicios anteriores se despliegan cuando se necesitan. Respuestas vacías o fichas incompletas no se envían. Cambiar de sección conserva la respuesta de la sesión. Guardar vocabulario ofrece acceso al repaso. Ajustes reúne tamaño de texto, copias, privacidad, notas y licencias.

Se corrige también el aviso A1 fijo que se mostraba erróneamente para B32/A2: ahora procede del manifiesto verificado. No se modifica la versión ni los bytes de las lecturas, la admisión, los eventos, las migraciones, FSRS ni los permisos editoriales.

## Información consultada y suficiencia

Los registros anteriores identifican 55 fuentes iniciales, los materiales locales y expedientes posteriores. Su investigación documental sí existe; su incorporación educativa es mucho menor. Los PDF se inspeccionaron por muestras; no están digitalizados/contrastados enteros. Los medios AISA se inventariaron, pero no están integrados como secuencia de escucha. Hiru/Ikasten no se verificó con sesión autenticada. Los modelos solo se investigaron: no hay prueba local que acredite tutor/voz eu.

En esta revisión se reabrieron [HEOC/HABE](https://www.euskadi.eus/helduen-euskalduntzearen-oinarrizko-curriculuma-heoc/web01-s2oga/eu/), el [anexo curricular](https://www.euskadi.eus/bopv2/datos/2015/07/1503391a.pdf), [Bagoaz A1E01](https://www.ikasbil.eus/eu/jarduerak-fitxa?articleId=16266115) y su [guía](https://www.ikasbil.eus/documents/20928/15578709/A1E01i.pdf/0502112b-830e-4207-b1af-ea4a53bfd4bb), [norma 203 de Euskaltzaindia](https://www.euskaltzaindia.eus/dok/arauak/Araua_0203.pdf), [AISA](https://www.ikasbil.eus/es/oinarrizkoak-fitxa?articleId=16156838) y [Elhuyar](https://hiztegiak.elhuyar.eus/). AISA ofrece veinte temas con materiales/medios; Bagoaz dispone de hojas y audio, aunque su actividad interactiva redirige al acceso Moodle. Son vías concretas para ampliar el estudio. Se añaden enlaces claros en Materiales; no se copia automáticamente su contenido ni se presenta progreso externo como progreso local.

El currículo y estas referencias sirven para orientar/contrastar el trabajo; no bastan para declarar un curso A1–B2 completo ni para validar un tutor generativo. Cada ampliación necesita objetivos, ejercicios originales o autorizados, respuestas/variantes y trazabilidad concretos.

## Prueba funcional estricta

Estado de ejecución y comandos definitivos: [RESULTADOS](../prototipo_b07n/evidencias/ux/RESULTADOS.md). Nunca sustituir FAIL/BLOCKED/NOT_RUN por una compilación correcta.

Se exige: catálogo automático → primera lectura → rechazo/aceptación/variante/desconocido → explicación/fuente → tarjeta → recordar/revelar/valorar → cerrar/reabrir → mismo paso y fecha → exportar/importar dos veces → volver a abrir. Además, plan/progreso, ausencia de banco, práctica por turnos, consulta/fuente real, errores/retirada y fallo controlado de tarjeta ausente; navegación directa sin ayudas del arnés, respuesta vacía, conservación de borrador, ventana estrecha y texto 200 %. Android se separa de Windows; dispositivo físico/audibilidad y lectores se informan aparte.

## Prioridad de entrega para el 8 de diciembre por la tarde

1. **Bloqueante de uso:** completar nueva navegación y recorridos Windows, corregir toda regresión encontrada y entregar ejecución personal sin Gradle/catálogo vacío.
2. **Bloqueante multiplataforma:** compilar/lint de la misma UI Android; ejecutar en un dispositivo disponible, restauración/reanudación y escala. Moto/audio real requiere dispositivo accesible; no hay aceptación por compilar.
3. **Bloqueante de contenido:** definir y completar una primera secuencia educativa útil con cobertura explícita y recursos contrastados. Dos lecturas y enlaces son insuficientes para declarar R15 completo.
4. **Funciones todavía ausentes:** tutor real, conversación oral, corrección libre y sync segura requieren implementación y validación propias. No hay evidencia que permita prometer todas terminadas mañana. Se mantienen pendientes visibles y se prioriza trabajo que produzca uso verificable.
5. **Cierre:** entregar aplicación personal concreta, matriz de resultados y fallos pendientes. Proyecto completo solo si los requisitos acordados se satisfacen; un PR mergeado no cambia este criterio.
