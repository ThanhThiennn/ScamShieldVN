param(
    [ValidatePattern('^emulator-\d+$')][string]$Serial = "emulator-5554",
    [string]$SdkPath = "$env:LOCALAPPDATA/Android/Sdk",
    [string]$ArtifactDirectory,
    [switch]$LocalFunctions,
    [switch]$PublishedPlan
)
$ErrorActionPreference = "Stop"
if ($env:FIRESTORE_EMULATOR_HOST -ne '127.0.0.1:8080' -or
    $env:FIREBASE_AUTH_EMULATOR_HOST -ne '127.0.0.1:9099') {
    throw "Run firebase emulators:exec for demo-scamshield-vn with the default repository ports"
}
$adb = Join-Path $SdkPath "platform-tools/adb.exe"
$aapt = Join-Path $SdkPath "build-tools/37.0.0/aapt.exe"
if ((& $adb -s $Serial shell getprop ro.kernel.qemu) -ne '1') { throw "Android emulator required" }

if ($ArtifactDirectory) {
    $app = Join-Path $ArtifactDirectory "ScamShieldVN-demo-debug.apk"
    $tests = Join-Path $ArtifactDirectory "tests/demo-androidTest.apk"
} else {
    $app = Join-Path $PSScriptRoot "../app/build/outputs/apk/debug/app-debug.apk"
    $tests = Join-Path $PSScriptRoot "../app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"
}
$package = 'vn.scamshield.demo'
function Confirm-DemoApk([string]$Path, [string]$Expected) {
    $info = & $aapt dump badging $Path
    if ($LASTEXITCODE -or !$info[0].StartsWith("package: name='$Expected' ")) {
        throw "Expected $Expected, rebuild using -PfirebaseMode=demo"
    }
}
Confirm-DemoApk $app $package
Confirm-DemoApk $tests "$package.test"
foreach ($file in @($app, $tests)) {
    & $adb -s $Serial install -r $file
    if ($LASTEXITCODE) { throw "APK install failed" }
}

function Invoke-DemoSuite([string[]]$Filter, [int]$Minimum) {
    $cacheArgs = if ($PublishedPlan) { @('-e','publishedPlan','synthetic') } else { @() }
    if ($LocalFunctions) { $cacheArgs = @($cacheArgs) + @('-e','localFunctions','synthetic') }
    $result = & $adb -s $Serial shell am instrument -w @cacheArgs @Filter "$package.test/androidx.test.runner.AndroidJUnitRunner"
    $code = $LASTEXITCODE
    $result | Where-Object { $_ -match '^(Time: [0-9.,]+|OK \(\d+ tests?\)|FAILURES!!!|Tests run: [\d, :a-zA-Z]+)$' }
    if ($code -or ($result -match 'FAILURES|INSTRUMENTATION_FAILED') -or
        (($result -join " ") -notmatch 'OK \((\d+) tests?\)') -or [int]$Matches[1] -lt $Minimum) {
        throw "Demo instrumentation failed. Check filtered TestRunner diagnostics locally."
    }
}
$permission = 'android.permission.POST_NOTIFICATIONS'
if ([int](& $adb -s $Serial shell getprop ro.build.version.sdk) -ge 33) {
    $prior = (& $adb -s $Serial shell dumpsys package $package) -match 'android.permission.POST_NOTIFICATIONS: granted=true'
    try {
        & $adb -s $Serial shell pm revoke $package $permission
        if ($LASTEXITCODE) { throw "Cannot revoke notification permission" }
        Invoke-DemoSuite -Filter @('-e','class','vn.scamshield.LocalFirebaseTest#localNotificationHonorsSessionAndPermission') -Minimum 1
        & $adb -s $Serial shell pm grant $package $permission
        if ($LASTEXITCODE) { throw "Cannot grant notification permission" }
        # On API 33+ with both fixtures selected the whole 0.8 suite must be present.
        $expected = if ($PublishedPlan -and $LocalFunctions) { 31 } else { 25 }
        Invoke-DemoSuite -Filter @() -Minimum $expected
    } finally {
        $action = if ($prior) { 'grant' } else { 'revoke' }
        & $adb -s $Serial shell pm $action $package $permission
        if ($LASTEXITCODE) { throw "Cannot restore notification permission" }
    }
} else {
    Invoke-DemoSuite -Filter @() -Minimum 25
}
