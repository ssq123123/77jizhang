package net.ankio.ledger

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.os.SystemClock
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RemoteViews
import android.app.UiAutomation
import android.content.ComponentName
import android.view.WindowManager
import android.view.inspector.WindowInspector
import android.provider.Settings
import androidx.test.core.app.ActivityScenario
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

import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class KirbyMochiSurfacesTest {
    private val instrument = InstrumentationRegistry.getInstrumentation()
    private val context: Context get() = instrument.targetContext

    private fun save(name: String, bitmap: Bitmap) {
        File(context.cacheDir, "kirby30-$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun themeAndStickerContract() {
        val skin = WidgetSkin.KIRBY_MOCHI_HOUSE
        assertTrue(AppAppearance.isVipRequired("theme-30"))
        assertEquals("kirby_mochi_house", skin.id)
        assertEquals("噗噗噗麻薯屋", skin.label)
        assertEquals(WidgetSkin.CLASSIC_PEACH, WidgetSharedSupport.resolveEffectiveSkin(skin, false))
        assertEquals(skin, WidgetSharedSupport.resolveEffectiveSkin(skin, true))
        val reference = requireNotNull(context.assets.list("web/themes/theme-2/assets/category-icons"))
            .filter { it.endsWith(".png") }.map { it.removeSuffix(".png") }.toSet()
        val root = "web/themes/theme-30/assets"
        val current = requireNotNull(context.assets.list("$root/category-icons"))
            .filter { it.endsWith(".webp") }.map { it.removeSuffix(".webp") }.toSet()
        assertEquals(reference, current)
        for (name in reference) {
            context.assets.open("$root/category-icons/$name.webp").use {
                val options = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                android.graphics.BitmapFactory.decodeStream(it, null, options)
                assertTrue(name, options.outWidth > 0 && options.outHeight > 0 && options.outMimeType == "image/webp")
            }
        }
    }

    @Test fun renderProvidersAndRecognitionFeedback() {
        val appearance = AppAppearance.current(context)
        assertTrue("Select the mochi house before capturing its surfaces", appearance.id == "theme-30")
        assertEquals(0xffb8e6fe.toInt(), appearance.systemBar)
        assertTrue(appearance.darkSystemIcons)
        assertTrue("Respect the explicitly selected widget skin", WidgetSharedSupport.selectedSkin(context) == WidgetSkin.KIRBY_MOCHI_HOUSE)
        assertEquals(WidgetSkin.KIRBY_MOCHI_HOUSE, WidgetSharedSupport.effectiveSkin(context))
        fun provider(name: String, views: RemoteViews, image: Int, hit: Int) {
            instrument.runOnMainSync {
                val root = views.apply(context, FrameLayout(context))
                assertTrue(!root.findViewById<View>(hit).contentDescription.isNullOrBlank())
                save(name, (root.findViewById<ImageView>(image).drawable as BitmapDrawable).bitmap)
            }
        }
        provider("budget", BudgetAppWidgetProvider.buildRemoteViews(context, BudgetAppWidgetProvider.readWidgetState(context)), R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        provider("compact", CompactRecordAppWidgetProvider.buildRemoteViews(context, CompactRecordAppWidgetProvider.readWidgetState(context)), R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        provider("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(context, QuickTapAppWidgetProvider.readWidgetState(context)), R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
        instrument.runOnMainSync {
            val view = appearance.recognitionBanner(context, "正在识别", true)
            view.measure(View.MeasureSpec.makeMeasureSpec(context.resources.displayMetrics.widthPixels, View.MeasureSpec.AT_MOST), View.MeasureSpec.UNSPECIFIED)
            view.layout(0, 0, view.measuredWidth, view.measuredHeight)
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            save("banner", bitmap)
        }
    }

    @Test fun followDeviceThemeWithoutOverwritingAPickedSkin() {
        assertEquals("theme-30", AppAppearance.current(context).id)
        val prefs = context.getSharedPreferences(WidgetSharedSupport.PREFS_NAME, Context.MODE_PRIVATE)
        val key = WidgetSharedSupport.KEY_WIDGET_SKIN
        val selectedBeforeTest = prefs.getString(key, null)
        try {
            assertTrue(prefs.edit().remove(key).commit())
            assertEquals(WidgetSkin.KIRBY_MOCHI_HOUSE, WidgetSharedSupport.selectedSkin(context))
            assertEquals(WidgetSkin.KIRBY_MOCHI_HOUSE, WidgetSharedSupport.effectiveSkin(context, true))
            assertEquals(WidgetSkin.CLASSIC_PEACH, WidgetSharedSupport.effectiveSkin(context, false))
            WidgetSharedSupport.setSelectedSkin(context, WidgetSkin.MINT_SODA)
            assertEquals(WidgetSkin.MINT_SODA, WidgetSharedSupport.effectiveSkin(context, true))
        } finally {
            assertTrue(prefs.edit().putString(key, selectedBeforeTest).commit())
        }
    }

    private fun awaitPainted(banner: RecognitionBanner) {
        val end = SystemClock.uptimeMillis() + 6_000
        var painted = false
        do {
            // The service attaches its window at alpha 0 before starting the entrance animation.
            instrument.runOnMainSync {
                painted = banner.attached && WindowInspector.getGlobalWindowViews().any { root ->
                    (root.layoutParams as? WindowManager.LayoutParams)?.type == WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY &&
                        root.isShown && root.isLaidOut && root.width > 0 && root.alpha >= .995f && kotlin.math.abs(root.translationY) < .5f
                }
            }
            if (painted) return
            SystemClock.sleep(32)
        } while (SystemClock.uptimeMillis() < end)
        assertTrue(banner.diagnostics().toString(), painted)
    }

    @Test fun showExistingServiceOverlay() {
        assertTrue("Select the mochi house before checking its overlay", AppAppearance.current(context).id == "theme-30")
        val ui = instrument.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        // Instrumentation restarts the app. Rebind its own service only if it was already authorized.
        val resolver = context.contentResolver
        val key = Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        val original = Settings.Secure.getString(resolver, key).orEmpty()
        val services = original.split(':').filter(String::isNotBlank)
        val own = services.singleOrNull { ComponentName.unflattenFromString(it)?.packageName == context.packageName }
        assertNotNull("Recognition service not enabled", own)
        if (ScreenCaptureService.current == null) {
            ui.adoptShellPermissionIdentity(android.Manifest.permission.WRITE_SECURE_SETTINGS)
            try {
                check(Settings.Secure.putString(resolver, key, (services - requireNotNull(own)).joinToString(":")))
                SystemClock.sleep(430)
            } finally {
                try { check(Settings.Secure.putString(resolver, key, original)) }
                finally { ui.dropShellPermissionIdentity() }
            }
        }
        val scenario = ActivityScenario.launch(MainActivity::class.java)
        val end = SystemClock.uptimeMillis() + 4000
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < end) SystemClock.sleep(100)
        val service = ScreenCaptureService.current
        assertNotNull("No already-connected recognition service", service)
        val banner = RecognitionBanner(requireNotNull(service))
        try {
            val page = WebUiProbe(scenario)
            val ready = SystemClock.elapsedRealtime() + 60_000
            while (page.value("document.readyState === 'complete' && typeof go === 'function' && !!window.LedgerThemeSettings") != "true") {
                check(SystemClock.elapsedRealtime() < ready) { "The real ledger page did not finish loading" }
                SystemClock.sleep(100)
            }
            page.run("go('home', null, false)")
            page.await("page === 'home' && document.querySelector('#hub-month-budget .hub-stage-btn')")
            banner.show("正在识别", loading = true)
            awaitPainted(banner)
            save("overlay", requireNotNull(ui.takeScreenshot()))
            val record = (context.applicationContext as LedgerApp).store.all().firstOrNull {
                it.state == RecordState.POSTED && it.bill.direction != null && it.bill.amountCents != null
            }
            banner.show("已记账", recordId = requireNotNull(record) { "A posted bill is required for the receipt capsule" }.id)
            awaitPainted(banner)
            save("record-overlay", requireNotNull(ui.takeScreenshot()))
        } finally {
            instrument.runOnMainSync { banner.close() }
            scenario.close()
        }
    }
}
