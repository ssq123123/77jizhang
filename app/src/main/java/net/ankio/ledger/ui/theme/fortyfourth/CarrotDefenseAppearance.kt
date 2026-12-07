package net.ankio.ledger.ui.theme.fortyfourth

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

internal object CarrotDefenseAppearance : NativeAppearance {
    override val id = "theme-44"
    override val isExtended = true
    override val isVipTheme = true
    override val canvas = 0xfff1f9fe.toInt()
    override val systemBar = 0xff68bffc.toInt()
    override val darkSystemIcons = true
    override val windowStyle = R.style.CarrotDefenseTheme
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffefa.toInt(), surfaceBorder = 0xffbcdbe5.toInt(), shadowColor = 0x3548757c,
        headerStart = 0xffd7efff.toInt(), headerEnd = 0xffffe8d5.toInt(), bookWellBg = 0xfffff0ca.toInt(),
        okBadgeBg = 0xff36764e.toInt(), timerStart = 0xffffa543.toInt(), timerEnd = 0xffd15326.toInt(),
        ink = 0xff2c302e.toInt(), inkSecondary = 0xff4e5654.toInt(), muted = 0xff63716e.toInt(),
        divider = 0xffe1e8e5.toInt(), expenseInk = 0xffaa3c22.toInt(), incomeInk = 0xff246845.toInt(),
        collapsedPillBg = 0xffffe6cf.toInt(), collapsedPillInk = 0xff883d1e.toInt(),
        collapsedIncomeBg = 0xffdff3e1.toInt(), collapsedIncomeInk = 0xff286646.toInt(),
        selectedCatStart = 0xffc95c28.toInt(), selectedCatEnd = 0xffa24022.toInt(), selectedCatInk = -1,
        wellBg = 0xffeaf4f7.toInt(), wellInk = 0xff315a70.toInt(), rippleColor = 0x35d8753a,
        bookSelectedBg = 0xffffefc8.toInt(), bookSelectedInk = 0xff764b18.toInt(), bookSelectedBorder = 0xffdfb968.toInt(),
        reimburseActiveBg = 0xffe0f4e4.toInt(), reimburseActiveInk = 0xff2c6548.toInt(),
        reimburseActiveBorder = 0xff9bceac.toInt(), undoBg = 0xffe4f2ff.toInt(), undoInk = 0xff315c7a.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.CarrotDefenseAlert))

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        val palette = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            elevation = dp(4).toFloat()
            setPadding(dp(6), dp(3), dp(16), dp(3))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(palette.headerStart, palette.surface, palette.headerEnd)).apply {
                cornerRadius = dp(24).toFloat()
                setStroke(dp(1), palette.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(CarrotArt.bitmap(context, if (loading) "abo" else "flag"))
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                scaleType = ImageView.ScaleType.FIT_CENTER
            }, LinearLayout.LayoutParams(dp(40), dp(36)))
            addView(TextView(context).apply {
                text = message
                setTextColor(palette.ink)
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(84)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }
}

internal object CarrotArt {
    const val CATEGORY_DIR = "web/themes/theme-44/assets/category-icons"
    private val cache = LruCache<String, Bitmap>(10)

    fun bitmap(context: Context, name: String): Bitmap = cache.get(name)
        ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-44/assets/objects/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { cache.put(name, it) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float, opacity: Int = 255) {
        val image = bitmap(context, name)
        val scale = size * .5f / maxOf(image.width, image.height)
        val w = image.width * scale
        val h = image.height * scale
        canvas.drawBitmap(image, null, RectF(cx - w, cy - h, cx + w, cy + h),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = opacity })
    }

    fun watermark(context: Context, canvas: Canvas, card: RectF, name: String) {
        val size = minOf(card.width() * .34f, card.height() * .74f)
        piece(context, canvas, name, card.right - size * .62f, card.centerY(), size, 56)
    }

    fun rim(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val edge = RectF(card).apply { inset(dp(1.3f), dp(1.3f)) }
        val r = (radius - dp(1.3f)).coerceAtLeast(0f)
        val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0xffc2ded6.toInt()
            strokeWidth = dp(1f)
        }
        canvas.drawRoundRect(edge, r, r, ink)
    }
}
