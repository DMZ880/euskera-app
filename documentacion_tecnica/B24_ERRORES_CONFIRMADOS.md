# B24 · Registro de errores confirmados

Encargo expreso del 06/12/2026, solo B24, en la copia `C:\Users\USUARIO\Documents\Euskera\EUSKERA_PAQUETE_REVISADO_CODEX`, rama preparada `p3/b24-errores-confirmados`, HEAD inicial `246fffd36a4653218e4cd9917c9c4afc56b26dc4` (merge B23). Verificados ruta, rama, árbol limpio y ancestro, salida 0. Sin fetch, recreación de rama, cambio de copia, commit, push, PR ni merge. El encargo actual autoriza el desarrollo sobre la restricción documental histórica de AGENTS.

Se leyeron AGENTS y los contratos reales bajo `documentacion_tecnica`: HANDOFF, informe, backlog B22/B23/B24, R05/R13, ErrorObservation, pedagogía, privacidad, testing y las implementaciones B10/B11/B14/B15/B16/B19. B22 sigue siendo fichas con fuentes; B23 sigue conservando texto solo en la sesión, sin evaluarlo. No se conectan sus textos a B24.

## Uso en Windows

Desde `prototipo_b07n`, con herramientas y caché existentes:

```powershell
./evidencias/b13/run-checks.ps1 -Tasks @(':desktop:run')
```

Actualizar lecciones → **Quién es quién en el taller · lectura inicial**. Avanzar por situación, lectura y observación. En «1 · Leer quién habla», responder `Nahia` y continuar. En «2 · Completar mi presentación», escribir `zara` y enviar. El resultado B20 sigue siendo una negativa concreta documentada; por sí solo no crea un error confirmado.

En **Errores confirmados**, pulsar **Examinar corrección respaldada de Ni Oier ___**. Aparece una **propuesta sin confirmar**: fragmento `Ni Oier zara. (hueco: zara)`, corrección `Ni Oier naiz. (hueco: naiz)`, explicación de primera persona y las dos fuentes exactas con localizadores/URLs seleccionables. Solo **Confirmar y guardar para repasar** la activa. **Rechazar propuesta** conserva la decisión sin generar confirmación ni modificar la evaluación B20.

Después: **Repasar este error** → intentar recordar → **Revelar respuesta del repaso de error** → elegir Otra vez/Difícil/Bien/Fácil. La explicación de esa observación se oculta durante la recuperación hasta revelar. Se muestra próxima fecha UTC y zona Europe/Madrid. Es autorreporte de memoria; usa Fsrs5 y la configuración B15 intactos. La cola de errores es independiente de las tarjetas de vocabulario B14/B15.

Cerrar normalmente y reabrir conserva confirmación, valoraciones y fecha. **Retractar esta corrección** añade una retirada terminal: desaparece del repaso y del recuento activo; permanece visible con su historial. No borra tarjetas independientes, respuestas ni valoraciones. Una nueva respuesta genuina tiene su propio intento; no se reactiva la observación retirada.

## Evidencia lingüística delimitada

Única vinculación `b20-gap-ni-person-1`: **respuesta exacta del hueco `["zara"]` en gap-ni 1.0.0**, con definición SHA-256 `1c2dc88c67e50d883f58a07c4b0f7d0697bf6c256a26e964cbc98ff301a52a79` del paquete/manifest B20 fijados por B22. El dossier B20 enumera esa negativa y su motivo. Se reutilizan sus bytes y el [contraste previo por afirmación](../prototipo_b07n/evidencias/b22/FUENTES.md): tabla de izan/presente de Igartua–Zabaltza/Etxepare (PDF p.21) y Euskaltzaindia §§13.3.1a/13.3.3a para ni/zu. No se infiere un error solo por no coincidir con una solución, ni por una respuesta de lectura equivocada.

Es una tarea acotada de hueco con tres opciones explícitas. Se conserva `closed_answer_set=false` de B20 para que una forma no prevista siga pendiente: la negativa procede del repertorio documental explícito, sin cerrar artificialmente todas las posibilidades lingüísticas.

Antes de proponer, confirmar o valorar se renuevan admisión, contexto B12 completo, traza B11 exacta frente a evaluación actual, fingerprint, resultado y fuentes exactas. Requiere intento `user` sin incidencias y negativa documentada. Otro ejercicio, variante válida, estilo/orden, respuesta desconocida, producción abierta, traza alterada o respaldo ausente: sin propuesta confirmable. ASR, IA y `human_confirmed` no se habilitan como entrada en esta primera vinculación; no hay verificación de transcripciones ni integración ASR. La confirmación de guardar jamás modifica el origen de la respuesta.

Es práctica personal contrastada con fuentes, **sin revisión profesional**. `confirmed_by=local_user` expresa elección de estudio, no identidad/competencia de revisor. Taxonomía derivada de la regla versionada: `izan.person.singular.identification`. No se fabrican DefinitionReview, dictamen, dominio, nivel o certificado. No se amplía R13 a ortografía/casos/naturalidad general.

## Persistencia y compatibilidad

SQLite **3**, sobre B10 **1**, proyección B10 **1**, ZIP B16 **2** sin cambio de DDL ni estructura de archivos. Nuevos payloads estrictos **`b24-1`**, guardados opacamente por B10 y proyectados por B24:

| kind | Datos adicionales a version | Efecto |
|---|---|---|
| error_observed | attempt_event_id, rule_id | entity_id determinista por versión/regla/UUID del intento; propuesta UNCONFIRMED |
| error_status_changed | status (confirmed/retracted), confirmed_by (local_user) | elección explícita; primera retirada terminal; no profesional |
| error_review_recorded | grade (1–4), algorithm_version, parameters_version íntegro | solo tras confirmación activa; memoria B15 con fecha UTC real |

El log conserva orden/UUID/instantes originales, con replay puro por fecha y desempate lógico/dispositivo/UUID. Versiones o referencias no interpretables no se aplican. B10 sigue preservando esos eventos en pendingEvents; no convierte confirmación en una evaluación lingüística nueva. Original y evidencia permanecen en el intento B10/B12; B24 solo añade referencias, decisión y memoria. No hay conversaciones ni voz B23 en SQLite, ZIP o logs nuevos.

Repetir propuesta/decisión usa identidad estable y no duplica; el reintento de valoración conserva sello/UUID. Appends/proyección B10 son una transacción. SQLite3 no necesita migración nueva; las migraciones y copias anteriores mantienen sus checks. B16 guarda los eventos íntegros y comprueba versión, campos y referencias de B24; no añade proyección de errores a review.json ni exporta el catálogo/autoridad. Copias anteriores sin B24 siguen válidas. Restaurar dos veces es idempotente; restaurar un prefijo anterior no borra una retirada local. Historias B24 divergentes se rechazan con rollback en lugar de fusionar valoraciones/decisiones. Los lectores anteriores preservan eventos opacos pero no saben aplicar B24: interpretar estos datos con la app B24 o posterior.

Retirar una observación confirmada también alimenta la evidencia efectiva de retirada B19/B17 a partir de su fecha real: el intento pasa a pendiente/retirado en esos indicadores, sin reescribir el log. La impugnación B19 bloquea igualmente el repaso/confirmación B24. Rechazar una propuesta todavía no confirmada solo rechaza guardarla; no invalida automáticamente el resultado del ejercicio. Si falta catálogo/autoridad tras restaurar, se conserva la confirmación histórica pero no se muestra como activa ni se permite repasar hasta renovar respaldo.

Límites B16 conservados: ZIP sin cifrar/firmar, datos propios de confianza, 1.000 eventos educativos por copia, sin truncado. No protege frente a un propietario que modifique sus archivos. Las URLs se muestran offline como metadatos seleccionables; B24 no las abre ni hace solicitudes de red. No incorpora obras externas o dependencias nuevas. Lógica/explicaciones originales para el encargo personal, autoría operativa Codex/GPT-6, revisión exacta del servicio no expuesta; sin permiso de redistribución general supuesto.

## Verificación y límites

[Comandos, resultados reales e incidencias](../prototipo_b07n/evidencias/b24/RESULTADOS.md), [punto de reanudación tras el primer recorrido útil](../prototipo_b07n/evidencias/b24/REANUDAR.md). R05 recibe este registro acotado y su repaso; **R13 y G5 siguen abiertos**. Compilación Android no es ejecución Android/Moto. Las 57 celdas físicas B13 permanecen NOT_RUN. Sin B25, corrector generativo, modelos, ajustes FSRS, cambios de audio, sincronización o inicio de las cuatro semanas B20.
