package net.ankio.ledger.ui.theme.fiftysixth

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

internal object WonkaAppearance : NativeAppearance {
    override val id = "theme-56"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.WonkaTicketTheme
    override val canvas = 0xfffffaf6.toInt()
    override val systemBar = 0xfff6dedf.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbf5.toInt(), surfaceBorder = 0xffcfaa70.toInt(), shadowColor = 0x46552c48,
        headerStart = 0xfff7e2b4.toInt(), headerEnd = 0xfff5dfea.toInt(), bookWellBg = 0xfff1d9e7.toInt(),
        okBadgeBg = 0xff803357.toInt(), timerStart = 0xffc56c86.toInt(), timerEnd = 0xff8b3056.toInt(),
        ink = 0xff38232c.toInt(), inkSecondary = 0xff614550.toInt(), muted = 0xff786371.toInt(),
        divider = 0xffe9d8d5.toInt(), expenseInk = 0xffa62646.toInt(), incomeInk = 0xff236347.toInt(),
        collapsedPillBg = 0xffffe5df.toInt(), collapsedPillInk = 0xff9a2c43.toInt(),
        collapsedIncomeBg = 0xffdef1e3.toInt(), collapsedIncomeInk = 0xff285e41.toInt(),
        selectedCatStart = 0xffa84569.toInt(), selectedCatEnd = 0xff70284e.toInt(), selectedCatInk = -1,
        wellBg = 0xfff4e8e8.toInt(), wellInk = 0xff68465b.toInt(), rippleColor = 0x27a53860,
        bookSelectedBg = 0xfff3e4f0.toInt(), bookSelectedInk = 0xff683652.toInt(), bookSelectedBorder = 0xffd4b1c6.toInt(),
        reimburseActiveBg = 0xffffe8d8.toInt(), reimburseActiveInk = 0xff944125.toInt(), reimburseActiveBorder = 0xffdcb390.toInt(),
        undoBg = 0xfff8e4d0.toInt(), undoInk = 0xff75502c.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (context.resources.displayMetrics.density * n).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(9), dp(4), dp(17), dp(4))
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(
                0xffffe2a8.toInt(), capsulePalette.surface, 0xfffae9ed.toInt()
            )).apply { cornerRadius = dp(22).toFloat(); setStroke(dp(1), capsulePalette.surfaceBorder) }
            addView(ImageView(context).apply {
                setImageBitmap(WonkaArt.objectBitmap(context, if (loading) "hero" else "reimburse"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(40), dp(34)))
            addView(TextView(context).apply {
                text = message
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                textSize = 14f
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
                maxWidth = context.resources.displayMetrics.widthPixels - dp(92)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.WonkaTicketAlert))
}

internal object WonkaArt {
    private const val ROOT = "web/themes/theme-56/assets/"
    const val CATEGORY_DIR = ROOT + "category-icons"
    private val cache = LruCache<String, Bitmap>(10)

    private fun image(context: Context, path: String): Bitmap =
        cache.get(path) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, ROOT + path + ".webp").use { input ->
            requireNotNull(BitmapFactory.decodeStream(input)).also { cache.put(path, it) }
        }

    fun objectBitmap(context: Context, name: String): Bitmap = image(context, "objects/" + name)

    fun piece(context: Context, canvas: Canvas, name: String, x: Float, y: Float, size: Float, alpha: Int = 255) {
        val obj = objectBitmap(context, name)
        val scale = .5f * size / maxOf(obj.width, obj.height)
        val dx = scale * obj.width
        val dy = scale * obj.height
        canvas.drawBitmap(obj, null, RectF(x - dx, y - dy, x + dx, y + dy),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun paper(context: Context, canvas: Canvas, rect: RectF, prop: String) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = 160 }
        canvas.drawBitmap(image(context, "gold-ticket"), null, rect, paint)
        val size = minOf(rect.width() * .31f, rect.height() * .68f)
        piece(context, canvas, prop, rect.right - size * .62f, rect.centerY(), size, 42)
    }
}
