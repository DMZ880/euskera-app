# Builds the personal Windows 0.4.0 delivery (tutor and local voice) into entrega/Personal-0.4.0.
# Never touches entrega/Personal-0.3.0 or any user profile. Inventory goes to this folder as NEW files.
param([switch]$SkipBuild)
$ErrorActionPreference = 'Stop'
$version = '0.4.0'
$root = Split-Path (Split-Path $PSScriptRoot -Parent) -Parent
Push-Location $root
try {
    $gradle = Get-Content -LiteralPath desktop/build.gradle.kts -Raw
    if ($gradle -notmatch "packageVersion = if \(publicTrial\) `"0\.28\.1`" else `"$([regex]::Escape($version))`"") { throw "desktop/build.gradle.kts no declara packageVersion $version" }
    if (!$SkipBuild) {
        & ./evidencias/b13/run-checks.ps1 -Tasks @(':desktop:createDistributable', '--rerun-tasks')
        if ($LASTEXITCODE) { throw "Gradle falló: $LASTEXITCODE" }
    }
    $built = [IO.Path]::GetFullPath((Join-Path $root 'desktop/build/compose/binaries/main/app/Euskera'))
    $cfg = Get-Content -LiteralPath (Join-Path $built 'app/Euskera.cfg') -Raw
    if ($cfg -notmatch "-Djpackage\.app-version=$([regex]::Escape($version))\r?\n") { throw "La imagen construida no es $version" }
    $release = Get-Content -LiteralPath (Join-Path $built 'runtime/release') -Raw
    $modules = if ($release -match 'MODULES="([^"]+)"') { $Matches[1] -split ' ' } else { throw 'runtime/release sin MODULES' }
    foreach ($m in @('java.base', 'java.desktop', 'java.sql', 'java.net.http')) { if ($modules -notcontains $m) { throw "Falta el módulo $m en el runtime empaquetado" } }
    $javaVersion = if ($release -match 'JAVA_VERSION="([^"]+)"') { $Matches[1] } else { 'desconocida' }

    $entrega = [IO.Path]::GetFullPath((Join-Path $root 'entrega'))
    $delivery = Join-Path $entrega "Personal-$version"
    $windowsRoot = Join-Path $delivery 'Windows'
    $image = Join-Path $windowsRoot 'Euskera'
    # The 0.3.0 delivery is protected: refuse any destination that is not exactly Personal-0.4.0\Windows\Euskera.
    if ([IO.Path]::GetFileName($delivery) -ne "Personal-$version" -or $image -match 'Personal-0\.3\.0') { throw 'Destino de programa fuera de la entrega prevista' }
    New-Item -ItemType Directory -Force $windowsRoot | Out-Null
    if (Test-Path -LiteralPath $image) {
        if ((Get-Item -LiteralPath $image).Attributes -band [IO.FileAttributes]::ReparsePoint) { throw 'El destino no puede ser un enlace' }
        Remove-Item -LiteralPath $image -Recurse -Force
    }
    Copy-Item -LiteralPath $built -Destination $windowsRoot -Recurse
    @("EUSKERA PERSONAL $version (solo Windows)",
      'Abre Windows/Euskera/Euskera.exe. Incluye runtime (con java.net.http); no necesita Gradle, SDK ni cuenta.',
      'Novedades de 0.4.0: tutor de texto local (Latxa con llama.cpp) y voz de lectura en euskera (piper, voz Antton), ambos en este PC, sin nube.',
      'El tutor y la voz requieren la carpeta C:\Users\USUARIO\Documents\Euskera\_ia (llama.cpp, modelos, piper, voces) o la ruta indicada en EUSKERA_IA_HOME. Sin ella, el estudio funciona igual.',
      'Perfil: el mismo de 0.3.0 (%LOCALAPPDATA%\EuskeraB07N); no hay migración de base de datos. Antes de actualizar, exporta una copia desde Ajustes y datos.',
      'La entrega 0.3.0 se conserva en entrega/Personal-0.3.0. Android queda fuera de alcance desde el 10/12/2026.',
      'Inventario y SHA256: prototipo_b07n/evidencias/personal_0.4.0/ en el proyecto.') |
        Set-Content -LiteralPath (Join-Path $delivery 'LEEME.txt') -Encoding utf8

    $baseCommit = git rev-parse HEAD
    if ($LASTEXITCODE) { throw 'No se pudo identificar la base de código' }
    $dirty = [bool](git status --porcelain -- desktop shared)
    $files = @(Get-ChildItem -LiteralPath $delivery -File -Recurse | Sort-Object FullName | ForEach-Object {
        [ordered]@{ path = $_.FullName.Substring($root.Length + 1).Replace('\', '/'); bytes = $_.Length; sha256 = (Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash.ToLowerInvariant() }
    })
    $sums = ($files | ForEach-Object { "$($_.sha256)  $($_.path)" }) -join "`n"
    $treeHash = [BitConverter]::ToString([Security.Cryptography.SHA256]::Create().ComputeHash([Text.Encoding]::UTF8.GetBytes($sums))).Replace('-', '').ToLowerInvariant()
    $exe = $files | Where-Object { $_.path -like '*/Windows/Euskera/Euskera.exe' }
    Set-Content -LiteralPath (Join-Path $PSScriptRoot 'SHA256SUMS_Personal-0.4.0.txt') -Value $sums -Encoding utf8
    [ordered]@{
        version = "$version-personal"; audience = 'personal-local'; platform = 'windows-x64'
        base_commit = $baseCommit; sources_modified_since_commit = $dirty; created_at = [datetime]::UtcNow.ToString('o')
        windows_runtime_included = $true; runtime_java_version = $javaVersion; runtime_modules = $modules
        sqlite_schema = 4; backup_zip_version = 2
        requires_ia_folder = 'C:/Users/USUARIO/Documents/Euskera/_ia (or EUSKERA_IA_HOME) for tutor and voice only'
        exe_sha256 = $exe.sha256; tree_sha256 = $treeHash; tree_sha256_definition = 'SHA256 of SHA256SUMS_Personal-0.4.0.txt content (UTF-8, LF, no trailing newline)'
        file_count = $files.Count; files = $files
    } | ConvertTo-Json -Depth 6 | Set-Content -Encoding utf8 (Join-Path $PSScriptRoot 'PAQUETE_WINDOWS_0.4.0.json')
    "Entrega: $delivery"
    "Euskera.exe SHA256: $($exe.sha256)"
    "Árbol SHA256 ($($files.Count) archivos): $treeHash"
    "Runtime $javaVersion, módulos: $($modules -join ' ')"
} finally { Pop-Location }
