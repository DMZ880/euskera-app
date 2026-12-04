package eu.euskera.prototype.content

import java.io.File

/** Fail-closed no-follow checks. Reflection keeps java.nio.file (API 26) out of the
 * Android 23-25 execution path: Android uses Os.lstat, available since API 21.
 * Windows additionally rejects isOther (including junction/reparse directory entries).
 */
internal object ContentFiles {
    private val noLinks: (File) -> Unit = runCatching { Class.forName("android.system.Os") }.getOrNull()?.let { os ->
        val lstat = os.getMethod("lstat", String::class.java)
        val mode = Class.forName("android.system.StructStat").getField("st_mode")
        val constants = Class.forName("android.system.OsConstants")
        val isFile = constants.getMethod("S_ISREG", Int::class.javaPrimitiveType)
        val isDirectory = constants.getMethod("S_ISDIR", Int::class.javaPrimitiveType)
        val check: (File) -> Unit = { file ->
            val bits = mode.getInt(lstat.invoke(null, file.absolutePath))
            require(isFile.invoke(null, bits) == true || isDirectory.invoke(null, bits) == true) { "FILE_LINK_OR_SPECIAL" }
        }
        check
    } ?: run {
        val files = Class.forName("java.nio.file.Files")
        val path = Class.forName("java.nio.file.Path")
        val attributes = Class.forName("java.nio.file.attribute.BasicFileAttributes")
        val option = Class.forName("java.nio.file.LinkOption")
        val options = java.lang.reflect.Array.newInstance(option, 1)
        java.lang.reflect.Array.set(options, 0, requireNotNull(option.enumConstants).single { (it as Enum<*>).name == "NOFOLLOW_LINKS" })
        val read = files.getMethod("readAttributes", path, Class::class.java, options.javaClass)
        val toPath = File::class.java.getMethod("toPath")
        val link = attributes.getMethod("isSymbolicLink"); val other = attributes.getMethod("isOther")
        val check: (File) -> Unit = { file ->
            val a = read.invoke(null, toPath.invoke(file), attributes, options)
            require(link.invoke(a) == false && other.invoke(a) == false) { "FILE_LINK_OR_SPECIAL" }
        }
        check
    }
    fun verify(file: File) {
        require(file.absoluteFile == file.canonicalFile) { "FILE_CANONICAL_PATH" }
        noLinks(file)
    }
}
