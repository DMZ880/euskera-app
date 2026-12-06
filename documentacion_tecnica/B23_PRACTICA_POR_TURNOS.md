# B23 · Práctica guiada por turnos

Entrega autorizada el 06/12/2026 en la rama preparada `p3/b23-conversacion-por-turnos`, HEAD inicial `70d13e9a9c893ea0e7841bea54aa1a089bc5ae85`, árbol limpio, sin fetch ni cambio de copia. B06/G5 no aportan aceptación de cascada, B08.IA no aprueba modelos, B13 conserva restricciones físicas y B21 es local/simulado. Se implementa el fallback pedido. **No es conversación libre con IA ni cumplimiento de R12/G5.**

## Uso en Windows

Desde `prototipo_b07n`, con herramientas/cachés existentes y sin arrancar el gateway:

```powershell
./evidencias/b13/run-checks.ps1 -Tasks @(':desktop:run')
```

Arranque `main` normal con catálogo B20 de producto. Actualizar lecciones → Quién es quién en el taller · lectura inicial → **Práctica guiada por turnos**. Elegir ayuda al final del turno, al final de la sesión (defecto) o sin ayuda; empezar. Escribir con tus palabras en euskera y añadir respuesta; releer y pasar al siguiente turno. En los pasos siguientes puedes elegir otra propuesta preescrita.

1. Saludar y presentarte.
2. Preguntar por la otra persona o contar algo propio.
3. Proponer un encuentro o pedir una propuesta.
4. Concretar y despedirte o cambiar el plan.

Objetivo y situación B20 visibles; tus textos anteriores completos conservan el contexto. Ninguna consigna depende de una interpretación de tu respuesta: no hay interlocutor que la acepte, ni se afirma comprensión. No hay frase esperada, clasificación lingüística, puntuación, corrección ni registro B24. Enviar añade texto sin evaluar. La apertura cuenta conservadoramente como ayuda para el intento B20 activo, sin crear intentos nuevos ni alterar los anteriores.

La ayuda solo aparece en el momento elegido y permite abrir **Consulta guiada local** B22, elegir ficha y ver explicación/fuentes; no envía automáticamente tu texto a la búsqueda. Las fichas respaldan identificación y presentaciones, no enseñan acuerdos de horarios/lugares. Se conserva supported/uncertain/abstain en el alcance propio de cada ficha; nunca evalúa la respuesta abierta. Sin ayuda oculta también la consulta al terminar. Abrir fuentes es voluntario, necesita conexión y usa URL fija en navegador; práctica y fichas son offline.

**Cancelar práctica**, Escape, cierre de diálogo o app descartan borrador, sesión y consulta. Cerrar sesión tras cuatro respuestas también descarta su texto; se avisa antes de empezar. No se guarda historial. La preferencia se elige por sesión y vuelve al defecto al abrir una nueva. Sin audio B23; abrirlo cancela recursos/referencia B13 previos mediante su API existente, sin cambiar reproductor/grabadora.

## Contrato técnico

`GuidedTurnPractice` contiene sesión con UUID, paso, fase WRITING/REVIEW/COMPLETED/CANCELLED, ayuda, propuesta y originales acotados a 2.000 caracteres por respuesta. Estado puro separado de UI/persistencia/IA. Las transiciones síncronas requieren clave de sesión/paso y fase válida; rechazan envíos duplicados/antiguos y no permiten quinto turno. Propuestas elegidas explícitamente, sin búsqueda léxica de respuestas, resumen generativo ni extracción de datos. `GuidedTurnPracticePanel` guarda estado solo con `remember`, dispone la consulta entre pasos y al cerrar; sin coroutines, sockets, callbacks de proveedor ni reproducción de turnos. No existen resultados asíncronos ni audio de B23 que queden en cola. Cancelación/reinicio de UI se verifica y rechazo de acciones antiguas se prueba técnicamente en dominio; esto no acredita cancelación audible ≤500 ms.

Entrada únicamente junto al catálogo B20 admitido y fijado por B22 (id/version/hash + aviso real de práctica personal). No se habilita mediante piloto en cuarentena o banco reservado. Android comparte código compilado pero no incorpora el catálogo personal B20 de producto; no se atribuye recorrido móvil.

## Procedencia, permisos y límites

Consignas españolas y lógica originales creadas por Codex (GPT-6, revisión del servicio no expuesta) para este encargo, versión `b23-guided-turns-1.0.0`, uso privado personal autorizado por el usuario. Sin profesional/revisor inventado, ejemplos eu nuevos publicados, copia de libros, modelos, nuevos recursos/dependencias ni permiso de redistribución supuesto. Las consignas son tareas comunicativas propuestas, no reglas lingüísticas contrastadas. B20 y el catálogo/fuentes/contraste/permisos B22 se reutilizan sin modificación; [fuentes B22](../prototipo_b07n/evidencias/b22/FUENTES.md). Respuestas de pruebas son sintéticas y no soluciones revisadas ni curso nuevo.

[Comandos y resultados](../prototipo_b07n/evidencias/b23/RESULTADOS.md), [checkpoint tras primer recorrido útil](../prototipo_b07n/evidencias/b23/REANUDAR.md). Mantener abiertos B06/B08.IA/G5/R12 y 57 pruebas físicas B13 NOT_RUN. Proveedor desconectado/recuperación por texto/reconexión: no aplicable en producto sin proveedor, pendiente para cascada real; ningún sustituto se presenta como prueba real. Sin piloto B20, B24, sincronización, rediseño, commit, push, PR ni merge.
