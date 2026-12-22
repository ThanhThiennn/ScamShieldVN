package vn.scamshield.platform

import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

internal fun aiAppCheckProvider() = DebugAppCheckProviderFactory.getInstance()
