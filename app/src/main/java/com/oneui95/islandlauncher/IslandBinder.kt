package com.oneui95.islandlauncher

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class IslandBinder(
    private val context: Context,
    private val root: View
) {
    private val islandContainer: View = root.findViewById<View?>(R.id.islandContainer) ?: root
    private val islandPill: LinearLayout = root.findViewById(R.id.islandPill)
    private val compactTitle: TextView = root.findViewById(R.id.islandCompactTitle)
    private val compactBadge: TextView = root.findViewById(R.id.islandCompactBadge)
    private val islandIcon: ImageView = root.findViewById(R.id.islandIcon)
    private val expandedPanel: LinearLayout = root.findViewById(R.id.islandExpandedPanel)
    private val mediaTitle: TextView = root.findViewById(R.id.mediaTitle)
    private val mediaArtist: TextView = root.findViewById(R.id.mediaArtist)
    private val btnPrev: ImageButton = root.findViewById(R.id.btnPrev)
    private val btnPlayPause: ImageButton = root.findViewById(R.id.btnPlayPause)
    private val btnNext: ImageButton = root.findViewById(R.id.btnNext)
    private val notifApp: TextView = root.findViewById(R.id.notifApp)
    private val notifText: TextView = root.findViewById(R.id.notifText)

    private var isExpanded = false

    init {
        islandPill.setOnClickListener {
            isExpanded = !isExpanded
            expandedPanel.visibility = if (isExpanded) View.VISIBLE else View.GONE
        }

        btnPrev.setOnClickListener {
            IslandState.activeController?.transportControls?.skipToPrevious()
        }

        btnNext.setOnClickListener {
            IslandState.activeController?.transportControls?.skipToNext()
        }

        btnPlayPause.setOnClickListener {
            val c = IslandState.activeController ?: return@setOnClickListener
            if (IslandState.isPlaying) {
                c.transportControls.pause()
            } else {
                c.transportControls.play()
            }
        }
    }

    fun applyTopOffset() {
        val dp = Prefs.getIslandOffsetDp(context)
        val px = (dp * context.resources.displayMetrics.density).toInt()
        val lp = islandContainer.layoutParams as? ViewGroup.MarginLayoutParams
        if (lp != null) {
            lp.topMargin = px
            islandContainer.layoutParams = lp
        }
    }

    fun render() {
        val hasMedia = IslandState.mediaTitle.isNotBlank()
        if (hasMedia) {
            compactTitle.text = IslandState.mediaTitle
            compactBadge.text = if (IslandState.isPlaying) "▶" else "⏸"
            mediaTitle.text = IslandState.mediaTitle
            mediaArtist.text = IslandState.mediaArtist.ifBlank { "Media Playing" }
            btnPlayPause.setImageResource(if (IslandState.isPlaying) R.drawable.ic_pause else R.drawable.ic_play)
        } else if (IslandState.latestTitle.isNotBlank()) {
            compactTitle.text = IslandState.latestTitle
            compactBadge.text = "•"
            mediaTitle.text = "No active media"
            mediaArtist.text = "Play music in any app"
            btnPlayPause.setImageResource(R.drawable.ic_play)
        } else {
            compactTitle.text = "One UI 9.5"
            compactBadge.text = ""
            mediaTitle.text = "No active media"
            mediaArtist.text = "Play music in any app"
            btnPlayPause.setImageResource(R.drawable.ic_play)
        }

        notifApp.text = IslandState.latestAppName
        notifText.text = IslandState.latestText
    }
}
