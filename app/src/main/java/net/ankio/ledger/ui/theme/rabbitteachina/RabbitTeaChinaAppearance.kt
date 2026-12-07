package net.ankio.ledger.ui.theme.rabbitteachina

import android.app.AlertDialog
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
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

internal object RabbitTeaChinaAppearance : NativeAppearance {
    override val id = "theme-rabbit-tea-china"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.RabbitTeaChinaTheme
    override val canvas = 0xfffae9e4.toInt()
    override val systemBar = 0xfff4e3dc.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffff9ef.toInt(), surfaceBorder = 0xffc59c6d.toInt(), shadowColor = 0x345e4336,
        headerStart = 0xffdce8ed.toInt(), headerEnd = 0xfff7dfda.toInt(), bookWellBg = 0xfff4e7dc.toInt(),
        okBadgeBg = 0xff386b54.toInt(), timerStart = 0xff8aacba.toInt(), timerEnd = 0xff456a7c.toInt(),
        ink = 0xff322a26.toInt(), inkSecondary = 0xff53443c.toInt(), muted = 0xff705e55.toInt(),
        divider = 0xffe1cdb8.toInt(), expenseInk = 0xffa23c33.toInt(), incomeInk = 0xff286547.toInt(),
        collapsedPillBg = 0xfff7dbd4.toInt(), collapsedPillInk = 0xff873a33.toInt(),
        collapsedIncomeBg = 0xffe0ece1.toInt(), collapsedIncomeInk = 0xff2c6349.toInt(),
        selectedCatStart = 0xff60869a.toInt(), selectedCatEnd = 0xff355d70.toInt(), selectedCatInk = -1,
        wellBg = 0xfff5e9de.toInt(), wellInk = 0xff5e4c42.toInt(), rippleColor = 0x2b678aa0,
        bookSelectedBg = 0xffdeeaee.toInt(), bookSelectedInk = 0xff315667.toInt(), bookSelectedBorder = 0xff9bafae.toInt(),
        reimburseActiveBg = 0xffffe4d9.toInt(), reimburseActiveInk = 0xff8d4236.toInt(), reimburseActiveBorder = 0xffd0a189.toInt(),
        undoBg = 0xffe8e2eb.toInt(), undoInk = 0xff65536a.toInt(),
    )

    private fun ornament(context: Context, name: String) = ImageView(context).apply {
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/${RabbitTeaChinaAppearance.id}/assets/objects/$name.webp").use {
            setImageBitmap(requireNotNull(BitmapFactory.decodeStream(it)))
        }
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            val art = when (surface) {
                NativePanelId.CSV_IMPORT -> "journal"
                NativePanelId.PRIVACY -> "privacy-lock"
                NativePanelId.SHAKE_STATUS -> "widget-voice"
                NativePanelId.WECHAT_RECOGNITION, NativePanelId.DISABLE_RECOGNITION -> "recognition"
                NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "watch"
                NativePanelId.ABOUT, NativePanelId.LICENSES -> "rabbit"
                NativePanelId.OFFLINE_NOTICE -> "pavilion"
            }
            content.addView(ornament(context, art), LinearLayout.LayoutParams(dp(58), dp(42)).apply {
                gravity = Gravity.END
            })
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        val ink = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(6), dp(4), dp(13), dp(4))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(ink.headerStart, ink.surface, ink.headerEnd)).apply {
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), ink.surfaceBorder)
            }
            addView(ornament(context, if (loading) "watch" else "recognition"), LinearLayout.LayoutParams(dp(38), dp(35)))
            addView(TextView(context).apply {
                text = message
                setTextColor(ink.ink)
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(84)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(4) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.RabbitTeaChinaAlert))
}
