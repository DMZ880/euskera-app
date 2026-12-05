# B20 · Resguardo previo al inicio

Anexo operativo del [protocolo](PROTOCOLO.md). Estado: recuperación nativa aún no ensayada; condición de inicio pendiente.

## Capacidad B16 y alternativa completa

Presupuesto orientativo del perfil nuevo, a comprobar con recuento real del log; no es un límite del uso ni una garantía de tamaño:

| Eventos educativos | Estimación para 4 semanas |
|---|---:|
| B19, 600 min con interacción continua, aproximadamente un tramo/minuto | 600 |
| Hasta 6 envíos por sesión × 20 | 120 |
| Checkpoints de práctica, reserva conservadora | 120 |
| Hasta 10 valoraciones B15 por sesión × 20 | 200 |
| A/B/C/T: 20 exposiciones + 20 resultados | 40 |
| Pausas, políticas, retiradas y margen operativo | 50 |
| **Total presupuestado, sin historia previa** | **1.130** |

Las pausas/foco/fragmentación pueden generar más intervalos; repasos vencidos escasos pueden reducir el total. La capacidad no queda garantizada: B16 limita el **historial acumulado completo** a 1.000 eventos educativos, además de límites de bytes/medios. A 20 h/semana, solo la medición continua rondaría 4.800 intervalos. Exportar cada semana no elimina eventos; varios ZIP completos no son segmentos fusionables. No truncar, borrar historia, desactivar medición para encajar ni ampliar el formato en B20.

**Alternativa sin omitir datos: instantánea nativa completa del perfil Windows, con la app y todos sus escritores cerrados.** No es un ZIP B16, no se importa por su UI ni se ofrece como copia portátil multiplataforma. Ensayar antes de D0 y repetir al acabar cada sesión, después de cada evaluación y antes de actualizar la app:

1. Pausar medición, esperar guardado, cerrar por la ventana y comprobar que la JVM de esa app terminó. No copiar una BD viva. Identificar la ruta efectiva: propiedad `euskera.data`, después `EUSKERA_DATA_HOME`, o por defecto `%LOCALAPPDATA%/EuskeraB07N`. No asumir que una ruta de test es la personal.
2. Copiar **todo el directorio** a un destino privado nuevo fuera del repo, sin reemplazar copias previas. Incluye `euskera.sqlite`, WAL/SHM si existen, medios, catálogos y journals; mantener rutas relativas. No seleccionar solo el `.sqlite`. Rechazar enlaces/reparse points no resueltos en el inventario. La autoridad/expediente editorial externos, registro manual y artefacto/build de la app se preservan aparte, íntegros y con sus permisos de acceso. No exponer claves reservadas al alumno para hacer la copia.
3. Con origen aún cerrado, inventariar rutas relativas, bytes y SHA-256 de **todos** los archivos (incluidos ocultos) en origen y destino, y comparar conjuntos y hashes; guardar inventario y ruta/fecha fuera del perfil. Diferencia o error ⇒ copia inválida; no borrar el origen. Conservar al menos las dos últimas copias verificadas y una en otro soporte local si está disponible.
4. Ensayar recuperación copiando esa instantánea a **otro directorio nuevo**, nunca sobre el original. Antes de abrirlo, ejecutar lectura SQLite de integridad (`PRAGMA integrity_check` = ok y `PRAGMA foreign_key_check` sin filas), versión 3, mismos recuentos/IDs/cuerpos/digests de `learning_events` y todas las columnas de `vocabulary_cards` iguales al origen congelado. Comparar además todos los medios/catálogos con el inventario. Usar lector local existente; no subir datos ni instalar herramientas globales por defecto.
5. Abrir la copia aislada con la misma versión y el anfitrión con autoridad real, apuntando su perfil a la ruta recuperada. Verificar progreso, checkpoints, tarjetas/fechas y resúmenes históricos B18 a las fechas guardadas; no abrir preguntas futuras. Sin autoridad no se admite contenido: hay que restaurar su fuente de confianza privada por separado, sin fabricar registros. Cerrar y guardar resultado/rutas/hashes en el registro. Ensayo no realizado o fallido ⇒ no iniciar.

Esta copia conserva lo persistido, sin el límite de eventos B16; no recupera hasta un minuto B19 no guardado tras un cierre abrupto ni garantiza hardware frente a avería. Su recuperación concreta **está pendiente de ensayo** y no se marca PASS en esta entrega. Los archivos nativos contienen material privado/reservado: custodia del operador y acceso separado del participante. Si esa custodia/recuperación no puede organizarse, el piloto sigue bloqueado. B16 puede mantenerse como copia adicional mientras pase sus límites, nunca como respaldo único prometido para cuatro semanas.
