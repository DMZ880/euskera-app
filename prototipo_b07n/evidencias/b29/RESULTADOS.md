# B29 · checkpoint · tandas 1 y 2

## Estado vigente tras la tanda 2 · 07/12/2026

**Documentación de ambas tandas terminada; B29 ABIERTO por aceptación independiente pendiente.** Se retomó primero este checkpoint, conservando rama `p5/b29-documentacion-mantenimiento`, HEAD/base `74f549f6348c5f582b98aa48d8a9e3c9fcda3b7e` y los cambios sin commit de la tanda 1. Sin fetch nuevo, recreación/cambio de rama ni atribución de actualización remota nueva.

- Añadidos [guía de mantenimiento](../../../documentacion_tecnica/GUIA_MANTENIMIENTO.md) y [CHANGELOG](../../../CHANGELOG.md): actualizar y recuperar con copia B16, versiones app/SQLite/ZIP, contenido/progreso, límites y opciones reales de backend. Offline por defecto; B21 simulado y sin cliente de inferencia en la app; trazabilidad y secretos separados.
- Actualizados los dos README, el enlace desde la guía de instalación y [BACKLOG B29](../../../documentacion_tecnica/BACKLOG.md#b29-documentación-y-mantenimiento). NF06/NF09 completos y los gates heredados no se cierran. Detalle de archivos, fuentes y comprobaciones en [TANDA2.md](TANDA2.md).
- Reutilizados los registros B28 de actualización Windows 0.2.8→0.28.1 y Android 28→281 en emulador (un registro sintético), las migraciones/contratos B12/B16/B26/B27 y el recorrido Windows real de la tanda 1. **No se reconstruyó, instaló, arrancó el gateway ni repitió UI/suites.** Perfil personal y evidencias originales intactos.
- Se conserva instalación nueva **BLOCKED por 1638**. Usuario nuevo independiente, Android/SAF manual, Moto, asistente/avisos/accesos y nueva desconexión física: **NOT_RUN en B29**. No son resultados nuevos las pruebas heredadas.
- Solo documentación/evidencias; sin cambios de código/CI/empaquetado, commit, push, PR ni merge. Comprobaciones documentales finales registradas en TANDA2.

**Siguiente paso exacto de aceptación:** una persona nueva independiente sigue la guía enlazada desde el README en un entorno Windows de prueba limpio disponible, sin intervención del autor ni abrir el perfil real. Verifica el paquete contra su manifiesto, registra instalación/apertura y B16 con un texto inventado, cierra/reabre y anota resultados/avisos/ruta de prueba. Si reaparece 1638, registra BLOCKED y no fuerces reparación/desinstalación. Actualiza RESULTADOS/BACKLOG con esa evidencia; Android/SAF/Moto y demás gates siguen separados. No queda redacción pendiente de la tanda 2. Sin commit/push/PR/merge mientras no se autoricen.

## Registro histórico: cierre de la tanda 1

07/12/2026 · Europe/Madrid. **Tanda 1 terminada; B29 ABIERTO.** Solo instalación, primer uso y copias. Sin cambios de código/CI/empaquetado, recompilación, suites B28, commit, push, PR ni merge en este turno. Backlog sin modificar: su actualización queda para la tanda 2.

## Rama y base verificadas

Repositorio `C:/Users/USUARIO/Documents/Euskera/EUSKERA_PAQUETE_REVISADO_CODEX`. `git fetch origin` autorizado actualizó `origin/main` de `bb504a4` a **`74f549f6348c5f582b98aa48d8a9e3c9fcda3b7e`**. `gh api repos/DMZ880/euskera/pulls/27` confirmó `state=closed`, `merged=true`, `base=main`, merge SHA idéntico, `merged_at=2026-12-07T12:39:35Z`. [PR #27](https://github.com/DMZ880/euskera/pull/27).

`git merge-base --is-ancestor 74f549f6348c5f582b98aa48d8a9e3c9fcda3b7e origin/main` → **0**. B29 no existía en referencias locales ni en `git ls-remote --heads origin main p5/b29-documentacion-mantenimiento`. Árbol limpio: se creó **`p5/b29-documentacion-mantenimiento`** desde ese `origin/main`; HEAD y merge-base coinciden con el SHA anterior. No se usó B28 como base ni se recreó una rama existente.

Incidencias resueltas antes de cambiar de rama: `git ls-remote` inicial: `getaddrinfo() thread failed to start`; fetch en sandbox: `error: cannot open '.git/FETCH_HEAD': Permission denied`. Reintento autorizado correcto. El conector GitHub devolvió `GitHub API error 404: Not Found`; la consulta posterior con `gh api` verificó el merge. Los enlaces históricos de AGENTS a HANDOFF/PEDAGOGY/informe se localizaron en `documentacion_tecnica/` y raíz; leídos junto con B29/NF06/NF09, B28/B16 y sus resultados.

## Archivos tocados

- `README.md` nuevo y `documentacion_tecnica/README.md`: acceso visible a la guía.
- `documentacion_tecnica/GUIA_INSTALACION_PRIMER_USO_COPIAS.md` nueva; enlaces de uso en `B28_LICENCIAS_INSTALADORES.md` y `B16_EXPORTACION_IMPORTACION.md`.
- Esta carpeta: `RESULTADOS.md`, [RECORRIDO_WINDOWS.md](RECORRIDO_WINDOWS.md), [OBSERVACIONES_WINDOWS.json](OBSERVACIONES_WINDOWS.json) y [VERIFICACION_LOCAL.json](VERIFICACION_LOCAL.json).

## Comprobaciones de paquetes e inventario

**PASS:** MSI/APK disponibles; bytes/SHA coinciden con B28/PACKAGES.json. MSI `NotSigned`. Los 212 archivos extraídos coinciden por SHA y conjunto de rutas con el inventario B28. Guía contrastada con inventario/resultados B28/B16 y controles actuales de UI/host: nombres, rutas, catálogo vacío, selectores Windows/Android, alcance/exclusiones y límites del ZIP. Los datos personales y el paquete de prueba quedan separados.

## Recorrido Windows ejecutado

**Instalación nueva BLOCKED:** `/i` con destino de programa aislado devolvió **1638**, «Ya está instalada otra versión de este producto». Sin reparar/desinstalar. Extracción `/a` del mismo MSI → **0**, sin registrar instalación nueva.

**PASS acotado:** desde ese payload y dos perfiles nuevos bajo `build/b29-guia/`: apertura/licencias0.28.1/catálogo vacío → texto inventado → exportación por selector nativo → previsualización y confirmación B16 en destino nuevo → cierre/reapertura → mismo texto/UUID visibles. ZIP2 de2.377 bytes, ocho entradas con hashes/tamaños correctos, un evento técnico; cero eventos educativos, tarjetas o medios. Ventanas cerradas, perfiles/ZIP/logs conservados, perfil real sin abrir ni borrar. [Pasos y comandos exactos](RECORRIDO_WINDOWS.md).

## Comprobaciones documentales y pendientes

`git diff --check` y enlaces locales de los documentos tocados: **PASS**. Solo Markdown/JSON en el diff; código/CI/empaquetado/backlog e historial de commits intactos.

**NOT_RUN en esta tanda:** asistente gráfico MSI/SmartScreen/accesos, Android/SAF, Moto, instalación por persona nueva independiente (aceptación B29 pendiente), red bloqueada/desconexión física, doble importación/conflictos/cancelación y roundtrip de progreso educativo/FSRS. Se citan las evidencias previas con sus límites; no se repiten ni se les atribuye ejecución nueva. NF06/NF09 y B29 completos no se cierran.

## Siguiente paso al cerrar la tanda 1 (ya atendido en la tanda 2)

Retomar **en esta misma rama leyendo primero este archivo**. Documentar actualización, compatibilidad del progreso, historial de cambios, limitaciones y selección de backend (offline por defecto, opciones reales y trazabilidad sin secretos). Verificar lo que falte sin repetir lo demostrado; actualizar el backlog con evidencia real y pendientes visibles. Mantener el bloqueo1638 y la aceptación independiente pendientes hasta disponer de una prueba válida; no borrar datos para resolverlos. **Sin commit, push, PR ni merge.**
