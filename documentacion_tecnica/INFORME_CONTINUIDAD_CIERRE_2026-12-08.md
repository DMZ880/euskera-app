# Euskera: informe de continuidad y cierre efectivo

**Fecha de corte:** 8 de diciembre de 2026, zona Europe/Madrid.  
**Versión personal disponible:** 0.3.0.  
**Código local al iniciar este informe:** ac3bc01e9969457a9478c7f6bb320503b5852ad8, rama fix/experiencia-estudio-windows; árbol limpio.  
**Encargo:** mantener una línea de desarrollo que termine la aplicación y evite seguir produciendo infraestructura, código o documentación sin uso real.

Este informe actualiza el orden de ejecución del [plan del 7 de diciembre](INFORME_PLAN_DESARROLLO_2026-12-07.md), conserva sus requisitos y su matriz T01–T30 y registra el resultado del incremento D04/D05. No sustituye prestaciones pendientes por nombres nuevos ni vuelve a auditar todas las ramas. Las tareas futuras se presentan como trabajo pendiente, no como funciones disponibles.

## 1. Dictamen y decisión de trabajo

**Hay una aplicación personal utilizable para un catálogo muy pequeño. La aplicación completa solicitada todavía no está terminada.** El último incremento sí aporta un resultado real: una unidad nueva, vocabulario guardable, fuentes abribles y la corrección de un bloqueo de Repaso. Sin embargo, todavía faltan capacidades centrales: tutor real, corrección escrita libre dentro de categorías verificadas, conversación oral, transporte seguro PC–Moto y contenido suficiente para el itinerario.

El problema de continuidad es que cerrar piezas técnicas o añadir una lectura más puede consumir otra sesión sin acercar las capacidades ausentes a un uso efectivo. Las pruebas del núcleo son necesarias, pero su número no mide el porcentaje de producto terminado.

La decisión operativa de este informe es:

1. Conservar el núcleo, la interfaz y los contratos que ya funcionan.
2. Cerrar primero los riesgos inmediatos de datos y aceptación de la entrega.
3. Llevar las funciones ausentes a recorridos completos: entrada normal del usuario → componente real → resultado útil → error/cancelación → recuperación.
4. Limitar la ampliación inicial de contenido a una secuencia identificada; no encadenar nuevas lecturas para aplazar tutor, voz o sincronización.
5. Congelar cada candidato, probarlo, corregirlo y entregarlo antes de abrir otra línea.
6. Mantener todos los requisitos obligatorios abiertos hasta cumplirlos. Un bloqueo externo no autoriza a declararlos resueltos.

**Necesitar terminar exige reducir trabajo que no conduce al resultado, no rebajar silenciosamente lo que significa terminado.** No se promete una fecha completa sin haber ejecutado y medido los componentes que hoy faltan.

### Qué significa cada cierre

| Cierre | Qué permite afirmar | Qué no permite afirmar |
|---|---|---|
| Una tarea | Su recorrido real funciona, conserva datos y supera las comprobaciones pertinentes | Que todo el módulo o toda la aplicación estén terminados |
| Entrega personal estabilizada | El alcance declarado es abrible, utilizable, recuperable y aceptado en sus plataformas | Que tres o siete unidades constituyan el curso completo |
| Funciones principales conectadas | Tutor, voz y sync hacen trabajo real en sus alcances y plataformas probados | Que calidad lingüística, cobertura o rendimiento no medidos estén aprobados |
| Aplicación completa acordada | Requisitos obligatorios satisfechos, contenido suficiente según mapa y aceptación final superada | Acreditación oficial, eficacia demostrada en un día o experimentales no validados |

La meta educativa sigue siendo B1 funcional; B2 está condicionado al desempeño. R15 conserva su itinerario A1–B2 pendiente. Una reducción de alcance requiere una decisión explícita del usuario; este documento no la da por aprobada.

## 2. Base recuperada y comprobación actual

### 2.1 Qué se hizo desde el informe anterior

- D01: se identificó la base a900ec5 y la entrega personal, conservando el arreglo posterior del arranque Windows.
- D04: se dejó un [mapa de secuencia y cobertura por destreza](../contenido_personal_d05/SECUENCIA.md).
- D05: se creó e integró **Nombre y residencia**, nueve pasos, siete actividades y tres expresiones de vocabulario.
- Se añadió apertura de fuentes en las correcciones y se fijó el orden del catálogo B20 → D05 → B32.
- Se detectó un ANR al entrar en Repaso. La comprobación de archivos y huellas de las tarjetas se trasladó fuera del hilo de UI, manteniendo la admisión y su renovación.
- Se generaron EXE con runtime y APK personal 0.3.0, con hashes e inventario.
- El incremento está ahora incorporado al commit local ac3bc01. La frase «sin commit/push» del acta D05 describe el momento de aquella entrega; no es el estado local actual.

No se ha consultado GitHub para este informe. No se afirma que el commit esté subido, que una PR haya cambiado de estado o que una ejecución remota nueva haya pasado.

### 2.2 Qué se ha comprobado al redactar este informe

Esta revisión es documental y de integridad; **no vuelve a ejecutar las pruebas de la aplicación**.

| Comprobación actual | Resultado |
|---|---|
| HEAD y estado local inicial | ac3bc01; árbol limpio antes de redactar el informe |
| Snapshot de fuentes D05 | 55 archivos locales coinciden exactamente con las huellas guardadas |
| Correspondencia del snapshot con el commit actual | 42 archivos idénticos en bytes; 13 difieren solo en finales LF/CRLF de Git, sin otra diferencia de contenido |
| Inventario de entrega D05 | 211 archivos presentes, tamaños y SHA-256 coincidentes |
| Resumen lógico conservado | 263 casos, 0 fallos, 0 errores y 0 omitidos |
| Código de componentes pendientes | B21 sigue con SimulatedService; LanSync.enabled sigue en false; los selectores de copia ya existen en ambos hosts |

La comparación inicial de bytes con Git detectó los finales de línea; se comprobó expresamente que eran solo LF/CRLF. No se presentan esos 13 archivos como coincidencias binarias con el blob de Git. Las huellas de compilación siguen identificando los bytes locales probados.

Los hashes se encuentran en [FUENTES_COMPILACION.json](../prototipo_b07n/evidencias/d05/FUENTES_COMPILACION.json), [PAQUETES.json](../prototipo_b07n/evidencias/d05/PAQUETES.json) y [VERIFICACION_PAQUETES.json](../prototipo_b07n/evidencias/d05/VERIFICACION_PAQUETES.json).

### 2.3 Evidencia del candidato 0.3.0 que se reutiliza

| Área | Resultado registrado | Alcance real |
|---|---|---|
| Lógica | 263/263 PASS | Respuestas, admisión, tarjetas, repaso, eventos, migraciones, copias y regresión; no validación docente |
| Windows | Cuatro recorridos finales PASS | D05 en tres JVM, experiencia de estudio, B32 y smoke con negativo controlado |
| Android | Cuatro modos finales PASS | D05, continuación tras nuevo proceso, estudio, tarjeta/fecha y texto 200 %, sobre Activity real en perfil sintético |
| Compilación/lint | PASS; 0 errores, 4 advertencias y 5 hints | Compilar el APK de instrumentación no demuestra otras pruebas Android no ejecutadas |
| Contenido empaquetado | 97 archivos coincidentes en JAR y APK | 39 B20, 27 B32 y 31 D05; son archivos, no 97 ejercicios |
| EXE entregado | Apertura y navegación observadas | Perfil sintético; no aceptación limpia independiente ni uso sostenido |
| Moto, audio y lector hablado | NOT_RUN | No sustituibles por el emulador ni por nodos de accesibilidad |

El Android final se probó en AVD propio API36 x86_64, páginas de 4 KB y 4 GB de RAM. El entorno previo API36.1/16 KB sufrió ANR de sistema y terminaciones por LMKD. El PASS final no acepta ese entorno anterior ni demuestra rendimiento en el Moto.

Fuentes de los resultados: [acta D05](../prototipo_b07n/evidencias/d05/RESULTADOS.md), [lógica](../prototipo_b07n/evidencias/d05/LOGICA.json), [Windows/compilación](../prototipo_b07n/evidencias/d05/CANDIDATO_FINAL.txt), [regresión final](../prototipo_b07n/evidencias/d05/REGRESION_FINAL.txt) y cuatro registros Android enlazados en el acta.

## 3. Qué puede hacer el usuario y qué falta

| Capacidad | Disponible hoy | Falta para el encargo |
|---|---|---|
| Estudiar | Tres unidades personales, consignas, ejemplos, respuesta, explicación y continuidad | Una secuencia suficiente, escucha y producción más variadas |
| Corrección de actividad cerrada | Soluciones/variantes contrastadas; negativas justificadas; casos desconocidos pendientes | Cobertura mayor y validación lingüística pertinente |
| Escritura libre | Puede escribirse y conservarse según el flujo; D05 queda pendiente | Corrector real con categorías verificadas y derecho a impugnar |
| Vocabulario y repaso | Selección contextual, tarjeta, FSRS, valoración y fechas | Cobertura de contenido mayor y aceptación de volumen/dispositivos |
| Plan y progreso | Recomendaciones, historia, cobertura y límites | Datos suficientes, muestras nuevas y adaptación comprobada con un itinerario real |
| Consulta | Fichas locales con citas | Tutor que interprete una pregunta nueva y responda con respaldo real |
| Turnos escritos | Consignas preescritas y ayuda local | Interlocutor real que responda al significado del mensaje |
| Escuchar/grabarse | Infraestructura y controles de audio | Referencias educativas autorizadas integradas y aceptación física |
| Conversación oral | No está conectada | ASR, tutor/interlocutor y TTS reales con edición, cancelación y recuperación |
| Copias | Motor y selectores Windows/SAF implementados | Recorrido nativo, cancelación, actualización y fallos de almacenamiento aceptados |
| PC–Moto | Motor de convergencia local por eventos | Transporte seguro, identidad, cliente Android y prueba entre dos equipos |
| Entrega | Windows con runtime y APK debug personal | Aceptación limpia/física y procedimiento de actualización final |
| Nivel/eficacia | No se emite acreditación; límites visibles | Banco suficiente, revisión competente y evaluación diferida |

Las fichas, el simulador y el motor de eventos tuvieron utilidad técnica. **No se eliminan por llamarlos incompletos; tampoco cuentan como tutor, voz o sincronización funcionando.** El siguiente avance de esas áreas debe conectar componentes reales, no sumar otro fallback equivalente.

## 4. Estado actualizado del plan D01–D18

Estados: **cerrado en alcance** = cumple la tarea acotada; **parcial** = hay resultado pero falta aceptación o cobertura; **pendiente** = no consta cierre; **condicionado** = depende de recursos/evidencia externos identificables.

| Tarea anterior | Estado al corte | Continuación |
|---|---|---|
| D01 Baseline | Cerrado para 0.3.0 | Reutilizar ac3bc01 y sus huellas; revisar solo el delta siguiente |
| D02 Primer uso | Parcial | Falta observación sin ayuda y corregir los bloqueos que revele |
| D03 Visual, teclado y foco | Parcial | Hay recorridos y escala; faltan lector hablado y aceptación física completa |
| D04 Primera secuencia | Cerrado como mapa inicial | No confundir el mapa con unidades existentes ni con currículo suficiente |
| D05 Unidad nueva | Cerrado como práctica personal contrastada | D05 integrada y recorrida; sin dictamen profesional ni eficacia longitudinal |
| D06 Moto/audio/accesibilidad | Pendiente/condicionado a equipo y observación | Prueba física en el primer momento disponible; no aplazarla a la última entrega |
| D07 Copias nativas/actualización | Parcial | Motor probado y adaptadores presentes; falta aceptar los selectores y fallos reales |
| D08 Batería estricta | Parcial | Subconjunto final 0.3.0 PASS; no toda T01–T30 ni todos los equipos |
| D09 Entrega | Parcial | Archivos reales y huellas; falta aceptación global de la entrega personal |
| D10 Ampliación de catálogo | Parcial | Tres unidades; primera secuencia con cuatro huecos concretos |
| D11 Banco/plan/medición | Parcial | Motores presentes; banco competente y cobertura suficiente pendientes |
| D12 Datos/rendimiento | Parcial | Regresión de datos existente; faltan volumen, medición y sesión física |
| D13 Tutor/corrector real | Pendiente | Pasar de fichas/simulación a inferencia real y validación G2/G3 |
| D14 ASR/TTS reales | Pendiente | Licencias, ejecución local y G1/G4 |
| D15 Conversación real | Pendiente | Depende de D13/D14; G5 integrado |
| D16 Transporte PC–Moto | Pendiente | Reutilizar B26; completar canal/cliente seguro |
| D17 Aceptación educativa sostenida | Pendiente | Tareas nuevas, revisión y observación diferida |
| D18 Público/experimentales | Fuera del cierre personal inmediato | Mantener condiciones; no usarlos para retrasar lo obligatorio |

El cambio de prioridad es operativo: **D13–D16 no pueden seguir pospuestos indefinidamente detrás de D10.** Se abre una sola de esas tareas a la vez, con prueba real temprana y condición de parada.

## 5. Alcance que debe cerrarse

### 5.1 Requisitos funcionales

Esta tabla conserva el compromiso original. «Parcial» no significa aprobado.

| ID | Estado | Cierre verificable |
|---|---|---|
| R01 Windows/Android | Parcial | Abrir, instalar/actualizar y completar los recorridos ofertados en los equipos de destino |
| R02 Unidades completas | Parcial | Objetivo, input, explicación, práctica, producción, feedback y transferencia integrados |
| R03 Respuestas y variantes | Parcial | Repertorio contrastado; variantes válidas no rechazadas; desconocidos pendientes |
| R04 Audio/grabación | Parcial | Referencia permitida, audibilidad, captura, permisos, liberación y comparación útiles |
| R05 Vocabulario/errores | Parcial | Selección útil, acepción/contexto, historial y repasos conservados en el contenido previsto |
| R06 Adaptación | Parcial | Recomendación útil con poca/mucha evidencia, carga ajustable y razón verificable |
| R07 Copias | Parcial | Exportar/importar con selectores reales, repetir, cancelar, fallar y recuperar sin pérdida |
| R08 Procedencia/derechos | Parcial | Evidencia y acciones permitidas de cada artefacto incorporado; audiencias separadas |
| R09 Offline | Parcial | Estudio, repaso y copias locales utilizables sin PC/servicio/red; límites de funciones conectadas explícitos |
| R10 Autoevaluación | Parcial | Muestra, fecha, ayudas y cobertura; completar/recordar/transferir no se confunden con nivel |
| R11 Tutor con fuentes | Ausente como tutor real | Pregunta nueva → recuperación → inferencia → citas pertinentes/abstención, G2/G3 |
| R12 Conversación oral libre | Ausente | Voz → transcripción editable → respuesta contextual → audio, cancelación y G1/G4/G5 |
| R13 Corrección libre | Ausente como corrector general | Categorías y límites concretos; falsas correcciones y variantes medidas, G2 |
| R14 Sync PC–Moto | Parcial, sin transporte | Emparejar, autenticar, converger, desconectar/reintentar y revocar en dos equipos reales |
| R15 Itinerario A1–B2 | Incompleto | Mapa finito por objetivos/destrezas, material admitido y tareas nuevas suficientes; B2 condicionado |
| R16 Diagnóstico fonético | Experimental, NO-GO | Mantener sin score; solo reabrir con condiciones B30/G6 cumplidas |
| R17 Streaming/interrupción | Experimental | Después de turnos estables; medición propia de cancelación/eco/colas |
| R18 IA autónoma en Moto | Experimental | Hardware, calidad eu, memoria/temperatura y latencia verificadas; no necesaria para estudio offline |
| R19 Nivel integral automático | Experimental | Banco nuevo por destreza y validación competente; no inferirlo de tarjetas |
| R20 Generación/noticias | Experimental | Derechos, revisión y admisión de cada artefacto; no publicar salida IA automáticamente |

Los experimentales conservan sus condiciones originales. Este informe no los convierte en requisitos inmediatos ni declara que se hayan descartado por decisión nueva.

### 5.2 Requisitos no funcionales

| ID | Lo que falta aceptar | Evidencia de cierre |
|---|---|---|
| NF01 Coste | Dependencias reales al conectar IA | Sin API/servidor contratado esencial; cuenta y nube no obligatorias |
| NF02 Integridad | Nativos, fallos y actualizaciones | Misma historia/estado lógico; importación idempotente y rollback |
| NF03 Privacidad | Micro, borrado, copias/logs y cliente real | Recursos cerrados, voz no exportada por defecto, sin secretos/respuestas en logs |
| NF04 Rendimiento | Volumen y equipos objetivo | p50/p95 y memoria con tamaño/condiciones; contrastar meta propuesta de UI p95 ≤200 ms |
| NF05 Accesibilidad | Teclado, lector hablado y Moto | Completar tareas, foco lógico, feedback y controles accesibles al 200 % |
| NF06 Trazabilidad IA | No hay inferencia real integrada | Modelo/hash, configuración, prompt/fuentes y resultado vinculados sin datos innecesarios |
| NF07 Voz | Calidad y tiempos de extremo a extremo | G1/G4/G5 por separado e integrados; no extrapolar desde otros idiomas |
| NF08 Mantenibilidad | Mantener separación al conectar funciones | Reutilización de puertos y adaptadores; ninguna regla lingüística nueva escondida en UI |
| NF09 Actualización | Nuevos paquetes/modelos y perfiles anteriores | Versiones explícitas y progreso legible sin reinterpretar historia |
| NF10 Instalación | Windows limpio/Moto y firma | Paquete correcto, runtime/permisos pertinentes y actualización conservadora |

Los umbrales de G1–G8 y NF04 siguen siendo los criterios propuestos documentados, no métricas ya obtenidas ni normas oficiales. No se rebajan para lograr un PASS.

## 6. Sistema obligatorio de trabajo efectivo

Estas reglas ejecutan la prioridad expresada por el usuario en este encargo. Deben acompañar cada sesión de desarrollo posterior.

### 6.1 Una tarea activa, un resultado de usuario

Antes de editar, completar esta ficha breve en el registro del bloque:

~~~text
ID / requisitos / base:
Al terminar, el usuario podrá:
Entrada desde la aplicación normal:
Qué implementación existente se reutiliza:
Dependencia externa real, si existe:
Prueba de aceptación y evidencia esperada:
Qué conserva del perfil anterior:
Condición de cierre o bloqueo:
~~~

«Crear interfaz X», «implementar contrato Y», «preparar futura integración» o «añadir pruebas» no son por sí solos resultados de usuario. Pueden ser subtareas de un recorrido concreto, con integración en el mismo bloque o una dependencia siguiente explícita e inmediata.

No abrir tutor, voz, sync y otro rediseño al mismo tiempo. Los nombres de funciones del trabajo no implican contratar personas ni delegar a otros agentes.

### 6.2 Qué trabajo no se admite como avance terminado

- Contratos nuevos cuando los existentes ya permiten conectar la función.
- Adaptadores que solo devuelven un texto fijo, simulated=true o un error de no implementado, presentados como prestación completa.
- Botones o pantallas futuras que no llevan a una operación útil.
- Otro buscador de fichas descrito como tutor generativo.
- Otra secuencia de consignas descrita como conversación.
- Un transporte que evita autenticación o solo une dos repositorios en memoria descrito como PC–Moto.
- Un JSON creado, pero no admitido, visible y recorrible desde el catálogo normal.
- Tests que verifican únicamente el mock construido para el propio test.
- Refactorizaciones extensas sin fallo observado o simplificación necesaria para la tarea activa.
- Rehacer revisiones generales de ramas, frameworks o modelos sin una pregunta concreta nueva.

Los dobles de prueba siguen siendo útiles para fallos deterministas. Se separan de la evidencia de componente real; no se usa el mock para aceptar la prestación.

### 6.3 Ciclo de implementación

1. **Revisar el delta y reproducir.** Usar este informe, el estado Git y el último resultado; no releer todo el historial.
2. **Hacer pronto la prueba que puede invalidar el enfoque.** Cargar el candidato real, abrir el selector real o conectar el segundo equipo antes de construir otra capa.
3. **Implementar el recorrido mínimo completo.** Incluye estado ocupado, error/cancelación, retorno y conservación de datos pertinentes.
4. **Probar durante el cambio.** Primero el caso afectado; después regresión proporcional. No esperar al final de la sesión para usar la pantalla.
5. **Corregir el fallo antes de ampliar.** No rebajar una aserción o cambiar la etiqueta de la función para cerrar.
6. **Empaquetar y comprobar lo entregado.** No aceptar solo el código ejecutado desde el IDE.
7. **Registrar el delta.** Qué puede hacer ahora, prueba, límites, paquete y siguiente acción. Un resumen breve enlaza la evidencia; no se copia otra vez el informe entero.

Un contrato preparatorio necesario puede quedar como trabajo en curso. No se entrega como hito terminado hasta usarlo en el recorrido previsto.

### 6.4 Límites de investigación y repetición

Son límites de inversión propuestos para controlar el trabajo, no estimaciones de duración total:

| Situación | Límite operativo | Acción al alcanzarlo |
|---|---|---|
| Reanudación ordinaria | 20–30 min para delta, paquete y dependencia | Pasar a la tarea concreta; no reauditar el repositorio completo |
| Duda de implementación | 30–45 min de investigación enfocada | Elegir/reproducir con evidencia o nombrar el impedimento exacto |
| Candidato IA/audio | Primera prueba real temprana; checkpoint en la primera sesión | Mostrar entrada/salida real o causa verificable de bloqueo, antes de ampliar wrappers |
| Cambio de candidato | Uno principal y una alternativa justificada | Si ambos fallan, registrar por qué y decidir con datos; no recorrer modelos indefinidamente |
| Fallo de entorno repetido | Tras dos reproducciones con la misma causa, cambiar una variable justificada | Preservar el fallo y declarar el entorno aceptado; no aumentar timeouts sin diagnóstico |
| Dos bloques sin resultado utilizable | Revisión obligatoria de tamaño/dependencia | Dividir el recorrido o resolver la dependencia; no abrir otra línea temática |

No se detiene una tarea mientras todavía exista una acción útil autorizada. Un límite de investigación tampoco autoriza a abandonar una implementación viable por comodidad.

### 6.5 Reglas de pruebas y documentación

- Reutilizar las 263 pruebas y los recorridos que correspondan; añadir pruebas por riesgos nuevos.
- No ejecutar toda la batería después de cada corrección de texto o documento.
- Sí ejecutar la regresión pertinente tras cambiar datos, admisión, UI, transporte o componentes reales.
- Correr la aceptación final sobre un candidato identificado, una vez estabilizado; repetir lo afectado por fallos/cambios posteriores.
- No contar compilación como ejecución, nodos de accesibilidad como escucha del lector ni hash como utilidad pedagógica.
- Mantener PASS/FAIL/BLOCKED/NOT_RUN por plataforma y caso. «Pendiente» no equivale a «probado sin problemas».
- Ampliar el acta del bloque y enlazarla desde requisitos/backlog/handoff cuando cambie el estado. Evitar otro plan general salvo petición expresa o cambio material.
- No borrar los fallos históricos ni volverlos PASS retrospectivamente.

## 7. Línea de desarrollo hasta el cierre

Las tareas C01–C12 refinan D06–D17; no los sustituyen por un proyecto nuevo. Se ejecutan en orden de dependencia, con una sola activa. Si falta un dispositivo/recurso, se conserva su gate abierto y se avanza a la primera tarea independiente.

| ID / orden | Resultado que debe obtener el usuario | Reutilización y cambio concreto | Aceptación / siguiente dependencia |
|---|---|---|---|
| C01 · siguiente | Exportar, cancelar, importar dos veces y actualizar sin perder su trabajo | FilePort, selectores existentes, ProductBackup, SQLite4/ZIP2; arreglar el fallo que se reproduzca, sin crear otro motor | T13–T15 en perfil sintético; comparar historia, tarjetas, fechas, notas, borrados y continuidad tras reabrir. Libera cierre de datos |
| C02 · iniciar pronto cuando haya equipo | Usar estudio, teclado, lector y audio real en Windows/Moto | UI y audio actuales, referencia permitida y matriz B13; no otro rediseño | T01/T02/T17–T23 por ruta real; 20 min Moto; disponibilidad de equipo anotada desde el inicio. Casos no ejecutados abiertos |
| C03 · primer avance de tutor | Formular una pregunta nueva y recibir una salida de un modelo real en el PC, con fuente recuperada y error/cancelación manejados | Puertos existentes y B21; seleccionar un candidato permitido y conectar ejecución real, conservando el simulador solo como test | Prueba técnica end to end desde la UI normal. Registrar modelo/runtime/hash/recursos; no llamarlo tutor educativo aceptado todavía. Desbloquea C04 |
| C04 · tutor y escritura | Preguntar sobre contenido autorizado y obtener explicación/corrección fundamentada o abstención | Recuperación existente, fuentes admitidas y adaptador real C03; declarar categorías soportadas | G2/G3, frases correctas/variantes/errores/fuera de cobertura, citas pertinentes e impugnación. Sin referencias competentes, gate abierto; no fabricar aprobación |
| C05 · voz por componentes | Dictar, revisar transcripción y escuchar síntesis real identificada | Audio actual y puertos ASR/TTS; candidato permitido por componente, sin streaming ni CAPT | G1/G4, silencio/ruido/texto L2/números; memoria y tiempos medidos. Texto editable y modo sin servicio. Desbloquea C06 |
| C06 · conversación real | Mantener intercambio oral contextual y detenerlo sin respuestas viejas | Integrar C04/C05; estados/turn_id existentes cuando sean adecuados; modos de corrección ya definidos | G5, contexto, 10 turnos como prueba temprana y protocolo completo para aceptar; cancelación y servicio caído. Diez turnos solos no cierran G5 |
| C07 · canal seguro PC–Moto | Emparejar/revocar y sincronizar progreso real sin duplicar ni resucitar borrados | B26, identidad/TLS/pinning y cliente/almacén Android; no rehacer el motor de eventos | T29/G7 en dos equipos, cortes/duplicados/conflictos/revocación. No activar LAN insegura como solución provisional |
| C08 · capacidades conectadas en Android | Usar desde el Moto las funciones PC ofertadas y seguir estudiando si PC cae | Reutilizar canal autenticado C07 cuando proceda; cliente real de tutor/voz, sin prometer inferencia móvil autónoma | Mismos casos de C04/C06 en Android, timeouts/reconexión/credenciales; audio local y UI no bloqueados |
| C09 · contenido suficiente y finito | Seguir una progresión con lectura, escucha, escritura, oral e interacción y tareas nuevas | Cerrar los cuatro huecos de primera secuencia; después lotes de cobertura acordes a R15, sin nuevos motores | Sección 8: mapa finito antes de autoría, admisión/recorrido por unidad y revisión de huecos por destreza |
| C10 · plan/evaluación con datos útiles | Recibir una recomendación explicable y comprobar avance con muestras nuevas | B17/B18/B19/FSRS; no otra puntuación global ni nivel por tarjetas | Cobertura, ayudas y pendientes correctos; banco reservado con autoridad real; T12/T30 y observación diferida |
| C11 · estabilidad del conjunto | Trabajar con su perfil representativo sin pérdida, bloqueo ni exposición | Núcleo probado, perfil sintético de volumen declarado, dispositivos y paquete candidato | T14–T24, privacidad, fallo de espacio aislado, offline y p50/p95; corregir mayores antes de liberar |
| C12 · entrega y cierre | Instalar/actualizar/abrir la versión final y completar sus prestaciones declaradas | Empaquetado actual, inventario, guía y migraciones existentes | Toda la matriz aplicable sobre el paquete final, cero críticos/mayores abiertos, requisitos trazados; acta de cierre |

### 7.1 Dónde tocar el código

| Trabajo | Punto de partida |
|---|---|
| Copias nativas | desktop/Main.kt y androidApp/MainActivity.kt; Backup.kt y ProductBackup.kt |
| Origen/tarjetas/repaso | Vocabulary.kt, LessonPanel.kt y ReviewPanel.kt; no volver a hacer I/O durante composición |
| Tutor y turnos | Puertos de dominio, B21 y flujos B22/B23; la política y el runtime no deben quedar dentro de componentes visuales |
| Voz | AudioPanel.kt, AudioSession y adaptadores de plataforma; registrar/leer/generar son operaciones distintas |
| Sync | EventSync.kt y documentación B26; LanSync continúa deshabilitado hasta conectar/verificar el canal seguro |
| Contenido | PersonalPracticePackages.kt, recursos personal-practice y dossiers de cada paquete |
| Plan/progreso | PlanPanel.kt, ProgressPanel.kt y motores B17–B19 existentes |
| Regresión | desktop/src/test e instrumentación Android; extender recorridos del main/Activity normales |

Rutas relativas a prototipo_b07n y al paquete eu/euskera/prototype cuando se indica un nombre de archivo. Antes de editar, localizar la implementación exacta con rg; no crear un archivo paralelo solo porque el nombre no coincida.

### 7.2 Cómo arrancar la siguiente sesión

1. Leer este informe, HANDOFF y el último acta. Comprobar solo el delta desde ac3bc01.
2. Mantener el trabajo ya guardado; no resetear la rama ni regenerar paquetes anteriores sin necesidad.
3. Identificar si hay Moto/lector/referencia de audio disponibles. La ausencia bloquea solo las pruebas que los necesitan.
4. Empezar **C01: copia nativa y actualización**, con un perfil sintético representativo de tres unidades, tarjeta valorada, notas, error confirmado/retractado y progreso guardado. No usar el perfil personal como banco de fallos.
5. Accionar el selector real antes de escribir cambios; puede faltar aceptación, no implementación.
6. Corregir solo el fallo reproducido, comprobar reapertura y dejar evidencia.
7. Ejecutar C02 cuando sea posible; si su dependencia externa no está disponible, seguir C03. No responder con otro informe general.

No se solicita una aprobación nueva para lo reversible que ya esté dentro del encargo de desarrollo. Intervención del usuario solo ante un recurso/dato/acción externa indispensable o cambio material de alcance.

## 8. Contenido: limitar la primera secuencia y cerrar R15 con criterio

### 8.1 Primera secuencia con frontera explícita

La secuencia inicial termina en **siete unidades**, si se mantienen B20/D05/B32 y se incorporan los cuatro huecos actuales. Es una frontera de trabajo propuesta para este primer lote, no un número que acredite A1.

| Unidad | Estado | Resultado comunicativo / diferencia necesaria |
|---|---|---|
| B20 Presentación/identificación | Disponible | Identificar hablantes y presentarse |
| D05 Nombre y residencia | Disponible | Preguntar esos datos y extraerlos de un diálogo nuevo |
| Lugares y servicio | Por crear | Localizar un servicio y resolver una necesidad cotidiana con información nueva |
| Números y horas | Por crear | Leer/expresar la información necesaria antes de horarios; no repetir una identificación de nombres |
| B32 Autobús/avisos | Disponible | Decidir un trayecto con horario, excepción y parada nuevos |
| Compra y petición | Por crear | Pedir algo y resolver una condición práctica; no solo sustituir vocabulario en un molde |
| Rutinas y planes | Por crear | Comprender/expresar una rutina y acordar un plan sencillo |

No añadir una octava unidad de la misma clase para posponer C03–C08. Las cuatro nuevas se admiten una por una y tienen que ampliar una función comunicativa o destreza concreta.

**Límite esencial:** siete unidades escritas tampoco resuelven escucha, oral o interacción. Integrar input permitido y actividades reales de esas destrezas donde corresponda; si falta el recurso, el hueco queda visible. Un enlace externo o pedir «habla» sin captura/actividad útil no cuenta como contenido integrado.

### 8.2 Cerrar el alcance de autoría antes de ampliarlo

Antes del lote posterior, convertir el mapa de [PEDAGOGY](PEDAGOGY.md) en una tabla finita de cobertura R15:

~~~text
Objetivo/descriptores de referencia:
Tramo propuesto y prerrequisitos:
Unidad/actividad que lo cubre:
Lectura / escucha / escritura / oral / interacción:
Input y derechos por artefacto:
Práctica y tarea nueva independiente:
Soluciones/variantes o rúbrica:
Estado de contraste y revisor real:
Recorrido en Windows/Android:
Hueco pendiente / condición para cerrarlo:
~~~

El inventario se fija para una entrega. Añadir un objetivo después requiere justificar su necesidad o sustituir otro; no desplazar continuamente el final. El número de unidades se deriva de la cobertura y de lo que ya existe, no de una cuota arbitraria de JSON.

La progresión ya planteada sirve de base: inicio/presentación/necesidades; rutinas/experiencias/peticiones A2; narración/problemas/justificación/cooperación B1; argumentación/perspectivas/matiz B2 condicionado. El documento no asigna oficialmente esos niveles ni declara que esta lista agote HEOC. El mapeo exacto debe contrastarse con el marco de referencia antes de afirmar suficiencia curricular.

### 8.3 Admisión de cada unidad

Reutilizar la ficha editorial del informe anterior: objetivo, prerrequisitos, explicación, input autorizado, práctica, producción, feedback, variantes, negativos justificados, vocabulario y transferencia.

Cada actividad tiene fuente o evidencia suficiente para lo que afirma. No es obligatorio acumular fuentes por cantidad; sí resolver discrepancias y respaldar respuestas y variantes. Todo lo no contrastado queda pendiente.

La vía source_checked_personal conserva autoría/generación y límites, acciones permitidas y hashes por artefacto. No inventa revisor profesional ni aprueba bancos reservados. Un paquete incompleto no entra en el catálogo, pero no detiene la conexión de otra capacidad independiente.

No hacer OCR masivo de libros ni copiar un curso entero como prerrequisito. Aprovechar el material contrastado y seleccionar el recurso concreto que necesita la actividad. No modificar originales PDF/audio.

### 8.4 Cierre educativo

R15 no se cierra por completar siete unidades ni por enseñar una barra de progreso. Hace falta cobertura explícita del alcance, tareas nuevas por destreza, revisión pertinente y límites visibles.

Separar entrega de software, aceptación de contenidos y evidencia longitudinal. El piloto de cuatro semanas no puede acelerarse llamando «diferida» a una repetición inmediata. Puede mantenerse una versión útil durante esa observación, con la aceptación educativa correspondiente aún abierta.

## 9. Tutor, voz y sync: pasar de infraestructura a resultado

### 9.1 Tutor y corrección

No iniciar otra comparación general de modelos. Revisar candidatos ya documentados, recursos existentes y licencias vigentes cuando se vaya a ejecutar el ensayo; elegir uno principal para una pregunta concreta.

Primera prueba invalidante: pregunta nueva sobre contenido permitido → fragmentos recuperados → salida real → cita comprobable. Después, conectar desde la pantalla normal y probar fuera de cobertura, cancelación y fallo. Sin esa salida real no hay razón para ampliar orquestadores.

G2/G3 requieren referencias y evaluación pertinentes. La plausibilidad de una explicación o que la URL exista no demuestran respaldo. Una alternativa válida corregida injustamente es un fallo. El corrector debe declarar las categorías que soporta y abstenerse del resto; un corrector acotado no se describe como general.

Si falta evaluación competente, se registra esa dependencia de calidad. Puede completarse la integración técnica experimental, debidamente identificada y sin atribuir notas, mientras el gate educativo sigue abierto. No usar otro LLM como único juez ni generar aprobaciones ficticias para cerrar.

### 9.2 Voz

Aceptar ASR y TTS por separado antes de acoplarlos. Preservar texto editable, silencio, rechazo de entrada inválida, cancelación y cierre de recursos.

La transcripción no diagnostica pronunciación. La voz sintética debe identificarse como tal; disponer de un archivo ONNX no acredita frontend, licencia ni calidad eu. Una referencia humana tampoco se incorpora sin revisar sus derechos y función educativa.

Después, conversación por turnos: escuchar → transcribir → confirmar/editar si procede → responder → sintetizar. Medir tiempos por etapa y total; probar servicio caído y respuesta tardía. Streaming, dúplex y CAPT no son el siguiente paso.

### 9.3 PC–Moto

El motor B26 ya existe. La siguiente tarea no es recrear convergencia en fixtures, sino conectar identidad, canal autenticado, cliente Android y almacenamiento seguro.

Mantener LAN deshabilitada hasta cumplir las condiciones correspondientes. Probar dos equipos con datos sintéticos, cortes, reintentos, borrado y revocación. Una copia ZIP movida manualmente es útil como copia; no sustituye sincronización.

Reutilizar el canal seguro para servicios de tutor/voz cuando encaje, con permisos y operaciones diferenciados. No diseñar canales inseguros separados para adelantar artificialmente C08.

### 9.4 Cuándo hace falta una decisión externa

| Dependencia | Qué preparar antes de pedir intervención | Qué puede seguir mientras falta |
|---|---|---|
| Moto/acceso físico | Paquete y caso exacto, copia previa y pasos breves | Copias Windows, integración PC, contenido |
| Modelo/runtime no disponible | Candidato, artefactos/licencias, tamaño, recursos y ensayo concreto | Integración con adaptadores existentes y otras tareas independientes; sin fingir inferencia |
| Revisión competente/corpus | Banco, rúbrica, casos y categorías; no una petición vaga de «validar todo» | Integración técnica y contenido personal contrastado permitido, sin cerrar gate profesional |
| Derechos de voz/texto | Artefacto exacto y acción que se quiere hacer | Seleccionar otra referencia permitida o continuar tareas sin ese medio |
| Imposibilidad de cumplir alcance/plazo | Fallo reproducido, alternativas y efecto sobre requisitos | Primera tarea independiente; no omitir el requisito sin decisión |

Estas dependencias no se vuelven preguntas preventivas. Primero se agotan las fuentes, herramientas y autorizaciones existentes. Cualquier descarga grande o instalación global se trata según las instrucciones aplicables, sin repetir permisos ya concedidos.

## 10. Prueba estricta y trazabilidad de aceptación

La [matriz T01–T30 anterior](INFORME_PLAN_DESARROLLO_2026-12-07.md#102-matriz-de-aceptación) se conserva. No se crean treinta tests paralelos solo para cambiar sus nombres. Este es el punto de entrada actualizado:

| Casos | Estado al corte | Acción exigida |
|---|---|---|
| T01–T03 Instalación, primer uso y catálogo | Parcial | Abrir paquete actual; persona sin guía cuando sea posible; Windows limpio/Moto |
| T04–T10 Actividad, ayuda, borrador, tarjeta y continuidad | Subconjuntos Windows/emulador PASS | Conservar pruebas; repetir lo afectado por cada cambio y aceptar físicamente lo que falta |
| T11–T12 Error/plan/progreso | Evidencia histórica de mecanismos; sin nueva aceptación integral D05 | Revisar delta y ejecutar recorrido al modificar esas áreas; no trasladar todos los PASS antiguos sin alcance |
| T13–T15 Copias, fallos y actualización | Lógica probada; aceptación nativa parcial | C01 con selectores, cancelación, doble importación, reapertura y fallos aislados |
| T16 Offline/servicio caído | Diseño y evidencia parcial | Desconexión observada sobre el candidato; repetir al conectar servicios |
| T17–T19 Audio, permisos y ciclo de vida | Física pendiente | Matriz B13 por ruta/dispositivo; señales sintéticas no bastan |
| T20–T21 Accesibilidad/escala | Escala y controles parcialmente probados | Lector hablado, teclado, orientación/teclado móvil y tarea terminable |
| T22–T24 Moto, privacidad y rendimiento | Pendiente de aceptación completa | Sesión real, volumen declarado, borrado y medidas p50/p95 |
| T25–T26 Paquete/negativo | Evidencia final D05 disponible | Ejecutar de nuevo sobre la entrega final cuando cambie el candidato |
| T27 Tutor/corrector | No disponible como producto real | C03/C04 y G2/G3; sin inferencia no hay PASS |
| T28 Voz | No disponible como conversación real | C05/C06 y G1/G4/G5 |
| T29 Sync | Sin transporte | C07/C08 en dos equipos |
| T30 Transferencia diferida | Pendiente | Tareas nuevas y observación longitudinal; no sustituir por CI |

Cada registro debe incluir: caso/requisito, commit o snapshot, hash del paquete, SO/equipo, perfil, fecha/observador, pasos, esperado, observado, estado, evidencia y defecto asociado.

Severidad: crítico si hay pérdida/corrupción/exposición o uso imposible; mayor si se rompe una tarea esencial o aparece corrección educativa gravemente falsa; menor si está acotado y hay alternativa clara. Un botón oculto que impide continuar es mayor por su efecto.

No aceptar una entrega con críticos o mayores abiertos en su alcance declarado. Tampoco ocultar funciones ausentes: están pendientes de requisito aunque no se clasifiquen como bug.

### Comandos existentes

Desde prototipo_b07n, para los bloques correspondientes:

~~~powershell
./evidencias/d05/run-checks.ps1 -Block Logic
./evidencias/d05/run-checks.ps1 -Block Windows
./evidencias/d05/run-checks.ps1 -Block Android
# Solo con un emulador de prueba explícito y ya arrancado:
./evidencias/d05/run-checks.ps1 -Block Emulator -AndroidSerial emulator-5560
./evidencias/d05/run-checks.ps1 -Block Package
python evidencias/d05/audit-delivery.py
~~~

El script Emulator instala y limpia exclusivamente .uxtest en el serial de emulador indicado; no sirve para aceptar un Moto ni debe adaptarse sin control para borrar un perfil físico. Su compilación se puede preparar antes de arrancar la VM para evitar competencia de memoria.

Package reemplaza la imagen de programa de Personal-0.3.0 y recalcula su inventario. No ejecutarlo sobre un candidato distinto sin registrar la nueva identidad. El acta D05 explica el AVD propio y los comandos de captura. Nuevas capacidades requerirán extender pruebas pertinentes; no se inventan aquí comandos que todavía no existen.

## 11. Plan de ejecución y control del plazo

La fecha del plan anterior era el **8 de diciembre de 2026 por la tarde**. No debe arrastrarse «mañana» a cada conversación ni reiniciar la promesa al cambiar de chat.

Con la evidencia actual no existe base para garantizar que tutor, voz, sync, curso y aceptación completa caben en esa fecha. Tampoco se ha medido una velocidad de desarrollo que permita dar un total de horas fiable.

La planificación se controla por resultados:

| Ventana de trabajo | Salida obligatoria | Qué impide darla por cerrada |
|---|---|---|
| Próximo bloque | C01: copia/recuperación nativa utilizable o fallo corregido y repetido | Solo ejecutar el test del motor sin abrir el selector |
| Primer momento con equipos | C02: acta física y corrección de bloqueos | Compilar o usar un emulador como sustituto del Moto |
| Siguiente capacidad ausente | C03: inferencia real desde UI y fallo/cancelación | Otro wrapper o respuesta fija |
| Bloques siguientes | C04 → C05 → C06, con pruebas reales y gates separados | Seguir ampliando catálogo sin tocar estas capacidades |
| Integración entre equipos | C07 → C08 | Convergencia local presentada como red o servicio inseguro |
| Cobertura y cierre | C09/C10, C11 y C12 | Cambiar continuamente el alcance o dejar aceptación para un último día |

C09 puede aportar una unidad necesaria para una tarea activa, pero no desplaza repetidamente la línea principal. C02 y el material permitido se aprovechan en cuanto estén disponibles, sin abrir dos desarrollos simultáneos.

Al cerrar cada sesión, registrar resultado conseguido, bloqueos que realmente quedan, primer trabajo siguiente y desvío material. No anunciar porcentajes por cantidad de commits, tests o archivos. Si hace falta cambiar un plazo, hacerlo cuando aparece la dependencia, con alcance y alternativa concretos.

## 12. Criterios de terminado y acta final

### 12.1 Para aceptar una tarea Cxx

Debe cumplir todos estos puntos aplicables:

- Entrada accesible desde la aplicación normal.
- Componente real cuando la tarea lo requiere; dobles de prueba identificados.
- Resultado útil, explicación/estado y límites comprensibles.
- Error, cancelación y recuperación sin pérdida pertinente.
- Reapertura y compatibilidad del perfil cuando hay persistencia.
- Prueba proporcionada al riesgo, sobre la plataforma afectada.
- Contenido/modelos/medios permitidos y trazados.
- Paquete o versión identificable y evidencia enlazada.

Si falta algo, la tarea sigue parcial. No se cierra por «código implementado».

### 12.2 Para cerrar la aplicación acordada

1. R01–R15 y NF01–NF10 trazados a recorridos, contenido y evidencia; cualquier alcance condicionado explícito y sin cambios silenciosos.
2. Tutor/corrector y conversación realmente conectados en las plataformas ofertadas, con sus límites y gates pertinentes.
3. PC–Moto real con identidad y canal seguro, no solo el motor por eventos.
4. Cobertura de contenido R15 establecida y verificada; cinco destrezas sin huecos escondidos en enlaces.
5. Instalación/actualización/copia/restauración aceptadas en Windows/Moto con perfil representativo.
6. Privacidad, accesibilidad, offline y rendimiento contrastados en condiciones registradas.
7. Matriz aplicable del candidato final ejecutada, cero críticos/mayores abiertos y menores descritos con impacto.
8. Inventario/hash, guía de uso, recuperación y mantenimiento; commit y paquete identificados.
9. Experimentales claramente separados según su condición original; sin score fonético no validado ni nivel oficial.
10. Aceptación educativa diferida con estado real; no afirmar eficacia demostrada antes de observarla.

Si una obligación sigue ausente o bloqueada, el acta debe decir **entrega parcial con pendientes**. No basta con poner esa advertencia: el siguiente bloque debe seguir intentando cerrar el requisito, no normalizar la parcialidad como final permanente.

### 12.3 Qué entregar en cada bloque

Un paquete abrible o una corrección visible, un resultado breve, evidencia pertinente, identidad del código y lista corta de pendientes. Si el bloque era una prueba técnica que decide viabilidad, entregar entrada/salida real y la decisión que desbloquea el siguiente paso; no solo un documento de intención.

Guardar localmente todo el trabajo. Antes de operaciones Git, revisar el estado y respetar las instrucciones/autorizaciones de esa sesión. Este encargo de informe no hace commit, push ni cambios de PR.

## 13. Riesgos y respuestas que mantienen el avance

| Riesgo | Señal que lo detecta | Respuesta |
|---|---|---|
| Seguir fabricando infraestructura | Nuevos puertos/simuladores, misma experiencia de usuario | Reutilizar y conectar el componente real en la tarea activa |
| Encadenar contenido sin funciones | Otra unidad escrita mientras tutor/voz/sync siguen sin prueba real | Cerrar la frontera del primer lote y volver a C03–C08 |
| Pruebas que consumen toda la sesión | Repetición global sin cambios ni dudas nuevas | Test del caso, regresión pertinente y aceptación final estabilizada |
| Fallo del entorno confundido con producto | System UI/LMKD o loopback bloqueado | Preservar diagnóstico, variar una condición y declarar límites; no esconder fallos propios |
| Congelación por Moto/revisor/modelo | Se termina la sesión sin trabajar ninguna tarea independiente | Nombrar dependencia exacta y avanzar a la primera tarea no dependiente |
| Presión por terminar produce falsos cierres | Se renombra fallback o se elimina un caso difícil | Mantener requisito/gate y corregir; cualquier reducción exige decisión explícita |
| Contenido abundante sin enseñanza | Muchas frases con el mismo molde y sin transferencia | Exigir objetivo nuevo, input, producción y tarea nueva por unidad |
| Renovación infinita del diseño | Cambios estéticos sin obstáculo observado | Congelar tema/navegación; corregir solo lo que impide o dificulta la tarea |
| Aceptación final aplazada | Primera instalación/voz/sync real en el último bloque | Ejecutar pronto el caso invalidante; integrar y probar desde el primer cambio |
| Documentación de épocas mezcladas | Handoff apunta a volver a crear D05 | Este informe como entrada vigente; historia conservada y actas enlazadas |

No se atribuyen horas perdidas exactas ni intenciones a desarrollos anteriores. Se identifican mecanismos de estancamiento verificables y se cambia la regla de trabajo.

## 14. Instrucción para continuar en otra conversación

Puede usarse este texto sin volver a explicar todo el proyecto:

> Continúa el desarrollo de Euskera desde documentacion_tecnica/INFORME_CONTINUIDAD_CIERRE_2026-12-08.md y HANDOFF_CODEX.md. La base local del informe es ac3bc01 y la entrega personal es 0.3.0; revisa solo el delta actual, preserva el trabajo y no reaudites todas las ramas. Empieza por C01: copias nativas y actualización con un perfil sintético representativo; usa los selectores existentes antes de crear más código. Comprueba pronto la disponibilidad del Moto para C02. Si una dependencia física impide ese gate, sigue la primera tarea independiente, comenzando C03 para conectar un modelo real al flujo normal. Una sola tarea activa. No entregues contratos, mocks, fichas o consignas como tutor/voz/sync terminados. Cada bloque debe producir un recorrido útil, prueba, recuperación y paquete identificado; corrige sus fallos antes de ampliar. No vuelvas a responder solo con un plan. Conserva todos los requisitos y no declares terminada la aplicación mientras falten los obligatorios. Pide intervención solo por una dependencia externa indispensable o cambio material, después de preparar el resultado concreto que pueda revisarse.

## 15. Fuentes, comprobaciones y límites de este informe

Se han usado como fuentes locales:

- [Informe operativo anterior](INFORME_PLAN_DESARROLLO_2026-12-07.md), [auditoría previa de ramas](AUDITORIA_ENTREGA_2026-12-07.md), [requisitos](REQUIREMENTS.md) y [matriz de prestaciones](../MATRIZ_VIABILIDAD.md).
- [D05: resultados, incidencias y paquetes](../prototipo_b07n/evidencias/d05/RESULTADOS.md), sus registros y los inventarios/hash enlazados.
- [Contenido D05](../contenido_personal_d05/README.md), [procedencia](../contenido_personal_d05/ORIGEN_PERSONAL.md) y [secuencia](../contenido_personal_d05/SECUENCIA.md).
- [Pedagogía](PEDAGOGY.md), [pruebas y G0–G8](TESTING.md), [IA/voz](AI_AND_VOICE.md), [B26](B26_SYNC_EVENTOS.md) y [matriz física de audio](../prototipo_b07n/evidencias/b13/MATRIZ_MANUAL.md).
- [Backlog](BACKLOG.md), [handoff](HANDOFF_CODEX.md), [guía de uso/copias](GUIA_INSTALACION_PRIMER_USO_COPIAS.md), [mantenimiento](GUIA_MANTENIMIENTO.md) y [viabilidad original](../INFORME_VIABILIDAD.md).
- Estado Git local y puntos de código de B21, LanSync y selectores de copia, contrastados al redactar.

No se han instalado componentes, descargado modelos, consultado servicios remotos, ejecutado nuevas pruebas funcionales, modificado contenido/código de la app ni tocado datos personales para elaborar este informe. Se han verificado las huellas y el delta documental. No es una nueva aceptación de dispositivo ni una validación pedagógica independiente.

**Primera acción de desarrollo:** C01, copia nativa y actualización. **Primera función ausente que debe conectarse después de los bloqueos inmediatos:** C03/C04, tutor real fundamentado. La línea de trabajo se cierra con C12 y los criterios anteriores; no con otro informe que repita las carencias.

