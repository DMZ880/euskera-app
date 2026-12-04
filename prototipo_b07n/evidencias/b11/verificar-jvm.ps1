param(
    [string]$JavaHome = 'C:/Program Files/Android/Android Studio/jbr',
    [string]$CacheRoot = 'C:/Users/USUARIO/Documents/Euskera/prototipo_b07n/.tools/gradle-home/caches/modules-2/files-2.1'
)
$ErrorActionPreference = 'Stop'
# Offline fallback for the domain and B10 bridge when Gradle's local daemon is unavailable.
# No precompiled application classes, UI, downloads or dependency installation are used.
$projectRoot = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$outputRoot = Join-Path $projectRoot ('build/b11-jvm-direct/' + [guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $outputRoot -Force | Out-Null
$java = Join-Path $JavaHome 'bin/java.exe'
function CachedJar([string]$group, [string]$artifact, [string]$version) {
    $directory = Join-Path $CacheRoot "$group/$artifact/$version"
    $jars = @(Get-ChildItem -LiteralPath $directory -Recurse -File -Filter "$artifact-$version.jar")
    if ($jars.Count -ne 1) { throw "Expected one cached JAR: $group/$artifact/$version" }
    return $jars[0].FullName
}
$libraries = @(
    (CachedJar 'org.jetbrains.kotlin' 'kotlin-stdlib' '2.5.0')
    (CachedJar 'org.jetbrains.kotlin' 'kotlin-test' '2.5.0')
    (CachedJar 'org.jetbrains.kotlin' 'kotlin-test-junit' '2.5.0')
    (CachedJar 'org.jetbrains.kotlinx' 'kotlinx-serialization-core-jvm' '1.9.0')
    (CachedJar 'org.jetbrains.kotlinx' 'kotlinx-serialization-json-jvm' '1.9.0')
    (CachedJar 'androidx.sqlite' 'sqlite-jvm' '2.7.1')
    (CachedJar 'androidx.sqlite' 'sqlite-bundled-jvm' '2.7.1')
    (CachedJar 'org.jetbrains' 'annotations' '23.0.0')
    (CachedJar 'junit' 'junit' '4.13.2')
    (CachedJar 'org.hamcrest' 'hamcrest-core' '1.3')
)
$compiler = @(
    (CachedJar 'org.jetbrains.kotlin' 'kotlin-compiler-embeddable' '2.5.0')
    (CachedJar 'org.jetbrains.kotlin' 'kotlin-build-tools-api' '2.5.0')
    (CachedJar 'org.jetbrains.kotlin' 'kotlin-reflect' '1.6.10')
    (CachedJar 'org.jetbrains.kotlin' 'kotlin-daemon-embeddable' '2.5.0')
    (CachedJar 'org.jetbrains.kotlinx' 'kotlinx-coroutines-core-jvm' '1.8.0')
) + $libraries
$mainDirectory = Join-Path $projectRoot 'shared/src/main/kotlin/eu/euskera/prototype'
$testDirectory = Join-Path $projectRoot 'desktop/src/test/kotlin/eu/euskera/prototype'
$sources = @('Audio.kt', 'Backup.kt', 'ProductBackup.kt', 'CardReview.kt', 'Fsrs5.kt', 'Vocabulary.kt', 'Store.kt', 'Progress.kt', 'SqliteProgressRepository.kt',
    'EvaluationAttemptPayload.kt', 'evaluation/DeterministicEvaluator.kt',
    'content/ContentFiles.kt','content/ContentJson.kt','content/ContentRepository.kt',
    'content/ManifestSchema.kt','content/LessonContent.kt','content/LessonJourney.kt') | ForEach-Object { Join-Path $mainDirectory $_ }
$sources += @('EvaluationFixtures.kt', 'EvaluationTests.kt', 'ProgressTests.kt', 'AudioSignalTests.kt') |
    ForEach-Object { Join-Path $testDirectory $_ }
$classes = Join-Path $outputRoot 'classes'
& $java -cp ($compiler -join ';') org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect `
    -jvm-target 21 -classpath ($libraries -join ';') -d $classes @sources
if ($LASTEXITCODE -ne 0) { throw "Kotlin compilation failed: $LASTEXITCODE" }
Push-Location (Join-Path $projectRoot 'desktop')
try {
    & $java --enable-native-access=ALL-UNNAMED -cp ((@($classes) + $libraries) -join ';') org.junit.runner.JUnitCore `
        eu.euskera.prototype.EvaluationTests eu.euskera.prototype.ProgressTests eu.euskera.prototype.AudioSignalTests
    if ($LASTEXITCODE -ne 0) { throw "JUnit failed: $LASTEXITCODE" }
} finally { Pop-Location }
Write-Output "Compiled sources and executed JVM tests; output: $outputRoot"
# Android/Compose builds and CoreTests (which launch the app probe) still require Gradle.
