package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * The author's note, in the first person. DRAFT written for the author to rewrite in their own words before the app
 * is shared (see CHANGELOG 15/12/2026): it only states facts from VISION_PRODUCTO.md and the labels document.
 */
val WHY_THIS_APP = listOf(
    "Esta app la hago para estudiar euskera cada día, al lado de los libros y recursos que ya uso. No es un curso ni sustituye a un profesor: es mi cuaderno de práctica.",
    "Cada respuesta que corrige está contrastada con una fuente que puedes consultar desde la lección. Cuando no hay certeza, lo dice en vez de inventar. Por eso las unidades son pocas y crecen despacio, una a una.",
    "Todo funciona en este equipo, sin cuenta ni conexión. Los nombres de las secciones en euskera están pendientes de revisión: si ves un error, avísame."
)

@Composable fun WhyThisApp() {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Lauburu(MaterialTheme.colorScheme.onBackground, size = 28.dp)
        Text("Por qué existe esta app", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
    }
    WHY_THIS_APP.forEach { Text(it, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.widthIn(max = 640.dp)) }
}
