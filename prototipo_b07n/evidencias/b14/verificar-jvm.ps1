param(
    [string]$JavaHome = 'C:/Program Files/Android/Android Studio/jbr',
    [string]$CacheRoot = 'C:/Users/USUARIO/Documents/Euskera/prototipo_b07n/.tools/gradle-home/caches/modules-2/files-2.1',
    [switch]$OnlyB14
)
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$out = Join-Path $root ('build/b14-jvm-direct/' + [guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $out -Force | Out-Null
$java = Join-Path $JavaHome 'bin/java.exe'
function Jar([string]$group, [string]$artifact, [string]$version) {
    $files = @(Get-ChildItem (Join-Path $CacheRoot "$group/$artifact/$version") -Recurse -File -Filter "$artifact-$version.jar")
    if ($files.Count -ne 1) { throw "Expected one cached JAR: $group/$artifact/$version" }
    $files[0].FullName
}
$libraries = @(
    (Jar 'org.jetbrains.kotlin' 'kotlin-stdlib' '2.5.0'),
    (Jar 'org.jetbrains.kotlin' 'kotlin-test' '2.5.0'),
    (Jar 'org.jetbrains.kotlin' 'kotlin-test-junit' '2.5.0'),
    (Jar 'org.jetbrains.kotlinx' 'kotlinx-serialization-core-jvm' '1.9.0'),
    (Jar 'org.jetbrains.kotlinx' 'kotlinx-serialization-json-jvm' '1.9.0'),
    (Jar 'androidx.sqlite' 'sqlite-jvm' '2.7.1'),
    (Jar 'androidx.sqlite' 'sqlite-bundled-jvm' '2.7.1'),
    (Jar 'org.jetbrains' 'annotations' '23.0.0'),
    (Jar 'junit' 'junit' '4.13.2'),
    (Jar 'org.hamcrest' 'hamcrest-core' '1.3')
)
$compiler = @(
    (Jar 'org.jetbrains.kotlin' 'kotlin-compiler-embeddable' '2.5.0'),
    (Jar 'org.jetbrains.kotlin' 'kotlin-build-tools-api' '2.5.0'),
    (Jar 'org.jetbrains.kotlin' 'kotlin-reflect' '1.6.10'),
    (Jar 'org.jetbrains.kotlin' 'kotlin-daemon-embeddable' '2.5.0'),
    (Jar 'org.jetbrains.kotlinx' 'kotlinx-coroutines-core-jvm' '1.8.0')
) + $libraries
$main = Join-Path $root 'shared/src/main/kotlin/eu/euskera/prototype'
$sources = @('Audio.kt','Backup.kt','ProductBackup.kt','CardReview.kt','Fsrs5.kt','Store.kt','Progress.kt','SqliteProgressRepository.kt','Vocabulary.kt',
    'EvaluationAttemptPayload.kt','evaluation/DeterministicEvaluator.kt',
    'content/ContentFiles.kt','content/ContentJson.kt','content/ContentRepository.kt',
    'content/ManifestSchema.kt','content/LessonContent.kt','content/LessonJourney.kt') | ForEach-Object { Join-Path $main $_ }
$tests = Join-Path $root 'desktop/src/test/kotlin/eu/euskera/prototype'
$sources += @('VocabularyTests.kt','ProgressTests.kt','EvaluationTests.kt','EvaluationFixtures.kt',
    'AudioSignalTests.kt','ContentTests.kt') | ForEach-Object { Join-Path $tests $_ }
$sources += Join-Path $root 'shared/src/testFixtures/kotlin/eu/euskera/prototype/content/ContentScenarios.kt'
$classes = Join-Path $out 'classes'
& $java -cp ($compiler -join ';') org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect `
    -jvm-target 21 -classpath ($libraries -join ';') -d $classes @sources
if ($LASTEXITCODE -ne 0) { throw "Kotlin compilation failed: $LASTEXITCODE" }
Push-Location (Join-Path $root 'desktop')
try {
    $testClasses = @('eu.euskera.prototype.VocabularyTests')
    if (-not $OnlyB14) { $testClasses += @('eu.euskera.prototype.ProgressTests',
        'eu.euskera.prototype.EvaluationTests','eu.euskera.prototype.AudioSignalTests','eu.euskera.prototype.ContentTests') }
    & $java --enable-native-access=ALL-UNNAMED -cp ((@($classes) + $libraries) -join ';') org.junit.runner.JUnitCore `
        @testClasses
    if ($LASTEXITCODE -ne 0) { throw "JUnit failed: $LASTEXITCODE" }
} finally { Pop-Location }
Write-Output "B14 direct JVM classes: $classes"
