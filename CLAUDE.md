# CLAUDE.md

Las reglas del proyecto están en [AGENTS.md](AGENTS.md); su sección «Alcance vigente · 10/12/2026» prevalece sobre la reducción del 08/12 y sobre cualquier documento anterior que retire tutor, voz o sincronización.

- Código: `prototipo_b07n/` (Kotlin/Compose; módulos Gradle `:desktop` y `:androidApp`; `shared/src/main/kotlin` se añade como fuente a ambos, no hay módulo `:shared`).
- Entrada Windows: `desktop/src/main/kotlin/eu/euskera/prototype/Main.kt`; Android: `androidApp/src/main/java/eu/euskera/prototype/MainActivity.kt`; UI compartida: `App.kt`.
- Comprobaciones: `./evidencias/d05/run-checks.ps1 -Block Logic|Windows|Android` desde `prototipo_b07n`. `Logic` ejecuta `:desktop:test --rerun-tasks` y el verificador `ci/verify_test_results.py` (inventario `ci/required_checks.json`). `-Block Package` construye y reemplaza `entrega/Personal-0.4.0` (nunca toca `Personal-0.3.0`): no usarlo como lectura.
- Los scripts locales dependen de `C:/Users/USUARIO/Documents/Euskera/prototipo_b07n/.tools` (Gradle y Android, **fuera del repositorio**); se puede cambiar con `EUSKERA_GRADLE_USER_HOME` / `EUSKERA_ANDROID_USER_HOME`. Sin esa carpeta (u otra equivalente con la distribución de Gradle 9.6.0) fallan al arrancar.
- Tutor y voz reales (`:desktop:tutorRealCheck`, `:desktop:ttsRealCheck`) necesitan `C:/Users/USUARIO/Documents/Euskera/_ia` (o `EUSKERA_IA_HOME`) y no forman parte de la CI.
- No usar el perfil real del alumno (`%LOCALAPPDATA%/EuskeraB07N`) ni el Moto para pruebas destructivas.
- Traspaso completo y contrato de checks: `traspaso_claude_2026-12-10/`.
