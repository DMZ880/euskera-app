param([switch]$SkipCompile)
$ErrorActionPreference='Stop'
$root=Split-Path $PSScriptRoot -Parent
$previousPath=$env:PATH
$previousPackageJava=$env:EUSKERA_PACKAGE_JAVA
Push-Location $root
try {
    if (!$SkipCompile) {
        & ./evidencias/b13/run-checks.ps1 -Tasks @('b28RuntimeInputs','--init-script','packaging/audit.init.gradle','-PpublicTrial')
        if ($LASTEXITCODE) { throw 'B28 dependency resolution failed' }
        python packaging/verify_public.py --inputs
        if ($LASTEXITCODE) { throw 'Unapproved public input' }
        $env:EUSKERA_PACKAGE_JAVA='C:/Program Files/Java/jdk-25'
        & ./evidencias/b13/run-checks.ps1 -Tasks @(':desktop:createDistributable',':androidApp:assembleDebug','-PpublicTrial')
        if ($LASTEXITCODE) { throw 'B28 compilation failed' }
    }
    $image=Join-Path $root 'desktop/build-public-trial/compose/binaries/main/app/EuskeraB28Trial'
    New-Item -ItemType Directory -Force "$image/legal", entrega/B28/Windows, entrega/B28/Android | Out-Null
    Copy-Item -LiteralPath 'packaging/notices/distribution/THIRD_PARTY_NOTICES.txt' -Destination "$image/legal/THIRD_PARTY_NOTICES.txt" -Force
    Copy-Item -LiteralPath 'packaging/TRIAL_TERMS.txt' -Destination "$image/legal/TRIAL_TERMS.txt" -Force
    Copy-Item -LiteralPath 'packaging/approved-dependencies.json' -Destination "$image/legal/DEPENDENCIES.json" -Force
    $candidate=Join-Path $root ('build/b28-candidate-'+[guid]::NewGuid().ToString())
    New-Item -ItemType Directory -Path $candidate | Out-Null
    $candidateApk=Join-Path $candidate 'EuskeraB28Trial-0.28.1-local-debug.apk'
    Copy-Item -LiteralPath 'androidApp/build-public-trial/outputs/apk/debug/androidApp-debug.apk' -Destination $candidateApk
    $env:PATH=(Join-Path $root 'build/wix311')+';'+$env:PATH
    & 'C:/Program Files/Java/jdk-25/bin/jpackage.exe' --type msi --app-image $image --dest $candidate --name EuskeraB28Trial --app-version 0.28.1 --vendor 'Euskera local project' --description 'B28 copia local de prueba, sin lecciones distribuidas' --win-per-user-install --install-dir "EuskeraB28TrialApp" --win-menu --win-menu-group 'Euskera B28 prueba local' --win-shortcut --win-upgrade-uuid '58d37983-6791-497f-ae29-a50a0bcb2e28' --license-file (Join-Path $root 'packaging/TRIAL_TERMS.txt')
    if ($LASTEXITCODE) { throw 'MSI generation failed' }
    python packaging/verify_public.py --inputs --apk $candidateApk
    if ($LASTEXITCODE) { throw 'Public APK verification failed' }
    $candidateMsi=Join-Path $candidate 'EuskeraB28Trial-0.28.1.msi'
    & ./packaging/inspect-msi.ps1 -Msi $candidateMsi
    Copy-Item -LiteralPath $candidateMsi -Destination 'entrega/B28/Windows/EuskeraB28Trial-0.28.1.msi' -Force
    Copy-Item -LiteralPath $candidateApk -Destination 'entrega/B28/Android/EuskeraB28Trial-0.28.1-local-debug.apk' -Force
    Write-Output 'PASS actual MSI/APK payload audit; local trial only, no publication.'
} finally {
    $env:PATH=$previousPath
    $env:EUSKERA_PACKAGE_JAVA=$previousPackageJava
    Pop-Location
}
