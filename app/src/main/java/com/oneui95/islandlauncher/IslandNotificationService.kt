package com.oneui95.islandlauncher

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class IslandNotificationService : NotificationListenerService() {

    private var mediaSessionManager: MediaSessionManager? = null

    private val sessionListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        updateMediaFromControllers(controllers)
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        try {
            mediaSessionManager = getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
            val comp = ComponentName(this, IslandNotificationService::class.java)
            mediaSessionManager?.addOnActiveSessionsChangedListener(sessionListener, comp)
            updateMediaFromControllers(mediaSessionManager?.getActiveSessions(comp))
        } catch (_: Exception) {
        }
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        try {
            mediaSessionManager?.removeOnActiveSessionsChangedListener(sessionListener)
        } catch (_: Exception) {
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val extras = sbn.notification?.extras ?: return
        val title = extras.getCharSequence("android.title")?.toString() ?: ""
        val text = extras.getCharSequence("android.text")?.toString() ?: ""
        if (title.isBlank() && text.isBlank()) return

        val appName = try {
            val ai = packageManager.getApplicationInfo(sbn.packageName, 0)
            packageManager.getApplicationLabel(ai).toString()
        } catch (_: Exception) {
            sbn.packageName
        }

        IslandState.latestAppName = appName
        IslandState.latestTitle = title
        IslandState.latestText = if (title.isNotBlank() && text.isNotBlank()) "$title: $text" else (title + text)

        try {
            val comp = ComponentName(this, IslandNotificationService::class.java)
            updateMediaFromControllers(mediaSessionManager?.getActiveSessions(comp))
        } catch (_: Exception) {
        }
        IslandState.notifyChanged()
    }

    private fun updateMediaFromControllers(controllers: List<MediaController>?) {
        val controller = controllers?.firstOrNull {
            val state = it.playbackState?.state
            state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_PAUSED
        } ?: controllers?.firstOrNull()

        IslandState.activeController = controller
        if (controller != null) {
            val meta = controller.metadata
            IslandState.mediaTitle = meta?.getString(MediaMetadata.METADATA_KEY_TITLE) ?: "Playing Media"
            IslandState.mediaArtist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: ""
            IslandState.isPlaying = controller.playbackState?.state == PlaybackState.STATE_PLAYING
        } else {
            IslandState.mediaTitle = ""
            IslandState.mediaArtist = ""
            IslandState.isPlaying = false
        }
        IslandState.notifyChanged()
    }
}
