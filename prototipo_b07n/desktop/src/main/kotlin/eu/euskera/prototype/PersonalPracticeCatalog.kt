package eu.euskera.prototype

import eu.euskera.prototype.content.*
import java.io.File

/** Original personal packages only; pinned independent host grants, no network. */
object PersonalPracticeCatalog {
    private fun resource(path: String): ByteArray = requireNotNull(javaClass.getResourceAsStream("/personal-practice/$path")) {
        "Missing personal resource: $path"
    }.use { it.readBytesLimited(256 * 1024) }
    internal fun authority(): ContentAuthority = PersonalPracticePackages.authority(::resource)
    fun open(home: File): ContentRepository = PersonalPracticePackages.open(home, File(System.getProperty("java.io.tmpdir")), ::resource)
}
