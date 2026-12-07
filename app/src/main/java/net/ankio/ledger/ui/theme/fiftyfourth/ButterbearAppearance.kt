package net.ankio.ledger.ui.theme.fiftyfourth

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.DashPathEffect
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

internal object ButterbearAppearance : NativeAppearance {
    override val id = "theme-54"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.ButterbearBakeryTheme
    override val canvas = 0xfffff8e9.toInt()
    override val systemBar = 0xfff6ecd0.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffcf0.toInt(), surfaceBorder = 0xffd9cdad.toInt(), shadowColor = 0x365e4c2e,
        headerStart = 0xffdbe7bb.toInt(), headerEnd = 0xffffeccd.toInt(), bookWellBg = 0xffecf1d8.toInt(),
        okBadgeBg = 0xff637c38.toInt(), timerStart = 0xffa0b96f.toInt(), timerEnd = 0xff637d39.toInt(),
        ink = 0xff33281f.toInt(), inkSecondary = 0xff574b3e.toInt(), muted = 0xff756959.toInt(),
        divider = 0xffe6dcc6.toInt(), expenseInk = 0xffae4328.toInt(), incomeInk = 0xff42612c.toInt(),
        collapsedPillBg = 0xfffeecd4.toInt(), collapsedPillInk = 0xff924124.toInt(),
        collapsedIncomeBg = 0xffe1edcc.toInt(), collapsedIncomeInk = 0xff435d2e.toInt(),
        selectedCatStart = 0xff829951.toInt(), selectedCatEnd = 0xff576f35.toInt(), selectedCatInk = -1,
        wellBg = 0xfff2eedf.toInt(), wellInk = 0xff594d38.toInt(), rippleColor = 0x296b813e,
        bookSelectedBg = 0xffe8efd5.toInt(), bookSelectedInk = 0xff40562c.toInt(), bookSelectedBorder = 0xffb8c89a.toInt(),
        reimburseActiveBg = 0xffffe5d2.toInt(), reimburseActiveInk = 0xff94472c.toInt(), reimburseActiveBorder = 0xffe8bea0.toInt(),
        undoBg = 0xfff4ead4.toInt(), undoInk = 0xff77542b.toInt()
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
            setPadding(dp(5), dp(3), dp(14), dp(3))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(p.headerStart, p.surface, p.surface)).apply {
                cornerRadius = dp(24).toFloat()
                setStroke(dp(1), p.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(ButterbearArt.bitmap(context, if (loading) "bear" else "reimburse"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(40), dp(36)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(p.ink)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(83)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.ButterbearBakeryAlert))
}

internal object ButterbearArt {
    const val CATEGORY_DIR = "web/themes/theme-54/assets/category-icons"
    private val cache = LruCache<String, Bitmap>(10)

    fun bitmap(context: Context, name: String): Bitmap =
        cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-54/assets/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { image -> cache.put(name, image) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val half = size / 2
        canvas.drawBitmap(image, null, RectF(cx - half, cy - half, cx + half, cy + half),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun watermark(context: Context, canvas: Canvas, card: RectF, name: String) {
        val size = minOf(card.width() * .35f, card.height() * .76f)
        piece(context, canvas, name, card.right - size * .61f, card.centerY(), size, 70)
    }

    fun rim(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val tuck = dp(2.6f)
        val seam = RectF(card).apply { inset(tuck, tuck) }
        val r = (radius - tuck).coerceAtLeast(0f)
        canvas.drawRoundRect(seam, r, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0xbca7aa76.toInt()
            strokeWidth = dp(.85f)
            pathEffect = DashPathEffect(floatArrayOf(dp(3f), dp(2f)), 0f)
        })
    }
}
