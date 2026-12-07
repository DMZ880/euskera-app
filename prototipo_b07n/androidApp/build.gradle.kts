plugins { id("com.android.application"); id("org.jetbrains.compose"); id("org.jetbrains.kotlin.plugin.compose") }
val publicTrial = providers.gradleProperty("publicTrial").isPresent
val trialSources = tasks.register<Sync>("preparePublicTrialSources") {
    into(layout.buildDirectory.dir("public-sources"))
    from(listOf("src/main/java", "../shared/src/main/kotlin")) {
        exclude("**/AndroidPersonalPracticeCatalog.kt", "**/PersonalPracticePackages.kt", "**/PersonalErrorSupport.kt", "**/PersonalReadingVocabulary.kt",
            "**/GuidedConsultation.kt", "**/GuidedConsultationPanel.kt", "**/GuidedTurnPractice.kt", "**/GuidedTurnPracticePanel.kt")
    }
    from("../packaging/publicTrial/kotlin", "../packaging/publicTrial/android")
}
android {
    namespace = "eu.euskera.prototype"
    compileSdk = 36
    buildToolsVersion = "36.1.0"
    defaultConfig {
        applicationId = "eu.euskera.prototype"
        // Isolated B27 emulator package; never replaces the learner's installed profile.
        if (providers.gradleProperty("uxTestProfile").isPresent) applicationIdSuffix = ".uxtest"
        if (providers.gradleProperty("b27TestProfile").isPresent) applicationIdSuffix = ".b27test"
        if (publicTrial) applicationIdSuffix = ".b28trial"
        manifestPlaceholders["appLabel"] = if (publicTrial) "Euskera B28 · prueba local" else "Euskera"
        minSdk = 23
        targetSdk = 36
        versionCode = if (publicTrial) 281 else 4
        versionName = if (publicTrial) "0.28.1-local-trial" else "0.2.0"
        testInstrumentationRunner = "eu.euskera.prototype.AudioRegressionInstrumentation"
    }
    buildFeatures { compose = true; buildConfig = true }
    if (publicTrial) {
        buildTypes.named("debug") {
            // Drop unused upstream test layouts and dependency code from the public payload.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
    sourceSets.named("main") {
        if (publicTrial) {
            java.setSrcDirs(emptyList<String>())
            kotlin.setSrcDirs(listOf(layout.buildDirectory.dir("public-sources").get().asFile))
        } else kotlin.directories.add("../shared/src/main/kotlin")
        resources.srcDirs("../shared/src/main/resources")
        if (publicTrial) {
            assets.setSrcDirs(listOf("../packaging/notices"))
            resources.srcDir("../packaging/notices")
        } else assets.srcDirs("../desktop/src/main/resources")
    }
    sourceSets.named("androidTest") {
        kotlin.directories.add("../shared/src/testFixtures/kotlin")
        assets.srcDirs("../../contenido_b12", "../desktop/src/test/resources")
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_21; targetCompatibility = JavaVersion.VERSION_21; isCoreLibraryDesugaringEnabled = true }
}
dependencies {
    implementation(compose.material3)
    implementation("androidx.activity:activity-compose:1.12.0")
    implementation("androidx.sqlite:sqlite-bundled:2.7.1")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
}

if (publicTrial) {
    tasks.matching { it.name.startsWith("compile") && it.name.endsWith("Kotlin") }.configureEach { dependsOn(trialSources) }
}
