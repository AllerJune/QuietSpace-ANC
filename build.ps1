param($Jdk=$env:JAVA_HOME,$Tools="$env:ANDROID_HOME\build-tools\35.0.0",$Platform="$env:ANDROID_HOME\platforms\android-35\android.jar")
$ErrorActionPreference='Stop'
$env:JAVA_HOME=$Jdk
$env:Path="$Jdk\bin;$Tools;$env:Path"
function Check-BuildStep {if($LASTEXITCODE -ne 0){throw "Build failed ($LASTEXITCODE)"}}
Push-Location $PSScriptRoot
New-Item -Force -ItemType Directory build,build/classes210 | Out-Null
javac -encoding UTF-8 --release 8 -classpath $Platform -d build/classes210 Main.java Auto.java Predictor.java ClockFit.java Metro.java Loop.java Bench.java Session.java Headset.java Tracker.java
Check-BuildStep
jar cf build/classes.jar -C build/classes210 .
Check-BuildStep
d8.bat --lib $Platform --min-api 26 --output build build/classes.jar
Check-BuildStep
aapt2.exe compile --dir res -o build/res.zip
Check-BuildStep
aapt2.exe link -I $Platform --manifest AndroidManifest.xml -o build/raw.apk build/res.zip
Check-BuildStep
Push-Location build
aapt.exe add raw.apk classes.dex
Check-BuildStep
zipalign.exe -f 4 raw.apk aligned.apk
Check-BuildStep
if(!(Test-Path debug.jks)){
 keytool -genkeypair -keystore debug.jks -storepass android -keypass android -alias debug -keyalg RSA -keysize 2048 -validity 3650 -dname "CN=QuietSpace Debug"
 Check-BuildStep
}
apksigner.bat sign --ks debug.jks --ks-pass pass:android --out QuietSpace.apk aligned.apk
Check-BuildStep
apksigner.bat verify --verbose QuietSpace.apk
Check-BuildStep
Pop-Location

Pop-Location








