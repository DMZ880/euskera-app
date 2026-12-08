# Actualización, compatibilidad y backends

**Entrega personal vigente: 0.3.0, 08/12/2026.** [Apertura y copias](GUIA_INSTALACION_PRIMER_USO_COPIAS.md) · [Resultados y hashes](../prototipo_b07n/evidencias/d05/RESULTADOS.md). Añade Nombre y residencia, orden educativo y fuentes abribles; el origen de las tarjetas se comprueba en segundo plano y antes de valorar. Conserva el perfil personal, SQLite4 y ZIP2. Antes de actualizar, exporta y conserva una copia privada. El resto del documento mantiene el contexto histórico B28 y los contratos de mantenimiento aplicables.

07/12/2026 · B29, tanda 2. Para la entrega local **0.28.1**, sin publicación final. [Instalación y copias](GUIA_INSTALACION_PRIMER_USO_COPIAS.md) · [Historial de cambios](../CHANGELOG.md) · [Evidencia y pendientes B29](../prototipo_b07n/evidencias/b29/RESULTADOS.md).

## 1. Antes de actualizar

No hay actualizador automático. **Actualizar lecciones** refresca el catálogo local; no descarga una app ni un curso.

1. Identifica la copia: B28 de prueba o flujo personal. En B28 anota la versión de **Licencias de esta copia local**; en el flujo personal, la revisión de fuentes utilizada (ese panel solo aparece si incluye los avisos). Anota también plataforma y ruta **Almacenamiento:** al pie de la pantalla. En Android B28, el ID es `eu.euskera.prototype.b28trial`; cambiar de ID crea otra app/perfil, no una actualización.
2. Con la app anterior aún operativa, usa **Exportar ZIP…** y guarda un archivo nuevo privado fuera del perfil. Espera el mensaje de éxito. Comprueba su restauración en un perfil aislado como explica [B16](GUIA_INSTALACION_PRIMER_USO_COPIAS.md#6-restaurar-y-comprobar). Si exportar falla o supera límites, detente y conserva el perfil; no borres historial para hacer sitio en el ZIP.
3. Conserva el instalador anterior y sus huellas, la copia y las versiones autorizadas de contenido/autoridad por separado. B16 no transporta cursos, permisos, modelos ni credenciales. Cierra la app antes de instalar; evita dos procesos sobre el mismo perfil.
4. Comprueba el SHA del nuevo paquete contra **su propio manifiesto de entrega**, sus notas de compatibilidad y su procedencia. No reutilices el SHA de 0.28.1 para una entrega futura. Firma/términos finales de B28 siguen pendientes.

La evidencia actual solo cubre los saltos de la tabla siguiente. No hay un paquete futuro, una actualización personal completa ni un downgrade universal validados.

## 2. Actualizar Windows o Android

| Plataforma | Procedimiento | Evidencia reutilizada y alcance |
|---|---|---|
| Windows B28 | Abre el nuevo MSI verificado por usuario, sin desinstalar previamente. Conserva el perfil y usa un directorio de programa separado: el predeterminado de 0.28.1 es `%LOCALAPPDATA%/EuskeraB28TrialApp`; los datos están en `%LOCALAPPDATA%/EuskeraB28Trial`, salvo override explícito. No elijas el directorio de datos como destino de programa. | B28 observó **0.2.8→0.28.1**, salida 0, mismo texto sintético/UUID/NFC/fecha en perfil aislado: [registro](../prototipo_b07n/evidencias/b28/34_WINDOWS_UPGRADE.txt). El ajuste final del directorio predeterminado se verificó por tablas/extracción; no se repitió esa actualización con el último ajuste. |
| Android B28 | Abre el APK verificado desde el gestor de archivos y acepta la actualización de la **misma app**, con el mismo ID y certificado compatible. No desinstales ni borres almacenamiento para resolver un rechazo de firma/versión. Si se rechaza, conserva datos y copia y registra el mensaje. | B28 observó **versionCode 28→281**, `versionName=0.28.1-local-trial`, en emulador Android 16/API 36 x86_64; instalación y reapertura offline conservaron el registro sintético: [instalación](../prototipo_b07n/evidencias/b28/35_ANDROID_UPGRADE.txt), [conservación](../prototipo_b07n/evidencias/b28/38_ANDROID_UPGRADE_PRESERVED.txt), [APK final reducido](../prototipo_b07n/evidencias/b28/48_FINAL_ANDROID_PROFILE.txt). No acredita Moto ni SAF manual. |

**Incidencia 1638 en Windows:** la tanda 1 encontró «Ya está instalada otra versión de este producto». Detén esa instalación y registra nombre/versión/SHA y código de salida. No cambies ProductCode, fuerces reparación ni borres datos. [Recorrido y logs del ensayo](../prototipo_b07n/evidencias/b29/RECORRIDO_WINDOWS.md). Extraer un MSI permite probar su contenido; no demuestra instalarlo ni actualizarlo.

El flujo personal sigue siendo una ruta de desarrollo separada con perfil `%LOCALAPPDATA%/EuskeraB07N` y overrides `EUSKERA_DATA_HOME`/`euskera.data`. Sigue el [README personal](../contenido_personal_b20/README.md) y conserva su copia antes de cambiar de revisión. No hay instalador personal nuevo validado ni conversión automática desde B28. B28 usa `EUSKERA_B28_DATA_HOME`/`euskera.b28.data`.

## 3. Después de actualizar y si algo falla

1. Abre y confirma versión y **la misma ruta de almacenamiento**. Una pantalla vacía puede corresponder a otro perfil o a la prueba B28 con catálogo vacío; compruébalo antes de importar nada.
2. Comprueba el texto guardado y su UUID. En uso personal comprueba también continuidad de la lección, frase/nota de una tarjeta, fecha de repaso y pausas/aplazamientos. Cierra y reabre para comprobar persistencia. El registro sintético de B28 y la tanda 1 no acredita por sí solo todos esos datos personales.
3. Si no abre, informa de fallo de migración o faltan datos, detente; conserva los archivos y el error. No edites `user_version`, no sustituyas una SQLite abierta y no uses **Borrar perfil** como reparación.
4. Recupera primero en un **perfil nuevo aislado**, con una versión que entienda esa copia: abre la app, **Importar ZIP…**, revisa el resumen y confirma solo si es compatible. Mantén intacto el destino original mientras verificas la recuperación. El catálogo y la autoridad se reinstalan por separado; importar no habilita pilotos ni contenido retirado.

La migración crea una copia consistente `pre_migration_<UUID>.sqlite` antes de modificar una BD existente que necesite migrar; los pasos pendientes y el marcador final se confirman juntos. El código actual admite SQLite 0–4 y rechaza una versión futura. Las copias premigración **no son B16**, no incluyen todos los medios/catálogos y no son un botón de rollback. B27 puede retirarlas al borrar datos privados para no conservar texto eliminado. Para diagnosticarlas, soporte debe trabajar sobre una copia aislada y con la versión compatible, sin reactivar una identidad clonada como otro dispositivo. [Migración B26](B26_SYNC_EVENTOS.md#migración-y-b16), [borrado B27](B27_ACCESIBILIDAD_PRIVACIDAD.md).

**No hay downgrade automático.** Reinstalar un ejecutable anterior no revierte la base ni demuestra compatibilidad semántica. Si no queda una copia compatible o no se resuelve un conflicto, conserva ambos estados y deja la recuperación pendiente; no sobrescribas uno con el otro.

## 4. Qué significa conservar el progreso

| Contrato | Comportamiento real y límite |
|---|---|
| Eventos y contenido | Los intentos conservan original, IDs, fechas, versión/hash del paquete y traza original. El replay no vuelve a calificar una respuesta con soluciones nuevas. Contenido ausente/retirado conserva historia, pero bloquea usos nuevos sin admisión. Otra versión de una unidad no hereda automáticamente su recorrido como si fuese la misma. [B12](B12_LECCION_A1.md). |
| Cambio de catálogo | Instantáneas inmutables: misma identidad/versión con bytes distintos se rechaza. Una nueva versión requiere su identidad/versiones/hashes y evidencia externa válidos. La importación/admisión es una API del anfitrión; no hay botón de usuario para aprobar contenido. **Actualizar lecciones** no actualiza esos permisos. B20 está fijado por versión/hash; no se edita en sitio para simular una actualización. |
| SQLite frente a copia portátil | SQLite física actual **4**; B16 sigue **ZIP 2 / `schema_version=3` lógico**, con sobre de eventos B10 v1. Son versiones distintas. B16 excluye identidad, diario, pares y cursores de sync; una instalación nueva genera su propia identidad. [B16](B16_EXPORTACION_IMPORTACION.md), [B26](B26_SYNC_EVENTOS.md). |
| Copias antiguas y futuras | El lector v1 conserva el subconjunto técnico histórico; no contiene progreso educativo completo. Copias de versiones futuras/desconocidas se rechazan antes de escribir. B16 no fusiona historiales de repaso divergentes. |
| Repaso | Conserva parámetros/versiones, valoraciones e instantes originales; la proyección comprueba consistencia. Memoria desconocida queda bloqueada, sin inventar fechas. `replay_version=b26-1` mantiene la semántica B26; lectores anteriores pueden rechazar su proyección o referencias. |
| Borrados y privacidad | Los tombstones B26 y `private_data_erased` b27-1 protegen contra datos ya borrados. Usa B27 o posterior que entienda esa semántica, como 0.28.1: que una app vieja conserve el evento opaco no significa que aplique su protección. Un equipo vacío con solo una copia anterior desconoce borrados posteriores. No restaures una copia sensible como rollback automático. |
| Cambio de modelo | No hay modelos conectados que actualizar. NF09 no queda demostrado para inferencia futura: cambiar modelo/prompt no autoriza reescribir intentos ni convertir salidas anteriores en dictámenes nuevos. Harían falta migración explícita si cambia el contrato y revalidación eu del componente. |

## 5. Elegir backend disponible

**Elección predeterminada: estudiar offline sin arrancar ningún servicio.** No hay selector de backend/modelo en la app, ni cliente integrado B21. La selección real consiste en usar el núcleo local o ejecutar por separado herramientas de infraestructura.

| Necesidad | Opción real | Cómo usarla y qué ofrece |
|---|---|---|
| Estudio y conservación local | Núcleo offline | Abre la app normalmente. Lecciones admitidas, tarjetas y repaso no esperan al gateway; en B28 el catálogo está vacío. El uso personal B20 puede abrir **Consultar una duda** (B22) y **Práctica guiada por turnos** (B23): fichas/consignas preescritas, sin IA, interpretación de texto libre ni voz generada. Están excluidas de la audiencia pública B28. |
| Ensayar transporte y autenticación en el mismo Windows | Gateway **simulado** B21, opcional y separado del MSI/APK | Desde `prototipo_b07n`, en consola interactiva local: `python gateway_b21/serve.py`. Requiere el Python existente (evidencia: 3.14.3); no va dentro del runtime de la app. Escucha solo `127.0.0.1:8765`; `salir` o Ctrl+C lo apaga. La app sigue funcionando al apagarlo. Para emparejar el cliente de consola usa el [procedimiento B21](../prototipo_b07n/gateway_b21/README.md#emparejamiento-local-y-acceso), no un navegador. |
| Comprobar el fallback sin conceder procesamiento | Lanzador B21 `python gateway_b21/serve_local.py` | Conserva salud pública y procesamiento denegado incluso con token arbitrario. Es la variante de diagnóstico del bloque 1, no otro proveedor de inferencia. Usa un solo lanzador por puerto. |
| Tutor/ASR/TTS reales, servicio de pago, nube o móvil autónomo | **No disponibles** | No hay pesos/runtime seleccionables, clave que configurar ni conexión ChatGPT/Plus. Latxa, Salamandra, Whisper-eu, Conformer y Maider/Antton son candidatos del [diseño IA](AI_AND_VOICE.md), no opciones habilitadas. |
| Sincronizar PC↔Android por red | **No disponible** | B26 tiene motor local, pero `LanSync.enabled=false`. Faltan TLS/pinning/emparejamiento y cliente/Keystore Android verificados. B21 no es transporte LAN; cambiar su dirección o abrir firewall no habilita sincronización aceptada. |

B21 anuncia `GET /v1/health`: `api="v1"`, `service="simulated"`, `models_approved=false`, `lan=false`. Sus tareas devuelven `simulated=true`, `model=null`; solo usan un temporizador, no transcriben ni evalúan audio. Las capacidades offline anunciadas no garantizan que un catálogo esté instalado. Evidencia previa: [20 pruebas localhost/DPAPI y estudio sin gateway](../prototipo_b07n/evidencias/b21/RESULTADOS.md). **No se arrancó B21 ni se repitieron sus pruebas para escribir esta guía.**

## 6. Trazabilidad y soporte sin secretos

En un informe de mantenimiento registra versión de app, revisión de fuentes si corresponde, plataforma/API, variante personal/B28, SHA del paquete, ruta de perfil **redactada si contiene datos identificativos**, paso/botón y mensaje exacto. Distingue lo observado ahora de una referencia histórica, y usa PASS/BLOCKED/NOT_RUN con alcance. No adjuntes el perfil ni el ZIP sin revisar: contienen datos privados.

- **Ahora:** el gateway se identifica como simulación, `model=null`; no inventes un nombre de modelo, revisión o prompt. B22 muestra ficha/versiones/fuentes y estado supported/uncertain/abstain; B23 declara `b23-guided-turns-1.0.0`. Su procedencia declara GPT-6 y **revisión del servicio no expuesta**: no se rellena con un SHA supuesto. Las consultas y turnos viven en RAM, no son un registro exportado de resultados IA. [Fuentes B22](../prototipo_b07n/evidencias/b22/FUENTES.md).
- **Para una futura inferencia (pendiente):** NF06 exige identificar artefacto/modelo y revisión/hash, runtime/cuantización, versión de prompt/política, parámetros, recursos/versiones/hashes/localizadores, resultado y evidencia de evaluación. Si una revisión no se conoce, declárala desconocida. Cambios de modelo/prompt/frontend requieren revalidación específica eu; esta guía no los aprueba ni implementa su captura automática.
- **Secretos:** no copies códigos de emparejamiento, tickets, tokens/Bearer, claves, archivos DPAPI ni respuestas/audio privados a comandos, URLs, variables persistentes, capturas o logs. El cliente B21 recibe el código por entrada oculta y protege su credencial con DPAPI del usuario Windows; el operador confirma ambos UUID completos localmente. UUID de solicitud/dispositivo solo para ese diagnóstico autorizado. B16 no respalda esa autoridad: token perdido requiere la revocación y nuevo emparejamiento descritos en B21, no restaurar un almacén viejo. No hay cliente Android/Keystore conectado.

## 7. Limitaciones que siguen abiertas

- B29: instalación nueva de la tanda 1 bloqueada por 1638; asistente/avisos/accesos y **persona nueva independiente siguiendo la guía sin el autor: NOT_RUN**. La extracción y el recorrido del autor no satisfacen ese criterio.
- Distribución: MSI sin firma; APK Android Debug; catálogo público vacío. Firma/custodia, términos del código y revisión final de cumplimiento/fuentes siguen pendientes. No es release final.
- Producto: pilotos B09/B12 en cuarentena, B20 solo personal y sin piloto de cuatro semanas iniciado; sin banco A1 real aprobado, nivel oficial ni diagnóstico fonético. G7/G8 completos y gates IA no cerrados.
- Dispositivos/accesibilidad: Moto, 57 casos físicos B13 y lectores Narrador/TalkBack/aceptación completa B27 pendientes. La compilación o el emulador no los sustituyen. Android/SAF manual y versiones/dispositivos no cubiertos mantienen el estado de su evidencia específica.
- Durabilidad/red: sin apagón físico, validación general de escritores multiproceso/grandes perfiles ni nueva desconexión física en B29; LAN deshabilitada. B16 tiene límites de tamaño y conflictos, no es fusión ni copia de todo el entorno.

Los documentos de cada hito contienen estados históricos. Para esta tanda usa el [checkpoint B29](../prototipo_b07n/evidencias/b29/RESULTADOS.md) y el [backlog vigente](BACKLOG.md#b29-documentación-y-mantenimiento); los ensayos B28/B16 previos conservan su fecha y alcance.
