package net.ankio.ledger.ui.theme.nadoutongtravel

import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.provider.Settings
import net.ankio.ledger.R

/** An explicit audition in the existing recognition panel. Posting a transaction remains silent. */
internal object NadoutongTravelStamp {
    private var active: MediaPlayer? = null

    @Synchronized
    fun audition(context: Context): String? {
        val audio = context.getSystemService(AudioManager::class.java)
        if (Settings.System.getInt(context.contentResolver, Settings.System.SOUND_EFFECTS_ENABLED, 0) == 0)
            return "系统音效已关闭"
        if (audio.ringerMode != AudioManager.RINGER_MODE_NORMAL || audio.getStreamVolume(AudioManager.STREAM_SYSTEM) == 0)
            return "系统已静音"
        if (context.getSystemService(NotificationManager::class.java).currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL)
            return "勿扰模式"
        if (active != null) return null
        val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
        val player = MediaPlayer.create(context, R.raw.nadoutong_travel_stamp, attributes, AudioManager.AUDIO_SESSION_ID_GENERATE)
            ?: return "落章声无法播放"
        active = player
        player.setOnCompletionListener(::release)
        player.setOnErrorListener { failed, _, _ -> release(failed); true }
        player.start()
        return null
    }

    @Synchronized
    private fun release(player: MediaPlayer) {
        player.release()
        if (active === player) active = null
    }
}

