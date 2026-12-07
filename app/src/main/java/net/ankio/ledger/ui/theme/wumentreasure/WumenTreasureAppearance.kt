package net.ankio.ledger.ui.theme.wumentreasure

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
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

internal object WumenTreasureAppearance : NativeAppearance {
    override val id = "theme-wumen-treasure-basin"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.WumenTreasureTheme
    override val canvas = 0xfffbf3e8.toInt()
    override val systemBar = 0xfff8f0e5.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffaf1.toInt(), surfaceBorder = 0xffc9b99e.toInt(), shadowColor = 0x303c342b,
        headerStart = 0xfff7ecda.toInt(), headerEnd = 0xffedeedc.toInt(), bookWellBg = 0xfff5eddf.toInt(),
        okBadgeBg = 0xff396953.toInt(), timerStart = 0xffbd8245.toInt(), timerEnd = 0xffad462b.toInt(),
        ink = 0xff302c24.toInt(), inkSecondary = 0xff575044.toInt(), muted = 0xff6d6254.toInt(),
        divider = 0xffe3d6c2.toInt(), expenseInk = 0xffa03d28.toInt(), incomeInk = 0xff35664e.toInt(),
        collapsedPillBg = 0xfff4e4d4.toInt(), collapsedPillInk = 0xff853722.toInt(),
        collapsedIncomeBg = 0xffe1ebdf.toInt(), collapsedIncomeInk = 0xff315f4d.toInt(),
        selectedCatStart = 0xffb95332.toInt(), selectedCatEnd = 0xff9b3c27.toInt(), selectedCatInk = -1,
        wellBg = 0xfff2eadd.toInt(), wellInk = 0xff595246.toInt(), rippleColor = 0x2a835339,
        bookSelectedBg = 0xffe3ebdf.toInt(), bookSelectedInk = 0xff345e4d.toInt(), bookSelectedBorder = 0xffa4b9a3.toInt(),
        reimburseActiveBg = 0xfff7e4d4.toInt(), reimburseActiveInk = 0xff8d3926.toInt(), reimburseActiveBorder = 0xffcea98f.toInt(),
        undoBg = 0xffebe9dc.toInt(), undoInk = 0xff505846.toInt(),
    )

    private val pictures = LruCache<String, Bitmap>(10)

    private fun picture(context: Context, name: String): Bitmap = pictures.get(name)
        ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/objects/$name.webp").use {
            requireNotNull(BitmapFactory.decodeStream(it)).also { image -> pictures.put(name, image) }
        }

    private fun vignette(context: Context, name: String) = ImageView(context).apply {
        setImageBitmap(picture(context, name))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val name = when (surface) {
                    NativePanelId.PRIVACY -> "privacy-lock"
                    NativePanelId.CSV_IMPORT -> "reimburse"
                    NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "gear"
                    NativePanelId.WECHAT_RECOGNITION, NativePanelId.DISABLE_RECOGNITION -> "yan"
                    NativePanelId.SHAKE_STATUS -> "widget-voice"
                    NativePanelId.ABOUT, NativePanelId.LICENSES -> "books"
                    NativePanelId.OFFLINE_NOTICE -> "journal"
                }
                val heading = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                heading.addView(vignette(context, name), 0, LinearLayout.LayoutParams(dp(38), dp(38)).apply { marginEnd = dp(8) })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (context.resources.displayMetrics.density * value).roundToInt()
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            minimumHeight = dp(46)
            setPadding(dp(7), dp(4), dp(14), dp(4))
            elevation = dp(2).toFloat()
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerStart, capsulePalette.surface, capsulePalette.headerEnd)).apply {
                cornerRadius = dp(13).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            addView(vignette(context, if (loading) "yan" else "reimburse"), LinearLayout.LayoutParams(dp(44), dp(37)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                setTextColor(capsulePalette.ink)
                maxLines = 2
                maxWidth = context.resources.displayMetrics.widthPixels - dp(88)
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.WumenTreasureAlert))
            .setIcon(BitmapDrawable(context.resources, picture(context, "books")))
}
