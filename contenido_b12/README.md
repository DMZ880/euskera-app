# Piloto A1 B12: demostración en cuarentena

Paquete `euskera.demo.presentarse` / `1.0.0`, manifiesto B09 / cuerpos ejecutables `1.0.0`. [Origen y pendientes](ORIGEN_PILOTO.md). No es una lección aprobada para estudiar.

| Fase | Artefacto / tarea |
|---|---|
| Situación | Primer encuentro en clase, objetivo de saludar y dar el nombre. |
| Input | Intercambio escrito propio, observación y explicación provisional en español. Sin audio. |
| Práctica | Hueco, reconstrucción literal por fichas y traducción de un modelo. |
| Producción | Presentación con el nombre del alumno en un taller de fotografía; revisión humana. |
| Repaso | Tras una pausa elegida por el alumno, intercambio nuevo en otra clase con otros nombres; revisión humana. Sin calendario automático. |

Hay 7 pasos, 5 ejercicios y 21 artefactos (unidad, ejercicios, soluciones, variantes y rúbricas). Se permite un segundo intento y se conservan ambos. Las variantes vacías se declaran con `answers: []`; no son variantes inventadas ni ausencia de datos. Las tareas abiertas nunca se aprueban automáticamente por coincidir con un ejemplo.

Desde la raíz, `python contenido_b09/validate_manifest.py contenido_b12/piloto` devuelve `quarantined`, salida 2 esperada. Ese validador verifica B09, no los cuerpos B12. Las pruebas Kotlin verifican además los cuerpos y que el repositorio no admita este piloto. [Contrato técnico, comandos, resultados y límites](../documentacion_tecnica/B12_LECCION_A1.md).

Los ejemplos positivos de los tests cambian metadatos en directorios temporales y usan autoridad hipotética solo en memoria. No se guardan registros ficticios como aprobaciones del piloto. El paquete B09 anterior se conserva intacto: sus cuerpos ilustrativos no se reinterpretan como ejecutables B12.
