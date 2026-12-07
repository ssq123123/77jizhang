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
import android.content.Intent
import android.provider.Settings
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
import org.junit.Assume.assumeNotNull
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MoleManorSurfacesTest {
    private val instrument = InstrumentationRegistry.getInstrumentation()
    private val context: Context get() = instrument.targetContext

    private fun save(name: String, bitmap: Bitmap) {
        File(context.cacheDir, "mole24-$name.png").outputStream().use {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun renderProvidersAndRecognitionFeedback() {
        val appearance = AppAppearance.current(context)
        assumeTrue("Select the manor before capturing its surfaces", appearance.id == "theme-24")
        assumeTrue("Respect the explicitly selected widget skin", WidgetSharedSupport.selectedSkin(context) == WidgetSkin.MOLE_BEAN_BANK)
        assertEquals(WidgetSkin.MOLE_BEAN_BANK, WidgetSharedSupport.effectiveSkin(context))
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

    @Test fun showExistingServiceOverlay() {
        assumeTrue("Select the manor before checking its overlay", AppAppearance.current(context).id == "theme-24")
        val ui = instrument.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        // Instrumentation restarts the app. Rebind its own service only if it was already authorized.
        val resolver = context.contentResolver
        val key = Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        val original = Settings.Secure.getString(resolver, key).orEmpty()
        val services = original.split(':').filter(String::isNotBlank)
        val own = services.singleOrNull { ComponentName.unflattenFromString(it)?.packageName == context.packageName }
        assumeNotNull("Recognition service not enabled", own)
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
        context.startActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val end = SystemClock.uptimeMillis() + 4000
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < end) SystemClock.sleep(100)
        val service = ScreenCaptureService.current
        assumeNotNull("No already-connected recognition service", service)
        val banner = RecognitionBanner(requireNotNull(service))
        try {
            banner.show("正在识别", loading = true)
            SystemClock.sleep(430)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            save("overlay", requireNotNull(ui.takeScreenshot()))
            val record = (context.applicationContext as LedgerApp).store.all().firstOrNull {
                it.state == RecordState.POSTED && it.bill.direction != null && it.bill.amountCents != null
            }
            if (record != null) {
                banner.show("已记账", recordId = record.id)
                SystemClock.sleep(430)
                assertTrue(banner.diagnostics().toString(), banner.attached)
                save("record-overlay", requireNotNull(ui.takeScreenshot()))
            }
        } finally {
            instrument.runOnMainSync { banner.close() }
        }
    }
}
