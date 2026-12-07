package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.*

private data class StudyResource(val title: String, val category: String, val description: String, val url: String)

/** Authored descriptions and fixed public links. External works are neither copied nor imported. */
private val studyResources = listOf(
    StudyResource("AISA · primeros pasos", "HABE / IKASBIL · A1",
        "Veinte unidades temáticas de iniciación con cuadernos y medios. Abre la ficha oficial y empieza por Kaixo!.",
        "https://www.ikasbil.eus/es/oinarrizkoak-fitxa?articleId=16156838"),
    StudyResource("Nor zara zu? · presentaciones", "BAGOAZ / IKASBIL · A1",
        "Complementa la lectura del taller con la actividad original de presentaciones. La ficha ofrece hojas de trabajo, guía y audio; la actividad interactiva puede pedir acceso.",
        "https://www.ikasbil.eus/eu/jarduerak-fitxa?articleId=16266115"),
    StudyResource("Elhuyar · diccionario", "CONSULTA · EUSKERA / ESPAÑOL",
        "Consulta palabras y significados en el diccionario externo. Las tarjetas de la aplicación se crean desde el vocabulario de cada lectura.",
        "https://hiztegiak.elhuyar.eus/"),
    StudyResource("HABE · mapa de objetivos", "CURRÍCULO DE ADULTOS · HEOC",
        "Consulta los objetivos y destrezas que orientan el itinerario. El currículo es una referencia; las dos lecturas actuales cubren solo una parte pequeña.",
        "https://www.euskadi.eus/helduen-euskalduntzearen-oinarrizko-curriculuma-heoc/web01-s2oga/eu/"),
    StudyResource("Euskaltzaindia · números y horas", "REFERENCIA · NORMA 203",
        "Fuente de la notación horaria usada en la lectura del autobús. El apartado 14 comienza en la página 48 del PDF.",
        "https://www.euskaltzaindia.eus/dok/arauak/Araua_0203.pdf#page=48")
)

@Composable fun StudyResourcesPanel() {
    val uriHandler=LocalUriHandler.current
    var status by remember { mutableStateOf("") }
    StudyHeading("Para seguir aprendiendo", "Materiales y fuentes", "Accede a las referencias y amplía tu práctica con recursos oficiales.")
    Text("Estos enlaces se abren en tu navegador y necesitan Internet. Su actividad y progreso se gestionan fuera de esta aplicación. Las lecturas y tus tarjetas siguen disponibles offline.")
    studyResources.forEachIndexed { index, resource -> StudyCard {
        Text(resource.category,style=MaterialTheme.typography.labelLarge,color=MaterialTheme.colorScheme.primary)
        Text(resource.title,style=MaterialTheme.typography.headlineSmall)
        Text(resource.description)
        FocusButton(onClick={
            status=try { uriHandler.openUri(resource.url); "Recurso enviado al navegador: ${resource.title}" }
            catch (_: Exception) { "No se pudo abrir el navegador. Copia el enlace que aparece debajo." }
        },modifier=Modifier.semantics { contentDescription="Abrir material ${index+1}" }) { Text("Abrir recurso ↗") }
        SelectionContainer { Text(resource.url,style=MaterialTheme.typography.bodySmall) }
    } }
    if(status.isNotBlank()) Text(status,Modifier.announced())
    Text("Enlaces comprobados el 7 de diciembre de 2026. Las fuentes y el alcance de cada corrección se muestran también dentro de la lectura.",style=MaterialTheme.typography.bodySmall)
}
