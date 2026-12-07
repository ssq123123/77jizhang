package net.ankio.ledger.ui.theme.zitancuriovault

import android.app.AlertDialog
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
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

internal object ZitanCurioVaultAppearance : NativeAppearance {
    override val id = "theme-zitan-curio-vault"
    override val isExtended = true
    override val isVipTheme = true
    override val canvas = 0xfff9f0e4.toInt()
    override val systemBar = 0xfff7eadd.toInt()
    override val darkSystemIcons = true
    override val windowStyle = R.style.ZitanCurioVaultTheme
    override val capsulePalette = InteractiveCapsulePalette(
        surface = 0xfffffbf4.toInt(), surfaceBorder = 0xffbb9866.toInt(), shadowColor = 0x443f261d,
        headerStart = 0xffeed7b4.toInt(), headerEnd = 0xfffffbef.toInt(), bookWellBg = 0xfff5e6d4.toInt(),
        okBadgeBg = 0xff326c55.toInt(), timerStart = 0xffcb9140.toInt(), timerEnd = 0xffac4029.toInt(),
        ink = 0xff31201c.toInt(), inkSecondary = 0xff66534b.toInt(), muted = 0xff786960.toInt(),
        divider = 0xffe4d3bf.toInt(), expenseInk = 0xffad3926.toInt(), incomeInk = 0xff296448.toInt(),
        collapsedPillBg = 0xfff9e7d8.toInt(), collapsedPillInk = 0xff8f2d21.toInt(),
        collapsedIncomeBg = 0xffe4efe4.toInt(), collapsedIncomeInk = 0xff295f47.toInt(),
        selectedCatStart = 0xff884635.toInt(), selectedCatEnd = 0xff502820.toInt(), selectedCatInk = -1,
        wellBg = 0xfff1e7db.toInt(), wellInk = 0xff56382e.toInt(), rippleColor = 0x306b392a,
        bookSelectedBg = 0xffe2eddf.toInt(), bookSelectedInk = 0xff35664c.toInt(), bookSelectedBorder = 0xff9db9a0.toInt(),
        reimburseActiveBg = 0xfff9e4d5.toInt(), reimburseActiveInk = 0xff95402f.toInt(), reimburseActiveBorder = 0xffd8ac85.toInt(),
        undoBg = 0xffecdfcd.toInt(), undoInk = 0xff674236.toInt(),
    )

    private fun Context.dp(n: Int) = (resources.displayMetrics.density * n).roundToInt()

    override fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String) =
        ThemeTwoPanel(context, title, subtitle, surface, capsulePalette).apply {
            val wood = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0xff704332.toInt(), 0xff49251f.toInt(), 0xff734331.toInt()))
            val gold = GradientDrawable().apply { setColor(capsulePalette.surfaceBorder) }
            val paper = GradientDrawable().apply { setColor(capsulePalette.surface) }
            // Only the rail and its gold fillet show. NativePanel keeps ownership of controls and insets.
            content.background = LayerDrawable(arrayOf(wood, gold, paper)).apply {
                setLayerInset(1, context.dp(3), 0, context.dp(3), 0)
                setLayerInset(2, context.dp(4), 0, context.dp(4), 0)
            }
        }

    override fun recognitionBanner(context: Context, message: String, loading: Boolean): View {
        val colors = capsulePalette
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = context.dp(46)
            setPadding(context.dp(6), context.dp(4), context.dp(13), context.dp(4))
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(colors.headerStart, colors.surface, colors.surface)).apply {
                cornerRadius = context.dp(12).toFloat()
                setStroke(context.dp(1), colors.surfaceBorder)
            }
            elevation = context.dp(3).toFloat()
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            // A finished recognition may still need review: neither branch is a posted seal.
            val ornament = if (loading) "services/installment" else "services/reimburse"
            addView(ImageView(context).apply {
                net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(context, "web/themes/$id/assets/$ornament.webp").use {
                    setImageBitmap(requireNotNull(BitmapFactory.decodeStream(it)))
                }
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }, LinearLayout.LayoutParams(context.dp(40), context.dp(35)))
            addView(TextView(context).apply {
                text = message
                textSize = 14f
                setTextColor(colors.ink)
                setTypeface(typeface, Typeface.BOLD)
                maxWidth = resources.displayMetrics.widthPixels - context.dp(84)
            }, LinearLayout.LayoutParams(-2, -2).apply { marginStart = context.dp(7) })
        }
    }

    override fun backupConfirmation(context: Context) =
        AlertDialog.Builder(ContextThemeWrapper(context, R.style.ZitanCurioVaultAlert))
}
