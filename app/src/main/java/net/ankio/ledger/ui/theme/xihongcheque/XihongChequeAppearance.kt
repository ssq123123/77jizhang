package net.ankio.ledger.ui.theme.xihongcheque

import android.app.AlertDialog
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.Drawable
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

internal object XihongChequeAppearance : NativeAppearance {
    override val id = "theme-xihong-chequebook"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.XihongChequeTheme
    override val canvas = 0xfffff5df.toInt()
    override val systemBar = 0xffe3f0f1.toInt()
    override val darkSystemIcons = true

    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffaeb.toInt(), surfaceBorder = 0xffb89551.toInt(), shadowColor = 0x40462f14,
        headerStart = 0xffedddad.toInt(), headerEnd = 0xfffff8e7.toInt(), bookWellBg = 0xfff4ebd5.toInt(),
        okBadgeBg = 0xff205737.toInt(), timerStart = 0xffaa7421.toInt(), timerEnd = 0xffc24a23.toInt(),
        ink = 0xff271e16.toInt(), inkSecondary = 0xff594731.toInt(), muted = 0xff716047.toInt(),
        divider = 0xffe5d6b4.toInt(), expenseInk = 0xffa63718.toInt(), incomeInk = 0xff1f633b.toInt(),
        collapsedPillBg = 0xfff9e5cc.toInt(), collapsedPillInk = 0xff903315.toInt(),
        collapsedIncomeBg = 0xffe2efdc.toInt(), collapsedIncomeInk = 0xff215b37.toInt(),
        selectedCatStart = 0xff346645.toInt(), selectedCatEnd = 0xff18492f.toInt(), selectedCatInk = -1,
        wellBg = 0xfff5ecd7.toInt(), wellInk = 0xff4e3a22.toInt(), rippleColor = 0x31346843,
        bookSelectedBg = 0xffe3eddb.toInt(), bookSelectedInk = 0xff255536.toInt(), bookSelectedBorder = 0xff9db697.toInt(),
        reimburseActiveBg = 0xffffe7cd.toInt(), reimburseActiveInk = 0xff993619.toInt(), reimburseActiveBorder = 0xffe0b77a.toInt(),
        undoBg = 0xfff3e5c4.toInt(), undoInk = 0xff694617.toInt(),
    )

    private fun objectView(context: Context, name: String): ImageView {
        val image = net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it))
        }
        return ImageView(context).apply {
            setImageBitmap(image)
            scaleType = ImageView.ScaleType.FIT_CENTER
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            content.background = ChequePerforation(context.resources.displayMetrics.density)
            if (title.isNotEmpty()) {
                val art = when (surface) {
                    NativePanelId.PRIVACY, NativePanelId.DISABLE_RECOGNITION -> "privacy-lock"
                    NativePanelId.CSV_IMPORT -> "installment"
                    NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "binoculars"
                    NativePanelId.WECHAT_RECOGNITION -> "approval-stamp"
                    NativePanelId.SHAKE_STATUS -> "whistle"
                    NativePanelId.OFFLINE_NOTICE -> "floodlights"
                    NativePanelId.ABOUT -> "club-book"
                    NativePanelId.LICENSES -> "pen-stubs"
                }
                val heading = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                heading.addView(objectView(context, art), 0, LinearLayout.LayoutParams(dp(35), dp(32)).apply {
                    marginEnd = dp(6)
                })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        val palette = capsulePalette
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(46)
            setPadding(dp(9), dp(5), dp(14), dp(5))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(palette.headerStart, palette.surface, palette.headerEnd)).apply {
                cornerRadius = dp(13).toFloat()
                setStroke(dp(1), palette.surfaceBorder)
            }
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            addView(objectView(context, if (loading) "stats" else "approval-stamp"),
                LinearLayout.LayoutParams(dp(37), dp(34)))
            addView(TextView(context).apply {
                text = message
                setTextColor(palette.ink)
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(86)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(7) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.XihongChequeAlert))
}

// Runs in the existing panel's padding; never overlays interactive form content.
private class ChequePerforation(private val density: Float) : Drawable() {
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xffddc79a.toInt() }
    override fun draw(canvas: Canvas) {
        val x = bounds.left + 6f * density
        var y = bounds.top + 6f * density
        while (y < bounds.bottom) {
            canvas.drawCircle(x, y, 1.2f * density, ink)
            y += 12f * density
        }
    }

    override fun setAlpha(alpha: Int) { ink.alpha = alpha; invalidateSelf() }
    override fun setColorFilter(colorFilter: ColorFilter?) { ink.colorFilter = colorFilter; invalidateSelf() }
    @Deprecated("Deprecated in Drawable") override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

