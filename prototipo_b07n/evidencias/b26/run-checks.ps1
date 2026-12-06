param([ValidateSet('Unit','Regression','Standard','Windows','Android','Demo')][string]$Block = 'Unit')
$ErrorActionPreference = 'Stop'
Push-Location (Resolve-Path "$PSScriptRoot/../..")
try {
    $taskArgs = switch ($Block) {
        'Unit' { @(':desktop:b13RestrictedTests','--args=eu.euskera.prototype.EventSyncTests') }
        'Regression' {
            $classes = Get-ChildItem desktop/src/test/kotlin/eu/euskera/prototype -Filter '*Tests.kt' |
                Sort-Object Name | ForEach-Object { 'eu.euskera.prototype.' + $_.BaseName }
            @(':desktop:b13RestrictedTests',('--args=' + ($classes -join ' ')))
        }
        'Standard' { @(':desktop:test','--rerun-tasks') }
        'Windows' { @(':desktop:uiSmoke',':desktop:personalPracticeWindows',':desktop:errorObservationWindows',':desktop:guidedTurnPracticeWindows',':desktop:guidedConsultationWindows') }
        'Android' { @(':androidApp:assembleDebug',':androidApp:compileDebugAndroidTestKotlin',':androidApp:assembleDebugAndroidTest',':androidApp:lintDebug') }
        'Demo' { @(':desktop:syncProfiles') }
    }
    & "$PSScriptRoot/../b13/run-checks.ps1" -Tasks $taskArgs
    $result = $LASTEXITCODE
    if ($result -ne 0) { exit $result }
} finally { Pop-Location }
exit 0
