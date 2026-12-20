# CLAUDE.md

**Guía de desarrollo vigente: [VISION_PRODUCTO.md](VISION_PRODUCTO.md)** (11/12/2026); prevalece sobre cualquier documento anterior. Reglas de datos y fuentes en [AGENTS.md](AGENTS.md).

- Código: `prototipo_b07n/` (Kotlin/Compose; módulo Gradle `:desktop`; `shared/src/main/kotlin` se añade como fuente, no hay módulo `:shared`).
- Entrada Windows: `desktop/src/main/kotlin/eu/euskera/prototype/Main.kt`; UI compartida: `App.kt`.
- Comprobaciones: `./evidencias/d05/run-checks.ps1 -Block Logic|Windows|Package` desde `prototipo_b07n`. `Logic` ejecuta `:desktop:test --rerun-tasks` y el verificador `ci/verify_test_results.py` (inventario `ci/required_checks.json`). `-Block Package` construye y reemplaza `entrega/Personal-0.5.0` y el zip `entrega/Euskera-0.5.0-windows-x64.zip` (nunca toca entregas anteriores): no usarlo como lectura.
- Los scripts locales dependen de `C:/Users/USUARIO/Documents/Euskera/prototipo_b07n/.tools` (Gradle, **fuera del repositorio**); se puede cambiar con `EUSKERA_GRADLE_USER_HOME`. Sin esa carpeta (u otra equivalente con la distribución de Gradle 9.6.0) fallan al arrancar.
- Tutor y voz reales (`:desktop:tutorRealCheck`, `:desktop:ttsRealCheck`) necesitan `C:/Users/USUARIO/Documents/Euskera/_ia` (o `EUSKERA_IA_HOME`) y no forman parte de la CI.
- No usar el perfil real del alumno (`%LOCALAPPDATA%/EuskeraB07N`) para pruebas destructivas.
- Contrato de checks: `ci/required_checks.json` y `documentacion_tecnica/CI.md`. Los traspasos entre sesiones no están en el repositorio.
- Materiales de terceros: solo en `materiales_locales/` (ignorada por Git). Unidades nuevas una a una con la IA, con procedencia en el manifiesto.
