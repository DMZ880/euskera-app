# Seguridad y privacidad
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

