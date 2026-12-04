param([string[]]$Tasks = @(':desktop:b13RestrictedTests', ':androidApp:assembleDebug', ':androidApp:assembleDebugAndroidTest'))
$ErrorActionPreference = 'Stop'
$env:JAVA_HOME = 'C:/Program Files/Android/Android Studio/jbr'
$env:GRADLE_USER_HOME = 'C:/Users/USUARIO/Documents/Euskera/prototipo_b07n/.tools/gradle-home'
$env:ANDROID_USER_HOME = 'C:/Users/USUARIO/Documents/Euskera/prototipo_b07n/.tools/android-user'
$env:ANDROID_HOME = 'C:/Users/USUARIO/AppData/Local/Android/Sdk'
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$agentJar = Get-ChildItem "$env:GRADLE_USER_HOME/wrapper/dists" -Recurse -Filter gradle-instrumentation-agent-9.6.0.jar | Select-Object -First 1 -ExpandProperty FullName
$env:JAVA_OPTS = "-Xmx2048m -Dfile.encoding=UTF-8 -javaagent:$agentJar"
Write-Output ("Requested Gradle arguments: " + ($Tasks -join " "))
& ./gradlew.bat @Tasks --init-script evidencias/b13/restricted.init.gradle --offline --console=plain --no-daemon '-Dorg.gradle.jvmargs=-Xms64m -Xmx2048m -Dfile.encoding=UTF-8'
exit $LASTEXITCODE
