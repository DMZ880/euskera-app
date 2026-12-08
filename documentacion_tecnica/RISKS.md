# Registro de riesgos

## Cobertura después de D05 · 08/12/2026

Tres unidades personales siguen siendo insuficientes para un curso A1–B2. D05 amplía datos personales y repertorio escrito, sin escucha/oral ni revisión profesional. La nueva tarea es práctica visible, no banco reservado ni prueba de retención. [Mapa de huecos](../contenido_personal_d05/SECUENCIA.md). Mantener D06/audio/lectores y funciones IA/sync abiertas; [resultados por plataforma](../prototipo_b07n/evidencias/d05/RESULTADOS.md).

La validación de tarjetas ya no lee y verifica paquetes durante la composición de UI. El AVD anterior de 16 KB presentó además ANR de sistema y terminaciones por LMKD; los recorridos finales pasan en un AVD propio API36/4 KB/4 GB. Esta diferencia de entorno limita la aceptación: no se extrapola a Moto, dispositivos de 16 KB ni volumen grande de tarjetas.

## Riesgo de entrega aparente · 07/12/2026

Una sucesión de hitos técnicos integrados no acredita un producto educativo terminado. Dos lecturas y fichas locales no satisfacen un curso A1–B2, y el instalador B28 vacío no sirve para estudiar. Mitigación actual: [auditoría explícita](AUDITORIA_ENTREGA_2026-12-07.md), entrega personal diferenciada, navegación que permita usar lo existente y prueba estricta con resultados separados por plataforma. Los enlaces de Materiales dependen de Internet y pueden pedir acceso; no se atribuye progreso ni disponibilidad offline a esos portales. La aceptación Moto/audio físico, lector/TalkBack y calidad/suficiencia pedagógica permanecen abiertas.

## B30 — falsas correcciones de pronunciación (07/12/2026)

[Decisión NO-GO y evidencia](B30_CAPT_EU.md): diferencias dialectales, alineamiento forzado, normalización ASR y etiquetas derivadas de texto pueden aparentar errores inexistentes. Un inventario eu, una transcripción correcta o una alta accuracy agregada no acreditan precisión por contraste. No hay corpus admisible completo con anotación/acuerdo y test independiente que permita medir el riesgo para esta app; G6 acústico local NOT_RUN. Mitigación: ningún diagnóstico/score/consejo articulatorio generado; conservar escucha/grabación/comparación sin nota. Reabrir solo con referencias múltiples permitidas, datos reales anotados, particiones, métricas e intervalos por hablante y falsos rechazos por variedad. Las licencias de fichas no autorizan automáticamente cada peso/etiqueta, y la discrepancia de licencia del diccionario MFA debe resolverse por artefacto antes de usarlo.

## B27 — límites que permanecen — 06/12/2026

La eliminación controla perfil y archivos internos enumerados, no SSD/RAM/portapapeles/ZIP previos ni backups de SO. Un lector SQLite ocupado o archivo bloqueado impide finalizar; startup mantiene el fallo cerrado hasta limpiar. Un perfil vacío o lector anterior a B27 no conoce/aplica necesariamente las marcas posteriores. Retirar diarios exige renovar origen y pares locales B26. Falta aceptación manual con lector/TalkBack/Moto y uso sostenido; G7/G8 y 57 físicos B13 no se cierran. [Contrato y pruebas](B27_ACCESIBILIDAD_PRIVACIDAD.md).

## B26 — motor parcial y transporte ausente (06/12/2026)

[Contrato B26](B26_SYNC_EVENTOS.md): LAN deshabilitada por ausencia de TLS mutuo/pinning/pairing unido a identidad y cliente/Keystore Android verificados; B21 loopback no demuestra ese canal. No atribuir aceptación PC↔Moto, emulador o pruebas físicas a perfiles JVM. Historias reservadas B18/B24/actividad B19 y datos no reconocidos siguen locales; no es sincronización de todo el perfil. Dos IDs legados para la misma acepción bloquean el lote, sin migración interactiva de alias. Reloj adelantado puede afectar vencimientos FSRS, aunque no el desempate de conflictos. Diario y tombstones no se compactan; coste de replay/captura crece con historial y no se ha medido volumen de producto.

B16 conserva copias privadas y tombstones, sin claves/identidad/cursores. Copia anterior restaurada en perfil vacío no conoce borrados posteriores hasta reconciliar; perder todos los tombstones impide deducirlos. Clonar una SQLite activa puede bifurcar una identidad y se rechaza sin sobrescribir; usar identidad nueva mediante restauración manual B16. Sin borrado forense, resistencia a malware/escritores externos ni garantía de corte eléctrico físico. G7/G8 globales y 57 físicos B13 continúan abiertos. [Resultados reales](../prototipo_b07n/evidencias/b26/RESULTADOS.md).

## B24 — cobertura delimitada y compatibilidad (06/12/2026)

Un único caso documental B20 y tests sintéticos no validan corrección lingüística general, transcripción/ASR real ni eficacia pedagógica. Confirmación personal no es revisión profesional. App anterior conserva eventos pero ignora la semántica B24; usar versión nueva para interpretar retiradas/repaso. ZIP sin cifrar/firmar y límite de 1.000 eventos siguen vigentes. Sin catálogo/autoridad se preserva historia pero se bloquea repaso. [Contrato](B24_ERRORES_CONFIRMADOS.md), [resultados y límites](../prototipo_b07n/evidencias/b24/RESULTADOS.md). R13/G5/Moto y 57 pruebas físicas B13 permanecen abiertos; no iniciar B25.

## B23 — límites de la práctica por turnos (06/12/2026)

Cuatro consignas distintas y texto abierto conservado no prueban comprensión ni coherencia de un interlocutor: no existe interlocutor conectado. Las propuestas se etiquetan preescritas y no dependen del significado de las respuestas. B22 solo respalda identificación/presentación; no hay nuevas reglas ni correcciones sobre encuentro/horarios. El texto se pierde al cancelar/cerrar, de forma anunciada; no hay historial ni recuperación tras cerrar proceso. No se infiere dominio/eficacia, no hay errores confirmados. UI y pruebas técnicas no sustituyen B06/G5/B08.IA ni las 57 pruebas físicas B13 NOT_RUN. Reconexión, rendimiento y cancelación audible de una cascada real pendientes. [Contrato](B23_PRACTICA_POR_TURNOS.md).

## B22 — cobertura y fuentes (06/12/2026)

Seis fichas públicas originales sobre identificación B20 no acreditan calidad general ni G2/G3. El contraste documental sin profesional puede omitir matices; supported se limita a las afirmaciones/ejemplos de la ficha, no a una consulta arbitraria. Búsqueda solo propone títulos y pide selección explícita; unknown/partial no implica error. No hay corrector libre, evaluación de dominio ni modelo conectado. Fuentes web mutables pueden cambiar o quedar inaccesibles; se registra edición/localizador/fecha, se conserva URL copiable y no se presupone permiso para empaquetar la obra. El navegador externo necesita conexión y puede conservar su historial; no recibe texto del alumno. [Expediente B22](B22_CONSULTA_GUIADA.md).

## B21 — riesgos residuales (05/12/2026)

Infraestructura Windows/localhost probada con servicio simulado, sin modelos aprobados por B08.IA. LAN bloqueada: faltan TLS, identidad/pinning y rechazo de certificados incorrectos; no trasladar HTTP/`http.server` de loopback a una red. Android/Keystore, ejecución Moto/PC↔móvil, aprobación manual humana, volumen/DoS y aceptación completa pendientes. Pruebas con audio sintético y operador invocado desde test no acreditan micro ni interacción humana.

DPAPI protege frente a lectura fuera del usuario/SO, no frente a malware de la misma sesión, administrador, reloj alterado o rollback/borrado por el propietario. No exportar ni restaurar estados antiguos de autenticación. Pérdida de respuesta o guardado cliente tras rotar exige revocar y emparejar otro ID; no rehabilitar el token viejo. Límite 32 IDs incluidos revocados; aprobaciones sin recogida pueden dejar IDs huérfanos. Códigos/pending no sobreviven reinicio; revocaciones sí, con escritura atómica verificada, sin prometer durabilidad ante fallo físico del disco ni borrado forense de RAM. Sin dependencias nuevas/pesos/firewall ni datos personales de pruebas. R14 completo y piloto B20 siguen abiertos. [Contrato](../prototipo_b07n/gateway_b21/README.md), [evidencia](../prototipo_b07n/evidencias/b21/RESULTADOS.md).

## Continuación personal B20 — 05/12/2026

- K07/K15: el contraste documental no equivale a revisión profesional ni elimina errores de diseño/interpretación. Unidad pequeña original, fuentes por respuesta, estado y límites visibles; negativos restringidos y formulaciones desconocidas pendientes. No se infiere dominio/nivel ni se presenta eficacia por pasar una prueba UI.
- K03/K20: permiso privado para originales creados por encargo, sin incorporar obras externas; URLs públicas no dan permiso de redistribución. Recursos y concesión fijados por hash en el anfitrión; no bastan declaraciones del paquete. El banco reservado mantiene su gate, sin preguntas públicas recicladas ni promoción del contenido personal.
- Integridad/NF02: código y catálogo locales no protegen contra quien controla el equipo/ejecutable; modificar originales exige nueva versión/concesión. Progreso local y B16 preservan la traza personal, no credenciales profesionales. Las copias del alumno no pueden habilitar contenido. El límite B16 de 1.000 eventos y el piloto no iniciado siguen como en los informes conservados.

## Seguimiento B15 - 04/12/2026

- Memoria no equivale a dominio: autorreporte FSRS, retención propuesta 0,90 y pesos generales sin personalizar; eficacia/transferencia en euskera sin medir. Modo largo plazo sin reaprendizaje de minutos; cambio futuro exige versionar y revalidar.
- Integridad: replay B10 con configuración completa y fechas UTC, empates/duplicados definidos; no hay DDL nuevo. Fallo SQL en proyección revierte valoración. Configuración/fecha desconocida bloquea programación de su tarjeta conservando evento. Múltiples escritores y gran volumen sin acreditar; reconstrucción completa por lectura/escritura.
- Reloj local: se registra su instante declarado; no hay servicio de hora ni sync. Zona civil fija Europe/Madrid, pruebas DST 23/25 h; no depende de zona JVM. Cambiar configuración exige compatibilidad explícita del historial.
- Privacidad/B16: BD e instantáneas sin cifrar, sin nuevo formato de respaldo/restauración o borrado. ZIP técnico v1 conserva bloqueo para evitar omisiones. No publicar perfiles personales como evidencia.
- Plataforma: JVM y ventana real Windows verificadas; Android compilado no acredita ejecución Moto. Worker JVM e instrumentación APK bloqueados por loopback. Las 57 celdas físicas B13 siguen NOT_RUN; pilotos A1 en cuarentena. [Evidencia y límites](B15_REPASO_FSRS.md).

- B14/R05: sin paquete editorial admitido disponible para una sesión visual real, la UI Windows queda sin recorrido manual observado; las pruebas JVM propias no validan derechos ni pedagogía. Android/Moto tampoco ejecutado. [Estado](B14_VOCABULARIO.md).
- B14/NF02: ZIP técnico v1 no incluye tarjetas; se bloquea su uso si existen. La copia SQLite completa conserva datos privados sin cifrado ni formato portátil. Restauración/B16 y borrado siguen abiertos.
P = probabilidad cualitativa; I = impacto. Responsable significa rol futuro, no persona contratada.

| ID | Riesgo / P / I | Señal que lo activa | Mitigación y decisión | Responsable |
|---|---|---|---|---|
| K01 | Tutor enseña regla falsa / alta / crítico | Error grave o falsa corrección en G2 | Fuentes, revisión y abstención; desactivar categoría afectada. | Revisor lingüístico + IA |
| K02 | Score fonético engañoso / alta / crítico | ASR correcto con error de fonema, sesgo dialectal | No score en MVP; G6 o retirar función. | Fonética/voz |
| K03 | Copyright sin permiso / alta / alto | Falta license_id o allowed_actions | Solo catálogo/enlace, contenido propio; gate publicación. | Contenido/licencias |
| K04 | VRAM agotada / media-alta / alto | OOM, swap o recargas por turno | Contexto corto, ASR pequeño/CPU, TTS CPU; medir conjunto. | Inferencia |
| K05 | Latencia inaceptable / media-alta / alto | p95>5 s objetivo o cancelación lenta | Perf por etapa, turnos y fallback texto. | Voz/UI |
| K06 | Moto no ejecuta IA útil / alta / medio | Calor, cierres o mala calidad 2B | Núcleo local y backend PC; no comprar hardware como solución asumida. | Android |
| K07 | No hay revisión gratuita / media-alta / alto | Gates lingüísticos sin evaluadores | Limitar contenido a lo revisado; no fingir validación. | Pedagogía |
| K08 | Datos L2 insuficientes / alta / alto | Solo corpus nativo leído | Recoger consentimiento y ampliar muestras; etiquetar evidencia limitada. | Validación |
| K09 | ASR normaliza errores / alta / alto | Transcribe mejor de lo dicho | Confirmación del texto; no diagnóstico lingüístico directo. | ASR |
| K10 | Sincronización pierde datos / media / alto | Duplicados, relojes o borrados inconsistentes | Eventos idempotentes, replay, tombstones y copias. | Datos |
| K11 | Exposición de voz / media / alto | Captura/logs sin elección, servidor abierto | Buffers efímeros, revocación y pruebas de red/borrado. | Seguridad |
| K12 | Licencia modelo restrictiva / media / alto | Redistribución exige condiciones incompatibles | Manifiesto; comparar Salamandra; no asumir código=pesos. | Arquitectura/licencias |
| K13 | Cambios de dependencias / media / medio | Nueva versión rompe frontend/audio | Fijar versiones y revalidar antes de actualizar. | Mantenimiento |
| K14 | RAG recupera texto irrelevante / media / alto | Cita existe pero no fundamenta | G3 y verificación semántica G2; abstenerse. | IA |
| K15 | Confundir puntos con competencia / alta / alto | Completa lecciones sin transferir | Tareas nuevas por destreza; cobertura e incertidumbre visibles. | Pedagogía |
| K16 | Desarrollo desplaza estudio / alta / alto | Horas de código sustituyen escucha/oral | Límite P0, mantener plan de aprendizaje y priorizar unidad útil. | Usuario/producto |
| K17 | Publicación no tiene coste nulo / media / medio | Tasa de canal, firma o verificación | Distinguir uso personal de distribución; revisar condiciones vigentes. | Publicación |
| K18 | IA autónoma pública sin soporte / alta / medio | Usuarios no instalan modelos | Guías y detección de capacidades; no ofrecer promesa universal. | UX/soporte |
| K19 | Acento/variedad penalizados / media-alta / alto | Falsos errores por grupo | Norma/variedad explícita, referencias diversas y métricas por grupo. | Fonética/pedagogía |
| K20 | Evaluación contaminada / media / alto | Test está en RAG/entrenamiento | Banco reservado por hablante y texto; declarar contaminación de benchmarks públicos. | Validación |

No se considera resuelto un riesgo por escribir su mitigación. Estado inicial del estudio: abiertos. Actualización B08.N (03/12/2026), con [evidencia y restricciones](DECISION_B08_N.md):

- K10/NF02: N02/N05 Windows mitigan pérdida/duplicación en la batería del spike; sincronización no probada ni implementada. Respaldo Android conserva aceptación pendiente y FAIL de compatibilidad API23–25, seguimiento B16/B25.
- K11: regresión automatizada 0.1.1 valida denegación/cancelación y evita WAV silencioso aceptado. Riesgo residual de rutas/permisos físicos; captura aún restringida para aceptación, seguimiento B13/B25.
- K13: versiones/lockfiles y compilación de B07.N son evidencia vigente; no se pide otro spike de stack. Cambios futuros exigen validar solo su impacto. Las velocidades faltantes son limitación de audio, no prueba de inviabilidad del framework.
- K03/K07: el diseño B09 puede avanzar; publicación de contenido sigue condicionada a derechos/revisión por recurso. No se declaran resueltos por B08.N.
- K01/K02/K04–K09/K12/K14/K18–K20 conservan sus gates propios; no se evalúan ni bloquean la base offline en esta decisión. K16 se contiene manteniendo B07.N cerrado y B09 como único siguiente encargo.

B08.N permite continuar con alcance reducido; ningún riesgo residual implica repetir el hito B07.N entero.

## Seguimiento B11 · 03/12/2026

- K07/K19: [motor y pruebas técnicas](B11_EVALUACION_DETERMINISTA.md) no aprueban variantes. Sin revisión/admisión vinculadas, restricciones soportadas y datos completos → `needs_review`; repertorio abierto no permite rechazo automático por no-match. Los dictámenes de tests son hipotéticos. El piloto sigue en cuarentena.
- K03/K07: faltan importador/cuerpos B09 ejecutables completos y evidencia real; integración de contenido bloqueada. El futuro adaptador debe verificar el gate B09 y producir instantáneas confiables, sin copiar aprobaciones autoafirmadas del paquete. Un fingerprint no prueba derechos, competencia ni revocaciones.
- K13: ninguna dependencia nueva; 28 B11 y 45 total JVM Windows PASS, Android compilado. Ejecución Android y paridad NFC de su runtime no acreditadas; ampliar plataforma/runtime exige pruebas específicas.
- K09/K15: ASR/IA sin confirmación no producen una decisión lingüística; original y traza versionada preservados en B10. Sin similitud ni variantes generadas. G7/G8 completos, adaptación, nivel y eficacia siguen abiertos.

## Seguimiento B10 · 03/12/2026 (histórico)

- K10/NF02: idempotencia, replay, migración aditiva con copia y rollback comprobados en fixtures JVM Windows; [evidencia](B10_EVENTOS_MIGRACIONES.md). Riesgo residual: ejecución Android, datos reales, volumen y formato portátil de producto aún pendientes. No se afirma sincronización o cierre de R07/NF02.
- K09/K15: IA/ASR no originan evaluación confirmada en la proyección; se conserva el resultado solicitado y la procedencia. El puerto confía en el productor interno, no acredita por sí solo la identidad del revisor ni la revisión editorial.
- K11: eventos y copias SQLite incluyen originales privados sin cifrado. No hay telemetría ni audio nuevo; retención/borrado de producto y copias requieren flujo posterior. El borrado técnico B07.N no elimina eventos educativos.
- K13: sin cambios de versiones/dependencias; compilación Android y regresión JVM PASS. No se extrapola a Moto, instalación limpia o G7/G8 completos.

## Seguimiento B09 · 03/12/2026

- K03/K07: [contrato y pruebas](CONTENT_MANIFEST.md) especifican evidencia de permisos y revisión por artefacto en registro confiable externo al paquete. Declaraciones del remitente sin evidencia no bastan. El piloto queda en cuarentena: no se resuelven titularidad/licencia ni revisión competente por generar un manifiesto.
- K20: audiencia `reserved_assessment` separada de práctica y de indexación/entrenamiento; el gate se prueba en la referencia. El aislamiento real de bancos y RAG requerirá implementación y pruebas futuras.
- Integridad: hashes/rutas/versiones/referencias se comprueban en directorio local, sin afirmar extracción ZIP segura, autenticidad del remitente ni registro de confianza protegido. Estos riesgos siguen abiertos para la futura integración. B10 es el siguiente punto, no iniciado en B09.


## Seguimiento B12 — 04/12/2026

- K03/K07: piloto propio generado IA, revisión exacta de modelo no expuesta, derechos/revisor competentes pendientes; cuarentena efectiva fuera del catálogo. No hay aprobaciones reales inventadas. Input humano/audio todavía ausente.
- Integridad: instantáneas, hashes/referencias/cuerpos y versiones inmutables; autoridad externa comprobada antes de nuevo uso. El anfitrión debe protegerla. No se afirma identidad criptográfica, escritores multiproceso, árbol de origen hostil que mute durante lectura, corte físico ni una prueba observada de junction/enlace real; creación de la prueba de junction denegada por el entorno.
- K10/NF02: intentos/checkpoints conservados/reabiertos y en copia SQLite con fixtures; catálogo y autoridad no forman parte de esa copia. B16 sigue pendiente; ZIP técnico B07.N no se usa como respaldo educativo completo.
- K13/NF05: worker Gradle/ADB restringidos por loopback, alternativa JUnit documentada; compilación Android no es ejecución ni prueba física en Moto. UI/accesibilidad y eficacia sin validar, sin cierre G7/G8/P1. [Resultados B12](B12_LECCION_A1.md).


## Seguimiento de cierre técnico B13 - 04/12/2026

- K13/R04: Windows ofrece las tres velocidades mediante WSOLA sin nuevas dependencias; duración/tono y adaptación Java Sound probados digitalmente (100/100 métodos JVM). Medición con tolerancia del 1 % no garantiza voz natural/inteligible, transitorios sin artefactos o frecuencia acústica real. Escucha y captura físicas en auriculares/Moto siguen NOT_RUN; aceptación BLOCKED.
- K13/NF05: APK Android generado y Kotlin de instrumentación verificado, unitarios NO-SOURCE (cero ejecutados); empaquetado/instrumentación BLOCKED por worker localhost y ADB no inicia servidor. No se infiere presencia/ausencia de dispositivo ni paridad por compilar. Salidas exactas y reintentos en [cierre B13](../prototipo_b07n/evidencias/b13/cierre/RESULTADOS.md).
- K11: el PCM procesado solo vive en memoria, sin nuevos archivos ni medios de respaldo. Se conservan las garantías efímeras anteriores y sus límites (sin borrado forense ni ejecución mientras el proceso está muerto). No hay nuevas voces humanas recopiladas ni aprobación del piloto.


## Seguimiento B16 — 05/12/2026

ZIP personal v2 contiene datos privados sin cifrado ni firma; hash no autentica ni concede derechos. Catálogo/autoridad fuera de respaldo; reinstalación separada necesaria para mostrar fuentes/estudiar. Límites explícitos bloquean historiales/medios grandes sin truncarlos. Restauración rechaza divergencias y exige perfil vacío para recuperar otra historia, sin sincronización. Rollback de archivos y recuperación de journal comprobados con fallos/artefactos sintéticos; no acreditan apagón físico ni concurrencia con otro escritor sobre el mismo perfil. Windows tiene prueba UI; Android/SAF y Moto siguen pendientes/bloqueados según [evidencia B16](../prototipo_b07n/evidencias/b16/RESULTADOS.md). DocumentProvider externo puede dejar documento parcial al fallar, rechazado por el lector. Pilotos A1 en cuarentena; 57 casos físicos B13 NOT_RUN.

## Seguimiento B17 — 05/12/2026

Umbral, separación de 24 h y pérdida de peso a 30 días son hipótesis de producto sin calibración euskera. Independencia es declarada por el usuario, no detectada; novedad significa ausencia de intentos registrados, no ausencia de exposición externa. Errores de autoría en destrezas/tareas/prerrequisitos pueden producir sugerencias inadecuadas: se exige revisión y se conservan alternativas sin bloqueo. Rúbricas humanas sin dictamen siguen pendientes; no hay banco nuevo admisible ni nivel asignado.

Recalcular recorre historial/catálogo; volumen y concurrencia multiproceso sin medir. Un reloj local incorrecto afecta antigüedad y separación, sin corrección remota. Catálogo/autoridad se reinstalan aparte de B16; no tenerlos conserva eventos y muestra evidencia insuficiente. Ejecución Android/SAF/Moto y eficacia pendientes; 57 casos físicos B13 NOT_RUN y A1 en cuarentena. [Resultados e incidencias reales](../prototipo_b07n/evidencias/b17/RESULTADOS.md).

## B18 — riesgos residuales

Banco real/derechos/revisión por destreza pendientes; similitud semántica/medios recodificados/exposición externa requieren auditoría humana. Emparejar rutas de catálogos en anfitriones personalizados. Resúmenes mínimos no permiten revisión posterior de la producción original; hace falta flujo de captura/consentimiento/dictamen. Historial B16 sin firma y copias anteriores a exposición no prueban autenticidad ni todo el contacto previo. Android ejecutado, eficacia y aceptación integral pendientes. [Detalle](B18_EVALUACIONES_RESERVADAS.md).

## Seguimiento B19 — 05/12/2026

Tiempo medido es interacción verificable y puede omitir estudio pasivo/fuera de la app; el margen de inactividad es 60 s. Muerte abrupta puede perder aproximadamente un minuto no confirmado en SQLite, nunca genera minutos nuevos. Reloj incorrecto, copias antiguas y ausencia de vínculo editorial limitan actualidad/novedad; el mínimo de cinco observaciones no acredita precisión estadística. Medición por minuto consume el límite B16 de 1.000 eventos: copia fuera de límites se rechaza, no se trunca. Sin cifrado/firma/garantía contra propietario que altera datos locales. Banco A1 real y validación de eficacia pendientes; Android ejecutado/accesibilidad completa/volumen permanecen sin acreditar. [Reglas B19](B19_PANEL_PROGRESO.md).

## Seguimiento B20 — 05/12/2026

- K03/K07/K15/K20: no existe material admitido para medir aprendizaje; demos/preguntas públicas/repeticiones no son banco reservado. Autoría, revisión competente y auditoría humana de contaminación siguen pendientes. Se acota la propuesta a lectura; escritura pendiente y oral sin perfil no reciben puntuaciones. N=1 sin control y formas pequeñas no permiten causalidad, nivel ni generalización. [Decisión y lote mínimo](../prototipo_b07n/evidencias/b20/INFORME.md).
- K10/NF02: presupuesto orientativo de 1.130 eventos educativos al ritmo propuesto, con fragmentación e historia previa adicionales posibles. Exportaciones B16 frecuentes no segmentan el historial. Alternativa documentada: copia completa del perfil cerrado y expediente/autoridad externos con recuperación aislada verificada; ensayo **NOT_RUN**, condición previa de inicio. No se cambia formato ni se descartan eventos.
- K11/K13: copias nativas incluyen datos y material reservado privados, con custodia separada del participante. Lanzador con autoridad vacía por defecto: instalar archivos no habilita estudio; puesta en marcha con autoridad real, persistencia tras reapertura y conservación del smoke son condiciones pendientes. Sin nuevo código ni acceso al perfil personal, piloto no iniciado; 57 físicos B13 y Android ejecutado siguen NOT_RUN.
## Seguimiento B25 — 06/12/2026

El emulador Android 36.1 de 2 GB expulsó la app en primer plano por lowmemorykiller durante la primera sesión; con 2560 MiB temporales se completó el recorrido y SAF, pero no se midieron 20 minutos sostenidos ni el Moto. La ejecución API 23–25 sigue pendiente aunque lint no reporte NewApi. La tarjeta «Ni → yo» se deriva del paso B20 y está anclada a su hash; no forma parte del manifiesto original ni equivale a contenido revisado. La prueba sintética B13 de MediaPlayer falló con el AVD arrancado -no-audio; no acredita audibilidad y los 57 casos físicos siguen NOT_RUN. [Detalle y reanudación](../prototipo_b07n/evidencias/b25/RESULTADOS.md).

## B28 · distribución futura (07/12/2026)

Paquetes locales 0.28.1 verificados con contenido vacío; MSI NotSigned y APK Android Debug. Antes de terceros: términos del código propio, firma/custodia externa, correspondencia de fuentes y revisión final de avisos; Oracle NFTC condiciona redistribución sin cobro. No se extrapola instalación/emulador a Windows limpio de SO, Moto, lectores o audio físico. B20 no tiene permiso público. Las listas de aprobación rechazan cambios de bytes/componentes; un hash por sí solo no concede derechos. [Inventario y límites](B28_LICENCIAS_INSTALADORES.md).

## B32 — primera lectura A2 propuesta (07/12/2026)

Riesgo: confundir lectura de cifras con competencia A2 o trasladar la respuesta guiada a otro trayecto. Mitigación acotada: calentamiento A1 explícito y tarea final de cruce horario/aviso con datos nuevos y respuesta distinta. Persisten riesgo lingüístico y falta de revisión externa/eficacia: nivel proposed, revisión pending, desconocidos sin penalización, ninguna evidencia formal. Concesiones independientes y exclusión B28 mantienen la frontera de uso personal. [Pruebas y límites](../prototipo_b07n/evidencias/b32/RESULTADOS.md).
