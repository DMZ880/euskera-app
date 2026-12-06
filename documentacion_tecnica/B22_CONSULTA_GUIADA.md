# B22 · Consulta guiada local con fuentes

06/12/2026. Encargo autorizado en la copia `C:\Users\USUARIO\Documents\Euskera\EUSKERA_PAQUETE_REVISADO_CODEX`, rama `p3/b22-tutor-citas-abstencion`, HEAD inicial exacto `6f9247b6f81b9eb12f722bf37ae0d404ae03164a`, árbol limpio. Sin fetch, recrear rama, cambiar copia, commit, push, PR ni merge.

B04 exige banco eu/es y revisión humana; B08.IA sigue sin aprobar ningún modelo. G2 (200 casos reservados y revisores competentes) y G3 (100 consultas anotadas eu/es) no se han realizado ni se declaran superados. B21 solo ofrece un gateway local simulado, sin capacidad docente aprobada. La entrega aplica el fallback solicitado: **Consulta guiada local**, con seis fichas originales de B20, búsqueda textual en español/euskera y explicaciones preescritas. No usa el gateway, un modelo real/remoto ni una simulación presentada como tutor.

## Uso en Windows

Desde `prototipo_b07n`, con el entorno JBR21/caché local ya usado en el proyecto:

```powershell
$env:JAVA_HOME = 'C:/Program Files/Android/Android Studio/jbr'
$env:GRADLE_USER_HOME = 'C:/Users/USUARIO/Documents/Euskera/prototipo_b07n/.tools/gradle-home'
.\gradlew.bat :desktop:run --offline --console=plain
```

Pulsa **Actualizar lecciones**, abre **Quién es quién en el taller · lectura inicial** y **Consultar una duda**. Elige una ficha o busca palabras: `presentarme sin ni` / `ni gabe aurkez`, `naiz`, `nor`, `orden único` / `hitz ordena bakarra`, `zera`. La búsqueda ofrece títulos y exige elegir una ficha; no emite un diagnóstico de la frase consultada. Una búsqueda sin coincidencias, por ejemplo `subjuntivo hipotético remoto`, muestra abstención.

La ficha presenta una explicación breve en español, ejemplos eu, alcance y fuente por afirmación, con apartado/edición/fecha de comprobación y URL seleccionable. **Abrir fuente** usa el navegador del sistema y necesita conexión; la lectura/búsqueda/B20 son locales. No añade consultas o respuestas a la URL. Fallo al abrir: mensaje visible y URL copiable. Cerrar la consulta borra su estado transitorio; volver a abrir muestra las fichas. Sin conversación, historial, voz, sincronización ni rediseño.

Abrir la consulta durante un ejercicio devuelve el intento actual al modo **Con ayudas**; no se registra como independiente una respuesta realizada después de consultar la guía. No se modifican envíos anteriores.

## Contrato y aislamiento

- `supported`: todas las afirmaciones de la ficha tienen respaldo concreto en los apartados contrastados y sus ejemplos se limitan a ese alcance. No significa revisión profesional ni que el buscador haya entendido una consulta arbitraria.
- `uncertain`: el respaldo cubre una parte de la duda; se identifica qué queda sin resolver. Si futuras fuentes discrepan, conservar discrepancia y no elevar a supported sin resolverla. Ahora: orden único y zera, sin acusar error.
- `abstain`: falta ficha/evidencia o falla la correspondencia/integridad de su cita; no se fabrica explicación ni se añaden fuentes ajenas.

`GuidedConsultation` es un catálogo cerrado en código, independiente de UI/persistencia/inferencia. Solo contiene síntesis originales y metadatos de las cuatro referencias B20 comprobadas. La selección comprueba ficha/afirmaciones/fuentes exactas; no basta un ID o URL que exista. No se ingieren documentos ni instrucciones desde archivos. La búsqueda normaliza mayúsculas/acentos solo para encontrar títulos; no normaliza ni evalúa respuestas de la lección. No hay corrector libre: los negativos explícitos de B20 y sus variantes/pending permanecen intactos.

Solo se expone desde la unidad B20 admitida con identidad/versión/hash exactos y aviso personal vigente. No hay escaneo del perfil, banco reservado, claves, cuarentena, PDFs o solucionarios; ningún accessor de esos repositorios entra en la búsqueda. Sin permisos nuevos, sockets, logs de consultas, BD, exportaciones o transmisión de preguntas/respuestas. Las URLs externas son fijas y se abren únicamente por acción explícita. No se promete borrado forense de memoria ni control sobre el historial del navegador.

## Evidencia y pendientes

[Contraste por afirmación, procedencia/versiones/permisos por ficha](../prototipo_b07n/evidencias/b22/FUENTES.md). [Resultados/comandos/límites](../prototipo_b07n/evidencias/b22/RESULTADOS.md). [Punto de reanudación tras el primer recorrido útil](../prototipo_b07n/evidencias/b22/REANUDAR.md).

R11 recibe una consulta guiada utilizable dentro de B20; el tutor con modelo sigue condicionado a B04/B08.IA. R13 recibe distinción explícita entre variante/modelo e incertidumbre, sin corrección libre ni cobertura integral de casos, verbos, ortografía o naturalidad. La batería técnica pequeña no sustituye validación lingüística externa, gates G2/G3, G7/G8 completos ni ejecución Android/Moto. Las cuatro semanas no se inician.
