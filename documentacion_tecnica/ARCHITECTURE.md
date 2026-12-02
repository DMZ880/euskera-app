# Arquitectura propuesta
**Decisión provisional: escenario C.** El diseño se valida en fase 0 y se detalla sin generar código. Fuentes: [S33–S44](../SOURCES.md).

## A. Todo local por dispositivo
```mermaid
flowchart TD
 D["Dispositivo"] --> U["Interfaz y motor educativo"]
 U --> B["SQLite y contenido"]
 U --> I["Inferencia local"]
 I --> M["ASR, LLM y TTS"]
 B --> E["Exportación"]
```
Flujo: entrada y ejercicio→dominio→persistencia; audio→ASR→texto→LLM→TTS, todo en ese equipo. Ventajas: privacidad e independencia; escalado por hardware del usuario. Inconvenientes: modelos duplicados, calor y almacenamiento; la calidad móvil no está probada. Seguridad: permisos locales, cifrado del dispositivo y paquetes verificados. Coste contratado 0 €, integración alta.

## B. PC como servidor personal
```mermaid
flowchart TD
 A["Aplicación Android"] --> G["Canal autenticado y cifrado"]
 G --> S["Servicio personal PC"]
 S --> Q["Cola y control de sesión"]
 Q --> V["ASR, LLM y TTS"]
 S --> C["Fuentes autorizadas"]
```
Flujo: solicitud con session_id→cola→inferencia→fragmentos/respuesta. Ventaja: GPU disponible y móvil ligero. Desventajas: PC encendido, suspensión, red y emparejamiento. Diseñar una sesión de inferencia intensiva por usuario. El PC no es servidor público. Escalabilidad limitada a su capacidad; costes de energía y mantenimiento propios. Dificultad alta por audio/red.

## C. Núcleo offline y PC opcional
```mermaid
flowchart TD
 UI["UI Windows o Android"] --> ED["Dominio educativo local"]
 ED --> DB["SQLite y paquetes"]
 ED --> RP["Plan y repaso"]
 UI --> GW["Adaptador IA"]
 GW --> PC["Servicio personal PC"]
 DB <--> SY["Eventos de sincronización"]
 SY <--> OT["Otro dispositivo emparejado"]
```
El estudio y sus eventos no esperan a la red. IA es una capacidad disponible/ausente. Sin PC: explicación revisada, ejercicios, lectura, audios descargados, grabación y repaso funcionan. No hay conversación generativa remota ni TTS dinámico garantizado. Al reconectar se sincronizan eventos, no archivos SQLite. UX más robusta, a cambio de manejar estados y conflictos. Coste contratado 0 €, dificultad media-alta.

## D. Distribución pública con recursos propios
```mermaid
flowchart TD
 PK["Paquetes autorizados"] --> CL["Cliente de cada usuario"]
 CL --> DL["Datos locales del usuario"]
 CL --> BE["Backend propio elegido"]
 BE --> HW["Hardware del usuario"]
 MF["Manifiestos y versiones"] --> PK
 MF --> BE
```
el autor distribuye artefactos, no capacidad de GPU compartida. Cada usuario elige instalar modelos/licencias y asume recursos. Evita coste variable por llamada para el autor, pero soporte, actualizaciones y publicación requieren trabajo. Privacidad depende del backend elegido: mostrar destino y no cambiarlo silenciosamente. No ofrecer servicio central gratuito ilimitado.

## Componentes y responsabilidades
| Módulo lógico | Responsabilidad | No debe hacer |
|---|---|---|
| Domain | Validación de intentos, requisitos y planificación | Llamar a LLM para operaciones deterministas. |
| Content | Paquetes, versiones, fuentes, licencias y revisión | Dar por autorizado un PDF importado. |
| Progress | Eventos, proyecciones y exportación | Sobrescribir historial por resultado IA dudoso. |
| Scheduler | Calendario FSRS, límites y aplazamientos | Declarar nivel MCER. |
| Audio adapters | Capturar/reproducir/cancelar por SO | Guardar audio sin acción explícita. |
| AI gateway | Contratos, timeouts, disponibilidad y cancelación | Ejecutar instrucciones de documentos. |
| Personal service | Orquestar modelos y acceso autorizado | Abrir puerto público sin control. |
| Sync | Intercambio incremental e idempotente | Copiar una BD viva mediante carpeta sincronizada. |
| Evaluation | Tareas reservadas, rúbricas y evidencia | Certificar oficialmente. |

## Contratos de comunicación propuestos
HTTP local para salud/metadatos y trabajos; WebSocket o SSE para eventos de respuesta. Versión API v1, UUID por petición y sesión; request_id idempotente, límites de tamaño y duración, cancelación explícita. Errores estables: unavailable, unauthorized, resource_missing, input_invalid, timeout, cancelled, needs_review.

- Recognize: audio PCM mono 16 kHz para ASR, idioma eu, contexto opcional limitado; respuesta texto, segmentos y avisos. Nunca fabricar confianza calibrada si el motor no la ofrece.
- Tutor: nivel, pregunta, IDs de fuentes permitidas; devuelve respuesta, source_spans y estado supported/uncertain/abstain. No accede libremente a archivos.
- Speak: texto eu confirmado, voice_id, velocidad admitida y request_id; audio y metadatos humano/sintético.
- Conversation: mensajes con turn_id, corrección configurada y contexto acotado; eventos started/text/audio/completed/cancelled/error. Cliente descarta audio con generación de turno caducada.
- Sync: lista de eventos, identificador de dispositivo, cursor por dispositivo y tombstones. Confirmar lotes solo tras transacción local.

## Almacenamiento y despliegue
SQLite para progreso/metadatos; medios como blobs por hash fuera de BD; índices RAG reconstruibles. Paquetes de contenido inmutables con manifest y licencia. Capa SQL adaptable: comprobar Room estable KMP o adaptador JDBC/Android antes de fijar. No incorporar versión alpha solo por aparecer en documentación.

Backend separado inicialmente para cambiar runtimes sin rehacer UI. No depender de Docker/WSL para uso personal; si Conformer solo resulta cómodo en Linux, tratarlo como coste adicional y compararlo con la alternativa Windows. El servidor escucha loopback por defecto; LAN solo tras emparejar. Acceso remoto es extensión posterior.

## Conflictos
Eventos de intentos y revisiones se conservan; duplicados por UUID se ignoran. Para programación de repaso usar historial ordenado por marca temporal lógica y desempate device_id, reconstruir determinísticamente y señalar revisiones concurrentes; no sumar sin más dos estados FSRS. Ajustes: latest logical version con historial. Borrado: tombstones persistentes hasta confirmación de todos los dispositivos, evitando resurrección por una copia antigua. Exportaciones requieren advertencia ante restauración de borrados.

