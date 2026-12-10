# Tutor de texto local · evidencia del 10/12/2026

Equipo: i5-12500H, RTX 4060 Laptop 8 GB. Runtime: llama.cpp b13146 CUDA + Latxa-Llama-3.1-8B-Instruct Q4_K_M (ver `_ia/ensayo/ENSAYO_2026-12-10.md`).

## Pruebas
- `:desktop:test --rerun`: 280 superadas, 0 fallos, 5 omitidas (antes: 263 + 5 omitidas; 17 nuevas en `TutorTests`).
- `run-checks.ps1 -Block Windows`: personalDataWindows, studyExperienceWindows, busA2Windows y uiSmoke en verde (621 PASS, 0 FAIL).
- `:desktop:tutorRealCheck` (servidor real; fuera de la CI): `respuestas.md` / `respuestas.json`.

## Prueba manual (perfil sintético en %TEMP%, nunca el perfil real)
1. `1_cargando_modelo.jpg`: «Iniciar tutor» lanza llama-server desde la app; estado «Cargando el modelo…».
2. `2_tutor_listo.jpg`: listo en ≈15 s (incluido el sondeo de la app).
3. `3_preguntale_al_tutor.jpg`: pregunta sobre «Bilbon»; cita comprobada aparte y explicación de la IA marcada como no comprobada.
4. `4_conversacion_y_corrigeme.jpg`: conversación en euskera y «Corrígeme» sobre «Ni Ane naiz eta Donostia bizi naiz.».
5. `5_explicame_esto.jpg`: «Explícame esto» tras una respuesta rechazada; entra la explicación del dossier [F4] con su fuente.

Al cerrar la ventana, llama-server (lanzado por la app) se detuvo. En el perfil sintético y en el log de la app no aparece ningún texto del tutor ni de las preguntas.
La cancelación no se pudo probar a mano: las respuestas terminan en 1–3 s, antes de que llegue el clic. Está cubierta por `cancellationClosesTheHttpRequest` y `cancelKeepsLateDeltasAndResultsOutOfTheScreen`.
