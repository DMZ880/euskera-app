param(
    [ValidateSet('Logic','Windows','Android','Package','Emulator')][string]$Block='Logic',
    [string]$AndroidSerial
)
$ErrorActionPreference='Stop'
# Job start (UTC): the verifier rejects any report older than this run.
$started=[datetime]::UtcNow.AddSeconds(-1).ToString('o')
$root=Split-Path (Split-Path $PSScriptRoot -Parent) -Parent
Push-Location $root
try {
    switch($Block) {
        # --rerun-tasks: an UP-TO-DATE test task executes nothing and must never count as a green run.
        'Logic' { $tasks=@(':desktop:test','--rerun-tasks') }
        'Windows' { $tasks=@(':desktop:personalDataWindows',':desktop:studyExperienceWindows',':desktop:busA2Windows',':desktop:uiSmoke') }
        'Android' { $tasks=@(':androidApp:assembleDebug',':androidApp:assembleDebugAndroidTest',':androidApp:lintDebug','--init-script','evidencias/b32/android-local.init.gradle') }
        'Package' {
            # 0.4.0 onwards: Windows only, written to entrega/Personal-0.4.0. Never rebuilds or replaces entrega/Personal-0.3.0.
            & ./evidencias/personal_0.4.0/package-windows.ps1
            if($LASTEXITCODE) { throw "Empaquetado 0.4.0 falló: $LASTEXITCODE" }
            return
        }
        'Emulator' {
            if($AndroidSerial -notmatch '^emulator-[0-9]+$') { throw 'Elige explícitamente un emulador aislado; nunca un móvil físico.' }
            $tasks=@('-PuxTestProfile',':androidApp:assembleDebug',':androidApp:assembleDebugAndroidTest','--init-script','evidencias/b32/android-local.init.gradle')
        }
    }
    & ./evidencias/b13/run-checks.ps1 -Tasks $tasks
    $gradleExit=$LASTEXITCODE
    if($Block -eq 'Logic') {
        # Same verifier as CI: fresh JUnit XML, non-empty, every required suite executed, no failures, no unapproved skips.
        $commit=git rev-parse HEAD
        python -I -X utf8 ../ci/verify_test_results.py --manifest ../ci/required_checks.json --job logic-local --junit-root desktop/build/test-results/test --not-before $started --tested-commit $commit --run-id "local-$started" --output build/reports/ci/logic-summary.json
        $verifierExit=$LASTEXITCODE
        if($gradleExit) { throw "Gradle falló: $gradleExit (verificador: $verifierExit)" }
        if($verifierExit) { throw "El verificador de resultados rechazó la ejecución: $verifierExit" }
    }
    if($gradleExit) { throw "Gradle falló: $gradleExit" }
    if($Block -eq 'Emulator') {
        $adb='C:/Users/USUARIO/AppData/Local/Android/Sdk/platform-tools/adb.exe'
        & $adb -s $AndroidSerial install -r androidApp/build/outputs/apk/debug/androidApp-debug.apk
        if($LASTEXITCODE) { throw 'No se instaló el APK .uxtest' }
        & $adb -s $AndroidSerial install -r androidApp/build/outputs/apk/androidTest/debug/androidApp-debug-androidTest.apk
        if($LASTEXITCODE) { throw 'No se instaló la instrumentación .uxtest' }
        foreach($scenario in @('study','d05')) {
            & $adb -s $AndroidSerial shell pm clear eu.euskera.prototype.uxtest
            if($LASTEXITCODE) { throw 'No se pudo preparar exclusivamente el perfil sintético .uxtest' }
            $modes=if($scenario -eq 'study') { @('study-ui','study-ui-reopen') } else { @('d05-ui','d05-ui-reopen') }
            foreach($mode in $modes) {
                & $adb -s $AndroidSerial shell am force-stop eu.euskera.prototype.uxtest
                python evidencias/d05/run-android-ui.py $AndroidSerial $mode
                if($LASTEXITCODE) { throw "Android $mode falló; consulta el registro de esa prueba" }
            }
        }
        python evidencias/d05/capture-android.py $AndroidSerial
        if($LASTEXITCODE) { throw 'No se pudieron guardar las capturas sintéticas D05' }
    }
} finally { Pop-Location }
