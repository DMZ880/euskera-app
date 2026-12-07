param(
    [ValidateSet('Logic','Windows','Android','Package','Emulator','All')][string]$Block='Logic',
    [string]$AndroidSerial
)
$ErrorActionPreference='Stop'
$root=Split-Path (Split-Path $PSScriptRoot -Parent) -Parent
Push-Location $root
try {
    $windows=@(':desktop:studyExperienceWindows',':desktop:busA2Windows',':desktop:uiSmoke',':desktop:personalPracticeWindows',':desktop:guidedConsultationWindows',':desktop:guidedTurnPracticeWindows',':desktop:errorObservationWindows')
    switch($Block) {
        'Logic' { $tasks=@(':desktop:test') }
        'Windows' { $tasks=$windows }
        'Android' { $tasks=@(':androidApp:assembleDebug',':androidApp:assembleDebugAndroidTest',':androidApp:lintDebug','--init-script','evidencias/b32/android-local.init.gradle') }
        'Package' { $tasks=@(':desktop:createDistributable',':androidApp:assembleDebug',':androidApp:lintDebug','--init-script','evidencias/b32/android-local.init.gradle') }
        'All' { $tasks=@(':desktop:test')+$windows+@(':desktop:createDistributable',':androidApp:assembleDebug',':androidApp:assembleDebugAndroidTest',':androidApp:lintDebug','--init-script','evidencias/b32/android-local.init.gradle') }
        'Emulator' {
            if($AndroidSerial -notmatch '^emulator-[0-9]+$') { throw 'Elige explícitamente un emulador: -AndroidSerial emulator-5554. Nunca se borra ni instala en un móvil físico.' }
            $tasks=@('-PuxTestProfile',':androidApp:assembleDebug',':androidApp:assembleDebugAndroidTest','--init-script','evidencias/b32/android-local.init.gradle')
        }
    }
    & ./evidencias/b13/run-checks.ps1 -Tasks $tasks
    if($LASTEXITCODE) { throw "Gradle falló: $LASTEXITCODE" }
    if($Block -in @('Package','All')) {
        New-Item -ItemType Directory -Force entrega/Personal/Windows,entrega/Personal/Android | Out-Null
        # Only replace this task-owned program image; profiles are stored elsewhere.
        $windowsRoot=[IO.Path]::GetFullPath((Join-Path $root 'entrega/Personal/Windows'))
        $programImage=[IO.Path]::GetFullPath((Join-Path $windowsRoot 'Euskera'))
        if(!$programImage.StartsWith($windowsRoot+[IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase) -or [IO.Path]::GetFileName($programImage) -ne 'Euskera') { throw 'Destino de programa fuera de la entrega prevista' }
        if(Test-Path -LiteralPath $programImage) {
            if((Get-Item -LiteralPath $programImage).Attributes -band [IO.FileAttributes]::ReparsePoint) { throw 'El destino no puede ser un enlace' }
            Remove-Item -LiteralPath $programImage -Recurse -Force
        }
        Copy-Item -LiteralPath desktop/build/compose/binaries/main/app/Euskera -Destination $windowsRoot -Recurse
        Copy-Item -LiteralPath androidApp/build/outputs/apk/debug/androidApp-debug.apk -Destination entrega/Personal/Android/Euskera-0.2.0-personal-debug.apk -Force
        $packageFiles=@(Get-ChildItem entrega/Personal/Windows/Euskera,entrega/Personal/Android -File -Recurse | ForEach-Object {
            @{ path=$_.FullName.Substring($root.Length+1).Replace('\','/'); bytes=$_.Length; sha256=(Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash.ToLowerInvariant() }
        })
        @{ version='0.2.0-personal'; audience='personal-local'; windows_runtime_included=$true; android_application_id='eu.euskera.prototype'; android_version_code=4; sqlite_schema=4; backup_zip_version=2; files=$packageFiles } |
            ConvertTo-Json -Depth 6 | Set-Content -Encoding utf8 evidencias/ux/PAQUETES.json
    }
    if($Block -eq 'Emulator') {
        $adb='C:/Users/USUARIO/AppData/Local/Android/Sdk/platform-tools/adb.exe'
        & $adb -s $AndroidSerial install -r androidApp/build/outputs/apk/debug/androidApp-debug.apk
        if($LASTEXITCODE) { throw 'No se instaló el APK aislado' }
        & $adb -s $AndroidSerial install -r androidApp/build/outputs/apk/androidTest/debug/androidApp-debug-androidTest.apk
        if($LASTEXITCODE) { throw 'No se instaló la instrumentación aislada' }
        & $adb -s $AndroidSerial shell pm clear eu.euskera.prototype.uxtest
        if($LASTEXITCODE) { throw 'No se pudo preparar exclusivamente el perfil sintético .uxtest' }
        foreach($mode in @('study-ui','study-ui-reopen')) {
            if($mode -eq 'study-ui-reopen') { & $adb -s $AndroidSerial shell am force-stop eu.euskera.prototype.uxtest }
            $result=(& $adb -s $AndroidSerial shell am instrument -w -e mode $mode eu.euskera.prototype.uxtest.test/eu.euskera.prototype.AudioRegressionInstrumentation | Out-String)
            $result | Set-Content -Encoding utf8 "build/ux-$mode.log"
            Write-Output $result
            if($result -match '(?m)^FAIL\b|INSTRUMENTATION_FAILED|Process crashed' -or $result -notmatch 'PASS.*checkpoint') { throw "Android $mode falló" }
        }
    }
} finally { Pop-Location }
