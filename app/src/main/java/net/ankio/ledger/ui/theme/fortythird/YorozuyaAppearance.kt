package net.ankio.ledger.ui.theme.fortythird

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

internal object YorozuyaAppearance : NativeAppearance {
    override val id = "theme-43"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.YorozuyaTheme
    override val canvas = 0xfff5f8fc.toInt()
    override val systemBar = 0xffc7e7fa.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbfd.toInt(), surfaceBorder = 0xffa4c3d9.toInt(), shadowColor = 0x39325678,
        headerStart = 0xffe1f1fc.toInt(), headerEnd = 0xffffdce8.toInt(), bookWellBg = 0xffedf5fc.toInt(),
        okBadgeBg = 0xff285d89.toInt(), timerStart = 0xff81b7dc.toInt(), timerEnd = 0xff326ea2.toInt(),
        ink = 0xff243247.toInt(), inkSecondary = 0xff4c5666.toInt(), muted = 0xff637282.toInt(),
        divider = 0xffdde5ee.toInt(), expenseInk = 0xffb44236.toInt(), incomeInk = 0xff236b50.toInt(),
        collapsedPillBg = 0xffffe6ed.toInt(), collapsedPillInk = 0xff983e57.toInt(),
        collapsedIncomeBg = 0xffe0f3e9.toInt(), collapsedIncomeInk = 0xff23654d.toInt(),
        selectedCatStart = 0xff417daf.toInt(), selectedCatEnd = 0xff235a86.toInt(), selectedCatInk = -1,
        wellBg = 0xffedf2f7.toInt(), wellInk = 0xff374c62.toInt(), rippleColor = 0x3042719b,
        bookSelectedBg = 0xffe5f0fa.toInt(), bookSelectedInk = 0xff245f90.toInt(), bookSelectedBorder = 0xffa3c4de.toInt(),
        reimburseActiveBg = 0xffffe3e9.toInt(), reimburseActiveInk = 0xff913f52.toInt(),
        reimburseActiveBorder = 0xffe6adbf.toInt(), undoBg = 0xfffce6eb.toInt(), undoInk = 0xff833c55.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (context.resources.displayMetrics.density * value).roundToInt()
        val colors = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(8), dp(4), dp(15), dp(4))
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(colors.headerStart, colors.surface, colors.headerEnd)).apply {
                cornerRadius = dp(24).toFloat()
                setStroke(dp(1), colors.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(YorozuyaArt.bitmap(context, if (loading) "books" else "reimburse"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(37), dp(34)))
            addView(TextView(context).apply {
                text = message
                setTextColor(colors.ink)
                setTypeface(typeface, Typeface.BOLD)
                textSize = 14f
                maxWidth = context.resources.displayMetrics.widthPixels - dp(88)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.YorozuyaAlert))
}

internal object YorozuyaArt {
    private const val ASSETS = "web/themes/theme-43/assets"
    const val CATEGORY_DIR = "$ASSETS/category-icons"
    private val cache = LruCache<String, Bitmap>(10)

    fun bitmap(context: Context, name: String): Bitmap = cache.get(name) ?:
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ASSETS/objects/$name.webp").use { input ->
            requireNotNull(BitmapFactory.decodeStream(input)).also { cache.put(name, it) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val scale = size * .5f / maxOf(image.width, image.height)
        val w = image.width * scale
        val h = image.height * scale
        canvas.drawBitmap(image, null, RectF(cx - w, cy - h, cx + w, cy + h),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun watermark(context: Context, canvas: Canvas, card: RectF, name: String) {
        val size = minOf(card.width() * .33f, card.height() * .64f)
        piece(context, canvas, name, card.right - size * .64f, card.centerY(), size, 80)
    }

    // The seigaiha hem is clipped to the original widget card, never over a tap target or amount.
    fun hem(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val band = dp(4f)
        val step = dp(16f)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(.85f)
            color = 0xff78a9ce.toInt()
        }
        val checkpoint = canvas.save()
        canvas.clipPath(Path().apply { addRoundRect(card, radius, radius, Path.Direction.CW) })
        canvas.clipRect(card.left, card.bottom - band, card.right, card.bottom)
        var x = card.left
        while (x < card.right + step) {
            for (fraction in listOf(.46f, .31f, .16f)) {
                val r = step * fraction
                canvas.drawArc(x - r, card.bottom - r + band / 3, x + r, card.bottom + r + band / 3, 180f, 180f, false, paint)
            }
            x += step
        }
        canvas.restoreToCount(checkpoint)
    }
}

