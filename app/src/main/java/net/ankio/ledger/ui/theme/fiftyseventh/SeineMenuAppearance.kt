package net.ankio.ledger.ui.theme.fiftyseventh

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

internal object SeineMenuAppearance : NativeAppearance {
    override val id = "theme-57"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.SeineMenuTheme
    override val canvas = 0xfffcf7f1.toInt()
    override val systemBar = 0xfff1e1d6.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffcf6.toInt(), surfaceBorder = 0xffbc975e.toInt(), shadowColor = 0x39674f36,
        headerStart = 0xfff2dfcb.toInt(), headerEnd = 0xfffffaf2.toInt(), bookWellBg = 0xffefe5d6.toInt(),
        okBadgeBg = 0xff38764f.toInt(), timerStart = 0xffdd8550.toInt(), timerEnd = 0xffae3b24.toInt(),
        ink = 0xff29231f.toInt(), inkSecondary = 0xff584b40.toInt(), muted = 0xff76675b.toInt(),
        divider = 0xffe7dbca.toInt(), expenseInk = 0xffab3824.toInt(), incomeInk = 0xff256643.toInt(),
        collapsedPillBg = 0xfff9e5d9.toInt(), collapsedPillInk = 0xff9d3523.toInt(),
        collapsedIncomeBg = 0xffe2f1e3.toInt(), collapsedIncomeInk = 0xff2c6846.toInt(),
        selectedCatStart = 0xffba5232.toInt(), selectedCatEnd = 0xff9c321f.toInt(), selectedCatInk = -1,
        wellBg = 0xfff4eade.toInt(), wellInk = 0xff594738.toInt(), rippleColor = 0x28784e30,
        bookSelectedBg = 0xffe6edf2.toInt(), bookSelectedInk = 0xff2e516b.toInt(), bookSelectedBorder = 0xffa7bac5.toInt(),
        reimburseActiveBg = 0xfffae8db.toInt(), reimburseActiveInk = 0xff993a25.toInt(), reimburseActiveBorder = 0xffdab496.toInt(),
        undoBg = 0xfff3e6d6.toInt(), undoInk = 0xff74502e.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        val palette = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(5), dp(3), dp(15), dp(3))
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(palette.headerStart, palette.surface, palette.surface)).apply {
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), palette.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(SeineMenuArt.bitmap(context, if (loading) "remy" else "reimburse"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(38), dp(35)))
            addView(TextView(context).apply {
                text = message
                setTextColor(palette.ink)
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(85)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.SeineMenuAlert))
}

internal object SeineMenuArt {
    const val CATEGORY_DIR = "web/themes/theme-57/assets/category-icons"
    private val images = LruCache<String, Bitmap>(12)
    fun bitmap(context: Context, name: String): Bitmap =
        images.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-57/assets/objects/$name.webp").use { input ->
            requireNotNull(BitmapFactory.decodeStream(input)).also { images.put(name, it) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, x: Float, y: Float, size: Float, alpha: Int = 255) {
        val bmp = bitmap(context, name)
        val scale = size / maxOf(bmp.width, bmp.height) / 2
        val w = bmp.width * scale
        val h = bmp.height * scale
        canvas.drawBitmap(bmp, null, RectF(x - w, y - h, x + w, y + h),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun watermark(context: Context, canvas: Canvas, card: RectF, name: String) {
        val size = minOf(card.height() * .7f, card.width() * .32f)
        piece(context, canvas, name, card.right - size * .67f, card.centerY(), size, 78)
    }

    fun rim(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        for ((inset, color) in listOf(2f to 0xc2b99050.toInt(), 3.7f to 0x78355670)) {
            val gap = dp(inset)
            val r = (radius - gap).coerceAtLeast(0f)
            paint.strokeWidth = dp(.75f)
            paint.color = color
            canvas.drawRoundRect(RectF(card).apply { inset(gap, gap) }, r, r, paint)
        }
    }
}

