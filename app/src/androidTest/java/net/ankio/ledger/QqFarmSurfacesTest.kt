package net.ankio.ledger

import android.app.UiAutomation
import android.content.ComponentName
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.view.PixelCopy
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import net.ankio.ledger.capture.RecognitionBanner
import net.ankio.ledger.capture.ScreenCaptureService
import net.ankio.ledger.ui.MainActivity
import net.ankio.ledger.ui.theme.AppAppearance
import net.ankio.ledger.ui.theme.sixth.QqFarmAppearance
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
class QqFarmSurfacesTest {
    private val app: LedgerApp get() = ApplicationProvider.getApplicationContext()
    private val runner get() = InstrumentationRegistry.getInstrumentation()

    private fun save(key: String, frame: Bitmap) {
        val dir = File(app.cacheDir, "qq-farm-captures").apply { mkdirs() }
        File(dir, "$key.png").outputStream().use { check(frame.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }

    private fun captureWindow(scenario: ActivityScenario<MainActivity>, key: String) {
        val done = CountDownLatch(1)
        var result = PixelCopy.ERROR_UNKNOWN
        lateinit var frame: Bitmap
        scenario.onActivity { activity ->
            val view = activity.window.decorView
            frame = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            PixelCopy.request(activity.window, frame, { result = it; done.countDown() }, Handler(Looper.getMainLooper()))
        }
        assertTrue(done.await(5, TimeUnit.SECONDS))
        assertEquals(PixelCopy.SUCCESS, result)
        save(key, frame)
        frame.recycle()
    }

    @Test fun sixRealPages() {
        assumeTrue(AppAppearance.current(app) === QqFarmAppearance)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val web = WebUiProbe(scenario)
            web.ready()
            fun capture(name: String, action: String, ready: String) {
                web.run(action)
                web.await(ready)
                web.await("[...document.querySelectorAll('.mobile-active img, #manual-panel img')].filter(i=>i.getClientRects().length && i.currentSrc && i.loading!=='lazy').every(i=>i.complete && i.naturalWidth)")
                SystemClock.sleep(600)
                assertEquals("null", web.value("document.querySelector('#ledger-dev-error')?.textContent ?? null"))
                captureWindow(scenario, name)
            }
            capture("home", "go('home')", "page==='home' && document.querySelector('#hub-month-budget button')")
            capture("ledger", "document.querySelector('#primary-navigation [data-tab=ledger]').click()", "page==='ledger'")
            capture("picker", "document.querySelector('#month button.month').click()", "document.querySelector('#sheet').open")
            web.run("document.querySelector('#sheet .sheet-close').click()")
            web.await("!document.querySelector('#sheet').open")
            web.run("document.querySelector('#manual-add').click()")
            web.await("manualOpen && !document.getElementById('manual-panel').dataset.turn")
            web.run("document.getElementById('manual-amount').click()")
            web.await("ThemeTwoManualKeypad.isOpen()")
            capture("manual", "for (const d of ['2','6','.','5','0']) document.querySelector('[data-kp-digit=\"'+d+'\"]').click()", "document.getElementById('manual-amount').value==='26.50'")
            web.run("document.querySelector('#manual .manual-back').click()")
            web.await("!manualOpen && !manualClosing")
            capture("plans", "document.querySelector('#primary-navigation [data-tab=plans]').click()", "page==='plans'")
            capture("settings", "document.querySelector('#primary-navigation [data-tab=settings]').click()", "page==='settings'")
        }
    }

    @Test fun existingWidgetProviders() {
        assumeTrue(AppAppearance.current(app) === QqFarmAppearance)
        assumeTrue(WidgetSharedSupport.effectiveSkin(app) == WidgetSkin.QQ_FARM)
        val views = listOf(
            Triple("widget-budget", R.id.widget_budget_canvas, BudgetAppWidgetProvider.buildRemoteViews(app, BudgetAppWidgetProvider.readWidgetState(app))),
            Triple("widget-compact", R.id.compact_widget_canvas, CompactRecordAppWidgetProvider.buildRemoteViews(app, CompactRecordAppWidgetProvider.readWidgetState(app))),
            Triple("widget-quick", R.id.quick_tap_widget_canvas, QuickTapAppWidgetProvider.buildRemoteViews(app, QuickTapAppWidgetProvider.readWidgetState(app))),
        )
        runner.runOnMainSync {
            for ((name, id, remote) in views) {
                val root = remote.apply(app, FrameLayout(app))
                val bitmap = (root.findViewById<ImageView>(id).drawable as BitmapDrawable).bitmap
                assertTrue(bitmap.byteCount in 1..560_000)
                save(name, bitmap)
            }
        }
    }

    @Test fun bannerViewArtwork() {
        runner.runOnMainSync {
            val banner = QqFarmAppearance.recognitionBanner(app, "识别完成", false)
            val maxWidth = View.MeasureSpec.makeMeasureSpec(app.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST)
            banner.measure(maxWidth, View.MeasureSpec.UNSPECIFIED)
            banner.layout(0, 0, banner.measuredWidth, banner.measuredHeight)
            val image = Bitmap.createBitmap(banner.width, banner.height, Bitmap.Config.ARGB_8888)
            banner.draw(Canvas(image))
            assertEquals(View.ACCESSIBILITY_LIVE_REGION_POLITE, banner.accessibilityLiveRegion)
            save("recognition-view", image)
            image.recycle()
        }
    }

    @Test fun realRecognitionWindow() {
        assumeTrue(AppAppearance.current(app) === QqFarmAppearance)
        val automation = runner.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        val enabled = Settings.Secure.getString(app.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
        assumeTrue("Recognition permission disabled", enabled.split(':').any { ComponentName.unflattenFromString(it)?.packageName == app.packageName })
        // Starting instrumentation restarts the Application. Wait for Android to bind its real window token.
        val bindUntil = SystemClock.elapsedRealtime() + 45_000
        while (ScreenCaptureService.current == null && SystemClock.elapsedRealtime() < bindUntil) SystemClock.sleep(100)
        val service = requireNotNull(ScreenCaptureService.current) { "Android did not bind the authorized recognition service" }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val web = WebUiProbe(scenario)
            web.ready()
            web.run("go('home')")
            web.await("page==='home'")
            val banner = RecognitionBanner(service)
            try {
                banner.show("正在识别", loading = true)
                runner.waitForIdleSync()
                val until = SystemClock.elapsedRealtime() + 2500
                while (!banner.diagnostics().getBoolean("attached") && SystemClock.elapsedRealtime()<until) SystemClock.sleep(50)
                assertTrue(banner.diagnostics().toString(), banner.diagnostics().getBoolean("attached"))
                SystemClock.sleep(500)
                save("recognition-overlay", requireNotNull(automation.takeScreenshot()))
            } finally {
                runner.runOnMainSync { banner.removeNow() }
            }
        }
    }
}
