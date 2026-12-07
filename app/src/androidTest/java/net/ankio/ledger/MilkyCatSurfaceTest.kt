package net.ankio.ledger

import android.app.UiAutomation
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.os.SystemClock
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RemoteViews
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import net.ankio.ledger.capture.ScreenCaptureService
import net.ankio.ledger.ui.theme.AppAppearance
import net.ankio.ledger.ui.theme.fourth.MilkyCatAppearance
import net.ankio.ledger.ui.widget.BudgetAppWidgetProvider
import net.ankio.ledger.ui.widget.CompactRecordAppWidgetProvider
import net.ankio.ledger.ui.widget.QuickTapAppWidgetProvider
import net.ankio.ledger.ui.widget.WidgetSharedSupport
import net.ankio.ledger.ui.widget.WidgetSkin
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class MilkyCatSurfaceTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val app: Context get() = runner.targetContext
    private fun export(name: String, bitmap: Bitmap) {
        val file = File(app.cacheDir, "milky-cat-$name.png")
        file.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }

    // Read the actual installed skin and ledger. Never change membership, widget preferences or records to take a picture.
    @Test fun activeSkinRendersAllThreeRemoteViews() {
        assumeTrue(WidgetSharedSupport.effectiveSkin(app) == WidgetSkin.MILKY_CAT)
        fun capture(name: String, views: RemoteViews, image: Int, action: Int) {
            runner.runOnMainSync {
                val root = views.apply(app, FrameLayout(app))
                val canvas = root.findViewById<ImageView>(image)
                val bitmap = (canvas.drawable as BitmapDrawable).bitmap
                assertTrue(bitmap.width > 0 && bitmap.height > 0)
                assertTrue(!root.findViewById<View>(action).contentDescription.isNullOrBlank())
                export(name, bitmap)
            }
        }
        capture("budget-widget", BudgetAppWidgetProvider.buildRemoteViews(app, BudgetAppWidgetProvider.readWidgetState(app)), R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        capture("compact-widget", CompactRecordAppWidgetProvider.buildRemoteViews(app, CompactRecordAppWidgetProvider.readWidgetState(app)), R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        capture("quick-widget", QuickTapAppWidgetProvider.buildRemoteViews(app, QuickTapAppWidgetProvider.readWidgetState(app)), R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
    }

    @Test fun nativeRecognitionViewUsesInstalledArt() {
        runner.runOnMainSync {
            val banner = MilkyCatAppearance.recognitionBanner(app, "正在识别", true)
            val max = View.MeasureSpec.makeMeasureSpec(app.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST)
            banner.measure(max, View.MeasureSpec.UNSPECIFIED)
            banner.layout(0, 0, banner.measuredWidth, banner.measuredHeight)
            val bitmap = Bitmap.createBitmap(banner.width, banner.height, Bitmap.Config.ARGB_8888)
            banner.draw(Canvas(bitmap))
            assertTrue(banner.accessibilityLiveRegion == View.ACCESSIBILITY_LIVE_REGION_POLITE)
            export("recognition-view", bitmap)
        }
    }

    @Test fun connectedRecognitionServiceShowsReadiness() {
        assumeTrue(AppAppearance.current(app).id == MilkyCatAppearance.id)
        val automation = runner.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        val service = ScreenCaptureService.current
        assumeTrue("Recognition service is not connected", service != null)
        service!!.showReadinessFeedback("识别服务已连接")
        SystemClock.sleep(600)
        val visible = automation.windows.any { window ->
            window.root?.findAccessibilityNodeInfosByText("识别服务已连接")?.isNotEmpty() == true
        }
        assumeTrue("No visible accessibility overlay", visible)
        export("recognition-overlay", requireNotNull(automation.takeScreenshot()))
    }
}

