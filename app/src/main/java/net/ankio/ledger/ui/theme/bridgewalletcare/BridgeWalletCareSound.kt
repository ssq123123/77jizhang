package net.ankio.ledger.ui.theme.bridgewalletcare

import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.provider.Settings
import net.ankio.ledger.R

internal object BridgeWalletCareSound {
    private var playing: MediaPlayer? = null

    // Audition only. Saving, opening the keyboard and changing themes never play audio.
    @Synchronized
    fun audition(context: Context): String {
        val audio = context.getSystemService(AudioManager::class.java)
        if (Settings.System.getInt(context.contentResolver, Settings.System.SOUND_EFFECTS_ENABLED, 0) == 0) return "系统音效已关闭"
        if (audio.ringerMode != AudioManager.RINGER_MODE_NORMAL || audio.getStreamVolume(AudioManager.STREAM_SYSTEM) == 0) return "系统已静音"
        if (context.getSystemService(NotificationManager::class.java).currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL) return "勿扰模式"
        if (playing != null) return ""
        val mix = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
        val player = MediaPlayer.create(context, R.raw.bridge_wallet_care_latch, mix, AudioManager.AUDIO_SESSION_ID_GENERATE)
            ?: return "音效无法播放"
        playing = player
        player.setOnCompletionListener(::release)
        player.setOnErrorListener { failed, _, _ -> release(failed); true }
        player.setVolume(.4f, .4f)
        player.start()
        return ""
    }

    @Synchronized
    private fun release(player: MediaPlayer) {
        player.release()
        if (playing === player) playing = null
    }
}
