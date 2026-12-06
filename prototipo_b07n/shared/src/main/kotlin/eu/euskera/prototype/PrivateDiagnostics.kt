package eu.euskera.prototype

/** Preserve the platform crash lifecycle without forwarding input, exception causes or private paths. */
fun installPrivateFailureHandler() {
    val platformHandler=Thread.getDefaultUncaughtExceptionHandler()
    if(platformHandler !is PrivateFailureHandler) Thread.setDefaultUncaughtExceptionHandler(PrivateFailureHandler(platformHandler))
}
private class PrivateFailureHandler(private val platformHandler: Thread.UncaughtExceptionHandler?) : Thread.UncaughtExceptionHandler {
    override fun uncaughtException(thread: Thread, failure: Throwable) {
        val safe=IllegalStateException("EUSKERA_UNEXPECTED_FAILURE").apply { stackTrace=emptyArray() }
        if(platformHandler != null) platformHandler.uncaughtException(thread,safe)
        else System.err.println("EUSKERA_UNEXPECTED_FAILURE")
    }
}
