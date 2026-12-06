# B26 · resultados y recorrido local

06/12/2026, Europe/Madrid. **Motor local implementado; LAN BLOCKED y deshabilitada.**
[Contrato, datos, conflictos, migración y bloqueo exacto](../../../documentacion_tecnica/B26_SYNC_EVENTOS.md).
No es sincronización PC↔Moto. No se cierran R14/NF02/G7/G8 completos ni las 57 pruebas
físicas B13; el merge de B25 conserva únicamente su aceptación parcial documentada.

## Checkout y alcance

Ruta `C:/Users/USUARIO/Documents/Euskera/EUSKERA_PAQUETE_REVISADO_CODEX`, rama
`p4/b26-sync-eventos-lan`, HEAD inicial y final
`cde8cfce77746cc20bbd350998d6542bb6ea59d3`. Al comenzar: árbol limpio y
`git merge-base --is-ancestor <SHA> HEAD` salida 0. No fetch, cambio de copia,
recreación de rama, commit, push, PR ni merge. Cambios de tests anteriores se limitan
al valor esperado del esquema actual 4 y versión futura 5; no se eliminan aserciones.
[Comandos de verificación y estado final](CHECKOUT_Y_ALCANCE.json).

Revisados AGENTS, HANDOFF, informe/PEDAGOGY, B26 del backlog, R14/F51–F52/NF02,
G7/G8, arquitectura/modelo/privacidad, B16, gateway B21 y evidencia B25. La autorización
expresa del encargo permite desarrollo tras el límite documental histórico de AGENTS.

## Comprobación del motor JVM y regresión B16/B25

**PASS 243/243 métodos JVM con el runner estándar de Gradle**, 19 suites: 18 B26 + 225 de regresión. Cero fallos, errores u omitidos. [Log final](STANDARD_UNSANDBOXED.txt), [casos y hashes](COMPROBACIONES_B26.json). Incluye el caso final de B16 divergente con tombstone, máximo Lamport tras orden invertido y rechazo de payload numérico anidado.

Clase nueva `EventSyncTests`: **18 métodos**, con dos perfiles y repositorios reales
del producto, fixture sintético admitido solo por autoridad de test y un caso con
la unidad B20 distribuida/admisión personal real. Incluye:

- Ambos estudian sin intercambio: dos intentos distintos y dos valoraciones; después
  convergen y continúan desde producción/revisión, sin saltarse fases.
- Duplicado, claves estables, pérdida de acuse, cierre/reapertura de ambos Store,
  reenvío del mismo lote y cero escrituras en el receptor al repetirlo.
- Entrega invertida con hueco de secuencia; cursor no adelanta el hueco; conserva
  máximo Lamport numérico y una edición posterior supera toda la historia observada.
- Ediciones concurrentes, desempate UUID con igual Lamport, dos versiones preservadas;
  valoraciones simultáneas y relojes 2001/2046, ambos repasos conservados y FSRS igual
  en ambos perfiles, sin sumar estados. Originales UTC intactos.
- Excepción tras operación 0/2 y antes de COMMIT; fallo SQL al proyectar, rollback de
  diario, tarjetas, progreso y cursores; reintento sin pérdida/duplicado.
- Borrado frente a edición concurrente, lote atrasado, B16 antiguo, copia posterior
  restaurada dos veces, instalación nueva con copia anterior y clon SQLite atrasado.
  B16 continúa rechazando historia divergente incluso si el snapshot contiene borrado.
- Rechazo de origen/UUID divergente, dos UUID legados para la misma acepción, versión
  futura, campos extra, JSON duplicado, lote/elementos excesivos y objeto privado
  escondido en un campo numérico. Borradores/medios/tipos reservados excluidos.
- Autorización local, receptor incorrecto, recibo incorrecto y revocación del harness.
  Estos casos **no son pruebas TLS ni de autorización de red**.
- Migración v3→v4 con datos/lección/tarjeta/repaso, fallo antes/después del DDL y tras
  escribir versión, mismo esquema/datos tras rollback, reapertura y copia v3 intacta.

La regresión completa conserva B16 (16 escenarios), contenido/B20, FSRS/vectores,
B24, Unicode, datos previos, audio sintético y rollback anterior. CI descubre la clase
nueva automáticamente; `.github/workflows/ci.yml` no cambia. Es comprobación local
del runner de CI, sin ejecución remota de GitHub ni PR. Python B09:
`python -m unittest discover -s contenido_b09 -v` desde raíz, **28/28 PASS** ([log](B09.txt)).

Comando del runner estándar, desde `prototipo_b07n`:

```powershell
.\evidencias\b26\run-checks.ps1 -Block Standard
```

El script reutiliza JBR21 de Android Studio, Gradle 9.6.0/caché local y SDK existente,
`--offline --no-daemon`, mediante el launcher B13. No instala dependencias ni cambia
configuración global. `b13/restricted.init.gradle` dirige evidencia histórica a `build`.
Alternativa reproducible de las mismas clases JUnit, sin worker Gradle:

```powershell
.\evidencias\b26\run-checks.ps1 -Block Unit
.\evidencias\b26\run-checks.ps1 -Block Regression
```

## Comprobación Windows

**PASS los cinco recorridos Windows existentes**, sin rebajar aserciones:
`uiSmoke`, `personalPracticeWindows`, `errorObservationWindows`,
`guidedTurnPracticeWindows`, `guidedConsultationWindows`. [Log completo](WINDOWS.txt).
Incluye el negativo controlado: el mismo verificador rechaza una tarjeta persistida
ausente (`expected FAIL`), y el positivo exporta B16, importa dos veces en destino
vacío y reabre otra JVM con misma fecha/progreso/tarjeta desde UI; B20 sin gateway,
Progreso, ausencia de banco, B22–B24 preservados. No automatiza el diálogo nativo de
Windows ni prueba auriculares/micrófono real o Moto.

```powershell
.\evidencias\b26\run-checks.ps1 -Block Windows
```

Tras las correcciones del motor se repitió `:desktop:uiSmoke`: **PASS**, positivo completo y negativo controlado conservados ([log final](WINDOWS_FINAL_SMOKE.txt)). Comando real: `.\evidencias\b13\run-checks.ps1 -Tasks ":desktop:uiSmoke"`.

## Comprobación de compilación Android

**PASS compilación APK, Kotlin/ensamblado AndroidTest y lintDebug**, manteniendo minSdk23 y sin supresiones ni NewApi ([log](ANDROID.txt)). Se confirma además que las tareas corresponden a las fuentes finales ([log de comprobación final](ANDROID_FINAL.txt)); tareas sin cambios pueden figurar UP-TO-DATE. No equivale a ejecución de tests Android.

```powershell
.\evidencias\b26\run-checks.ps1 -Block Android
```

Compilar APK/AndroidTest/lint no ejecuta el motor en Android. **B26 emulador y Moto:
NOT_RUN**. No se reinstala ni se borra un perfil real. Evidencia B25 de 16 B16 y 27
contenido instrumentados/emulador API36 se conserva, no se atribuye a este build.
Concesión/revocación de micro, audibilidad y 57 físicos B13 siguen pendientes.

## Comprobación del transporte LAN

**BLOCKED**: `LanSync.enabled=false`, conexión rechazada. Faltan TLS mutuo/pinning,
pairing explícito unido a identidad, rechazo medido de certificados incorrectos,
revocación del canal y cliente/credenciales Android Keystore (integración con almacén
seguro Windows). B21 conserva HTTP exclusivamente `127.0.0.1`; no se toca bind,
firewall, permisos o ajustes globales. Pruebas de certificado/par no autorizado por
red/revocación TLS no ejecutables sin ese transporte. UUID/autorizar par local del
harness no sustituye autenticación ni emparejamiento seguro.

## Recorrido corto para probarlo

En PowerShell, desde la copia autorizada:

```powershell
Set-Location C:\Users\USUARIO\Documents\Euskera\EUSKERA_PAQUETE_REVISADO_CODEX\prototipo_b07n
.\evidencias\b26\run-checks.ps1 -Block Demo
```

La tarea `:desktop:syncProfiles` crea dos perfiles **sintéticos nuevos** bajo
`desktop/build/b26-demo/<UUID>` y muestra la ruta. No abre tu perfil personal.
Ambos completan pasos/ejercicio y guardan/valoran la misma acepción sin intercambiar
datos: salida `intentos A=1, B=1`. Después autoriza el enlace **local en el
harness**, aplica lotes/acuse en ambas direcciones y comprueba historias idénticas:
`intentos=2, repasos=2, siguiente=production`. Finalmente borra en A, aplica el lote
y exige ausencia de tarjeta en B. Cada ejecución usa directorios nuevos.

**Demo PASS** ([salida real](DEMO.txt)); [recuentos/hash de ambos perfiles](DEMO_PERFILES.json).
No usa ZIP como transporte ni abre sockets: el motor intercambia bytes directamente
entre los Store aislados. Para probar fallos/reapertura/copia antigua, ejecutar el
bloque `Unit` anterior; son aserciones automáticas, sin interfaz nueva de sincronización.
B16 conserva sus botones/UI de copia manual y validación de conflictos.

## Incidencias y límites observados

- Runner estándar dentro del sandbox: **BLOCKED** antes de ejecutar pruebas por
  `Permission denied: getsockopt` al conectar Test Executor a loopback ([log](STANDARD.txt)).
  Repetido fuera del sandbox con las mismas fuentes/dependencias y sin ajustes globales.
- Primera compilación de tests B26 falló por sombreado de un parámetro y paréntesis;
  corregidos ([registro](UNIT_INITIAL_COMPILE.txt)). Primera ejecución: 15/16, fallo
  del fixture al intentar reinstalar fuente ya existente al reabrir; corregido usando
  apertura del catálogo existente ([registro](UNIT_INITIAL_FIXTURE.txt)). Siguiente
  pasada inicial 16/16 ([registro](UNIT.txt)); la batería final ampliada es la del runner estándar.
- Revisión final: máximo Lamport requiere `CAST(? AS INTEGER)` porque Store enlaza
  parámetros TEXT; se añade comprobación de máximo conservado tras invertir entrega
  y edición causal posterior. Se endurecen tipos anidados y B16 conserva rechazo de
  historiales divergentes incluso en snapshots con tombstone.
- No corte eléctrico físico, volumen de producto, protocolo de compactación, UI para
  resolver dos IDs legados, resistencia a escritores externos/malware ni borrado forense.
  Un perfil vacío con solo copia anterior no conoce un borrado posterior hasta reconciliar;
  si se pierden todos los tombstones no es posible deducirlo. Diario y copias antiguas
  pueden conservar texto histórico. Catálogo/autoridad se instalan por separado.

[Resumen estructurado/casos y hashes de fuentes](COMPROBACIONES_B26.json).
