param([string]$NativeArchive='')
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
$deps=Join-Path $PSScriptRoot 'build/deps'
New-Item -ItemType Directory -Force $deps | Out-Null
if(!$NativeArchive){
 $NativeArchive=Join-Path $deps 'DHTNet-arm64-native.zip'
 if(!(Test-Path $NativeArchive)){Invoke-WebRequest 'https://github.com/riehnh/mtpoxy-panel/releases/download/v1.20/DHTNet-arm64-native.zip' -OutFile $NativeArchive}
}
if((Get-FileHash -LiteralPath $NativeArchive -Algorithm SHA256).Hash.ToLowerInvariant() -ne 'b3a15b2907ec12ac17a5eae63f3ad4371b64ef3f8da1ac6a12c506bc2a2c5479'){throw 'DHTNet archive checksum mismatch'}
$zip=[IO.Compression.ZipFile]::OpenRead((Resolve-Path $NativeArchive).Path)
try{
 foreach($name in @('libyoxydht.so','libc++_shared.so')){
  $entry=$zip.GetEntry('lib/arm64-v8a/'+$name)
  if(!$entry){throw "Missing $name"}
  $folder=Join-Path $PSScriptRoot 'build/native/lib/arm64-v8a'
  New-Item -ItemType Directory -Force $folder | Out-Null
  $inputStream=$entry.Open();$outputStream=[IO.File]::Create((Join-Path $folder $name))
  try{$inputStream.CopyTo($outputStream)}finally{$inputStream.Dispose();$outputStream.Dispose()}
 }
}finally{$zip.Dispose()}
Write-Output 'Verified DHTNet ARM64 libraries installed for local Android build'
