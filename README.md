# Euskera · tu espacio de aprendizaje

**Alcance vigente (11/12/2026):** aplicación personal **solo para Windows** para entender y mantener una conversación básica en euskera (A1 → A2), como complemento de libros y recursos de internet. El rumbo está en **[VISION_PRODUCTO.md](VISION_PRODUCTO.md)**; los documentos anteriores son historia.

**Licencia:** [MIT](LICENSE) para código y contenido original; consulta [LICENCIA_CONTENIDO.md](LICENCIA_CONTENIDO.md) para fuentes de terceros, modelos y voces (no incluidos).

Para usar la app, abre **[Abrir-Euskera.cmd](Abrir-Euskera.cmd)**. La entrega local más reciente es `prototipo_b07n/entrega/Personal-0.4.0/` (runtime incluido; sin cuenta ni nube). Los binarios se generan localmente y no están en Git.

Incluye lecciones con corrección, vocabulario y repaso (FSRS), progreso, copias, tutor de texto local y voz de lectura (Antton). Tutor y voz necesitan la carpeta `_ia`; sin ella el estudio funciona igual. Sin sincronización, móvil, reconocimiento de voz ni exámenes. El curso A1 → A2 sigue incompleto: se amplía unidad a unidad a partir de materiales propios en `materiales_locales/` (ignorada por Git; ver su [LEEME](materiales_locales/LEEME.md)).

- [Informe anterior de continuidad: antecedentes C01–C12, subordinados al alcance actual](documentacion_tecnica/INFORME_CONTINUIDAD_CIERRE_2026-12-08.md).
- [Plan anterior: pendientes originales y matriz de prueba estricta T01–T30](documentacion_tecnica/INFORME_PLAN_DESARROLLO_2026-12-07.md).
- [Desarrollo D04/D05 y resultados 0.3.0 por plataforma](prototipo_b07n/evidencias/d05/RESULTADOS.md).
- [Auditoría de todas las ramas, documentación, fuentes y carencias](documentacion_tecnica/AUDITORIA_ENTREGA_2026-12-07.md).
- [Pruebas funcionales estrictas y resultados de esta corrección](prototipo_b07n/evidencias/ux/RESULTADOS.md).
- [Primer uso y copias](documentacion_tecnica/GUIA_INSTALACION_PRIMER_USO_COPIAS.md), [mantenimiento](documentacion_tecnica/GUIA_MANTENIMIENTO.md) e [historial](CHANGELOG.md).

El MSI/APK **B28 0.28.1** anterior es una prueba de distribución con catálogo vacío. Su numeración y audiencia son independientes de la versión personal: no lo uses como entrega educativa ni como actualización de esta copia.

Para desarrollar en este equipo, desde `prototipo_b07n`: `./evidencias/b13/run-checks.ps1 -Tasks @(':desktop:run')`. Para reconstruir la entrega y repetir las comprobaciones, consulta [el script de verificación D05 (`-Block Logic|Windows|Package`)](prototipo_b07n/evidencias/d05/run-checks.ps1).
