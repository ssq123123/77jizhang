package net.ankio.ledger.ui.theme.whitebaseharo

import android.app.AlertDialog
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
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

internal object WhitebaseHaroAppearance : NativeAppearance {
    override val id = "theme-whitebase-haro"
    override val isExtended = true
    override val isVipTheme = true
    override val darkSystemIcons = false
    override val windowStyle = R.style.WhitebaseHaroTheme
    override val canvas = 0xff343f50.toInt()
    override val systemBar = 0xff303a48.toInt()
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfff8f8fa.toInt(), surfaceBorder = 0xffa4afbd.toInt(), shadowColor = 0x40404a60,
        headerStart = 0xffdce5f1.toInt(), headerEnd = 0xfff6f5f6.toInt(), bookWellBg = 0xffe2e8f1.toInt(),
        okBadgeBg = 0xff316944.toInt(), timerStart = 0xffd99e32.toInt(), timerEnd = 0xffb63726.toInt(),
        ink = 0xff20252c.toInt(), inkSecondary = 0xff465366.toInt(), muted = 0xff5b6673.toInt(),
        divider = 0xffccd1d8.toInt(), expenseInk = 0xffa63124.toInt(), incomeInk = 0xff236644.toInt(),
        collapsedPillBg = 0xfff7e3df.toInt(), collapsedPillInk = 0xffa12e22.toInt(),
        collapsedIncomeBg = 0xffe0efe1.toInt(), collapsedIncomeInk = 0xff215c39.toInt(),
        selectedCatStart = 0xff395d95.toInt(), selectedCatEnd = 0xff244477.toInt(), selectedCatInk = -1,
        wellBg = 0xffe9ebef.toInt(), wellInk = 0xff334860.toInt(), rippleColor = 0x29345683,
        bookSelectedBg = 0xffe3eaf6.toInt(), bookSelectedInk = 0xff264d82.toInt(), bookSelectedBorder = 0xffa8bcd8.toInt(),
        reimburseActiveBg = 0xfff9e6df.toInt(), reimburseActiveInk = 0xff9f3929.toInt(), reimburseActiveBorder = 0xffd7a69b.toInt(),
        undoBg = 0xffede9da.toInt(), undoInk = 0xff685024.toInt(),
    )

    private fun bitmap(context: Context, part: String) =
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/$part.webp").use { requireNotNull(BitmapFactory.decodeStream(it)) }

    private fun fitting(context: Context, part: String) = ImageView(context).apply {
        setImageBitmap(bitmap(context, part))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val part = when (surface) {
                    NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "entries/gear"
                    NativePanelId.PRIVACY, NativePanelId.DISABLE_RECOGNITION -> "objects/privacy-lock"
                    NativePanelId.CSV_IMPORT -> "entries/reimburse"
                    NativePanelId.SHAKE_STATUS, NativePanelId.WECHAT_RECOGNITION, NativePanelId.OFFLINE_NOTICE -> "objects/dish"
                    NativePanelId.ABOUT -> "objects/haro"
                    NativePanelId.LICENSES -> "entries/books"
                }
                val heading = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                heading.addView(fitting(context, part), 0,
                    LinearLayout.LayoutParams(dp(37), dp(34)).apply { marginEnd = dp(7) })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (context.resources.displayMetrics.density * value).roundToInt()
        return LinearLayout(context).apply {
            minimumHeight = dp(44)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(7), dp(3), dp(13), dp(3))
            elevation = dp(3).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(capsulePalette.surface, capsulePalette.surface, capsulePalette.headerStart)).apply {
                    cornerRadius = dp(9).toFloat()
                    setStroke(dp(1), capsulePalette.surfaceBorder)
                }
            addView(fitting(context, if (loading) "objects/dish" else "entries/reimburse"),
                LinearLayout.LayoutParams(dp(37), dp(33)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = resources.displayMetrics.widthPixels - dp(76)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.WhitebaseHaroAlert))
            .setIcon(BitmapDrawable(context.resources, bitmap(context, "objects/case")))
}
