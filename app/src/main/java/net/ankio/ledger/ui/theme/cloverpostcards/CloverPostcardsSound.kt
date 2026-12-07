package net.ankio.ledger.ui.theme.cloverpostcards

import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.provider.Settings
import net.ankio.ledger.R

internal object CloverPostcardsSound {
    private var playing: MediaPlayer? = null

    // Only the explicit catalogue audition calls this, never a save, bridge refresh or key press.
    @Synchronized
    fun audition(context: Context): String {
        val audio = context.getSystemService(AudioManager::class.java)
        val notifications = context.getSystemService(NotificationManager::class.java)
        if (audio.ringerMode != AudioManager.RINGER_MODE_NORMAL || audio.getStreamVolume(AudioManager.STREAM_SYSTEM) == 0)
            return "系统已静音"
        if (notifications.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL)
            return "勿扰模式"
        if (Settings.System.getInt(context.contentResolver, Settings.System.SOUND_EFFECTS_ENABLED, 0) == 0)
            return "触摸音效已关闭"
        playing?.release()
        playing = null
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val stamp = MediaPlayer.create(context.applicationContext, R.raw.clover_postcards_postmark, attributes, AudioManager.AUDIO_SESSION_ID_GENERATE)
            ?: return "音效无法播放"
        playing = stamp
        stamp.setOnCompletionListener { release(it) }
        stamp.setOnErrorListener { player, _, _ -> release(player); true }
        stamp.start()
        return "已试听"
    }

    @Synchronized
    private fun release(player: MediaPlayer) {
        if (playing !== player) return
        playing = null
        player.release()
    }
}
