import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose)
    id("com.google.devtools.ksp") version "2.3.4"
    id("com.google.gms.google-services") version "4.4.4" apply false
}

// Cloud access is explicit, even on machines with a downloaded configuration.
val legacyEmulator = providers.gradleProperty("useFirebaseEmulators").orNull == "true"
val mode = providers.gradleProperty("firebaseMode").orNull ?: if (legacyEmulator) "demo" else "guest"
require(mode in setOf("guest", "demo", "cloud") && (!legacyEmulator || mode == "demo"))
val localFirebase = mode == "demo"
val demoHost = providers.gradleProperty("demoHost").getOrElse("10.0.2.2")
require(demoHost == "10.0.2.2" || (localFirebase && demoHost == "127.0.0.1")) {
    "Demo host must be the Android emulator gateway or ADB loopback"
}
val demoAuthPort = providers.gradleProperty("demoAuthPort").map(String::toInt).getOrElse(9099)
val demoFirestorePort = providers.gradleProperty("demoFirestorePort").map(String::toInt).getOrElse(8080)
require(demoAuthPort in 1..65535 && demoFirestorePort in 1..65535 && demoAuthPort != demoFirestorePort)
require(localFirebase || (demoAuthPort == 9099 && demoFirestorePort == 8080)) {
    "Custom emulator ports require firebaseMode=demo"
}
val cloud = mode == "cloud"
val localSettings = Properties().apply {
    rootProject.file("local.properties").takeIf { it.isFile }?.inputStream()?.use { load(it) }
}
val metaId = localSettings.getProperty("facebookAppId").orEmpty().trim()
val metaClient = localSettings.getProperty("facebookClientToken").orEmpty().trim()
val facebookReady = cloud && metaId.matches(Regex("[0-9]{5,24}")) &&
    metaClient.matches(Regex("[a-zA-Z0-9_-]{16,128}"))
var googleReady = false
var googleClient = ""
// Opt in only after the Console wizard and App Check registration for this installation.
val geminiReady = providers.gradleProperty("geminiReady").orNull == "true"
require(!geminiReady || cloud) { "Gemini requires firebaseMode=cloud" }
// The default database has the reviewed Rules. Keep an explicit Auth-only fallback.
val firestoreReady = providers.gradleProperty("firestoreReady").orNull ?: "true"
require(firestoreReady in setOf("true", "false"))
val onlineFeatures = localFirebase || (cloud && firestoreReady == "true")
// Spark distribution uses in-app and foreground alerts only.
require(providers.gradleProperty("enableFamilyPush").orNull != "true") { "Family push is unavailable on Spark" }
val push = false
if (cloud) {
    val config = file("google-services.json")
    require(config.isFile && fileTree("src").matching { include("**/google-services.json") }.isEmpty) {
        "Cloud requires only app/google-services.json"
    }
    val json = groovy.json.JsonSlurper().parse(config) as Map<*, *>
    require((json["project_info"] as Map<*, *>)["project_id"] == "scamshieldvn-mmb")
    require((json["client"] as List<*>).any {
        val info = (it as Map<*, *>)["client_info"] as Map<*, *>
        (info["android_client_info"] as? Map<*, *>)?.get("package_name") == "vn.scamshield"
    }) { "Firebase Android client mismatch" }
    val client = (json["client"] as List<*>).filterIsInstance<Map<*, *>>().first {
        val info = it["client_info"] as Map<*, *>
        (info["android_client_info"] as? Map<*, *>)?.get("package_name") == "vn.scamshield"
    }
    val oauth = (client["oauth_client"] as? List<*>)?.filterIsInstance<Map<*, *>>().orEmpty()
    val number = (json["project_info"] as Map<*, *>)["project_number"].toString()
    val web = oauth.firstOrNull { it["client_type"].toString() == "3" }?.get("client_id")?.toString()
    googleReady = web != null && web.startsWith("$number-") && web.endsWith(".apps.googleusercontent.com") &&
        oauth.any { it["client_type"].toString() == "1" &&
            (it["android_info"] as? Map<*, *>)?.get("package_name") == "vn.scamshield" }
    if (googleReady && web != null && web.matches(Regex("[a-zA-Z0-9._-]+"))) googleClient = web
    else googleReady = false
    apply(plugin = "com.google.gms.google-services")
}

android {
    namespace = "vn.scamshield"
    compileSdk = 37
    defaultConfig {
        applicationId = when (mode) {
            "demo" -> "vn.scamshield.demo"
            "guest" -> "vn.scamshield.guest"
            else -> "vn.scamshield"
        }
        // Keep emulator coordinates out of Guest and Cloud, including non-minified Release.
        buildConfigField("String", "DEMO_HOST", if (localFirebase) "\"$demoHost\"" else "\"\"")
        buildConfigField("int", "DEMO_AUTH_PORT", if (localFirebase) demoAuthPort.toString() else "0")
        buildConfigField("int", "DEMO_FIRESTORE_PORT", if (localFirebase) demoFirestorePort.toString() else "0")
        buildConfigField("boolean", "GEMINI_ENABLED", geminiReady.toString())
        // Read only. Cloud opt-in requires separately reviewed and deployed cache rules.
        val sharedCache = localFirebase || (cloud && geminiReady &&
            providers.gradleProperty("sharedAiCache").orNull == "true")
        buildConfigField("boolean", "SHARED_AI_CACHE", sharedCache.toString())
        buildConfigField("boolean", "GUEST_ONLY", (mode == "guest").toString())
        buildConfigField("boolean", "FIRESTORE_ENABLED", onlineFeatures.toString())
        buildConfigField("boolean", "PUSH_ENABLED", push.toString())
        manifestPlaceholders["familyPush"] = push.toString()
        manifestPlaceholders["appLabel"] = when (mode) {
            "demo" -> "ScamShield VN Demo"
            "guest" -> "ScamShield VN Khách"
            else -> "ScamShield VN"
        }
        minSdk = 26
        targetSdk = 37
        buildConfigField("String", "GOOGLE_CLIENT", "\"$googleClient\"")
        buildConfigField("boolean", "GOOGLE_READY", googleReady.toString())
        buildConfigField("boolean", "FACEBOOK_READY", facebookReady.toString())
        if (cloud) {
            manifestPlaceholders["facebookReady"] = facebookReady.toString()
            manifestPlaceholders["metaId"] = if (facebookReady) "fb$metaId" else ""
            manifestPlaceholders["metaClient"] = if (facebookReady) metaClient else ""
        }
        versionCode = 7
        versionName = "0.8"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    sourceSets.getByName("main").kotlin.directories.add(
        file(if (cloud) "src/cloud/java" else "src/offline/java").absolutePath
    )
    if (cloud) listOf("debug", "release").forEach {
        sourceSets.getByName(it).manifest.srcFile("src/cloud/AndroidManifest.xml")
    }
    if (localFirebase) sourceSets.getByName("debug") {
        manifest.srcFile("src/localFirebase/AndroidManifest.xml")
        res.directories.add(file("src/localFirebase/res").absolutePath)
    }
    if (providers.gradleProperty("cloudQa").orNull == "true") {
        require(cloud && onlineFeatures)
        sourceSets.getByName("androidTest").kotlin.directories.add(file("src/cloudQa/java").absolutePath)
    }
    sourceSets.getByName("androidTest").assets.directories.add(rootProject.file("test-fixtures").absolutePath)
    buildFeatures { compose = true; buildConfig = true }
    buildTypes {
        debug {
            buildConfigField("boolean", "LOCAL_FIREBASE", localFirebase.toString())
        }
        release {
            buildConfigField("boolean", "LOCAL_FIREBASE", "false")
            // A developer's debug opt-in must never enable a sideloaded release.
            buildConfigField("boolean", "GEMINI_ENABLED", "false")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

ksp { arg("room.schemaLocation", "$projectDir/schemas") }

androidComponents {
    beforeVariants(selector().withBuildType("release")) { if (localFirebase) it.enable = false }
}

dependencies {
    if (cloud) {
        implementation("androidx.credentials:credentials:1.6.0")
        implementation("androidx.credentials:credentials-play-services-auth:1.6.0")
        implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
        implementation("com.facebook.android:facebook-login:19.1.0")
    }
    implementation(libs.exif)
    implementation("com.google.guava:guava:32.1.3-android")
    implementation("com.ibm.icu:icu4j:76.1")
    implementation(libs.room)
    ksp(libs.roomCompiler)
    androidTestImplementation(libs.testRunner)
    androidTestImplementation(libs.testExt)
    implementation(platform(libs.compose.bom))
    implementation(libs.material3)
    implementation(libs.icons)
    implementation(libs.activity)
    implementation(libs.navigation)
    implementation(libs.viewmodel)
    implementation(libs.preview)
    implementation(libs.cameraBackend)
    implementation(libs.cameraLife)
    implementation(libs.cameraPreview)
    implementation(libs.barcode)
    implementation(libs.ocr)
    implementation(platform(libs.firebaseBom))
    implementation(libs.lifecycleRuntime)
    implementation(libs.messaging)
    implementation(libs.functions)
    implementation(libs.auth)
    implementation(libs.firebaseAi)
    implementation(libs.serializationJson)
    debugImplementation(libs.appcheckDebug)
    releaseImplementation(libs.appcheckPlayIntegrity)
    implementation(libs.firestore)
    implementation(libs.tasks)
    debugImplementation(libs.tooling)
    testImplementation(libs.junit)
    testImplementation(libs.coroutinesTest)
}
