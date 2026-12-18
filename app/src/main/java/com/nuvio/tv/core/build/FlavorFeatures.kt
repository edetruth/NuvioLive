package com.nuvio.tv.core.build

import com.nuvio.tv.BuildConfig

/**
 * Parts of the app a build flavor switches off (BuildConfig.NUVIO_OFF_FEATURES, set in app/nuviolive.gradle).
 * Read on every check, never stored, so a part that is off can't be turned back on by a saved setting.
 * Empty for every flavor but nuviolive.
 */
object FlavorFeatures {
    const val YOUTUBE = "youtube"
    const val MUSIC = "music"
    const val CURIO = "curio"
    const val VPN = "vpn"
    const val WATCH_PARTY = "watch_party"
    const val LAUNCHER = "launcher"
    const val IP_WEATHER = "ip_weather"
    const val LIVE_TV_SYNC = "live_tv_sync"
    /** The app-icon colour picker and its launcher aliases (they bring back the old icon). */
    const val APP_ICON_PICKER = "app_icon_picker"

    val off: Set<String> = parse(BuildConfig.NUVIO_OFF_FEATURES)

    fun isOff(feature: String): Boolean = feature in off

    internal fun parse(raw: String): Set<String> =
        raw.split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet()
}
