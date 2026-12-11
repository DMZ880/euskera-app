param([string[]]$Tasks = @(':desktop:b13RestrictedTests', ':androidApp:assembleDebug', ':androidApp:assembleDebugAndroidTest'))
$ErrorActionPreference = 'Stop'
$env:JAVA_HOME = 'C:/Program Files/Android/Android Studio/jbr'
# Gradle/Android caches live OUTSIDE the repository (prototipo_b07n\.tools of the original working copy).
# Override with EUSKERA_GRADLE_USER_HOME / EUSKERA_ANDROID_USER_HOME; the defaults keep the historical paths.
$toolsDefault = 'C:/Users/USUARIO/Documents/Euskera/prototipo_b07n/.tools'
$env:GRADLE_USER_HOME = if ($env:EUSKERA_GRADLE_USER_HOME) { $env:EUSKERA_GRADLE_USER_HOME } else { "$toolsDefault/gradle-home" }
$env:ANDROID_USER_HOME = if ($env:EUSKERA_ANDROID_USER_HOME) { $env:EUSKERA_ANDROID_USER_HOME } else { "$toolsDefault/android-user" }
if (!(Test-Path -LiteralPath "$env:GRADLE_USER_HOME/wrapper/dists")) { throw "GRADLE_USER_HOME sin distribucion de Gradle: $env:GRADLE_USER_HOME (define EUSKERA_GRADLE_USER_HOME)" }
$env:ANDROID_HOME = 'C:/Users/USUARIO/AppData/Local/Android/Sdk'
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$agentJar = Get-ChildItem "$env:GRADLE_USER_HOME/wrapper/dists" -Recurse -Filter gradle-instrumentation-agent-9.6.0.jar | Select-Object -First 1 -ExpandProperty FullName
if (!$agentJar) { throw "No se encuentra gradle-instrumentation-agent-9.6.0.jar en $env:GRADLE_USER_HOME" }
$env:JAVA_OPTS = "-Xmx2048m -Dfile.encoding=UTF-8 -javaagent:$agentJar"
Write-Output ("Requested Gradle arguments: " + ($Tasks -join " "))
& ./gradlew.bat @Tasks --init-script evidencias/b13/restricted.init.gradle --offline --console=plain --no-daemon '-Dorg.gradle.jvmargs=-Xms64m -Xmx2048m -Dfile.encoding=UTF-8'
exit $LASTEXITCODE
