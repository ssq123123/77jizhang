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
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeNotNull
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SeineMenuSurfacesTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val app: Context get() = runner.targetContext
    private fun save(name: String, image: Bitmap) {
        File(app.cacheDir, "seine57-$name.png").outputStream().use { assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }

    @Test fun nativeViewsUseSelectedMenuSkin() {
        val theme = AppAppearance.current(app)
        assumeTrue("Select the Seine menu and matching widget skin", theme.id == "theme-57" && WidgetSharedSupport.effectiveSkin(app) == WidgetSkin.SEINE_MENU)
        fun capture(name: String, views: RemoteViews, image: Int, action: Int) {
            runner.runOnMainSync {
                val view = views.apply(app, FrameLayout(app))
                assertTrue(!view.findViewById<View>(action).contentDescription.isNullOrBlank())
                save(name, (view.findViewById<ImageView>(image).drawable as BitmapDrawable).bitmap)
            }
        }
        capture("budget", BudgetAppWidgetProvider.buildRemoteViews(app, BudgetAppWidgetProvider.readWidgetState(app)), R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        capture("compact", CompactRecordAppWidgetProvider.buildRemoteViews(app, CompactRecordAppWidgetProvider.readWidgetState(app)), R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        capture("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(app, QuickTapAppWidgetProvider.readWidgetState(app)), R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
        runner.runOnMainSync {
            val banner = theme.recognitionBanner(app, "正在识别", true)
            banner.measure(View.MeasureSpec.makeMeasureSpec(app.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED)
            banner.layout(0, 0, banner.measuredWidth, banner.measuredHeight)
            val bmp = Bitmap.createBitmap(banner.width, banner.height, Bitmap.Config.ARGB_8888)
            banner.draw(Canvas(bmp))
            save("banner", bmp)
        }
    }

    @Test fun activeServiceDisplaysMenuBanner() {
        assumeTrue("Select the Seine menu", AppAppearance.current(app).id == "theme-57")
        app.startActivity(Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val awaitSystemConsent = InstrumentationRegistry.getArguments().getString("menuWaitForService") == "true"
        if (awaitSystemConsent) File(app.cacheDir, "seine57-waiting-for-service").writeText("ready")
        val end = SystemClock.elapsedRealtime() + if (awaitSystemConsent) 65000L else 5000L
        while (ScreenCaptureService.current == null && SystemClock.elapsedRealtime() < end) SystemClock.sleep(100)
        val service = ScreenCaptureService.current
        // Only the real service, with its OS-issued window token, can verify this surface.
        assumeNotNull(service)
        val ui = runner.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        app.startActivity(Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT))
        val banner = RecognitionBanner(requireNotNull(service))
        try {
            runner.waitForIdleSync()
            SystemClock.sleep(900)
            banner.show("正在识别", loading = true)
            val expiry = SystemClock.elapsedRealtime() + 3000
            while (!banner.attached && SystemClock.elapsedRealtime() < expiry) SystemClock.sleep(80)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            SystemClock.sleep(510)
            assertTrue(banner.attached)
            save("system-overlay", requireNotNull(ui.takeScreenshot()))
        } finally { runner.runOnMainSync { banner.close() } }
    }
}
