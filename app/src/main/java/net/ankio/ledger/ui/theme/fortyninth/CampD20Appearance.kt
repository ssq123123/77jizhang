package net.ankio.ledger.ui.theme.fortyninth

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

internal object CampD20Appearance : NativeAppearance {
    override val id = "theme-49"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.CampD20Theme
    override val canvas = 0xfffbf4e9.toInt()
    override val systemBar = 0xfff6e9d6.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbf1.toInt(), surfaceBorder = 0xffc9a979.toInt(), shadowColor = 0x38533824,
        headerStart = 0xfff4e4c9.toInt(), headerEnd = 0xffe7eddf.toInt(), bookWellBg = 0xfff4e7c8.toInt(),
        okBadgeBg = 0xff28675b.toInt(), timerStart = 0xffd6a155.toInt(), timerEnd = 0xffa4522e.toInt(),
        ink = 0xff30271f.toInt(), inkSecondary = 0xff594c41.toInt(), muted = 0xff796a5c.toInt(),
        divider = 0xffe3d5c0.toInt(), expenseInk = 0xffaa3b23.toInt(), incomeInk = 0xff276340.toInt(),
        collapsedPillBg = 0xfff8e9d4.toInt(), collapsedPillInk = 0xff963c22.toInt(),
        collapsedIncomeBg = 0xffe1efde.toInt(), collapsedIncomeInk = 0xff275d3d.toInt(),
        selectedCatStart = 0xff397a69.toInt(), selectedCatEnd = 0xff1c5a51.toInt(), selectedCatInk = -1,
        wellBg = 0xfff3eadc.toInt(), wellInk = 0xff594b3d.toInt(), rippleColor = 0x30967342,
        bookSelectedBg = 0xfff8ecce.toInt(), bookSelectedInk = 0xff775025.toInt(), bookSelectedBorder = 0xffc6a573.toInt(),
        reimburseActiveBg = 0xffe2ede5.toInt(), reimburseActiveInk = 0xff375e4e.toInt(),
        reimburseActiveBorder = 0xffaac5ac.toInt(), undoBg = 0xffeee5ed.toInt(), undoInk = 0xff6f4965.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (context.resources.displayMetrics.density * n).roundToInt()
        val palette = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(5), dp(3), dp(15), dp(3))
            minimumHeight = dp(44)
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(palette.surface, palette.headerStart, palette.surface)).apply {
                cornerRadius = dp(20).toFloat()
                setStroke(dp(1), palette.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(CampD20Art.bitmap(context, if (loading) "d20" else "reimburse"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(39), dp(36)))
            addView(TextView(context).apply {
                text = message
                setTextColor(palette.ink)
                setTypeface(typeface, Typeface.BOLD)
                textSize = 14f
                maxWidth = context.resources.displayMetrics.widthPixels - dp(86)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.CampD20Alert))
}

internal object CampD20Art {
    private const val ROOT = "web/themes/theme-49/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val cache = LruCache<String, Bitmap>(10)

    fun bitmap(context: Context, name: String): Bitmap =
        cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { cache.put(name, it) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val scale = size / maxOf(image.width, image.height)
        val hw = image.width * scale / 2
        val hh = image.height * scale / 2
        canvas.drawBitmap(image, null, RectF(cx - hw, cy - hh, cx + hw, cy + hh),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun watermark(context: Context, canvas: Canvas, card: RectF, name: String) {
        val size = minOf(card.width() * .3f, card.height() * .68f)
        piece(context, canvas, name, card.right - size * .68f, card.centerY(), size, 64)
    }

    fun binding(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(2.4f)
        val rim = RectF(card).apply { inset(inset, inset) }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0xffc8a775.toInt()
            strokeWidth = dp(.85f)
        }
        canvas.drawRoundRect(rim, radius - inset, radius - inset, paint)
        // Fold marks stay on the binding, outside the amount and quick-action areas.
        val margin = dp(4.5f)
        val tip = dp(12f)
        for (right in listOf(false, true)) {
            val x = if (right) rim.right - margin else rim.left + margin
            val y = rim.bottom - margin
            val sign = if (right) -1f else 1f
            canvas.drawPath(Path().apply {
                moveTo(x, y - tip); lineTo(x, y); lineTo(x + sign * tip, y)
                moveTo(x, y); lineTo(x + sign * dp(5f), y - dp(5f))
            }, paint)
        }
    }
}
