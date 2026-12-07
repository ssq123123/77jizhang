package net.ankio.ledger.ui.theme.elixirvault

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.LruCache
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import kotlin.math.roundToInt
import net.ankio.ledger.R
import net.ankio.ledger.capture.InteractiveCapsulePalette
import net.ankio.ledger.ui.theme.NativeAppearance
import net.ankio.ledger.ui.theme.NativePanelId
import net.ankio.ledger.ui.theme.second.ThemeTwoPanel

internal object ElixirVaultAppearance : NativeAppearance {
    override val id = "theme-elixir-vault"
    override val isExtended = true
    override val isVipTheme = true
    override val canvas = 0xffa0ba48.toInt()
    override val systemBar = 0xfffff1d5.toInt()
    override val darkSystemIcons = true
    override val windowStyle = R.style.ElixirVaultTheme
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffff5df.toInt(), surfaceBorder = 0xffbd8a42.toInt(), shadowColor = 0x45442c11,
        headerStart = 0xfffbd298.toInt(), headerEnd = 0xfffff0cd.toInt(), bookWellBg = 0xffeee2c6.toInt(),
        okBadgeBg = 0xff387331.toInt(), timerStart = 0xffaa52d7.toInt(), timerEnd = 0xff663399.toInt(),
        ink = 0xff312013.toInt(), inkSecondary = 0xff58412d.toInt(), muted = 0xff725c47.toInt(),
        divider = 0xffe3cba4.toInt(), expenseInk = 0xffa53617.toInt(), incomeInk = 0xff256531.toInt(),
        collapsedPillBg = 0xffffe3ca.toInt(), collapsedPillInk = 0xff943619.toInt(),
        collapsedIncomeBg = 0xffddf1c8.toInt(), collapsedIncomeInk = 0xff2c6123.toInt(),
        selectedCatStart = 0xff8d47c4.toInt(), selectedCatEnd = 0xff603298.toInt(), selectedCatInk = -1,
        wellBg = 0xfff6e9d0.toInt(), wellInk = 0xff603e29.toInt(), rippleColor = 0x2e884fb9,
        bookSelectedBg = 0xffe9ddf9.toInt(), bookSelectedInk = 0xff5e3090.toInt(), bookSelectedBorder = 0xffb195ce.toInt(),
        reimburseActiveBg = 0xffe4edf9.toInt(), reimburseActiveInk = 0xff285786.toInt(), reimburseActiveBorder = 0xff94b2d7.toInt(),
        undoBg = 0xfff6dfad.toInt(), undoInk = 0xff70431b.toInt()
    )
    private val images = LruCache<String, Bitmap>(10)

    private fun art(context: Context, name: String): Bitmap =
        images.get(name) ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { image -> images.put(name, image) }
        }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            val mark = when (surface) {
                NativePanelId.PRIVACY -> "privacy-lock"
                NativePanelId.CSV_IMPORT -> "import"
                NativePanelId.WECHAT_RECOGNITION, NativePanelId.SHAKE_STATUS, NativePanelId.DISABLE_RECOGNITION -> "recognition"
                NativePanelId.ABOUT, NativePanelId.LICENSES -> "almanac"
                NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS, NativePanelId.OFFLINE_NOTICE -> "rules"
            }
            val bitmap = art(context, mark)
            val size = 70f * context.resources.displayMetrics.density
            content.background = object : Drawable() {
                private val ink = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = 25 }
                private val rect = RectF()
                override fun draw(canvas: Canvas) {
                    val scale = minOf(size, bounds.width().toFloat(), bounds.height().toFloat()) / maxOf(bitmap.width, bitmap.height)
                    rect.set(bounds.right - bitmap.width * scale, bounds.top.toFloat(), bounds.right.toFloat(), bounds.top + bitmap.height * scale)
                    canvas.drawBitmap(bitmap, null, rect, ink)
                }
                override fun setAlpha(alpha: Int) { ink.alpha = alpha; invalidateSelf() }
                override fun setColorFilter(colorFilter: ColorFilter?) { ink.colorFilter = colorFilter; invalidateSelf() }
                @Deprecated("Legacy drawable contract") override fun getOpacity() = PixelFormat.TRANSLUCENT
            }
            // Audition only in the App's existing recognition diagnostics panel.
            // Opening a theme, scanning a receipt and saving a bill are silent.
            if (surface == NativePanelId.SHAKE_STATUS) {
                action("试听金币声") {
                    VaultReceiptSound.audition(context)?.let {
                        Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            setPadding(dp(7), dp(3), dp(14), dp(4))
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(capsulePalette.surface, capsulePalette.headerStart)).apply {
                cornerRadius = dp(15).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            addView(ImageView(context).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                setImageBitmap(art(context, if (loading) "recognition" else "receipt"))
            }, LinearLayout.LayoutParams(dp(38), dp(35)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(capsulePalette.ink)
                maxLines = 2
                maxWidth = context.resources.displayMetrics.widthPixels - dp(80)
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.ElixirVaultAlert))
}
