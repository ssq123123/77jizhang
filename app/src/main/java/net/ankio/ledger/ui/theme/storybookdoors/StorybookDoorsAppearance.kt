package net.ankio.ledger.ui.theme.storybookdoors

import android.app.AlertDialog
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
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

internal object StorybookDoorsAppearance : NativeAppearance {
    override val id = "theme-storybook-doors"
    override val isExtended = true
    override val isVipTheme = true
    override val windowStyle = R.style.StorybookDoorsTheme
    override val canvas = 0xfff5efe7.toInt()
    override val systemBar = 0xfffffaf3.toInt()
    override val darkSystemIcons = true
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffaf3.toInt(), surfaceBorder = 0xffc9a474.toInt(), shadowColor = 0x365b3a20,
        headerStart = 0xfff8e9c7.toInt(), headerEnd = 0xfff4f5dd.toInt(), bookWellBg = 0xfff8eddb.toInt(),
        okBadgeBg = 0xff237463.toInt(), timerStart = 0xffedb944.toInt(), timerEnd = 0xffdc7351.toInt(),
        ink = 0xff392c23.toInt(), inkSecondary = 0xff655043.toInt(), muted = 0xff78685a.toInt(),
        divider = 0xffe8d7bc.toInt(), expenseInk = 0xffaa462f.toInt(), incomeInk = 0xff206e59.toInt(),
        collapsedPillBg = 0xffffe6da.toInt(), collapsedPillInk = 0xff963d2c.toInt(),
        collapsedIncomeBg = 0xffdbefe5.toInt(), collapsedIncomeInk = 0xff1b6754.toInt(),
        selectedCatStart = 0xff428d7d.toInt(), selectedCatEnd = 0xff287465.toInt(), selectedCatInk = -1,
        wellBg = 0xfff4ecdf.toInt(), wellInk = 0xff5c4738.toInt(), rippleColor = 0x2b439981,
        bookSelectedBg = 0xffdcefe7.toInt(), bookSelectedInk = 0xff216554.toInt(), bookSelectedBorder = 0xff97bdae.toInt(),
        reimburseActiveBg = 0xffffead1.toInt(), reimburseActiveInk = 0xff8c5423.toInt(), reimburseActiveBorder = 0xffd9b181.toInt(),
        undoBg = 0xffeee6f3.toInt(), undoInk = 0xff654c76.toInt()
    )

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            content.setBackgroundResource(R.drawable.storybook_doors_panel_rail)
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        fun dp(value: Int) = (context.resources.displayMetrics.density * value).roundToInt()
        val palette = capsulePalette
        val artwork = if (loading) "gauge" else "ticket"
        return LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(44)
            setPadding(dp(6), dp(3), dp(15), dp(3))
            elevation = dp(4).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(palette.headerStart, palette.surface, palette.surface)).apply {
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), palette.surfaceBorder)
            }
            addView(ImageView(context).apply {
                net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/${StorybookDoorsAppearance.id}/assets/objects/$artwork.webp").use {
                    setImageBitmap(requireNotNull(BitmapFactory.decodeStream(it)))
                }
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(dp(36), dp(36)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(palette.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = context.resources.displayMetrics.widthPixels - dp(88)
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.END
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.StorybookDoorsAlert))
}
