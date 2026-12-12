# Visión del producto · 11/12/2026

> Este documento sustituye, para decidir qué se desarrolla, a los requisitos, backlog y roadmap anteriores. Los documentos antiguos se conservan solo como historia. Estado: **aprobado por el autor el 11/12/2026**.

## 1. Qué es

Una aplicación personal de Windows para estudiar euskera a diario como **complemento** de los libros y recursos que el autor ya tiene o vaya encontrando. Es una herramienta de estudio, no un curso completo ni un sustituto de un profesor.

## 2. Meta de aprendizaje

Poder **entender** lo que se dice y se lee en euskera cotidiano y **saber qué responder** en una conversación básica. No se busca preparar un examen oficial ni acreditar un nivel. La aplicación no declara que el usuario "tiene" un nivel MCER.

Consecuencias: prioridad a comprensión (leer y escuchar) y a respuestas habituales ante preguntas habituales; la escritura y la gramática se estudian en función de eso, no por exhaustividad.

## 3. Qué hace (núcleo)

1. **Lecciones** con ejercicios corregidos de forma fiable (respuestas y variantes contrastadas; si no hay certeza, lo dice).
2. **Vocabulario y repaso espaciado** (tarjetas con contexto, FSRS).
3. **Progreso y plan** sencillos: qué toca hoy, qué se ha estudiado. Sin estimar niveles.
4. **Tutor local** (texto) para dudas, con citas de fragmentos comprobados del curso.
5. **Voz de lectura** para escuchar frases. Es robótica: se mantiene como ayuda, no como modelo de pronunciación.
6. **Audio y grabación** locales para escuchar material y repetir.
7. **Copias de seguridad** del progreso.

## 4. Qué NO es (descartado)

- Sin sincronización PC–móvil ni móvil en absoluto: **solo Windows**.
- Sin reconocimiento de voz ni conversación hablada con la IA.
- Sin diagnóstico de pronunciación.
- Sin preparación de exámenes ni certificación de nivel.
- Sin B2, sin publicación como producto ni instaladores públicos.
- Sin servicios de pago ni nube obligatoria. Todo funciona sin internet.

## 5. Contenido

El contenido crece a partir de recursos que el autor encuentra (cursos gratuitos, PDFs, páginas) y de los libros que ya tiene. Cada unidad conserva su fuente y su estado de revisión. **Decidido (11/12/2026):** el repositorio público contiene solo el programa y las unidades propias. Los materiales de terceros (PDFs, cursos, textos descargados) viven en una carpeta local ignorada por Git y la app puede usarlos desde ahí. Nada de terceros se sube al repositorio. Pendiente (sección 7): cómo se convierten esos materiales en unidades.

## 6. Cómo se trabaja a partir de ahora

- Una prioridad cada vez, medida en "qué puede estudiar el autor que antes no podía".
- El criterio de éxito es que se use a diario, no el número de funciones.
- Cada mejora de código o de contenido se justifica por esta visión; lo que no encaje, no se hace.
- Repositorio público en Git, para uso personal.

## 7. Decisiones tomadas (11/12/2026)

1. **Licencias:** materiales de terceros en carpeta local ignorada por Git (sección 5).
2. **Contenido:** unidad a unidad con la IA, contrastando cada actividad con su fuente. Se mejora la plantilla y el guion de creación de unidades para que sea rápido y repetible. Una herramienta de importación se reconsidera tras 5–6 unidades reales, si el trabajo repetitivo lo justifica.
3. **Voz:** se queda **Antton** (preferencia del autor). Sin comparación ni selector de voz.
4. **Código:** retirar Android, gateway y sincronización en una rama aparte, con etiqueta de copia previa para poder recuperarlos.

## 8. Primeros pasos

1. ~~Mergear D06 y revisarla en la app.~~ Hecho (D06, D06b, D07 y D08 fusionadas); falta la prueba manual de la interfaz de D06b–D08.
2. ~~Voz~~ Decidido: Antton.
3. ~~Limpieza de código en rama aparte.~~ Hecho (Android, gateway y sincronización retirados).
4. ~~Carpeta local de materiales y su regla en `.gitignore`.~~ Hecho.
5. ~~Actualizar README, CHANGELOG y AGENTS.~~ Hecho.
6. Siguientes unidades, según los materiales que consigas. Objetivo acordado el 12/12/2026: 12 unidades de situaciones cotidianas, cada una contrastada con una segunda fuente (si solo hay una, se declara en su procedencia).
