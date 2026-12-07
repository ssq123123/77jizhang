package net.ankio.ledger

import android.app.UiAutomation
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.SystemClock
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.PopupWindow
import android.widget.RemoteViews
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import net.ankio.ledger.capture.RecognitionBanner
import net.ankio.ledger.capture.ScreenCaptureService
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
class JuxialouSurfaceTest {
    private val instrument = InstrumentationRegistry.getInstrumentation()
    private val context: Context get() = instrument.targetContext
    private fun save(name: String, bitmap: Bitmap) {
        File(context.cacheDir, "jux34-$name.png").outputStream().use {
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
    }

    @Test fun currentWidgetProviders() {
        assertEquals("theme-34", AppAppearance.current(context).id)
        val prefs = context.getSharedPreferences(WidgetSharedSupport.PREFS_NAME, Context.MODE_PRIVATE)
        val key = WidgetSharedSupport.KEY_WIDGET_SKIN
        val original = prefs.getString(key, null)
        val manager = AppWidgetManager.getInstance(context)
        val ui = instrument.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        try {
            check(prefs.edit().remove(key).commit())
            assertEquals(WidgetSkin.JUXIALOU_CHEF, WidgetSharedSupport.effectiveSkin(context))
            assertEquals(WidgetSkin.CLASSIC_PEACH, WidgetSharedSupport.effectiveSkin(context, false))
            fun present(name: String, provider: Class<*>, views: RemoteViews, image: Int, action: Int): Boolean {
                instrument.runOnMainSync {
                    val root = views.apply(context, FrameLayout(context))
                    assertTrue(!root.findViewById<View>(action).contentDescription.isNullOrBlank())
                    save(name, (root.findViewById<ImageView>(image).drawable as BitmapDrawable).bitmap)
                }
                val ids = manager.getAppWidgetIds(ComponentName(context, provider))
                if (ids.isNotEmpty()) manager.updateAppWidget(ids, views)
                return ids.isNotEmpty()
            }
            val pinned = listOf(
                present("budget", BudgetAppWidgetProvider::class.java, BudgetAppWidgetProvider.buildRemoteViews(context, BudgetAppWidgetProvider.readWidgetState(context)), R.id.widget_budget_canvas, R.id.widget_hit_budget_body),
                present("compact", CompactRecordAppWidgetProvider::class.java, CompactRecordAppWidgetProvider.buildRemoteViews(context, CompactRecordAppWidgetProvider.readWidgetState(context)), R.id.compact_widget_canvas, R.id.compact_widget_body_hit),
                present("quick", QuickTapAppWidgetProvider::class.java, QuickTapAppWidgetProvider.buildRemoteViews(context, QuickTapAppWidgetProvider.readWidgetState(context)), R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
            )
            if (pinned.any { it }) {
                context.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                SystemClock.sleep(800)
                save("launcher", requireNotNull(ui.takeScreenshot()))
            }
            WidgetSharedSupport.setSelectedSkin(context, WidgetSkin.MINT_SODA)
            assertEquals(WidgetSkin.MINT_SODA, WidgetSharedSupport.effectiveSkin(context))
        } finally {
            check(prefs.edit().putString(key, original).commit())
        }
    }

    @Test fun recognitionViewOnLedgerWindow() {
        val appearance = AppAppearance.current(context)
        assertEquals("theme-34", appearance.id)
        val activity = instrument.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) as MainActivity
        val ui = instrument.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        val deadline = SystemClock.uptimeMillis() + 12000
        var homeVisible = false
        while (!homeVisible && SystemClock.uptimeMillis() < deadline) {
            val read = CountDownLatch(1)
            instrument.runOnMainSync {
                activity.webView.evaluateJavascript("document.visibilityState === 'visible' && !!document.querySelector('#hub-month-budget button') && document.querySelector('#home .hub-icon img')?.naturalWidth > 0") {
                    homeVisible = it == "true"
                    read.countDown()
                }
            }
            check(read.await(2, TimeUnit.SECONDS))
            if (!homeVisible) SystemClock.sleep(120)
        }
        assertTrue("The real home page must render before photographing the native banner", homeVisible)
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT
        lateinit var popup: PopupWindow
        try {
            instrument.runOnMainSync {
                popup = PopupWindow(appearance.recognitionBanner(activity, "正在识别", true), wrap, wrap).apply {
                    showAtLocation(activity.window.decorView, Gravity.TOP or Gravity.CENTER_HORIZONTAL, 0,
                        (36 * activity.resources.displayMetrics.density).toInt())
                }
            }
            instrument.waitForIdleSync()
            SystemClock.sleep(500)
            assertTrue(popup.contentView.isAttachedToWindow)
            save("recognition-view", requireNotNull(ui.takeScreenshot()))
        } finally {
            instrument.runOnMainSync { popup.dismiss(); activity.finish() }
        }
    }

    @Test fun recognitionWindow() {
        assertEquals("theme-34", AppAppearance.current(context).id)
        val ui = instrument.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        assumeTrue("Recognition service is not connected on this device", ScreenCaptureService.current != null)
        context.startActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val end = SystemClock.uptimeMillis() + 5000
        while (ScreenCaptureService.current == null && SystemClock.uptimeMillis() < end) SystemClock.sleep(100)
        val banner = RecognitionBanner(requireNotNull(ScreenCaptureService.current))
        try {
            banner.show("正在识别", loading = true)
            SystemClock.sleep(450)
            assertTrue(banner.attached)
            save("recognition", requireNotNull(ui.takeScreenshot()))
        } finally { instrument.runOnMainSync { banner.close() } }
    }
}
