param([ValidateSet('Logic','Windows','Android','Public')][string]$Block='Logic')
$ErrorActionPreference='Stop'
switch ($Block) {
    'Logic' { $tasks=@(':desktop:b13RestrictedTests','--args=eu.euskera.prototype.BusA2Tests eu.euskera.prototype.PersonalPracticeTests eu.euskera.prototype.ErrorObservationTests eu.euskera.prototype.GuidedConsultationTests') }
    'Windows' { $tasks=@(':desktop:busA2Windows') }
    'Android' { $tasks=@(':androidApp:assembleDebug',':androidApp:compileDebugAndroidTestKotlin','--init-script','evidencias/b32/android-local.init.gradle') }
    'Public' { $tasks=@('-PpublicTrial',':desktop:jar',':androidApp:mergeDebugAssets') }
}
& "$PSScriptRoot/../b13/run-checks.ps1" -Tasks $tasks
exit $LASTEXITCODE
