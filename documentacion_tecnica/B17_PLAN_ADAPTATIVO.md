# B17 — Prerrequisitos y plan adaptativo local

05/12/2026, Europe/Madrid. Rama `p2/b17-plan-adaptativo`, base autorizada y HEAD
`93f0675f8d8e725ac6dc90d33c74409c47fe41b1`. Ruta comprobada:
`C:/Users/USUARIO/Documents/Euskera/EUSKERA_PAQUETE_REVISADO_CODEX`. Árbol inicialmente
limpio; comprobación local de ancestro con salida 0. Sin fetch, recreación de rama,
cambio de copia, push, PR ni merge. La autorización expresa B17 prevalece sobre la
restricción documental histórica de AGENTS. Se consultaron sus documentos en las
rutas reales de `documentacion_tecnica`, además del informe y matriz de la raíz.

## Alcance y arquitectura

`AdaptivePlanner` calcula reglas puras, recibe fecha de referencia explícita y no
consulta reloj, SQLite, red ni UI. `AdaptivePlanService` renueva la admisión del
catálogo y enlaza B10/B12/B11. `PlanPanel` presenta recomendación, motivo, alternativas,
perfil de evidencia y foco opcional por destreza en la pantalla existente.
`LessonPanel` conserva el recorrido, permite repetir tareas visitadas y declarar
uso de ayudas. No se altera el evaluador B11 ni se transforma un checkpoint en dominio.

Las recomendaciones son orientativas: ninguna impide elegir una lección admitida.
La admisión editorial y la secuencia B12 se siguen exigiendo. Una respuesta pendiente
permite continuar igual que antes. Las relaciones inválidas desactivan la inferencia
de preparación de las unidades afectadas y producen explicación; no bloquean la app
ni el acceso a práctica admitida. No se inventan conceptos, prerequisitos, revisores
ni aprobaciones. **Pilotos A1 en cuarentena; 57 casos físicos B13 NOT_RUN.**

## Metadatos de contenido

Extensión opcional `planning` de cuerpo de unidad 1.0.0, compatible con unidades
anteriores sin ese campo. No cambia el esquema del manifiesto B09. Se encuentra
dentro de los bytes/hash revisados de la unidad y requiere la autoridad editorial
externa habitual. Cambiarlo exige una nueva identidad/versionado editorial según B12;
no se permite editar una versión admitida in situ.

```json
{
  "version": "1.0.0",
  "prerequisites": [{"id": "example.previous", "version": "1.0.0"}],
  "tasks": [
    {"step_id": "practice", "task_id": "known-task", "context_id": "model", "transfer": false},
    {"step_id": "review", "task_id": "new-task", "context_id": "new-context", "transfer": true}
  ]
}
```

Ejemplo de contrato, no paquete ni relación lingüística publicada. Las referencias
son unidades de la misma versión de paquete; no se infieren relaciones entre paquetes.
Hasta 100 referencias únicas y 32 tareas, con `step_id` único y ejercicio existente.
IDs de tarea/contexto: ASCII, 1–128 caracteres, patrón `[a-z][a-z0-9_.-]{0,127}`.
Versión, campos, tipos o pasos incorrectos rechazan ese paquete mediante la admisión
existente; los demás paquetes siguen disponibles. Referencias de unidad ausentes,
versiones distintas y ciclos se detectan en el plan con diagnóstico y sin bloqueo.

Destrezas: `objective_ids` del artefacto ejercicio → `objectives.skills` del manifiesto
admitido (`reading`, `listening`, `writing`, `speaking`, `interaction`). Se calcula por
unidad y destreza, sin afirmar equivalencia entre objetivos de unidades distintas.
`task_id` identifica la misma tarea aunque cambie el ejercicio; debe mantener esa
identidad en toda la versión del paquete para no fabricar novedad. `context_id` indica
contexto editorial, nunca se extrae de la respuesta. `transfer=true` solo declara la
intención de evaluar transferencia: por sí solo no prueba que haya ocurrido.

Faltan metadatos: «evidencia insuficiente» y práctica disponible. Una fase REVIEW no
se convierte automáticamente en tarea nueva. No se instala ningún piloto por defecto.

## Evidencia y regla provisional v1

1. Se usa la selección/deduplicación de eventos y entidades B10. UUID conflictivo
   mantiene el rechazo B10. El motor puro excluye observaciones de identidad
   conflictiva con diagnóstico. Orden estable por instante real, reloj lógico,
   dispositivo, evento e identidad; no por llegada ni orden de listas.
2. Solo se enlazan intentos con contexto B12 exacto de paquete, versión, hash, unidad,
   versión y paso, y referencia exacta de ejercicio. Se verifica versión/motor/regla
   de traza B11, fingerprint de definición admitida, outcome concordante, evidencia
   presente y ausencia de incidencias B10. No se reevalúan respuestas antiguas.
   Eventos sin vínculo, fecha o traza admisible no se usan como medición. Un resultado B11 válido sin metadatos de tarea sigue figurando como aceptado/rechazado, pero no suma ocasiones ni dominio; no se reclasifica como pendiente por esa ausencia.
3. Las rúbricas humanas permanecen pendientes aunque coincidan con el modelo.
   No existe aquí un productor de dictámenes humanos sobre intentos; no se simula.
   En este perfil, la transferencia confirmada utilizable procede de una tarea
   nueva cerrada/revisada evaluada por B11. Producción humana pendiente no se acredita.
4. `assistance` B10 conserva `b17:independent` o `b17:assisted`. La UI empieza con
   ayudas; el usuario puede declarar independencia. Ausencia/null/valores históricos
   desconocidos nunca se reinterpretan como independencia. Es declaración del alumno,
   no detección objetiva de consulta externa. No se registra tiempo activo ficticio.
5. Pendientes no entran en numerador ni denominador. Práctica asistida/desconocida
   queda visible, pero no prueba desempeño independiente. Contadores representan
   intentos históricos deduplicados, no puntos ni dominio.
6. Una ocasión agrupa 24 horas desde su primera observación. Solo cuenta el primer
   intento de cada `task_id` de esa ocasión: un reintento no borra el primer fallo
   ni una consulta previa al modelo. Para el umbral se exigen las dos últimas
   ocasiones evaluables de práctica regular, ambas ≥80 % de primeros intentos
   independientes confirmados. Entre el último intento contado de una ocasión y
   el primero de la siguiente deben transcurrir ≥24 horas. No se seleccionan dos
   éxitos antiguos ignorando una ocasión posterior rechazada.
7. Peso `2^(-edad_en_segundos/(30*86400))`, sin redondear fechas. La precisión ponderada
   describe evidencia, no nivel. Preparación requiere muestras de esas ocasiones
   y de transferencia con peso ≥0,5 (hasta 30 días). Evidencia futura se excluye;
   `recorded_at` nunca sustituye a `occurred_at` desconocida. Historial viejo se conserva.
8. Además se exige una tarea marcada para transferencia, independiente, aceptada y
   confirmada, posterior a las dos ocasiones, con contexto distinto a sus tareas.
   Debe ser el primer intento registrado de esa identidad en toda la versión del
   paquete. Repetir tarea conocida o una transferencia no confirmada no cumple.
   Novedad en historial no demuestra desconocimiento fuera de la aplicación.

El umbral ≥80 % en dos ocasiones más transferencia es **provisional de producto**,
pendiente de calibración pedagógica; no es acreditación MCER ni criterio oficial.
Un pendiente no impide continuar ni elegir otra tarea; tampoco fabrica las muestras
confirmadas que faltan para recomendar avance por dominio.

## Selección, alternativas y nivel

Orden estable: foco de sesión elegido por el alumno; refuerzo por rechazo reciente
independiente confirmado; práctica sin muestra reciente y sin prerequisitos pendientes;
otras prácticas aún no preparadas; mantenimiento de unidades que cumplen el umbral.
Empates por identidad completa. Un acierto puede hacer que otra actividad sin muestra
pase a ser la primera propuesta; un rechazo confirmado prioriza refuerzo. El texto
explica faltas de evidencia, ayudas, pendientes, antigüedad y prerequisitos concretos.
La UI conserva acceso a todas las lecciones admitidas y repeticiones visitadas.

El foco es por destreza y **solo de sesión**, indicado en pantalla; no borra progreso.
Fecha de cálculo visible; «Actualizar plan» obtiene nueva referencia. Misma evidencia,
catálogo, fecha y foco producen exactamente el mismo plan.

FSRS aporta un recuento informativo de tarjetas pendientes, con disponibilidad
comprobada al iniciar el repaso B15. Nunca entra como evidencia lingüística, modifica
el grafo ni sustituye la actividad principal. Se invita a combinar repaso y práctica.
No se cambia el algoritmo, parámetros, carga ni políticas de B15.

**No se asigna ni recomienda nivel.** R06 exige una evaluación nueva y admisible;
el perfil B12 actual solo admite práctica y mantiene bancos reservados fuera del
catálogo. Se indica esa necesidad y se ofrece práctica válida si existe. Crear el
banco/evaluación B18 está fuera de este encargo; no se inventa una evaluación disponible.

## Persistencia y B16

SQLite 3, sobre/evento B10 v1, wrapper/traza B12/B11 y ZIP personal B16 v2 sin cambios.
Se utiliza el campo opcional `assistance` ya existente; B16 preserva el payload completo.
No hay DDL, migración nueva, caché persistente ni estado de dominio que pueda quedar
fuera de respaldo. Se ejecutan las migraciones/rollback existentes como regresión.
La vista y foco de sesión no son preferencias persistidas y se reinician al cerrar,
tal como informa la UI. Una versión anterior ignora las ayudas para su recorrido y
conserva los eventos; no se necesita downgrade SQLite.

Tras restaurar, el plan se reconstruye desde los eventos íntegros con la misma fecha
de referencia. Sin catálogo admitido muestra ausencia de actividad, conserva el
historial y no infiere autoridad desde el ZIP. Catálogo/autoridad se reinstalan por
separado, igual que B16. La extensión curricular `planning` forma parte de ese
catálogo, no de una preferencia personal omitida. No se toca BD personal del usuario.

## Pruebas y límites

Fixtures sintéticos propios: `AdaptivePlanTests` cubre ayudas/desconocidos, pendientes,
80 %, dos ocasiones, repetición, novedad/contexto, transferencia confirmada/no confirmada,
antigüedad, futuro, deduplicación, conflictos y orden, grafo ausente/cíclico, varias
destrezas, foco, separación FSRS, traza/contexto B11/B12, rúbrica humana, cuarentena,
reapertura y doble restauración B16 con igualdad de plan. `WindowsUiSmoke` conserva
todas las aserciones anteriores y el fallo controlado `UI_ASSERT[REOPEN_CARD]`.

El smoke añade una sesión real con dos unidades hipotéticamente admitidas: el alumno
responde mediante los controles reales, la recomendación cambia de unidad tras
evidencia válida y una producción pendiente permite continuar y elegir alternativa.
Restauración UI B16 comprueba también la explicación reconstruida. No se inyecta
dominio ni se lee SQL para aprobar las aserciones positivas de interfaz.

[Comandos, resultados observados e incidencias](../prototipo_b07n/evidencias/b17/RESULTADOS.md).
Ejecución JVM Windows, worker estándar, UI Windows, compilación Android, instrumentación
y Android/SAF/Moto se informan por separado. Sin validación lingüística/eficacia,
sin auditoría de accesibilidad completa, medidas de volumen, instalación limpia o
desconexión física. No cierra R06/F29/F39/F41 completos, G7/G8 ni aceptación multiplataforma.
Sin tutor IA, sync, cambios de audio, optimización FSRS ni implementación de B18+.

## Conexión B18

El mensaje de evaluación recibe evidencia nueva admisible separada por destreza/actualidad/independencia, sin mezclarla con práctica/FSRS/prerrequisitos. Sin dictamen vigente, banco, novedad o cobertura suficiente, conserva práctica y no infiere nivel. No existe aún una política calibrada para recomendar nivel aun con banco técnico. [Contrato B18](B18_EVALUACIONES_RESERVADAS.md).

## Evidencia efectiva B19 — 05/12/2026

AvailablePlan expone las observaciones verificadas para el panel. El servicio puede recibir una instantánea explícita del log; aplica retiradas personales b19-1 solo desde su fecha real. No cambia la traza/resultado original: evidencia retirada se trata como pendiente/no confirmada y deja de contar para errores, dominio, transferencia o refuerzo B17. No crea dictámenes nuevos. FSRS sigue separado. [Contrato B19](B19_PANEL_PROGRESO.md).
