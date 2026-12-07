# Euskera · tu espacio de aprendizaje

Para usar la copia personal Windows, abre **[Abrir-Euskera.cmd](Abrir-Euskera.cmd)**. La entrega local está en `prototipo_b07n/entrega/Personal/Windows/Euskera/`, con runtime incluido: no necesita Gradle, Android Studio ni una cuenta para estudiar. Los binarios se generan localmente y no están en Git.

La versión personal **0.2.0** reorganiza el estudio en Estudiar, Repaso, Progreso, Mi plan, Materiales, Audio y Ajustes. Carga automáticamente dos lecturas originales de práctica personal (A1 y A2 propuestos), conserva progreso y permite guardar vocabulario, repasar y hacer copias. **El proyecto completo sigue pendiente**: dos lecturas no son un curso A1–B2; tutor/voz generativos y sincronización PC–móvil no están conectados.

- [Informe completo de pendientes, mejoras, plan de desarrollo y prueba estricta](documentacion_tecnica/INFORME_PLAN_DESARROLLO_2026-12-07.md).
- [Auditoría de todas las ramas, documentación, fuentes y carencias](documentacion_tecnica/AUDITORIA_ENTREGA_2026-12-07.md).
- [Pruebas funcionales estrictas y resultados de esta corrección](prototipo_b07n/evidencias/ux/RESULTADOS.md).
- [Primer uso y copias](documentacion_tecnica/GUIA_INSTALACION_PRIMER_USO_COPIAS.md), [mantenimiento](documentacion_tecnica/GUIA_MANTENIMIENTO.md) e [historial](CHANGELOG.md).

El MSI/APK **B28 0.28.1** anterior es una prueba de distribución con catálogo vacío. Su numeración y audiencia son independientes de la versión personal: no lo uses como entrega educativa ni como actualización de esta copia.

Para desarrollar en este equipo, desde `prototipo_b07n`: `./evidencias/b13/run-checks.ps1 -Tasks @(':desktop:run')`. Para reconstruir la entrega y repetir las comprobaciones, consulta [el script de verificación](prototipo_b07n/evidencias/ux/run-checks.ps1).
