# Punto de reanudación tras el primer recorrido útil

Guardado el **06/12/2026, 00:25 Europe/Madrid**, después del checkpoint real `2026-12-05T23:24:48.046216500Z`, antes de ampliar a la regresión completa.

Copia: `C:\Users\USUARIO\Documents\Euskera\EUSKERA_PAQUETE_REVISADO_CODEX`; rama preparada `p3/b22-tutor-citas-abstencion`; HEAD `6f9247b6f81b9eb12f722bf37ae0d404ae03164a`, sin commits nuevos. Árbol inicialmente limpio; cambios B22 sin commit. No fetch, cambio de rama/copia, push, PR o merge.

Comprobado en la ventana real del `main` Windows normal con catálogo B20 incorporado y perfil temporal: abrir B20 → **Consultar una duda** → buscar `presentarme sin ni` → elegir ficha `variants` → explicación española con tres modelos eu y estado supported → URL HABE página PDF 2 → **Abrir fuente** → entrega al navegador del sistema. [Log](PRIMER_WINDOWS.log), [comando completo](PRIMER_RECORRIDO_WINDOWS.txt), [resultado](PRIMER_RESULTADO.txt). El navegador Brave abrió `A1E01i.pdf` como ventana/pestaña observada aparte del test. No se inyectó autoridad ni un abridor falso. Perfil de prueba eliminado por el harness, sin datos personales.

12/12 nuevas pruebas JUnit B22 PASS antes de ese recorrido. Primera ejecución restringida: apertura del navegador FAIL, mensaje recuperable/URL copiable visibles. La repetición autorizada fuera del sandbox usa exactamente el mismo código y abre correctamente; no se cambia ninguna política del SO/app. `netstat` sin listener B21 en 8765 antes/después, ningún proceso Python observado; no se arrancó el gateway. Un sondeo socket devolvió 10013 por restricción del entorno y **no** se usa como demostración de puerto cerrado. CIM sin acceso, registrado como límite.

Para retomar desde `prototipo_b07n`:

```powershell
git status --short
git branch --show-current
git merge-base --is-ancestor 6f9247b6f81b9eb12f722bf37ae0d404ae03164a HEAD
./evidencias/b22/run-checks.ps1 -Block First
```

La prueba `First` abre el navegador y necesita acceso de escritorio normal. No sustituir el abridor por simulación para obtener PASS. Para uso personal, seguir [uso Windows](../../../documentacion_tecnica/B22_CONSULTA_GUIADA.md). No usar fixtures ni importar aprobaciones. Conservar todo cambio existente si se interrumpe.

Trabajo siguiente en este punto: comprobación visual de página/ventana, recorrido `Windows` ampliado (equivalente es/eu, parcial, abstención, B20 después de consulta, smoke existente y B20/reapertura), regresión JVM completa y compilación/lint Android separados de ejecución. Registrar resultados finales en [RESULTADOS](RESULTADOS.md); este documento conserva el checkpoint intermedio aunque se complete lo posterior. B04/B08.IA/G2/G3 y revisión externa siguen pendientes.
