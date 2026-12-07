param([Parameter(Mandatory=$true)][string]$Msi)
$ErrorActionPreference='Stop'
$root=Split-Path $PSScriptRoot -Parent
$full=(Resolve-Path -LiteralPath $Msi).Path
& (Join-Path $PSScriptRoot 'check-msi-stream-names.ps1') -Msi $full
$destination=Join-Path $root ('build/b28-verify-'+[guid]::NewGuid().ToString())
$p=Start-Process msiexec.exe -ArgumentList @('/a',('"'+$full+'"'),'/qn',('TARGETDIR="'+$destination+'"'),'/L*v',('"'+$destination+'.log"')) -Wait -PassThru -WindowStyle Hidden
if ($p.ExitCode -ne 0) { throw "MSI extraction failed: $($p.ExitCode)" }
$launchers=@(Get-ChildItem -LiteralPath $destination -Recurse -Filter EuskeraB28Trial.exe)
if ($launchers.Count -ne 1) { throw 'MSI must contain exactly one approved launcher' }
$payload=$launchers[0].Directory.FullName
$streams=$destination+'-streams'
$wxs=$destination+'.wxs'
& (Join-Path $root 'build/wix311/dark.exe') $full -x $streams -o $wxs | Out-Null
if ($LASTEXITCODE) { throw 'MSI stream decompilation failed' }
python (Join-Path $PSScriptRoot 'verify_msi.py') $wxs $streams
if ($LASTEXITCODE) { throw 'Unapproved installer table/action/stream' }
python (Join-Path $PSScriptRoot 'verify_public.py') --windows $payload
if ($LASTEXITCODE) { throw 'Real MSI payload is not approved' }
Write-Output "Verified actual MSI extraction in $destination"
