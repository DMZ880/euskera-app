param()
$ErrorActionPreference = 'Stop'
$OutputEncoding = [Console]::OutputEncoding = [System.Text.UTF8Encoding]::new()
$env:TEMP='C:\Users\USUARIO\AppData\Local\Temp'
$env:TMP=$env:TEMP
$classes=@('PersonalPracticeTests','ProgressDashboardTests','AssessmentTests','AdaptivePlanTests',
    'BackupTests','CardReviewTests','VocabularyTests','ProgressTests','EvaluationTests','ContentTests',
    'CoreTests','AudioSignalTests','AudioSessionTests','DesktopAudioTests','PitchPreservingTempoTests') |
    ForEach-Object { 'eu.euskera.prototype.' + $_ }
# Run from prototipo_b07n. Reuses locked dependencies, original smoke and existing offline launcher.
& "$PSScriptRoot/../../b13/run-checks.ps1" -Tasks @(':desktop:b13RestrictedTests',
    ('--args=' + ($classes -join ' ')), ':desktop:uiSmoke', ':desktop:personalPracticeWindows',
    ':androidApp:assembleDebug', ':androidApp:compileDebugAndroidTestKotlin', ':androidApp:lintDebug', '--continue')
exit $LASTEXITCODE
