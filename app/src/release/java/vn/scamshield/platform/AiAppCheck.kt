package vn.scamshield.platform

import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory

internal fun aiAppCheckProvider() = PlayIntegrityAppCheckProviderFactory.getInstance()
