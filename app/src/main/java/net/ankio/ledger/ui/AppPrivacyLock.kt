package net.ankio.ledger.ui

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.CancellationSignal
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import net.ankio.ledger.R
import net.ankio.ledger.ui.theme.AppAppearance
import net.ankio.ledger.ui.theme.NativePanelId
import net.ankio.ledger.ui.theme.PanelTone
import org.json.JSONObject

private val namedLockArtwork = mapOf(
    "theme-willow-plumbob" to "objects/privacy-lock.webp",
    "theme-grizzco-golden-egg" to "objects/privacy-lock.webp",
    "theme-pellet-maze" to "objects/privacy-lock.webp",
    "theme-coffee-jelly-flyer" to "objects/privacy-lock.webp",
    "theme-daruma-coin-cart" to "objects/privacy-lock.webp",
    "theme-grapevine-gold-seed" to "objects/privacy-lock.webp",
    "theme-pinegrove-honey-wages" to "objects/privacy-lock.webp",
    "theme-redwood-coop-tote" to "objects/privacy-lock.webp",
    "theme-marmalade-suitcase" to "objects/privacy-lock.webp",
    "theme-bagend-arkenstone" to "objects/privacy-lock.webp",
    "theme-picnic-lens" to "objects/privacy-lock.webp",
    "theme-neiku-abacus" to "objects/privacy-lock.webp",
    "theme-forest-guild" to "objects/privacy-lock.webp",
    "theme-clover-postcards" to "objects/privacy-lock.webp",
    "theme-palico-canteen" to "objects/privacy-lock.webp",
    "theme-elixir-vault" to "objects/privacy-lock.webp",
    "theme-bridge-wallet-care" to "objects/privacy-lock.webp",
    "theme-storybook-doors" to "objects/privacy-lock.webp",
    "theme-jade-bun-shop" to "objects/privacy-lock.webp",
    "theme-sunday-lasagna" to "objects/privacy-lock.webp",
    "theme-konoha-frog-purse" to "objects/privacy-lock.webp",
    "theme-elf-travel-grimoire" to "privacy-shield.webp",
    "theme-wisteria-charcoal-ledger" to "objects/privacy-lock.webp",
    "theme-duo-green-ledger" to "privacy-shield.webp",
    "theme-corner-cutlet-bank" to "privacy-shield.webp",
    "theme-acrylic-heart-vault" to "privacy-shield.webp",
    "theme-whitebase-haro" to "objects/privacy-lock.webp",
    "theme-changan-crystal-vault" to "privacy-shield.webp",
    "theme-arles-sunflowers" to "objects/privacy-lock.webp",
    "theme-zitan-curio-vault" to "objects/privacy-lock.webp",
    "theme-goosecity-counter" to "objects/privacy-lock.webp",
    "theme-yuuka-calculator" to "objects/privacy-lock.webp",
    "theme-wheat-merchant" to "objects/privacy-lock.webp",
    "theme-alchemy-watch" to "objects/privacy-lock.webp",
    "theme-bubble-kart" to "objects/privacy-lock.webp",
    "theme-peter-avenue-bank" to "objects/privacy-lock.webp",
    "theme-gummy-airship" to "objects/privacy-lock.webp",
    "theme-woodland-honey-larder" to "objects/privacy-lock.webp",
    "theme-rabbit-tea-china" to "objects/privacy-lock.webp",
    "theme-brownstone-cookie-jar" to "objects/privacy-lock.webp",
    "theme-lunar-prism-ledger" to "objects/privacy-lock.webp",
    "theme-attic-tandem-savings" to "objects/privacy-lock.webp",
    "theme-xihong-chequebook" to "objects/privacy-lock.webp",
    "theme-nadoutong-travel" to "objects/privacy-lock.webp",
    "theme-wumen-treasure-basin" to "objects/privacy-lock.webp",
    "theme-tutu-pocket-jar" to "objects/privacy-lock.webp",
    "theme-dune-silver-freight" to "objects/privacy-lock.webp",
    "theme-finishline-crown" to "objects/privacy-lock.webp",
    "theme-northsea-birch-harbor" to "objects/privacy-lock.webp",
    "theme-unicorn-chart-log" to "objects/privacy-lock.webp",
    "theme-4" to "privacy-shield.webp",
    "theme-6" to "privacy-shield.webp",
    "theme-7" to "privacy-shield.webp",
    "theme-8" to "privacy-shield.webp",
)
internal val objectSkinReviewAndLockIds = namedLockArtwork.keys

/**
 * Pure local biometric/device-credential privacy lock and FLAG_SECURE recents shield.
 * Uses Android platform BiometricPrompt (API 30+) without adding external Gradle dependencies.
 */
internal class AppPrivacyLock(private val context: Context) {
    enum class LockTimeout(val key: String, val delayMs: Long, val label: String) {
        IMMEDIATE("IMMEDIATE", 0L, "离开即锁"),
        AFTER_1M("AFTER_1M", 60_000L, "离开 1 分钟后"),
        AFTER_5M("AFTER_5M", 300_000L, "离开 5 分钟后"),
        ;

        companion object {
            fun fromKey(key: String?): LockTimeout =
                entries.firstOrNull { it.key == key } ?: IMMEDIATE
        }
    }

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private var hostActivity: MainActivity? = null
    private var overlayView: FrameLayout? = null
    private var lastBackgroundAtMs = 0L
    private var transientBypassUntilMs = 0L
    private var promptActive = false
    private var promptCancel: CancellationSignal? = null
    private var coldStartChecked = false
    private val pendingUnlockActions = mutableListOf<() -> Unit>()

    var isLocked: Boolean = false
        private set

    var lockEnabled: Boolean
        get() = prefs.getBoolean(KEY_LOCK_ENABLED, false)
        private set(value) {
            prefs.edit().putBoolean(KEY_LOCK_ENABLED, value).apply()
        }

    var lockTimeout: LockTimeout
        get() = LockTimeout.fromKey(prefs.getString(KEY_LOCK_TIMEOUT, LockTimeout.IMMEDIATE.key))
        private set(value) {
            prefs.edit().putString(KEY_LOCK_TIMEOUT, value.key).apply()
        }

    var recentsShieldEnabled: Boolean
        get() = prefs.getBoolean(KEY_RECENTS_SHIELD, false)
        private set(value) {
            prefs.edit().putBoolean(KEY_RECENTS_SHIELD, value).apply()
        }

    fun canAuthenticate(): Boolean {
        val manager = context.getSystemService(BiometricManager::class.java) ?: return false
        return manager.canAuthenticate(ALLOWED_AUTHENTICATORS) == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun snapshotJson(): JSONObject {
        val ready = canAuthenticate()
        return JSONObject()
            .put("enabled", lockEnabled)
            .put("timeout", lockTimeout.key)
            .put("timeoutLabel", lockTimeout.label)
            .put("recentsShieldEnabled", recentsShieldEnabled)
            .put("available", ready)
            .put("canAuthenticate", ready)
    }

    fun setLockEnabledInteractive(activity: MainActivity, targetEnabled: Boolean, onChanged: () -> Unit) {
        if (!canAuthenticate()) {
            onChanged()
            activity.message("请先在系统设置中开启指纹、面容或锁屏密码")
            return
        }
        if (lockEnabled == targetEnabled) {
            onChanged()
            return
        }
        authenticateAction(
            activity = activity,
            title = if (targetEnabled) "开启应用隐私锁" else "关闭应用隐私锁",
            subtitle = if (targetEnabled) "请验证指纹、面容或锁屏密码以启用" else "请验证身份以关闭隐私锁",
            onCancelled = { onChanged() },
        ) {
            lockEnabled = targetEnabled
            if (!lockEnabled) unlockNow()
            applyWindowFlags()
            onChanged()
            activity.message(if (lockEnabled) "已开启应用隐私锁" else "已关闭应用隐私锁")
        }
    }

    fun setTimeoutOption(activity: MainActivity, timeoutKey: String, onChanged: () -> Unit) {
        val option = LockTimeout.fromKey(timeoutKey)
        lockTimeout = option
        onChanged()
        activity.message("已设为：${option.label}")
    }

    fun setRecentsShieldInteractive(activity: MainActivity, targetEnabled: Boolean, onChanged: () -> Unit) {
        if (lockEnabled) {
            onChanged()
            activity.message("开启验证解锁期间已自动保护多任务界面")
            return
        }
        recentsShieldEnabled = targetEnabled
        applyWindowFlags()
        onChanged()
        activity.message(if (recentsShieldEnabled) "已开启多任务防窥" else "已关闭多任务防窥")
    }

    fun applyWindowFlags() {
        val activity = hostActivity ?: return
        if (lockEnabled || recentsShieldEnabled) {
            activity.window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    fun attachOverlay(activity: MainActivity, host: FrameLayout) {
        hostActivity = activity
        val existing = overlayView
        if (existing != null && existing.parent === host) return
        (existing?.parent as? android.view.ViewGroup)?.removeView(existing)

        val appearance = AppAppearance.current(activity)
        val density = activity.resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()

        val pokemonCenter = appearance.id == "theme-13"
        val patisserie = appearance.id == "theme-12"
        val weeding = appearance.id == "theme-11"
        val worldBank = appearance.id == "theme-20"
        val hyrule = appearance.id == "theme-18"
        val b612 = appearance.id == "theme-23"
        val peanutVault = appearance.id == "theme-27"
        val villageTill = appearance.id == "theme-33"
        val starryPayday = appearance.id == "theme-36"
        val arendelle = appearance.id == "theme-48"
        val tangerineTreasury = appearance.id == "theme-41"
        val dawnCamp = appearance.id == "theme-49"
        val shohokuCourt = appearance.id == "theme-52"
        val chuntianCafe = appearance.id == "theme-47"
        val carrotDefense = appearance.id == "theme-44"
        val kairoOnsen = appearance.id == "theme-46"
        val brickVault = appearance.id == "theme-45"
        val mendlDesk = appearance.id == "theme-40"
        val yorozuya = appearance.id == "theme-43"
        val seineMenu = appearance.id == "theme-57"
        val dunhuangLotus = appearance.id == "theme-58"
        val butterbearBakery = appearance.id == "theme-54"
        val pixiuJade = appearance.id == "theme-50"
        val wonkaTicket = appearance.id == "theme-56"
        val subwayBoard = appearance.id == "theme-53"
        val uncleVault = appearance.id == "theme-51"
        val yuzuOnsen = appearance.id == "theme-55"
        val nyankoBank = appearance.id == "theme-42"
        val eggyIsland = appearance.id == "theme-37"
        val juxialou = appearance.id == "theme-34"
        val grassland = appearance.id == "theme-38"
        val moominHandbag = appearance.id == "theme-39"
        val kirbyMochi = appearance.id == "theme-30"
        val banchoSushi = appearance.id == "theme-31"
        val moonLab = appearance.id == "theme-32"
        val spendingCourt = appearance.id == "theme-35"
        val toyStory = appearance.id == "theme-25"
        val moleManor = appearance.id == "theme-24"
        val sakuraJournal = appearance.id == "theme-29"
        val pawpsicleStand = appearance.id == "theme-28"
        val cheeseVault = appearance.id == "theme-26"
        val misae = appearance.id == "theme-22"
        val topaz = appearance.id == "theme-21"
        val emeraldExchange = appearance.id == "theme-19"
        val yard = appearance.id == "theme-14"
        val tongfu = appearance.id == "theme-15"
        val bellsIsland = appearance.id == "theme-17"
        val palace = appearance.id == "theme-16"
        val mahjong = appearance.id == "theme-10"
        val beika = appearance.id == "theme-9"
        val lockArt = namedLockArtwork[appearance.id]
        val hasLockArt = lockArt != null
        val themedPalette = appearance.capsulePalette.takeIf { hasLockArt || uncleVault || yuzuOnsen || shohokuCourt || seineMenu || dunhuangLotus || wonkaTicket || butterbearBakery || pixiuJade || subwayBoard || carrotDefense || dawnCamp || tangerineTreasury || arendelle || moonLab || juxialou || chuntianCafe || kairoOnsen || brickVault || yorozuya || mendlDesk || nyankoBank || villageTill || starryPayday || eggyIsland || spendingCourt || grassland || banchoSushi || moominHandbag || kirbyMochi || emeraldExchange || worldBank || appearance.id == "theme-5" || patisserie || beika || hyrule || b612 || topaz || misae || peanutVault || cheeseVault || pawpsicleStand || toyStory || moleManor || sakuraJournal || yard || tongfu || bellsIsland || palace || mahjong || weeding || pokemonCenter }
        val isThemeTwo = appearance.id == "theme-2"
        val isThemeThree = appearance.id == "theme-3"
        val isExtended = themedPalette != null || isThemeTwo || isThemeThree
        val cardInk = themedPalette?.ink ?: when {
            isThemeThree -> 0xFF132E35.toInt()
            isThemeTwo -> 0xFF221B18.toInt()
            else -> 0xFF101421.toInt()
        }
        val cardMuted = themedPalette?.muted ?: when {
            isThemeThree -> 0xFF567A85.toInt()
            isThemeTwo -> 0xFF5E534D.toInt()
            else -> 0xFF69768B.toInt()
        }
        val accentColor = themedPalette?.bookSelectedInk ?: when {
            isThemeThree -> 0xFF1593A8.toInt()
            isThemeTwo -> 0xFFEA5E44.toInt()
            else -> 0xFF176B52.toInt()
        }

        val container = FrameLayout(activity).apply {
            setBackgroundColor(appearance.canvas)
            isClickable = true
            isFocusable = true
            visibility = View.GONE
            elevation = dp(24).toFloat()
        }
        val column = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            if (isExtended) {
                setPadding(dp(26), dp(28), dp(26), dp(26))
                background = GradientDrawable().apply {
                    setColor(Color.WHITE)
                    cornerRadius = dp(if (isThemeThree) 22 else 28).toFloat()
                    setStroke(dp(1).coerceAtLeast(1), if (isThemeThree) 0x160F172A else 0x1232231C)
                }
                elevation = dp(12).toFloat()
                outlineAmbientShadowColor = if (isThemeThree) 0x240F172A else 0x24583426
                outlineSpotShadowColor = if (isThemeThree) 0x240F172A else 0x24583426
            } else {
                setPadding(dp(28), dp(24), dp(28), dp(24))
            }
        }
        if (isThemeTwo || themedPalette != null) {
            column.addView(
                ImageView(activity).apply {
                    if (lockArt != null) {
                        val file = "web/themes/${appearance.id}/assets/$lockArt"
                        setImageBitmap(net.ankio.ledger.ui.theme.ThemePackManager.openThemeStream(activity, file).use { requireNotNull(BitmapFactory.decodeStream(it)) })
                    } else if (pokemonCenter) setImageBitmap(net.ankio.ledger.ui.theme.thirteenth.PokemonCenterArt.bitmap(activity, "center"))
                    else if (weeding) setImageBitmap(net.ankio.ledger.ui.theme.eleventh.WeedingArt.bitmap(activity, "reimburse"))
                    else if (worldBank) setImageBitmap(net.ankio.ledger.ui.theme.twentieth.WorldBankArt.bitmap(activity, "iou"))
                    else if (hyrule) setImageBitmap(net.ankio.ledger.ui.theme.eighteenth.HyruleArt.bitmap(activity, "shield"))
                    else if (b612) setImageBitmap(net.ankio.ledger.ui.theme.twentythird.B612Art.bitmap(activity, "bud"))
                    else if (peanutVault) setImageBitmap(net.ankio.ledger.ui.theme.twentyseventh.PeanutVaultArt.bitmap(activity, "credit"))
                    else if (cheeseVault) setImageBitmap(net.ankio.ledger.ui.theme.twentysixth.CheeseVaultArt.bitmap(activity, "vault"))
                    else if (villageTill) setImageBitmap(net.ankio.ledger.ui.theme.thirtythird.VillageTillArt.bitmap(activity, "pass"))
                    else if (starryPayday) setImageBitmap(net.ankio.ledger.ui.theme.thirtysixth.StarryArt.bitmap(activity, "credit"))
                    else if (arendelle) setImageBitmap(net.ankio.ledger.ui.theme.fortyeighth.ArendelleArt.bitmap(activity, "plus"))
                    else if (tangerineTreasury) setImageBitmap(net.ankio.ledger.ui.theme.fortyfirst.TangerineArt.bitmap(activity, "plus"))
                    else if (dawnCamp) setImageBitmap(net.ankio.ledger.ui.theme.fortyninth.CampD20Art.bitmap(activity, "d20"))
                    else if (shohokuCourt) setImageBitmap(net.ankio.ledger.ui.theme.fiftysecond.ShohokuArt.bitmap(activity, "budget"))
                    else if (chuntianCafe) setImageBitmap(net.ankio.ledger.ui.theme.fortyseventh.ChuntianArt.bitmap(activity, "pig"))
                    else if (carrotDefense) setImageBitmap(net.ankio.ledger.ui.theme.fortyfourth.CarrotArt.bitmap(activity, "abo"))
                    else if (nyankoBank) setImageBitmap(net.ankio.ledger.ui.theme.fortysecond.NyankoArt.bitmap(activity, "cat"))
                    else if (kairoOnsen) setImageBitmap(net.ankio.ledger.ui.theme.fortysixth.KairoArt.bitmap(activity, "budget"))
                    else if (brickVault) setImageBitmap(net.ankio.ledger.ui.theme.fortyfifth.BrickVaultArt.bitmap(activity, "lock"))
                    else if (yorozuya) setImageBitmap(net.ankio.ledger.ui.theme.fortythird.YorozuyaArt.bitmap(activity, "cooling"))
                    else if (mendlDesk) setImageBitmap(net.ankio.ledger.ui.theme.fortieth.MendlArt.bitmap(activity, "plus"))
                    else if (seineMenu) setImageBitmap(net.ankio.ledger.ui.theme.fiftyseventh.SeineMenuArt.bitmap(activity, "shield"))
                    else if (dunhuangLotus) setImageBitmap(net.ankio.ledger.ui.theme.fiftyeighth.DunhuangArt.bitmap(activity, "lock"))
                    else if (wonkaTicket) setImageBitmap(net.ankio.ledger.ui.theme.fiftysixth.WonkaArt.objectBitmap(activity, "key"))
                    else if (butterbearBakery) setImageBitmap(net.ankio.ledger.ui.theme.fiftyfourth.ButterbearArt.bitmap(activity, "lock"))
                    else if (pixiuJade) setImageBitmap(net.ankio.ledger.ui.theme.fiftieth.PixiuArt.bitmap(activity, "lock"))
                    else if (subwayBoard) setImageBitmap(net.ankio.ledger.ui.theme.fiftythird.SubwayBoardArt.bitmap(activity, "lock"))
                    else if (uncleVault) setImageBitmap(net.ankio.ledger.ui.theme.fiftyfirst.UncleVaultArt.bitmap(activity, "lock"))
                    else if (yuzuOnsen) setImageBitmap(net.ankio.ledger.ui.theme.fiftyfifth.OnsenArt.bitmap(activity, "lock"))
                    else if (eggyIsland) setImageBitmap(net.ankio.ledger.ui.theme.thirtyseventh.EggyIslandArt.bitmap(activity, "hero"))
                    else if (juxialou) setImageBitmap(net.ankio.ledger.ui.theme.thirtyfourth.JuxialouArt.bitmap(activity, "journal"))
                    else if (spendingCourt) setImageBitmap(net.ankio.ledger.ui.theme.thirtyfifth.CourtArt.bitmap(activity, "courthouse"))
                    else if (grassland) setImageBitmap(net.ankio.ledger.ui.theme.grassland.GrasslandArt.bitmap(activity, "budget"))
                    else if (moonLab) setImageBitmap(net.ankio.ledger.ui.theme.thirtysecond.MoonLabArt.bitmap(activity, "home"))
                    else if (moominHandbag) setImageBitmap(net.ankio.ledger.ui.theme.thirtyninth.MoominInk.bitmap(activity, "budget"))
                    else if (kirbyMochi) setImageBitmap(net.ankio.ledger.ui.theme.thirtieth.KirbyMochiArt.bitmap(activity, "books"))
                    else if (banchoSushi) setImageBitmap(net.ankio.ledger.ui.theme.thirtyfirst.BanchoArt.bitmap(activity, "gear"))
                    else if (pawpsicleStand) setImageBitmap(net.ankio.ledger.ui.theme.twentyeighth.PawpsicleStandArt.bitmap(activity, "books"))
                    else if (toyStory) setImageBitmap(net.ankio.ledger.ui.theme.twentyfifth.ToyStoryArt.bitmap(activity, "credit"))
                    else if (sakuraJournal) setImageBitmap(net.ankio.ledger.ui.theme.twentyninth.SakuraJournalArt.bitmap(activity, "books"))
                    else if (moleManor) setImageBitmap(net.ankio.ledger.ui.theme.twentyfourth.MoleManorArt.bitmap(activity, "credit"))
                    else if (misae) setImageBitmap(net.ankio.ledger.ui.theme.twentysecond.MisaeArt.bitmap(activity, "shiro"))
                    else if (topaz) setImageBitmap(net.ankio.ledger.ui.theme.twentyfirst.TopazArt.bitmap(activity, "cooling"))
                    else if (emeraldExchange) setImageBitmap(net.ankio.ledger.ui.theme.nineteenth.EmeraldExchangeArt.bitmap(activity, "vault"))
                    else if (yard) setImageBitmap(net.ankio.ledger.ui.theme.fourteenth.MarigoldArt.bitmap(activity, "aa"))
                    else if (tongfu) setImageBitmap(net.ankio.ledger.ui.theme.fifteenth.TongfuArt.bitmap(activity, "credit"))
                    else if (bellsIsland) setImageBitmap(net.ankio.ledger.ui.theme.seventeenth.BellsIslandArt.bitmap(activity, "iou"))
                    else if (palace) setImageBitmap(net.ankio.ledger.ui.theme.sixteenth.PalaceArt.bitmap(activity, "seal"))
                    else if (mahjong) setImageBitmap(net.ankio.ledger.ui.theme.tenth.MahjongArt.bitmap(activity, "shield"))
                    else if (patisserie) setImageBitmap(net.ankio.ledger.ui.theme.twelfth.CloudPatisserieArt.bitmap(activity, "privacy"))
                    else if (beika) setImageBitmap(net.ankio.ledger.ui.theme.ninth.BeikaOfficeArt.bitmap(activity, "dossier"))
                    else if (themedPalette != null) setImageBitmap(net.ankio.ledger.ui.theme.fifth.PocketFarmArt.bitmap(activity, "chest"))
                    else setImageResource(R.drawable.privacy_shield_clay)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                },
                LinearLayout.LayoutParams(dp(84), dp(84)).apply { bottomMargin = dp(12) },
            )
        }
        val badge = TextView(activity).apply {
            text = "已锁定"
            textSize = 12f
            setTextColor(when {
                isThemeThree -> 0xFF0F766E.toInt()
                isThemeTwo -> 0xFF237855.toInt()
                else -> accentColor
            })
            setTypeface(typeface, Typeface.BOLD)
            setPadding(dp(12), dp(5), dp(12), dp(5))
            background = GradientDrawable().apply {
                setColor(when {
                    themedPalette != null -> appearance.capsulePalette.bookSelectedBg
                    isThemeThree -> 0xFFE3F6F0.toInt()
                    isThemeTwo -> 0xFFDCF5EA.toInt()
                    else -> 0xFFE3F3EF.toInt()
                })
                cornerRadius = dp(if (isThemeThree) 8 else 99).toFloat()
            }
        }
        val titleView = TextView(activity).apply {
            text = "77记账 · 隐私保护"
            textSize = 21f
            setTextColor(cardInk)
            setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, dp(14), 0, dp(8))
        }
        val subtitleView = TextView(activity).apply {
            text = "请验证指纹、面容或锁屏密码以继续查看账本、资产与截图"
            textSize = 14f
            setTextColor(cardMuted)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(22))
        }
        val unlockButton = TextView(activity).apply {
            text = "立即验证解锁"
            textSize = 15f
            setTextColor(0xFFFFFFFF.toInt())
            setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER
            minHeight = dp(48)
            setPadding(dp(28), dp(12), dp(28), dp(12))
            isClickable = true
            isFocusable = true
            background = if (isExtended) {
                val btnRadius = dp(99).toFloat()
                val gradColors = if (themedPalette != null) {
                    intArrayOf(appearance.capsulePalette.selectedCatStart, appearance.capsulePalette.selectedCatEnd)
                } else if (isThemeThree) {
                    intArrayOf(0xFF42CED0.toInt(), 0xFF168CA3.toInt())
                } else {
                    intArrayOf(0xFFFFA062.toInt(), 0xFFFA6552.toInt())
                }
                val fill = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, gradColors).apply {
                    cornerRadius = btnRadius
                }
                val mask = GradientDrawable().apply {
                    setColor(Color.WHITE)
                    cornerRadius = btnRadius
                }
                RippleDrawable(ColorStateList.valueOf(0x28FFFFFF), fill, mask)
            } else {
                GradientDrawable().apply {
                    setColor(accentColor)
                    cornerRadius = dp(14).toFloat()
                }
            }
            if (isExtended) {
                elevation = dp(4).toFloat()
                val glow = if (themedPalette != null) appearance.capsulePalette.shadowColor else if (isThemeThree) 0x55168CA3 else 0x55FA6552
                outlineAmbientShadowColor = glow
                outlineSpotShadowColor = glow
            }
            setOnClickListener { triggerPromptIfNeeded() }
        }
        column.addView(badge, LinearLayout.LayoutParams(-2, -2))
        column.addView(titleView, LinearLayout.LayoutParams(-1, -2))
        column.addView(subtitleView, LinearLayout.LayoutParams(-1, -2))
        column.addView(unlockButton, LinearLayout.LayoutParams(if (isExtended) -1 else -2, -2))
        container.addView(
            column,
            FrameLayout.LayoutParams(-1, -2, Gravity.CENTER).apply {
                marginStart = dp(20)
                marginEnd = dp(20)
            },
        )
        host.addView(container, FrameLayout.LayoutParams(-1, -1))
        overlayView = container
        applyWindowFlags()
        if (lockEnabled && !coldStartChecked) {
            coldStartChecked = true
            if (canAuthenticate()) {
                lockNow(triggerPrompt = false)
            } else {
                lockEnabled = false
                applyWindowFlags()
            }
        }
    }

    fun markTransientSystemPicker(nowMs: Long = System.currentTimeMillis()) {
        transientBypassUntilMs = nowMs + SYSTEM_PICKER_BYPASS_MS
    }

    fun onPause(nowMs: Long = System.currentTimeMillis()) {
        lastBackgroundAtMs = nowMs
        promptCancel?.cancel()
        promptCancel = null
        promptActive = false
    }

    fun onResume(nowMs: Long = System.currentTimeMillis()) {
        val activity = hostActivity ?: return
        applyWindowFlags()
        if (lockEnabled && !canAuthenticate()) {
            // Device removed screen lock credentials; degrade safely so the user is never locked out
            lockEnabled = false
            unlockNow()
            applyWindowFlags()
            return
        }
        val shouldLock = shouldLockOnResume(
            lockEnabled = lockEnabled,
            currentlyLocked = isLocked,
            lastBackgroundAtMs = lastBackgroundAtMs,
            nowMs = nowMs,
            timeout = lockTimeout,
            transientBypassUntilMs = transientBypassUntilMs,
        )
        if (shouldLock && !isLocked) {
            lockNow(triggerPrompt = false)
        }
        if (isLocked && !activity.isFinishing && !activity.isDestroyed) {
            triggerPromptIfNeeded()
        }
    }

    fun runWhenUnlocked(action: () -> Unit) {
        if (!isLocked) {
            action()
        } else {
            pendingUnlockActions.add(action)
        }
    }

    fun showSettingsDialog(activity: MainActivity, onChanged: () -> Unit) {
        val enabledNow = lockEnabled
        val recentsNow = recentsShieldEnabled
        val authReady = canAuthenticate()
        val sheet = MintDialog(
            activity,
            NativePanelId.PRIVACY,
            "隐私锁与后台防窥",
            "保护账单明细、净资产、自由跑道与原始截图",
        )
        val statusSummary = when {
            !authReady -> "当前设备尚未设置锁屏密码、指纹或面容，请先在系统设置中开启设备解锁方式。"
            enabledNow -> "已开启验证解锁（${lockTimeout.label}），切出多任务时自动启用防窥遮罩。"
            else -> "开启后，进入或从后台超时返回 77记账需验证指纹、面容或锁屏密码。"
        }
        if (sheet.isThemeTwo) {
            val statusTone = when {
                !authReady -> PanelTone.BUTTER
                enabledNow -> PanelTone.MINT
                else -> PanelTone.WELL
            }
            val badgeLabel = when {
                !authReady -> "未设置锁屏"
                enabledNow -> "已开启保护"
                else -> "未开启"
            }
            sheet.card(statusTone) {
                addView(sheet.badge(badgeLabel, statusTone), LinearLayout.LayoutParams(-2, -2))
                addView(sheet.text(statusSummary, 13, sheet.muted).apply { setPadding(0, sheet.dp(8), 0, 0) })
            }
        } else {
            sheet.content.addView(sheet.text(statusSummary, 14, sheet.muted))
        }

        if (authReady) {
            sheet.action(if (enabledNow) "关闭隐私锁（需验证）" else "开启指纹 / 面容 / 密码锁", true) {
                sheet.dismiss()
                authenticateAction(
                    activity = activity,
                    title = if (enabledNow) "关闭隐私锁" else "开启隐私锁",
                    subtitle = if (enabledNow) "请验证身份以关闭隐私锁" else "请验证指纹、面容或锁屏密码以启用",
                ) {
                    lockEnabled = !enabledNow
                    if (!lockEnabled) unlockNow()
                    applyWindowFlags()
                    onChanged()
                    activity.message(if (lockEnabled) "已开启隐私锁" else "已关闭隐私锁")
                }
            }
        }

        if (enabledNow) {
            sheet.label("后台超时锁定")
            val currentTimeout = lockTimeout
            for (option in LockTimeout.entries) {
                val active = option == currentTimeout
                val labelText = if (active) "✓ ${option.label}" else option.label
                val onPick = {
                    lockTimeout = option
                    sheet.dismiss()
                    onChanged()
                    activity.message("已设为：${option.label}")
                }
                if (sheet.isThemeTwo) {
                    sheet.optionRow(labelText, selected = active, click = onPick)
                } else {
                    sheet.action(labelText, false, onPick)
                }
            }
        }

        sheet.label(if (sheet.isThemeTwo) "多任务界面防窥" else "多任务后台防窥（FLAG_SECURE）")
        val shieldLabel = if (recentsNow || enabledNow) {
            if (enabledNow) "后台防窥已随隐私锁开启" else "关闭多任务卡片防窥遮罩"
        } else {
            "开启多任务卡片防窥遮罩"
        }
        val onToggleShield = {
            if (enabledNow) {
                activity.message("开启隐私锁期间已自动保护最近任务界面")
            } else {
                recentsShieldEnabled = !recentsNow
                applyWindowFlags()
                sheet.dismiss()
                onChanged()
                activity.message(if (recentsShieldEnabled) "已开启多任务防窥遮罩" else "已关闭多任务防窥遮罩")
            }
        }
        if (sheet.isThemeTwo) {
            sheet.optionRow(shieldLabel, selected = recentsNow || enabledNow, click = onToggleShield)
        } else {
            sheet.action(shieldLabel, false, onToggleShield)
        }
        if (!sheet.isThemeTwo) {
            sheet.action("完成") { sheet.dismiss() }
        }
        sheet.show()
    }

    private fun lockNow(triggerPrompt: Boolean) {
        isLocked = true
        val activity = hostActivity
        overlayView?.visibility = View.VISIBLE
        activity?.webView?.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        if (triggerPrompt) triggerPromptIfNeeded()
    }

    private fun unlockNow() {
        isLocked = false
        promptActive = false
        promptCancel = null
        overlayView?.visibility = View.GONE
        hostActivity?.webView?.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_AUTO
        val queued = pendingUnlockActions.toList()
        pendingUnlockActions.clear()
        queued.forEach { runCatching { it() } }
    }

    private fun triggerPromptIfNeeded() {
        val activity = hostActivity ?: return
        if (!isLocked || promptActive || activity.isFinishing || activity.isDestroyed) return
        if (!canAuthenticate()) {
            lockEnabled = false
            unlockNow()
            applyWindowFlags()
            return
        }
        authenticateAction(
            activity = activity,
            title = "解锁 77记账",
            subtitle = "验证指纹、面容或锁屏密码以继续",
            onSuccess = { unlockNow() },
            onFinished = {
                promptActive = false
                promptCancel = null
            },
        )?.let { signal ->
            promptActive = true
            promptCancel = signal
        }
    }

    private fun authenticateAction(
        activity: MainActivity,
        title: String,
        subtitle: String,
        onFinished: () -> Unit = {},
        onCancelled: () -> Unit = {},
        onSuccess: () -> Unit,
    ): CancellationSignal? {
        if (activity.isFinishing || activity.isDestroyed) {
            onFinished()
            onCancelled()
            return null
        }
        val signal = CancellationSignal()
        val prompt = BiometricPrompt.Builder(activity)
            .setTitle(title)
            .setSubtitle(subtitle)
            .setAllowedAuthenticators(ALLOWED_AUTHENTICATORS)
            .build()
        prompt.authenticate(
            signal,
            activity.mainExecutor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                    onFinished()
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                    onFinished()
                    onCancelled()
                }

                override fun onAuthenticationFailed() = Unit
            },
        )
        return signal
    }

    companion object {
        private const val PREFS_NAME = "ledger_privacy_lock"
        private const val KEY_LOCK_ENABLED = "lock_enabled"
        private const val KEY_LOCK_TIMEOUT = "lock_timeout"
        private const val KEY_RECENTS_SHIELD = "recents_shield"
        private const val SYSTEM_PICKER_BYPASS_MS = 120_000L
        private const val ALLOWED_AUTHENTICATORS =
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL

        internal fun shouldLockOnResume(
            lockEnabled: Boolean,
            currentlyLocked: Boolean,
            lastBackgroundAtMs: Long,
            nowMs: Long,
            timeout: LockTimeout,
            transientBypassUntilMs: Long,
        ): Boolean {
            if (!lockEnabled) return false
            if (currentlyLocked) return true
            if (transientBypassUntilMs > 0L && nowMs <= transientBypassUntilMs) return false
            if (lastBackgroundAtMs <= 0L) return true
            val elapsed = (nowMs - lastBackgroundAtMs).coerceAtLeast(0L)
            return elapsed >= timeout.delayMs
        }
    }
}
