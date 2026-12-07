package net.ankio.ledger.ui.theme.fortysixth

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

internal object KairoAppearance : NativeAppearance {
    override val id = "theme-46"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.KairoOnsenTheme
    override val canvas = 0xfff3f3e7.toInt()
    override val systemBar = 0xffffddcc.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbef.toInt(), surfaceBorder = 0xffb7aa89.toInt(), shadowColor = 0x37474131,
        headerStart = 0xffe5ebd5.toInt(), headerEnd = 0xfffbecd3.toInt(), bookWellBg = 0xffffedc1.toInt(),
        okBadgeBg = 0xff446649.toInt(), timerStart = 0xffe3a441.toInt(), timerEnd = 0xffa63d2e.toInt(),
        ink = 0xff302e28.toInt(), inkSecondary = 0xff514c41.toInt(), muted = 0xff706a5c.toInt(),
        divider = 0xffe0dac7.toInt(), expenseInk = 0xffa13e2b.toInt(), incomeInk = 0xff356345.toInt(),
        collapsedPillBg = 0xffffe7d5.toInt(), collapsedPillInk = 0xff833a29.toInt(),
        collapsedIncomeBg = 0xffe2efd9.toInt(), collapsedIncomeInk = 0xff355e41.toInt(),
        selectedCatStart = 0xff5c7851.toInt(), selectedCatEnd = 0xff3e5d43.toInt(), selectedCatInk = -1,
        wellBg = 0xffeeeedf.toInt(), wellInk = 0xff4e513e.toInt(), rippleColor = 0x30698752,
        bookSelectedBg = 0xffffedb8.toInt(), bookSelectedInk = 0xff684719.toInt(), bookSelectedBorder = 0xffccae73.toInt(),
        reimburseActiveBg = 0xffe6ebf3.toInt(), reimburseActiveInk = 0xff3e527b.toInt(),
        reimburseActiveBorder = 0xffb4c0d3.toInt(), undoBg = 0xfff6dfd2.toInt(), undoInk = 0xff87432f.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(9), dp(4), dp(15), dp(4))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerStart, capsulePalette.surface, capsulePalette.headerEnd)).apply {
                cornerRadius = dp(13).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(KairoArt.bitmap(context, if (loading) "kairo" else "reimburse"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(32), dp(32)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(78)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(7) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.KairoOnsenAlert))
}

internal object KairoArt {
    const val CATEGORY_DIR = "web/themes/theme-46/assets/category-icons"
    private val cache = LruCache<String, Bitmap>(12)

    fun bitmap(context: Context, name: String): Bitmap = cache.get(name) ?:
        net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-46/assets/objects/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { cache.put(name, it) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float, opacity: Int = 255) {
        val img = bitmap(context, name)
        val unit = size / (2f * maxOf(img.width, img.height))
        val w = unit * img.width
        val h = unit * img.height
        canvas.drawBitmap(img, null, RectF(cx - w, cy - h, cx + w, cy + h),
            Paint().apply { isFilterBitmap = false; alpha = opacity })
    }

    fun watermark(context: Context, canvas: Canvas, card: RectF, name: String) {
        val size = minOf(card.width() * .32f, card.height() * .64f)
        piece(context, canvas, name, card.right - size * .66f, card.centerY(), size, 61)
    }

    // Three short woven borders, not a bitmap background over the widget's real values.
    fun weave(canvas: Canvas, card: RectF, dp: (Float) -> Float) {
        val left = card.left + dp(16f)
        val right = card.right - dp(16f)
        if (right <= left) return
        val paint = Paint()
        val y = card.top + dp(3f)
        paint.color = 0xff738b61.toInt()
        canvas.drawRect(left, y, right, y + dp(1.3f), paint)
        paint.color = 0xffccc098.toInt()
        for (row in 0..1) {
            val yy = card.bottom - dp(3f + row * 1.7f)
            canvas.drawRect(left, yy, right, yy + dp(.7f), paint)
        }
    }
}

