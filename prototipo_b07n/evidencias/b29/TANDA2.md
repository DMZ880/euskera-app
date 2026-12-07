# B29 · resultados de la tanda 2 · 07/12/2026

**Redacción terminada; aceptación completa B29 pendiente.** Se leyó primero RESULTADOS.md y se mantuvo el trabajo previo sin commit en la misma copia/rama. HEAD `74f549f6348c5f582b98aa48d8a9e3c9fcda3b7e`; no se hizo fetch ni se afirmó una comprobación remota nueva. [Estado vigente y siguiente paso](RESULTADOS.md).

## Archivos de esta tanda

- Nuevos: `documentacion_tecnica/GUIA_MANTENIMIENTO.md`, `CHANGELOG.md` y este `TANDA2.md`.
- Editados: `README.md`, `documentacion_tecnica/README.md`, `documentacion_tecnica/GUIA_INSTALACION_PRIMER_USO_COPIAS.md`, `documentacion_tecnica/BACKLOG.md`, `prototipo_b07n/evidencias/b29/RESULTADOS.md`.
- Conservados: documentos B16/B28 enlazados en tanda 1, `RECORRIDO_WINDOWS.md`, `OBSERVACIONES_WINDOWS.json`, `VERIFICACION_LOCAL.json` y evidencias originales B28. No hay código, script de producto/prueba, configuración, dependencias, CI ni empaquetado nuevos.

## Comprobación de actualización y compatibilidad

**Contraste documental, sin ejecutar de nuevo los pasos de producto.**

| Fuente reutilizada o leída | Conclusión aplicada a la guía |
|---|---|
| [B28/34_WINDOWS_UPGRADE.txt](../b28/34_WINDOWS_UPGRADE.txt) y [informe B28](../b28/RESULTADOS.md) | Salida 0 y registro sintético idéntico tras 0.2.8→0.28.1 en perfil aislado. El ajuste final del directorio predeterminado solo se revisó por tablas/extracción; no ocultar ese límite ni afirmar perfil personal completo. |
| [B28/35_ANDROID_UPGRADE.txt](../b28/35_ANDROID_UPGRADE.txt), [38_ANDROID_UPGRADE_PRESERVED.txt](../b28/38_ANDROID_UPGRADE_PRESERVED.txt), [48_FINAL_ANDROID_PROFILE.txt](../b28/48_FINAL_ANDROID_PROFILE.txt) | versionCode 281/versionName 0.28.1-local-trial; actualización 28→281 y reapertura offline conservaron el registro sintético en emulador API 36. No es Moto ni una nueva ejecución Android B29. |
| [Recorrido tanda 1](RECORRIDO_WINDOWS.md), [mediciones](VERIFICACION_LOCAL.json) | Error 1638 conserva BLOCKED; extracción no equivale a instalación. B16 Windows con selectores reales y dos perfiles nuevos conserva texto/UUID al reabrir. No repetirlo como suite ni elevarlo a roundtrip educativo/FSRS. |
| [B12](../../../documentacion_tecnica/B12_LECCION_A1.md), `content/ContentRepository.kt` y `LessonJourney.kt` | Contexto de intento con versiones/hash, instantáneas inmutables, historia aunque falte catálogo y sin recalificar originales. Admisión externa; refrescar no descarga/autoaprueba contenido. |
| `Store.kt` y [B26](../../../documentacion_tecnica/B26_SYNC_EVENTOS.md) | SQLite física 4, copia consistente premigración y transacción; rechazo de versión futura, sin downgrade automático. No confundir la copia SQLite con B16 ni clonar identidad para otro dispositivo activo. |
| [B16](../../../documentacion_tecnica/B16_EXPORTACION_IMPORTACION.md), `ProductBackup.kt`, `Backup.kt` | ZIP 2/snapshot lógico 3; v1 técnico limitado; conflictos/replay/exclusiones y límites intactos. Recuperación primero en perfil aislado con lector compatible. |
| [B27](../../../documentacion_tecnica/B27_ACCESIBILIDAD_PRIVACIDAD.md), `PrivacyData.kt` | `private_data_erased` b27-1 y semántica de borrados requieren lector que los entienda; viejas apps no garantizan la protección. Copias premigración pueden retirarse por privacidad; no prometer rollback sensible automático. |

Los archivos Kotlin anteriores se consultaron en `prototipo_b07n/shared/src/main/kotlin/eu/euskera/prototype/`; sin modificar ni ejecutar. Los ensayos originales y sus resultados permanecen en sus hitos.

## Comprobación de opciones de backend y NF06

- [B21 README](../../gateway_b21/README.md), `serve.py`, `serve_local.py`, `client.py` y `transport.py`: comandos/rutas/puerto y protección de credenciales contrastados por lectura. Lanzadores opcionales solo loopback; app sin cliente integrado. Salud declara simulación, modelos no aprobados y LAN falsa; tareas `model=null`. No se inició un servicio ni se pidió un token.
- [Evidencia B21](../b21/RESULTADOS.md): 20 pruebas localhost/DPAPI previas y núcleo Windows sin gateway; se citan como evidencia **previa**, no se repiten ni se anuncian como pruebas de un modelo.
- [B22](../../../documentacion_tecnica/B22_CONSULTA_GUIADA.md), [B23](../../../documentacion_tecnica/B23_PRACTICA_POR_TURNOS.md), `GuidedConsultation.kt`, `GuidedTurnPractice.kt` y `App.kt`: fichas/fuentes/versiones y consignas fijas, sin inferencia; B23 versión `b23-guided-turns-1.0.0`. Disponibilidad personal B20 separada de exclusiones B28. `LicenseNoticesPanel.kt` confirma que el botón de licencias solo existe si se incluyen los avisos; la guía distingue versión B28 de revisión de fuentes personal.
- [AI_AND_VOICE](../../../documentacion_tecnica/AI_AND_VOICE.md) y NF06/NF09: candidatos separados de opciones activas. La trazabilidad requerida para una inferencia futura se documenta como pendiente, sin inventar modelo/revisión/prompt ni captura implementada. Logs de soporte sin códigos/tickets/tokens/DPAPI, secretos o contenido privado.
- Historial construido con documentos de cada hito y `git log --first-parent --oneline -32` local: los Bxx son hitos; 0.28.1 es la entrega de prueba identificada. B29 sin nueva versión de app ni release.

## Comprobaciones documentales de esta tanda

**PASS:** 13 documentos Markdown/JSON del conjunto B29 (tandas 1 y 2), 201 enlaces locales con destino existente y 11 anclas válidas, bloques de código equilibrados y JSON legible. Se verificaron también cuatro bloques PowerShell y los dos comandos inline de los lanzadores B21 mediante el parser de PowerShell, **sin ejecutarlos**; rutas/opciones contrastadas con sus fuentes. `git diff --check` sin incidencias.

**PASS de alcance:** solo Markdown/JSON; sin diferencias de código, CI ni empaquetado. Rama y HEAD iniciales conservados; ningún commit nuevo. No se repitieron SHA/inspección de binarios ni las suites: se reutilizaron VERIFICACION_LOCAL/B28. Estas comprobaciones documentales no sustituyen la prueba independiente de instalación.

## Pendientes que no se convierten en PASS

Instalación nueva bloqueada por 1638; asistente/avisos/accesos, persona nueva independiente, Android/SAF manual y Moto NOT_RUN en B29. No se repiten instalación/actualización/roundtrip/UI/gateway, suites, compilación ni empaquetado. Sin nueva medición de red bloqueada/desconexión física, apagón, grandes perfiles o escritores multiproceso. Lectores/B27, 57 casos físicos B13, G7/G8, gates IA, firma/cumplimiento final, LAN y piloto conservan sus pendientes específicos. **NF06/NF09 completos no acreditados; B29 abierto.**
