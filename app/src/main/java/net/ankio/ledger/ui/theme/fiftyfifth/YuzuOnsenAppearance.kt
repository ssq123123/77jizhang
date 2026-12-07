package net.ankio.ledger.ui.theme.fiftyfifth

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

internal object YuzuOnsenAppearance : NativeAppearance {
    override val id = "theme-55"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.YuzuOnsenTheme
    override val canvas = 0xfff4faf9.toInt()
    override val systemBar = 0xffd2eff0.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffdf7.toInt(), surfaceBorder = 0xffaccfcc.toInt(), shadowColor = 0x38436761,
        headerStart = 0xffcfedec.toInt(), headerEnd = 0xffffedcd.toInt(), bookWellBg = 0xffe7f4f2.toInt(),
        okBadgeBg = 0xff277157.toInt(), timerStart = 0xff73b9b2.toInt(), timerEnd = 0xff307b77.toInt(),
        ink = 0xff272823.toInt(), inkSecondary = 0xff465750.toInt(), muted = 0xff64716a.toInt(),
        divider = 0xffd7e6e1.toInt(), expenseInk = 0xffb34414.toInt(), incomeInk = 0xff216246.toInt(),
        collapsedPillBg = 0xffffebcf.toInt(), collapsedPillInk = 0xff8c490f.toInt(),
        collapsedIncomeBg = 0xffdaf1e2.toInt(), collapsedIncomeInk = 0xff226649.toInt(),
        selectedCatStart = 0xffd2771d.toInt(), selectedCatEnd = 0xffa4490f.toInt(), selectedCatInk = -1,
        wellBg = 0xffe8f2ef.toInt(), wellInk = 0xff365f57.toInt(), rippleColor = 0x29307771,
        bookSelectedBg = 0xffe0efeb.toInt(), bookSelectedInk = 0xff2d645a.toInt(), bookSelectedBorder = 0xff9fc7bb.toInt(),
        reimburseActiveBg = 0xffffead4.toInt(), reimburseActiveInk = 0xff90481a.toInt(), reimburseActiveBorder = 0xffe4b98a.toInt(),
        undoBg = 0xfff7e8d3.toInt(), undoInk = 0xff77512a.toInt()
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
            setPadding(dp(6), dp(3), dp(15), dp(3))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(p.headerStart, p.surface, p.headerEnd)).apply {
                cornerRadius = dp(23).toFloat()
                setStroke(dp(1), p.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(OnsenArt.bitmap(context, if (loading) "lens" else "installment"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(38), dp(34)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(p.ink)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(80)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.YuzuOnsenAlert))
}

internal object OnsenArt {
    const val CATEGORY_DIR = "web/themes/theme-55/assets/category-icons"
    private val cache = LruCache<String, Bitmap>(10)

    fun bitmap(context: Context, name: String): Bitmap =
        cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-55/assets/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { image -> cache.put(name, image) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val scale = size * .5f / maxOf(image.width, image.height)
        val w = image.width * scale
        val h = image.height * scale
        canvas.drawBitmap(image, null, RectF(cx - w, cy - h, cx + w, cy + h),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun watermark(context: Context, canvas: Canvas, rect: RectF, name: String) {
        val size = minOf(rect.width() * .31f, rect.height() * .71f)
        piece(context, canvas, name, rect.right - size * .64f, rect.centerY(), size, 74)
    }

    fun rim(canvas: Canvas, rect: RectF, radius: Float, dp: (Float) -> Float) {
        val edge = dp(2f)
        val rim = RectF(rect).apply { inset(edge, edge) }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0x9998c5c0.toInt()
            strokeWidth = dp(.75f)
        }
        canvas.drawRoundRect(rim, radius - edge, radius - edge, paint)
    }
}
