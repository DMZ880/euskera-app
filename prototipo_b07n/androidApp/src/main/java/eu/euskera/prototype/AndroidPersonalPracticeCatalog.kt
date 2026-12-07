package eu.euskera.prototype

import eu.euskera.prototype.content.*
import java.io.File
import android.content.Context

/** Same verifier and pins as Windows; packaged personal assets work offline. */
class AndroidPersonalPracticeCatalog(private val context: Context) {
    private fun resource(path: String): ByteArray = context.assets.open("personal-practice/$path").use {
        it.readBytesLimited(256 * 1024)
    }
    internal fun authority(): ContentAuthority = PersonalPracticePackages.authority(::resource)
    fun open(home: File): ContentRepository = PersonalPracticePackages.open(home, context.cacheDir, ::resource)
}
