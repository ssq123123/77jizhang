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
class SpendingCourtSurfacesTest {
    private val instrument = InstrumentationRegistry.getInstrumentation()
    private val app: Context get() = instrument.targetContext

    private fun shot(name: String, bitmap: Bitmap) {
        File(app.cacheDir, "court35-$name.png").outputStream().use {
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun providersAndRecognitionOnAppliedTheme() {
        assertEquals("theme-35", AppAppearance.current(app).id)
        assertTrue(AppAppearance.isVipRequired("theme-35"))
        assertEquals(WidgetSkin.ACE_COURT, WidgetSharedSupport.effectiveSkin(app))
        assertEquals(WidgetSkin.CLASSIC_PEACH, WidgetSharedSupport.resolveEffectiveSkin(WidgetSkin.ACE_COURT, false))
        val prefs = app.getSharedPreferences(WidgetSharedSupport.PREFS_NAME, Context.MODE_PRIVATE)
        val skinKey = WidgetSharedSupport.KEY_WIDGET_SKIN
        val priorSkin = prefs.getString(skinKey, null)
        try {
            check(prefs.edit().remove(skinKey).commit())
            assertEquals(WidgetSkin.ACE_COURT, WidgetSharedSupport.selectedSkin(app))
            assertEquals(WidgetSkin.ACE_COURT, WidgetSharedSupport.effectiveSkin(app, true))
            WidgetSharedSupport.setSelectedSkin(app, WidgetSkin.MINT_SODA)
            assertEquals(WidgetSkin.MINT_SODA, WidgetSharedSupport.effectiveSkin(app, true))
        } finally {
            check(prefs.edit().putString(skinKey, priorSkin).commit())
        }
        fun provider(name: String, view: RemoteViews, draw: Int, target: Int) {
            instrument.runOnMainSync {
                val host = view.apply(app, FrameLayout(app))
                assertTrue(!host.findViewById<View>(target).contentDescription.isNullOrBlank())
                shot(name, (host.findViewById<ImageView>(draw).drawable as BitmapDrawable).bitmap)
            }
        }
        provider("budget", BudgetAppWidgetProvider.buildRemoteViews(app, BudgetAppWidgetProvider.readWidgetState(app)),
            R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
        provider("compact", CompactRecordAppWidgetProvider.buildRemoteViews(app, CompactRecordAppWidgetProvider.readWidgetState(app)),
            R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
        provider("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(app, QuickTapAppWidgetProvider.readWidgetState(app)),
            R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
        val ui = instrument.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        val resolver = app.contentResolver
        val key = Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        val original = Settings.Secure.getString(resolver, key).orEmpty()
        val services = original.split(':').filter(String::isNotBlank)
        val own = services.single { ComponentName.unflattenFromString(it)?.packageName == app.packageName }
        // The runner restarts the app. Rebind only its previously enabled service.
        if (ScreenCaptureService.current == null) {
            ui.adoptShellPermissionIdentity(android.Manifest.permission.WRITE_SECURE_SETTINGS)
            try {
                check(Settings.Secure.putString(resolver, key, (services - own).joinToString(":")))
                SystemClock.sleep(420)
            } finally {
                try { check(Settings.Secure.putString(resolver, key, original)) }
                finally { ui.dropShellPermissionIdentity() }
            }
        }
        app.startActivity(Intent(app, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val deadline = SystemClock.uptimeMillis() + 8000
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < deadline) SystemClock.sleep(100)
        val banner = RecognitionBanner(requireNotNull(ScreenCaptureService.current))
        fun captureOverlay(name: String, show: () -> Unit) {
            instrument.runOnMainSync { show() }
            val end = SystemClock.uptimeMillis() + 6000
            var attached = false
            do {
                instrument.runOnMainSync { attached = banner.attached }
                if (!attached) SystemClock.sleep(60)
            } while (!attached && SystemClock.uptimeMillis() < end)
            assertTrue(banner.diagnostics().toString(), attached)
            SystemClock.sleep(180)
            shot(name, requireNotNull(ui.takeScreenshot()))
        }
        try {
            captureOverlay("recognizing") { banner.show("正在识别", loading = true) }
            val existing = (app.applicationContext as LedgerApp).store.all().firstOrNull {
                it.state == RecordState.POSTED && it.bill.direction != null && it.bill.amountCents != null
            }
            if (existing != null) {
                captureOverlay("posted") { banner.show("已记账", recordId = existing.id) }
            }
        } finally {
            instrument.runOnMainSync { banner.close() }
        }
    }
}
