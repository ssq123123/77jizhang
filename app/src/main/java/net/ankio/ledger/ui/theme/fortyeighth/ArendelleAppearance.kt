package net.ankio.ledger.ui.theme.fortyeighth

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

internal object ArendelleAppearance : NativeAppearance {
    override val id = "theme-48"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.ArendelleFjordTheme
    override val canvas = 0xfff3f5ff.toInt()
    override val systemBar = 0xffdae3ff.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffafbff.toInt(), surfaceBorder = 0xffb6cbed.toInt(), shadowColor = 0x38475586,
        headerStart = 0xffdee7fc.toInt(), headerEnd = 0xffefe8fc.toInt(), bookWellBg = 0xffe1ebfc.toInt(),
        okBadgeBg = 0xff355397.toInt(), timerStart = 0xff9ebff3.toInt(), timerEnd = 0xff4b70b1.toInt(),
        ink = 0xff20253a.toInt(), inkSecondary = 0xff42506b.toInt(), muted = 0xff58657d.toInt(),
        divider = 0xffdce5f3.toInt(), expenseInk = 0xffb63832.toInt(), incomeInk = 0xff1a6850.toInt(),
        collapsedPillBg = 0xffe7edff.toInt(), collapsedPillInk = 0xff304980.toInt(),
        collapsedIncomeBg = 0xffdff5ec.toInt(), collapsedIncomeInk = 0xff1a6850.toInt(),
        selectedCatStart = 0xff587fc7.toInt(), selectedCatEnd = 0xff355497.toInt(), selectedCatInk = -1,
        wellBg = 0xffe9eefb.toInt(), wellInk = 0xff3b537d.toInt(), rippleColor = 0x304676b2,
        bookSelectedBg = 0xffe6eeff.toInt(), bookSelectedInk = 0xff2d497d.toInt(), bookSelectedBorder = 0xffb0c8ed.toInt(),
        reimburseActiveBg = 0xffe6f3fa.toInt(), reimburseActiveInk = 0xff315980.toInt(),
        reimburseActiveBorder = 0xffaecfe5.toInt(), undoBg = 0xffefe9fc.toInt(), undoInk = 0xff584981.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (n * context.resources.displayMetrics.density).roundToInt()
        val colors = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(7), dp(4), dp(16), dp(4))
            minimumHeight = dp(44)
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(colors.headerStart, colors.surface, colors.headerEnd)).apply {
                cornerRadius = dp(13).toFloat()
                setStroke(dp(1), colors.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(ArendelleArt.bitmap(context, if (loading) "stats" else "plus"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(35), dp(35)))
            addView(TextView(context).apply {
                text = message
                setTextColor(colors.ink)
                setTypeface(typeface, Typeface.BOLD)
                textSize = 14f
                maxWidth = context.resources.displayMetrics.widthPixels - dp(85)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.ArendelleFjordAlert))
}

internal object ArendelleArt {
    const val CATEGORY_DIR = "web/themes/theme-48/assets/category-icons"
    private val cache = LruCache<String, Bitmap>(12)

    fun bitmap(context: Context, name: String): Bitmap =
        cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-48/assets/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { b -> cache.put(name, b) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val scale = size * .5f / maxOf(image.width, image.height)
        val w = image.width * scale
        val h = image.height * scale
        canvas.drawBitmap(image, null, RectF(cx-w, cy-h, cx+w, cy+h),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun watermark(context: Context, canvas: Canvas, card: RectF, name: String) {
        val size = minOf(card.width() * .32f, card.height() * .70f)
        piece(context, canvas, name, card.right - size * .61f, card.centerY(), size, 66)
    }

    fun crystalEdge(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        for ((inset, color) in listOf(2f to 0xfffbfdff.toInt(), 3.4f to 0xffbdcfec.toInt())) {
            val d = dp(inset)
            val l = card.left + d; val r = card.right - d; val t = card.top + d; val b = card.bottom - d
            val cut = minOf(radius * .85f, card.height() * .14f)
            val path = Path().apply {
                moveTo(l+cut,t); lineTo(r-cut,t); lineTo(r,t+cut); lineTo(r,b-cut)
                lineTo(r-cut,b); lineTo(l+cut,b); lineTo(l,b-cut); lineTo(l,t+cut); close()
            }
            p.color = color; p.strokeWidth = dp(if (inset == 2f) 1.5f else .8f)
            canvas.drawPath(path, p)
        }
    }
}
