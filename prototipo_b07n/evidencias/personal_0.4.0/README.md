# Personal 0.4.0 (Windows) · paquete y comprobaciones · 11/12/2026

Equipo: i5-12500H, RTX 4060 Laptop 8 GB, Windows 11. Paquete construido con `package-windows.ps1` (o `run-checks.ps1 -Block Package`).

## Paquete

- Ruta: `prototipo_b07n/entrega/Personal-0.4.0/Windows/Euskera/Euskera.exe` (carpeta ignorada por git; la entrega 0.3.0 sigue intacta en `entrega/Personal-0.3.0`, Euskera.exe 331028dc…fe4795, sin cambios desde el 08/12).
- Construido desde el commit `1519bbe` sin cambios locales en `desktop/` ni `shared/`. 212 archivos.
- `Euskera.exe` SHA256 `a03d8844584e64d012d63a3b073a9f4a4539df863cd388530269fa13a91dbc8e`; árbol `8d044450980632c04b8aaace1868621e2399e57e2fd290b3c7d325cfb3b12139`.
- Inventario con SHA256 de cada archivo: [PAQUETE_WINDOWS_0.4.0.json](PAQUETE_WINDOWS_0.4.0.json) y [SHA256SUMS_Personal-0.4.0.txt](SHA256SUMS_Personal-0.4.0.txt). `tree_sha256` = SHA256 del contenido de SHA256SUMS (UTF-8, LF, sin salto final).
- Runtime: JDK 25.0.1 recortado; `runtime/release` declara `java.net.http` (el script falla si falta). La 0.3.0 no lo incluía.
- `jpackage.app-version=0.4.0`. Android no cambia (0.3.0, fuera de alcance).

## Arranque con perfil sintético

`EUSKERA_DATA_HOME=%TEMP%\euskera040_sintetico\profile` (nunca `%LOCALAPPDATA%\EuskeraB07N`): la ventana «Euskera · Tu espacio de aprendizaje» abre, crea `euskera.sqlite` en el perfil temporal y extrae las 3 unidades del catálogo personal (3 carpetas en `content-catalog`); la pantalla Estudiar muestra «Quién es quién en el taller» y «Nombre y residencia»; la tercera queda bajo el borde de la ventana (no desplacé la lista) y su paquete sí está extraído.

Las pruebas de arranque, tutor, voz y actualización siguientes se hicieron con la primera construcción (mismo código; difería solo el script de empaquetado). Con la construcción final repetí el arranque con perfil temporal: ventana abierta en 2 s y 3 unidades extraídas.

## Tutor y voz con el runtime y los JAR empaquetados

No pude pulsar en la ventana (la herramienta de control del escritorio no reconoce un `.exe` no instalado), así que comprobé los componentes reales **con el runtime y los JAR del paquete**: copia temporal del paquete cuyo lanzador apunta a `TutorRealCheck` / `TtsRealCheck` (clases de prueba añadidas al classpath de la copia). Usa `C:\Users\USUARIO\Documents\Euskera\_ia`.

- Voz (piper + Antton): `TTS_REAL_CHECK_OK 5 frases`, WAV no vacíos y de duración plausible. [Resultados](voz_paquete_resultados.md).
- Tutor (llama-server + Latxa Q4_K_M, lanzado con los mismos argumentos que la app): `TUTOR_REAL_CHECK_OK 5 respuestas`, modelo Latxa verificado en `/v1/models`. [Respuestas](tutor_paquete_respuestas.md).

Queda para Juan, en la app empaquetada: pulsar «Iniciar tutor», hacer una pregunta y escuchar una frase con la voz. La prueba anterior por la UI (10/12) se hizo con la versión de desarrollo: `../tutor_2026-12-10/`.

## Actualización 0.3.0 → 0.4.0 con una copia del perfil real

Copia de `_RESPALDO_2026-12-10\perfil_EuskeraB07N.zip` (SHA256 598d309f…e47e5) extraída en `%TEMP%`, abierta con 0.3.0 y después con 0.4.0; instantáneas SQL de solo lectura (filas ordenadas y SHA256 por tabla) antes, tras 0.3.0 y tras 0.4.0. La copia se borró al terminar.

| Paso | user_version | Resultado |
|---|---|---|
| Copia original | 2 | attempts 2, events 4, exercises 1, feedback 2, learning_state 1, media 2, profiles 1, tombstones 1 (learning_events 0) |
| Tras 0.3.0 | 4 | Migración 2→4 esperada de 0.3.0 (con `pre_migration_*.sqlite`): mismas filas y mismos SHA256 en todas las tablas previas; tablas nuevas vacías salvo `sync_identity` 1 |
| Tras 0.4.0 | 4 | **Sin migración ni cambios**: las 15 tablas idénticas fila a fila a las de 0.3.0 |

Estado visible idéntico en ambas versiones: 3 unidades, «0 de 12 pasos recorridos» / «0 de 9». Limitación: esa copia no tiene tarjetas de vocabulario ni fechas FSRS (0 filas en `vocabulary_cards` y `learning_events`), así que la conservación de tarjetas y próxima fecha de repaso solo queda probada por las pruebas automáticas (BackupTests, VocabularyTests, CardReviewTests) y porque entre 0.3.0 y 0.4.0 no cambia ningún código de persistencia ni esquema.

## Checks (11/12/2026)

- `run-checks.ps1 -Block Logic`: `:desktop:test --rerun-tasks` 294 pruebas, 0 fallos, 0 omitidas, 24 suites; `VERIFY_TEST_RESULTS PASS job=logic-local` (3 min 49 s).
- Python con `ci/run_python_checks.py`: B09 28, gateway B21 20, verificador 34; todo OK.
- `run-checks.ps1 -Block Windows`: personalDataWindows, studyExperienceWindows, busA2Windows y uiSmoke en verde, 600 líneas `PASS UI_ASSERT` y el negativo esperado `UI_ASSERT[REOPEN_CARD]` detectado (4 min 33 s).
- Roturas controladas en copias temporales de los XML de esa ejecución, mismo verificador e inventario: [VERIFICADOR_ROTURAS.txt](VERIFICADOR_ROTURAS.txt) (positivo 0; sin XML, con un failure, suite obligatoria borrada y timestamp de otra ejecución → 1). Los XML anteriores al inicio del job también se rechazan (`STALE_OR_FOREIGN`).
