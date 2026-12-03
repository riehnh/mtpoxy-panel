param([string]$ProxyApk='', [string]$JnaAar='')
$ErrorActionPreference='Stop'
$nativeRoot=Join-Path $PSScriptRoot 'build/native'
$deps=Join-Path $PSScriptRoot 'build/deps'
New-Item -ItemType Directory -Force $nativeRoot,$deps | Out-Null
if(!$ProxyApk){$ProxyApk=Join-Path $deps 'tgws-2.0.10.apk';if(!(Test-Path $ProxyApk)){Invoke-WebRequest 'https://github.com/EwenLoy/ByeByeDPI-x-tg/releases/download/v2.0.10/app-universal-release.apk' -OutFile $ProxyApk}}
if(!$JnaAar){$JnaAar=Join-Path $deps 'jna-5.14.0.aar';if(!(Test-Path $JnaAar)){Invoke-WebRequest 'https://repo.maven.apache.org/maven2/net/java/dev/jna/jna/5.14.0/jna-5.14.0.aar' -OutFile $JnaAar}}
$ProxyApk=(Resolve-Path $ProxyApk).Path;$JnaAar=(Resolve-Path $JnaAar).Path
if((Get-FileHash $ProxyApk).Hash.ToLowerInvariant() -ne 'bbdf55cb136ed8e35c9127974f7193bf206a09bb3fe4c3ab8b52d6a0a46cc19f'){throw 'TG WS APK checksum mismatch'}
if((Get-FileHash $JnaAar).Hash.ToLowerInvariant() -ne '81a8b9afc65f9d6b205338c25908af8de0ff8411a00985104c9d83fffdfab380'){throw 'JNA AAR checksum mismatch'}
Add-Type -AssemblyName System.IO.Compression.FileSystem
function Extract-Entry($zip,$name,$target){$entry=$zip.GetEntry($name);if(!$entry){throw "Missing $name"};$parent=Split-Path $target;New-Item -ItemType Directory -Force $parent | Out-Null;$inputStream=$entry.Open();$outputStream=[IO.File]::Create($target);try{$inputStream.CopyTo($outputStream)}finally{$inputStream.Dispose();$outputStream.Dispose()}}
$zip=[IO.Compression.ZipFile]::OpenRead($ProxyApk)
try{foreach($abi in @('arm64-v8a','armeabi-v7a')){Extract-Entry $zip "lib/$abi/libtgwsproxy.so" (Join-Path $nativeRoot "lib/$abi/libtgwsproxy.so")}}finally{$zip.Dispose()}
$zip=[IO.Compression.ZipFile]::OpenRead($JnaAar)
try{Extract-Entry $zip 'classes.jar' (Join-Path $deps 'jna.jar');foreach($abi in @('arm64-v8a','armeabi-v7a','x86_64')){Extract-Entry $zip "jni/$abi/libjnidispatch.so" (Join-Path $nativeRoot "lib/$abi/libjnidispatch.so")}}finally{$zip.Dispose()}
Write-Output 'TG WS 2.0.10 and JNA 5.14.0 prepared; native TG WS supports ARM64 and ARMv7'
