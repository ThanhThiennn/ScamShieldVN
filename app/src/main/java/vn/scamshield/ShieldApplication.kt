package vn.scamshield

import android.app.Application
import vn.scamshield.data.remote.Cloud

class ShieldApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.GUEST_ONLY) return
        if (BuildConfig.GEMINI_ENABLED) {
            com.google.firebase.appcheck.FirebaseAppCheck.getInstance()
                .installAppCheckProviderFactory(vn.scamshield.platform.aiAppCheckProvider())
        }
        Cloud.initialize(this)
        vn.scamshield.data.push.FamilyPush.install(this)
    }
}
