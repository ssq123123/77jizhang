package net.ankio.ledger.ui.theme.fortyfifth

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

internal object BrickVaultAppearance : NativeAppearance {
    override val id = "theme-45"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.BrickVaultTheme
    override val canvas = 0xfff7f1eb.toInt()
    override val systemBar = 0xfff6efe9.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffcf9.toInt(), surfaceBorder = 0xffd6c6b9.toInt(), shadowColor = 0x38594232,
        headerStart = 0xffffead2.toInt(), headerEnd = 0xfff3e6fa.toInt(), bookWellBg = 0xffffedbf.toInt(),
        okBadgeBg = 0xff246e43.toInt(), timerStart = 0xffffbd46.toInt(), timerEnd = 0xffdb531e.toInt(),
        ink = 0xff241d1a.toInt(), inkSecondary = 0xff514740.toInt(), muted = 0xff70635b.toInt(),
        divider = 0xffe9dfd5.toInt(), expenseInk = 0xffb1351c.toInt(), incomeInk = 0xff176139.toInt(),
        collapsedPillBg = 0xffffe8d8.toInt(), collapsedPillInk = 0xff9f301a.toInt(),
        collapsedIncomeBg = 0xffdff2dc.toInt(), collapsedIncomeInk = 0xff176139.toInt(),
        selectedCatStart = 0xff8e57b5.toInt(), selectedCatEnd = 0xff603183.toInt(), selectedCatInk = -1,
        wellBg = 0xfff3ebe3.toInt(), wellInk = 0xff514740.toInt(), rippleColor = 0x35774497,
        bookSelectedBg = 0xffffedbf.toInt(), bookSelectedInk = 0xff70501b.toInt(), bookSelectedBorder = 0xffdfb55c.toInt(),
        reimburseActiveBg = 0xffe0effb.toInt(), reimburseActiveInk = 0xff245883.toInt(),
        reimburseActiveBorder = 0xffabc9df.toInt(), undoBg = 0xffefe3fa.toInt(), undoInk = 0xff603680.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (context.resources.displayMetrics.density * n).roundToInt()
        val palette = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(6), dp(4), dp(15), dp(4))
            minimumHeight = dp(44)
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(-1, palette.surface, 0xffede3db.toInt())).apply {
                cornerRadius = dp(13).toFloat()
                setStroke(dp(1), palette.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(BrickVaultArt.bitmap(context, if (loading) "camera" else "check"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(36), dp(32)))
            addView(TextView(context).apply {
                text = message
                setTextColor(palette.ink)
                setTypeface(typeface, Typeface.BOLD)
                textSize = 14f
                maxWidth = context.resources.displayMetrics.widthPixels - dp(86)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.BrickVaultAlert))
}

internal object BrickVaultArt {
    const val CATEGORY_DIR = "web/themes/theme-45/assets/category-icons"
    private val cache = LruCache<String, Bitmap>(10)
    fun bitmap(context: Context, name: String): Bitmap =
        cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-45/assets/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { image -> cache.put(name, image) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, x: Float, y: Float, size: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val scale = size / maxOf(image.width, image.height)
        val w = image.width * scale * .5f
        val h = image.height * scale * .5f
        canvas.drawBitmap(image, null, RectF(x - w, y - h, x + w, y + h),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun watermark(context: Context, canvas: Canvas, rect: RectF, name: String) {
        val size = minOf(rect.width() * .32f, rect.height() * .76f)
        piece(context, canvas, name, rect.right - size * .69f, rect.centerY(), size, 79)
    }

    fun studs(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val edge = RectF(card).apply { inset(dp(1.3f), dp(1.3f)) }
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(1f)
        paint.color = 0xffd9ccbf.toInt()
        canvas.drawRoundRect(edge, radius, radius, paint)
        paint.style = Paint.Style.FILL
        val y = edge.bottom - dp(4.2f)
        val r = dp(2.2f)
        var x = edge.left + radius
        while (x < edge.right - radius) {
            paint.color = 0xffd3c6ba.toInt()
            canvas.drawOval(x - r, y - r * .62f, x + r, y + r, paint)
            paint.color = 0xfffffcf8.toInt()
            canvas.drawOval(x - r, y - r, x + r, y + r * .48f, paint)
            x += dp(9f)
        }
    }
}
