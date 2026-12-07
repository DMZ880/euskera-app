package eu.euskera.prototype

import eu.euskera.prototype.content.*

/** Reuse the exact B25 pair on both hosts. No new content or unpinned dictionary inference. */
fun personalReadingVocabulary(repository: ContentRepository, manifestSha: String): ContentRepository = object : ContentRepository by repository {
    override fun vocabulary(lesson: Lesson, stepId: String): List<VocabularyEntry> {
        val original=repository.vocabulary(lesson,stepId)
        if(lesson.manifestSha256 != manifestSha || lesson.packageRef.id != "euskera.personal.identidad" ||
            stepId != "input" || lesson.steps.singleOrNull { it.id==stepId }?.textEu?.contains("Ni") != true) return original
        return original + VocabularyEntry("b25-personal-ni","input","Ni","ni",null,listOf(VocabularySense("yo","yo")))
    }
}
