package net.ankio.ledger.ui.theme.palicocanteen

import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.provider.Settings
import net.ankio.ledger.R

internal object PalicoCanteenSound {
    private var playing: MediaPlayer? = null

    // A deliberate audition; this is not called by posting a bill, changing skins or tapping the keypad.
    @Synchronized
    fun audition(context: Context): String {
        val audio = context.getSystemService(AudioManager::class.java)
        if (Settings.System.getInt(context.contentResolver, Settings.System.SOUND_EFFECTS_ENABLED, 0) == 0)
            return "系统音效已关闭"
        if (audio.ringerMode != AudioManager.RINGER_MODE_NORMAL || audio.getStreamVolume(AudioManager.STREAM_SYSTEM) == 0)
            return "系统已静音"
        if (context.getSystemService(NotificationManager::class.java).currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL)
            return "勿扰模式"
        if (playing != null) return ""
        val attrs = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
        val sample = MediaPlayer.create(context, R.raw.palico_canteen_guild_stamp, attrs, AudioManager.AUDIO_SESSION_ID_GENERATE)
            ?: return "音效无法播放"
        playing = sample
        sample.setOnCompletionListener { finish(it) }
        sample.setOnErrorListener { failed, _, _ -> finish(failed); true }
        sample.setVolume(.42f, .42f)
        sample.start()
        return ""
    }

    @Synchronized
    private fun finish(player: MediaPlayer) {
        if (playing !== player) return
        playing = null
        player.release()
    }
}
