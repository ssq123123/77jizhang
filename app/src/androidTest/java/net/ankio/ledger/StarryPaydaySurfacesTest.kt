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
import net.ankio.ledger.ui.MainActivity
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
class StarryPaydaySurfacesTest {
    private val inst = InstrumentationRegistry.getInstrumentation()
    private val context get() = inst.targetContext
    private fun save(name: String, bitmap: Bitmap) {
        File(context.cacheDir, "starry36-$name.png").outputStream().use {
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun providerSurfaces() {
        assertEquals("theme-36", AppAppearance.current(context).id)
        assertEquals(true, AppAppearance.isVipRequired("theme-36"))
        assertEquals(WidgetSkin.CLASSIC_PEACH, WidgetSharedSupport.resolveEffectiveSkin(WidgetSkin.STARRY_PAYDAY, false))
        val prefs = context.getSharedPreferences(WidgetSharedSupport.PREFS_NAME, Context.MODE_PRIVATE)
        val key = WidgetSharedSupport.KEY_WIDGET_SKIN
        val previous = prefs.getString(key, null)
        try {
            check(prefs.edit().remove(key).commit())
            assertEquals(WidgetSkin.STARRY_PAYDAY, WidgetSharedSupport.effectiveSkin(context))
            fun render(name: String, views: RemoteViews, image: Int, hit: Int) {
                inst.runOnMainSync {
                    val view = views.apply(context, FrameLayout(context))
                    assertTrue(!view.findViewById<View>(hit).contentDescription.isNullOrEmpty())
                    save(name, (view.findViewById<ImageView>(image).drawable as BitmapDrawable).bitmap)
                }
            }
            render("budget-widget", BudgetAppWidgetProvider.buildRemoteViews(context, BudgetAppWidgetProvider.readWidgetState(context)),
                R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
            render("compact-widget", CompactRecordAppWidgetProvider.buildRemoteViews(context, CompactRecordAppWidgetProvider.readWidgetState(context)),
                R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
            render("quick-widget", QuickTapAppWidgetProvider.buildRemoteViews(context, QuickTapAppWidgetProvider.readWidgetState(context)),
                R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
            WidgetSharedSupport.setSelectedSkin(context, WidgetSkin.MINT_SODA)
            assertEquals(WidgetSkin.MINT_SODA, WidgetSharedSupport.effectiveSkin(context))
        } finally {
            check(prefs.edit().putString(key, previous).commit())
        }
    }

    @Test fun recognitionWindow() {
        assertEquals("theme-36", AppAppearance.current(context).id)
        val ui = inst.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        val resolver = context.contentResolver
        val key = Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        val original = Settings.Secure.getString(resolver, key).orEmpty()
        val services = original.split(':').filter(String::isNotBlank)
        val own = services.single { ComponentName.unflattenFromString(it)?.packageName == context.packageName }
        // Instrumentation kills the target process. Reconnect only an already enabled service.
        if (ScreenCaptureService.current == null) {
            ui.adoptShellPermissionIdentity(android.Manifest.permission.WRITE_SECURE_SETTINGS)
            try {
                check(Settings.Secure.putString(resolver, key, (services - own).joinToString(":")))
                SystemClock.sleep(360)
            } finally {
                try { check(Settings.Secure.putString(resolver, key, original)) }
                finally { ui.dropShellPermissionIdentity() }
            }
        }
        context.startActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val deadline = SystemClock.uptimeMillis() + 6000
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < deadline) SystemClock.sleep(100)
        val banner = RecognitionBanner(requireNotNull(ScreenCaptureService.current))
        fun captureWindow(name: String) {
            // WindowManager may accept the window before the first traversal attaches it.
            var attached = false
            val end = SystemClock.uptimeMillis() + 10000
            do {
                inst.runOnMainSync { attached = banner.attached }
                if (!attached) SystemClock.sleep(80)
            } while (!attached && SystemClock.uptimeMillis() < end)
            assertTrue(banner.diagnostics().toString(), attached)
            SystemClock.sleep(500)
            save(name, requireNotNull(ui.takeScreenshot()))
        }
        try {
            banner.show("正在识别", loading = true)
            captureWindow("recognition")
            val record = (context.applicationContext as LedgerApp).store.all().firstOrNull {
                it.state == RecordState.POSTED && it.bill.direction != null && it.bill.amountCents != null
            }
            if (record != null) {
                banner.show("已记账", recordId = record.id)
                captureWindow("recognition-result")
            }
        } finally {
            inst.runOnMainSync { banner.close() }
        }
    }
}

