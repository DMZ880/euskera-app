# CLAUDE.md

Las reglas del proyecto están en [AGENTS.md](AGENTS.md); su sección «Alcance vigente · 10/12/2026» prevalece sobre la reducción del 08/12 y sobre cualquier documento anterior que retire tutor, voz o sincronización.

- Código: `prototipo_b07n/` (Kotlin/Compose; módulos Gradle `:desktop` y `:androidApp`; `shared/src/main/kotlin` se añade como fuente a ambos, no hay módulo `:shared`).
- Entrada Windows: `desktop/src/main/kotlin/eu/euskera/prototype/Main.kt`; Android: `androidApp/src/main/java/eu/euskera/prototype/MainActivity.kt`; UI compartida: `App.kt`.
- Comprobaciones: `./evidencias/d05/run-checks.ps1 -Block Logic|Windows|Android` desde `prototipo_b07n`. `-Block Package` reemplaza la entrega 0.3.0: no usarlo como lectura.
- No usar el perfil real del alumno (`%LOCALAPPDATA%/EuskeraB07N`) ni el Moto para pruebas destructivas.
- Traspaso completo y contrato de checks: `traspaso_claude_2026-12-10/`.
