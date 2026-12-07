package eu.euskera.prototype

import android.content.Context
import eu.euskera.prototype.content.ContentRepository
import java.io.File

class AndroidPersonalPracticeCatalog(context: Context) {
    fun open(home: File): ContentRepository = PersonalPracticeCatalog.open(home)
}
