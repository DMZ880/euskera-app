# unit_kit · esquema v2 de unidades personales

Genera una unidad `source_checked_personal` (manifiesto, ejercicios, soluciones, variantes, rúbricas, dossier de fuentes) desde una descripción declarativa. Ejemplo y plantilla: [`../d06b/create-unit.py`](../d06b/create-unit.py). El guion de D06 (`../d06/create-unit.py`) se conserva congelado: reproduce D06 bit a bit y no debe tocarse.

```powershell
python -I -X utf8 prototipo_b07n/evidencias/d06b/create-unit.py          # genera y muestra el informe
python -I -X utf8 prototipo_b07n/evidencias/d06b/create-unit.py --strict # además falla si el pin del anfitrión está desactualizado
python -I -X utf8 -m unittest discover -s prototipo_b07n/evidencias/unit_kit -p "test_*.py"
```

## Tipos de actividad

| `kind` | Qué hace el alumno | Acierto al azar | Notas |
|---|---|---|---|
| `write` | Escribe la frase en euskera a partir del español | ~0 | Variante automática sin signo final |
| `gloss` | Escribe en español qué dice una frase en euskera | ~0 | Variantes sin ¿¡ / signo final / tildes; sinónimos a mano en `extra` |
| `gap` | Rellena uno o varios huecos con una palabra | ~0 | `frames` comprueba que cada hueco relleno es euskera literal |
| `choice` | Elige una letra | 1/n | Solo como apoyo: acepta también el texto de la opción y rechaza las demás opciones |
| `review` | Respuesta abierta | n/a | Siempre `needs_review`; obligatoria en la fase `PRODUCTION`; úsala también cuando no haya certeza sobre el euskera |

## Reglas que el kit hace cumplir antes de escribir nada

- **Euskera literal:** todo el euskera visible (glosario, `shows`) o aceptado (`answer`, `extra`, huecos, opciones) debe aparecer en `corpus` (líneas de las fuentes citadas, ignorando mayúsculas y signos). Si no lo cumple, la unidad no se genera. Lo no contrastado va en una actividad `review`.
- **Tecleadas ≥ 60 %** de las actividades (`MIN_TYPED_SHARE`), para evitar unidades de «elegir letra».
- Fases `PRACTICE → PRODUCTION → REVIEW`, las tres presentes; `PRODUCTION` solo con `review`.
- Una respuesta rechazada no puede coincidir con una aceptada; cada actividad cita fuentes y justificación.
- Informe por actividad: acierto al azar, respuestas aceptadas, variantes y rechazadas.

## Después de generar

1. Copia `MANIFEST_SHA` y `DOSSIER_SHA` en `PersonalPracticePackages.kt` (`PIN=OK` cuando coinciden).
2. Escribe `contenido_personal_<unidad>/ORIGEN_PERSONAL.md` (procedencia y límites).
3. Añade la suite JVM de la unidad y regístrala en `ci/required_checks.json` en el mismo commit.
4. **No edites una unidad ya publicada**: su `manifest_sha256` está en cada paso completado y en cada tarjeta guardada. Una mejora va en una unidad nueva (o con migración explícita).

Límites del motor que condicionan el diseño: los objetivos de las unidades personales solo pueden ser `reading`; el motor compara texto exacto (sin tildes ignoradas) con la normalización declarada, así que las alternativas se enumeran; el orden de palabras del euskera es flexible, por eso no hay actividades de ordenar fichas con rechazo automático.
