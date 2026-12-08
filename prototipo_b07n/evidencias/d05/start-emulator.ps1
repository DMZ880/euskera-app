param([string]$Sdk='C:/Users/USUARIO/AppData/Local/Android/Sdk',[int]$Port=5560)
$ErrorActionPreference='Stop'
if($Port -lt 5554 -or $Port -gt 5682 -or $Port % 2) { throw 'Elige un puerto par de emulador entre 5554 y 5682.' }
$root=Split-Path (Split-Path $PSScriptRoot -Parent) -Parent
$image=Join-Path $Sdk 'system-images/android-36/google_apis_playstore/x86_64'
if(!(Test-Path -LiteralPath (Join-Path $image 'system.img'))) { throw 'Falta la imagen API36 ya instalada; este script no descarga componentes.' }
$avdHome=[IO.Path]::GetFullPath((Join-Path $root '.tools/d05-avds'))
$name='EuskeraD05Api36'
$avd=Join-Path $avdHome "$name.avd"
$env:ANDROID_AVD_HOME=$avdHome
$env:ANDROID_HOME=$Sdk
$env:ANDROID_SDK_ROOT=$Sdk
New-Item -ItemType Directory -Force $avd | Out-Null
$config=@{
    'AvdId'=$name;'avd.ini.displayname'='Euskera D05 API36';'avd.ini.encoding'='UTF-8';'PlayStore.enabled'='true'
    'abi.type'='x86_64';'hw.cpu.arch'='x86_64';'hw.cpu.ncore'='2';'hw.ramSize'='4096';'vm.heapSize'='256'
    'hw.device.manufacturer'='Generic';'hw.device.name'='medium_phone';'hw.keyboard'='yes';'hw.mainKeys'='no'
    'hw.lcd.width'='1080';'hw.lcd.height'='2400';'hw.lcd.density'='420';'hw.initialOrientation'='portrait'
    'hw.gpu.enabled'='yes';'hw.gpu.mode'='swiftshader_indirect';'hw.audioInput'='no';'hw.camera.back'='none';'hw.camera.front'='none'
    'hw.sdCard'='no';'disk.dataPartition.size'='6G';'image.sysdir.1'=($image+[IO.Path]::DirectorySeparatorChar)
    'tag.id'='google_apis_playstore';'tag.display'='Google Play';'target'='android-36';'showDeviceFrame'='no'
    'fastboot.forceColdBoot'='yes';'fastboot.forceFastBoot'='no';'runtime.network.latency'='none';'runtime.network.speed'='full'
}
$config.GetEnumerator() | Sort-Object Name | ForEach-Object { '{0}={1}' -f $_.Key,$_.Value } | Set-Content -LiteralPath (Join-Path $avd 'config.ini') -Encoding utf8
@('avd.ini.encoding=UTF-8',"path=$avd",'target=android-36') | Set-Content -LiteralPath (Join-Path $avdHome "$name.ini") -Encoding utf8
& (Join-Path $Sdk 'emulator/emulator.exe') -avd $name -no-snapshot -no-window -no-audio -no-boot-anim -memory 4096 -port $Port
exit $LASTEXITCODE
