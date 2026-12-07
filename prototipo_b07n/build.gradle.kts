plugins {
    kotlin("jvm") version "2.5.0" apply false
    id("org.jetbrains.compose") version "1.13.0" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.5.0" apply false
    id("com.android.application") version "9.4.1" apply false
}
subprojects { dependencyLocking { lockAllConfigurations() } }

// B28: public trial outputs never reuse the personal build directory.
if (providers.gradleProperty("publicTrial").isPresent) {
    subprojects { layout.buildDirectory.set(layout.projectDirectory.dir("build-public-trial")) }
}
