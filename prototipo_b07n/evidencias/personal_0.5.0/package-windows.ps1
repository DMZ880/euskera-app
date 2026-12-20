# Builds the Windows 0.5.0 delivery into entrega/Personal-0.5.0 and the public release zip entrega/Euskera-0.5.0-windows-x64.zip.
# Never touches older deliveries or any user profile. Inventory goes to this folder as NEW files.
param([switch]$SkipBuild)
$ErrorActionPreference = 'Stop'
$version = '0.5.0'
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
    # Older deliveries are protected: refuse any destination that is not exactly Personal-0.5.0\Windows\Euskera.
    if ([IO.Path]::GetFileName($delivery) -ne "Personal-$version" -or $image -match 'Personal-0\.[34]\.0') { throw 'Destino de programa fuera de la entrega prevista' }
    New-Item -ItemType Directory -Force $windowsRoot | Out-Null
    if (Test-Path -LiteralPath $image) {
        if ((Get-Item -LiteralPath $image).Attributes -band [IO.FileAttributes]::ReparsePoint) { throw 'El destino no puede ser un enlace' }
        Remove-Item -LiteralPath $image -Recurse -Force
    }
    Copy-Item -LiteralPath $built -Destination $windowsRoot -Recurse
    @("EUSKERA $version (Windows 10/11, 64 bits)",
      '',
      'Abre Windows\Euskera\Euskera.exe. No hay que instalar nada: lleva su propio Java dentro.',
      'Windows puede avisar de que la aplicación no está firmada (SmartScreen): «Más información» > «Ejecutar de todas formas».',
      'Tus datos se guardan solo en este PC (%LOCALAPPDATA%\EuskeraB07N). No hay cuenta ni nube ni se envía nada.',
      'El tutor de texto y la voz de lectura son opcionales y NO van incluidos; sin ellos el estudio funciona igual.',
      'Si encuentras un fallo: botón de la bandera en cada paso > «Guardar y copiar», y pégalo en https://github.com/DMZ880/euskera-app/issues') |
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
    Set-Content -LiteralPath (Join-Path $PSScriptRoot 'SHA256SUMS_Personal-0.5.0.txt') -Value $sums -Encoding utf8
    [ordered]@{
        version = $version; audience = 'public-release'; platform = 'windows-x64'
        base_commit = $baseCommit; sources_modified_since_commit = $dirty; created_at = [datetime]::UtcNow.ToString('o')
        windows_runtime_included = $true; runtime_java_version = $javaVersion; runtime_modules = $modules
        sqlite_schema = 4; backup_zip_version = 2
        requires_ia_folder = 'C:/Users/USUARIO/Documents/Euskera/_ia (or EUSKERA_IA_HOME) for tutor and voice only'
        exe_sha256 = $exe.sha256; tree_sha256 = $treeHash; tree_sha256_definition = 'SHA256 of SHA256SUMS_Personal-0.5.0.txt content (UTF-8, LF, no trailing newline)'
        file_count = $files.Count; files = $files
    } | ConvertTo-Json -Depth 6 | Set-Content -Encoding utf8 (Join-Path $PSScriptRoot 'PAQUETE_WINDOWS_0.5.0.json')
    "Entrega: $delivery"
    "Euskera.exe SHA256: $($exe.sha256)"
    "Árbol SHA256 ($($files.Count) archivos): $treeHash"
    "Runtime $javaVersion, módulos: $($modules -join ' ')"
    # Public release zip: top folder Euskera-<version> with LEEME.txt and the Windows image.
    $zip = Join-Path $entrega "Euskera-$version-windows-x64.zip"
    $stage = Join-Path $entrega "zip-stage"
    if (Test-Path -LiteralPath $stage) { Remove-Item -LiteralPath $stage -Recurse -Force }
    $top = Join-Path $stage "Euskera-$version"
    New-Item -ItemType Directory -Force $top | Out-Null
    Copy-Item -LiteralPath (Join-Path $delivery 'LEEME.txt') -Destination $top
    Copy-Item -LiteralPath $windowsRoot -Destination $top -Recurse
    if (Test-Path -LiteralPath $zip) { Remove-Item -LiteralPath $zip -Force }
    # ZipArchive with '/' separators (Compress-Archive on PowerShell 5.1 writes '\', which other unzip tools mishandle).
    Add-Type -AssemblyName System.IO.Compression, System.IO.Compression.FileSystem
    $archive = [IO.Compression.ZipFile]::Open($zip, [IO.Compression.ZipArchiveMode]::Create)
    try {
        Get-ChildItem -LiteralPath $top -File -Recurse | ForEach-Object {
            $entry = ("Euskera-$version/" + $_.FullName.Substring($top.Length + 1)).Replace('\', '/')
            [void][IO.Compression.ZipFileExtensions]::CreateEntryFromFile($archive, $_.FullName, $entry, [IO.Compression.CompressionLevel]::Optimal)
        }
    } finally { $archive.Dispose() }
    Remove-Item -LiteralPath $stage -Recurse -Force
    $zipHash = (Get-FileHash -LiteralPath $zip -Algorithm SHA256).Hash.ToLowerInvariant()
    Set-Content -LiteralPath "$zip.sha256" -Value "$zipHash  $([IO.Path]::GetFileName($zip))" -Encoding ascii
    "Zip: $zip ($([math]::Round((Get-Item $zip).Length/1MB,1)) MB)"
    "Zip SHA256: $zipHash"
} finally { Pop-Location }
