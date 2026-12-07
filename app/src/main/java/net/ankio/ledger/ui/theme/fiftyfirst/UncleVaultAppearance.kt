package net.ankio.ledger.ui.theme.fiftyfirst

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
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

internal object UncleVaultAppearance : NativeAppearance {
    override val id = "theme-51"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.UncleVaultTheme
    override val canvas = 0xfff6f6f0.toInt()
    override val systemBar = 0xfff5e8d7.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbf0.toInt(), surfaceBorder = 0xffc3a575.toInt(), shadowColor = 0x394f3923,
        headerStart = 0xffe7efdc.toInt(), headerEnd = 0xffffedda.toInt(), bookWellBg = 0xffe1ebd9.toInt(),
        okBadgeBg = 0xff426f52.toInt(), timerStart = 0xffa0b990.toInt(), timerEnd = 0xff547d5c.toInt(),
        ink = 0xff31271f.toInt(), inkSecondary = 0xff594a3e.toInt(), muted = 0xff706458.toInt(),
        divider = 0xffe2d7c4.toInt(), expenseInk = 0xffa43c28.toInt(), incomeInk = 0xff286247.toInt(),
        collapsedPillBg = 0xffffe9db.toInt(), collapsedPillInk = 0xff963e2a.toInt(),
        collapsedIncomeBg = 0xffdfefdc.toInt(), collapsedIncomeInk = 0xff315d44.toInt(),
        selectedCatStart = 0xff728c62.toInt(), selectedCatEnd = 0xff42644a.toInt(), selectedCatInk = -1,
        wellBg = 0xfff2eddf.toInt(), wellInk = 0xff514332.toInt(), rippleColor = 0x338aa77a,
        bookSelectedBg = 0xffe3eedb.toInt(), bookSelectedInk = 0xff3a5f42.toInt(), bookSelectedBorder = 0xffaec09d.toInt(),
        reimburseActiveBg = 0xffffebda.toInt(), reimburseActiveInk = 0xff913b26.toInt(), reimburseActiveBorder = 0xffdbb392.toInt(),
        undoBg = 0xfff5e8d2.toInt(), undoInk = 0xff755436.toInt()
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
            setPadding(dp(8), dp(4), dp(15), dp(4))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(p.headerStart, p.surface, p.headerEnd)).apply {
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), p.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(UncleVaultArt.bitmap(context, if (loading) "puffer" else "reimburse"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(36), dp(34)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(p.ink)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(84)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.UncleVaultAlert))
}

internal object UncleVaultArt {
    const val CATEGORY_DIR = "web/themes/theme-51/assets/category-icons"
    private val cache = LruCache<String, Bitmap>(12)

    fun bitmap(context: Context, name: String): Bitmap =
        cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-51/assets/objects/$name.webp").use {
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
        val size = minOf(card.width() * .33f, card.height() * .76f)
        piece(context, canvas, name, card.right - size * .61f, card.centerY(), size, 64)
    }

    fun rim(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(2.8f)
        val inner = RectF(card).apply { inset(inset, inset) }
        val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(.8f)
            color = 0xb6b39b6b.toInt()
        }
        val r = (radius - inset).coerceAtLeast(0f)
        canvas.drawRoundRect(inner, r, r, pen)
        // A pair of short stepped brass inlays, clear of the renderer's text and hit regions.
        val x = inner.left + r
        val y = inner.bottom - dp(2.3f)
        val step = dp(2f)
        val key = Path().apply {
            moveTo(x, y); rLineTo(step * 4, 0f); rLineTo(step, -step); rLineTo(step * 2, 0f)
        }
        canvas.drawPath(key, pen)
        canvas.save()
        canvas.scale(-1f, 1f, card.centerX(), card.centerY())
        canvas.drawPath(key, pen)
        canvas.restore()
    }
}
