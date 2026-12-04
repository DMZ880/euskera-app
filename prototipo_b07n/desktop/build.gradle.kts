plugins { kotlin("jvm"); id("org.jetbrains.compose"); id("org.jetbrains.kotlin.plugin.compose") }
kotlin { jvmToolchain(21) }
sourceSets.main { kotlin.srcDir("../shared/src/main/kotlin") }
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
        packageName = "EuskeraB07N"
        packageVersion = "0.1.0"
        modules("java.sql", "java.desktop", "java.management", "jdk.unsupported")
    }
} }
tasks.test {
    systemProperty("probe.classpath", sourceSets.main.get().runtimeClasspath.asPath)
    systemProperty("evidence.dir", rootProject.file("evidencias/automaticas").absolutePath)
    testLogging { events("passed", "failed", "skipped"); showStandardStreams = true }
}
