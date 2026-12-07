package net.ankio.ledger

import android.app.UiAutomation
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.os.ParcelFileDescriptor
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
class EggyIslandSurfacesTest {
    private val instrument = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrument.targetContext

    private fun save(name: String, bitmap: Bitmap) {
        File(context.cacheDir, "eggy37-$name.png").outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }

    @Test fun installedWidgetProviders() {
        assertEquals("theme-37", AppAppearance.current(context).id)
        val prefs = context.getSharedPreferences(WidgetSharedSupport.PREFS_NAME, Context.MODE_PRIVATE)
        val key = WidgetSharedSupport.KEY_WIDGET_SKIN
        val before = prefs.getString(key, null)
        try {
            assertTrue(prefs.edit().remove(key).commit())
            assertEquals(WidgetSkin.EGGY_RAINBOW_HOUSE, WidgetSharedSupport.effectiveSkin(context))
            assertEquals(WidgetSkin.CLASSIC_PEACH, WidgetSharedSupport.effectiveSkin(context, false))
            fun capture(name: String, views: RemoteViews, image: Int, hit: Int) {
                instrument.runOnMainSync {
                    val root = views.apply(context, FrameLayout(context))
                    assertTrue(!root.findViewById<View>(hit).contentDescription.isNullOrBlank())
                    save(name, (root.findViewById<ImageView>(image).drawable as BitmapDrawable).bitmap)
                }
            }
            capture("budget", BudgetAppWidgetProvider.buildRemoteViews(context, BudgetAppWidgetProvider.readWidgetState(context)), R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
            capture("compact", CompactRecordAppWidgetProvider.buildRemoteViews(context, CompactRecordAppWidgetProvider.readWidgetState(context)), R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
            capture("quicktap", QuickTapAppWidgetProvider.buildRemoteViews(context, QuickTapAppWidgetProvider.readWidgetState(context)), R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
            WidgetSharedSupport.setSelectedSkin(context, WidgetSkin.MINT_SODA)
            assertEquals(WidgetSkin.MINT_SODA, WidgetSharedSupport.effectiveSkin(context))
        } finally {
            assertTrue(prefs.edit().putString(key, before).commit())
        }
    }

    @Test fun attachedRecognitionCapsule() {
        assertEquals("theme-37", AppAppearance.current(context).id)
        val ui = instrument.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        val key = Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        val resolver = context.contentResolver
        val original = Settings.Secure.getString(resolver, key).orEmpty()
        val services = original.split(':').filter(String::isNotBlank)
        val own = services.single { ComponentName.unflattenFromString(it)?.packageName == context.packageName }
        if (ScreenCaptureService.current == null) {
            // Instrumentation restarts the process. Rebind only its already-enabled service.
            ui.adoptShellPermissionIdentity(android.Manifest.permission.WRITE_SECURE_SETTINGS)
            try {
                check(Settings.Secure.putString(resolver, key, (services - own).joinToString(":")))
                SystemClock.sleep(450)
            } finally {
                try { check(Settings.Secure.putString(resolver, key, original)) } finally { ui.dropShellPermissionIdentity() }
            }
        }
        context.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        ui.waitForIdle(350, 4000)
        val end = SystemClock.uptimeMillis() + 6000
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < end) SystemClock.sleep(100)
        val banner = RecognitionBanner(requireNotNull(ScreenCaptureService.current))
        fun captureOverlay(name: String) {
            // show() posts to main. A cold Activity can otherwise outlast a fixed sleep.
            instrument.runOnMainSync {}
            val deadline = SystemClock.uptimeMillis() + 3500
            while (!banner.attached && SystemClock.uptimeMillis() < deadline) SystemClock.sleep(50)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            SystemClock.sleep(480)
            val image = ParcelFileDescriptor.AutoCloseInputStream(ui.executeShellCommand("screencap -p")).use {
                requireNotNull(BitmapFactory.decodeStream(it))
            }
            try { save(name, image) } finally { image.recycle() }
        }
        try {
            banner.show("正在识别", loading = true)
            captureOverlay("recognition")
            val record = (context.applicationContext as LedgerApp).store.all().firstOrNull {
                it.state == RecordState.POSTED && it.bill.direction != null && it.bill.amountCents != null
            }
            if (record != null) {
                banner.show("已记账", recordId = record.id)
                captureOverlay("record")
            }
        } finally {
            instrument.runOnMainSync { banner.close() }
        }
    }
}
