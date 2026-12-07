package net.ankio.ledger.ui.theme.gummyairship

import android.app.AlertDialog
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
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

internal object GummyAirshipAppearance : NativeAppearance {
    override val id = "theme-gummy-airship"
    override val isExtended = true
    override val isVipTheme = true
    override val canvas = 0xfffff3e6.toInt()
    override val systemBar = 0xffbce2fa.toInt()
    override val darkSystemIcons = true
    override val windowStyle = R.style.GummyAirshipWindow
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffaf2.toInt(), surfaceBorder = 0xffc89b75.toInt(), shadowColor = 0x346e4733,
        headerStart = 0xfffbd7b9.toInt(), headerEnd = 0xfffff2dc.toInt(), bookWellBg = 0xffe2eff5.toInt(),
        okBadgeBg = 0xff326a4a.toInt(), timerStart = 0xffee9c43.toInt(), timerEnd = 0xffb84b26.toInt(),
        ink = 0xff342822.toInt(), inkSecondary = 0xff594a3e.toInt(), muted = 0xff6f6054.toInt(),
        divider = 0xffe9d6c4.toInt(), expenseInk = 0xffa73725.toInt(), incomeInk = 0xff246847.toInt(),
        collapsedPillBg = 0xffffe5d0.toInt(), collapsedPillInk = 0xff92391f.toInt(),
        collapsedIncomeBg = 0xffdff0df.toInt(), collapsedIncomeInk = 0xff2d6245.toInt(),
        selectedCatStart = 0xffb64a26.toInt(), selectedCatEnd = 0xff96381f.toInt(), selectedCatInk = -1,
        wellBg = 0xfff6eada.toInt(), wellInk = 0xff5d4a3b.toInt(), rippleColor = 0x24517993,
        bookSelectedBg = 0xffe0eef7.toInt(), bookSelectedInk = 0xff285370.toInt(), bookSelectedBorder = 0xffa5c4d5.toInt(),
        reimburseActiveBg = 0xffe4efdf.toInt(), reimburseActiveInk = 0xff2d6544.toInt(), reimburseActiveBorder = 0xffa4c4a9.toInt(),
        undoBg = 0xffffeac4.toInt(), undoInk = 0xff754b26.toInt(),
    )

    private fun Context.px(dp: Int) = (dp * resources.displayMetrics.density).roundToInt()

    private fun charm(context: Context, name: String) = ImageView(context).apply {
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/${GummyAirshipAppearance.id}/assets/objects/$name.webp").use {
            setImageBitmap(requireNotNull(BitmapFactory.decodeStream(it)))
        }
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            val key = when (surface) {
                NativePanelId.ABOUT -> "goose"
                NativePanelId.PRIVACY -> "privacy-lock"
                NativePanelId.LICENSES -> "books"
                NativePanelId.CSV_IMPORT -> "receipt"
                NativePanelId.SHAKE_STATUS -> "widget-voice"
                NativePanelId.DISABLE_RECOGNITION -> "lens"
                NativePanelId.DEBUG_CONNECTION -> "compass"
                NativePanelId.DIAGNOSTICS -> "medkit"
                NativePanelId.OFFLINE_NOTICE -> "cone"
                // The payment controller builds its own header and actions with the same palette.
                NativePanelId.WECHAT_RECOGNITION -> return@apply
            }
            val heading = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
            heading.addView(charm(context, key), 0, LinearLayout.LayoutParams(dp(38), dp(39)).apply { marginEnd = dp(7) })
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View =
        LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = context.px(44)
            setPadding(context.px(7), context.px(3), context.px(15), context.px(3))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerStart, capsulePalette.surface)).apply {
                cornerRadius = context.px(24).toFloat()
                setStroke(context.px(1), capsulePalette.surfaceBorder)
            }
            addView(charm(context, if (loading) "lens" else "receipt"),
                LinearLayout.LayoutParams(context.px(37), context.px(35)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - context.px(83)
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = context.px(5) })
        }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.GummyAirshipAlert))
}
