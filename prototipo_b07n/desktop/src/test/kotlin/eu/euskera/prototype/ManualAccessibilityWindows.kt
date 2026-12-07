package eu.euskera.prototype

import java.io.File

/** No automation. Main app, shipped B20, isolated data and native cache for human/keyboard observation. */
object ManualAccessibilityWindows {
    @JvmStatic fun main(args: Array<String>) {
        val root=File(args.single()).canonicalFile.apply { mkdirs() }
        val native=File(root,"native").apply { mkdirs() }
        for(name in listOf("skiko-windows-x64.dll","icudtl.dat")) {
            val target=File(native,name)
            if(!target.isFile) requireNotNull(javaClass.getResourceAsStream("/$name")).use { input -> target.outputStream().use { input.copyTo(it) } }
        }
        System.setProperty("skiko.library.path",native.path)
        System.setProperty("user.home",File(root,"runtime-home").apply { mkdirs() }.path)
        System.setProperty("euskera.data",File(root,"profile").path)
        eu.euskera.prototype.main(emptyArray())
    }
}
