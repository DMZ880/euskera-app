package eu.euskera.prototype

import java.io.File

/** Synthetic logic-only fixtures shared by JUnit and instrumentation. Never opens a device. */
object AudioScenarios {
    val names = listOf("statesAndComparison", "cancelPending", "cancelCapturing", "lateCallbacks", "errorsAndSilence",
        "suspendAndResume", "close", "startupCleanup", "speedSelection", "referenceRevocation", "invalidWav", "playbackErrors", "backupExcludesCapture")
    private class FakeAudio(override val speeds: Set<Float> = setOf(.75f, 1f, 1.25f)) : AudioPort {
        var snapshot = PlaybackSnapshot()
        var file: File? = null
        var done: ((String) -> Unit)? = null
        var progress: ((CaptureProgress) -> Unit)? = null
        var stopped = 0
        var isClosed = false
        var failPlayback = false
        override fun playback() = snapshot
        override fun pause() { check(snapshot.state == PlaybackState.PLAYING); snapshot = snapshot.copy(state = PlaybackState.PAUSED) }
        override fun resume() { check(snapshot.state == PlaybackState.PAUSED); snapshot = snapshot.copy(state = PlaybackState.PLAYING) }
        override fun play(file: File, speed: Float) {
            check(!failPlayback) { "synthetic output error" }; check(speed in speeds)
            snapshot = PlaybackSnapshot(PlaybackState.PLAYING, durationMs = LocalWav.validate(file.readBytes()), speed = speed)
        }
        override fun record(file: File, finished: (String) -> Unit, progress: (CaptureProgress) -> Unit) {
            this.file = file; done = finished; this.progress = progress
        }
        fun finish(valid: Boolean = true, message: String = "lista") {
            if (valid) file!!.writeBytes(Wav.tone(10)) else file!!.delete()
            done!!(message)
        }
        override fun stop() { stopped++; snapshot = PlaybackSnapshot() }
        override fun close() { stop(); isClosed = true }
    }
    fun run(name: String, directory: File) {
        check(name in names); check(directory.mkdirs() || directory.isDirectory)
        val audio = FakeAudio()
        val session = AudioSession(audio, directory)
        fun fail(block: () -> Unit) { check(runCatching(block).isFailure) }
        fun capture() { session.record(); audio.progress!!(CaptureProgress(8, .4f, "synthetic")); check(session.state().capture == CaptureState.RECORDING) }
        fun ready() { capture(); audio.finish(); check(session.state().capture == CaptureState.READY) }
        try {
            when (name) {
                "statesAndComparison" -> {
                    ready(); session.playReference { Wav.tone(5) }; check(session.state().playback.durationMs == 5000)
                    session.pauseOrResume(); check(session.state().playback.state == PlaybackState.PAUSED)
                    session.pauseOrResume(); check(session.state().playback.state == PlaybackState.PLAYING)
                    session.playRecording(); check(session.state().playback.durationMs == 10000)
                    session.stopPlayback(); check(session.state().playback.state == PlaybackState.STOPPED)
                    check(File(directory, "recording.wav").isFile)
                    session.cancel(); check(directory.listFiles()!!.isEmpty())
                }
                "cancelPending", "cancelCapturing" -> {
                    if (name == "cancelCapturing") capture() else session.record()
                    File(directory, "recording.wav").writeBytes(byteArrayOf(1, 2))
                    session.cancel(); audio.done!!("cancelada")
                    check(session.state().capture == CaptureState.CANCELLED && directory.listFiles()!!.isEmpty())
                }
                "lateCallbacks" -> {
                    capture(); val oldDone = audio.done!!; val oldProgress = audio.progress!!
                    session.cancel(); session.record(); oldProgress(CaptureProgress(0, 1f, "stale")); oldDone("old error")
                    check(session.state().capture == CaptureState.AWAITING_PERMISSION)
                    audio.finish(); check(session.state().capture == CaptureState.READY)
                }
                "errorsAndSilence" -> {
                    for (error in listOf("Permiso denegado", "Permiso revocado", "silencio o nivel casi nulo", "Error de lectura", "timeout")) {
                        capture(); audio.finish(false, error); val state = session.state()
                        check(state.capture == CaptureState.ERROR && state.message == error && directory.listFiles()!!.isEmpty())
                    }
                    capture(); audio.file!!.writeBytes(Wav.wrap(ByteArray(320000))); audio.done!!("lista")
                    check(session.state().capture == CaptureState.ERROR && directory.listFiles()!!.isEmpty())
                    check(!session.state().message.contains("lista"))
                }
                "suspendAndResume" -> {
                    ready(); session.playRecording(); session.cancel(suspended = true)
                    check(session.state().capture == CaptureState.SUSPENDED && directory.listFiles()!!.isEmpty())
                    check(session.state().playback.state == PlaybackState.STOPPED)
                    session.record(); check(session.state().capture == CaptureState.AWAITING_PERMISSION)
                }
                "close" -> {
                    capture(); session.close(); audio.done!!("late")
                    check(audio.isClosed && session.state().capture == CaptureState.CLOSED && directory.listFiles()!!.isEmpty())
                    fail { session.record() }; fail { session.playReference { Wav.tone(1) } }; session.close()
                }
                "startupCleanup" -> {
                    File(directory, "recording.wav").writeBytes(byteArrayOf(1)); File(directory, "reference.wav").writeBytes(byteArrayOf(1))
                    AudioSession(FakeAudio(), directory).use { check(directory.listFiles()!!.isEmpty()) }
                }
                "speedSelection" -> {
                    for (speed in audio.speeds) { session.selectSpeed(speed); session.playReference { Wav.tone(1) }; check(session.state().playback.speed == speed) }
                    fail { session.selectSpeed(2f) }; capture(); fail { session.selectSpeed(.75f) }
                    val single = AudioSession(FakeAudio(setOf(1f)), File(directory, "windows"))
                    single.use { fail { it.selectSpeed(.75f) }; fail { it.selectSpeed(1.25f) }; check(it.state().speed == 1f) }
                }
                "referenceRevocation" -> {
                    var allowed = true
                    val loader = { check(allowed) { "revoked" }; Wav.tone(1) }
                    session.playReference(loader); session.pauseOrResume(); allowed = false; session.pauseOrResume()
                    check(session.state().playback.state == PlaybackState.STOPPED)
                    session.playReference(loader); check(session.state().message == "No se pudo reproducir: operación no disponible")
                    check(!session.state().message.contains("revoked"))
                }
                "invalidWav" -> {
                    for (bytes in listOf(ByteArray(0), Wav.tone(1).copyOf(100), Wav.tone(1).also { it[22] = 2 }, ByteArray(LocalWav.LIMIT + 1))) fail { LocalWav.validate(bytes) }
                    session.playReference { ByteArray(3) }; check(session.state().playback.state == PlaybackState.STOPPED)
                }
                "backupExcludesCapture" -> {
                    Store(File(directory, "profile")).use { store ->
                        val endpoint = FakeAudio()
                        AudioSession(endpoint, File(store.directory, "ephemeral")).use { privateSession ->
                            privateSession.record(); endpoint.finish(); check(privateSession.state().capture == CaptureState.READY)
                            val zip = File(directory, "backup.zip"); Backup.export(store, zip, true)
                            check(Backup.preview(zip).media.isEmpty())
                            java.util.zip.ZipFile(zip).use { archive -> check(archive.entries().toList().none { it.name.contains("recording") || it.name.contains("ephemeral") }) }
                            check(store.events().isEmpty())
                            val copy = File(directory, "database.sqlite"); store.backupDatabase(copy)
                            check(copy.isFile && File(store.directory, "ephemeral/recording.wav").isFile)
                            privateSession.cancel(); check(!File(store.directory, "ephemeral/recording.wav").exists())
                        }
                    }
                }
                "playbackErrors" -> {
                    audio.failPlayback = true; session.playReference { Wav.tone(1) }
                    check(session.state().message == "No se pudo reproducir: operación no disponible")
                    check(!session.state().message.contains("synthetic output error"))
                    audio.failPlayback = false; session.playReference { Wav.tone(1) }
                    audio.snapshot = audio.snapshot.copy(state = PlaybackState.ERROR, error = "asynchronous native error")
                    check(session.state().playback.error == "asynchronous native error")
                }
            }
        } finally { session.close() }
    }
}
