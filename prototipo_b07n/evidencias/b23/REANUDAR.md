# Punto de reanudación B23 tras primer recorrido útil

Guardado el 06/12/2026 tras el checkpoint real `2026-12-06T01:33:59.773083200Z` (02:33:59 Europe/Madrid), antes de ampliar a los otros modos y a regresión completa.

Copia `C:\Users\USUARIO\Documents\Euskera\EUSKERA_PAQUETE_REVISADO_CODEX`, rama `p3/b23-conversacion-por-turnos`; HEAD `70d13e9a9c893ea0e7841bea54aa1a089bc5ae85`, árbol inicialmente limpio. Sin fetch, cambio de rama/copia, commits, push, PR ni merge. Cambios B23 locales sin commit.

**PASS**: `./evidencias/b23/run-checks.ps1 -Block First`, main Windows normal, catálogo B20 de producto y ventana Compose real; únicamente perfil temporal aislado. Abrir unidad → Práctica guiada por turnos → ayuda por defecto al final de sesión → cuatro respuestas sintéticas propias distintas, con elección explícita de propuestas alternativas → originales completos conservados en contexto → ayuda ausente en pasos intermedios → consulta B22 de variantes/fuente exacta visible al terminar → cerrar normalmente. Sin autoridad/proveedor/UI/abridor sustitutos. No se abrió navegador en este primer recorrido. [Comando y salida](PRIMER_RECORRIDO.txt), [log del proceso](PRIMER_WINDOWS.txt), [resultado](PRIMER_RESULTADO.txt). Perfil temporal eliminado por harness. 9/9 pruebas nuevas JVM PASS antes del recorrido; una anotación de visibilidad de copia se añadió después del primer unitario y compiló en First.

Gateway B21 sin arrancar; `netstat -ano -p tcp` no mostró listener en 8765 antes de First. Código sin cliente de proveedor. No se afirma desconexión física. Ningún audio B23; pruebas físicas B13 57 NOT_RUN; B06/B08.IA/G5/R12 pendientes.

Para retomar desde `prototipo_b07n`:

```powershell
git status --short
git branch --show-current
git merge-base --is-ancestor 70d13e9a9c893ea0e7841bea54aa1a089bc5ae85 HEAD
./evidencias/b23/run-checks.ps1 -Block First
```

Siguiente trabajo en este punto: modos TURN/NONE completos, cancelar con borrador y con consulta abierta y reiniciar, inspección visual adicional, regresión JVM y Windows (B20/B22/smoke conservado), compilación/lint Android separada de ejecución. Una integración conservadora posterior al lanzamiento de First marca ayuda en el intento B20 activo al abrir B23; se comprobará con el Windows ampliado. No hay corrección libre ni respuestas de interlocutor.

Este checkpoint se conserva aunque el trabajo posterior termine; resultados finales en [RESULTADOS](RESULTADOS.md). No usar la práctica guiada ni pruebas técnicas para cerrar G5/R12.
