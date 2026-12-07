package net.ankio.ledger.ui.theme.lunarprism

import android.app.AlertDialog
import android.app.NotificationManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.provider.Settings
import android.text.TextUtils
import android.util.LruCache
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import kotlin.math.roundToInt
import net.ankio.ledger.R
import net.ankio.ledger.capture.InteractiveCapsulePalette
import net.ankio.ledger.ui.theme.NativeAppearance
import net.ankio.ledger.ui.theme.NativePanelId
import net.ankio.ledger.ui.theme.second.ThemeTwoPanel

internal object LunarPrismAppearance : NativeAppearance {
    override val id = "theme-lunar-prism-ledger"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.LunarPrismLedgerTheme
    override val canvas = 0xfffaedf0.toInt()
    override val systemBar = 0xffebd9f1.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffaf7.toInt(), surfaceBorder = 0xffd2ab86.toInt(), shadowColor = 0x395e354f,
        headerStart = 0xfff0e0f4.toInt(), headerEnd = 0xfffbe5e9.toInt(), bookWellBg = 0xfff5e9f0.toInt(),
        okBadgeBg = 0xff35765d.toInt(), timerStart = 0xffbd7996.toInt(), timerEnd = 0xff985076.toInt(),
        ink = 0xff372834.toInt(), inkSecondary = 0xff5b4052.toInt(), muted = 0xff735b68.toInt(),
        divider = 0xffe9d7dd.toInt(), expenseInk = 0xffa33257.toInt(), incomeInk = 0xff286a52.toInt(),
        collapsedPillBg = 0xfff9e1eb.toInt(), collapsedPillInk = 0xff913657.toInt(),
        collapsedIncomeBg = 0xffe2f3e9.toInt(), collapsedIncomeInk = 0xff25674e.toInt(),
        selectedCatStart = 0xffad4b71.toInt(), selectedCatEnd = 0xff8e3962.toInt(), selectedCatInk = -1,
        wellBg = 0xfff2e8f2.toInt(), wellInk = 0xff624c63.toInt(), rippleColor = 0x308d4b74,
        bookSelectedBg = 0xffeae3f6.toInt(), bookSelectedInk = 0xff67507e.toInt(), bookSelectedBorder = 0xffbcabc9.toInt(),
        reimburseActiveBg = 0xfffce4e7.toInt(), reimburseActiveInk = 0xff923546.toInt(), reimburseActiveBorder = 0xffd6a3a9.toInt(),
        undoBg = 0xfff4e8d9.toInt(), undoInk = 0xff765538.toInt()
    )

    private val images = LruCache<String, Bitmap>(10)
    private fun bitmap(context: Context, asset: String): Bitmap =
        images.get(asset) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/$asset.webp").use { input ->
            requireNotNull(BitmapFactory.decodeStream(input)) { "Unreadable Lunar Prism artwork: $asset" }
                .also { images.put(asset, it) }
        }

    private fun ornament(context: Context, asset: String) = ImageView(context).apply {
        setImageBitmap(bitmap(context, asset))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val mark = when (surface) {
                    NativePanelId.CSV_IMPORT -> "objects/journal"
                    NativePanelId.PRIVACY, NativePanelId.DISABLE_RECOGNITION -> "objects/privacy-lock"
                    NativePanelId.WECHAT_RECOGNITION -> "objects/letter"
                    NativePanelId.SHAKE_STATUS -> "objects/brooch"
                    NativePanelId.DIAGNOSTICS, NativePanelId.DEBUG_CONNECTION -> "objects/crystal"
                    NativePanelId.ABOUT, NativePanelId.OFFLINE_NOTICE -> "objects/luna"
                    NativePanelId.LICENSES -> "entries/books"
                }
                requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                    .addView(ornament(context, mark), 0, LinearLayout.LayoutParams(dp(36), dp(34)).apply { marginEnd = dp(7) })
            }
            if (surface == NativePanelId.SHAKE_STATUS) {
                action("试听水晶轻响") {
                    LunarPrismChime.audition(context)?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
                }
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        val p = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(7), dp(4), dp(15), dp(4))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(p.headerStart, p.surface, p.headerEnd)).apply {
                cornerRadius = dp(23).toFloat()
                setStroke(dp(1), p.surfaceBorder)
            }
            addView(ornament(context, if (loading) "objects/luna" else "objects/letter"), LinearLayout.LayoutParams(dp(38), dp(34)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(p.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(85)
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.LunarPrismLedgerAlert))
            .setIcon(BitmapDrawable(context.resources, bitmap(context, "objects/journal")))
}

private object LunarPrismChime {
    private var playing: MediaPlayer? = null

    // Audition only. Selecting the theme, tapping keys and posting a bill remain silent.
    @Synchronized
    fun audition(context: Context): String? {
        val audio = context.getSystemService(AudioManager::class.java)
        if (Settings.System.getInt(context.contentResolver, Settings.System.SOUND_EFFECTS_ENABLED, 0) == 0) return "系统音效已关闭"
        if (audio.ringerMode != AudioManager.RINGER_MODE_NORMAL || audio.getStreamVolume(AudioManager.STREAM_SYSTEM) == 0) return "系统已静音"
        if (context.getSystemService(NotificationManager::class.java).currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL) return "勿扰模式"
        if (playing != null) return null
        val mix = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
        val player = MediaPlayer.create(context, R.raw.lunar_prism_crystal_chime, mix, AudioManager.AUDIO_SESSION_ID_GENERATE)
            ?: return "音效无法播放"
        playing = player
        player.setOnCompletionListener(::release)
        player.setOnErrorListener { failed, _, _ -> release(failed); true }
        player.start()
        return null
    }

    @Synchronized
    private fun release(player: MediaPlayer) {
        player.release()
        if (playing === player) playing = null
    }
}
