param([string]$Sdk="$env:LOCALAPPDATA\Android\Sdk",[string]$Jdk='C:\Program Files\Android\Android Studio\jbr')
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$bt=Join-Path $Sdk 'build-tools\35.0.0'
$jar=Join-Path $Sdk 'platforms\android-35\android.jar'
$env:JAVA_HOME=$Jdk
New-Item -ItemType Directory -Force build,build\classes | Out-Null
if((Test-Path src\io\github\oviron\libbyedpi\ByeDpi.java) -and !(Test-Path build\native\lib\arm64-v8a\libbyedpi.so)){throw 'Run ./prepare-dpi.ps1 before building the DPI test APK'}
if((Test-Path src\ru\mtproxy\picker\DhtService.java) -and !(Test-Path build\native\lib\arm64-v8a\libyoxydht.so)){throw 'Build the real DHTNet native library before building this experimental APK'}
function Check { if($LASTEXITCODE -ne 0){throw "Build failed: $LASTEXITCODE"} }
$packageArgs=@('package','-f','-M','AndroidManifest.xml','-S','res','-I',$jar,'-F','build\base.apk')
if(Test-Path assets){$packageArgs += @('-A','assets')}
& "$bt\aapt.exe" $packageArgs; Check
$compileClasspath=$jar
if(Test-Path build\deps\jna.jar){$compileClasspath += ';build\deps\jna.jar'}
if((Test-Path src\ru\mtproxy\picker\TgWsNative.java) -and !(Test-Path build\deps\jna.jar)){throw 'Run ./prepare-tgws.ps1 before building the TG WS test APK'}
& "$Jdk\bin\javac.exe" -encoding UTF-8 --release 8 -classpath $compileClasspath -d build\classes ((Get-ChildItem src -Recurse -Filter *.java).FullName); Check
$classes=(Get-ChildItem build\classes -Recurse -Filter *.class).FullName
$dexInputs=@($classes)
if(Test-Path build\deps\jna.jar){$dexInputs += 'build\deps\jna.jar'}
& "$bt\d8.bat" --lib $jar --min-api 26 --output build $dexInputs; Check
Copy-Item build\base.apk build\unsigned.apk -Force
Push-Location build
& "$Jdk\bin\jar.exe" uf unsigned.apk classes.dex; Check
if(Test-Path native\lib){ & "$Jdk\bin\jar.exe" uf unsigned.apk -C native lib; Check }
if(Test-Path ..\third_party){ & "$Jdk\bin\jar.exe" uf unsigned.apk -C .. third_party; Check }
Pop-Location
& "$bt\zipalign.exe" -f -P 16 4 build\unsigned.apk build\aligned.apk; Check
if(!(Test-Path build\local.jks)){
 & "$Jdk\bin\keytool.exe" -genkeypair -keystore build\local.jks -storepass android -keypass android -alias local -keyalg RSA -keysize 2048 -validity 10000 -dname 'CN=MTProxy Local Build'; Check
}
& "$bt\apksigner.bat" sign --ks build\local.jks --ks-pass pass:android --key-pass pass:android --out build\MTProxy-Picker.apk build\aligned.apk; Check
& "$bt\apksigner.bat" verify --verbose build\MTProxy-Picker.apk; Check

