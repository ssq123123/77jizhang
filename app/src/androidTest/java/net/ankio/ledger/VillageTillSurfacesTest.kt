package net.ankio.ledger

import android.app.UiAutomation
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.ParcelFileDescriptor
import android.graphics.drawable.BitmapDrawable
import android.os.SystemClock
import android.provider.Settings
import android.content.ComponentName
import android.view.View
import android.view.accessibility.AccessibilityWindowInfo
import android.view.accessibility.AccessibilityNodeInfo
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
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VillageTillSurfacesTest {
    private val runner = InstrumentationRegistry.getInstrumentation()
    private val context get() = runner.targetContext
    private fun save(name: String, bitmap: Bitmap) {
        File(context.cacheDir, "village33-$name.png").outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    }

    @Test fun captureWidgets() {
        assertEquals("theme-33", AppAppearance.current(context).id)
        assertTrue(AppAppearance.isVipRequired("theme-33"))
        assertEquals(WidgetSkin.CLASSIC_PEACH, WidgetSharedSupport.resolveEffectiveSkin(WidgetSkin.VILLAGE_TILL, false))
        val prefs = context.getSharedPreferences(WidgetSharedSupport.PREFS_NAME, Context.MODE_PRIVATE)
        val key = WidgetSharedSupport.KEY_WIDGET_SKIN
        val previous = prefs.getString(key, null)
        try {
            // Check the automatic skin path without overwriting the user's explicit choice.
            assertTrue(prefs.edit().remove(key).commit())
            assertEquals(WidgetSkin.VILLAGE_TILL, WidgetSharedSupport.effectiveSkin(context))
            fun render(name: String, views: RemoteViews, canvasId: Int, hitId: Int) {
                runner.runOnMainSync {
                    val root = views.apply(context, FrameLayout(context))
                    assertFalse(root.findViewById<View>(hitId).contentDescription.isNullOrBlank())
                    save(name, (root.findViewById<ImageView>(canvasId).drawable as BitmapDrawable).bitmap)
                }
            }
            render("budget", BudgetAppWidgetProvider.buildRemoteViews(context, BudgetAppWidgetProvider.readWidgetState(context)), R.id.widget_budget_canvas, R.id.widget_hit_budget_body)
            render("compact", CompactRecordAppWidgetProvider.buildRemoteViews(context, CompactRecordAppWidgetProvider.readWidgetState(context)), R.id.compact_widget_canvas, R.id.compact_widget_body_hit)
            render("quick", QuickTapAppWidgetProvider.buildRemoteViews(context, QuickTapAppWidgetProvider.readWidgetState(context)), R.id.quick_tap_widget_canvas, R.id.quick_tap_btn_voice)
            WidgetSharedSupport.setSelectedSkin(context, WidgetSkin.MINT_SODA)
            assertEquals(WidgetSkin.MINT_SODA, WidgetSharedSupport.effectiveSkin(context))
        } finally {
            assertTrue(prefs.edit().putString(key, previous).commit())
            BudgetAppWidgetProvider.notifyChanged(context)
        }
    }
    @Test fun captureRecognition() {
        assertEquals("theme-33", AppAppearance.current(context).id)
        val automation = runner.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        automation.serviceInfo = automation.serviceInfo.apply { flags = flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS }
        val resolver = context.contentResolver
        val setting = Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        val old = Settings.Secure.getString(resolver, setting).orEmpty()
        val own = old.split(':').find { ComponentName.unflattenFromString(it)?.packageName == context.packageName }
        assertNotNull("Recognition service must previously be authorized", own)
        if (ScreenCaptureService.current == null) {
            // Instrumentation restarts the app. Rebind only its already-enabled service.
            automation.adoptShellPermissionIdentity(android.Manifest.permission.WRITE_SECURE_SETTINGS)
            try {
                check(Settings.Secure.putString(resolver, setting, old.split(':').filter { it != own }.joinToString(":")))
                SystemClock.sleep(350)
            } finally {
                try { check(Settings.Secure.putString(resolver, setting, old)) }
                finally { automation.dropShellPermissionIdentity() }
            }
        }
        fun shellText(cmd: String) = ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand(cmd)).bufferedReader().use { it.readText().trim() }
        fun screen() = ParcelFileDescriptor.AutoCloseInputStream(automation.executeShellCommand("screencap -p")).use {
            requireNotNull(BitmapFactory.decodeStream(it))
        }
        val launcher = shellText("cmd role get-role-holders android.app.role.HOME")
        context.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        val until = SystemClock.uptimeMillis() + 6000
        while ((ScreenCaptureService.current == null || automation.rootInActiveWindow?.packageName?.toString() != launcher) && SystemClock.uptimeMillis() < until) SystemClock.sleep(80)
        assertEquals(launcher, automation.rootInActiveWindow?.packageName?.toString())
        automation.waitForIdle(300, 4000)
        val before = screen()
        fun captureChange(name: String) {
            val limit = SystemClock.uptimeMillis() + 2200
            do {
                val frame = screen()
                var changed = 0
                for (y in frame.height/45 until frame.height/3 step 4) for (x in frame.width/5 until frame.width*4/5 step 4) {
                    if (before.getPixel(x,y) != frame.getPixel(x,y)) changed++
                }
                if (changed > 160) {
                    try { save(name, frame) } finally { frame.recycle() }
                    return
                }
                frame.recycle()
                SystemClock.sleep(65)
            } while (SystemClock.uptimeMillis() < limit)
            error("The $name overlay did not appear in the system compositor")
        }
        fun action(label: String) = automation.windows.filter { it.type == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY }
            .asSequence().flatMap { it.root?.findAccessibilityNodeInfosByText(label).orEmpty().asSequence() }
            .firstOrNull { it.isVisibleToUser && it.isClickable }
        val banner = RecognitionBanner(requireNotNull(ScreenCaptureService.current))
        try {
            banner.show("正在识别", loading = true)
            SystemClock.sleep(650)
            assertTrue(banner.diagnostics().toString(), banner.attached)
            captureChange("recognition")
            val store = (context.applicationContext as LedgerApp).store
            val posted = store.all().firstOrNull { it.bookUid == store.activeBookUid() && it.state == RecordState.POSTED && it.bill.direction != null && it.bill.amountCents != null }
            if (posted != null) {
                banner.show("已记账", recordId = posted.id)
                SystemClock.sleep(650)
                assertTrue(banner.attached)
                captureChange("feedback")
                action("点击展开快捷修改")?.let { button ->
                    assertTrue(button.performAction(AccessibilityNodeInfo.ACTION_CLICK))
                    SystemClock.sleep(550)
                    assertNotNull(action("收起面板"))
                    captureChange("expanded")
                }
            }
        } finally {
            before.recycle()
            runner.runOnMainSync { banner.close() }
            context.startActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}
