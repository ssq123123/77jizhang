package net.ankio.ledger.ui.theme

import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.graphics.RectF
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import net.ankio.ledger.ui.MainActivity
import net.ankio.ledger.ui.theme.willowplumbob.WillowPlumbobAppearance
import net.ankio.ledger.ui.theme.grizzcogoldenegg.GrizzcoGoldenEggAppearance
import net.ankio.ledger.ui.theme.pelletmaze.PelletMazeAppearance
import net.ankio.ledger.ui.theme.coffeejellyflyer.CoffeeJellyFlyerAppearance
import net.ankio.ledger.ui.theme.darumacoincart.DarumaCoinCartAppearance
import net.ankio.ledger.ui.theme.grapevinegoldseed.GrapevineGoldSeedAppearance
import net.ankio.ledger.ui.theme.pinegrovehoneywages.PinegroveHoneyWagesAppearance
import net.ankio.ledger.ui.theme.redwoodcooptote.RedwoodCoopToteAppearance
import net.ankio.ledger.ui.theme.marmaladesuitcase.MarmaladeSuitcaseAppearance
import net.ankio.ledger.ui.theme.bagendarkenstone.BagendArkenstoneAppearance
import net.ankio.ledger.ui.theme.nineteenth.EmeraldExchangeAppearance
import net.ankio.ledger.ui.theme.eighteenth.HyruleAppearance
import net.ankio.ledger.ui.theme.sixteenth.PalaceAppearance
import net.ankio.ledger.ui.theme.seventeenth.BellsIslandAppearance
import net.ankio.ledger.ui.theme.twentieth.WorldBankAppearance
import net.ankio.ledger.ui.theme.twentythird.B612Appearance
import net.ankio.ledger.ui.theme.twentysecond.MisaeAppearance
import net.ankio.ledger.ui.theme.twentyfirst.TopazAppearance
import net.ankio.ledger.ui.theme.twentyseventh.PeanutVaultAppearance
import net.ankio.ledger.ui.theme.thirtythird.VillageTillAppearance
import net.ankio.ledger.ui.theme.thirtysixth.StarryPaydayAppearance
import net.ankio.ledger.ui.theme.fortyeighth.ArendelleAppearance
import net.ankio.ledger.ui.theme.fortyninth.CampD20Appearance
import net.ankio.ledger.ui.theme.fiftysecond.ShohokuAppearance
import net.ankio.ledger.ui.theme.fortyseventh.ChuntianAppearance
import net.ankio.ledger.ui.theme.fortysixth.KairoAppearance
import net.ankio.ledger.ui.theme.fortyfifth.BrickVaultAppearance
import net.ankio.ledger.ui.theme.fortieth.MendlAppearance
import net.ankio.ledger.ui.theme.fortythird.YorozuyaAppearance
import net.ankio.ledger.ui.theme.fiftyseventh.SeineMenuAppearance
import net.ankio.ledger.ui.theme.fiftyeighth.DunhuangAppearance
import net.ankio.ledger.ui.theme.fiftieth.PixiuAppearance
import net.ankio.ledger.ui.theme.fiftyfourth.ButterbearAppearance
import net.ankio.ledger.ui.theme.fiftysixth.WonkaAppearance
import net.ankio.ledger.ui.theme.fiftythird.SubwayBoardAppearance
import net.ankio.ledger.ui.theme.fiftyfirst.UncleVaultAppearance
import net.ankio.ledger.ui.theme.fiftyfifth.YuzuOnsenAppearance
import net.ankio.ledger.ui.theme.fortysecond.NyankoAppearance
import net.ankio.ledger.ui.theme.fortyfourth.CarrotDefenseAppearance
import net.ankio.ledger.ui.theme.fortyfirst.TangerineAppearance
import net.ankio.ledger.ui.theme.thirtyseventh.EggyIslandAppearance
import net.ankio.ledger.ui.theme.thirtyfourth.JuxialouAppearance
import net.ankio.ledger.ui.theme.grassland.GrasslandAppearance
import net.ankio.ledger.ui.theme.thirtyninth.MoominHandbagAppearance
import net.ankio.ledger.ui.theme.thirtieth.KirbyMochiAppearance
import net.ankio.ledger.ui.theme.thirtyfirst.BanchoAppearance
import net.ankio.ledger.ui.theme.thirtysecond.MoonLabAppearance
import net.ankio.ledger.ui.theme.thirtyfifth.CourtAppearance
import net.ankio.ledger.ui.theme.twentyfourth.MoleManorAppearance
import net.ankio.ledger.ui.theme.twentyninth.SakuraJournalAppearance
import net.ankio.ledger.ui.theme.twentyfifth.ToyStoryAppearance
import net.ankio.ledger.ui.theme.twentyeighth.PawpsicleStandAppearance
import net.ankio.ledger.ui.theme.twentysixth.CheeseVaultAppearance
import net.ankio.ledger.ui.theme.fourteenth.MarigoldAppearance
import net.ankio.ledger.ui.theme.fifteenth.TongfuAppearance
import net.ankio.ledger.ui.theme.thirteenth.PokemonCenterAppearance
import net.ankio.ledger.ui.theme.twelfth.CloudPatisserieAppearance
import net.ankio.ledger.ui.theme.tenth.MahjongAppearance
import net.ankio.ledger.ui.theme.eleventh.WeedingAppearance
import net.ankio.ledger.ui.theme.ninth.BeikaOfficeAppearance
import net.ankio.ledger.ui.theme.classic.ClassicAppearance
import net.ankio.ledger.ui.theme.seventh.JourneyWestAppearance
import net.ankio.ledger.ui.theme.eighth.RiftShopAppearance
import net.ankio.ledger.ui.theme.fifth.PocketFarmAppearance
import net.ankio.ledger.ui.theme.sixth.QqFarmAppearance
import net.ankio.ledger.ui.theme.fourth.MilkyCatAppearance
import net.ankio.ledger.ui.theme.second.ThemeTwoAppearance
import net.ankio.ledger.ui.theme.third.ThemeThreeAppearance
import net.ankio.ledger.ui.theme.picniclens.PicnicLensAppearance
import net.ankio.ledger.ui.theme.neikuabacus.NeikuAbacusAppearance
import net.ankio.ledger.ui.theme.forestguild.ForestGuildAppearance
import net.ankio.ledger.ui.theme.cloverpostcards.CloverPostcardsAppearance
import net.ankio.ledger.ui.theme.palicocanteen.PalicoCanteenAppearance
import net.ankio.ledger.ui.theme.elixirvault.ElixirVaultAppearance
import net.ankio.ledger.ui.theme.bridgewalletcare.BridgeWalletCareAppearance
import net.ankio.ledger.ui.theme.storybookdoors.StorybookDoorsAppearance
import net.ankio.ledger.ui.theme.jadebunshop.JadeBunShopAppearance
import net.ankio.ledger.ui.theme.sundaylasagna.SundayLasagnaAppearance
import net.ankio.ledger.ui.theme.konohafrogpurse.KonohaFrogPurseAppearance
import net.ankio.ledger.ui.theme.elftravelgrimoire.ElfTravelGrimoireAppearance
import net.ankio.ledger.ui.theme.wisteriacharcoalledger.WisteriaCharcoalLedgerAppearance
import net.ankio.ledger.ui.theme.duogreenledger.DuoGreenLedgerAppearance
import net.ankio.ledger.ui.theme.cornercutletbank.CornerCutletBankAppearance
import net.ankio.ledger.ui.theme.acrylicheartvault.AcrylicHeartVaultAppearance
import net.ankio.ledger.ui.theme.whitebaseharo.WhitebaseHaroAppearance
import net.ankio.ledger.ui.theme.changancrystalvault.ChanganCrystalVaultAppearance
import net.ankio.ledger.ui.theme.arlessunflowers.ArlesSunflowersAppearance
import net.ankio.ledger.ui.theme.zitancuriovault.ZitanCurioVaultAppearance

import net.ankio.ledger.ui.theme.goosecity.GooseCityAppearance
import net.ankio.ledger.ui.theme.yuukacalculator.YuukaCalculatorAppearance
import net.ankio.ledger.ui.theme.wheatmerchant.WheatMerchantAppearance
import net.ankio.ledger.ui.theme.alchemywatch.AlchemyWatchAppearance
import net.ankio.ledger.ui.theme.bubblekart.BubbleKartAppearance
import net.ankio.ledger.ui.theme.peteravenuebank.PeterAvenueBankAppearance
import net.ankio.ledger.ui.theme.gummyairship.GummyAirshipAppearance
import net.ankio.ledger.ui.theme.woodlandhoneylarder.WoodlandHoneyLarderAppearance
import net.ankio.ledger.ui.theme.rabbitteachina.RabbitTeaChinaAppearance
import net.ankio.ledger.ui.theme.brownstonecookiejar.BrownstoneCookieJarAppearance

import net.ankio.ledger.ui.theme.lunarprism.LunarPrismAppearance
import net.ankio.ledger.ui.theme.attictandem.AtticTandemAppearance
import net.ankio.ledger.ui.theme.xihongcheque.XihongChequeAppearance
import net.ankio.ledger.ui.theme.nadoutongtravel.NadoutongTravelAppearance
import net.ankio.ledger.ui.theme.wumentreasure.WumenTreasureAppearance
import net.ankio.ledger.ui.theme.tutupocket.TutuPocketAppearance
import net.ankio.ledger.ui.theme.dunesilver.DuneSilverAppearance
import net.ankio.ledger.ui.theme.finishlinecrown.FinishlineCrownAppearance
import net.ankio.ledger.ui.theme.northseabirch.NorthseaBirchAppearance
import net.ankio.ledger.ui.theme.unicornchart.UnicornChartAppearance

internal interface NativeAppearance {
    val id: String
    val windowStyle: Int
    val canvas: Int
    val systemBar: Int
    val darkSystemIcons: Boolean
    val capsulePalette: net.ankio.ledger.capture.InteractiveCapsulePalette
    val isExtended: Boolean get() = id == "theme-2" || id == "theme-3"
    val isVipTheme: Boolean get() = id == "theme-3"
    fun panel(context: Context, surface: NativePanelId, title: String, subtitle: String): NativePanel
    fun recognitionBanner(context: Context, message: String, loading: Boolean): View
    fun backupConfirmation(context: Context): AlertDialog.Builder
}

internal enum class NativePanelId {
    DEBUG_CONNECTION, CSV_IMPORT, DISABLE_RECOGNITION, SHAKE_STATUS, WECHAT_RECOGNITION,
    PRIVACY, DIAGNOSTICS, ABOUT, LICENSES, OFFLINE_NOTICE
}

internal enum class PanelTone {
    WELL, SURFACE, PEACH, MINT, SKY, BUTTER, LAVENDER, DANGER
}

internal interface NativePanel {
    val dialog: Dialog
    val content: LinearLayout
    val ink: Int
    val muted: Int
    val accent: Int
    val isThemeTwo: Boolean get() = false
    fun fixedActions(vararg actions: View)
    fun dismiss()
    fun onPageDismiss(listener: () -> Unit)
    fun showEmbedded(activity: MainActivity, origin: RectF?, originRadius: Float? = null, pageTag: String = "embedded-panel-page")
    fun dp(value: Int): Int
    fun text(value: String, size: Int = 14, color: Int = ink, bold: Boolean = false): TextView
    fun label(value: String, parent: LinearLayout = content)
    fun button(value: String, primary: Boolean = false): Button
    fun action(value: String, primary: Boolean = false, click: () -> Unit): Button
    fun card(tone: PanelTone = PanelTone.WELL, parent: LinearLayout = content, block: LinearLayout.() -> Unit): LinearLayout {
        val box = LinearLayout(parent.context).apply { orientation = LinearLayout.VERTICAL }
        box.block()
        parent.addView(box, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        return box
    }
    fun badge(value: String, tone: PanelTone = PanelTone.PEACH): TextView = text(value, 12, muted, true)
    fun badgeRow(items: List<Pair<String, PanelTone>>, parent: LinearLayout = content) {
        if (items.isNotEmpty()) {
            parent.addView(
                text(items.joinToString(" · ") { it.first }, 12, muted, true).apply {
                    setPadding(0, dp(2), 0, dp(4))
                },
                LinearLayout.LayoutParams(-1, -2),
            )
        }
    }
    fun optionRow(value: String, selected: Boolean = false, parent: LinearLayout = content, click: () -> Unit): Button =
        button(value, false).apply {
            parent.addView(this, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) })
            setOnClickListener { click() }
        }
    fun show()
}

internal data class NewcomerThemeTrial(
    val used: Boolean,
    val active: Boolean,
    val eligible: Boolean,
    val themeId: String?,
    val expiresAtMs: Long,
    val remainingHours: Int,
)

internal object AppAppearance {
    private const val PREFS = "appearance"
    private const val KEY = "theme_id"
    private const val KEY_TRIAL_THEME = "first_use_trial_theme_id"
    private const val KEY_TRIAL_EXPIRES_AT = "first_use_trial_expires_at"
    private const val KEY_TRIAL_USED = "first_use_trial_used"
    const val NEWCOMER_TRIAL_DAYS = 3
    const val NEWCOMER_TRIAL_DURATION_MS = NEWCOMER_TRIAL_DAYS * 24L * 60L * 60L * 1000L
    const val HIDDEN_LEGACY_THEME_ID = "classic"
    const val HIDDEN_LEGACY_THEME_ALIAS = "theme-0"
    const val DEFAULT_THEME_ID = "theme-2"
    private val hiddenThemeIds = setOf(HIDDEN_LEGACY_THEME_ID, HIDDEN_LEGACY_THEME_ALIAS)
    private val numericThemePattern = Regex("^theme-(\\d+)$")

    private val themeFactories: List<Pair<String, () -> NativeAppearance>> = listOf(
        "classic" to { ClassicAppearance },
        "theme-2" to { ThemeTwoAppearance },
        "theme-3" to { ThemeThreeAppearance },
        "theme-4" to { MilkyCatAppearance },
        "theme-5" to { PocketFarmAppearance },
        "theme-6" to { QqFarmAppearance },
        "theme-7" to { JourneyWestAppearance },
        "theme-8" to { RiftShopAppearance },
        "theme-9" to { BeikaOfficeAppearance },
        "theme-10" to { MahjongAppearance },
        "theme-11" to { WeedingAppearance },
        "theme-12" to { CloudPatisserieAppearance },
        "theme-13" to { PokemonCenterAppearance },
        "theme-14" to { MarigoldAppearance },
        "theme-15" to { TongfuAppearance },
        "theme-16" to { PalaceAppearance },
        "theme-17" to { BellsIslandAppearance },
        "theme-18" to { HyruleAppearance },
        "theme-19" to { EmeraldExchangeAppearance },
        "theme-20" to { WorldBankAppearance },
        "theme-21" to { TopazAppearance },
        "theme-22" to { MisaeAppearance },
        "theme-23" to { B612Appearance },
        "theme-24" to { MoleManorAppearance },
        "theme-25" to { ToyStoryAppearance },
        "theme-26" to { CheeseVaultAppearance },
        "theme-27" to { PeanutVaultAppearance },
        "theme-28" to { PawpsicleStandAppearance },
        "theme-29" to { SakuraJournalAppearance },
        "theme-30" to { KirbyMochiAppearance },
        "theme-31" to { BanchoAppearance },
        "theme-32" to { MoonLabAppearance },
        "theme-33" to { VillageTillAppearance },
        "theme-34" to { JuxialouAppearance },
        "theme-35" to { CourtAppearance },
        "theme-36" to { StarryPaydayAppearance },
        "theme-37" to { EggyIslandAppearance },
        "theme-38" to { GrasslandAppearance },
        "theme-39" to { MoominHandbagAppearance },
        "theme-40" to { MendlAppearance },
        "theme-41" to { TangerineAppearance },
        "theme-42" to { NyankoAppearance },
        "theme-43" to { YorozuyaAppearance },
        "theme-44" to { CarrotDefenseAppearance },
        "theme-45" to { BrickVaultAppearance },
        "theme-46" to { KairoAppearance },
        "theme-47" to { ChuntianAppearance },
        "theme-48" to { ArendelleAppearance },
        "theme-49" to { CampD20Appearance },
        "theme-50" to { PixiuAppearance },
        "theme-51" to { UncleVaultAppearance },
        "theme-52" to { ShohokuAppearance },
        "theme-53" to { SubwayBoardAppearance },
        "theme-54" to { ButterbearAppearance },
        "theme-55" to { YuzuOnsenAppearance },
        "theme-56" to { WonkaAppearance },
        "theme-57" to { SeineMenuAppearance },
        "theme-58" to { DunhuangAppearance },
        "theme-picnic-lens" to { PicnicLensAppearance },
        "theme-neiku-abacus" to { NeikuAbacusAppearance },
        "theme-forest-guild" to { ForestGuildAppearance },
        "theme-clover-postcards" to { CloverPostcardsAppearance },
        "theme-palico-canteen" to { PalicoCanteenAppearance },
        "theme-elixir-vault" to { ElixirVaultAppearance },
        "theme-bridge-wallet-care" to { BridgeWalletCareAppearance },
        "theme-storybook-doors" to { StorybookDoorsAppearance },
        "theme-jade-bun-shop" to { JadeBunShopAppearance },
        "theme-sunday-lasagna" to { SundayLasagnaAppearance },
        "theme-konoha-frog-purse" to { KonohaFrogPurseAppearance },
        "theme-elf-travel-grimoire" to { ElfTravelGrimoireAppearance },
        "theme-wisteria-charcoal-ledger" to { WisteriaCharcoalLedgerAppearance },
        "theme-duo-green-ledger" to { DuoGreenLedgerAppearance },
        "theme-corner-cutlet-bank" to { CornerCutletBankAppearance },
        "theme-acrylic-heart-vault" to { AcrylicHeartVaultAppearance },
        "theme-whitebase-haro" to { WhitebaseHaroAppearance },
        "theme-changan-crystal-vault" to { ChanganCrystalVaultAppearance },
        "theme-arles-sunflowers" to { ArlesSunflowersAppearance },
        "theme-zitan-curio-vault" to { ZitanCurioVaultAppearance },
        "theme-goosecity-counter" to { GooseCityAppearance },
        "theme-yuuka-calculator" to { YuukaCalculatorAppearance },
        "theme-wheat-merchant" to { WheatMerchantAppearance },
        "theme-alchemy-watch" to { AlchemyWatchAppearance },
        "theme-bubble-kart" to { BubbleKartAppearance },
        "theme-peter-avenue-bank" to { PeterAvenueBankAppearance },
        "theme-gummy-airship" to { GummyAirshipAppearance },
        "theme-woodland-honey-larder" to { WoodlandHoneyLarderAppearance },
        "theme-rabbit-tea-china" to { RabbitTeaChinaAppearance },
        "theme-brownstone-cookie-jar" to { BrownstoneCookieJarAppearance },
        "theme-lunar-prism-ledger" to { LunarPrismAppearance },
        "theme-attic-tandem-savings" to { AtticTandemAppearance },
        "theme-xihong-chequebook" to { XihongChequeAppearance },
        "theme-nadoutong-travel" to { NadoutongTravelAppearance },
        "theme-wumen-treasure-basin" to { WumenTreasureAppearance },
        "theme-tutu-pocket-jar" to { TutuPocketAppearance },
        "theme-dune-silver-freight" to { DuneSilverAppearance },
        "theme-finishline-crown" to { FinishlineCrownAppearance },
        "theme-northsea-birch-harbor" to { NorthseaBirchAppearance },
        "theme-unicorn-chart-log" to { UnicornChartAppearance },
        "theme-willow-plumbob" to { WillowPlumbobAppearance },
        "theme-grizzco-golden-egg" to { GrizzcoGoldenEggAppearance },
        "theme-pellet-maze" to { PelletMazeAppearance },
        "theme-coffee-jelly-flyer" to { CoffeeJellyFlyerAppearance },
        "theme-daruma-coin-cart" to { DarumaCoinCartAppearance },
        "theme-grapevine-gold-seed" to { GrapevineGoldSeedAppearance },
        "theme-pinegrove-honey-wages" to { PinegroveHoneyWagesAppearance },
        "theme-marmalade-suitcase" to { MarmaladeSuitcaseAppearance },
        "theme-redwood-coop-tote" to { RedwoodCoopToteAppearance },
        "theme-bagend-arkenstone" to { BagendArkenstoneAppearance },
    )

    private val factoryMap: Map<String, () -> NativeAppearance> = themeFactories.toMap()

    private val orderedVisibleIds: List<String> = themeFactories
        .map { it.first }
        .filterNot { it in hiddenThemeIds }
        .withIndex()
        .sortedWith(
            compareBy<IndexedValue<String>>(
                { if (numericThemePattern.matches(it.value)) 0 else 1 },
                { numericThemePattern.matchEntire(it.value)?.groupValues?.get(1)?.toInt() ?: Int.MAX_VALUE },
                { it.index },
            ),
        )
        .map { it.value }

    private val themeOrders: Map<String, Int> = buildMap {
        put(HIDDEN_LEGACY_THEME_ID, 0)
        put(HIDDEN_LEGACY_THEME_ALIAS, 0)
        orderedVisibleIds.forEachIndexed { index, id ->
            put(id, index + 1)
        }
    }

    fun isHidden(id: String?): Boolean = id != null && id in hiddenThemeIds

    fun themeOrder(id: String?): Int = if (id == null) -1 else (themeOrders[id] ?: -1)

    fun visibleThemeIds(): List<String> = orderedVisibleIds

    fun resolveThemeId(storedId: String?): String {
        if (storedId == null || isHidden(storedId)) return DEFAULT_THEME_ID
        return if (storedId in factoryMap) storedId else DEFAULT_THEME_ID
    }

    fun resolveStoredThemeId(
        storedId: String?,
        trialThemeId: String?,
        trialExpiresAtMs: Long,
        isVipActive: Boolean,
        nowMs: Long = System.currentTimeMillis(),
    ): String {
        val normalized = resolveThemeId(storedId)
        if (
            !isVipActive &&
            !trialThemeId.isNullOrBlank() &&
            normalized == trialThemeId &&
            trialExpiresAtMs > 0L &&
            nowMs >= trialExpiresAtMs
        ) {
            return DEFAULT_THEME_ID
        }
        return normalized
    }

    fun isSelectable(id: String?): Boolean = id != null && !isHidden(id) && id in factoryMap

    fun isVipRequired(id: String): Boolean = isSelectable(id) && (factoryMap[id]?.invoke()?.isVipTheme == true)

    fun trialState(
        context: Context,
        isVipActive: Boolean = false,
        nowMs: Long = System.currentTimeMillis(),
    ): NewcomerThemeTrial {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val used = prefs.getBoolean(KEY_TRIAL_USED, false)
        val trialTheme = prefs.getString(KEY_TRIAL_THEME, null)?.takeIf { isSelectable(it) }
        val expiresAt = prefs.getLong(KEY_TRIAL_EXPIRES_AT, 0L)
        val active = !isVipActive && trialTheme != null && expiresAt > nowMs
        val remainingHours = if (active) {
            (((expiresAt - nowMs) + 3_599_999L) / 3_600_000L).toInt().coerceAtLeast(1)
        } else {
            0
        }
        return NewcomerThemeTrial(
            used = used,
            active = active,
            eligible = !isVipActive && !used,
            themeId = if (active) trialTheme else null,
            expiresAtMs = if (active) expiresAt else 0L,
            remainingHours = remainingHours,
        )
    }

    fun canStartNewcomerTrial(
        context: Context,
        id: String,
        isVipActive: Boolean,
        nowMs: Long = System.currentTimeMillis(),
    ): Boolean {
        if (isVipActive || !isSelectable(id) || !isVipRequired(id)) return false
        val state = trialState(context, isVipActive = false, nowMs = nowMs)
        return state.eligible || (state.active && state.themeId == id)
    }

    fun selectForNewcomerTrial(
        context: Context,
        id: String,
        nowMs: Long = System.currentTimeMillis(),
    ): NewcomerThemeTrial? {
        if (!isSelectable(id) || !isVipRequired(id)) return null
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val used = prefs.getBoolean(KEY_TRIAL_USED, false)
        val existingTheme = prefs.getString(KEY_TRIAL_THEME, null)
        val existingExpires = prefs.getLong(KEY_TRIAL_EXPIRES_AT, 0L)
        if (!used) {
            val nextExpires = nowMs + NEWCOMER_TRIAL_DURATION_MS
            val committed = prefs.edit()
                .putString(KEY, id)
                .putBoolean(KEY_TRIAL_USED, true)
                .putString(KEY_TRIAL_THEME, id)
                .putLong(KEY_TRIAL_EXPIRES_AT, nextExpires)
                .commit()
            if (!committed) return null
            return trialState(context, isVipActive = false, nowMs = nowMs)
        }
        if (existingTheme == id && existingExpires > nowMs) {
            if (!prefs.edit().putString(KEY, id).commit()) return null
            return trialState(context, isVipActive = false, nowMs = nowMs)
        }
        return null
    }

    /**
     * Synchronizes a newcomer local theme trial with VIP status and clock expiry.
     * Returns true if an expired trial just reverted the active theme back to DEFAULT_THEME_ID.
     */
    fun syncTrialWithEntitlement(
        context: Context,
        isVipActive: Boolean,
        nowMs: Long = System.currentTimeMillis(),
    ): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val trialTheme = prefs.getString(KEY_TRIAL_THEME, null)
        val expiresAt = prefs.getLong(KEY_TRIAL_EXPIRES_AT, 0L)
        if (trialTheme.isNullOrBlank() && expiresAt <= 0L) return false
        if (isVipActive) {
            prefs.edit()
                .remove(KEY_TRIAL_THEME)
                .remove(KEY_TRIAL_EXPIRES_AT)
                .commit()
            return false
        }
        if (expiresAt > 0L && nowMs < expiresAt) return false
        val stored = resolveThemeId(prefs.getString(KEY, null))
        val shouldRevert = stored == trialTheme
        val editor = prefs.edit()
            .remove(KEY_TRIAL_THEME)
            .remove(KEY_TRIAL_EXPIRES_AT)
        if (shouldRevert) editor.putString(KEY, DEFAULT_THEME_ID)
        editor.commit()
        return shouldRevert
    }

    fun current(context: Context): NativeAppearance {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val id = resolveThemeId(prefs.getString(KEY, null))
        val effectiveId = if (!net.ankio.ledger.BuildConfig.DEBUG && !ThemePackManager.isReady(context, id)) {
            ThemePackManager.prefetchAsync(context, id)
            DEFAULT_THEME_ID
        } else {
            id
        }
        return factoryMap.getValue(effectiveId).invoke()
    }

    fun select(context: Context, id: String): Boolean {
        if (!isSelectable(id)) return false
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY, id)
            .remove(KEY_TRIAL_THEME)
            .remove(KEY_TRIAL_EXPIRES_AT)
            .commit()
    }
}
