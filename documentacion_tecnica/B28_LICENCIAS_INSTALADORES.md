# B28 · licencias e instaladores

[Guía de instalación, primer uso y copias B16](GUIA_INSTALACION_PRIMER_USO_COPIAS.md): entrada para quien recibe el MSI/APK local. [Checkpoint B29, tanda 1](../prototipo_b07n/evidencias/b29/RESULTADOS.md). Las referencias de abajo a «sin merge/no iniciar B29» son el estado histórico del cierre B28; el PR #27 se integró en `main` como `74f549f6348c5f582b98aa48d8a9e3c9fcda3b7e` el 07/12/2026. B29 continúa abierto.

07/12/2026. Entrega local de prueba **0.28.1**; sin publicación, commit, push, PR ni merge. [Resultados, inventarios, comandos, requisitos, huellas y límites](../prototipo_b07n/evidencias/b28/RESULTADOS.md). [Paquetes exactos](../prototipo_b07n/evidencias/b28/PACKAGES.json).

La variante `-PpublicTrial` excluye contenido personal B20 y los textos B22/B23/B24/B25 incrustados; conserva el flujo personal normal. B09/B12, reservado y fixtures no entran. El catálogo vacío se explica en la interfaz; no se fabrican lecciones.

MSI por usuario con runtime incluido y directorio de programa distinto del perfil. APK con ID propio `eu.euskera.prototype.b28trial`, firma Android Debug y recursos no usados reducidos por R8. Las listas de aprobación de fuentes, dependencias, avisos, fuentes correspondientes y payload real fallan ante cambios no admitidos; el MSI se extrae y se revisan tablas y streams, no solo el app-image.

Antes de distribuir: cerrar términos del código propio, firma/custodia externa, correspondencia de fuentes y revisión final de licencias/aceptación para el mismo binario. Lectores, Moto, G7/G8 completos, 57 físicos B13 y LAN B26 siguen abiertos. No se inicia B29 ni el piloto.
