plugins { kotlin("jvm"); id("org.jetbrains.compose"); id("org.jetbrains.kotlin.plugin.compose") }
val publicTrial = providers.gradleProperty("publicTrial").isPresent
val trialSources = tasks.register<Sync>("preparePublicTrialSources") {
    into(layout.buildDirectory.dir("public-sources"))
    from(listOf("src/main/kotlin", "../shared/src/main/kotlin")) {
        exclude("**/PersonalPracticeCatalog.kt", "**/PersonalPracticePackages.kt", "**/PersonalErrorSupport.kt", "**/PersonalReadingVocabulary.kt",
            "**/GuidedConsultation.kt", "**/GuidedConsultationPanel.kt", "**/GuidedTurnPractice.kt", "**/GuidedTurnPracticePanel.kt", "**/Probe.kt")
        // Main's technical probe is not part of this audience.
        filter { line ->
            if (line.contains("if(args.firstOrNull()==\"--probe\")")) ""
            else if (line.contains("val home=")) line.replace("EuskeraB07N", "EuskeraB28Trial").replace("EUSKERA_DATA_HOME", "EUSKERA_B28_DATA_HOME").replace("euskera.data", "euskera.b28.data")
            else line
        }
    }
    from("../packaging/publicTrial/kotlin")
}
kotlin { jvmToolchain(21) }
sourceSets.main {
    if (publicTrial) kotlin.setSrcDirs(listOf(trialSources.map { it.destinationDir }))
    else kotlin.srcDir("../shared/src/main/kotlin")
    resources.srcDir("../shared/src/main/resources")
    if (publicTrial) {
        resources.exclude("personal-practice/**")
        resources.srcDir("../packaging/notices")
    }
}
sourceSets.test { kotlin.srcDir("../shared/src/testFixtures/kotlin") }
dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation("androidx.sqlite:sqlite-bundled:2.7.1")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
    testImplementation(kotlin("test-junit"))
}
compose.desktop { application {
    mainClass = "eu.euskera.prototype.MainKt"
    jvmArgs("--enable-native-access=ALL-UNNAMED", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8")
    javaHome = System.getenv("EUSKERA_PACKAGE_JAVA") ?: "C:/Program Files/Java/jdk-25"
    nativeDistributions {
        packageName = if (publicTrial) "EuskeraB28Trial" else "Euskera"
        packageVersion = if (publicTrial) "0.28.1" else "0.3.0"
        modules("java.sql", "java.desktop", "java.management", "jdk.unsupported", "java.net.http")
    }
} }
tasks.test {
    systemProperty("probe.classpath", sourceSets.main.get().runtimeClasspath.asPath)
    systemProperty("evidence.dir", rootProject.file("evidencias/automaticas").absolutePath)
    testLogging { events("passed", "failed", "skipped"); showStandardStreams = true }
}

tasks.register<JavaExec>("syncProfiles") {
    group = "verification"
    description = "B26: two isolated offline profiles exchanging events locally; LAN stays disabled"
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("eu.euskera.prototype.SyncProfilesDemo")
    jvmArgs("--enable-native-access=ALL-UNNAMED", "-Dfile.encoding=UTF-8")
}

// Dedicated real-window regression. Test sources/fixtures never enter the packaged app.
tasks.register<JavaExec>("uiSmoke") {
    group = "verification"
    description = "Windows UI journey in separate JVMs and an isolated temporary profile, including a controlled failure"
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("eu.euskera.prototype.WindowsUiSmoke")
    javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(21)) })
    jvmArgs("--enable-native-access=ALL-UNNAMED", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8", "-Djava.awt.headless=false")
    systemProperty("ui.smoke.output", layout.buildDirectory.dir("reports/ui-smoke").get().asFile.absolutePath)
}

tasks.register<JavaExec>("personalPracticeWindows") {
    group = "verification"
    description = "Real personal reading unit through normal Windows main, explanations and progress reopen"
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("eu.euskera.prototype.PersonalPracticeWindowsCheck")
    javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(21)) })
    jvmArgs("--enable-native-access=ALL-UNNAMED", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8", "-Djava.awt.headless=false")
    systemProperty("personal.ui.output", layout.buildDirectory.dir("reports/personal-practice-windows").get().asFile.absolutePath)
}

tasks.register<JavaExec>("busA2Windows") {
    group = "verification"
    description = "B32 through normal Windows main, independent B20/A2 progress in three isolated JVM sessions"
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("eu.euskera.prototype.BusA2WindowsCheck")
    javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(21)) })
    jvmArgs("--enable-native-access=ALL-UNNAMED", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8", "-Djava.awt.headless=false")
    systemProperty("b32.ui.output", layout.buildDirectory.dir("reports/b32-windows").get().asFile.absolutePath)
}

tasks.register<JavaExec>("guidedConsultationWindows") {
    group = "verification"
    description = "B22 guided consultation through normal Windows main and real source URI handler"
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("eu.euskera.prototype.GuidedConsultationWindowsCheck")
    javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(21)) })
    jvmArgs("--enable-native-access=ALL-UNNAMED", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8", "-Djava.awt.headless=false")
    systemProperty("guided.ui.output", layout.buildDirectory.dir("reports/guided-consultation-windows").get().asFile.absolutePath)
}

tasks.register<JavaExec>("guidedTurnPracticeWindows") {
    group = "verification"
    description = "B23 local guided turns through normal Windows main, timing of help and cancellation"
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("eu.euskera.prototype.GuidedTurnPracticeWindowsCheck")
    javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(21)) })
    jvmArgs("--enable-native-access=ALL-UNNAMED", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8", "-Djava.awt.headless=false")
    systemProperty("turns.ui.output", layout.buildDirectory.dir("reports/guided-turn-practice-windows").get().asFile.absolutePath)
}

tasks.register<JavaExec>("errorObservationWindows") {
    group = "verification"
    description = "B24 through normal Windows main and B20, confirmation/review/reopen/retraction in three JVMs"
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("eu.euskera.prototype.ErrorObservationWindowsCheck")
    javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(21)) })
    jvmArgs("--enable-native-access=ALL-UNNAMED", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8", "-Djava.awt.headless=false")
    systemProperty("errors.ui.output", layout.buildDirectory.dir("reports/errors-windows").get().asFile.absolutePath)
}


tasks.register<JavaExec>("studyExperienceWindows") {
    group = "verification"
    description = "Automatic catalog, actual navigation, drafts, review, reopen and scaled narrow layout"
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("eu.euskera.prototype.StudyExperienceWindowsCheck")
    javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(21)) })
    jvmArgs("--enable-native-access=ALL-UNNAMED", "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8", "-Djava.awt.headless=false")
    systemProperty("experience.ui.output", layout.buildDirectory.dir("reports/study-experience-windows").get().asFile.absolutePath)
}

tasks.register<JavaExec>("personalDataWindows") {
    group = "verification"
    description = "D05 personal data unit through shipping main, source feedback, vocabulary and three-process reopen"
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("eu.euskera.prototype.PersonalDataWindowsCheck")
    javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(21)) })
    jvmArgs("--enable-native-access=ALL-UNNAMED", "-Dfile.encoding=UTF-8", "-Djava.awt.headless=false")
    systemProperty("d05.ui.output", layout.buildDirectory.dir("reports/d05-windows").get().asFile.absolutePath)
}

// Bloque 2: real local tutor. Needs llama-server running on 127.0.0.1:8080 with the Latxa model; not part of CI.
tasks.register<JavaExec>("tutorRealCheck") {
    group = "verification"
    description = "Sends the 10/12 trial questions to the REAL local llama-server; fails if it is absent or not the real model"
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("eu.euskera.prototype.TutorRealCheck")
    jvmArgs("-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8")
    systemProperty("tutor.real.output", layout.buildDirectory.dir("reports/tutor-real").get().asFile.absolutePath)
    providers.systemProperty("euskera.ia.port").orNull?.let { systemProperty("euskera.ia.port", it) }
}

// Bloque 3: real Basque voice. Needs piper + eu-antton-medium in the IA folder; not part of CI.
tasks.register<JavaExec>("ttsRealCheck") {
    group = "verification"
    description = "Synthesizes the 10/12 trial phrases with the REAL piper and Antton voice; checks non-empty, plausible WAVs"
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("eu.euskera.prototype.TtsRealCheck")
    jvmArgs("-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8")
    systemProperty("tts.real.output", layout.buildDirectory.dir("reports/tts-real").get().asFile.absolutePath)
    providers.gradleProperty("tts.evidence").orNull?.let { systemProperty("tts.evidence", rootProject.file(it).absolutePath) }
}
