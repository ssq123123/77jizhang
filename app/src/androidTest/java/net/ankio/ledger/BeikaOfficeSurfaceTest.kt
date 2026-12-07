package net.ankio.ledger

import android.app.UiAutomation
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.os.SystemClock
import android.provider.Settings
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RemoteViews
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import net.ankio.ledger.capture.RecognitionBanner
import net.ankio.ledger.capture.ScreenCaptureService
import net.ankio.ledger.core.RecordState
import net.ankio.ledger.ui.MainActivity
import net.ankio.ledger.ui.theme.AppAppearance
import net.ankio.ledger.ui.widget.BudgetAppWidgetProvider
import net.ankio.ledger.ui.widget.CompactRecordAppWidgetProvider
import net.ankio.ledger.ui.widget.QuickTapAppWidgetProvider
import net.ankio.ledger.ui.widget.WidgetSharedSupport
import net.ankio.ledger.ui.widget.WidgetSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BeikaOfficeSurfaceTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context get() = instrumentation.targetContext

    private fun save(name: String, bitmap: Bitmap) {
        File(context.cacheDir, "beika9-$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun deviceWidgetProvidersAndRecognitionView() {
        val theme = AppAppearance.current(context)
        assertEquals("theme-9", theme.id)
        assertEquals(WidgetSkin.BEIKA_OFFICE, WidgetSharedSupport.effectiveSkin(context))
        fun image(name: String, views: RemoteViews, canvas: Int, action: Int) = instrumentation.runOnMainSync {
            val view = views.apply(context, FrameLayout(context))
            assertTrue(!view.findViewById<View>(action).contentDescription.isNullOrEmpty())
            save(name, (view.findViewById<ImageView>(canvas).drawable as BitmapDrawable).bitmap)
        }
        image("budget", BudgetAppWidgetProvider.buildRemoteViews(context, BudgetAppWidgetProvider.readWidgetState(context)), R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        image("compact", CompactRecordAppWidgetProvider.buildRemoteViews(context, CompactRecordAppWidgetProvider.readWidgetState(context)), R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        image("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(context, QuickTapAppWidgetProvider.readWidgetState(context)), R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
        instrumentation.runOnMainSync {
            val view = theme.recognitionBanner(context, "正在识别", true)
            view.measure(View.MeasureSpec.makeMeasureSpec(context.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED)
            view.layout(0, 0, view.measuredWidth, view.measuredHeight)
            val bmp = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bmp))
            save("recognition-view", bmp)
        }
    }

    @Test fun connectedRecognitionOverlay() {
        assertEquals("theme-9", AppAppearance.current(context).id)
        val enabled = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
        assumeTrue("Requires an existing recognition permission", enabled.split(':').any { it.substringBefore('/') == context.packageName })
        // Starting instrumentation restarts the target. Wait for the real service to rebind
        // before acquiring UiAutomation; the test never changes the accessibility grant.
        val deadline = SystemClock.uptimeMillis() + 60_000
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < deadline) SystemClock.sleep(100)
        val service = requireNotNull(ScreenCaptureService.current) { "Granted recognition service did not connect" }
        val ui = instrumentation.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        context.startActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        instrumentation.waitForIdleSync()
        val record = (context.applicationContext as LedgerApp).store.all().firstOrNull {
            it.state == RecordState.POSTED && it.bill.amountCents != null && it.bill.direction != null
        }
        val banner = RecognitionBanner(service)
        try {
            banner.show("识别服务已连接", recordId = record?.id)
            SystemClock.sleep(750)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            save("recognition-overlay", requireNotNull(ui.takeScreenshot()))
        } finally {
            instrumentation.runOnMainSync { banner.close() }
        }
    }
}
