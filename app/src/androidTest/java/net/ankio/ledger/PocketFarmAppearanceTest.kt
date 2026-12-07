package net.ankio.ledger

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.PixelCopy
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RemoteViews
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import net.ankio.ledger.capture.RecognitionBanner
import net.ankio.ledger.capture.ScreenCaptureService
import net.ankio.ledger.core.RecordState
import net.ankio.ledger.ui.MainActivity
import net.ankio.ledger.ui.theme.AppAppearance
import net.ankio.ledger.ui.theme.fifth.PocketFarmAppearance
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
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class PocketFarmAppearanceTest {
    private val app: LedgerApp get() = ApplicationProvider.getApplicationContext()

    private fun save(name: String, bitmap: Bitmap) {
        val dir = File(app.cacheDir, "pocket-farm-captures").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }

    // Copy the ledger window, not the display: other apps' floating windows and notifications are private.
    private fun capture(scenario: ActivityScenario<MainActivity>, name: String) {
        val ready = CountDownLatch(1)
        var code = PixelCopy.ERROR_UNKNOWN
        lateinit var frame: Bitmap
        scenario.onActivity { activity ->
            val view = activity.window.decorView
            frame = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            PixelCopy.request(activity.window, frame, {
                code = it
                ready.countDown()
            }, Handler(Looper.getMainLooper()))
        }
        assertTrue(ready.await(5, TimeUnit.SECONDS))
        assertEquals(PixelCopy.SUCCESS, code)
        save(name, frame)
        frame.recycle()
    }

    private fun gallery(block: (ActivityScenario<MainActivity>, WebUiProbe) -> Unit) {
        assumeTrue(AppAppearance.current(app) === PocketFarmAppearance)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            val web = WebUiProbe(scenario)
            web.ready()
            block(scenario, web)
        }
    }

    private fun scene(scenario: ActivityScenario<MainActivity>, web: WebUiProbe, name: String, action: String, condition: String) {
        web.run(action)
        web.await(condition)
        web.await("[...document.querySelectorAll('.mobile-active img:not([loading=lazy]),#manual-panel:not([hidden]) img:not([loading=lazy])')].filter(i=>i.getClientRects().length && i.currentSrc).every(i=>i.complete && i.naturalWidth)")
        SystemClock.sleep(550)
        assertEquals("null", web.value("document.getElementById('ledger-dev-error')?.textContent ?? null"))
        capture(scenario, name)
    }

    @Test fun homeAndLedgerGallery() = gallery { scenario, web ->
        scene(scenario, web, "home", "go('home')", "page==='home' && document.querySelector('#hub-month-budget button')")
        scene(scenario, web, "ledger", "document.querySelector('#primary-navigation [data-tab=ledger]').click()", "page==='ledger'")
        scene(scenario, web, "picker", "document.querySelector('#month button.month').click()", "document.getElementById('sheet').open")
        web.run("document.querySelector('#sheet .sheet-close').click()")
    }

    @Test fun manualPlansAndSettingsGallery() = gallery { scenario, web ->
        web.run("go('home');document.getElementById('manual-add').click()")
        web.await("manualOpen && !document.getElementById('manual-panel').dataset.turn")
        web.run("document.querySelector('#manual .manual-figure').click()")
        web.await("ThemeTwoManualKeypad.isOpen()")
        scene(scenario, web, "manual", "for(const key of ['3','.','5','0'])document.querySelector('[data-kp-digit=\"'+key+'\"]').click()", "document.getElementById('manual-amount').value==='3.50'")
        web.run("document.querySelector('#manual .manual-back').click()")
        web.await("!manualOpen && !manualClosing")
        scene(scenario, web, "plans", "document.querySelector('#primary-navigation [data-tab=plans]').click()", "page==='plans'")
        scene(scenario, web, "settings", "document.querySelector('#primary-navigation [data-tab=settings]').click()", "page==='settings'")
    }

    @Test fun nativeArtworkAndCurrentBookWidgets() {
        assumeTrue(AppAppearance.current(app) === PocketFarmAppearance)
        assumeTrue(WidgetSharedSupport.effectiveSkin(app) == WidgetSkin.POCKET_FARM)
        val masked = WidgetSharedSupport.isPrivacyMasked(app)
        val budget = BudgetAppWidgetProvider.readFromStore(app.store, isPrivacyMasked = masked)
        val compact = CompactRecordAppWidgetProvider.readFromStore(app.store, isPrivacyMasked = masked)
        val quick = QuickTapAppWidgetProvider.readFromStore(app.store, isPrivacyMasked = masked)
        val widgets = listOf(
            Triple("widget-budget", R.id.widget_budget_canvas, BudgetAppWidgetProvider.buildRemoteViews(app, budget)),
            Triple("widget-compact", R.id.compact_widget_canvas, CompactRecordAppWidgetProvider.buildRemoteViews(app, compact)),
            Triple("widget-quick", R.id.quick_tap_widget_canvas, QuickTapAppWidgetProvider.buildRemoteViews(app, quick)),
        )
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            for ((name, id, views: RemoteViews) in widgets) {
                val root = views.apply(app, FrameLayout(app))
                val bitmap = (root.findViewById<ImageView>(id).drawable as BitmapDrawable).bitmap
                assertTrue(bitmap.byteCount in 1..560_000)
                save(name, bitmap)
            }
            val banner = PocketFarmAppearance.recognitionBanner(app, "正在本机识别实付金额…", true)
            banner.measure(View.MeasureSpec.makeMeasureSpec(app.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED)
            banner.layout(0, 0, banner.measuredWidth, banner.measuredHeight)
            val bitmap = Bitmap.createBitmap(banner.width, banner.height, Bitmap.Config.ARGB_8888)
            banner.draw(Canvas(bitmap))
            save("recognition", bitmap)
            bitmap.recycle()
        }
    }

    @Test fun recognitionOverlayWithAnExistingEntry() {
        assumeTrue(AppAppearance.current(app) === PocketFarmAppearance)
        val service = ScreenCaptureService.current
        assumeTrue("Recognition service is not connected", service != null)
        val record = app.store.recordsForBook().firstOrNull {
            it.state == RecordState.POSTED && it.bill.amountCents != null && it.bill.direction != null
        }
        assumeTrue("No posted entry in this book", record != null)
        val banner = RecognitionBanner(requireNotNull(service))
        val runner = InstrumentationRegistry.getInstrumentation()
        try {
            banner.show("已记账", recordId = requireNotNull(record).id)
            val deadline = SystemClock.elapsedRealtime() + 2_500
            var attached = false
            while (!attached && SystemClock.elapsedRealtime() < deadline) {
                runner.runOnMainSync { attached = banner.diagnostics().getBoolean("attached") }
                if (!attached) SystemClock.sleep(40)
            }
            assertTrue(banner.diagnostics().toString(), attached)
        } finally {
            runner.runOnMainSync { banner.removeNow() }
        }
    }
}
