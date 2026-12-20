# Euskera · tu espacio de aprendizaje

Aplicación gratuita para **Windows** para empezar a entender y mantener una conversación básica en euskera. Funciona sin conexión, sin cuenta y sin anuncios. Está pensada como complemento de libros, clases y recursos de internet, no para sustituirlos.

## Descargar y abrir

1. Entra en **[Releases](https://github.com/DMZ880/euskera-app/releases/latest)** y descarga `Euskera-0.5.0-windows-x64.zip`.
2. Descomprímelo donde quieras.
3. Abre `Windows\Euskera\Euskera.exe`. No hay que instalar nada: lleva su propio Java dentro.

La aplicación no está firmada, así que Windows puede mostrar un aviso de SmartScreen. Pulsa «Más información» y luego «Ejecutar de todas formas».

Requisitos: Windows 10 u 11 de 64 bits. No hay versión para móvil ni para Mac.

## Qué trae

- **12 unidades de nivel inicial:** presentarse, datos personales, familia, horas, mañanas, gustos, bebidas, lugares, escribir sobre lugares, el tiempo, pedir cita y el autobús (A2).
- Lecciones paso a paso con corrección al momento. Si fallas, ves la diferencia entre tu respuesta y la correcta.
- Vocabulario con repaso espaciado (FSRS), progreso por destreza y medición del tiempo de estudio.
- «Escuchar y repetir»: te grabas y te escuchas con las frases de cada unidad.
- Copias de seguridad de tu progreso.

**Tus datos se quedan en tu PC** (`%LOCALAPPDATA%\EuskeraB07N`). La aplicación no envía nada a ningún sitio.

**No incluye** el tutor de texto ni la voz de lectura: dependen de modelos locales grandes con licencias propias. Sin ellos, el estudio funciona igual.

## Antes de empezar: el contenido no tiene revisión profesional

El euskera de las unidades se ha contrastado con fuentes públicas ([SOURCES.md](SOURCES.md)), pero **ningún profesor lo ha revisado** y los niveles A1/A2 son orientativos. Las unidades se redactaron con ayuda de IA y las revisó el autor. Si la aplicación da por mala una respuesta que es válida, queda «pendiente de revisión»: no cuenta como error.

## Encontré un fallo, ¿qué hago?

Cada paso tiene un botón con una **bandera**. Elige qué ocurre y pulsa «Guardar y copiar». Así se copia un texto con la unidad y el paso, sin datos personales (tu respuesta solo va si lo marcas). Después:

- abre un [issue](https://github.com/DMZ880/euskera-app/issues/new) y pega el texto, o
- pégalo en el hilo de Reddit donde encontraste la app.

Este es el primer diseño. Ampliar el contenido dependerá de lo que cuente la gente que la use: qué falta, qué sobra y dónde se atasca.

## Licencia

[MIT](LICENSE) para el código y el contenido original. Las frases citadas de fuentes de terceros siguen siendo de sus titulares. Detalles en [LICENCIA_CONTENIDO.md](LICENCIA_CONTENIDO.md).

---

## Para desarrollar

Código Kotlin/Compose Desktop en `prototipo_b07n/` (módulo Gradle `:desktop`). Las comprobaciones se lanzan desde `prototipo_b07n` con `./evidencias/d05/run-checks.ps1 -Block Logic|Windows|Package`. `Package` genera `entrega/Personal-0.5.0` y el zip de la release. Los scripts esperan una distribución de Gradle 9.6.0 en `EUSKERA_GRADLE_USER_HOME`. Más detalles en [CLAUDE.md](CLAUDE.md) y [AGENTS.md](AGENTS.md).

Rumbo del proyecto en [VISION_PRODUCTO.md](VISION_PRODUCTO.md). También hay [historial de cambios](CHANGELOG.md), [guía de mantenimiento](documentacion_tecnica/GUIA_MANTENIMIENTO.md) e [informes técnicos anteriores](documentacion_tecnica/). El MSI/APK **B28 0.28.1** fue una prueba de distribución con el catálogo vacío y no tiene relación con esta versión.
