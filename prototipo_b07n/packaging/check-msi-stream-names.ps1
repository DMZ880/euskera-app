param([Parameter(Mandatory=$true)][string]$Msi)
$ErrorActionPreference='Stop'
$installer=New-Object -ComObject WindowsInstaller.Installer
$db=$installer.GetType().InvokeMember('OpenDatabase','InvokeMethod',$null,$installer,@((Resolve-Path -LiteralPath $Msi).Path,0))
$view=$db.GetType().InvokeMember('OpenView','InvokeMethod',$null,$db,@('SELECT `Name` FROM `_Streams`'))
$view.GetType().InvokeMember('Execute','InvokeMethod',$null,$view,$null)
$names=@()
while ($row=$view.GetType().InvokeMember('Fetch','InvokeMethod',$null,$view,$null)) { $names+=$row.GetType().InvokeMember('StringData','GetProperty',$null,$row,1) }
$expected=Get-Content -Raw -LiteralPath (Join-Path $PSScriptRoot 'approved-msi-stream-names.json') | ConvertFrom-Json
if (@(Compare-Object @($expected | Sort-Object) @($names | Sort-Object)).Count) { throw 'MSI contains unapproved or missing raw stream' }
Write-Output "PASS all $($names.Count) raw MSI streams are admitted"
