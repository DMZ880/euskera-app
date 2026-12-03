# Artefactos de diseño B09

[Especificación y límites](../documentacion_tecnica/CONTENT_MANIFEST.md). JSON Schema 2020-12 local: [manifest.schema.json](manifest.schema.json). La referencia ejecutable usa solo biblioteca estándar de Python **3.12+**; comprobada con 3.14.3. No instala dependencias, no resuelve URL, no importa datos a la aplicación ni escribe aprobaciones.

Desde la raíz del repositorio:

```powershell
python -m unittest discover -s contenido_b09 -v
python contenido_b09/check_b09.py
python contenido_b09/validate_manifest.py contenido_b09/piloto
```

Los dos primeros comandos deben terminar en 0. El tercero debe terminar en **2** y mostrar `quarantined`, con motivos DRAFT/LEVEL/PROVENANCE/RIGHTS/ACTION/REVIEW. Es el resultado correcto para el [piloto](piloto/manifest.json), cuyos permisos y revisión siguen pendientes. Códigos: 0 `accepted`, 1 `rejected`, 2 `quarantined`.

Los tests construyen únicamente en memoria una candidatura **hipotética** y su registro de evidencias simulado; verifican aceptación y rechazos sin convertir esas declaraciones en revisión o permiso real. No hay un paquete aprobado de producción. [Origen y pendientes del piloto](ORIGEN_PILOTO.md).

`check_b09.py` ejecuta la batería y actualiza [COMPROBACIONES_B09.json](COMPROBACIONES_B09.json) con resultados observados y hashes. No consulta red ni los materiales originales. La revisión de enlaces documentales y del diff Git se registra por separado en la especificación.
