package net.ankio.ledger

import android.app.UiAutomation
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.os.SystemClock
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RemoteViews
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.math.abs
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MendlSurfacesTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val app: Context get() = runner.targetContext

    private fun save(name: String, image: Bitmap) =
        File(app.cacheDir, "mendl40-$name.png").outputStream().use { assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, it)) }

    private fun findWeb(view: View): WebView? {
        if (view is WebView) return view
        if (view is ViewGroup) for (i in 0 until view.childCount) findWeb(view.getChildAt(i))?.let { return it }
        return null
    }

    private fun awaitLedgerFrame() {
        val deadline = SystemClock.elapsedRealtime() + 18000
        while (SystemClock.elapsedRealtime() < deadline) {
            val reply = CountDownLatch(1)
            var painted = false
            runner.runOnMainSync {
                val activity = ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)
                    .filterIsInstance<MainActivity>().firstOrNull { it.hasWindowFocus() }
                val web = activity?.window?.decorView?.let(::findWeb)
                if (web?.isShown == true && web.progress == 100) {
                    web.evaluateJavascript("document.readyState === 'complete' && typeof LedgerThemes !== 'undefined' && LedgerThemes.current() === 'theme-40' && document.body.innerText.trim().length > 40") {
                        painted = it == "true"
                        reply.countDown()
                    }
                } else reply.countDown()
            }
            if (reply.await(1, TimeUnit.SECONDS) && painted) {
                SystemClock.sleep(400)
                return
            }
            SystemClock.sleep(100)
        }
        throw AssertionError("Accounting WebView did not reach the foreground")
    }

    private fun hasVisibleBanner(before: Bitmap, after: Bitmap): Boolean {
        val bottom = minOf(before.height, (135 * app.resources.displayMetrics.density).toInt())
        var changed = 0
        var total = 0
        for (y in 0 until bottom step 4) for (x in before.width / 4 until before.width * 3 / 4 step 4) {
            val a = before.getPixel(x, y)
            val b = after.getPixel(x, y)
            val delta = abs((a and 255) - (b and 255)) + abs((a shr 8 and 255) - (b shr 8 and 255)) + abs((a shr 16 and 255) - (b shr 16 and 255))
            if (delta > 45) changed++
            total++
        }
        return changed > total * .04
    }

    private fun frame(ui: UiAutomation) = requireNotNull(ui.takeScreenshot()?.copy(Bitmap.Config.ARGB_8888, false))

    @Test fun selectedWidgetPaintsRealProviderData() {
        assertEquals("theme-40", AppAppearance.current(app).id)
        assertEquals(WidgetSkin.MENDL_KEYS, WidgetSharedSupport.effectiveSkin(app))
        fun capture(name: String, panel: RemoteViews, image: Int, target: Int) {
            runner.runOnMainSync {
                val root = panel.apply(app, FrameLayout(app))
                assertTrue(!root.findViewById<View>(target).contentDescription.isNullOrBlank())
                save(name, (root.findViewById<ImageView>(image).drawable as BitmapDrawable).bitmap)
            }
        }
        capture("budget", BudgetAppWidgetProvider.buildRemoteViews(app, BudgetAppWidgetProvider.readWidgetState(app)), R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        capture("compact", CompactRecordAppWidgetProvider.buildRemoteViews(app, CompactRecordAppWidgetProvider.readWidgetState(app)), R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        capture("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(app, QuickTapAppWidgetProvider.readWidgetState(app)), R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
        runner.runOnMainSync {
            val banner = AppAppearance.current(app).recognitionBanner(app, "正在识别", true)
            banner.measure(View.MeasureSpec.makeMeasureSpec(app.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED)
            banner.layout(0, 0, banner.measuredWidth, banner.measuredHeight)
            val image = Bitmap.createBitmap(banner.width, banner.height, Bitmap.Config.ARGB_8888)
            banner.draw(Canvas(image))
            save("native-banner", image)
        }
    }

    @Test fun existingRecognitionServiceShowsHotelBanner() = captureServiceSurface(false)

    @Test fun existingRecordShowsItsNativeCapsule() = captureServiceSurface(true)

    private fun captureServiceSurface(recorded: Boolean) {
        assertEquals("theme-40", AppAppearance.current(app).id)
        val ui = runner.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        val resolver = app.contentResolver
        val key = Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        val original = Settings.Secure.getString(resolver, key).orEmpty()
        val services = original.split(':').filter(String::isNotBlank)
        val own = services.firstOrNull {
            val c = ComponentName.unflattenFromString(it)
            c?.packageName == app.packageName && ScreenCaptureService::class.java.isAssignableFrom(app.classLoader.loadClass(c.className))
        }
        assumeTrue("The device has not enabled recognition", own != null)
        // Instrumentation restarts the process. Reconnect only a service already enabled by the user.
        if (ScreenCaptureService.current == null) {
            ui.adoptShellPermissionIdentity(android.Manifest.permission.WRITE_SECURE_SETTINGS)
            try {
                check(Settings.Secure.putString(resolver, key, (services - requireNotNull(own)).joinToString(":")))
                SystemClock.sleep(400)
            } finally {
                try { check(Settings.Secure.putString(resolver, key, original)) }
                finally { ui.dropShellPermissionIdentity() }
            }
        }
        app.startActivity(Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val end = SystemClock.uptimeMillis() + 5500
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < end) SystemClock.sleep(100)
        val service = ScreenCaptureService.current
        assertNotNull("Recognition service not connected", service)
        awaitLedgerFrame()
        val banner = RecognitionBanner(requireNotNull(service))
        try {
            val before = frame(ui)
            if (recorded) {
                val record = requireNotNull((app.applicationContext as LedgerApp).store.all().firstOrNull {
                    it.state == RecordState.POSTED && it.bill.amountCents != null && it.bill.direction != null
                }) { "No posted receipt on this account" }
                banner.show("已记账", recordId = record.id)
            } else banner.show("正在识别", loading = true)
            val deadline = SystemClock.elapsedRealtime() + 4000
            while (SystemClock.elapsedRealtime() < deadline) {
                SystemClock.sleep(350)
                if (!banner.attached) continue
                val after = frame(ui)
                if (hasVisibleBanner(before, after)) {
                    save(if (recorded) "record-overlay" else "overlay", after)
                    return
                }
            }
            throw AssertionError("No visible system capsule over the accounting page: " + banner.diagnostics())
        } finally {
            runner.runOnMainSync { banner.close() }
        }
    }
}
