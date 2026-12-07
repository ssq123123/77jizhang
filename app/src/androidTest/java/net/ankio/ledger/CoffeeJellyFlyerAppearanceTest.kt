package net.ankio.ledger

import android.content.Context
import android.graphics.BitmapFactory
import android.view.ContextThemeWrapper
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import net.ankio.ledger.ui.theme.NativePanelId
import net.ankio.ledger.ui.theme.coffeejellyflyer.CoffeeJellyFlyerAppearance
import net.ankio.ledger.ui.widget.WidgetSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CoffeeJellyFlyerAppearanceTest {
    @Test
    fun desktopAndCategoryConsumersHaveTheirPublishedArtwork() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appearance = CoffeeJellyFlyerAppearance
        val skin = WidgetSkin.entries.single { it.themePack == appearance.id }
        assertEquals("coffee_jelly_flyer", skin.id)
        assertTrue(skin.vipOnly && appearance.isVipTheme)
        val assets = context.assets
        val root = "web/themes/${appearance.id}/assets/"
        val categories = requireNotNull(assets.list("web/themes/theme-2/assets/category-icons")).filter { it.endsWith(".png") }
        assertEquals(categories.toSet(), requireNotNull(assets.list(root + "category-icons")).toSet())
        val files = categories.map { "category-icons/$it" } +
            listOf("objects/widget-mark.webp", "objects/widget-add.webp", "objects/widget-voice.webp", "objects/privacy-lock.webp")
        for (name in files) {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            assets.open(root + name).use { BitmapFactory.decodeStream(it, null, bounds) }
            assertTrue(name, bounds.outWidth > 0 && bounds.outHeight > 0)
        }
    }

    @Test
    fun decorationsLeaveTheNativeHeadingAndRecognitionMessagesIntact() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appearance = CoffeeJellyFlyerAppearance
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val themed = ContextThemeWrapper(context, appearance.windowStyle)
            for (surface in NativePanelId.entries) {
                val panel = appearance.panel(themed, surface, surface.name, "")
                val heading = panel.content.rootView.findViewWithTag<LinearLayout>("mint-heading")
                val art = heading.getChildAt(0) as ImageView
                assertNotNull(art.drawable)
                assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_NO, art.importantForAccessibility)
                panel.dismiss()
            }
            for ((loading, message) in listOf(true to "正在识别", false to "识别失败")) {
                val banner = appearance.recognitionBanner(themed, message, loading) as LinearLayout
                assertEquals(message, (banner.getChildAt(1) as TextView).text.toString())
                assertEquals(View.ACCESSIBILITY_LIVE_REGION_POLITE, banner.accessibilityLiveRegion)
            }
        }
    }
}
