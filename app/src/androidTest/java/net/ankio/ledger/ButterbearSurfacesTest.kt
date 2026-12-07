package net.ankio.ledger

import android.app.UiAutomation
import android.content.Context
import android.content.Intent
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
import java.io.File
import net.ankio.ledger.capture.RecognitionBanner
import net.ankio.ledger.capture.ScreenCaptureService
import net.ankio.ledger.ui.MainActivity
import net.ankio.ledger.ui.theme.AppAppearance
import net.ankio.ledger.ui.widget.BudgetAppWidgetProvider
import net.ankio.ledger.ui.widget.CompactRecordAppWidgetProvider
import net.ankio.ledger.ui.widget.QuickTapAppWidgetProvider
import net.ankio.ledger.ui.widget.WidgetSharedSupport
import net.ankio.ledger.ui.widget.WidgetSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ButterbearSurfacesTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val app: Context get() = runner.targetContext
    private fun capture(scene: String, bitmap: Bitmap) {
        File(app.cacheDir, "bakery54-$scene.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun appliedThemeRendersBannerAndWidgetProviders() {
        val appearance = AppAppearance.current(app)
        assertEquals("theme-54", appearance.id)
        assertEquals(WidgetSkin.BUTTERBEAR_BAKERY, WidgetSharedSupport.effectiveSkin(app))
        fun inspect(name: String, panel: RemoteViews, imageId: Int, actionId: Int) {
            runner.runOnMainSync {
                val root = panel.apply(app, FrameLayout(app))
                assertTrue(!root.findViewById<View>(actionId).contentDescription.isNullOrBlank())
                capture(name, (root.findViewById<ImageView>(imageId).drawable as BitmapDrawable).bitmap)
            }
        }
        inspect("budget", BudgetAppWidgetProvider.buildRemoteViews(app, BudgetAppWidgetProvider.readWidgetState(app)),
            R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        inspect("compact", CompactRecordAppWidgetProvider.buildRemoteViews(app, CompactRecordAppWidgetProvider.readWidgetState(app)),
            R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        inspect("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(app, QuickTapAppWidgetProvider.readWidgetState(app)),
            R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
        runner.runOnMainSync {
            val banner = appearance.recognitionBanner(app, "正在识别", true)
            banner.measure(View.MeasureSpec.makeMeasureSpec(app.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED)
            banner.layout(0, 0, banner.measuredWidth, banner.measuredHeight)
            val frame = Bitmap.createBitmap(banner.width, banner.height, Bitmap.Config.ARGB_8888)
            banner.draw(Canvas(frame))
            capture("native-banner", frame)
        }
    }

    @Test fun enabledRecognitionServiceAttachesBanner() {
        assertEquals("theme-54", AppAppearance.current(app).id)
        val ui = runner.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        app.startActivity(Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        ui.waitForIdle(350, 6000)
        val timeout = SystemClock.elapsedRealtime() + 3500
        while (ScreenCaptureService.current == null && SystemClock.elapsedRealtime() < timeout) SystemClock.sleep(80)
        val service = ScreenCaptureService.current
        assumeNotNull(service)
        val banner = RecognitionBanner(requireNotNull(service))
        try {
            banner.show("正在识别", loading = true)
            val until = SystemClock.elapsedRealtime() + 2500
            while (!banner.attached && SystemClock.elapsedRealtime() < until) SystemClock.sleep(70)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            SystemClock.sleep(240)
            capture("system-overlay", requireNotNull(ui.takeScreenshot()))
        } finally {
            runner.runOnMainSync { banner.close() }
        }
    }
}
