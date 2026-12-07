package net.ankio.ledger.ui.theme.nadoutongtravel

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.GradientDrawable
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

internal object NadoutongTravelAppearance : NativeAppearance {
    override val id = "theme-nadoutong-travel"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.NadoutongTravelTheme
    override val canvas = 0xfff7f6ef.toInt()
    override val systemBar = 0xffc8e3ed.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbef.toInt(), surfaceBorder = 0xff9bae99.toInt(), shadowColor = 0x34405542,
        headerStart = 0xffdae6d6.toInt(), headerEnd = 0xfff8f4e4.toInt(), bookWellBg = 0xffe7eddf.toInt(),
        okBadgeBg = 0xff346d50.toInt(), timerStart = 0xffedb06f.toInt(), timerEnd = 0xffbb5234.toInt(),
        ink = 0xff292c28.toInt(), inkSecondary = 0xff4f564c.toInt(), muted = 0xff626d60.toInt(),
        divider = 0xffd6dccb.toInt(), expenseInk = 0xffa43827.toInt(), incomeInk = 0xff285e45.toInt(),
        collapsedPillBg = 0xfff8e4d6.toInt(), collapsedPillInk = 0xff963c2b.toInt(),
        collapsedIncomeBg = 0xffdfecdc.toInt(), collapsedIncomeInk = 0xff285d45.toInt(),
        selectedCatStart = 0xff4d8067.toInt(), selectedCatEnd = 0xff2e5f4a.toInt(), selectedCatInk = -1,
        wellBg = 0xffeeefe4.toInt(), wellInk = 0xff4e584b.toInt(), rippleColor = 0x29356a52,
        bookSelectedBg = 0xffe1ecdc.toInt(), bookSelectedInk = 0xff295b43.toInt(), bookSelectedBorder = 0xffa8bea6.toInt(),
        reimburseActiveBg = 0xfff9e6d9.toInt(), reimburseActiveInk = 0xff983c2d.toInt(), reimburseActiveBorder = 0xffdbb19b.toInt(),
        undoBg = 0xffe9e6d5.toInt(), undoInk = 0xff62583b.toInt(),
    )

    private val images = LruCache<String, Bitmap>(12)
    private fun bitmap(context: Context, name: String): Bitmap = images.get(name)
        ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/objects/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { images.put(name, it) }
        }

    private fun piece(context: Context, name: String) = ImageView(context).apply {
        setImageBitmap(bitmap(context, name))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val art = when (surface) {
                    NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "gear"
                    NativePanelId.CSV_IMPORT -> "stubs"
                    NativePanelId.DISABLE_RECOGNITION, NativePanelId.WECHAT_RECOGNITION -> "camera"
                    NativePanelId.SHAKE_STATUS, NativePanelId.OFFLINE_NOTICE -> "widget-voice"
                    NativePanelId.PRIVACY -> "privacy-lock"
                    NativePanelId.ABOUT -> "widget-mark"
                    NativePanelId.LICENSES -> "pen-folio"
                }
                val heading = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                heading.addView(piece(context, art), 0, LinearLayout.LayoutParams(dp(36), dp(33)).apply { marginEnd = dp(7) })
            }
            if (surface == NativePanelId.SHAKE_STATUS) {
                action("试听落章声") {
                    NadoutongTravelStamp.audition(context)?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
                }
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (context.resources.displayMetrics.density * value).roundToInt()
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(7), dp(4), dp(14), dp(4))
            elevation = dp(3).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerStart, capsulePalette.surface, capsulePalette.headerEnd)).apply {
                cornerRadius = dp(12).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            addView(piece(context, if (loading) "camera" else "seal"), LinearLayout.LayoutParams(dp(37), dp(34)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = resources.displayMetrics.widthPixels - dp(84)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.NadoutongTravelAlert))
            .setIcon(BitmapDrawable(context.resources, bitmap(context, "dispatch")))
}

