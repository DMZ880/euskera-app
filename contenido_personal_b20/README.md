# Primera unidad de lectura personal en Windows

**Quién es quién en el taller**: 12 pasos, 9 ejercicios con objetivos de lectura inicial. Texto original, A1 propuesto. Estado visible: **práctica personal contrastada con fuentes, sin revisión profesional**.

La unidad está incorporada en los [recursos normales de Windows](../prototipo_b07n/desktop/src/main/resources/personal-practice/identity/manifest.json), con [dossier de respuestas/fuentes](../prototipo_b07n/desktop/src/main/resources/personal-practice/checks.json), [referencias legibles](REFERENCIAS.md) y [procedencia/permiso](ORIGEN_PERSONAL.md). No hace falta importar un fixture ni aprobar el antiguo piloto.

Desde `prototipo_b07n`, con el entorno JDK/caché ya utilizado por el proyecto:

```powershell
$env:JAVA_HOME = 'C:/Program Files/Android/Android Studio/jbr'
$env:GRADLE_USER_HOME = 'C:/Users/USUARIO/Documents/Euskera/prototipo_b07n/.tools/gradle-home'
.\gradlew.bat :desktop:run --offline --console=plain
```

Pulsa **Actualizar lecciones** y abre **Quién es quién en el taller · lectura inicial**. Lee la situación y los dos pasos de explicación; pulsa **Continuar**. Resuelve cada tarea y pulsa **Enviar respuesta**: aparecerán el resultado, explicación y URLs seleccionables. Puedes volver a intentarlo y continuar aunque quede pendiente. Tras cerrar por la ventana, abre de nuevo esa lección: el recorrido retoma el siguiente paso pendiente después del último completado, sin atribuirte dominio.

La ruta predeterminada del perfil es `%LOCALAPPDATA%/EuskeraB07N`; se conservan los overrides existentes `euskera.data` y `EUSKERA_DATA_HOME`. La unidad se instala idempotentemente por la API existente y renueva sus controles de admisión al usarla. Ni el contenido personal ni la autoridad se obtienen de un ZIP del alumno. No se usa red al arrancar o corregir.

La producción libre permanece pendiente; una respuesta no prevista nunca se marca errónea por ausencia en una lista. Las únicas alternativas incorrectas automáticas están enumeradas con justificación. Esta práctica no abre evaluaciones reservadas, no inicia las cuatro semanas ni asigna un nivel al alumno.

[Resultados y límites de la comprobación Windows](../prototipo_b07n/evidencias/b20/practica_personal/RESULTADOS.md). Los informes anteriores de preparación del piloto permanecen como evidencia histórica.
