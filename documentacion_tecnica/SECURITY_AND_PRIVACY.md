# Seguridad y privacidad

## B27 — controles de datos locales — 06/12/2026

La UI distingue ocultar/pausar, borrar del perfil con derivados y retirar copias internas, y eliminar copias externas en su destino. Sin telemetría ni guardado de voz. No se confirma limpieza si falla archivo/checkpoint/compactación; reabrir recupera el plan. Errores fijos sin mensajes de excepciones. ZIP previos, backups de SO, credenciales B21 y borrado forense fuera de este control. [Mapa real y contrato completo](B27_ACCESIBILIDAD_PRIVACIDAD.md). Esta actualización prevalece sobre pendientes históricos de compactación en los apartados B10/B14/B26.

## B26 — allowlist local y transporte bloqueado (06/12/2026)

Motor de eventos sin sockets: LAN parte deshabilitada y no puede activarse. No se toca HTTP/bind de B21, permisos, firewall, ajustes globales ni se crean credenciales LAN. Faltan TLS mutuo, identidad/pinning, pairing explícito unido al canal, certificados incorrectos/revocación verificados y cliente/Keystore Android. Los UUID/pares del harness no autentican una red. No se presenta como PC↔Moto. [Contrato y bloqueo exacto](B26_SYNC_EVENTOS.md).

Solo progreso reconocido B12/B20, vocabulario guardado, B15 y tombstones mínimos. Excluidos audio/medios, borradores B23, consulta B22, banco/resultados reservados B18, actividad B19, B24, autoridades, soluciones/rúbricas, credenciales y claves. Allowlist anidada, límites por lote/elemento y transacción antes del acuse; hashes comprueban integridad, sin prometer autenticidad. Pruebas exclusivamente sintéticas/perfiles aislados. Sin telemetría ni logs personales.

Borrado terminal conserva identificadores mínimos y bloquea reintroducción por par atrasado o backup antiguo conocido. Logs append-only y copias anteriores pueden conservar texto; no hay borrado forense ni compactación segura implementada. No clonar SQLite/identidad como otro dispositivo activo; un fork de origen se rechaza. Un perfil vacío con solo una copia anterior no puede conocer borrados posteriores hasta reconciliar. B16 continúa como copia manual personal sin cifrar/firmar; no transporta autorización de pares. [Resultados y límites](../prototipo_b07n/evidencias/b26/RESULTADOS.md).

## B24 — decisiones mínimas y retiradas (06/12/2026)

[Registro B24](B24_ERRORES_CONFIRMADOS.md): SQLite local conserva UUID del intento, regla versionada, decisión local y valoraciones/configuración de memoria. El fragmento y respaldo se resuelven desde la traza/contenido B20 existente; no se copian conversaciones B23 ni audio, y los tests usan únicamente perfiles y respuestas sintéticos. Sin red, proveedor, permisos nuevos ni dependencias. Fuentes visibles como metadatos/URL seleccionable, sin solicitud automática.

Confirmación local no autentica revisor ni dictamen profesional. Retirada append-only, terminal, con historial visible; no promete borrado forense ni elimina tarjetas independientes. B16 conserva eventos `b24-1` en su ZIP2 sin cifrar/firmar y sin catálogo/autoridad: referencias/versión se verifican, restaura dos veces sin duplicar, rechaza historias divergentes y no reactiva una retirada desde un prefijo antiguo. Fallo SQL revierte el cambio. Copias de confianza, límite de 1.000 eventos y protección frente a escritores externos conservan límites B16. Sin catálogo/autoridad vigente no se confirma ni repasa.

## B23 — sesión de texto efímera (06/12/2026)

[Práctica guiada por turnos](B23_PRACTICA_POR_TURNOS.md): borrador y cuatro respuestas (hasta 2.000 caracteres cada una) solo en memoria de UI; sin BD, eventos de evaluación, logs de respuestas, historial, ZIP, red ni micrófono. Cancelar/cerrar descarta estado y consulta B22; las pruebas usan exclusivamente textos sintéticos. No se promete borrado forense de RAM, portapapeles o copias externas. La medición opcional B19 mantiene su contrato de intervalos sin texto. La apertura voluntaria de una fuente B22 usa su URL fija en navegador, con su historial propio, sin concatenar respuestas. Abrir la práctica cancela la sesión de audio B13 existente y retira su referencia; el reproductor y grabadora no cambian. Sin proveedor conectado ni trabajo asíncrono de turnos que pueda llegar tarde; tokens de sesión/paso rechazan acciones duplicadas/antiguas. No se atribuye prueba de reconexión de un proveedor real.

## B22 — consulta guiada local (06/12/2026)

Catálogo cerrado original en código, sin escaneo de documentos, banco reservado, credenciales, cuarentena ni perfil. Consulta/selección solo en memoria de UI; cerrar borra ese estado. Sin persistencia, logs de consultas, API, modelos, sockets, telemetría ni envío de respuestas/preguntas. No entra en el ZIP personal. Los documentos/consultas no ejecutan instrucciones. Selección valida ficha, afirmaciones y referencias exactas; citas irrelevantes/alteradas fallan con abstención. No hay corrector libre ni juicio automático sobre frases consultadas.

Abrir fuente es una acción explícita: navegador del sistema con URL fija autorizada, sin concatenar consulta/respuesta, con aviso de conexión y alternativa de copiar URL ante fallo. La conexión del navegador al sitio y su historial dependen del navegador; no se promete desconexión física ni borrado forense. Sin cambios en permisos del SO ni en gateway B21. [Contrato, aislamiento y límites](B22_CONSULTA_GUIADA.md).

## B21 — controles localhost Windows (05/12/2026)

Código aleatorio de 8 cifras/120 s/5 intentos globales y espera de 120 s entre ventanas; un pendiente, ticket aleatorio de recogida y confirmación de UUIDs desde consola local exclusivamente. Código/ticket solo en memoria; una recogida de token tras confirmar. Sin logs HTTP/cabeceras/códigos/tokens/audio/respuestas; consola redirigida rechazada. Tokens aleatorios de 256 bits por dispositivo/caducidad 30 días; el servidor conserva solo hashes y revocación. Estado/credencial cliente protegidos con DPAPI de usuario Windows, fuera del perfil educativo/ZIP B16. Persistencia atómica antes de éxito, exclusión de instancia y fallo cerrado ante corrupción; rotación/revocación cancelan trabajos. Revocación comprobada tras reiniciar en otro proceso.

Loopback IPv4 literal obligatorio, sin firewall/UPnP/puertos exteriores. Rechazo de Origin/Host ajenos y entradas ambiguas/comprimidas; WAV canónico PCM16 mono16kHz, 30 s/960.044 bytes máximo, validado antes de la simulación, buffer efímero sobrescrito, sin disco/inferencia. JSON 2 KiB, cuerpo con plazo total de 3 s, simulador con timeout de 2 s y cancelación cooperativa. [Contrato y recuperación tras respuesta perdida](../prototipo_b07n/gateway_b21/README.md), [pruebas](../prototipo_b07n/evidencias/b21/RESULTADOS.md).

LAN **deshabilitada y no validada**: HTTP local no demuestra seguridad de LAN; faltan TLS/identidad/pinning y rechazo de certificados incorrectos. Sin cliente Android/Keystore ni PC↔Moto. No se promete resistencia a malware/administrador/mismo usuario, reloj alterado, rollback de archivos por el propietario o borrado forense. Sin modelos aprobados/conectados; B08.IA abierto. La tabla general siguiente conserva sus controles futuros, sin atribuirles aceptación por B21.

## Copias personales B16 — 05/12/2026

El flujo real exporta ZIP v2 **sin cifrar y sin firma** con originales, notas, progreso, valoraciones/fechas/configuración FSRS y medios técnicos guardados. UI y previsualización lo explican: hashes verifican integridad, no autenticidad ni privacidad. Solo copiar/restaurar archivos propios de confianza. Catálogo/autoridad/consentimiento, modelos/secretos, copias SQLite brutas y voz efímera se excluyen; no se habilita el piloto ni se redistribuye un curso. Directorio de destino explícito, límites estrictos, allowlist, rechazo de conflictos y recuperación de medios nuevos no confirmados; sin extracción de rutas arbitrarias ni escritura de una BD abierta por sustitución. Sin logs de respuestas/notas/audio ni peticiones de red. SAF escribe exclusivamente al URI elegido por el usuario; fallo del proveedor puede dejar un documento parcial que será rechazado al leer. Copias externas, cifrado, política de borrado y escritores externos no se resuelven mediante hashes. [Contrato y resultados por plataforma](B16_EXPORTACION_IMPORTACION.md).

## Datos B15 (04/12/2026)

Valoraciones autorreportadas, horas reales UTC, referencias de tarjetas, configuración FSRS y políticas de pausa/aplazamiento permanecen en el log SQLite local B10. Sin telemetría, IA, red, voces nuevas ni identificador de hardware; productor derivado de la instalación. La próxima fecha se reconstruye sin consultar servicios. Los fixtures y logs de evidencia son sintéticos y usan directorios temporales, sin abrir la BD personal. Se renueva admisión editorial antes de mostrar/valorar fuente.

Copias de SQLite contienen texto/historial sin cifrar; continúan las restricciones del ZIP técnico v1 y los pendientes de borrado/retención y formato portátil B16. Pausar o aplazar no elimina historial ni lo convierte en olvido. El recurso MIT del código portado se incorpora al empaquetado de ambas plataformas. [Alcance y evidencia B15](B15_REPASO_FSRS.md). No se declara desconexión física, aceptación Moto ni protección frente a escritores externos.

## Datos B14

Frase y nota personales permanecen en la SQLite local; no hay red ni telemetría añadida. El texto fuente solo aparece en tarjetas si el paquete sigue admitido y la huella coincide. La copia SQLite local contiene estos datos sin cifrar; el ZIP técnico v1 rechaza exportar si omitiría tarjetas. Borrado de tarjetas y exportación portátil quedan pendientes de diseño B16; no afirmar borrado o respaldo completo mediante el ZIP anterior. [Contrato B14](B14_VOCABULARIO.md).
Diseño propuesto; no auditoría de aplicación ejecutada. Fuentes jurídicas: [S49–S50](../SOURCES.md). Aplicar a los flujos reales antes de publicar; la política debe explicar lo que el producto hace.

## Principios de producto
Cuenta local sin correo obligatorio. Sin analítica, publicidad ni envío de conversaciones por defecto. Datos mínimos para estudiar y corregir; grabación de práctica efímera hasta «guardar». Permitir historial textual sin conservar voz. El destino de inferencia siempre es visible; cambiar a un backend externo requiere decisión explícita.

Voz y texto pueden contener datos personales. No se usa voz para identificación biométrica. La finalidad es aprendizaje, no vigilancia ni identificación de personas.

## Amenazas y controles
| Amenaza | Control requerido | Prueba |
|---|---|---|
| Tercero conecta al backend | Loopback por defecto; emparejamiento, token por dispositivo y revocación | Petición sin credencial rechazada; dispositivo revocado no recupera sesión. |
| Intercepción en LAN | TLS y verificación/pinning de identidad; sin aceptar cualquier certificado | Certificado incorrecto rechazado. |
| Audio excesivo o malformado | Límite de duración/tamaño, formato y cuota local | Rechazo antes de agotar memoria; cancelación. |
| Instrucción maliciosa en PDF | Contenido como datos; modelos sin shell, red o acceso arbitrario a archivos | Documento no modifica políticas ni extrae secretos. |
| Paquete manipulado | Hash/manifiesto, validación de rutas, no ejecución automática | Rechazar zip slip y discrepancias. |
| Modelo descargado malicioso | Fuentes autorizadas, hash/revisión y formatos seguros; evitar código remoto arbitrario | Sin trust_remote_code por defecto; artefactos fuera de lista rechazados. |
| Pérdida de equipo | Almacén seguro SO para claves; cifrado del dispositivo; copia exportable | No exportar claves privadas en texto. |
| Datos en logs | Sanitización y logs mínimos sin texto/audio salvo diagnóstico elegido | Buscar contenido de prueba sensible en logs. |
| Resurrección de borrados | Tombstones y pruebas de restauración/sync | Copia antigua no restaura silenciosamente voz borrada. |
| Servicio público involuntario | No port forwarding automático, no bind 0.0.0.0 por defecto | Inspeccionar puertos durante pruebas. |

## Persistencia B10

Los eventos educativos guardan respuestas originales y referencias de evaluación en la BD local del mismo perfil técnico. No se añaden audio, inferencia, telemetría ni transmisiones. Errores e incidencias usan códigos sin incluir respuestas en mensajes de diagnóstico. Los tests usan textos sintéticos propios y directorios temporales; no abren datos personales de la aplicación.

Las copias previas a migración y `Store.backupDatabase` contienen el historial textual completo sin cifrar. Se crean localmente, sin claves ni archivos externos de medios, y no deben publicarse. El ZIP técnico v1 rechaza exportar si hay eventos B10 que no puede representar. Restauración portátil/cifrado y política de eliminación de copias siguen pendientes de B16 y del flujo de producto. B10 no expone una UI nueva ni borrado de eventos educativos: los triggers append-only protegen integridad, no sustituyen control de acceso o una política de retención. El borrado técnico B07.N sigue limitado a sus tablas; no se afirma borrado de producto, forense ni de copias externas.

IA y ASR no acreditan evaluaciones por sí solos. Origen y referencia declarados se conservan; autoridad IA/ASR o entradas incompletas producen `needs_review`. El repositorio es un puerto interno confiable, sin verificación de identidad del revisor, licencias o autoridad de un emisor externo; no es una API de importación pública. [Reglas y límites B10](DATA_MODEL.md#entradas-y-autoridad-de-evaluación).

## Grabación y retención

Al pedir micro explicar finalidad. Indicador mientras capture; detener al cancelar, cerrar o quedar en segundo plano salvo modo explícitamente diseñado. Buffer temporal con borrado al terminar; no prometer borrado forense del dispositivo. Guardado voluntario con fecha y opción de eliminar; configuración propuesta de limpieza 30 días para grabaciones no marcadas «conservar». Cambiar política debe avisar antes.

Datos de evaluación y corpus experimental requieren consentimiento de participantes y permiso de uso concreto. Separar identidad de ID de hablante; no publicar grabaciones de voluntarios por haberlas recibido. Evitar recoger menores en esta fase personal.

## Sincronización
Autorización de pareja con código de vida breve y confirmación de identidad. Claves en Android Keystore/almacén Windows apropiado; algoritmo/proveedor concreto por verificar en fase de implementación. Revocar pareja, rotar tokens y limitar sesiones. No abrir el servidor de modelos directamente a la red.

La sincronización normal transporta eventos de progreso; audio/historial privados solo si se seleccionan. Exportaciones pueden contener información sensible: preview y cifrado cuando corresponda, con librería auditada, sin criptografía casera. Acceso remoto fuera de LAN requiere diseño posterior; no asegurar disponibilidad bajo CGNAT.

## Derechos y publicación
La excepción doméstica del RGPD no debe trasladarse automáticamente a un servicio público. Si el autor o un tercero recibe datos de usuarios, identificar responsable, finalidad, base aplicable, información y atención de derechos. Una app que mantiene datos en cada dispositivo tiene una exposición distinta; verificar telemetría y componentes antes de afirmarlo.

Inventario de licencias por código, pesos, voz, corpus y contenido. LPI: usar para aprender o poseer un PDF no concede derechos de transformación/distribución. No asumir copia privada automática ni acceso lícito. Bloquear redistribución sin permiso explícito. Revisión jurídica concreta si el alcance público lo exige.

## Definición de terminado

El [contrato editorial B09](CONTENT_MANIFEST.md) especifica rechazo/cuarentena antes de importar o mostrar para estudio: campos/versiones, rutas/tamaños/hashes, referencias y evidencia de permisos/revisión fuera del paquete. Un hash no autentica al remitente ni concede derechos. La referencia Python solo comprueba directorios locales y no extrae ZIP ni ejecuta contenido. Protección de extracción, transacciones, aislamiento real de cuarentena y control de acceso al registro quedan para el flujo de aplicación futuro; no se declaran implementados por B09. Los metadatos usan IDs internos y referencias de evidencia, sin publicar identidad/documentos personales de revisores o voces.
Mapa de datos actualizado, permisos revisados, pruebas de borrado y revocación, exportación/importación segura, verificación sin telemetría y lista de componentes. No basta añadir una página de privacidad.



## Implementación de audio B13 — 04/12/2026

Confirmación de finalidad por captura antes de abrir el micro; permiso Android solo en contexto, comprobación durante lectura y cancelación de resultados tardíos. Indicador, tiempo y nivel no acreditan voz ni pronunciación. Windows reporta acceso denegado/no disponible sin cambiar ajustes globales. La voz es efímera: cache privada Android (`allowBackup=false`) o directorio privado `ephemeral` Windows, fuera de `Store.media` y SQLite. No hay botón de guardado/envío, biblioteca, red ni nuevos respaldos de voz. Pruebas automatizadas verifican exclusión incluso seleccionando medios técnicos.

Cancelar/abandonar/cerrar/suspender detiene recursos y elimina archivos conocidos; se limpian restos en la siguiente apertura tras muerte abrupta. Error de borrado se muestra como tal; no se promete borrado forense ni ejecución durante un proceso matado. Audio de contenido solo mediante perfil WAV acotado y autoridad externa renovada (derechos, revisión y consentimiento humano ligado a hash/versión); no se autorizan pilotos por este cambio. [Límites y evidencia](B13_AUDIO.md). Permisos/captura/rutas reales y escucha siguen NOT_RUN, aceptación física BLOCKED.

## B18 — aislamiento reservado

Banco fuera de práctica, vocabulario, recomendaciones de ítems, fuentes RAG, índices, entrenamiento y exportaciones. Acceso por sesión explícita; claves/rúbricas/traceJson y respuestas reservadas no se guardan en resultados personales ni logs. Resúmenes B18 permiten backup sin reconstruir el banco; allowlist en append/B16 y exposición previa al renderizado. Catálogos emparejados y autoridad externa renovada; sin firma ni protección frente al controlador de la máquina. [Amenazas, novedad y límites](B18_EVALUACIONES_RESERVADAS.md).

## B19 — datos mínimos de actividad y retirada (05/12/2026)

Medición local opcional y visible, sin servicio en segundo plano, red ni permisos nuevos. Guarda intervalos UTC agregados (hasta aproximadamente un minuto), sin pulsaciones, coordenadas, textos o audio adicionales. Inactividad, pausa, fondo, suspensión y cierre cortan la medición; la reapertura no reconstruye sesiones. Retirada guarda solo UUID del intento de práctica y fecha; no crea revisión competente. Panel reservado solo por destreza, sin material del banco. ZIP personal conserva estos datos mínimos sin cifrar/firmar y con límites B16; no exporta autoridad ni banco. Pruebas exclusivamente sintéticas, sin BD personal. [Contrato B19](B19_PANEL_PROGRESO.md).

## B28 · paquetes locales y perfiles (07/12/2026)

MSI por usuario, runtime y avisos incluidos; programa predeterminado `%LOCALAPPDATA%/EuskeraB28TrialApp` separado de perfil `%LOCALAPPDATA%/EuskeraB28Trial`. `EUSKERA_B28_DATA_HOME` sirve para ensayos; la variante pública no reutiliza la variable/perfil personales. Android `eu.euskera.prototype.b28trial` no reemplaza la app habitual. Sin cuentas/gateway/modelos y sin datos del alumno, claves ni credenciales dentro del payload. Firma Android Debug únicamente, MSI NotSigned, sin claves nuevas en repositorio. Gate de fuentes/dependencias/avisos y MSI extraído con tablas/streams/APK exactos; copias de prueba usadas para controles negativos. Sin firewall/permisos globales/protecciones modificados. Los pendientes de lectores/G7/G8/B13/Moto/LAN siguen abiertos. [Resultados y límites reales](../prototipo_b07n/evidencias/b28/RESULTADOS.md).
