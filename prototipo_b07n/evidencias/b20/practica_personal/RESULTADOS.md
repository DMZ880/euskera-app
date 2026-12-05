Práctica personal de lectura disponible en Windows

05/12/2026, Europe/Madrid. Continuación de `p2/b20-piloto-cuatro-semanas` en `C:/Users/USUARIO/Documents/Euskera/EUSKERA_PAQUETE_REVISADO_CODEX`, HEAD/base `ae4bd4f1ccf2db9f92e554d7d581979578f4f856`, ancestro verificado localmente. Había preparación documental B20; sus siete archivos originales se conservan **sin cambios**, comprobados por SHA-256 en [registro de inicio](INICIO_PRACTICA.json). Sin fetch, copia alternativa, recreación de rama, acceso al perfil personal, contacto externo, commit, push, PR ni merge.

## Qué puede estudiar el usuario

[Quién es quién en el taller](../../../../contenido_personal_b20/README.md): 12 pasos y 9 ejercicios originales, con lectura de interlocutores/nombres, huecos con personas de izan, intención comunicativa, reconstrucción de un modelo, varias presentaciones válidas e interpretación libre sin nota automática. 37 artefactos, nivel editorial **A1 propuesto**, no nivel concedido al alumno. Correcciones y cada variante aceptada tienen [referencias precisas](../../../../contenido_personal_b20/REFERENCIAS.md) y [dossier ejecutable](../../../desktop/src/main/resources/personal-practice/checks.json).

El arranque normal de `:desktop:run` incorpora esta unidad: **Actualizar lecciones → Quién es quién en el taller · lectura inicial**. No requiere fixture, revisor ficticio ni autoaprobación en UI. Usa el perfil habitual y sus overrides existentes; las pruebas siguientes emplearon únicamente un directorio aislado para no consumir progreso del usuario. [Instrucciones completas y procedencia](../../../../contenido_personal_b20/README.md).

Estado visible: **práctica personal contrastada con fuentes · sin revisión profesional**. Fuentes institucionales consultadas: HABE (guía Bagoaz A1E01, p. PDF 2, §§3.1–3.2), Euskaltzaindia (§§13.3.1a/13.3.3a y 13.10.3a) e Instituto Vasco Etxepare (tabla izan, p. PDF 21). Se aplicaron los patrones a textos/situaciones nuevos; no se incorporaron obras de terceros. Permiso privado por artefacto y limitaciones en [ORIGEN_PERSONAL](../../../../contenido_personal_b20/ORIGEN_PERSONAL.md).

## Comprobaciones ejecutadas

| Área | Resultado real |
|---|---|
| JVM Windows, fuentes y recursos finales | **PASS 190/190**: 180 regresiones anteriores + 10 pruebas personales. JavaExec/JUnitCore existente; no se atribuye ejecución al worker `:desktop:test`. [Log final](FINAL.txt) |
| Unidad real en arranque normal Windows | **PASS**, tres JVMs: primera sesión, reapertura a mitad y reapertura con recorrido completo. Ventana Compose real accionada/leída por accesibilidad Java; sin inyectar contenido/autoridad de tests. [Resumen](WINDOWS_result.txt), [primera](WINDOWS_first.log), [continuación](WINDOWS_resume.log), [reapertura final](WINDOWS_completed.log) |
| Smoke Windows anterior | **PASS**, nueve sesiones positivas y mismo fallo controlado `UI_ASSERT[REOPEN_CARD]`, salida 1 esperada dentro del test negativo. No se rebajan aserciones; solo se hace reutilizable el helper de accesibilidad. [Resumen](SMOKE_result.txt), logs `SMOKE_*` |
| Integridad y admisión | PASS: recursos/dossier fijados por hash, 37 tamaños/hashes comprobados; manipulación/revisión no concedida bloqueadas, permisos ausentes y concesión/definición/fuentes ausentes bloqueados, retirada respetada |
| Respuestas y límites | PASS: variantes documentadas con/sin ni, formas de persona distintas, negativas enumeradas, desconocidos pendientes, orden alternativo pendiente e interpretación libre pendiente incluso coincidente; puntos internos no se borran |
| Persistencia/B16 | PASS: recorrido completo y originales/traza personal, exportación v2, doble restauración, reapertura y reconstrucción del progreso. B17 conserva las 9 observaciones personales sin tratarlas como confirmadas competentes |
| Empaquetado de recursos principal | PASS: originales/dossier idénticos dentro del JAR de `main`; sin UiSmokeFixture ni PersonalPracticeTests. No es prueba de instalador |
| Python B09 | **PASS 28/28**, [log](B09_TESTS.txt) |
| Cuarentena estricta | B09 y B12 originales: **quarantined, salida 2**; unidad personal nueva: también quarantined en CLI estricta, admitida únicamente por la capacidad personal explícita. [B09](B09_QUARANTINE.json), [B12](B12_QUARANTINE.json), [personal estricto](PERSONAL_STRICT_QUARANTINE.json) |
| Android | `assembleDebug` y `compileDebugAndroidTestKotlin` **PASS de compilación**; lint **PASS: 0 errores, 5 warnings, 3 hints**, [informe](LINT_ANDROID.txt). No ejecución Android ni unidad habilitada por defecto en Android |

En la ventana real se contestó primero Iker y luego Nahia en lectura, zara/naiz en primera persona, zera/zara en segunda, B/A en intención, fichas de pregunta, da en tercera, Xabi naiz como variante y Peru en el encuentro nuevo. Cada envío mostró explicación/fuente; zera y la interpretación propia quedaron pendientes sin penalización. Cierre normal al llegar a la tarea 4 y nueva JVM retomándola; tercer proceso conservó el recorrido enviado. Progreso no añadió rechazos competentes y Evaluaciones continuó sin banco disponible.

[Registro estructurado, hashes de código/recursos y límites](COMPROBACIONES_PRACTICA_B20.json). No son respuestas de un alumno real ni resultados de aprendizaje: es validación técnica sobre el material real que se entrega.

## Comandos reproducibles

Desde `prototipo_b07n`, PowerShell; JBR21/SDK/caché existentes, sin descargas o ajustes globales:

```powershell
.\evidencias\b20\practica_personal\run-checks.ps1
```

Salida final **0**, `BUILD SUCCESSFUL`. Reutiliza el lanzador offline B13, ejecuta las mismas clases anteriores más `PersonalPracticeTests`, `:desktop:uiSmoke`, `:desktop:personalPracticeWindows`, compilación Android y lint. El task nuevo prueba la unidad de producción mediante el `main` normal; no usa `runDesktop` con catálogo inyectado. El smoke previo conserva sus fixtures exclusivamente como regresión del software.

Desde la raíz se ejecutaron además `python -m unittest discover -s contenido_b09 -v` y la CLI sobre los tres directorios: `contenido_b09/piloto`, `contenido_b12/piloto` y `prototipo_b07n/desktop/src/main/resources/personal-practice/identity`. Salidas **0, 2, 2, 2** respectivamente; no se guardan aprobaciones ficticias para hacerlos pasar.

## Cambios mínimos y límites

`DirectoryContentRepository.personalPractice` es una capacidad distinta del constructor estricto, con concesión sobre hash exacto, derechos existentes y fuentes por definición. `AdmissionBasis.SOURCE_CHECKED_PERSONAL` nunca equivale a `PROFESSIONAL_REVIEW`. No cambia el esquema B09/SQLite3/ZIP B16 v2. Los manifiestos mantienen `review=pending`, personas/fechas nulas y nivel propuesto; no se crean `DefinitionReview`. Las correcciones personales guardan `evidence=null` y sección separada `source_practice`; los verificadores estrictos B17/B19 no las convierten en evidencia competente.

`PersonalPracticeCatalog` solo instala los originales/dossier fijados en recursos de Windows. La incertidumbre de la generación IA se declara; no se rellena una revisión exacta de despliegue no expuesta. El banco reservado no recibe esa capacidad ni se rebajan sus condiciones. Los pilotos B09/B12 y fuentes/evidencias de audio B13/B19 permanecen intactos. Las 57 celdas físicas B13 siguen **NOT_RUN**.

NOT_RUN: eficacia educativa, revisión profesional, ejecución Android/Moto, instalación limpia, entrada física/accesibilidad completa y recuperación nativa para el piloto largo. La corrección offline está basada en fuentes y repertorio acotado, no es un corrector general. Permanecen la capacidad B16 de 1.000 eventos y los límites de los informes anteriores. Las cuatro semanas **no se inician**, no hay muestras reservadas nuevas, certificado, nivel del alumno, tutor, sincronización ni B21.

## Ajustes durante la comprobación

- [Compilación inicial](COMPILACION_INICIAL.txt): PASS Windows/Android.
- Primera batería personal: 7/8; una expectativa del nuevo test trataba el borrador ilustrativo B09 como cuerpo ejecutable B12. Se corrigió el test contra el comportamiento estricto existente: Kotlin lo rechaza por cuerpos no ejecutables; CLI editorial lo conserva en cuarentena. B12 sigue quarantined en ambos perfiles. No se cambió producto para aceptar ninguno. [Log](PRUEBAS_PERSONALES_INICIAL.txt).
- Siguiente comprobación: 8/8 y tres sesiones Windows PASS, conservadas en [log](PRUEBAS_Y_WINDOWS.txt) y `windows_inicial/`. Revisión posterior eliminó la política de ignorar puntos en cualquier posición: ahora las variantes con punto final se enumeran y los puntos internos quedan pendientes. Se añadieron controles de permisos/fuentes y la regresión final ejecutó los **190 tests**, ambos recorridos UI y compilación/lint con los recursos finales. `FINAL.txt` es la evidencia definitiva.
- La comprobación de empaquetado detectó CRLF en recursos sobre los que Git aplica LF. Se normalizaron los 39 JSON y se recalcularon tamaños/hashes y concesión, sin cambiar datos didácticos. [Integridad LF](INTEGRIDAD_LF.json): el hash de cada archivo bruto coincide con el de sus filtros Git. Tras ello se repitió la batería completa: 190/190 y ambos recorridos Windows PASS, salida 0. La ejecución previa se conserva en `FINAL_ANTES_LF.txt`; una repetición cancelada antes de normalizar queda en `INTERRUMPIDO_ANTES_LF.txt`, sin contabilizarla como PASS. No se repiten ni alteran los informes originales B20.
