package net.ankio.ledger

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.view.ContextThemeWrapper
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RemoteViews
import android.widget.TextView
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import net.ankio.ledger.ui.theme.AppAppearance
import net.ankio.ledger.ui.theme.NativePanelId
import net.ankio.ledger.ui.theme.arlessunflowers.ArlesSunflowersAppearance
import net.ankio.ledger.ui.theme.arlessunflowers.ArlesSunflowersArt
import net.ankio.ledger.ui.widget.BudgetAppWidgetProvider
import net.ankio.ledger.ui.widget.CompactRecordAppWidgetProvider
import net.ankio.ledger.ui.widget.QuickTapAppWidgetProvider
import net.ankio.ledger.ui.widget.WidgetSharedSupport
import net.ankio.ledger.ui.widget.WidgetSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ArlesSunflowersSurfacesTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val app: Context get() = runner.targetContext

    @Test fun packagedArtAndNativePanelsMatchTheRegisteredAppearance() {
        val theme = ArlesSunflowersAppearance
        assertTrue(AppAppearance.isVipRequired(theme.id))
        assertEquals(theme.id, WidgetSkin.fromId("arles_sunflowers").themePack)
        val categories = requireNotNull(app.assets.list(ArlesSunflowersArt.CATEGORY_DIR)).filter { it.endsWith(".png") }
        assertEquals(128, categories.size)
        for (path in categories.map { ArlesSunflowersArt.CATEGORY_DIR + "/" + it } +
            listOf("widget-mark", "widget-add", "widget-voice", "privacy-lock").map { "web/themes/${theme.id}/assets/objects/$it.webp" }) {
            app.assets.open(path).use { assertNotNull(path, BitmapFactory.decodeStream(it)) }
        }
        runner.runOnMainSync {
            val context = ContextThemeWrapper(app, theme.windowStyle)
            for (id in NativePanelId.entries) {
                val panel = theme.panel(context, id, "账本", "")
                assertEquals(theme.capsulePalette.ink, panel.ink)
                val header = requireNotNull(panel.dialog.window).decorView.findViewWithTag<LinearLayout>("mint-heading")
                if (id != NativePanelId.WECHAT_RECOGNITION) assertTrue((header.getChildAt(0) as ImageView).drawable != null)
            }
            for (busy in listOf(true, false)) {
                val label = if (busy) "正在识别" else "待确认"
                val banner = theme.recognitionBanner(context, label, busy) as LinearLayout
                assertEquals(label, (banner.getChildAt(1) as TextView).text.toString())
                assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_NO, banner.getChildAt(0).importantForAccessibility)
            }
        }
    }

    @Test fun selectedWidgetsRenderWithTheirRealLedgerAndKeepActions() {
        // Never select a VIP theme, seed transactions, or override a saved widget preference in a test.
        assumeTrue(AppAppearance.current(app) === ArlesSunflowersAppearance)
        assumeTrue(WidgetSharedSupport.effectiveSkin(app).id == "arles_sunflowers")
        fun check(views: RemoteViews, artwork: Int, action: Int) = runner.runOnMainSync {
            val view = views.apply(app, FrameLayout(app))
            val image = view.findViewById<ImageView>(artwork).drawable as BitmapDrawable
            assertTrue(image.bitmap.width > 0 && image.bitmap.height > 0)
            assertTrue(!view.findViewById<View>(action).contentDescription.isNullOrBlank())
        }
        check(BudgetAppWidgetProvider.buildRemoteViews(app, BudgetAppWidgetProvider.readWidgetState(app)),
            R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        check(CompactRecordAppWidgetProvider.buildRemoteViews(app, CompactRecordAppWidgetProvider.readWidgetState(app)),
            R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        check(QuickTapAppWidgetProvider.buildRemoteViews(app, QuickTapAppWidgetProvider.readWidgetState(app)),
            R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
    }
}
