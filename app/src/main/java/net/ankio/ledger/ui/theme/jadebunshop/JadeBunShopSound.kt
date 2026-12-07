package net.ankio.ledger.ui.theme.jadebunshop

import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.provider.Settings
import net.ankio.ledger.R

/** Called only by an explicit preview audition. Nothing plays on keypress, selection or save. */
internal object JadeBunShopSound {
    private var playing: MediaPlayer? = null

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
        val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
        val player = MediaPlayer.create(context, R.raw.jade_bun_shop_stamp, attributes, AudioManager.AUDIO_SESSION_ID_GENERATE)
            ?: return "无法播放音效"
        playing = player
        player.setOnCompletionListener(::release)
        player.setOnErrorListener { failed, _, _ -> release(failed); true }
        player.setVolume(.45f, .45f)
        player.start()
        return ""
    }

    @Synchronized
    private fun release(player: MediaPlayer) {
        player.release()
        if (playing === player) playing = null
    }
}
