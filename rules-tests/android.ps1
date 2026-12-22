param([string]$Serial = "emulator-5554", [string]$SdkPath = "$env:LOCALAPPDATA/Android/Sdk")
$ErrorActionPreference = "Stop"
$adb = Join-Path $SdkPath "platform-tools/adb.exe"
if ($env:FIRESTORE_EMULATOR_HOST -notmatch '^127\.0\.0\.1:\d{1,5}) {
    throw "Use firebase emulators:exec with Auth and Firestore"
}
$package = "vn.scamshield.demo"
foreach ($artifact in @("debug", "androidTest/debug")) {
    $dir = Join-Path $PSScriptRoot "../app/build/outputs/apk/$artifact"
    $meta = Get-Content -Raw (Join-Path $dir "output-metadata.json") | ConvertFrom-Json
    if ($meta.applicationId -ne $package) { throw "Build debug with -PuseFirebaseEmulators=true first" }
    & $adb -s $serial install -r (Join-Path $dir $meta.elements[0].outputFile)
    if ($LASTEXITCODE -ne 0) { throw "APK install failed" }
    $package = "vn.scamshield.demo.test"
}
$result = & $adb -s $serial shell am instrument -w vn.scamshield.demo.test/androidx.test.runner.AndroidJUnitRunner
$result | Where-Object { $_ -notmatch "oobCode|apiKey|[Tt]oken|[Pp]assword" }
if ($LASTEXITCODE -ne 0 -or !($result -match 'OK \(\d+ tests\)') -or ($result -match "FAILURES|INSTRUMENTATION_FAILED")) { throw "Device tests failed" } -or $env:FIREBASE_AUTH_EMULATOR_HOST -notmatch '^127\.0\.0\.1:\d{1,5}) {
    throw "Use firebase emulators:exec with Auth and Firestore"
}
$serial = "emulator-5554"
$package = "vn.scamshield.demo"
foreach ($artifact in @("debug", "androidTest/debug")) {
    $dir = Join-Path $PSScriptRoot "../app/build/outputs/apk/$artifact"
    $meta = Get-Content -Raw (Join-Path $dir "output-metadata.json") | ConvertFrom-Json
    if ($meta.applicationId -ne $package) { throw "Build debug with -PuseFirebaseEmulators=true first" }
    & $adb -s $serial install -r (Join-Path $dir $meta.elements[0].outputFile)
    if ($LASTEXITCODE -ne 0) { throw "APK install failed" }
    $package = "vn.scamshield.demo.test"
}
$result = & $adb -s $serial shell am instrument -w vn.scamshield.demo.test/androidx.test.runner.AndroidJUnitRunner
$result | Where-Object { $_ -notmatch "oobCode|apiKey|[Tt]oken|[Pp]assword" }
if ($LASTEXITCODE -ne 0 -or !($result -match 'OK \(\d+ tests\)') -or ($result -match "FAILURES|INSTRUMENTATION_FAILED")) { throw "Device tests failed" }) {
    throw "Use firebase emulators:exec with Auth and Firestore"
}
$serial = "emulator-5554"
$package = "vn.scamshield.demo"
foreach ($artifact in @("debug", "androidTest/debug")) {
    $dir = Join-Path $PSScriptRoot "../app/build/outputs/apk/$artifact"
    $meta = Get-Content -Raw (Join-Path $dir "output-metadata.json") | ConvertFrom-Json
    if ($meta.applicationId -ne $package) { throw "Build debug with -PuseFirebaseEmulators=true first" }
    & $adb -s $serial install -r (Join-Path $dir $meta.elements[0].outputFile)
    if ($LASTEXITCODE -ne 0) { throw "APK install failed" }
    $package = "vn.scamshield.demo.test"
}
$result = & $adb -s $serial shell am instrument -w vn.scamshield.demo.test/androidx.test.runner.AndroidJUnitRunner
$result | Where-Object { $_ -notmatch "oobCode|apiKey|[Tt]oken|[Pp]assword" }
if ($LASTEXITCODE -ne 0 -or !($result -match 'OK \(\d+ tests\)') -or ($result -match "FAILURES|INSTRUMENTATION_FAILED")) { throw "Device tests failed" }
