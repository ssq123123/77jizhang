package net.ankio.ledger

import android.app.UiAutomation
import android.content.ComponentName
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
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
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
class YorozuyaSurfacesTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val app get() = runner.targetContext

    private fun save(name: String, bitmap: Bitmap) {
        File(app.cacheDir, "yorozuya43-$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun selectedProvidersAndBanner() {
        assertEquals("theme-43", AppAppearance.current(app).id)
        assertEquals(WidgetSkin.YOROZUYA_WAVE, WidgetSharedSupport.effectiveSkin(app))
        fun capture(name: String, views: RemoteViews, image: Int, target: Int) = runner.runOnMainSync {
            val view = views.apply(app, FrameLayout(app))
            assertTrue(!view.findViewById<View>(target).contentDescription.isNullOrBlank())
            save(name, (view.findViewById<ImageView>(image).drawable as BitmapDrawable).bitmap)
        }
        capture("budget", BudgetAppWidgetProvider.buildRemoteViews(app, BudgetAppWidgetProvider.readWidgetState(app)), R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        capture("compact", CompactRecordAppWidgetProvider.buildRemoteViews(app, CompactRecordAppWidgetProvider.readWidgetState(app)), R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        capture("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(app, QuickTapAppWidgetProvider.readWidgetState(app)), R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
        runner.runOnMainSync {
            val banner = AppAppearance.current(app).recognitionBanner(app, "正在识别", true)
            banner.measure(View.MeasureSpec.makeMeasureSpec(app.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
            banner.layout(0, 0, banner.measuredWidth, banner.measuredHeight)
            val rendered = Bitmap.createBitmap(banner.width, banner.height, Bitmap.Config.ARGB_8888)
            banner.draw(Canvas(rendered))
            save("native-banner", rendered)
        }
    }

    private fun web(view: View): WebView? {
        if (view is WebView) return view
        if (view is ViewGroup) for (i in 0 until view.childCount) web(view.getChildAt(i))?.let { return it }
        return null
    }

    @Test fun recognitionOverlayOnDevice() {
        assertEquals("theme-43", AppAppearance.current(app).id)
        val ui = runner.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        val activity = runner.startActivitySync(Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) as MainActivity
        val end = SystemClock.uptimeMillis() + 15000
        var ready = false
        while (SystemClock.uptimeMillis() < end && !ready) {
            val drawn = CountDownLatch(1)
            runner.runOnMainSync {
                web(activity.window.decorView)?.evaluateJavascript("typeof LedgerThemes === 'object' && LedgerThemes.current()==='theme-43' && !!document.querySelector('#home .hub-service img')?.naturalWidth") {
                    ready = it == "true"
                    drawn.countDown()
                }
            }
            drawn.await(450, TimeUnit.MILLISECONDS)
            if (!ready) SystemClock.sleep(120)
        }
        assertTrue("Accounting WebView is not visible", ready && activity.hasWindowFocus())
        val servicesKey = Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        val original = Settings.Secure.getString(app.contentResolver, servicesKey).orEmpty()
        val enabled = original.split(':').filter(String::isNotBlank)
        val ours = enabled.firstOrNull {
            val component = ComponentName.unflattenFromString(it)
            component?.packageName == app.packageName && ScreenCaptureService::class.java.isAssignableFrom(app.classLoader.loadClass(component.className))
        }
        assumeTrue("Recognition is disabled on this device", ours != null)
        if (ScreenCaptureService.current == null) {
            // Instrumentation restarts the process. Rebind only the service already enabled on this device.
            ui.adoptShellPermissionIdentity(android.Manifest.permission.WRITE_SECURE_SETTINGS)
            try {
                check(Settings.Secure.putString(app.contentResolver, servicesKey, (enabled - requireNotNull(ours)).joinToString(":")))
                SystemClock.sleep(350)
            } finally {
                try { check(Settings.Secure.putString(app.contentResolver, servicesKey, original)) }
                finally { ui.dropShellPermissionIdentity() }
            }
            val timeout = SystemClock.uptimeMillis() + 5000
            while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < timeout) SystemClock.sleep(100)
        }
        val banner = RecognitionBanner(requireNotNull(ScreenCaptureService.current) { "Previously enabled recognition service did not reconnect" })
        fun capture(name: String, show: () -> Unit) {
            try {
                show()
                val timeout = SystemClock.uptimeMillis() + 3300
                while (!banner.attached && SystemClock.uptimeMillis() < timeout) SystemClock.sleep(70)
                assertTrue(banner.diagnostics().toString(), banner.attached)
                SystemClock.sleep(380)
                save(name, requireNotNull(ui.takeScreenshot()))
            } finally {
                runner.runOnMainSync { banner.close() }
            }
        }
        capture("overlay") { banner.show("正在识别", loading = true) }
        val record = (app.applicationContext as LedgerApp).store.all().firstOrNull {
            it.state == RecordState.POSTED && it.bill.amountCents != null && it.bill.direction != null
        }
        if (record != null) capture("record-overlay") { banner.show("已记账", recordId = record.id) }
    }
}

