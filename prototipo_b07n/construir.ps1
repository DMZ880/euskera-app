param([switch]$Offline)
$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
$names = @('JAVA_HOME','GRADLE_USER_HOME','ANDROID_USER_HOME','ANDROID_HOME','ANDROID_SDK_ROOT','EUSKERA_PACKAGE_JAVA')
$previous = @{}
foreach ($name in $names) { $previous[$name] = [Environment]::GetEnvironmentVariable($name,'Process') }
try {
    $buildJava = $env:JAVA_HOME
    if (!$buildJava -or !(Test-Path (Join-Path $buildJava 'bin\java.exe'))) {
        $studioJbr = Join-Path $env:ProgramFiles 'Android\Android Studio\jbr'
        if (Test-Path (Join-Path $studioJbr 'bin\java.exe')) { $buildJava = $studioJbr }
    }
    if (!$buildJava -or !(Test-Path (Join-Path $buildJava 'bin\java.exe'))) {
        throw 'Instala Android Studio o define JAVA_HOME con un JDK 21 disponible.'
    }

    $packageJava = $env:EUSKERA_PACKAGE_JAVA
    if (!$packageJava -or !(Test-Path (Join-Path $packageJava 'bin\jpackage.exe'))) {
        $jpackageCommand = Get-Command jpackage.exe -ErrorAction SilentlyContinue
        if ($jpackageCommand) { $packageJava = Split-Path (Split-Path $jpackageCommand.Source -Parent) -Parent }
    }
    if (!$packageJava -or !(Test-Path (Join-Path $packageJava 'bin\jpackage.exe'))) {
        throw 'Define EUSKERA_PACKAGE_JAVA con un JDK que incluya jpackage, o añade jpackage.exe al PATH.'
    }

    $androidSdk = $env:ANDROID_SDK_ROOT
    if (!$androidSdk) { $androidSdk = $env:ANDROID_HOME }
    if (!$androidSdk) { $androidSdk = Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
    if (!(Test-Path $androidSdk)) {
        throw 'No se encontró el Android SDK; define ANDROID_SDK_ROOT o ANDROID_HOME.'
    }

    $env:JAVA_HOME = $buildJava
    $env:EUSKERA_PACKAGE_JAVA = $packageJava
    # Caches fuera del repositorio; sobreescribibles con EUSKERA_GRADLE_USER_HOME / EUSKERA_ANDROID_USER_HOME.
    $env:GRADLE_USER_HOME = if ($env:EUSKERA_GRADLE_USER_HOME) { $env:EUSKERA_GRADLE_USER_HOME } else { Join-Path $PSScriptRoot '.tools\gradle-home' }
    $env:ANDROID_USER_HOME = if ($env:EUSKERA_ANDROID_USER_HOME) { $env:EUSKERA_ANDROID_USER_HOME } else { Join-Path $PSScriptRoot '.tools\android-user' }
    $env:ANDROID_HOME = $androidSdk
    $env:ANDROID_SDK_ROOT = $androidSdk

    $buildArgs = @(':desktop:test',':desktop:createDistributable',':androidApp:assembleDebug','--console=plain')
    if ($Offline) { $buildArgs += '--offline' }
    & .\gradlew.bat @buildArgs
    if ($LASTEXITCODE -ne 0) { throw "Gradle terminó con código $LASTEXITCODE. Consulta la salida; no se marca como superado." }
    New-Item -ItemType Directory -Force entrega\Windows,entrega\Android | Out-Null
    Copy-Item -Path desktop\build\compose\binaries\main\app\EuskeraB07N\* -Destination entrega\Windows -Recurse -Force
    Copy-Item -LiteralPath androidApp\build\outputs\apk\debug\androidApp-debug.apk -Destination entrega\Android\EuskeraB07N-debug.apk -Force
    Write-Host 'Generados entrega\Windows\EuskeraB07N.exe y entrega\Android\EuskeraB07N-debug.apk'
} finally {
    foreach ($name in $names) { [Environment]::SetEnvironmentVariable($name,$previous[$name],'Process') }
    Pop-Location
}
