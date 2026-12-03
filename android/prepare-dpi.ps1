param([string]$Archive='')
$ErrorActionPreference='Stop'
$nativeRoot=Join-Path $PSScriptRoot 'build/native'
New-Item -ItemType Directory -Force $nativeRoot | Out-Null
if(!$Archive){
 $Archive=Join-Path $nativeRoot 'libbyedpi-android-v0.1.1.aar'
 if(!(Test-Path -LiteralPath $Archive)){
  Invoke-WebRequest -Uri 'https://github.com/oviron/libbyedpi-android/releases/download/v0.1.1/libbyedpi-android-v0.1.1.aar' -OutFile $Archive
 }
}
$Archive=(Resolve-Path -LiteralPath $Archive).Path
if((Get-FileHash -LiteralPath $Archive -Algorithm SHA256).Hash.ToLowerInvariant() -ne '904b1bdb05ad555f3901264c4555c9a024997e2112cfd66eb95ae0a2a2ad4ee7'){throw 'ByeDPI AAR SHA256 mismatch'}
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip=[IO.Compression.ZipFile]::OpenRead($Archive)
try{
 foreach($abi in @('arm64-v8a','armeabi-v7a','x86_64')){
  $entry=$zip.GetEntry("jni/$abi/libbyedpi.so")
  if(!$entry){throw "Missing native ABI: $abi"}
  $dir=Join-Path $nativeRoot "lib/$abi"
  New-Item -ItemType Directory -Force $dir | Out-Null
  $inputStream=$entry.Open();$outputStream=[IO.File]::Create((Join-Path $dir 'libbyedpi.so'))
  try{$inputStream.CopyTo($outputStream)}finally{$inputStream.Dispose();$outputStream.Dispose()}
 }
}finally{$zip.Dispose()}
Write-Output 'ByeDPI bridge 0.1.1 verified and prepared for arm64-v8a, armeabi-v7a and x86_64'
