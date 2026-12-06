# B22 · Resultados y límites · 06/12/2026

Entrega del fallback solicitado: **Consulta guiada local** desde la lección B20, seis fichas originales preescritas, búsqueda sencilla español/euskera, ejemplos eu y fuentes por afirmación. Sin tutor generativo, modelos, cliente del gateway ni simulación docente. [Uso y contrato](../../../documentacion_tecnica/B22_CONSULTA_GUIADA.md), [correspondencia documental y permisos](FUENTES.md).

## Verificación local

Copia solicitada `C:\Users\USUARIO\Documents\Euskera\EUSKERA_PAQUETE_REVISADO_CODEX`, rama `p3/b22-tutor-citas-abstencion`; HEAD inicial exacto y final `6f9247b6f81b9eb12f722bf37ae0d404ae03164a`. `Get-Location`, `git branch --show-current`, `git status --short`, `git rev-parse HEAD`, `git merge-base --is-ancestor 6f9247b6f81b9eb12f722bf37ae0d404ae03164a HEAD`: ruta/rama correctas, árbol inicialmente limpio, ascendencia salida 0. No fetch, recrear rama, cambiar copia, commit, push, PR ni merge. [Estado local](ESTADO_LOCAL.json), [árbol con cambios](ARBOL_FINAL.txt), [hashes de implementación/evidencia de fuentes](INTEGRIDAD.json).

Sin cambios en originales B20, sus referencias/dossier/manifest, B09/B12, gateway, `WindowsUiSmoke.kt` o `PersonalPracticeWindowsCheck.kt`. Se conserva íntegro el smoke y su negativo controlado. Se añade el catálogo/UI B22, integración en `LessonPanel`, dos clases de pruebas, tarea Windows y documentación. Abrir la guía durante un ejercicio devuelve el intento a **Con ayudas**, sin modificar intentos anteriores.

## Primer recorrido útil y reanudación

**PASS Windows real**, `main` normal/catálogo B20 de producto, sin autoridad ni abridor falsos, perfil temporal: lección → Consultar una duda → `presentarme sin ni` → ficha variants supported, explicación española y tres ejemplos → abrir HABE página PDF 2 con el handler real. [Comando y log](PRIMER_RECORRIDO_WINDOWS.txt), [log del proceso](PRIMER_WINDOWS.log), [resultado](PRIMER_RESULTADO.txt). Checkpoint `2026-12-05T23:24:48.046216500Z` (06/12, 00:24 Europe/Madrid); [reanudación guardada inmediatamente después](REANUDAR.md), antes de ampliar las pruebas.

La observación posterior de la ventana Brave confirmó PDF cargado en **2 / 3**, URL `#page=2` y apartado §3.1 que respalda los modelos. [Observación directa y límite del visor PDF](OBSERVACION_WINDOWS.md). Abrir la fuente requiere conexión; buscar/leer fichas y B20 no.

## Regresión JVM

**202/202 PASS** por el lanzador JUnit directo existente, mismas clases/dependencias locales: 190 anteriores + 12 B22. Tiempo observado 147,227 s. Comando ejecutado desde `prototipo_b07n`:

```powershell
./evidencias/b22/run-checks.ps1 -Block All
```

[Log completo](FINAL.txt): la tarea JUnit termina `OK (202 tests)`. **Ese comando agregado no terminó con éxito global**: después falló una espera de UI del nuevo harness B22. Se conserva el log; no se atribuye PASS agregado. Se corrigió exclusivamente la espera de ausencia tras recomposición en `GuidedConsultationWindowsCheck`, y se repitió el bloque Windows completo. No cambió el producto después de esos 202 PASS. La batería nueva también pasó 12/12 por separado antes del primer recorrido útil.

Los 12 métodos cubren: equivalencia de búsqueda es/eu; citas concretas por afirmación; variante válida sin ni junto a evaluación B20 existente; orden/zera parciales y zera pendiente en B20; duda sin respaldo sin citas decorativas; cita que existe pero es irrelevante (tabla de izan para omisión de ni); afirmación alterada; fuente ausente/duplicada/cambiada de URL o página; material excluido con señuelos en reservado/claves/cuarentena/perfil; instrucciones adversarias como datos; URLs fijas sin texto de consulta; normalización de búsqueda con acentos/NFC/locale turco; límites de identidad/versión/hash/permiso.

El índice es una lista cerrada de originales, sin lector de esas carpetas. Los señuelos prueban ese aislamiento técnico y no que se haya auditado un corpus externo o abierto un banco reservado real. Las consultas de los tests son sintéticas, no del alumno.

## Aplicación Windows y smoke

```powershell
./evidencias/b22/run-checks.ps1 -Block Windows
```

**PASS, salida 0**, [log Windows](WINDOWS.txt). Ejecuta `:desktop:guidedConsultationWindows`, `:desktop:uiSmoke` y `:desktop:personalPracticeWindows` con perfiles temporales/JVMs reales. [Resultado B22](WINDOWS_B22_result.txt), [resultado smoke](WINDOWS_SMOKE_result.txt), [resultado B20](WINDOWS_B20_result.txt).

| Caso solicitado | Resultado observado |
|---|---|
| Duda B20 con explicación y fuente abrible | supported, variantes de presentación, español + ejemplos eu, HABE página PDF 2 abierta por handler del SO; carga del PDF comprobada aparte |
| Consulta equivalente español/euskera | `presentarme sin ni` / `ni gabe aurkez` ofrecen ficha variants; al elegirla, explicación idéntica |
| Variante válida | Omitir ni se explica como variante válida; B20 conserva `Xabi naiz` accepted y desconocidos pending |
| Respaldo parcial | `hitz ordena bakarra` → order uncertain; muestra el modelo respaldado y no acusa otros órdenes. zera uncertain, sin dictar incorrección |
| Sin respaldo | `subjuntivo hipotético remoto` → abstain, sin regla inventada ni fuente decorativa |
| Selección y cierre | Buscar solo presenta candidatos, exige elegir ficha; cerrar retira el campo y borra el estado transitorio |
| Ayudas y continuidad | Abrir guía cambia Sin ayudas a Con ayudas; después se responde Nahia en B20 con feedback respaldado |
| B20 normal/reapertura | Recorrido de producto en tres JVMs, variantes/pending, explicaciones y progreso conservado; no promoción de evidencia personal a competente |
| Smoke existente | Todas sus aserciones y detección del fallo controlado de tarjeta ausente se conservan; sin modificarlo |

**Incidencia histórica conservada:** durante el cierre de la sesión restore del smoke se imprime `connection is closed` en un refresco asíncrono de `ReviewPanel`, aunque los procesos/aserciones del harness terminan con el resultado esperado. Ya aparece el mismo stack en [B21 FINAL.txt, líneas alrededor de 218](../b21/FINAL.txt), con [extracto](INCIDENCIA_CIERRE_YA_EN_B21.txt). No afecta a la guía (no está disponible en ese fixture), no se suprime ni se corrige fuera del alcance B22; no se afirma cierre global sin incidencias ni G7/G8 completos. El fallo `REOPEN_CARD` de la sesión negativa final es deliberado y necesario para que el smoke pase.

## Gateway apagado y privacidad

No se arrancó el gateway en B22. `netstat -ano -p tcp` no mostró listener B21 en 8765 antes/después del primer recorrido y en la comprobación local; `Get-Process python,pythonw` no mostró procesos en esa comprobación. [Puerto](PUERTO_B21.txt), [estado](ESTADO_LOCAL.json). El sondeo de socket [10013](GATEWAY_APAGADO.txt) fue denegado por el entorno y **no** se usa como prueba de conexión rechazada. CIM no estaba disponible; no se extrae de ahí una conclusión de seguridad. La guía no tiene sockets ni referencia al gateway; B20/smoke y avisos offline se verificaron con él apagado. No se simula una respuesta de backend.

Consultas y selección solo en memoria de UI; sin guardarlas en BD, logs, ZIP ni transmitirlas. No se evalúan respuestas libres ni se añaden errores del alumno. La única salida externa voluntaria es la URL fija de la fuente por su botón; no concatena consulta/respuesta. No se indexan reservado, claves, cuarentena o datos del alumno. No se declara desconexión física ni borrado forense.

## Android

Comando del bloque separado:

```powershell
./evidencias/b22/run-checks.ps1 -Block Android
```

**PASS, salida 0**, `BUILD SUCCESSFUL in 3m 19s`: `assembleDebug`, `compileDebugAndroidTestKotlin` y `lintDebug`. [Log Android](ANDROID.txt), [informe lint](LINT_ANDROID.txt). APK/Kotlin de instrumentación/lint son comprobaciones técnicas distintas de ejecución Android/Moto, que permanece **NOT_RUN**. La unidad personal y el recorrido útil solicitado son Windows; no se atribuye por compilar un catálogo B20 o guía en uso real Android. Se conserva el aviso del entorno sobre inicialización de métricas sin acceso a `.android`; no impidió el build ni se cambian permisos. Lint conserva advertencias, no equivale a ausencia total de observaciones.

## Inspección visual adicional

Después de terminar las baterías se abrió `:desktop:run` con `EUSKERA_DATA_HOME=build/b22-visual-profile` para revisar visualmente la ficha. La primera inspección fue interrumpida por Escape y se detuvieron las acciones sobre ventanas. **Reanudada por autorización expresa posterior del usuario y completada PASS el 06/12/2026**: ventana normal JDK 25, practicar B20 → Consultar una duda → ficha sin ni. Se observan etiqueta de consulta guiada sin tutor IA, estado supported, explicación española legible, tres ejemplos eu, límite, localizador exacto, URL seleccionable y botón Abrir fuente. El botón abre Brave con HABE **página 2 / 3**, §3.1 y los patrones que respaldan la afirmación. Al volver a la app se ve la confirmación de entrega al navegador. Cierre normal por la X de esa ventana; perfil personal sin abrir. [Log del lanzamiento/cierre](VISUAL_WINDOWS.txt). Sin cambios de código ni repetición innecesaria de las baterías. Esto complementa los recorridos automatizados y no añade validación profesional.

## Incidencias de la ejecución y cobertura

- Primera batería nueva: una aserción comparaba por error todas las URLs del catálogo con el subconjunto de una ficha. Corregida para comparar instantáneas iguales antes/después de buscar; 12/12 y después 202/202 PASS. No fue un fallo de correspondencia del contenido.
- Primera apertura de navegador dentro del sandbox: FAIL con mensaje recuperable y URL copiable visibles. [Log](PRIMER_RECORRIDO_FALLO_APERTURA.txt), [diagnóstico](PRIMER_RECORRIDO_DIAGNOSTICO.txt). Mismo código fuera de esa restricción: PASS y PDF observado; sin cambiar ajustes del SO ni reemplazar el handler.
- Primer bloque All: espera de ausencia inmediatamente después de cerrar la guía, antes de recomposición. [Log preservado](ALL_FALLO_ESPERA_UI.txt). El harness nuevo espera ahora el estado de accesibilidad con plazo, sin sleeps fijos ni debilitar aserciones; Windows completo repetido PASS.
- Un intento Android simultáneo al bloque Windows agotó la espera del lock de caché Gradle. [Log](ANDROID_FALLO_CACHE_OCUPADA.txt). Se repite secuencialmente; no se borra el lock, cambia la caché ni se descargan dependencias.

Todo usa Kotlin/Compose/JDK/cachés ya disponibles, Gradle **offline**, sin instalar dependencias globales, pesos, drivers ni nuevos permisos. `git diff --check` forma parte del cierre. Los comandos de este expediente existen en el repositorio y las salidas fallidas se conservan.

**Validación lingüística:** contraste documental de los apartados exactos y síntesis originales, sin profesional externo ni dictamen inventado. No se ejecutó el banco reservado G2 de 200 casos ni G3 de 100 consultas anotadas; sin métricas de precisión/recall, evaluación humana, eficacia, aprendizaje o nivel. B04/B08.IA/G2/G3 siguen abiertos. R11 recibe el fallback guiado en B20, R13 no recibe corrección libre ni cobertura integral. Ninguna batería pequeña los cierra. Sin voz, conversación, sync, rediseño, cuatro semanas, commit, push, PR ni merge.
