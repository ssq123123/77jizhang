package net.ankio.ledger.ui.theme.acrylicheartvault

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.LruCache
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import net.ankio.ledger.R
import net.ankio.ledger.capture.InteractiveCapsulePalette
import net.ankio.ledger.ui.theme.NativeAppearance
import net.ankio.ledger.ui.theme.NativePanelId
import net.ankio.ledger.ui.theme.second.ThemeTwoPanel
import kotlin.math.roundToInt

internal object AcrylicHeartVaultAppearance : NativeAppearance {
    override val id = "theme-acrylic-heart-vault"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.AcrylicHeartVaultTheme
    override val canvas = 0xfffdedf3.toInt()
    override val systemBar = 0xffffecf4.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffafc.toInt(), surfaceBorder = 0xffdca1bf.toInt(), shadowColor = 0x386e375b,
        headerStart = 0xffffdeef.toInt(), headerEnd = 0xffe0f4ff.toInt(), bookWellBg = 0xfff1e8f6.toInt(),
        okBadgeBg = 0xff40762b.toInt(), timerStart = 0xff7fd1eb.toInt(), timerEnd = 0xffd73483.toInt(),
        ink = 0xff302332.toInt(), inkSecondary = 0xff584953.toInt(), muted = 0xff705d6a.toInt(),
        divider = 0xffead2de.toInt(), expenseInk = 0xffac2465.toInt(), incomeInk = 0xff38682a.toInt(),
        collapsedPillBg = 0xffffe6f0.toInt(), collapsedPillInk = 0xff982152.toInt(),
        collapsedIncomeBg = 0xffe9f5da.toInt(), collapsedIncomeInk = 0xff305e28.toInt(),
        selectedCatStart = 0xffb72d73.toInt(), selectedCatEnd = 0xff982155.toInt(), selectedCatInk = -1,
        wellBg = 0xfff9f0f6.toInt(), wellInk = 0xff554451.toInt(), rippleColor = 0x2cb84381,
        bookSelectedBg = 0xffe2f4ff.toInt(), bookSelectedInk = 0xff285773.toInt(), bookSelectedBorder = 0xff92c3df.toInt(),
        reimburseActiveBg = 0xffedf8d7.toInt(), reimburseActiveInk = 0xff3c6127.toInt(), reimburseActiveBorder = 0xffb4cf90.toInt(),
        undoBg = 0xfffae7f2.toInt(), undoInk = 0xff81345d.toInt()
    )

    private val marks = LruCache<String, Bitmap>(12)

    private fun mark(context: Context, name: String): Bitmap =
        marks.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { marks.put(name, it) }
        }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            val sticker = when (surface) {
                NativePanelId.PRIVACY -> "objects/lock"
                NativePanelId.WECHAT_RECOGNITION, NativePanelId.DISABLE_RECOGNITION -> "objects/lens"
                NativePanelId.CSV_IMPORT -> "budget"
                NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "stats"
                NativePanelId.OFFLINE_NOTICE -> "subscriptions"
                NativePanelId.SHAKE_STATUS -> "objects/phone"
                NativePanelId.ABOUT, NativePanelId.LICENSES -> "books"
            }
            content.background = ClearSleeve(mark(context, sticker), context.resources.displayMetrics.density)
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (n * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(6), dp(4), dp(16), dp(4))
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(-1, capsulePalette.headerStart, capsulePalette.surface, capsulePalette.headerEnd)).apply {
                cornerRadius = dp(24).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(mark(context, if (loading) "objects/lens" else "reimburse"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(34), dp(34)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(88)
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(7) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.AcrylicHeartVaultAlert))
}

/** Embossing stays behind the real panel content, outside its touch/accessibility tree. */
private class ClearSleeve(private val mark: Bitmap, private val d: Float) : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val target = RectF()
    private val seam = LinearGradient(0f, 0f, 0f, 96 * d,
        intArrayOf(0xffef99bc.toInt(), 0xff90d6f0.toInt(), 0xffc4dd96.toInt()),
        null, Shader.TileMode.MIRROR)
    private var opacity = 255

    override fun draw(canvas: Canvas) {
        val x = bounds.left + 6 * d
        paint.shader = seam
        paint.alpha = opacity * 2 / 3
        canvas.drawRoundRect(x, bounds.top + 2 * d, x + 2 * d, bounds.bottom - 2 * d, d, d, paint)
        paint.shader = null
        val scale = minOf(48 * d, bounds.width() * .16f, bounds.height() * .28f) / maxOf(mark.width, mark.height)
        val right = bounds.right - 5 * d
        val bottom = bounds.bottom - 4 * d
        target.set(right - mark.width * scale, bottom - mark.height * scale, right, bottom)
        paint.alpha = opacity / 6
        canvas.drawBitmap(mark, null, target, paint)
    }

    override fun setAlpha(alpha: Int) { opacity = alpha; invalidateSelf() }
    override fun setColorFilter(colorFilter: ColorFilter?) { paint.colorFilter = colorFilter; invalidateSelf() }
    @Deprecated("Required by Drawable") override fun getOpacity() = PixelFormat.TRANSLUCENT
}
