param([ValidateSet('Gateway','Windows','Android','Regression','All')][string]$Block = 'Gateway')
$ErrorActionPreference = 'Stop'
$OutputEncoding = [Console]::OutputEncoding = [System.Text.UTF8Encoding]::new()
$env:PYTHONUTF8 = '1'
Push-Location (Resolve-Path "$PSScriptRoot/../..")
try {
    $output = Join-Path (Get-Location) 'build/reports/b21'
    New-Item -ItemType Directory -Force $output | Out-Null
    if ($Block -in @('Gateway','All')) {
        & python -W error::ResourceWarning -m unittest discover -s gateway_b21 -v 2>&1 | Tee-Object "$output/GATEWAY.txt"
        if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    }
    $tasks = @()
    if ($Block -in @('Regression','All')) {
        $classes = @('PersonalPracticeTests','ProgressDashboardTests','AssessmentTests','AdaptivePlanTests',
            'BackupTests','CardReviewTests','VocabularyTests','ProgressTests','EvaluationTests','ContentTests',
            'CoreTests','AudioSignalTests','AudioSessionTests','DesktopAudioTests','PitchPreservingTempoTests') |
            ForEach-Object { 'eu.euskera.prototype.' + $_ }
        $tasks += @(':desktop:b13RestrictedTests', ('--args=' + ($classes -join ' ')))
    }
    if ($Block -in @('Windows','All')) {
        $tasks += @(':desktop:uiSmoke', ':desktop:personalPracticeWindows')
    }
    if ($Block -in @('Android','All')) {
        $tasks += @(':androidApp:assembleDebug', ':androidApp:compileDebugAndroidTestKotlin', ':androidApp:lintDebug')
    }
    if ($tasks.Count -gt 0) {
        # Same locked, offline Gradle/JUnit runner as B20; never downloads dependencies.
        & "$PSScriptRoot/../b13/run-checks.ps1" -Tasks $tasks 2>&1 | Tee-Object "$output/$Block.txt"
        if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    }
} finally {
    Pop-Location
}
exit 0
