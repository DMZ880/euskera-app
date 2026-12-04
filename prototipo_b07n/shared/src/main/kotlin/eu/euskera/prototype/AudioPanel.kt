package eu.euskera.prototype

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable fun AudioPanel(session: AudioSession, reference: Pair<String, () -> ByteArray>?) {
    var state by remember(session) { mutableStateOf(session.state()) }
    var consent by remember { mutableStateOf(false) }
    LaunchedEffect(session) {
        var previous = System.nanoTime()
        while (true) {
            val now = System.nanoTime()
            if (now - previous > 2_000_000_000L) session.cancel(suspended = true)
            previous = now
            state = session.state(); delay(100)
        }
    }
    DisposableEffect(session) { onDispose { session.cancel(suspended = true) } }
    val capturing = state.capture in setOf(CaptureState.RECORDING, CaptureState.AWAITING_PERMISSION)
    Text("2. Audio local", style = MaterialTheme.typography.titleLarge)
    Text("WAV PCM16 mono · 16 kHz. Grabaciones temporales de 10 s, sin guardado ni envío. Usa un volumen moderado.")
    Text(state.message)
    state.playback.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    if (session.speeds == setOf(1f)) Text("Windows: solo 1×. 0,75× y 1,25× con altura tonal fija no están implementadas.")
    else Text("Android solicita altura tonal fija. Las velocidades requieren validación mediante escucha real en tu dispositivo.")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(.75f, 1f, 1.25f).forEach { speed ->
            OutlinedButton(onClick = { session.selectSpeed(speed); state = session.state() }, enabled = !capturing && speed in session.speeds) {
                Text((if (state.speed == speed) "✓ " else "") + "${speed}×")
            }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(5, 30).forEach { seconds ->
            TextButton(onClick = { session.playReference { Wav.tone(seconds) }; state = session.state() }, enabled = !capturing) { Text("Tono técnico $seconds s") }
        }
    }
    Text(reference?.first ?: "Selecciona una referencia autorizada desde una lección. El piloto sigue en cuarentena.")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { reference?.let { session.playReference(it.second) }; state = session.state() }, enabled = !capturing && reference != null) { Text("Escuchar referencia") }
        OutlinedButton(onClick = { session.playRecording(); state = session.state() }, enabled = state.capture == CaptureState.READY) { Text("Escuchar grabación") }
    }
    val playback = state.playback
    Text("Reproductor: ${when(playback.state) {
        PlaybackState.STOPPED -> "detenido"; PlaybackState.PLAYING -> "reproduciendo"; PlaybackState.PAUSED -> "en pausa"
        PlaybackState.COMPLETED -> "finalizado"; PlaybackState.ERROR -> "error"
    }} · ${playback.positionMs / 1000}/${playback.durationMs / 1000} s")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { session.pauseOrResume(); state = session.state() }, enabled = playback.state in setOf(PlaybackState.PLAYING, PlaybackState.PAUSED)) { Text(if (playback.state == PlaybackState.PAUSED) "Reanudar" else "Pausar") }
        OutlinedButton(onClick = { session.stopPlayback(); state = session.state() }, enabled = !capturing) { Text("Parar reproducción") }
    }
    state.progress?.let { p ->
        Text("Captura: ${10 - p.secondsRemaining}/10 s · ${p.input}")
        LinearProgressIndicator(progress = { (10 - p.secondsRemaining) / 10f }, modifier = Modifier.fillMaxWidth())
        Text("Nivel de señal (no identifica voz)")
        LinearProgressIndicator(progress = { p.level }, modifier = Modifier.fillMaxWidth())
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { consent = true }, enabled = !capturing) { Text("Preparar grabación") }
        OutlinedButton(onClick = { consent = false; session.cancel(); state = session.state() }) { Text("Cancelar / borrar grabación") }
    }
    Text("Al salir, minimizar o suspender se detiene el audio y se borra la captura. Reanudar la aplicación nunca abre el micrófono automáticamente.")
    if (consent) AlertDialog(onDismissRequest = { consent = false }, title = { Text("Grabar ahora") },
        text = { Text("Se abrirá el micrófono hasta 10 s para comparar tu grabación con la referencia. Solo queda un archivo temporal en este dispositivo; se elimina al borrar o salir. No se evalúa voz ni pronunciación. Android pedirá permiso si hace falta; Windows puede bloquear el acceso en sus ajustes de privacidad.") },
        confirmButton = { TextButton(onClick = { consent = false; session.record(); state = session.state() }) { Text("Autorizar grabación") } },
        dismissButton = { TextButton(onClick = { consent = false }) { Text("Cancelar") } })
}
