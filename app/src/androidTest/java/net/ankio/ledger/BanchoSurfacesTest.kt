package net.ankio.ledger

import android.app.UiAutomation
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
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
import net.ankio.ledger.ui.theme.AppAppearance
import net.ankio.ledger.ui.widget.BudgetAppWidgetProvider
import net.ankio.ledger.ui.widget.CompactRecordAppWidgetProvider
import net.ankio.ledger.ui.widget.QuickTapAppWidgetProvider
import net.ankio.ledger.ui.widget.WidgetSharedSupport
import net.ankio.ledger.ui.widget.WidgetSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BanchoSurfacesTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val app get() = instrumentation.targetContext
    private fun shot(key: String, bitmap: Bitmap) {
        File(app.cacheDir, "bancho31-$key.png").outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }

    @Test fun widgetsUseTheCurrentLedgerAndKeepTheirActions() {
        assertEquals("theme-31", AppAppearance.current(app).id)
        assertTrue(AppAppearance.isVipRequired("theme-31"))
        assertEquals(WidgetSkin.BANCHO_SUSHI, WidgetSharedSupport.effectiveSkin(app))
        assertEquals(WidgetSkin.CLASSIC_PEACH, WidgetSharedSupport.resolveEffectiveSkin(WidgetSkin.BANCHO_SUSHI, false))
        fun capture(key: String, views: RemoteViews, picture: Int, action: Int) = instrumentation.runOnMainSync {
            val root = views.apply(app, FrameLayout(app))
            assertTrue(root.findViewById<View>(action).isClickable)
            assertTrue(!root.findViewById<View>(action).contentDescription.isNullOrBlank())
            shot(key, (root.findViewById<ImageView>(picture).drawable as BitmapDrawable).bitmap)
        }
        capture("budget", BudgetAppWidgetProvider.buildRemoteViews(app, BudgetAppWidgetProvider.readWidgetState(app)),
            R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        capture("compact", CompactRecordAppWidgetProvider.buildRemoteViews(app, CompactRecordAppWidgetProvider.readWidgetState(app)),
            R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        capture("quick", QuickTapAppWidgetProvider.buildRemoteViews(app, QuickTapAppWidgetProvider.readWidgetState(app)),
            R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
    }

    @Test fun mountedRecognitionWindow() {
        assertEquals("theme-31", AppAppearance.current(app).id)
        val ui = instrumentation.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        val resolver = app.contentResolver
        val key = Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        val original = Settings.Secure.getString(resolver, key).orEmpty()
        val services = original.split(':').filter(String::isNotBlank)
        val authorized = services.single { ComponentName.unflattenFromString(it)?.packageName == app.packageName }
        if (ScreenCaptureService.current == null) {
            // Instrumentation restarts the process. Rebind only the pre-authorized ledger service.
            ui.adoptShellPermissionIdentity(android.Manifest.permission.WRITE_SECURE_SETTINGS)
            try {
                check(Settings.Secure.putString(resolver, key, (services - authorized).joinToString(":")))
                SystemClock.sleep(400)
            } finally {
                try { check(Settings.Secure.putString(resolver, key, original)) } finally { ui.dropShellPermissionIdentity() }
            }
        }
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        app.startActivity(home)
        // The app's visibility-filtered PackageManager can resolve Settings' fallback HOME, not the actual role holder.
        val resolved = ui.executeShellCommand("cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME")
        val launcher = android.os.ParcelFileDescriptor.AutoCloseInputStream(resolved).bufferedReader().use {
            it.readLines().last { line -> '/' in line }.substringBefore('/').trim()
        }
        val homeDeadline = SystemClock.uptimeMillis() + 6000
        while (ui.rootInActiveWindow?.packageName != launcher && SystemClock.uptimeMillis() < homeDeadline) SystemClock.sleep(120)
        assertEquals(launcher, ui.rootInActiveWindow?.packageName)
        SystemClock.sleep(500)
        val desktop = requireNotNull(ui.takeScreenshot())
        val deadline = SystemClock.uptimeMillis() + 5000
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < deadline) SystemClock.sleep(120)
        val banner = RecognitionBanner(requireNotNull(ScreenCaptureService.current))
        fun awaitFrame() {
            val until = SystemClock.uptimeMillis() + 6000
            var attached = false
            do {
                instrumentation.runOnMainSync { attached = banner.attached }
                if (attached) break
                SystemClock.sleep(90)
            } while (SystemClock.uptimeMillis() < until)
            assertTrue(banner.diagnostics().toString(), attached)
            SystemClock.sleep(460)
        }
        try {
            instrumentation.waitForIdleSync()
            banner.show("正在识别", loading = true)
            awaitFrame()
            // WindowManager attachment precedes the compositor frame; check the actual visible banner band.
            val drawnUntil = SystemClock.uptimeMillis() + 5500
            var screenshot: Bitmap
            var changed: Int
            do {
                screenshot = requireNotNull(ui.takeScreenshot())
                changed = 0
                for (y in desktop.height / 60 until desktop.height / 8 step 5) {
                    for (x in desktop.width / 3 until desktop.width * 2 / 3 step 5) {
                        val before = desktop.getPixel(x, y)
                        val after = screenshot.getPixel(x, y)
                        if (kotlin.math.abs(android.graphics.Color.red(before) - android.graphics.Color.red(after)) +
                            kotlin.math.abs(android.graphics.Color.blue(before) - android.graphics.Color.blue(after)) > 62) changed++
                    }
                }
                if (changed > 80) break
                SystemClock.sleep(100)
            } while (SystemClock.uptimeMillis() < drawnUntil)
            assertTrue("No recognition pixels over the launcher", changed > 80)
            shot("recognition", screenshot)
            val record = (app.applicationContext as LedgerApp).store.all().firstOrNull {
                it.state == RecordState.POSTED && it.bill.direction != null && it.bill.amountCents != null
            } ?: return
            banner.show("已记账", recordId = record.id)
            awaitFrame()
            shot("record-overlay", requireNotNull(ui.takeScreenshot()))
        } finally { instrumentation.runOnMainSync { banner.close() } }
    }
}

