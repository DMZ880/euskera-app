plugins { id("com.android.application"); id("org.jetbrains.compose"); id("org.jetbrains.kotlin.plugin.compose") }
android {
    namespace = "eu.euskera.prototype"
    compileSdk = 36
    buildToolsVersion = "36.1.0"
    defaultConfig {
        applicationId = "eu.euskera.prototype"
        // Isolated B27 emulator package; never replaces the learner's installed profile.
        if (providers.gradleProperty("b27TestProfile").isPresent) applicationIdSuffix = ".b27test"
        minSdk = 23
        targetSdk = 36
        versionCode = 3
        versionName = "0.1.2"
        testInstrumentationRunner = "eu.euskera.prototype.AudioRegressionInstrumentation"
    }
    buildFeatures { compose = true; buildConfig = true }
    sourceSets.named("main") {
        kotlin.directories.add("../shared/src/main/kotlin")
        resources.srcDirs("../shared/src/main/resources")
        assets.srcDirs("../desktop/src/main/resources")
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
