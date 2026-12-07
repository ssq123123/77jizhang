package net.ankio.ledger.ui.theme.fiftysecond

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

internal object ShohokuAppearance : NativeAppearance {
    override val id = "theme-52"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.ShohokuCourtTheme
    override val canvas = 0xfffaf9f4.toInt()
    override val systemBar = 0xffedf4f3.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffdf6.toInt(), surfaceBorder = 0xffcebca8.toInt(), shadowColor = 0x38382d26,
        headerStart = 0xffffedde.toInt(), headerEnd = 0xfffaf8ed.toInt(), bookWellBg = 0xfff7ecdb.toInt(),
        okBadgeBg = 0xff286344.toInt(), timerStart = 0xffeb7944.toInt(), timerEnd = 0xffbd392c.toInt(),
        ink = 0xff262724.toInt(), inkSecondary = 0xff494943.toInt(), muted = 0xff68665e.toInt(),
        divider = 0xffddd7cb.toInt(), expenseInk = 0xffb13729.toInt(), incomeInk = 0xff205e44.toInt(),
        collapsedPillBg = 0xffffede3.toInt(), collapsedPillInk = 0xffa43629.toInt(),
        collapsedIncomeBg = 0xffdeeee3.toInt(), collapsedIncomeInk = 0xff245d42.toInt(),
        selectedCatStart = 0xffce4b37.toInt(), selectedCatEnd = 0xffad3026.toInt(), selectedCatInk = -1,
        wellBg = 0xfff0eee7.toInt(), wellInk = 0xff4e4c43.toInt(), rippleColor = 0x30ba4433,
        bookSelectedBg = 0xffffece2.toInt(), bookSelectedInk = 0xffa6382a.toInt(), bookSelectedBorder = 0xffdba592.toInt(),
        reimburseActiveBg = 0xffe2eee4.toInt(), reimburseActiveInk = 0xff2a6049.toInt(),
        reimburseActiveBorder = 0xffadccb7.toInt(), undoBg = 0xffe5edf0.toInt(), undoInk = 0xff346173.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.ShohokuCourtAlert))

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (n * context.resources.displayMetrics.density).roundToInt()
        val palette = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            elevation = dp(4).toFloat()
            setPadding(dp(9), dp(3), dp(15), dp(3))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(palette.headerStart, palette.surface, palette.surface)).apply {
                cornerRadius = dp(15).toFloat()
                setStroke(dp(1), palette.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(ShohokuArt.bitmap(context, if (loading) "whistle" else "reimburse"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(36), dp(34)))
            addView(TextView(context).apply {
                text = message
                setTextColor(palette.ink)
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(90)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(7) })
        }
    }
}

internal object ShohokuArt {
    private const val ROOT = "web/themes/theme-52/assets"
    const val CATEGORY_DIR = "$ROOT/category-icons"
    private val cache = LruCache<String, Bitmap>(12)

    fun bitmap(context: Context, name: String): Bitmap =
        cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "$ROOT/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { image -> cache.put(name, image) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float, alpha: Int = 255) {
        val img = bitmap(context, name)
        val k = size / maxOf(img.width, img.height)
        val w = img.width * k / 2
        val h = img.height * k / 2
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha }
        canvas.drawBitmap(img, null, RectF(cx - w, cy - h, cx + w, cy + h), paint)
    }

    fun watermark(context: Context, canvas: Canvas, card: RectF, name: String) {
        val size = minOf(card.width() * .30f, card.height() * .68f)
        piece(context, canvas, name, card.right - size * .63f, card.centerY(), size, 73)
    }

    fun binding(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        for ((distance, color) in listOf(1.7f to 0xffc44838.toInt(), 3.5f to 0xff393b34.toInt())) {
            val d = dp(distance)
            val rim = RectF(card).apply { inset(d, d) }
            paint.color = color
            paint.strokeWidth = dp(if (distance < 2f) 1.35f else .7f)
            canvas.drawRoundRect(rim, (radius - d).coerceAtLeast(0f), (radius - d).coerceAtLeast(0f), paint)
        }
    }
}
