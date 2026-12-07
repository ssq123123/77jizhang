package net.ankio.ledger.ui.theme.fortysecond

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

internal object NyankoAppearance : NativeAppearance {
    override val id = "theme-42"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.NyankoWashiTheme
    override val canvas = 0xfffcf9f1.toInt()
    override val systemBar = 0xffe4ead2.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffdf7.toInt(), surfaceBorder = 0xffd5d3c1.toInt(), shadowColor = 0x39545139,
        headerStart = 0xffe4ecd8.toInt(), headerEnd = 0xfffff3e2.toInt(), bookWellBg = 0xffe8eddf.toInt(),
        okBadgeBg = 0xff3f6849.toInt(), timerStart = 0xffd88153.toInt(), timerEnd = 0xffab442f.toInt(),
        ink = 0xff302c25.toInt(), inkSecondary = 0xff514c41.toInt(), muted = 0xff6c675b.toInt(),
        divider = 0xffe5e1d5.toInt(), expenseInk = 0xffa33f2f.toInt(), incomeInk = 0xff316346.toInt(),
        collapsedPillBg = 0xfff7e8dc.toInt(), collapsedPillInk = 0xff913c2c.toInt(),
        collapsedIncomeBg = 0xffdfebd9.toInt(), collapsedIncomeInk = 0xff315e44.toInt(),
        selectedCatStart = 0xffa45236.toInt(), selectedCatEnd = 0xff883c2c.toInt(), selectedCatInk = -1,
        wellBg = 0xfff1eee2.toInt(), wellInk = 0xff595642.toInt(), rippleColor = 0x3097a680,
        bookSelectedBg = 0xffe8eee0.toInt(), bookSelectedInk = 0xff3d5b44.toInt(), bookSelectedBorder = 0xffa3b596.toInt(),
        reimburseActiveBg = 0xffe3ebee.toInt(), reimburseActiveInk = 0xff395a70.toInt(),
        reimburseActiveBorder = 0xffa8bec7.toInt(), undoBg = 0xfff5e5d7.toInt(), undoInk = 0xff873e2e.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(7), dp(3), dp(17), dp(3))
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(
                capsulePalette.surface, canvas, 0xffe9ebda.toInt()
            )).apply { cornerRadius = dp(22).toFloat(); setStroke(dp(1), capsulePalette.surfaceBorder) }
            addView(ImageView(context).apply {
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                scaleType = ImageView.ScaleType.FIT_CENTER
                setImageBitmap(NyankoArt.bitmap(context, if (loading) "subscriptions" else "cat"))
            }, LinearLayout.LayoutParams(dp(37), dp(35)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
                maxWidth = context.resources.displayMetrics.widthPixels - dp(85)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.NyankoWashiAlert))
}

internal object NyankoArt {
    const val CATEGORY_DIR = "web/themes/theme-42/assets/category-icons"
    private val cache = LruCache<String, Bitmap>(10)

    fun bitmap(context: Context, name: String): Bitmap = cache.get(name)
        ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-42/assets/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { image -> cache.put(name, image) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, x: Float, y: Float, size: Float, opacity: Int = 255) {
        val image = bitmap(context, name)
        val scale = size / maxOf(image.width, image.height)
        val w = image.width * scale / 2f
        val h = image.height * scale / 2f
        canvas.drawBitmap(image, null, RectF(x - w, y - h, x + w, y + h),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = opacity })
    }

    fun vignette(context: Context, canvas: Canvas, bounds: RectF, name: String) {
        val size = minOf(bounds.width() * .36f, bounds.height() * .8f)
        piece(context, canvas, name, bounds.right - size * .65f, bounds.centerY(), size, 78)
    }

    fun glaze(canvas: Canvas, bounds: RectF, radius: Float, dp: (Float) -> Float) {
        val edge = dp(2.4f)
        val rim = RectF(bounds).apply { inset(edge, edge) }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; color = 0xbfd5d5bf.toInt(); strokeWidth = dp(1f)
        }
        canvas.drawRoundRect(rim, radius - edge, radius - edge, paint)
        rim.inset(dp(1f), dp(1f))
        paint.color = 0xdffffdf0.toInt()
        canvas.drawRoundRect(rim, radius - edge, radius - edge, paint)
    }
}
