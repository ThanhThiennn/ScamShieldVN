package vn.scamshield

import android.app.Application
import vn.scamshield.data.remote.Cloud

class ShieldApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Cloud.initialize(this)
        vn.scamshield.data.push.FamilyPush.install(this)
    }
}
