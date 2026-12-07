package net.ankio.ledger.ui.theme.fiftieth

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.LruCache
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

internal object PixiuAppearance : NativeAppearance {
    override val id = "theme-50"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.PixiuJadeTheme
    override val canvas = 0xfff7faf6.toInt()
    override val systemBar = 0xffdeece5.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffdf7.toInt(), surfaceBorder = 0xffb2c6b3.toInt(), shadowColor = 0x36395440,
        headerStart = 0xffd8eadd.toInt(), headerEnd = 0xfff7e7d8.toInt(), bookWellBg = 0xffdcece1.toInt(),
        okBadgeBg = 0xff397558.toInt(), timerStart = 0xff8cba9c.toInt(), timerEnd = 0xff427e61.toInt(),
        ink = 0xff262921.toInt(), inkSecondary = 0xff49594c.toInt(), muted = 0xff627067.toInt(),
        divider = 0xffdce5db.toInt(), expenseInk = 0xffae3e2a.toInt(), incomeInk = 0xff276946.toInt(),
        collapsedPillBg = 0xffffe8dd.toInt(), collapsedPillInk = 0xff99412d.toInt(),
        collapsedIncomeBg = 0xffd9efdf.toInt(), collapsedIncomeInk = 0xff286448.toInt(),
        selectedCatStart = 0xff527e62.toInt(), selectedCatEnd = 0xff35684f.toInt(), selectedCatInk = -1,
        wellBg = 0xffedf2eb.toInt(), wellInk = 0xff405e4b.toInt(), rippleColor = 0x293b825b,
        bookSelectedBg = 0xffe6f3e4.toInt(), bookSelectedInk = 0xff325c44.toInt(), bookSelectedBorder = 0xffabc3a9.toInt(),
        reimburseActiveBg = 0xffffebdf.toInt(), reimburseActiveInk = 0xff913d2c.toInt(), reimburseActiveBorder = 0xffe1b9a3.toInt(),
        undoBg = 0xfff5e7db.toInt(), undoInk = 0xff7b4f35.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (context.resources.displayMetrics.density * n).roundToInt()
        val p = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            elevation = dp(4).toFloat()
            setPadding(dp(7), dp(4), dp(15), dp(4))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(p.headerStart, p.surface, p.surface)).apply {
                cornerRadius = dp(23).toFloat()
                setStroke(dp(1), p.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(PixiuArt.bitmap(context, if (loading) "pixiu" else "receipt"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(38), dp(34)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(p.ink)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(86)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.PixiuJadeAlert))
}

internal object PixiuArt {
    const val CATEGORY_DIR = "web/themes/theme-50/assets/category-icons"
    private val cache = LruCache<String, Bitmap>(10)

    fun bitmap(context: Context, name: String): Bitmap =
        cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-50/assets/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { image -> cache.put(name, image) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val scale = size / maxOf(image.width, image.height)
        val w = image.width * scale * .5f
        val h = image.height * scale * .5f
        canvas.drawBitmap(image, null, RectF(cx - w, cy - h, cx + w, cy + h),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun watermark(context: Context, canvas: Canvas, card: RectF, name: String) {
        val size = minOf(card.width() * .34f, card.height() * .72f)
        piece(context, canvas, name, card.right - size * .64f, card.centerY(), size, 66)
    }

    fun rim(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(2.5f)
        val line = RectF(card).apply { inset(inset, inset) }
        val r = (radius - inset).coerceAtLeast(0f)
        canvas.drawRoundRect(line, r, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0xbab8a57a.toInt()
            strokeWidth = dp(.75f)
        })
    }
}
