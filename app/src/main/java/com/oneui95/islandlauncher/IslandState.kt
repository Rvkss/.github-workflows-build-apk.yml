package com.oneui95.islandlauncher

import android.media.session.MediaController

object IslandState {
    var latestAppName: String = "Notifications"
    var latestTitle: String = ""
    var latestText: String = "All caught up"
    var activeController: MediaController? = null
    var mediaTitle: String = ""
    var mediaArtist: String = ""
    var isPlaying: Boolean = false

    private val listeners = mutableSetOf<() -> Unit>()

    fun addListener(l: () -> Unit) {
        listeners.add(l)
    }

    fun removeListener(l: () -> Unit) {
        listeners.remove(l)
    }

    fun notifyChanged() {
        listeners.forEach { it.invoke() }
    }
}
