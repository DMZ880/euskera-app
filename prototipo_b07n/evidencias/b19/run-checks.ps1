param()
$ErrorActionPreference = 'Stop'
$env:TEMP='C:\Users\USUARIO\AppData\Local\Temp'
$env:TMP=$env:TEMP
$classes=@('ProgressDashboardTests','AssessmentTests','AdaptivePlanTests','BackupTests','CardReviewTests',
    'VocabularyTests','ProgressTests','EvaluationTests','ContentTests','CoreTests',
    'AudioSignalTests','AudioSessionTests','DesktopAudioTests','PitchPreservingTempoTests') |
    ForEach-Object { 'eu.euskera.prototype.' + $_ }
# Reuses the existing offline launcher/JBR/SDK/cache and the same JUnit classes.
# Run from prototipo_b07n. No dependencies, downloads, personal profiles or authority records.
& "$PSScriptRoot/../b13/run-checks.ps1" -Tasks @(':desktop:b13RestrictedTests',
    ('--args=' + ($classes -join ' ')), ':desktop:uiSmoke', ':androidApp:assembleDebug',
    ':androidApp:compileDebugAndroidTestKotlin', ':androidApp:lintDebug', '--continue')
exit $LASTEXITCODE
