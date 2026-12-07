package net.ankio.ledger

import android.app.UiAutomation
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import net.ankio.ledger.ui.theme.twentyeighth.PawpsicleStandArt
import net.ankio.ledger.ui.widget.BudgetAppWidgetProvider
import net.ankio.ledger.ui.widget.CompactRecordAppWidgetProvider
import net.ankio.ledger.ui.widget.QuickTapAppWidgetProvider
import net.ankio.ledger.ui.widget.WidgetSharedSupport
import net.ankio.ledger.ui.widget.WidgetSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PawpsicleStandSurfacesTest {
    private val instrument = InstrumentationRegistry.getInstrumentation()
    private val context: Context get() = instrument.targetContext
    private val skin = WidgetSkin.PAWPSICLE_STAND

    private fun save(name: String, bitmap: Bitmap) {
        File(context.cacheDir, "paw28-$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun entitlementAndPackagedArt() {
        assertTrue(AppAppearance.isVipRequired("theme-28"))
        assertEquals(skin, WidgetSkin.fromId("pawpsicle_stand"))
        assertEquals(WidgetSkin.CLASSIC_PEACH, WidgetSharedSupport.resolveEffectiveSkin(skin, false))
        assertEquals(skin, WidgetSharedSupport.resolveEffectiveSkin(skin, true))
        val root = PawpsicleStandArt.CATEGORY_DIR
        val categories = requireNotNull(context.assets.list(root)).filter { it.endsWith(".webp") }.toSet()
        val required = requireNotNull(context.assets.list("web/themes/theme-2/assets/category-icons"))
            .filter { it.endsWith(".png") }.map { it.removeSuffix(".png") + ".webp" }.toSet()
        assertEquals(required, categories)
        for (name in categories) {
            context.assets.open("$root/$name").use { stream ->
                val icon = requireNotNull(BitmapFactory.decodeStream(stream)) { name }
                assertTrue(name, icon.hasAlpha() && icon.width > 0)
                icon.recycle()
            }
        }
    }

    @Test fun liveProviderSurfaces() {
        assertEquals("theme-28", AppAppearance.current(context).id)
        assertEquals(skin, WidgetSharedSupport.effectiveSkin(context))
        fun capture(name: String, views: RemoteViews, imageId: Int, actionId: Int) {
            instrument.runOnMainSync {
                val root = views.apply(context, FrameLayout(context))
                val hit = root.findViewById<View>(actionId)
                assertTrue(name, !hit.contentDescription.isNullOrBlank())
                val image = (root.findViewById<ImageView>(imageId).drawable as BitmapDrawable).bitmap
                assertTrue(name, image.width > 0 && image.height > 0)
                save("provider-$name", image)
            }
        }
        capture("budget", BudgetAppWidgetProvider.buildRemoteViews(context, BudgetAppWidgetProvider.readWidgetState(context)),
            R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        capture("compact", CompactRecordAppWidgetProvider.buildRemoteViews(context, CompactRecordAppWidgetProvider.readWidgetState(context)),
            R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        capture("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(context, QuickTapAppWidgetProvider.readWidgetState(context)),
            R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
    }

    @Test fun attachedRecognitionBanner() {
        assertEquals("theme-28", AppAppearance.current(context).id)
        val ui = instrument.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        val resolver = context.contentResolver
        val key = Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        val before = Settings.Secure.getString(resolver, key).orEmpty()
        val services = before.split(':').filter(String::isNotBlank)
        val own = services.singleOrNull { ComponentName.unflattenFromString(it)?.packageName == context.packageName }
        assertNotNull("Enable the real recognition service on the acceptance device", own)
        // Instrumentation restarts the app process. Rebind only its already-authorized service.
        if (ScreenCaptureService.current == null) {
            ui.adoptShellPermissionIdentity(android.Manifest.permission.WRITE_SECURE_SETTINGS)
            try {
                check(Settings.Secure.putString(resolver, key, (services - requireNotNull(own)).joinToString(":")))
                SystemClock.sleep(350)
            } finally {
                try { check(Settings.Secure.putString(resolver, key, before)) }
                finally { ui.dropShellPermissionIdentity() }
            }
        }
        val activity = instrument.startActivitySync(
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ) as MainActivity
        val pageDeadline = SystemClock.uptimeMillis() + 12000
        var pageReady = false
        while (!pageReady && SystemClock.uptimeMillis() < pageDeadline) {
            instrument.runOnMainSync {
                pageReady = activity.hasWindowFocus() && activity.webView.progress == 100
            }
            if (!pageReady) SystemClock.sleep(80)
        }
        assertTrue("The real ledger page did not finish loading", pageReady)
        val until = SystemClock.uptimeMillis() + 7000
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < until) SystemClock.sleep(80)
        val banner = RecognitionBanner(requireNotNull(ScreenCaptureService.current) { "Recognition service not connected" })
        fun captureWindow(name: String) {
            // show() enqueues work on the main looper; observe its result rather than guessing startup latency.
            var attached = false
            val deadline = SystemClock.uptimeMillis() + 4000
            while (!attached && SystemClock.uptimeMillis() < deadline) {
                instrument.runOnMainSync { attached = banner.attached }
                if (!attached) SystemClock.sleep(40)
            }
            assertTrue(banner.diagnostics().toString(), attached)
            SystemClock.sleep(240)
            save(name, requireNotNull(ui.takeScreenshot()))
        }
        try {
            banner.show("正在识别", loading = true)
            captureWindow("recognition")
            val posted = (context.applicationContext as LedgerApp).store.all().firstOrNull {
                it.state == RecordState.POSTED && it.note == "樱桃冰棍原料" && it.bill.amountCents == 1280L
            }
            assertNotNull("Save the anonymized pawpsicle supplies entry before capturing its capsule", posted)
            banner.show("已记账", recordId = requireNotNull(posted).id)
            captureWindow("record-capsule")
        } finally {
            instrument.runOnMainSync { banner.close() }
        }
    }
}
