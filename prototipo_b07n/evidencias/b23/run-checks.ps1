param([ValidateSet('First','Unit','Regression','Windows','Android','All')][string]$Block = 'Unit')
$ErrorActionPreference = 'Stop'
Push-Location (Resolve-Path "$PSScriptRoot/../..")
try {
    $output = Join-Path (Get-Location) 'build/reports/b23'
    New-Item -ItemType Directory -Force $output | Out-Null
    $tasks = @()
    if ($Block -eq 'First') { $tasks = @(':desktop:guidedTurnPracticeWindows', '--args=first') }
    if ($Block -eq 'Unit') { $tasks = @(':desktop:b13RestrictedTests', '--args=eu.euskera.prototype.GuidedTurnPracticeTests') }
    if ($Block -in @('Regression','All')) {
        $classes = @('GuidedTurnPracticeTests','GuidedConsultationTests','PersonalPracticeTests','ProgressDashboardTests','AssessmentTests','AdaptivePlanTests',
            'BackupTests','CardReviewTests','VocabularyTests','ProgressTests','EvaluationTests','ContentTests',
            'CoreTests','AudioSignalTests','AudioSessionTests','DesktopAudioTests','PitchPreservingTempoTests') |
            ForEach-Object { 'eu.euskera.prototype.' + $_ }
        $tasks += @(':desktop:b13RestrictedTests', ('--args=' + ($classes -join ' ')))
    }
    if ($Block -in @('Windows','All')) { $tasks += @(':desktop:guidedTurnPracticeWindows', ':desktop:guidedConsultationWindows', ':desktop:uiSmoke', ':desktop:personalPracticeWindows') }
    if ($Block -in @('Android','All')) { $tasks += @(':androidApp:assembleDebug', ':androidApp:compileDebugAndroidTestKotlin', ':androidApp:lintDebug') }
    # Existing offline launcher/cache; no dependency, model or global installation.
    & "$PSScriptRoot/../b13/run-checks.ps1" -Tasks $tasks 2>&1 | Tee-Object "$output/$Block.txt"
    $code = $LASTEXITCODE
    "exit=$code" | Add-Content "$output/$Block.txt"
    if ($code -ne 0) { exit $code }
} finally { Pop-Location }
exit 0
