package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*

const val PRIVACY_NOTICE = "Datos locales, sin telemetría ni cuenta. Al enviar se guardan respuestas y correcciones; al añadir vocabulario, frase y nota; al valorar, fechas y memoria de repaso. La medición opcional guarda intervalos sin texto. Consulta y práctica por turnos solo viven en la sesión. La voz es temporal: no existe guardado de grabaciones en esta versión.\n\nSQLite y medios están en el perfil mostrado al pie. Solo Windows: acceso del usuario y administradores del equipo. No están cifrados por la app.\n\nOcultar o pausar conserva datos. Borrar una tarjeta elimina su frase, nota y repasos; borrar el perfil elimina respuestas, progreso, tarjetas, intervalos y medios del perfil activo, sus derivados, diarios y copias automáticas previas a migración. Conserva solo IDs y hashes mínimos de borrado para impedir reintroducir datos conocidos. Se retiran también los diarios internos antiguos con texto.\n\nLos ZIP B16 incluyen datos personales sin cifrar ni firma y las marcas de borrado; excluyen voz temporal, catálogo y credenciales. Un ZIP ya exportado, una copia manual SQLite, papelera, historial del navegador o una copia del sistema no se eliminan aquí: debes borrarlos en su destino y en sus copias. Un perfil vacío con solo una copia antigua no puede conocer borrados posteriores. No se promete borrado forense."

@Composable fun PrivacyPanel(store: Store, enabled: Boolean, clearCaches: () -> Unit, onPrepare: () -> Unit, onFinished: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    var returning by remember { mutableStateOf(false) }
    val opener = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    fun close() { open=false; returning=true }
    LaunchedEffect(returning,enabled) { if(returning && enabled) { opener.requestFocus(); returning=false } }
    FocusOutlinedButton(onClick={ open=true },Modifier.focusRequester(opener).semantics { contentDescription="Privacidad y datos" },enabled=enabled) { Text("Privacidad y datos") }
    if(open) PrivacyEraseDialog(startAtConfirmation=false,onClose=::close) { scope.eraseProfile(store,clearCaches,onPrepare,onFinished) }
}

/**
 * The profile erase dialog: the privacy notice, then the confirmation with its checkbox. Ajustes y datos opens it at the
 * notice; the header's display settings open it straight at the confirmation, which still needs the checkbox ticked.
 * [onErase] runs after [onClose], only from the confirmation.
 */
@Composable fun PrivacyEraseDialog(startAtConfirmation: Boolean, onClose: () -> Unit, onErase: () -> Unit) {
    var confirm by remember { mutableStateOf(startAtConfirmation) }
    var understood by remember { mutableStateOf(false) }
    val cancel = remember { FocusRequester() }
    LaunchedEffect(confirm) { cancel.requestFocus() }
    AlertDialog(onDismissRequest=onClose,title={ Text(if(confirm) "Confirmar borrado del perfil" else "Privacidad y datos") },text={
        Column(Modifier.heightIn(max=440.dp).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Text(if(confirm) "Se eliminarán los datos del perfil activo y las copias automáticas internas. Los ZIP anteriores siguen existiendo en su destino. Esta acción no se puede deshacer desde la app." else PRIVACY_NOTICE,Modifier.reading())
            if(confirm) Row(Modifier.fillMaxWidth().toggleable(understood,role=Role.Checkbox,onValueChange={ understood=it }).focusOutline().semantics { contentDescription="Entiendo el alcance y las copias externas" }) {
                Checkbox(understood,null)
                Text("Entiendo el alcance y las copias externas",Modifier.weight(1f).padding(8.dp))
            }
        }
    },confirmButton={
        FocusTextButton(onClick={
            if(!confirm) { confirm=true; understood=false }
            else { onClose(); onErase() }
        },enabled=!confirm || understood,modifier=Modifier.semantics { contentDescription=if(confirm) "Confirmar borrado del perfil" else "Borrar datos del perfil" }) { Text(if(confirm) "Borrar datos ahora" else "Borrar datos del perfil…") }
    },dismissButton={ FocusTextButton(onClick=onClose,Modifier.focusRequester(cancel).semantics { contentDescription="Cancelar y volver" }) { Text("Cancelar y volver") } })
}

/** Erase the active profile once confirmed. Launch it from a scope that outlives the dialog. */
fun CoroutineScope.eraseProfile(store: Store, clearCaches: () -> Unit, onPrepare: () -> Unit, onFinished: (String) -> Unit) {
    onPrepare()
    launch {
        val result = try { withContext(Dispatchers.IO) { clearCaches(); PrivacyData.erase(store)
            // Reported faults and the first-run mark live beside the database; the first-run screen returns at the next start.
            ContentReports.erase(store); FirstRun.reset(store) }; "Borrado verificado del perfil y copias automáticas internas. Las copias externas siguen en su destino." }
        catch(_: Exception) { "No se ha verificado el borrado completo. Cierra y reabre para terminar una limpieza pendiente; los ZIP externos requieren borrado en su destino." }
        onFinished(result)
    }
}
