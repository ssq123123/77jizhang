package net.ankio.ledger.ui.theme.nineteenth

import android.app.AlertDialog
import android.app.NotificationManager
import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.provider.Settings
import android.text.TextUtils
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.roundToInt
import net.ankio.ledger.R
import net.ankio.ledger.capture.InteractiveCapsulePalette
import net.ankio.ledger.ui.theme.NativeAppearance
import net.ankio.ledger.ui.theme.NativePanelId
import net.ankio.ledger.ui.theme.second.ThemeTwoPanel

internal object EmeraldExchangeAppearance : NativeAppearance {
    override val id = "theme-19"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.EmeraldExchangeTheme
    override val systemBar = 0xff91cef4.toInt()
    override val canvas = 0xfff4f7f8.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffbfff9.toInt(), surfaceBorder = 0xffa6c5b2.toInt(), shadowColor = 0x38304435,
        headerStart = 0xffe0f4e6.toInt(), headerEnd = 0xffeef7fc.toInt(), bookWellBg = 0xffeef0df.toInt(),
        okBadgeBg = 0xff237745.toInt(), timerStart = 0xff55bd76.toInt(), timerEnd = 0xff207548.toInt(),
        ink = 0xff243029.toInt(), inkSecondary = 0xff405348.toInt(), muted = 0xff637066.toInt(),
        divider = 0xffd8e4db.toInt(), expenseInk = 0xffb53927.toInt(), incomeInk = 0xff1e7144.toInt(),
        collapsedPillBg = 0xffffe9d9.toInt(), collapsedPillInk = 0xff973c21.toInt(),
        collapsedIncomeBg = 0xffdaf4dd.toInt(), collapsedIncomeInk = 0xff235f3c.toInt(),
        selectedCatStart = 0xff34864c.toInt(), selectedCatEnd = 0xff195e37.toInt(), selectedCatInk = -1,
        wellBg = 0xffeaf2ec.toInt(), wellInk = 0xff315340.toInt(), rippleColor = 0x30489660,
        bookSelectedBg = 0xffd9efd9.toInt(), bookSelectedInk = 0xff205c37.toInt(), bookSelectedBorder = 0xff9ac0a4.toInt(),
        reimburseActiveBg = 0xffffebdc.toInt(), reimburseActiveInk = 0xff924127.toInt(),
        reimburseActiveBorder = 0xffdeab90.toInt(), undoBg = 0xffffe9dd.toInt(), undoInk = 0xff9d3829.toInt(),
    )
    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (n * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(42)
            setPadding(dp(5), dp(3), dp(14), dp(3))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(capsulePalette.headerStart, capsulePalette.surface)).apply {
                cornerRadius = dp(14).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(ImageView(context).apply {
                setImageBitmap(EmeraldExchangeArt.bitmap(context, if (loading) "torch" else "reimburse"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(38), dp(35)))
            addView(TextView(context).apply {
                text = message; textSize = 14f; setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(88)
                setSingleLine(); ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.EmeraldExchangeAlert))

    // Audition only: selecting a theme, saving a bill and tapping keys never play audio.
    private var sample: MediaPlayer? = null
    @Synchronized
    fun audition(context: Context): String {
        val audio = context.getSystemService(AudioManager::class.java)
        val notifications = context.getSystemService(NotificationManager::class.java)
        if (Settings.System.getInt(context.contentResolver, Settings.System.SOUND_EFFECTS_ENABLED, 0) == 0) return "系统音效已关闭"
        if (audio.ringerMode != AudioManager.RINGER_MODE_NORMAL || audio.getStreamVolume(AudioManager.STREAM_SYSTEM) == 0) return "系统已静音"
        if (notifications.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL) return "勿扰模式"
        if (sample != null) return ""
        val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
        val player = MediaPlayer.create(context, R.raw.emerald_villager, attributes, AudioManager.AUDIO_SESSION_ID_GENERATE) ?: return "音效无法播放，重试"
        sample = player
        player.setOnCompletionListener { finished ->
            synchronized(this) { finished.release(); sample = null }
        }
        player.setVolume(.5f, .5f)
        player.start()
        return ""
    }
}

