package net.ankio.ledger.ui.theme.tutupocket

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
import kotlin.math.roundToInt
import net.ankio.ledger.R
import net.ankio.ledger.capture.InteractiveCapsulePalette
import net.ankio.ledger.ui.theme.NativeAppearance
import net.ankio.ledger.ui.theme.NativePanelId
import net.ankio.ledger.ui.theme.second.ThemeTwoPanel

internal object TutuPocketAppearance : NativeAppearance {
    override val id = "theme-tutu-pocket-jar"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.TutuPocketAppTheme
    override val canvas = 0xfff8f3e7.toInt()
    override val systemBar = 0xffc1e3e9.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbef.toInt(), surfaceBorder = 0xffcbbfa2.toInt(), shadowColor = 0x3c756342,
        headerStart = 0xffdeeee1.toInt(), headerEnd = 0xfffff2cc.toInt(), bookWellBg = 0xffeef1de.toInt(),
        okBadgeBg = 0xff37754c.toInt(), timerStart = 0xffedb54c.toInt(), timerEnd = 0xffce5834.toInt(),
        ink = 0xff342b24.toInt(), inkSecondary = 0xff5c5046.toInt(), muted = 0xff71675a.toInt(),
        divider = 0xffded3b9.toInt(), expenseInk = 0xffae3d23.toInt(), incomeInk = 0xff306442.toInt(),
        collapsedPillBg = 0xffffe4cf.toInt(), collapsedPillInk = 0xff98351e.toInt(),
        collapsedIncomeBg = 0xffdfefd9.toInt(), collapsedIncomeInk = 0xff29623e.toInt(),
        selectedCatStart = 0xff468057.toInt(), selectedCatEnd = 0xff326b48.toInt(), selectedCatInk = -1,
        wellBg = 0xfff5efdf.toInt(), wellInk = 0xff594b3d.toInt(), rippleColor = 0x2b659b7c,
        bookSelectedBg = 0xffdceedd.toInt(), bookSelectedInk = 0xff306846.toInt(), bookSelectedBorder = 0xff9ebca0.toInt(),
        reimburseActiveBg = 0xffffe5ce.toInt(), reimburseActiveInk = 0xffa03a21.toInt(), reimburseActiveBorder = 0xffdfad8b.toInt(),
        undoBg = 0xffe3edf0.toInt(), undoInk = 0xff315e72.toInt(),
    )

    private val pieces = LruCache<String, Bitmap>(10)
    private fun piece(context: Context, name: String): Bitmap = pieces.get(name)
        ?: net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/objects/$name.webp").use { stream ->
            requireNotNull(BitmapFactory.decodeStream(stream)).also { pieces.put(name, it) }
        }

    private fun sticker(context: Context, name: String) = ImageView(context).apply {
        setImageBitmap(piece(context, name))
        scaleType = ImageView.ScaleType.FIT_CENTER
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            if (title.isNotEmpty()) {
                val mark = when (surface) {
                    NativePanelId.PRIVACY -> "privacy-lock"
                    NativePanelId.CSV_IMPORT -> "bill-desk"
                    NativePanelId.WECHAT_RECOGNITION -> "reimburse"
                    NativePanelId.DISABLE_RECOGNITION -> "widget-voice"
                    NativePanelId.SHAKE_STATUS -> "pencil-pouch"
                    NativePanelId.OFFLINE_NOTICE -> "garden-house"
                    NativePanelId.DEBUG_CONNECTION, NativePanelId.DIAGNOSTICS -> "detective"
                    NativePanelId.ABOUT -> "widget-mark"
                    NativePanelId.LICENSES -> "notebook"
                }
                val header = requireNotNull(content.rootView.findViewWithTag<LinearLayout>("mint-heading"))
                header.addView(sticker(context, mark), 0, LinearLayout.LayoutParams(dp(38), dp(34)).apply {
                    marginEnd = dp(6)
                })
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(n: Int) = (context.resources.displayMetrics.density * n).roundToInt()
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPaddingRelative(dp(6), dp(4), dp(14), dp(4))
            elevation = dp(3).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(capsulePalette.headerStart, capsulePalette.surface, capsulePalette.surface)).apply {
                cornerRadius = dp(16).toFloat()
                setStroke(dp(1), capsulePalette.surfaceBorder)
            }
            addView(sticker(context, if (loading) "detective" else "stamp"), LinearLayout.LayoutParams(dp(38), dp(35)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(capsulePalette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = resources.displayMetrics.widthPixels - dp(83)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(5) })
        }
    }

    override fun backupConfirmation(context: Context): AlertDialog.Builder =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.TutuPocketAlert))
            .setIcon(BitmapDrawable(context.resources, piece(context, "notebook")))
}
