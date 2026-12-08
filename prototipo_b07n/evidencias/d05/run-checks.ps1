param(
    [ValidateSet('Logic','Windows','Android','Package','Emulator')][string]$Block='Logic',
    [string]$AndroidSerial
)
$ErrorActionPreference='Stop'
$root=Split-Path (Split-Path $PSScriptRoot -Parent) -Parent
Push-Location $root
try {
    switch($Block) {
        'Logic' { $tasks=@(':desktop:test') }
        'Windows' { $tasks=@(':desktop:personalDataWindows',':desktop:studyExperienceWindows',':desktop:busA2Windows',':desktop:uiSmoke') }
        'Android' { $tasks=@(':androidApp:assembleDebug',':androidApp:assembleDebugAndroidTest',':androidApp:lintDebug','--init-script','evidencias/b32/android-local.init.gradle') }
        'Package' { $tasks=@(':desktop:createDistributable',':androidApp:assembleDebug','--init-script','evidencias/b32/android-local.init.gradle') }
        'Emulator' {
            if($AndroidSerial -notmatch '^emulator-[0-9]+$') { throw 'Elige explícitamente un emulador aislado; nunca un móvil físico.' }
            $tasks=@('-PuxTestProfile',':androidApp:assembleDebug',':androidApp:assembleDebugAndroidTest','--init-script','evidencias/b32/android-local.init.gradle')
        }
    }
    & ./evidencias/b13/run-checks.ps1 -Tasks $tasks
    if($LASTEXITCODE) { throw "Gradle falló: $LASTEXITCODE" }
    if($Block -eq 'Package') {
        $metadata=Get-Content androidApp/build/outputs/apk/debug/output-metadata.json -Raw | ConvertFrom-Json
        if($metadata.applicationId -ne 'eu.euskera.prototype' -or $metadata.elements[0].versionName -ne '0.3.0' -or $metadata.elements[0].versionCode -ne 5) { throw 'El APK de entrega no es el personal 0.3.0 de producción' }
        $baseCommit=git rev-parse HEAD
        if($LASTEXITCODE) { throw 'No se pudo identificar la base de código' }
        $delivery=Join-Path $root 'entrega/Personal-0.3.0'
        $windowsRoot=[IO.Path]::GetFullPath((Join-Path $delivery 'Windows'))
        $image=[IO.Path]::GetFullPath((Join-Path $windowsRoot 'Euskera'))
        if(!$image.StartsWith($windowsRoot+[IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase) -or [IO.Path]::GetFileName($image) -ne 'Euskera') { throw 'Destino de programa fuera de la entrega prevista' }
        New-Item -ItemType Directory -Force $windowsRoot,(Join-Path $delivery 'Android') | Out-Null
        if(Test-Path -LiteralPath $image) {
            if((Get-Item -LiteralPath $image).Attributes -band [IO.FileAttributes]::ReparsePoint) { throw 'El destino no puede ser un enlace' }
            Remove-Item -LiteralPath $image -Recurse -Force
        }
        Copy-Item -LiteralPath desktop/build/compose/binaries/main/app/Euskera -Destination $windowsRoot -Recurse
        Copy-Item -LiteralPath androidApp/build/outputs/apk/debug/androidApp-debug.apk -Destination (Join-Path $delivery 'Android/Euskera-0.3.0-personal-debug.apk') -Force
        @('EUSKERA PERSONAL 0.3.0',
          'Windows: abre Windows/Euskera/Euskera.exe. Incluye runtime; no necesita Gradle, SDK ni cuenta.',
          'Android: Android/Euskera-0.3.0-personal-debug.apk. La aceptacion en Moto real sigue pendiente.',
          'Orden recomendado: Quien es quien en el taller; Nombre y residencia; Que autobus me conviene.',
          'Antes de actualizar, exporta una copia desde Ajustes y datos. Conserva el ZIP en un lugar privado; no esta cifrado.',
          'Tres unidades personales con fuentes y niveles propuestos; el curso completo, tutor/voz y sincronizacion por red siguen pendientes.',
          'Resultados, fuentes y hashes: prototipo_b07n/evidencias/d05/ y contenido_personal_d05/ en el proyecto.') |
            Set-Content -LiteralPath (Join-Path $delivery 'LEEME.txt') -Encoding utf8
        $files=@(Get-ChildItem -LiteralPath $delivery -File -Recurse | ForEach-Object {
            @{path=$_.FullName.Substring($root.Length+1).Replace('\','/');bytes=$_.Length;sha256=(Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash.ToLowerInvariant()}
        })
        @{version='0.3.0-personal';audience='personal-local';base_commit=$baseCommit;source_tree='working-tree-d05';created_at=[datetime]::UtcNow.ToString('o');windows_runtime_included=$true;android_application_id='eu.euskera.prototype';android_version_code=5;sqlite_schema=4;backup_zip_version=2;files=$files} |
            ConvertTo-Json -Depth 6 | Set-Content -Encoding utf8 evidencias/d05/PAQUETES.json
    }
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
