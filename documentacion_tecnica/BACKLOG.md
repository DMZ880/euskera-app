# Backlog concreto para desarrollo posterior

No iniciado. Estimaciones S/M/L/XL = baja/media/alta/muy alta complejidad relativa; horas P0 orientativas sumadas dentro del rango ROADMAP. Las tareas posteriores se estiman por fase hasta descomposición; las de autoría no se dan por resueltas mediante generación de código. Cada tarea incluye objetivo, dependencias, requisitos y aceptación.

## B00. Registrar hardware y entorno

- **Fase / prioridad:** P0 / P1.
- **Descripción y objetivo:** Completar RAM, disco y variante Moto sin cambios.
- **Dependencias:** Ninguna.
- **Requisitos:** NF04,NF07; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Inventario firmado por fecha; desconocidos explícitos.
- **Pruebas necesarias:** Lectura no invasiva; no instalar.
- **Complejidad estimada:** S / 2–4 h.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B01. Cerrar corpus y permisos de validación

- **Fase / prioridad:** P0 / P1.
- **Descripción y objetivo:** Evitar resultados sin referencia o derechos.
- **Dependencias:** B00.
- **Requisitos:** R08,R11,R12; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Dataset versionado y consentimiento; splits por hablante/texto.
- **Pruebas necesarias:** Auditar manifiesto y separación de splits.
- **Complejidad estimada:** M / 6–12 h.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B02. Fijar candidatos y licencias

- **Fase / prioridad:** P0 / P1.
- **Descripción y objetivo:** Ensayo reproducible sin latest mutable.
- **Dependencias:** B01.
- **Requisitos:** R08,NF06; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Repo/revisión/hash/runtime/cuanti/licencia por artefacto.
- **Pruebas necesarias:** Verificar hashes y condiciones antes de descargar.
- **Complejidad estimada:** S / 2–4 h.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B03. Comparar ASR eu

- **Fase / prioridad:** P0 / P1.
- **Descripción y objetivo:** Elegir transcripción para habla L2.
- **Dependencias:** B02.
- **Requisitos:** R12; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** G1 ejecutado con errores preservados y métricas por grupo.
- **Pruebas necesarias:** WER/CER, silencio, acento, ruido y RTF.
- **Complejidad estimada:** L / 6–12 h.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B04. Comparar tutor y recuperación

- **Fase / prioridad:** P0 / P1.
- **Descripción y objetivo:** Detectar reglas inventadas y falsa corrección.
- **Dependencias:** B02.
- **Requisitos:** R11,R13; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** G2/G3 con referencias; decisión por candidato.
- **Pruebas necesarias:** Banco eu/es reservado y revisión humana.
- **Complejidad estimada:** L / 8–16 h.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B05. Comparar TTS y frontend

- **Fase / prioridad:** P0 / P1.
- **Descripción y objetivo:** Elegir voz lingüísticamente apta.
- **Dependencias:** B02.
- **Requisitos:** R12,R04; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** G4 y prueba frontend Windows o bloqueo documentado.
- **Pruebas necesarias:** Escucha ciega, normalización, contrastes y RTF.
- **Complejidad estimada:** L / 6–12 h.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B06. Medir cascada integrada

- **Fase / prioridad:** P0 / P1.
- **Descripción y objetivo:** Comprobar memoria/latencia real.
- **Dependencias:** B03,B04,B05.
- **Requisitos:** R12,NF07; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** G5 sin OOM; frío/caliente separados; decisión escrita.
- **Pruebas necesarias:** 30 sesiones, cancelación, contexto y p95.
- **Complejidad estimada:** L / 6–12 h.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B07. Spike de stack y persistencia

- **Fase / prioridad:** P0 / P1.
- **Descripción y objetivo:** Congelar versiones realmente compatibles.
- **Dependencias:** B00,B02.
- **Requisitos:** R01,R07,NF08; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Windows y Android compilan/abren; audio y SQLite mínimos.
- **Pruebas necesarias:** Instalación, permiso micro y migración mínima.
- **Complejidad estimada:** M / 4–8 h.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B08. Decidir continuidad por módulo

- **Fase / prioridad:** P0 / P1.
- **Descripción y objetivo:** Evitar construir sobre una promesa fallida.
- **Dependencias:** B03–B07.
- **Requisitos:** R09; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Informe experimental PASS/FAIL/BLOCKED y scope acordado.
- **Pruebas necesarias:** Revisión de evidencia y comparación de gates.
- **Complejidad estimada:** S / 1–3 h.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B09. Diseñar manifiesto de contenido

- **Fase / prioridad:** P1 / P1.
- **Descripción y objetivo:** Garantizar revisión y derechos.
- **Dependencias:** B08.
- **Requisitos:** R02,R08; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Esquema de fuente/permiso/revisor/versión y unidad piloto.
- **Pruebas necesarias:** Rechazar paquete sin permisos/metadatos.
- **Complejidad estimada:** M.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B10. Persistir eventos y migraciones

- **Fase / prioridad:** P1 / P1.
- **Descripción y objetivo:** Conservar intentos y memoria.
- **Dependencias:** B07,B09.
- **Requisitos:** R07,NF02; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Modelo DATA_MODEL aplicado con backup y replay.
- **Pruebas necesarias:** Migración vieja, rollback, intento incompleto.
- **Complejidad estimada:** L.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B11. Motor de evaluación determinista

- **Fase / prioridad:** P1 / P1.
- **Descripción y objetivo:** Admitir variantes correctas.
- **Dependencias:** B09,B10.
- **Requisitos:** R03; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Tipos hueco, orden y traducción con needs_review.
- **Pruebas necesarias:** Variantes eu, Unicode y negativos cercanos.
- **Complejidad estimada:** L.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B12. Lección completa A1

- **Fase / prioridad:** P1 / P1.
- **Descripción y objetivo:** Primera herramienta educativa útil.
- **Dependencias:** B09,B11.
- **Requisitos:** R02,R04; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Situación→input→práctica→producción→repaso, revisados.
- **Pruebas necesarias:** Recorrido completo y tarea nueva.
- **Complejidad estimada:** L.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B13. Reproductor y grabadora

- **Fase / prioridad:** P1 / P1.
- **Descripción y objetivo:** Practicar audio sin IA obligatoria.
- **Dependencias:** B07,B10.
- **Requisitos:** R04,NF03; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Permiso en contexto, comparar y borrar sin capturas ocultas.
- **Pruebas necesarias:** Auriculares, denegación, suspensión y cancelación.
- **Complejidad estimada:** M.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B14. Vocabulario y tarjetas

- **Fase / prioridad:** P1 / P1.
- **Descripción y objetivo:** Convertir consulta en recuperación contextual.
- **Dependencias:** B10,B12.
- **Requisitos:** R05; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Selección de palabra añade acepción/frase editable.
- **Pruebas necesarias:** Duplicados, varias acepciones y offline.
- **Complejidad estimada:** M.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B15. Repaso FSRS

- **Fase / prioridad:** P1 / P1.
- **Descripción y objetivo:** Programar memoria reproducible.
- **Dependencias:** B14.
- **Requisitos:** R05,NF02; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Replay determinista con versión y carga ajustable.
- **Pruebas necesarias:** Vectores oficiales, DST, olvido y aplazamiento.
- **Complejidad estimada:** M.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B16. Exportación e importación

- **Fase / prioridad:** P1 / P1.
- **Descripción y objetivo:** Tener respaldo antes de sincronizar.
- **Dependencias:** B10,B15.
- **Requisitos:** R07,NF02; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Paquete validado y restauración sin pérdida.
- **Pruebas necesarias:** Doble importación, archivo corrupto, versión antigua.
- **Complejidad estimada:** M.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B17. Prerrequisitos y plan adaptativo

- **Fase / prioridad:** P2 / P2.
- **Descripción y objetivo:** Ajustar trabajo por evidencia.
- **Dependencias:** B11,B15.
- **Requisitos:** R06; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Recomienda y explica sin bloquear por intento dudoso.
- **Pruebas necesarias:** Ayudas, pending, transferencia y evidencia antigua.
- **Complejidad estimada:** L.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B18. Banco A1 y evaluaciones reservadas

- **Fase / prioridad:** P2 / P2.
- **Descripción y objetivo:** Separar práctica de medición.
- **Dependencias:** B12,B17.
- **Requisitos:** R06,R15; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Paquete revisado y banco fuera de RAG.
- **Pruebas necesarias:** Revisión por destreza y fuga de preguntas.
- **Complejidad estimada:** L.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B19. Panel de progreso

- **Fase / prioridad:** P2 / P2.
- **Descripción y objetivo:** Mostrar decisiones útiles.
- **Dependencias:** B10,B17.
- **Requisitos:** R06,R10; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Tiempo activo, retención y cobertura, sin certificado.
- **Pruebas necesarias:** Inactividad, poco dato y corrección retractada.
- **Complejidad estimada:** M.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B20. Piloto de cuatro semanas

- **Fase / prioridad:** P2 / P2.
- **Descripción y objetivo:** Observar retención y transferencia.
- **Dependencias:** B18,B19.
- **Requisitos:** R15; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Muestras nuevas y límites de inferencia documentados.
- **Pruebas necesarias:** Comparación inicial/diferida y registro de uso.
- **Complejidad estimada:** L + tiempo de observación.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B21. Gateway personal y autenticación

- **Fase / prioridad:** P3 / P2.
- **Descripción y objetivo:** Aislar modelos y proteger acceso.
- **Dependencias:** B08,B10.
- **Requisitos:** R09,R14,NF03; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Loopback default, pairing, token y revocación.
- **Pruebas necesarias:** Sin credencial, token viejo, límite de audio.
- **Complejidad estimada:** L.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B22. Tutor con citas y abstención

- **Fase / prioridad:** P3 / P2.
- **Descripción y objetivo:** Integrar solo calidad aprobada.
- **Dependencias:** B04,B21.
- **Requisitos:** R11,R13; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Contrato supported/uncertain/abstain y fuentes abribles.
- **Pruebas necesarias:** G2/G3 de regresión; documento adversario.
- **Complejidad estimada:** L.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B23. Conversación libre por turnos

- **Fase / prioridad:** P3 / P2.
- **Descripción y objetivo:** Practicar sin guion cerrado.
- **Dependencias:** B06,B13,B21.
- **Requisitos:** R12; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Contexto, cancelar y modo de corrección configurables.
- **Pruebas necesarias:** G5 integrado y desconexión a mitad.
- **Complejidad estimada:** L.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B24. Registro de errores confirmados

- **Fase / prioridad:** P3 / P2.
- **Descripción y objetivo:** No penalizar errores del reconocedor.
- **Dependencias:** B22,B23.
- **Requisitos:** R05,R13; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Propuesta→confirmación/retractación→repaso.
- **Pruebas necesarias:** ASR equivocado y variantes válidas.
- **Complejidad estimada:** M.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B25. Paridad Android offline

- **Fase / prioridad:** P4 / P2.
- **Descripción y objetivo:** Completar experiencia en Moto real.
- **Dependencias:** B12–B19.
- **Requisitos:** R01,R09; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Todas las tareas de núcleo funcionan sin PC.
- **Pruebas necesarias:** G8, rotación, permisos y recuperación.
- **Complejidad estimada:** L.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B26. Sync por eventos en LAN

- **Fase / prioridad:** P4 / P2.
- **Descripción y objetivo:** Continuar entre dispositivos.
- **Dependencias:** B16,B21,B25.
- **Requisitos:** R14,NF02; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Idempotencia, conflicto y borrado consistentes.
- **Pruebas necesarias:** G7, relojes y red intermitente.
- **Complejidad estimada:** L.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B27. Accesibilidad y seguridad transversal

- **Fase / prioridad:** P4 / P2.
- **Descripción y objetivo:** Cerrar flujo de datos y controles.
- **Dependencias:** B13,B21,B25,B26.
- **Requisitos:** NF03,NF05; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Foco/lector, borrado completo y logs mínimos.
- **Pruebas necesarias:** G7/G8 y mapa de datos.
- **Complejidad estimada:** L.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B28. Licencias e instaladores públicos

- **Fase / prioridad:** P5 / P2.
- **Descripción y objetivo:** Preservar futura distribución.
- **Dependencias:** B20,B27.
- **Requisitos:** R08,NF10; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Manifiesto completo, ninguna obra desconocida empaquetada.
- **Pruebas necesarias:** Auditoría de artefactos, instalación limpia.
- **Complejidad estimada:** L.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B29. Documentación y mantenimiento

- **Fase / prioridad:** P5 / P2.
- **Descripción y objetivo:** Permitir soporte reproducible.
- **Dependencias:** B28.
- **Requisitos:** NF06,NF09; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Guías, backups, cambios, limitaciones y selección backend.
- **Pruebas necesarias:** Usuario nuevo sigue instalación sin intervención del autor.
- **Complejidad estimada:** M.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B30. Investigar CAPT eu

- **Fase / prioridad:** PX / P3.
- **Descripción y objetivo:** Determinar si diagnóstico fonético es defendible.
- **Dependencias:** B01,B05,B08.
- **Requisitos:** R16; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** G6 o informe NO-GO; sin puntuación engañosa.
- **Pruebas necesarias:** Fonemas/variedades/hablantes no vistos.
- **Complejidad estimada:** Investigación, sin horas comprometidas.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B31. Evaluar IA Moto autónoma

- **Fase / prioridad:** Opcional / P3.
- **Descripción y objetivo:** Comprobar opción sin PC.
- **Dependencias:** B03–B06,B25.
- **Requisitos:** R18; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Comparación eu y consumo sostenido con variante real.
- **Pruebas necesarias:** G1/G2/G4/G8 adaptados a móvil.
- **Complejidad estimada:** Investigación.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## B32. Ampliar A2/B1 y después B2

- **Fase / prioridad:** Posterior / P2.
- **Descripción y objetivo:** Completar currículo con revisión.
- **Dependencias:** B20.
- **Requisitos:** R15; consultar REQUIREMENTS y matriz funcional.
- **Criterios de aceptación:** Mapa de descriptores, contenido y evidencias por nivel.
- **Pruebas necesarias:** Tareas nuevas y revisión externa.
- **Complejidad estimada:** XL, autoría separada.
- **Resultado esperado:** evidencia y documentación actualizadas, sin funciones marcadas completas por una demo aislada.

## Reglas de ejecución

Empezar por B00–B08 tras aprobación del usuario. Mantener relación tarea→requisito→prueba→resultado. No continuar una dependencia crítica con FAIL sin registrar reducción de alcance o alternativa validada. BLOCKED por revisión/derechos no significa PASS. [TESTING](TESTING.md), [ROADMAP](ROADMAP.md) y [AGENTS](AGENTS.md) gobiernan el orden.

