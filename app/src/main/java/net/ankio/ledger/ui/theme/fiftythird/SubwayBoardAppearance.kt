package net.ankio.ledger.ui.theme.fiftythird

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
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

internal object SubwayBoardAppearance : NativeAppearance {
    override val id = "theme-53"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.SubwayBoardTheme
    override val canvas = 0xfff2f5fa.toInt()
    override val systemBar = 0xffc9e8ff.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffdfa.toInt(), surfaceBorder = 0xffbac9de.toInt(), shadowColor = 0x42344261,
        headerStart = 0xffffd5c3.toInt(), headerEnd = 0xffe0edff.toInt(), bookWellBg = 0xffe1edfc.toInt(),
        okBadgeBg = 0xff1f7654.toInt(), timerStart = 0xffffaa43.toInt(), timerEnd = 0xffe35035.toInt(),
        ink = 0xff202331.toInt(), inkSecondary = 0xff464857.toInt(), muted = 0xff616574.toInt(),
        divider = 0xffdce3ed.toInt(), expenseInk = 0xffb93225.toInt(), incomeInk = 0xff17664a.toInt(),
        collapsedPillBg = 0xffffe7db.toInt(), collapsedPillInk = 0xffa93427.toInt(),
        collapsedIncomeBg = 0xffdcefe4.toInt(), collapsedIncomeInk = 0xff17674a.toInt(),
        selectedCatStart = 0xff376fba.toInt(), selectedCatEnd = 0xff254f8e.toInt(), selectedCatInk = -1,
        wellBg = 0xffeaf0f9.toInt(), wellInk = 0xff2b4871.toInt(), rippleColor = 0x302869b9,
        bookSelectedBg = 0xffe1edff.toInt(), bookSelectedInk = 0xff254d8b.toInt(), bookSelectedBorder = 0xffa3bfdf.toInt(),
        reimburseActiveBg = 0xffffebe1.toInt(), reimburseActiveInk = 0xff9d342a.toInt(), reimburseActiveBorder = 0xffecb1a3.toInt(),
        undoBg = 0xffede6f9.toInt(), undoInk = 0xff644b8e.toInt()
    )
    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        val p = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            elevation = dp(4).toFloat()
            setPadding(dp(5), dp(4), dp(14), dp(4))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(p.headerStart, p.surface, p.headerEnd)).apply {
                cornerRadius = dp(19).toFloat()
                setStroke(dp(1), p.surfaceBorder)
            }
            addView(ImageView(context).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                setImageBitmap(SubwayBoardArt.bitmap(context, if (loading) "plus" else "receipt"))
            }, LinearLayout.LayoutParams(dp(40), dp(36)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(p.ink)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(88)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.SubwayBoardAlert))
}

internal object SubwayBoardArt {
    const val CATEGORY_DIR = "web/themes/theme-53/assets/category-icons"
    private val cache = LruCache<String, Bitmap>(10)

    fun bitmap(context: Context, name: String): Bitmap =
        cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-53/assets/objects/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { cache.put(name, it) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float, alpha: Int = 255) {
        val image = bitmap(context, name)
        val scale = size / maxOf(image.width, image.height)
        val w = image.width * scale / 2
        val h = image.height * scale / 2
        canvas.drawBitmap(image, null, RectF(cx - w, cy - h, cx + w, cy + h),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.alpha = alpha })
    }

    fun watermark(context: Context, canvas: Canvas, card: RectF, name: String) {
        val size = minOf(card.width() * .32f, card.height() * .7f)
        piece(context, canvas, name, card.right - size * .61f, card.centerY(), size, 55)
    }

    fun rim(canvas: Canvas, card: RectF, radius: Float, dp: (Float) -> Float) {
        val inset = dp(2f)
        val inner = RectF(card).apply { inset(inset, inset) }
        val r = (radius - inset).coerceAtLeast(0f)
        val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = dp(1f); color = 0xffdfa661.toInt() }
        canvas.drawRoundRect(inner, r, r, edge)
        // Coloured rail caps sit inside the deck edge and outside all provider hit areas.
        edge.strokeCap = Paint.Cap.ROUND
        edge.strokeWidth = dp(2f)
        val y = inner.bottom - dp(1f)
        val mid = inner.centerX()
        edge.color = 0xffe54a3a.toInt()
        canvas.drawLine(mid - dp(12f), y, mid - dp(2f), y, edge)
        edge.color = 0xff3476c7.toInt()
        canvas.drawLine(mid + dp(2f), y, mid + dp(12f), y, edge)
    }
}

