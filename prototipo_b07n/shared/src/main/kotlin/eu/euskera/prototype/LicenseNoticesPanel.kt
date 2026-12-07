package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Local, bundled notices only. No account or network is consulted. */
@Composable fun LicenseNoticesPanel() {
    val notices = remember {
        object {}.javaClass.getResourceAsStream("/distribution/THIRD_PARTY_NOTICES.txt")
            ?.use { it.bufferedReader(Charsets.UTF_8).readText() }
    }
    var open by remember { mutableStateOf(false) }
    if (notices != null) {
        FocusTextButton(onClick = { open = true }) { Text("Licencias de esta copia local") }
        if (open) AlertDialog(onDismissRequest = { open = false },
            title = { Text("Licencias · copia local de prueba") },
            text = { Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState())) { Text(notices) } },
            confirmButton = { FocusTextButton(onClick = { open = false }) { Text("Cerrar") } })
    }
}
