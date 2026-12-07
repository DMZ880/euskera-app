package eu.euskera.prototype

import androidx.compose.runtime.Composable
import eu.euskera.prototype.content.*
import java.io.File

// No grants, packaged lessons, personal dictionaries or test authorities in this audience.
object PersonalPracticeCatalog {
    fun open(home: File): ContentRepository = DirectoryContentRepository(File(home, "content-catalog"))
}
internal object BundledErrorSupport {
    fun support(content: ContentRepository, progress: ProgressRepository, attemptEventId: String): ErrorSupport? = null
}
object GuidedConsultation { fun supports(lesson: Lesson): Boolean = false }
object GuidedTurnPractice { const val TITLE = "Práctica por turnos no incluida" }
@Composable fun GuidedConsultationPanel(onConsulted: () -> Unit = {}) {}
@Composable fun GuidedTurnPracticePanel(onClose: () -> Unit) {}
