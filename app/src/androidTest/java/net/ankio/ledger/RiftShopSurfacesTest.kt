package net.ankio.ledger

import android.app.UiAutomation
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.drawable.BitmapDrawable
import android.os.SystemClock
import android.view.View
import android.view.WindowManager
import android.view.inspector.WindowInspector
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RemoteViews
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import net.ankio.ledger.capture.RecognitionBanner
import net.ankio.ledger.capture.ScreenCaptureService
import net.ankio.ledger.ui.theme.AppAppearance
import net.ankio.ledger.ui.theme.eighth.RiftShopAppearance
import net.ankio.ledger.ui.widget.BudgetAppWidgetProvider
import net.ankio.ledger.ui.widget.CompactRecordAppWidgetProvider
import net.ankio.ledger.ui.widget.QuickTapAppWidgetProvider
import net.ankio.ledger.ui.widget.ThemeTwoWidgetRenderer
import net.ankio.ledger.ui.widget.WidgetSharedSupport
import net.ankio.ledger.ui.widget.WidgetSkin
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/** Read-only acceptance on an explicitly selected development book. No account, skin or OS permission changes. */
@RunWith(AndroidJUnit4::class)
class RiftShopSurfacesTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val app: LedgerApp get() = ApplicationProvider.getApplicationContext()
    private fun selectedBook() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("rift8Book") == app.store.databaseName)
        assertSame(RiftShopAppearance, AppAppearance.current(app))
    }

    private fun export(name: String, bitmap: Bitmap) {
        File(app.cacheDir, "rift8-$name.png").outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }

    @Test fun installedWidgetProvidersAndRecognitionArt() {
        selectedBook()
        assertEquals(WidgetSkin.RIFT_SHOP, WidgetSharedSupport.effectiveSkin(app))
        fun widget(name: String, views: RemoteViews, imageId: Int, actionId: Int) {
            runner.runOnMainSync {
                val view = views.apply(app, FrameLayout(app))
                val bitmap = (view.findViewById<ImageView>(imageId).drawable as BitmapDrawable).bitmap
                assertTrue(bitmap.allocationByteCount in 1..ThemeTwoWidgetRenderer.MAX_BITMAP_BYTES)
                assertFalse(view.findViewById<View>(actionId).contentDescription.isNullOrBlank())
                export(name, bitmap)
            }
        }
        widget("widget-budget", BudgetAppWidgetProvider.buildRemoteViews(app, BudgetAppWidgetProvider.readWidgetState(app)),
            R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        widget("widget-compact", CompactRecordAppWidgetProvider.buildRemoteViews(app, CompactRecordAppWidgetProvider.readWidgetState(app)),
            R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        widget("widget-quick", QuickTapAppWidgetProvider.buildRemoteViews(app, QuickTapAppWidgetProvider.readWidgetState(app)),
            R.id.quick_tap_widget_canvas, R.id.quick_tap_slot_1)
        runner.runOnMainSync {
            val width = View.MeasureSpec.makeMeasureSpec(app.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST)
            for ((loading, text) in listOf(true to "正在识别", false to "已识别")) {
                val banner = AppAppearance.current(app).recognitionBanner(app, text, loading)
                banner.measure(width, View.MeasureSpec.UNSPECIFIED)
                banner.layout(0, 0, banner.measuredWidth, banner.measuredHeight)
                assertEquals(View.ACCESSIBILITY_LIVE_REGION_POLITE, banner.accessibilityLiveRegion)
                val bitmap = Bitmap.createBitmap(banner.width, banner.height, Bitmap.Config.ARGB_8888)
                banner.draw(Canvas(bitmap))
                export(if (loading) "recognition-loading" else "recognition-result", bitmap)
                bitmap.recycle()
            }
        }
    }

    @Test fun attachedRecognitionWindowWhenServiceIsConnected() {
        selectedBook()
        val automation = runner.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        val service = ScreenCaptureService.current
        assumeTrue("Recognition service is not connected on this device", service != null)
        val banner = RecognitionBanner(requireNotNull(service))
        try {
            banner.show("正在识别", loading = true)
            val limit = SystemClock.elapsedRealtime() + 2600
            var bounds: Rect? = null
            while (bounds == null && SystemClock.elapsedRealtime() < limit) {
                runner.runOnMainSync {
                    val root = WindowInspector.getGlobalWindowViews().firstOrNull {
                        (it.layoutParams as? WindowManager.LayoutParams)?.type == WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY &&
                            it.isShown && it.alpha == 1f && it.width > 0
                    }
                    if (root != null && banner.attached) {
                        val point = IntArray(2)
                        root.getLocationOnScreen(point)
                        bounds = Rect(point[0], point[1], point[0] + root.width, point[1] + root.height)
                    }
                }
                if (bounds == null) SystemClock.sleep(40)
            }
            val r = checkNotNull(bounds) { banner.diagnostics().toString() }
            val frame = requireNotNull(automation.takeScreenshot())
            val crop = Bitmap.createBitmap(frame, r.left, r.top, r.width(), r.height())
            export("recognition-window", crop)
            if (crop !== frame) crop.recycle()
            frame.recycle()
        } finally {
            runner.runOnMainSync { banner.removeNow() }
        }
    }
}
