package com.nuvio.tv.livetv.branding

import com.nuvio.tv.BuildConfig


/**
 * Nuvio One branding. The fork's own logo images sit next to Nuvio's (they don't replace
 * them), so Nuvio's artwork stays untouched and future Nuvio updates merge cleanly.
 */
object LiveTvBranding {
    /** The app's display name for text the app writes itself (splash description, debug report). */
    val APP_NAME: String = if (BuildConfig.FLAVOR == "nuviolive") "Nuvio Live" else "Nuvio TV Launcher"
    const val TAGLINE = "All your entertainment. One app."

    /** The launcher's own wordmark in the theme's colors (the old "Nuvio One" image is no longer shown). */
    fun iptvWordmark(nuvioWordmark: Int): Int = nuvioWordmark
}
