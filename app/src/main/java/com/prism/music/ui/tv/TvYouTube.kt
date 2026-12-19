package com.prism.music.ui.tv

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.prism.music.BuildConfig
import com.prism.music.R
import com.prism.music.data.model.Song
import com.prism.music.tr

/** Only the side-by-side TV build delegates playback. Authentication stays in YouTube. */
internal class TvYouTube(private val context: Context, private val owner: LifecycleOwner) {
    companion object {
        val enabled = BuildConfig.APPLICATION_ID == "com.prism.music.ytbridge"
        private const val PACKAGE = "com.google.android.youtube.tv"
        private val videoId = Regex("[A-Za-z0-9_-]{11}")
        private val playlist = Regex("(?:PL|RD|OLAK5uy_|UU)[A-Za-z0-9_-]{6,120}")

        fun watchUrl(id: String, list: String?): String? {
            if (!videoId.matches(id)) return null
            val queue = list?.removePrefix("VL")?.takeIf(playlist::matches)
            return "https://www.youtube.com/watch?v=$id" + (queue?.let { "&list=$it" } ?: "")
        }
    }

    // A slow mix lookup must not take the screen back from another app.
    private fun launch(intent: Intent?) {
        if (!owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) return
        if (intent != null) {
            try {
                context.startActivity(intent)
                return
            } catch (_: ActivityNotFoundException) {
                // Don't let Android route an implicit watch link back into Prism.
            } catch (_: SecurityException) {
                // A restricted TV profile can block the official player.
            }
        }
        Toast.makeText(context, tr(R.string.couldn_t_start, "YouTube"), Toast.LENGTH_SHORT).show()
    }

    fun openMusic() = launch(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        .setPackage("com.google.android.youtube.tvmusic"))

    fun play(id: String, list: String? = null) = launch(watchUrl(id, list)?.let {
        Intent(Intent.ACTION_VIEW, Uri.parse(it)).setPackage(PACKAGE)
    })
}

/** Keep private and local media in Prism. A rejected handoff never starts a second stream. */
internal fun TvNav.handoff(song: Song, list: String? = null): Boolean {
    val target = youtube ?: return false
    if (song.isLocal || song.isRss || song.isUpload) return false
    target.play(song.id, list)
    return true
}
