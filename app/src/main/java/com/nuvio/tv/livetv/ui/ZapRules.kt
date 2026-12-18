package com.nuvio.tv.livetv.ui

import androidx.compose.ui.input.key.Key

/**
 * The channel one step from [currentKey] in [list] (wrapping). When the playing channel is not in the list
 * (a game stream started from Sports or the Calendar) there is no sensible neighbour: null, no jump to the first.
 */
internal fun <T> zapNeighbour(list: List<T>, currentKey: String?, direction: Int, keyOf: (T) -> String): T? {
    if (list.isEmpty()) return null
    val idx = list.indexOfFirst { keyOf(it) == currentKey }
    if (idx < 0) return null
    return list[Math.floorMod(idx + direction, list.size)]
}

/**
 * Up/Down on a channel that Sports or the Calendar started open the info panel instead of zapping
 * (derived from the playing channel, so any other tune ends it); the CH keys always zap.
 */
internal fun upDownOpensPanel(sportsLaunchKey: String?, playingKey: String?, key: Key): Boolean =
    sportsLaunchKey != null && sportsLaunchKey == playingKey && (key == Key.DirectionUp || key == Key.DirectionDown)
