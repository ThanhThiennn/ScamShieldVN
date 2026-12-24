"""Verify four local artifacts without printing APK resources or signing information."""
import hashlib
import os
from pathlib import Path
import re
import subprocess
import sys
from zipfile import ZipFile

SDK = Path(os.environ.get("ANDROID_HOME") or Path(os.environ["LOCALAPPDATA"]) / "Android/Sdk")
TOOLS = SDK / "build-tools/37.0.0"
PACKAGE = "vn.scamshield"


def require(ok, message):
    if not ok:
        raise SystemExit(message)


def verify(apk, mode):
    release = mode.endswith("unsigned")
    expected = PACKAGE if mode.startswith("cloud") else PACKAGE + "." + mode.split("-")[0]
    badging = subprocess.check_output([TOOLS / "aapt.exe", "dump", "badging", apk],
                                      encoding="utf-8", errors="replace")
    require(badging.startswith(f"package: name='{expected}' versionCode='7' versionName='0.8'"), "wrong package/version")
    for marker in ("sdkVersion:'26'", "targetSdkVersion:'37'", "application-icon-",
                   "launchable-activity: name='vn.scamshield.MainActivity'", "android.permission.CAMERA",
                   "android.permission.POST_NOTIFICATIONS"):
        require(marker in badging, "Missing " + marker)
    require(("application-debuggable" in badging) == (not release), "debuggable")
    require("android.permission.ACCESS_ADSERVICES_" not in badging and
            "com.google.android.gms.permission.AD_ID" not in badging, "unneeded ad permissions")
    require(all(key not in badging for key in ["READ_SMS", "READ_MEDIA_IMAGES", "READ_EXTERNAL_STORAGE"]), "permissions")
    # A non-zero return alone could mean a broken tool, not an unsigned archive.
    signature = subprocess.run(["java", "-jar", TOOLS / "lib/apksigner.jar", "verify", apk], capture_output=True)
    if release:
        require(signature.returncode != 0 and b"DOES NOT VERIFY" in signature.stderr + signature.stdout, "check unsigned APK")
    else:
        require(signature.returncode == 0, "invalid debug signature")
    with ZipFile(apk) as z:
        require(z.testzip() is None, "archive CRC")
        require(not any(n.lower().endswith((".jks", ".keystore", ".p12", ".pem", "google-services.json"))
                        for n in z.namelist()), "private input")
        resources = z.read("resources.arsc")
        require((b"scamshieldvn-mmb" in resources) == mode.startswith("cloud"), "Firebase project")
        require(("res/xml/local_firebase_network.xml" in z.namelist()) == mode.startswith("demo"), "network policy")
        debug_provider = integrity = host = facebook = False
        for item in z.namelist():
            if not re.fullmatch(r"classes\d*\.dex", item):
                continue
            data = z.read(item)
            facebook |= b"com/facebook/login/LoginManager;" in data
            debug_provider |= b"DebugAppCheckProviderFactory" in data
            integrity |= b"PlayIntegrityAppCheckProviderFactory" in data
            host |= b"10.0.2.2" in data
            for marker in (b"CloudPairTest", b"CloudGeminiProbeTest", b"ssqa-", b"firebase-adminsdk-",
                           b"BEGIN PRIVATE KEY-----\n", b"BEGIN RSA PRIVATE KEY-----\n"):
                require(marker not in data, "review sensitive strings")
        require(host == mode.startswith("demo"), "unexpected emulator host")
        require(facebook == mode.startswith("cloud"), "Facebook SDK isolation")
        require(debug_provider == (not release), "wrong App Check debug provider")
        if release:
            require(integrity, "release provider")
    return hashlib.sha256(apk.read_bytes()).hexdigest().upper()


def main():
    root = Path(sys.argv[1])
    lines = []
    for mode in ("guest-debug", "demo-debug", "cloud-debug", "cloud-release-unsigned"):
        apk = root / f"ScamShieldVN-{mode}.apk"
        digest = verify(apk, mode)
        lines.append(f"{digest}  {apk.name}\n")
        print(lines[-1], end="")
    (root / "SHA256SUMS.txt").write_text("".join(lines), encoding="ascii")


if __name__ == "__main__":
    main()
