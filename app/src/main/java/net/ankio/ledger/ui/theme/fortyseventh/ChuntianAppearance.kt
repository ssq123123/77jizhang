package net.ankio.ledger.ui.theme.fortyseventh

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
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

internal object ChuntianAppearance : NativeAppearance {
    override val id = "theme-47"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.ChuntianCafeTheme
    override val canvas = 0xfff3f8f1.toInt()
    override val systemBar = 0xffb5d2bb.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffdf6.toInt(), surfaceBorder = 0xffc1d1bb.toInt(), shadowColor = 0x39465e48,
        headerStart = 0xffd1e6d5.toInt(), headerEnd = 0xffffedda.toInt(), bookWellBg = 0xfff4e6cb.toInt(),
        okBadgeBg = 0xff396c52.toInt(), timerStart = 0xfff4aa68.toInt(), timerEnd = 0xffc64c31.toInt(),
        ink = 0xff26382c.toInt(), inkSecondary = 0xff4c584a.toInt(), muted = 0xff616e60.toInt(),
        divider = 0xffdce4d7.toInt(), expenseInk = 0xffa53725.toInt(), incomeInk = 0xff2a674b.toInt(),
        collapsedPillBg = 0xffffe7d9.toInt(), collapsedPillInk = 0xff913b25.toInt(),
        collapsedIncomeBg = 0xffdceedd.toInt(), collapsedIncomeInk = 0xff285d43.toInt(),
        selectedCatStart = 0xff4f8970.toInt(), selectedCatEnd = 0xff306147.toInt(), selectedCatInk = Color.WHITE,
        wellBg = 0xffecf2e7.toInt(), wellInk = 0xff3f5946.toInt(), rippleColor = 0x304a8869,
        bookSelectedBg = 0xffffeed7.toInt(), bookSelectedInk = 0xff744a26.toInt(), bookSelectedBorder = 0xffd0b388.toInt(),
        reimburseActiveBg = 0xffd9eee9.toInt(), reimburseActiveInk = 0xff32634e.toInt(),
        reimburseActiveBorder = 0xffadceb9.toInt(), undoBg = 0xfff6e6d8.toInt(), undoInk = 0xff79452c.toInt(),
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette)

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        val p = capsulePalette
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(3), dp(15), dp(3))
            minimumHeight = dp(44)
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(p.headerStart, p.surface)).apply {
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), p.surfaceBorder)
            }
            addView(ImageView(context).apply {
                setImageBitmap(ChuntianArt.bitmap(context, if (loading) "tea-set" else "receipt"))
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(34), dp(32)))
            addView(TextView(context).apply {
                text = message
                setTextColor(p.ink)
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(86)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.ChuntianCafeAlert))
}

internal object ChuntianArt {
    const val CATEGORY_DIR = "web/themes/theme-47/assets/category-icons"
    private val cache = LruCache<String, Bitmap>(12)

    fun bitmap(context: Context, name: String): Bitmap =
        cache.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/theme-47/assets/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { art -> cache.put(name, art) }
        }

    fun piece(context: Context, canvas: Canvas, name: String, cx: Float, cy: Float, size: Float, opacity: Int = 255) {
        val art = bitmap(context, name)
        val scale = size / maxOf(art.width, art.height)
        val x = art.width * scale / 2f
        val y = art.height * scale / 2f
        canvas.drawBitmap(art, null, RectF(cx - x, cy - y, cx + x, cy + y),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = opacity })
    }

    fun backdrop(context: Context, canvas: Canvas, card: RectF, prop: String) {
        val size = minOf(card.width() * .38f, card.height() * .67f)
        piece(context, canvas, prop, card.right - size * .6f, card.bottom - size * .52f, size, 64)
        // The provider already clips to its rounded card. Reserve the top rim for the café's ceramic tiles.
        val height = card.height() * .043f
        val tile = height * 2.3f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        var x = card.left
        var i = 0
        while (x < card.right) {
            paint.color = if (i++ % 2 == 0) 0xffbad7be.toInt() else 0xffa7cbb7.toInt()
            canvas.drawRect(x, card.top, x + tile - height * .10f, card.top + height, paint)
            x += tile
        }
    }
}
