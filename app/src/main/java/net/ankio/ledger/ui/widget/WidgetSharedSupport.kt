package net.ankio.ledger.ui.widget

import android.content.Context
import android.content.SharedPreferences
import net.ankio.ledger.core.Direction
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import java.util.UUID
import kotlin.math.abs

data class YuanParts(
    val symbol: String,
    val integerPart: String,
    val decimalPart: String,
)

enum class WidgetSkin(
    val id: String,
    val label: String,
    val subtitle: String,
    val vipOnly: Boolean,
    val canvasBase: Int,
    val glowTopLeft: Int,
    val glowTopRight: Int,
    val ctaStart: Int,
    val ctaEnd: Int,
    val ctaGlow: Int,
    val accent: Int,
    val accentSoft: Int,
    val themePack: String? = null,
) {
    CLASSIC_PEACH(
        id = "classic_peach",
        label = "奶油蜜桃",
        subtitle = "经典粉奶柔光 · 免费常驻",
        vipOnly = false,
        canvasBase = 0xFFFFFBF7.toInt(),
        glowTopLeft = 0xBDFFF3DE.toInt(),
        glowTopRight = 0xBDFFE7E6.toInt(),
        ctaStart = 0xFFFFA062.toInt(),
        ctaEnd = 0xFFFA6552.toInt(),
        ctaGlow = 0x50FA6552,
        accent = 0xFFEA5E44.toInt(),
        accentSoft = 0xFFFFF0EA.toInt(),
    ),
    MINT_SODA(
        id = "mint_soda",
        label = "薄荷海盐",
        subtitle = "马卡龙清透冰薄荷 · VIP 限定",
        vipOnly = true,
        canvasBase = 0xFFF6FCFA.toInt(),
        glowTopLeft = 0xBDD8F6EA.toInt(),
        glowTopRight = 0xBDDCF0FF.toInt(),
        ctaStart = 0xFF4EC99B.toInt(),
        ctaEnd = 0xFF28A478.toInt(),
        ctaGlow = 0x4828A478,
        accent = 0xFF218460.toInt(),
        accentSoft = 0xFFE2F7EE.toInt(),
    ),
    TARO_VELVET(
        id = "taro_velvet",
        label = "香芋奶冻",
        subtitle = "柔和丁香香芋紫 · VIP 限定",
        vipOnly = true,
        canvasBase = 0xFFFCF9FF.toInt(),
        glowTopLeft = 0xBDEFDEFF.toInt(),
        glowTopRight = 0xBDFFE4F0.toInt(),
        ctaStart = 0xFFA480FF.toInt(),
        ctaEnd = 0xFF7B57E0.toInt(),
        ctaGlow = 0x487B57E0,
        accent = 0xFF6844C7.toInt(),
        accentSoft = 0xFFF2EAFF.toInt(),
    ),
    GILT_HONEY(
        id = "gilt_honey",
        label = "流金蜜桃",
        subtitle = "暖白流金晨光 · VIP 限定",
        vipOnly = true,
        canvasBase = 0xFFFFFCF7.toInt(),
        glowTopLeft = 0xBDFFEDC2.toInt(),
        glowTopRight = 0xBDFFE2D6.toInt(),
        ctaStart = 0xFFFFB257.toInt(),
        ctaEnd = 0xFFF06C43.toInt(),
        ctaGlow = 0x50F06C43,
        accent = 0xFFD9562E.toInt(),
        accentSoft = 0xFFFFEFE3.toInt(),
    ),
    MILKY_CAT(
        id = "milky_cat", label = "奶盖猫窝", subtitle = "奶白绒布 · 淡紫针脚", vipOnly = true,
        canvasBase = 0xfffffbf5.toInt(), glowTopLeft = 0xbde2e6f8.toInt(), glowTopRight = 0xbdeee9f7.toInt(),
        ctaStart = 0xff7585b8.toInt(), ctaEnd = 0xff536297.toInt(), ctaGlow = 0x435a6aa0,
        accent = 0xff48598d.toInt(), accentSoft = 0xffe6e8f7.toInt(),
    ),
    POCKET_FARM(
        id = "pocket_farm", label = "零钱牧场", subtitle = "春日草甸 · 农事账簿", vipOnly = true,
        canvasBase = 0xfffffdf2.toInt(), glowTopLeft = 0xbde9f2d3.toInt(), glowTopRight = 0xbdfcf0c4.toInt(),
        ctaStart = 0xff658d46.toInt(), ctaEnd = 0xff3c733c.toInt(), ctaGlow = 0x40467039,
        accent = 0xff386739.toInt(), accentSoft = 0xffe5f2ce.toInt(),
    ),
    QQ_FARM(
        id = "qq_farm", label = "QQ农场", subtitle = "好友菜园 · 草帽企鹅", vipOnly = true,
        canvasBase = 0xfffffef7.toInt(), glowTopLeft = 0xc1e7f4c3.toInt(), glowTopRight = 0xbdfff0c7.toInt(),
        ctaStart = 0xff81a64a.toInt(), ctaEnd = 0xff407c3c.toInt(), ctaGlow = 0x445e843a,
        accent = 0xff35683a.toInt(), accentSoft = 0xffe6f0cf.toInt(),
    ),
    JOURNEY_WEST(
        id = "journey_west", label = "西行取经", subtitle = "青绿山水 · 经册朱印", vipOnly = true,
        canvasBase = 0xfffffcf2.toInt(), glowTopLeft = 0xbdd9eee1.toInt(), glowTopRight = 0xbdf4eacc.toInt(),
        ctaStart = 0xff367964.toInt(), ctaEnd = 0xff216152.toInt(), ctaGlow = 0x442c6954,
        accent = 0xff256353.toInt(), accentSoft = 0xffe1eee2.toInt(),
    ),
    RIFT_SHOP(
        id = "rift_shop", label = "峡谷商店", subtitle = "林地青绿 · 符文账簿", vipOnly = true,
        canvasBase = 0xfffffaf0.toInt(), glowTopLeft = 0xbde9ddbb.toInt(), glowTopRight = 0xbddce9dc.toInt(),
        ctaStart = 0xff41806b.toInt(), ctaEnd = 0xff215d50.toInt(), ctaGlow = 0x40265c4c,
        accent = 0xff215e50.toInt(), accentSoft = 0xffe0ecdf.toInt(),
    ),
    BEIKA_OFFICE(
        id = "beika_office", label = "米花事务所", subtitle = "钴蓝卷宗 · 白纸票签", vipOnly = true,
        canvasBase = 0xfffffdf8.toInt(), glowTopLeft = 0xbdd6e6f5.toInt(), glowTopRight = 0xbde9edf5.toInt(),
        ctaStart = 0xffdf542f.toInt(), ctaEnd = 0xffbd3829.toInt(), ctaGlow = 0x40b64132,
        accent = 0xff2b5583.toInt(), accentSoft = 0xffe2edf8.toInt(),
    ),
    MAHJONG(
        id = "mahjong", label = "欢乐麻将", subtitle = "青背牌墙 · 象牙牌面", vipOnly = true,
        canvasBase = 0xfffffbef.toInt(), glowTopLeft = 0xbde6edcf.toInt(), glowTopRight = 0xbdffedcf.toInt(),
        ctaStart = 0xff518459.toInt(), ctaEnd = 0xff246140.toInt(), ctaGlow = 0x43577e4e,
        accent = 0xff2b6543.toInt(), accentSoft = 0xffe2edda.toInt(),
    ),
    POKEMON_CENTER(
        id = "pokemon_center", label = "精灵中心", subtitle = "红白前台 · 六槽回复机", vipOnly = true,
        canvasBase = 0xfffbfdff.toInt(), glowTopLeft = 0xbde4f0fa.toInt(), glowTopRight = 0xbdffe5de.toInt(),
        ctaStart = 0xfff26151.toInt(), ctaEnd = 0xffc33430.toInt(), ctaGlow = 0x408d3d3a,
        accent = 0xffaa312d.toInt(), accentSoft = 0xffffe7e1.toInt(),
    ),
    CLOUD_PATISSERIE(
        id = "cloud_patisserie", label = "云端甜品账房", subtitle = "云蓝奶白 · 莓果甜品柜", vipOnly = true,
        canvasBase = 0xfff7fbff.toInt(), glowTopLeft = 0xbdd8eeff.toInt(), glowTopRight = 0xbdffeaf0.toInt(),
        ctaStart = 0xffdc5874.toInt(), ctaEnd = 0xffb52d4d.toInt(), ctaGlow = 0x45b73a56,
        accent = 0xffa9314f.toInt(), accentSoft = 0xffffe9f0.toInt(),
    ),
    WEEDING(
        id = "weeding", label = "除草打工记", subtitle = "草叶手账 · 蒲公英工资袋", vipOnly = true,
        canvasBase = 0xfffffdf7.toInt(), glowTopLeft = 0xbde6f0d5.toInt(), glowTopRight = 0xbdfff0cd.toInt(),
        ctaStart = 0xff88a951.toInt(), ctaEnd = 0xff587f42.toInt(), ctaGlow = 0x42617f46,
        accent = 0xff52723c.toInt(), accentSoft = 0xffe6efda.toInt(),
    ),
    TONGFU_INN(
        id = "tongfu_inn", label = "同福客栈", subtitle = "天青瓦檐 · 掌柜账房", vipOnly = true,
        canvasBase = 0xfffffcf6.toInt(), glowTopLeft = 0xbde2ecea.toInt(), glowTopRight = 0xbdf7e5d0.toInt(),
        ctaStart = 0xffc4693d.toInt(), ctaEnd = 0xffa43b24.toInt(), ctaGlow = 0x4567482a,
        accent = 0xff973d27.toInt(), accentSoft = 0xfff5e6d6.toInt(),
    ),
    WORLD_PROPERTY_BANK(
        id = "world_property_bank", label = "环游地产银行", subtitle = "环游棋盘 · 地图地契", vipOnly = true,
        canvasBase = 0xfffffaf3.toInt(), glowTopLeft = 0xbdffe3d7.toInt(), glowTopRight = 0xbde6edff.toInt(),
        ctaStart = 0xffed7951.toInt(), ctaEnd = 0xffca402e.toInt(), ctaGlow = 0x45c4553c,
        accent = 0xffad392a.toInt(), accentSoft = 0xffffe7dc.toInt(),
    ),
    HYRULE_RUPEES(
        id = "hyrule_rupees", label = "卢比钱袋", subtitle = "海拉鲁晴空 · 席卡石板", vipOnly = true,
        canvasBase = 0xfffffbef.toInt(), glowTopLeft = 0xbde0f0ed.toInt(), glowTopRight = 0xbdfff0cb.toInt(),
        ctaStart = 0xff508645.toInt(), ctaEnd = 0xff276540.toInt(), ctaGlow = 0x405a8050,
        accent = 0xff2c623c.toInt(), accentSoft = 0xffe4edd6.toInt(),
    ),
    B612_ROSE(
        id = "b612_rose", label = "B612 玫瑰手账", subtitle = "晨曦星云 · 水彩玫瑰", vipOnly = true,
        canvasBase = 0xfffffaf5.toInt(), glowTopLeft = 0xbde2e7f5.toInt(), glowTopRight = 0xbdffdfdb.toInt(),
        ctaStart = 0xffdb7046.toInt(), ctaEnd = 0xffb74b37.toInt(), ctaGlow = 0x44ab6b52,
        accent = 0xffa84834.toInt(), accentSoft = 0xffffede4.toInt(),
    ),
    ANYA_PEANUT_VAULT(
        id = "anya_peanut_vault", label = "阿尼亚花生金库", subtitle = "伊甸学园 · 黑金麦穗", vipOnly = true,
        canvasBase = 0xfffcfbf7.toInt(), glowTopLeft = 0xc0cfded7.toInt(), glowTopRight = 0x8af7b4c6.toInt(),
        ctaStart = 0xff465b4e.toInt(), ctaEnd = 0xff1e2229.toInt(), ctaGlow = 0x455f694e,
        accent = 0xff4a6b5d.toInt(), accentSoft = 0xffe4ece5.toInt(),
    ),
    JERRY_CHEESE_VAULT(
        id = "jerry_cheese_vault", label = "杰瑞奶酪金库", subtitle = "奶酪金库 · 曲奇账本", vipOnly = true,
        canvasBase = 0xfffffdf7.toInt(), glowTopLeft = 0x88fff0c5.toInt(), glowTopRight = 0x55ffe9b2,
        ctaStart = 0xffffd853.toInt(), ctaEnd = 0xffc4882e.toInt(), ctaGlow = 0x44dbac51,
        accent = 0xff795020.toInt(), accentSoft = 0xffffefc5.toInt(),
    ),
    VILLAGE_TILL(
        id = "village_till", label = "山坡收银台", subtitle = "村庄小票 · 条纹柜台", vipOnly = true,
        canvasBase = 0xfffffdf6.toInt(), glowTopLeft = 0xbde7f3f8.toInt(), glowTopRight = 0xbdffebd4.toInt(),
        ctaStart = 0xfff7d776.toInt(), ctaEnd = 0xffedb849.toInt(), ctaGlow = 0x45d39848,
        accent = 0xff265e83.toInt(), accentSoft = 0xffe1eff6.toInt(),
    ),
    STARRY_PAYDAY(
        id = "starry_payday", label = "繁星打工票根", subtitle = "STARRY 演出票根 · 工资信封", vipOnly = true,
        canvasBase = 0xfffffbf7.toInt(), glowTopLeft = 0x88ffcddf.toInt(), glowTopRight = 0x66c3e6ff,
        ctaStart = 0xffce4d65.toInt(), ctaEnd = 0xffad2e53.toInt(), ctaGlow = 0x44ae4061,
        accent = 0xffa42c4a.toInt(), accentSoft = 0xffffe7ed.toInt(),
    ),
    ARENDELLE_CRYSTAL(
        id = "arendelle_crystal", label = "阿伦黛尔冰晶", subtitle = "极光港湾 · 夏日基金", vipOnly = true,
        canvasBase = 0xfff8faff.toInt(), glowTopLeft = 0xbdd4e5ff.toInt(), glowTopRight = 0xbde8dffc.toInt(),
        ctaStart = 0xff6d91d5.toInt(), ctaEnd = 0xff345799.toInt(), ctaGlow = 0x444666a9,
        accent = 0xff365999.toInt(), accentSoft = 0xffe6edff.toInt(),
    ),
    TANGERINE_TREASURY(
        id = "tangerine_treasury", label = "橘子园金库", subtitle = "白帆海图 · 娜美的贝利宝箱", vipOnly = true,
        canvasBase = 0xfffffaf0.toInt(), glowTopLeft = 0x99c3e7ef.toInt(), glowTopRight = 0x88ffdfac.toInt(),
        ctaStart = 0xffcc6019.toInt(), ctaEnd = 0xffa94614.toInt(), ctaGlow = 0x44c3601e,
        accent = 0xff974010.toInt(), accentSoft = 0xffffedd1.toInt(),
    ),
    CHUNTIAN_CAFE(
        id = "chuntian_cafe", label = "春田花花冰室", subtitle = "薄荷方砖 · 菠萝油与旅行存钱猪", vipOnly = true,
        canvasBase = 0xfffffcf3.toInt(), glowTopLeft = 0xbdd6e9d8.toInt(), glowTopRight = 0x88ffe4ca.toInt(),
        ctaStart = 0xffd65b38.toInt(), ctaEnd = 0xffad432a.toInt(), ctaGlow = 0x44b75235,
        accent = 0xff9c3a26.toInt(), accentSoft = 0xffffeadb.toInt(),
    ),
    CARROT_DEFENSE(
        id = "carrot_defense", label = "纯金大萝卜防线", subtitle = "阿波的天空云岛 · 金萝卜奖励台", vipOnly = true,
        canvasBase = 0xfffffcf6.toInt(), glowTopLeft = 0xbde0f4ff.toInt(), glowTopRight = 0xbdeaf4d6.toInt(),
        ctaStart = 0xffed893d.toInt(), ctaEnd = 0xffb54b26.toInt(), ctaGlow = 0x44cb823b,
        accent = 0xff964324.toInt(), accentSoft = 0xffffe9d4.toInt(),
    ),
    NYANKO_BANK(
        id = "nyanko_bank", label = "猫咪老师存钱罐", subtitle = "木漏日与和纸 · 三花瓷罐", vipOnly = true,
        canvasBase = 0xfffffcf3.toInt(), glowTopLeft = 0x99e1ead1.toInt(), glowTopRight = 0x88f6e4c8.toInt(),
        ctaStart = 0xffd57a4f.toInt(), ctaEnd = 0xffab442e.toInt(), ctaGlow = 0x45ab6140,
        accent = 0xff8a402c.toInt(), accentSoft = 0xffefe9d7.toInt(),
    ),
    ONSEN_PRESIDENT(
        id = "onsen_president", label = "温泉商店街", subtitle = "入浴券 · 社长决算书", vipOnly = true,
        canvasBase = 0xfffffaed.toInt(), glowTopLeft = 0xbdeaeed9.toInt(), glowTopRight = 0xbdf8e3cd.toInt(),
        ctaStart = 0xff5d7852.toInt(), ctaEnd = 0xff405e43.toInt(), ctaGlow = 0x42687c49,
        accent = 0xff456346.toInt(), accentSoft = 0xffe3ecd8.toInt(),
    ),
    YUZU_ONSEN(
        id = "yuzu_onsen", label = "柚子温泉", subtitle = "清泉蓝 · 桧木露天池", vipOnly = true,
        canvasBase = 0xfff1faf8.toInt(), glowTopLeft = 0xc1bde7e6.toInt(), glowTopRight = 0xbff9e0bc.toInt(),
        ctaStart = 0xffe9942c.toInt(), ctaEnd = 0xffb65311.toInt(), ctaGlow = 0x4bd38735,
        accent = 0xffa95215.toInt(), accentSoft = 0xffffecd4.toInt(),
    ),
    UNCLE_ZODIAC(
        id = "uncle_zodiac", label = "古董店符咒", subtitle = "朱砂木阁 · 十二生肖玉符", vipOnly = true,
        canvasBase = 0xfffffaee.toInt(), glowTopLeft = 0xbce5efd9.toInt(), glowTopRight = 0xbcf8dfcb.toInt(),
        ctaStart = 0xff739568.toInt(), ctaEnd = 0xff3d694e.toInt(), ctaGlow = 0x48467759,
        accent = 0xffa4402b.toInt(), accentSoft = 0xfffbe7d9.toInt(),
    ),
    SEINE_MENU(
        id = "seine_menu", label = "塞纳河描金白瓷", subtitle = "巴黎晨光 · 铜锅菜单", vipOnly = true,
        canvasBase = 0xfffffbf4.toInt(), glowTopLeft = 0xa9f1dfc9.toInt(), glowTopRight = 0x8ce6ecf1.toInt(),
        ctaStart = 0xffcd7044.toInt(), ctaEnd = 0xffad3b24.toInt(), ctaGlow = 0x45845132,
        accent = 0xff28536f.toInt(), accentSoft = 0xffe7eef2.toInt(),
    ),
    DUNHUANG_LOTUS(
        id = "dunhuang_lotus", label = "敦煌莲花藻井", subtitle = "熟宣流金 · 九色鹿守钱袋", vipOnly = true,
        canvasBase = 0xfffff3dd.toInt(), glowTopLeft = 0xbddbca96.toInt(), glowTopRight = 0xbcecd0ad.toInt(),
        ctaStart = 0xffb8663a.toInt(), ctaEnd = 0xffa33e29.toInt(), ctaGlow = 0x486f4429,
        accent = 0xff286b5c.toInt(), accentSoft = 0xffe5ecd6.toInt(),
    ),
    SUBWAY_BOARD(
        id = "subway_board", label = "涂鸦滑板", subtitle = "阳光站台 · 吸金磁铁", vipOnly = true,
        canvasBase = 0xfff8f7fb.toInt(), glowTopLeft = 0xbaffd4c3.toInt(), glowTopRight = 0xbad9eaff.toInt(),
        ctaStart = 0xfff58a47.toInt(), ctaEnd = 0xffca3d2d.toInt(), ctaGlow = 0x49cb653e,
        accent = 0xff23599f.toInt(), accentSoft = 0xffdfeeff.toInt(),
    ),
    WONKA_TICKET(
        id = "wonka_ticket", label = "旺卡纯金奖券", subtitle = "旺卡紫丝绒 · 白巧克力夹心", vipOnly = true,
        canvasBase = 0xfffff8eb.toInt(), glowTopLeft = 0x99ffdfaa.toInt(), glowTopRight = 0x88f1d7e1.toInt(),
        ctaStart = 0xffb65373.toInt(), ctaEnd = 0xff7c2f53.toInt(), ctaGlow = 0x449a3658,
        accent = 0xff8b2a4d.toInt(), accentSoft = 0xfffae3e8.toInt(),
    ),
    BUTTERBEAR_BAKERY(
        id = "butterbear_bakery", label = "开心果甜品车", subtitle = "黄油小熊 · 熊掌华夫饼", vipOnly = true,
        canvasBase = 0xfffff9ea.toInt(), glowTopLeft = 0xc8d9e5b5.toInt(), glowTopRight = 0xb2ffe6ca.toInt(),
        ctaStart = 0xff879a54.toInt(), ctaEnd = 0xff586f37.toInt(), ctaGlow = 0x455f793d,
        accent = 0xffac4c2d.toInt(), accentSoft = 0xfff8e4c8.toInt(),
    ),
    PIXIU_JADE(
        id = "pixiu_jade", label = "小貔貅玉印", subtitle = "羊脂白玉 · 翡翠通勤钱袋", vipOnly = true,
        canvasBase = 0xfffcfcf4.toInt(), glowTopLeft = 0xbcddece0.toInt(), glowTopRight = 0xbcefdccc.toInt(),
        ctaStart = 0xff699478.toInt(), ctaEnd = 0xff30674c.toInt(), ctaGlow = 0x48467759,
        accent = 0xffb5442d.toInt(), accentSoft = 0xfffae6da.toInt(),
    ),
    BRICK_STUD_VAULT(
        id = "brick_stud_vault", label = "积木金库", subtitle = "光面砖键 · 紫金圆币", vipOnly = true,
        canvasBase = 0xfffffaf6.toInt(), glowTopLeft = 0x88ffe8d6.toInt(), glowTopRight = 0x66ebd9f5,
        ctaStart = 0xffffca46.toInt(), ctaEnd = 0xffed891a.toInt(), ctaGlow = 0x469d692b,
        accent = 0xff653888.toInt(), accentSoft = 0xffefe1f8.toInt(),
    ),
    YOROZUYA_WAVE(
        id = "yorozuya_wave", label = "万事屋青海波", subtitle = "草莓牛奶 · 万事屋工作簿", vipOnly = true,
        canvasBase = 0xfffffafb.toInt(), glowTopLeft = 0xbdcfe9fa.toInt(), glowTopRight = 0xbdffdae7.toInt(),
        ctaStart = 0xff4889b8.toInt(), ctaEnd = 0xff295e8f.toInt(), ctaGlow = 0x45497ea6,
        accent = 0xff2a6290.toInt(), accentSoft = 0xffe1eff9.toInt(),
    ),
    MENDL_KEYS(
        id = "mendl_keys", label = "门童金钥匙", subtitle = "孟德尔甜点盒 · 酒店礼宾台", vipOnly = true,
        canvasBase = 0xfffff8f4.toInt(), glowTopLeft = 0xbdf6c9d2.toInt(), glowTopRight = 0xbddbeaf2.toInt(),
        ctaStart = 0xffa95273.toInt(), ctaEnd = 0xff753753.toInt(), ctaGlow = 0x449e5670,
        accent = 0xff91405e.toInt(), accentSoft = 0xfffae3e9.toInt(),
    ),
    EGGY_RAINBOW_HOUSE(
        id = "eggy_rainbow_house", label = "蛋仔岛彩虹币盲盒屋", subtitle = "软胶蛋仔 · 彩虹币罐", vipOnly = true,
        canvasBase = 0xfffffaf6.toInt(), glowTopLeft = 0xbdffe6cb.toInt(), glowTopRight = 0xbde5dbff.toInt(),
        ctaStart = 0xffffa453.toInt(), ctaEnd = 0xffe36532.toInt(), ctaGlow = 0x48e57c47,
        accent = 0xffa43e21.toInt(), accentSoft = 0xffffe5d8.toInt(),
    ),
    JUXIALOU_CHEF(
        id = "juxialou_chef", label = "菊下楼特级账本", subtitle = "青花白瓷 · 竹笼金元宝", vipOnly = true,
        canvasBase = 0xfffffcf7.toInt(), glowTopLeft = 0x99ffe9dc.toInt(), glowTopRight = 0x99e1eaf4.toInt(),
        ctaStart = 0xffdd7240.toInt(), ctaEnd = 0xffad4028.toInt(), ctaGlow = 0x45ba6339,
        accent = 0xff294e7a.toInt(), accentSoft = 0xffe7eff6.toInt(),
    ),
    ACE_COURT(
        id = "ace_court", label = "成步堂消费审判庭", subtitle = "浅木法庭 · 蓝红证物夹", vipOnly = true,
        canvasBase = 0xfffffcf6.toInt(), glowTopLeft = 0xbdffe0b7.toInt(), glowTopRight = 0xbddde8f7.toInt(),
        ctaStart = 0xff52729e.toInt(), ctaEnd = 0xff2a507d.toInt(), ctaGlow = 0x4353739d,
        accent = 0xff294d7b.toInt(), accentSoft = 0xffe5edf8.toInt(),
    ),
    GRASSLAND_PAN(
        id = "grassland_pan", label = "青青草原平底锅", subtitle = "羊毛毡羊村 · 家庭钱袋", vipOnly = true,
        canvasBase = 0xfffffdf6.toInt(), glowTopLeft = 0xbdd5edfc.toInt(), glowTopRight = 0xbddeedbf.toInt(),
        ctaStart = 0xffdc6947.toInt(), ctaEnd = 0xffab3e2d.toInt(), ctaGlow = 0x42739050,
        accent = 0xff426d37.toInt(), accentSoft = 0xffe3efda.toInt(),
    ),
    BANANA_MOON_LAB(
        id = "banana_moon_lab", label = "香蕉金库", subtitle = "格鲁实验室 · 月相计划簿", vipOnly = true,
        canvasBase = 0xfff5f7fa.toInt(), glowTopLeft = 0x99e7edf6.toInt(), glowTopRight = 0x68ffedb4,
        ctaStart = 0xff4675a1.toInt(), ctaEnd = 0xff244b74.toInt(), ctaGlow = 0x47405e81,
        accent = 0xff244b74.toInt(), accentSoft = 0xffe2edf8.toInt(),
    ),
    BANCHO_SUSHI(
        id = "bancho_sushi", label = "班乔寿司店", subtitle = "蓝洞海面 · 桧木结算单", vipOnly = true,
        canvasBase = 0xfffffaef.toInt(), glowTopLeft = 0xbde5f2ee.toInt(), glowTopRight = 0xbdffe3b9.toInt(),
        ctaStart = 0xffce5836.toInt(), ctaEnd = 0xffa44028.toInt(), ctaGlow = 0x48984a2e,
        accent = 0xff9e3c26.toInt(), accentSoft = 0xffffe4cc.toInt(),
    ),
    MOOMIN_HANDBAG(
        id = "moomin_handbag", label = "姆明妈妈的手提包", subtitle = "薄雾松林 · 桦木手账", vipOnly = true,
        canvasBase = 0xfffbfaf6.toInt(), glowTopLeft = 0xa0dbe8d9.toInt(), glowTopRight = 0x88eee7d8.toInt(),
        ctaStart = 0xff638169.toInt(), ctaEnd = 0xff3e5c46.toInt(), ctaGlow = 0x415c735e,
        accent = 0xff45644b.toInt(), accentSoft = 0xffe3ebdf.toInt(),
    ),
    KIRBY_MOCHI_HOUSE(
        id = "kirby_mochi_house", label = "噗噗噗麻薯屋", subtitle = "梦之泉彩虹 · 星光麻薯", vipOnly = true,
        canvasBase = 0xfffffbfd.toInt(), glowTopLeft = 0xbdfbe2ec.toInt(), glowTopRight = 0xbddcf2ff.toInt(),
        ctaStart = 0xffd9638e.toInt(), ctaEnd = 0xffa63d66.toInt(), ctaGlow = 0x44c77696,
        accent = 0xff95365e.toInt(), accentSoft = 0xffffe5ef.toInt(),
    ),
    PAWPSICLE_STAND(
        id = "pawpsicle_stand", label = "尼克爪爪冰棍", subtitle = "阳光棕榈 · 樱桃爪爪冰", vipOnly = true,
        canvasBase = 0xffFFFDF9.toInt(), glowTopLeft = 0xbdC8EEE5.toInt(), glowTopRight = 0xbdFFEBBA.toInt(),
        ctaStart = 0xffFF8288.toInt(), ctaEnd = 0xffE13D56.toInt(), ctaGlow = 0x45E84759,
        accent = 0xffA72F44.toInt(), accentSoft = 0xffFFE2DF.toInt(),
    ),
    SAKURA_CLEAR_JOURNAL(
        id = "sakura_clear_journal", label = "梦之杖库洛手账", subtitle = "樱粉流金 · 白羽封印星章", vipOnly = true,
        canvasBase = 0xfffffbfd.toInt(), glowTopLeft = 0xbdfad4e0.toInt(), glowTopRight = 0xbdede2f3.toInt(),
        ctaStart = 0xffdb6588.toInt(), ctaEnd = 0xffb52650.toInt(), ctaGlow = 0x44ba4266,
        accent = 0xff9b2f55.toInt(), accentSoft = 0xffffe5ef.toInt(),
    ),
    HAMM_CLOUD_BANK(
        id = "hamm_cloud_bank", label = "火腿云朵房", subtitle = "蓝天玩具箱 · 火腿存钱罐", vipOnly = true,
        canvasBase = 0xfffffdf8.toInt(), glowTopLeft = 0xbdd7efff.toInt(), glowTopRight = 0xbdfff0c8.toInt(),
        ctaStart = 0xffc55768.toInt(), ctaEnd = 0xffa1384b.toInt(), ctaGlow = 0x42d46b79,
        accent = 0xff963c4c.toInt(), accentSoft = 0xffffe0dd.toInt(),
    ),
    MOLE_BEAN_BANK(
        id = "mole_bean_bank", label = "摩尔豆银行", subtitle = "淘淘乐街 · SMC 职业手帐", vipOnly = true,
        canvasBase = 0xfffffbf4.toInt(), glowTopLeft = 0xbdffe1c9.toInt(), glowTopRight = 0xbdddeef2.toInt(),
        ctaStart = 0xfff59445.toInt(), ctaEnd = 0xffd4512d.toInt(), ctaGlow = 0x44df8450,
        accent = 0xffa33b23.toInt(), accentSoft = 0xffffe6d1.toInt(),
    ),
    MISAE_CHOCOBI(
        id = "misae_chocobi", label = "春日部家计簿", subtitle = "美伢的收据 · 蜡笔手绘", vipOnly = true,
        canvasBase = 0xfffffaf1.toInt(), glowTopLeft = 0xbdfbe8dc.toInt(), glowTopRight = 0xbdfff2cb.toInt(),
        ctaStart = 0xffdd6042.toInt(), ctaEnd = 0xffc63e31.toInt(), ctaGlow = 0x40d25943,
        accent = 0xffb33d2f.toInt(), accentSoft = 0xffffe7db.toInt(),
    ),
    TOPAZ_NUMBY(
        id = "topaz_numby", label = "账账全息券", subtitle = "白金票据 · 珊瑚封签", vipOnly = true,
        canvasBase = 0xfffffaf9.toInt(), glowTopLeft = 0xbde6def2.toInt(), glowTopRight = 0xbdffead8.toInt(),
        ctaStart = 0xffc84736.toInt(), ctaEnd = 0xffa23330.toInt(), ctaGlow = 0x42ab4d46,
        accent = 0xffa43831.toInt(), accentSoft = 0xffffeae4.toInt(),
    ),
    EMERALD_EXCHANGE(
        id = "emerald_exchange", label = "绿宝石交易所", subtitle = "村民摊位 · 红石压力板", vipOnly = true,
        canvasBase = 0xfffbfef9.toInt(), glowTopLeft = 0xbde1f4ec.toInt(), glowTopRight = 0xbddeeffc.toInt(),
        ctaStart = 0xff3da367.toInt(), ctaEnd = 0xff1a7141.toInt(), ctaGlow = 0x423e9862,
        accent = 0xff276541.toInt(), accentSoft = 0xffe4f4e8.toInt(),
    ),
    MARIGOLD_YARD(
        id = "marigold_yard", label = "金盏花后院", subtitle = "后院草坪 · 金银零钱", vipOnly = true,
        canvasBase = 0xfffffbe9.toInt(), glowTopLeft = 0xbde1eed0.toInt(), glowTopRight = 0xbdfff0b6.toInt(),
        ctaStart = 0xff81ac4c.toInt(), ctaEnd = 0xff48782e.toInt(), ctaGlow = 0x40557f32,
        accent = 0xff4b702f.toInt(), accentSoft = 0xffe3ecc7.toInt(),
    ),
    BELLS_ISLAND(
        id = "bells_island", label = "铃钱岛", subtitle = "岛民账本 · 草坪与海岸", vipOnly = true,
        canvasBase = 0xfffffcf2.toInt(), glowTopLeft = 0xbddaeedb.toInt(), glowTopRight = 0xbdfff0d6.toInt(),
        ctaStart = 0xff639b55.toInt(), ctaEnd = 0xff34754c.toInt(), ctaGlow = 0x43588253,
        accent = 0xff2e6845.toInt(), accentSoft = 0xffdfefdc.toInt(),
    ),
    PALACE_ALLOWANCE(
        id = "palace_allowance", label = "内务府月例银子", subtitle = "点翠妆匣 · 羊脂玉兰印", vipOnly = true,
        canvasBase = 0xfffffaf7.toInt(), glowTopLeft = 0xc1f0dadf.toInt(), glowTopRight = 0xbde1f0e8.toInt(),
        ctaStart = 0xff398c89.toInt(), ctaEnd = 0xff19656d.toInt(), ctaGlow = 0x45276a6e,
        accent = 0xff246967.toInt(), accentSoft = 0xffdeeee7.toInt(),
    ),
    NORDIC_TITANIUM(
        id = "nordic_titanium",
        label = "浅海琉璃",
        subtitle = "浅海浮光水波 · VIP 限定",
        vipOnly = true,
        canvasBase = 0xFFEEF8FA.toInt(),
        glowTopLeft = 0xBDC4F0F7.toInt(),
        glowTopRight = 0xBDE2EEFF.toInt(),
        ctaStart = 0xFF4FD1C5.toInt(),
        ctaEnd = 0xFF168CA3.toInt(),
        ctaGlow = 0x48168CA3,
        accent = 0xFF0E7490.toInt(),
        accentSoft = 0xFFDFF7FA.toInt(),
    ),
    SHOHOKU_COURT(
        id = "shohoku_court", label = "湘北队务计分台", subtitle = "镰仓道口 · 球衣织带与战靴", vipOnly = true,
        canvasBase = 0xfffffaf0.toInt(), glowTopLeft = 0x99f4d7b5.toInt(), glowTopRight = 0x99d7e8df.toInt(),
        ctaStart = 0xffe47147.toInt(), ctaEnd = 0xffb63629.toInt(), ctaGlow = 0x44bc4a35,
        accent = 0xffa9372a.toInt(), accentSoft = 0xfffae7da.toInt(),
    ),
    CAMP_D20(
        id = "camp_d20", label = "晨曦营地骰", subtitle = "羊皮队账 · 包金砂树脂骰", vipOnly = true,
        canvasBase = 0xfffff9ed.toInt(), glowTopLeft = 0xbdfae7c8.toInt(), glowTopRight = 0x99dfebe0.toInt(),
        ctaStart = 0xff468477.toInt(), ctaEnd = 0xff205e56.toInt(), ctaGlow = 0x44517d61,
        accent = 0xff93502b.toInt(), accentSoft = 0xfff7e7cb.toInt(),
    ),
    WILLOW_PLUMBOB(
        id = "willow_plumbob", label = "柳溪绿水晶", subtitle = "白木小屋 · 绿水晶", vipOnly = true,
        canvasBase = 0xfff4f6eb.toInt(), glowTopLeft = 0xbdd5e9dc.toInt(), glowTopRight = 0xbdfff9e3.toInt(),
        ctaStart = 0xff49755c.toInt(), ctaEnd = 0xff315a43.toInt(), ctaGlow = 0x44315a43,
        accent = 0xff315a43.toInt(), accentSoft = 0xffe1edda.toInt(), themePack = "theme-willow-plumbob",
    ),
    GRIZZCO_GOLDEN_EGG(
        id = "grizzco_golden_egg", label = "熊先生商会打工", subtitle = "鱼卵筐 · 潮墨工牌", vipOnly = true,
        canvasBase = 0xfffbf8f2.toInt(), glowTopLeft = 0xbde7ee9a.toInt(), glowTopRight = 0xbdcde8e5.toInt(),
        ctaStart = 0xffaa4919.toInt(), ctaEnd = 0xff854017.toInt(), ctaGlow = 0x44854017,
        accent = 0xff176762.toInt(), accentSoft = 0xffd9eeea.toInt(), themePack = "theme-grizzco-golden-egg",
    ),
    PELLET_MAZE(
        id = "pellet_maze", label = "黄金豆走廊", subtitle = "蓝色迷宫 · 果冻幽灵", vipOnly = true,
        canvasBase = 0xfffff9f6.toInt(), glowTopLeft = 0xbdffebbe.toInt(), glowTopRight = 0xbdebebfc.toInt(),
        ctaStart = 0xff4253a7.toInt(), ctaEnd = 0xff30408a.toInt(), ctaGlow = 0x4430408a,
        accent = 0xff31418c.toInt(), accentSoft = 0xffe9e9fa.toInt(), themePack = "theme-pellet-maze",
    ),
    COFFEE_JELLY_FLYER(
        id = "coffee_jelly_flyer", label = "咖啡果冻精算师", subtitle = "超市传单 · 咖啡果冻", vipOnly = true,
        canvasBase = 0xfffff6f4.toInt(), glowTopLeft = 0xbdf7d9e1.toInt(), glowTopRight = 0xbde2f0e4.toInt(),
        ctaStart = 0xffb34461.toInt(), ctaEnd = 0xff942f50.toInt(), ctaGlow = 0x44942f50,
        accent = 0xff24674f.toInt(), accentSoft = 0xffe1eee4.toInt(), themePack = "theme-coffee-jelly-flyer",
    ),
    DARUMA_COIN_CART(
        id = "daruma_coin_cart", label = "招福红达摩", subtitle = "朱漆木车 · 铁鼠金币", vipOnly = true,
        canvasBase = 0xfffbf3e8.toInt(), glowTopLeft = 0xbdf7dcc8.toInt(), glowTopRight = 0xbdf9edce.toInt(),
        ctaStart = 0xffab402f.toInt(), ctaEnd = 0xff8f2d22.toInt(), ctaGlow = 0x448f2d22,
        accent = 0xff87372c.toInt(), accentSoft = 0xfff6e1cb.toInt(), themePack = "theme-daruma-coin-cart",
    ),
    GRAPEVINE_GOLD_SEED(
        id = "grapevine_gold_seed", label = "葡萄架下的种金账房", subtitle = "葡萄藤 · 种金陶罐", vipOnly = true,
        canvasBase = 0xfffcf5e8.toInt(), glowTopLeft = 0xbdf3ddb7.toInt(), glowTopRight = 0xbde6e9d3.toInt(),
        ctaStart = 0xff936529.toInt(), ctaEnd = 0xff795021.toInt(), ctaGlow = 0x44795021,
        accent = 0xff35664b.toInt(), accentSoft = 0xffdfebd8.toInt(), themePack = "theme-grapevine-gold-seed",
    ),
    PINEGROVE_HONEY_WAGES(
        id = "pinegrove_honey_wages", label = "工资单与蜂蜜树洞", subtitle = "白桦年轮 · 松果钱罐", vipOnly = true,
        canvasBase = 0xfffaf4e9.toInt(), glowTopLeft = 0xbdffdfad.toInt(), glowTopRight = 0xbddce9de.toInt(),
        ctaStart = 0xffb7481c.toInt(), ctaEnd = 0xff983516.toInt(), ctaGlow = 0x44983516,
        accent = 0xff275d41.toInt(), accentSoft = 0xffe4efda.toInt(), themePack = "theme-pinegrove-honey-wages",
    ),
    REDWOOD_COOP_TOTE(
        id = "redwood_coop_tote", label = "红杉街区合作社", subtitle = "社区木牌 · 帆布拼单袋", vipOnly = true,
        canvasBase = 0xfffaf8f0.toInt(), glowTopLeft = 0xbde1ecd8.toInt(), glowTopRight = 0xbdf3e3cb.toInt(),
        ctaStart = 0xff427256.toInt(), ctaEnd = 0xff325d46.toInt(), ctaGlow = 0x44325d46,
        accent = 0xff375d48.toInt(), accentSoft = 0xffe3edde.toInt(), themePack = "theme-redwood-coop-tote",
    ),
    MARMALADE_SUITCASE(
        id = "marmalade_suitcase", label = "应急橘子果酱", subtitle = "果酱瓶 · 古董皮箱", vipOnly = true,
        canvasBase = 0xfffff6e8.toInt(), glowTopLeft = 0xbdffe1b2.toInt(), glowTopRight = 0xbdf2e7d7.toInt(),
        ctaStart = 0xffa84626.toInt(), ctaEnd = 0xff8b351d.toInt(), ctaGlow = 0x448b351d,
        accent = 0xff345067.toInt(), accentSoft = 0xffe1e8eb.toInt(), themePack = "theme-marmalade-suitcase",
    ),
    BAGEND_ARKENSTONE(
        id = "bagend_arkenstone", label = "夏尔绿门与孤山宝石", subtitle = "袋底洞 · 阿肯宝石", vipOnly = true,
        canvasBase = 0xfffaf7e7.toInt(), glowTopLeft = 0xbde1e9c8.toInt(), glowTopRight = 0xbdf4e8b8.toInt(),
        ctaStart = 0xff466943.toInt(), ctaEnd = 0xff345536.toInt(), ctaGlow = 0x44345536,
        accent = 0xff3c6347.toInt(), accentSoft = 0xffe4ecd7.toInt(), themePack = "theme-bagend-arkenstone",
    ),
    PICNIC_LENS(
        id = "picnic_lens", label = "野餐相机", subtitle = "格纹餐布 · 摄影片夹", vipOnly = true,
        canvasBase = 0xfffff9ed.toInt(), glowTopLeft = 0xbdfae9cf.toInt(), glowTopRight = 0xbde1eedf.toInt(),
        ctaStart = 0xffa46060.toInt(), ctaEnd = 0xff834446.toInt(), ctaGlow = 0x44834446,
        accent = 0xff743e40.toInt(), accentSoft = 0xfff6e4d9.toInt(), themePack = "theme-picnic-lens",
    ),
    NEIKU_ABACUS(
        id = "neiku_abacus", label = "内库算盘", subtitle = "竹简算筹 · 印泥账札", vipOnly = true,
        canvasBase = 0xfffff8e7.toInt(), glowTopLeft = 0xbdebd8b4.toInt(), glowTopRight = 0xbdd8e5cf.toInt(),
        ctaStart = 0xff8e6941.toInt(), ctaEnd = 0xff654d31.toInt(), ctaGlow = 0x44654d31,
        accent = 0xff62492e.toInt(), accentSoft = 0xfff0e7d0.toInt(), themePack = "theme-neiku-abacus",
    ),
    FOREST_GUILD(
        id = "forest_guild", label = "森林公会", subtitle = "林叶会馆 · 守护灵兽", vipOnly = true,
        canvasBase = 0xfff7fbf0.toInt(), glowTopLeft = 0xbddcebc8.toInt(), glowTopRight = 0xbdc9e6de.toInt(),
        ctaStart = 0xff508564.toInt(), ctaEnd = 0xff356547.toInt(), ctaGlow = 0x44356547,
        accent = 0xff315f46.toInt(), accentSoft = 0xffdeedda.toInt(), themePack = "theme-forest-guild",
    ),
    CLOVER_POSTCARDS(
        id = "clover_postcards", label = "四叶草邮局", subtitle = "旅行明信片 · 邮戳绿印", vipOnly = true,
        canvasBase = 0xfffffbed.toInt(), glowTopLeft = 0xbde7e9ca.toInt(), glowTopRight = 0xbddeeee4.toInt(),
        ctaStart = 0xff638351.toInt(), ctaEnd = 0xff405f3e.toInt(), ctaGlow = 0x44405f3e,
        accent = 0xff476949.toInt(), accentSoft = 0xffe5eed9.toInt(), themePack = "theme-clover-postcards",
    ),
    PALICO_CANTEEN(
        id = "palico_canteen", label = "海湾猫饭亭", subtitle = "公会委托 · 鎏金猫爪", vipOnly = true,
        canvasBase = 0xfffff6e7.toInt(), glowTopLeft = 0xbdf7dfbd.toInt(), glowTopRight = 0xbdd6eeef.toInt(),
        ctaStart = 0xffb45935.toInt(), ctaEnd = 0xff883c29.toInt(), ctaGlow = 0x44883c29,
        accent = 0xff87422b.toInt(), accentSoft = 0xfff5e3c8.toInt(), themePack = "theme-palico-canteen",
    ),
    ELIXIR_VAULT(
        id = "elixir_vault", label = "圣水金库", subtitle = "盾徽堡垒 · 圣水宝箱", vipOnly = true,
        canvasBase = 0xfffaf6ff.toInt(), glowTopLeft = 0xbdeadcea.toInt(), glowTopRight = 0xbddfebf6.toInt(),
        ctaStart = 0xff765b95.toInt(), ctaEnd = 0xff594576.toInt(), ctaGlow = 0x44594576,
        accent = 0xff604478.toInt(), accentSoft = 0xfff1e7f5.toInt(), themePack = "theme-elixir-vault",
    ),
    BRIDGE_WALLET_CARE(
        id = "bridge_wallet_care", label = "小桥钱包诊所", subtitle = "药笺印章 · 钱包护理", vipOnly = true,
        canvasBase = 0xfff3fcf8.toInt(), glowTopLeft = 0xbdd4ece2.toInt(), glowTopRight = 0xbdd8edf3.toInt(),
        ctaStart = 0xff428579.toInt(), ctaEnd = 0xff28635d.toInt(), ctaGlow = 0x4428635d,
        accent = 0xff29665d.toInt(), accentSoft = 0xffdcefe7.toInt(), themePack = "theme-bridge-wallet-care",
    ),
    STORYBOOK_DOORS(
        id = "storybook_doors", label = "童话门工坊", subtitle = "彩绘门牌 · 童话工坊", vipOnly = true,
        canvasBase = 0xfffff9ef.toInt(), glowTopLeft = 0xbdf3dfce.toInt(), glowTopRight = 0xbde2e6f6.toInt(),
        ctaStart = 0xff9a5970.toInt(), ctaEnd = 0xff704053.toInt(), ctaGlow = 0x44704053,
        accent = 0xff84475c.toInt(), accentSoft = 0xfff5e2e7.toInt(), themePack = "theme-storybook-doors",
    ),
    JADE_BUN_SHOP(
        id = "jade_bun_shop", label = "翡翠包子铺", subtitle = "竹笼翡翠 · 白瓷点心", vipOnly = true,
        canvasBase = 0xfffafbef.toInt(), glowTopLeft = 0xbddfedcf.toInt(), glowTopRight = 0xbdf6e8cc.toInt(),
        ctaStart = 0xff69905a.toInt(), ctaEnd = 0xff486d43.toInt(), ctaGlow = 0x44486d43,
        accent = 0xff46673f.toInt(), accentSoft = 0xffe5eed9.toInt(), themePack = "theme-jade-bun-shop",
    ),
    SUNDAY_LASAGNA(
        id = "sunday_lasagna", label = "周日千层面", subtitle = "橘猫厨房 · 暖木餐盘", vipOnly = true,
        canvasBase = 0xfffff8ed.toInt(), glowTopLeft = 0xbdf9dfc3.toInt(), glowTopRight = 0xbdf5e4d0.toInt(),
        ctaStart = 0xffba633b.toInt(), ctaEnd = 0xff8c412b.toInt(), ctaGlow = 0x448c412b,
        accent = 0xff91462c.toInt(), accentSoft = 0xfff8e4d5.toInt(), themePack = "theme-sunday-lasagna",
    ),
    KONOHA_FROG_PURSE(
        id = "konoha_frog_purse", label = "木叶青蛙钱包", subtitle = "忍具卷轴 · 青蛙钱袋", vipOnly = true,
        canvasBase = 0xfffff7e7.toInt(), glowTopLeft = 0xbdf3d5a5.toInt(), glowTopRight = 0xbdfff5df.toInt(),
        ctaStart = 0xffb74b28.toInt(), ctaEnd = 0xff97351f.toInt(), ctaGlow = 0x4497351f,
        accent = 0xff97351f.toInt(), accentSoft = 0xfff5e6c6.toInt(), themePack = "theme-konoha-frog-purse",
    ),
    ELF_TRAVEL_GRIMOIRE(
        id = "elf_travel_grimoire", label = "精灵旅途魔导书", subtitle = "旅途手账 · 魔导书扣", vipOnly = true,
        canvasBase = 0xfffffbf3.toInt(), glowTopLeft = 0xbdf1e7da.toInt(), glowTopRight = 0xbdebe6f5.toInt(),
        ctaStart = 0xff866298.toInt(), ctaEnd = 0xff573975.toInt(), ctaGlow = 0x44573975,
        accent = 0xff573975.toInt(), accentSoft = 0xfff5eadb.toInt(), themePack = "theme-elf-travel-grimoire",
    ),
    WISTERIA_CHARCOAL_LEDGER(
        id = "wisteria_charcoal_ledger", label = "藤花炭箱账簿", subtitle = "藤花家纹 · 炭箱账簿", vipOnly = true,
        canvasBase = 0xfffffbf9.toInt(), glowTopLeft = 0xbdeee1f0.toInt(), glowTopRight = 0xbdfff1e9.toInt(),
        ctaStart = 0xff735278.toInt(), ctaEnd = 0xff54375d.toInt(), ctaGlow = 0x4454375d,
        accent = 0xff54375d.toInt(), accentSoft = 0xffe2eee6.toInt(), themePack = "theme-wisteria-charcoal-ledger",
    ),
    DUO_GREEN_LEDGER(
        id = "duo_green_ledger", label = "多邻国绿账本", subtitle = "绿羽储蓄 · 进度徽章", vipOnly = true,
        canvasBase = 0xffffffff.toInt(), glowTopLeft = 0xbdd9f6b7.toInt(), glowTopRight = 0xbdf3fce8.toInt(),
        ctaStart = 0xff4b8c13.toInt(), ctaEnd = 0xff327407.toInt(), ctaGlow = 0x44327407,
        accent = 0xff327407.toInt(), accentSoft = 0xffe8f6d7.toInt(), themePack = "theme-duo-green-ledger",
    ),
    CORNER_CUTLET_BANK(
        id = "corner_cutlet_bank", label = "角落炸猪排储蓄罐", subtitle = "角落小屋 · 炸猪排", vipOnly = true,
        canvasBase = 0xfffffbf6.toInt(), glowTopLeft = 0xbdf9e7d8.toInt(), glowTopRight = 0xbdfaf3e2.toInt(),
        ctaStart = 0xffa54b37.toInt(), ctaEnd = 0xff93402d.toInt(), ctaGlow = 0x4493402d,
        accent = 0xff93402d.toInt(), accentSoft = 0xffeaf0e0.toInt(), themePack = "theme-corner-cutlet-bank",
    ),
    ACRYLIC_HEART_VAULT(
        id = "acrylic_heart_vault", label = "三色亚克力爱心金库", subtitle = "透明层板 · 爱心匣", vipOnly = true,
        canvasBase = 0xfffffafc.toInt(), glowTopLeft = 0xbdffdeef.toInt(), glowTopRight = 0xbde0f4ff.toInt(),
        ctaStart = 0xffb72d73.toInt(), ctaEnd = 0xff982155.toInt(), ctaGlow = 0x44982155,
        accent = 0xff982155.toInt(), accentSoft = 0xfff1e8f6.toInt(), themePack = "theme-acrylic-heart-vault",
    ),
    WHITEBASE_HARO(
        id = "whitebase_haro", label = "白色基地整备库", subtitle = "装甲面板 · 哈罗钱罐", vipOnly = true,
        canvasBase = 0xfff8f8fa.toInt(), glowTopLeft = 0xbddce5f1.toInt(), glowTopRight = 0xbdf6f5f6.toInt(),
        ctaStart = 0xffd04734.toInt(), ctaEnd = 0xffa82e24.toInt(), ctaGlow = 0x44a82e24,
        accent = 0xff244d87.toInt(), accentSoft = 0xffe2e8f1.toInt(), themePack = "theme-whitebase-haro",
    ),
    CHANGAN_CRYSTAL_VAULT(
        id = "changan_crystal_vault", label = "长安水晶金库", subtitle = "长安机关 · 水晶宝库", vipOnly = true,
        canvasBase = 0xfffffbf7.toInt(), glowTopLeft = 0xbdf4ddee.toInt(), glowTopRight = 0xbdfff5df.toInt(),
        ctaStart = 0xff9965a8.toInt(), ctaEnd = 0xff754075.toInt(), ctaGlow = 0x44754075,
        accent = 0xff754075.toInt(), accentSoft = 0xffffefde.toInt(), themePack = "theme-changan-crystal-vault",
    ),
    ARLES_SUNFLOWERS(
        id = "arles_sunflowers", label = "阿尔勒向日葵", subtitle = "画框木纹 · 向日葵", vipOnly = true,
        canvasBase = 0xfffffbf1.toInt(), glowTopLeft = 0xbdfbe7ac.toInt(), glowTopRight = 0xbdfdf6e4.toInt(),
        ctaStart = 0xff3868a6.toInt(), ctaEnd = 0xff234b89.toInt(), ctaGlow = 0x44234b89,
        accent = 0xff234b89.toInt(), accentSoft = 0xfff5ecd6.toInt(), themePack = "theme-arles-sunflowers",
    ),
    ZITAN_CURIO_VAULT(
        id = "zitan_curio_vault", label = "紫檀多宝阁", subtitle = "紫檀榫卯 · 宫藏珍宝", vipOnly = true,
        canvasBase = 0xfffffbf4.toInt(), glowTopLeft = 0xbdeed7b4.toInt(), glowTopRight = 0xbdfffbef.toInt(),
        ctaStart = 0xff884635.toInt(), ctaEnd = 0xff502820.toInt(), ctaGlow = 0x44502820,
        accent = 0xff502820.toInt(), accentSoft = 0xfff5e6d4.toInt(), themePack = "theme-zitan-curio-vault",
    ),
    GOOSECITY_COUNTER(
        id = "goosecity_counter", label = "鹅城账房", subtitle = "城门红匾 · 铜钱账台", vipOnly = true,
        canvasBase = 0xfffff7e9.toInt(), glowTopLeft = 0xbdedd7ae.toInt(), glowTopRight = 0xbdfff3dd.toInt(),
        ctaStart = 0xffd65d2d.toInt(), ctaEnd = 0xffab371c.toInt(), ctaGlow = 0x44ab371c,
        accent = 0xff294755.toInt(), accentSoft = 0xffe0e9ea.toInt(), themePack = "theme-goosecity-counter",
    ),
    YUUKA_CALCULATOR(
        id = "yuuka_calculator", label = "优香计算器查账室", subtitle = "冷蓝算键 · 查账面板", vipOnly = true,
        canvasBase = 0xfff8fbff.toInt(), glowTopLeft = 0xbde8f6ff.toInt(), glowTopRight = 0xbdebeaff.toInt(),
        ctaStart = 0xff4b79d5.toInt(), ctaEnd = 0xff3659b5.toInt(), ctaGlow = 0x443659b5,
        accent = 0xff2d54a6.toInt(), accentSoft = 0xffe2efff.toInt(), themePack = "theme-yuuka-calculator",
    ),
    WHEAT_MERCHANT(
        id = "wheat_merchant", label = "行商麦穗账簿", subtitle = "金麦秤砣 · 商旅行囊", vipOnly = true,
        canvasBase = 0xfffff7e8.toInt(), glowTopLeft = 0xbdf9eacc.toInt(), glowTopRight = 0xbdf0ddba.toInt(),
        ctaStart = 0xffae4b2d.toInt(), ctaEnd = 0xff87311f.toInt(), ctaGlow = 0x4487311f,
        accent = 0xff824023.toInt(), accentSoft = 0xfff5e4c6.toInt(), themePack = "theme-wheat-merchant",
    ),
    ALCHEMY_WATCH(
        id = "alchemy_watch", label = "等价交换银怀表", subtitle = "银质表盘 · 炼金印记", vipOnly = true,
        canvasBase = 0xfffffbf3.toInt(), glowTopLeft = 0xbdd7e6ea.toInt(), glowTopRight = 0xbdfffaec.toInt(),
        ctaStart = 0xffe87337.toInt(), ctaEnd = 0xffb43424.toInt(), ctaGlow = 0x44b43424,
        accent = 0xff285971.toInt(), accentSoft = 0xffe2edf1.toInt(), themePack = "theme-alchemy-watch",
    ),
    BUBBLE_KART(
        id = "bubble_kart", label = "繁荣山丘水泡金币", subtitle = "积木赛道 · 通透水泡", vipOnly = true,
        canvasBase = 0xffeef8ff.toInt(), glowTopLeft = 0xbdcaeaff.toInt(), glowTopRight = 0xbdfff1cf.toInt(),
        ctaStart = 0xffec7626.toInt(), ctaEnd = 0xffcb4620.toInt(), ctaGlow = 0x44cb4620,
        accent = 0xff194c87.toInt(), accentSoft = 0xffd9effe.toInt(), themePack = "theme-bubble-kart",
    ),
    PETER_AVENUE_BANK(
        id = "peter_avenue_bank", label = "彼得大道银行", subtitle = "街角银行 · 铜色门牌", vipOnly = true,
        canvasBase = 0xfffffaef.toInt(), glowTopLeft = 0xbdffe2c7.toInt(), glowTopRight = 0xbdf8e6f4.toInt(),
        ctaStart = 0xffc64e32.toInt(), ctaEnd = 0xffb73d47.toInt(), ctaGlow = 0x44b73d47,
        accent = 0xff355889.toInt(), accentSoft = 0xffe8effc.toInt(), themePack = "theme-peter-avenue-bank",
    ),
    GUMMY_AIRSHIP(
        id = "gummy_airship", label = "尼莫软糖币擂台", subtitle = "软糖气球 · 彩色币章", vipOnly = true,
        canvasBase = 0xfffffaf2.toInt(), glowTopLeft = 0xbdfbd7b9.toInt(), glowTopRight = 0xbdfff2dc.toInt(),
        ctaStart = 0xffc95526.toInt(), ctaEnd = 0xffab351e.toInt(), ctaGlow = 0x44ab351e,
        accent = 0xff285370.toInt(), accentSoft = 0xffe0eef7.toInt(), themePack = "theme-gummy-airship",
    ),
    WOODLAND_HONEY_LARDER(
        id = "woodland_honey_larder", label = "林间蜂蜜储藏室", subtitle = "林间木柜 · 琥珀蜂蜜", vipOnly = true,
        canvasBase = 0xfffff9ed.toInt(), glowTopLeft = 0xbdf7dfa9.toInt(), glowTopRight = 0xbdfff7e8.toInt(),
        ctaStart = 0xffad6426.toInt(), ctaEnd = 0xff894217.toInt(), ctaGlow = 0x44894217,
        accent = 0xff7b421a.toInt(), accentSoft = 0xfff9e3b4.toInt(), themePack = "theme-woodland-honey-larder",
    ),
    RABBIT_TEA_CHINA(
        id = "rabbit_tea_china", label = "白兔怀表与骨瓷茶单", subtitle = "瓷蓝茶盏 · 怀表金边", vipOnly = true,
        canvasBase = 0xfffff9ef.toInt(), glowTopLeft = 0xbddce8ed.toInt(), glowTopRight = 0xbdf7dfda.toInt(),
        ctaStart = 0xffcf6652.toInt(), ctaEnd = 0xffae433c.toInt(), ctaGlow = 0x44ae433c,
        accent = 0xff315667.toInt(), accentSoft = 0xffdeeaee.toInt(), themePack = "theme-rabbit-tea-china",
    ),
    BROWNSTONE_COOKIE_JAR(
        id = "brownstone_cookie_jar", label = "街角曲奇记账铺", subtitle = "街角红砖 · 黄油曲奇", vipOnly = true,
        canvasBase = 0xfffff7e8.toInt(), glowTopLeft = 0xbde5d4b7.toInt(), glowTopRight = 0xbdfff8e8.toInt(),
        ctaStart = 0xffd75727.toInt(), ctaEnd = 0xffad3520.toInt(), ctaGlow = 0x44ad3520,
        accent = 0xff2e466f.toInt(), accentSoft = 0xffe0e7ef.toInt(), themePack = "theme-brownstone-cookie-jar",
    ),
    LUNAR_PRISM_LEDGER(
        id = "lunar_prism_ledger", label = "月棱镜与露娜账本", subtitle = "月光银纸 · 粉晶棱镜", vipOnly = true,
        canvasBase = 0xfffaedf0.toInt(), glowTopLeft = 0xbdf0e0f4.toInt(), glowTopRight = 0xbdfbe5e9.toInt(),
        ctaStart = 0xffad4b71.toInt(), ctaEnd = 0xff8e3962.toInt(), ctaGlow = 0x448e3962,
        accent = 0xff67507e.toInt(), accentSoft = 0xffeae3f6.toInt(), themePack = "theme-lunar-prism-ledger",
    ),
    ATTIC_TANDEM_SAVINGS(
        id = "attic_tandem_savings", label = "阁楼合账工坊", subtitle = "木桌合账 · 双人存匣", vipOnly = true,
        canvasBase = 0xfffaf3e9.toInt(), glowTopLeft = 0xbdf3dbc1.toInt(), glowTopRight = 0xbdfff5ea.toInt(),
        ctaStart = 0xff537e98.toInt(), ctaEnd = 0xff315b77.toInt(), ctaGlow = 0x44315b77,
        accent = 0xff295675.toInt(), accentSoft = 0xffe2edf3.toInt(), themePack = "theme-attic-tandem-savings",
    ),
    XIHONG_CHEQUEBOOK(
        id = "xihong_chequebook", label = "王多鱼的花钱挑战", subtitle = "绿皮支票 · 烫金凭据", vipOnly = true,
        canvasBase = 0xfffff5df.toInt(), glowTopLeft = 0xbdedddad.toInt(), glowTopRight = 0xbdfff8e7.toInt(),
        ctaStart = 0xff346645.toInt(), ctaEnd = 0xff18492f.toInt(), ctaGlow = 0x4418492f,
        accent = 0xff255536.toInt(), accentSoft = 0xffe3eddb.toInt(), themePack = "theme-xihong-chequebook",
    ),
    NADOUTONG_TRAVEL(
        id = "nadoutong_travel", label = "哪都通差旅报销", subtitle = "差旅单夹 · 寄件回执", vipOnly = true,
        canvasBase = 0xfff7f6ef.toInt(), glowTopLeft = 0xbddae6d6.toInt(), glowTopRight = 0xbdf8f4e4.toInt(),
        ctaStart = 0xff4d8067.toInt(), ctaEnd = 0xff2e5f4a.toInt(), ctaGlow = 0x442e5f4a,
        accent = 0xff295b43.toInt(), accentSoft = 0xffe1ecdc.toInt(), themePack = "theme-nadoutong-travel",
    ),
    WUMEN_TREASURE_BASIN(
        id = "wumen_treasure_basin", label = "沈万三聚宝盆与吴门画卷", subtitle = "青瓷聚宝盆 · 吴门画卷", vipOnly = true,
        canvasBase = 0xfffbf3e8.toInt(), glowTopLeft = 0xbdf7ecda.toInt(), glowTopRight = 0xbdedeedc.toInt(),
        ctaStart = 0xffb95332.toInt(), ctaEnd = 0xff9b3c27.toInt(), ctaGlow = 0x449b3c27,
        accent = 0xff345e4d.toInt(), accentSoft = 0xffe3ebdf.toInt(), themePack = "theme-wumen-treasure-basin",
    ),
    TUTU_POCKET_JAR(
        id = "tutu_pocket_jar", label = "动耳神功零花钱罐", subtitle = "暖橘储罐 · 彩色零用签", vipOnly = true,
        canvasBase = 0xfff8f3e7.toInt(), glowTopLeft = 0xbddeeee1.toInt(), glowTopRight = 0xbdfff2cc.toInt(),
        ctaStart = 0xff468057.toInt(), ctaEnd = 0xff326b48.toInt(), ctaGlow = 0x44326b48,
        accent = 0xff306846.toInt(), accentSoft = 0xffdceedd.toInt(), themePack = "theme-tutu-pocket-jar",
    ),
    DUNE_SILVER_FREIGHT(
        id = "dune_silver_freight", label = "暖沙银钢货舱", subtitle = "暖沙运单 · 银钢货箱", vipOnly = true,
        canvasBase = 0xfff3ede7.toInt(), glowTopLeft = 0xbdead8c6.toInt(), glowTopRight = 0xbdfaf6ee.toInt(),
        ctaStart = 0xffba521a.toInt(), ctaEnd = 0xff973b14.toInt(), ctaGlow = 0x44973b14,
        accent = 0xff7b3b16.toInt(), accentSoft = 0xfffbe7d3.toInt(), themePack = "theme-dune-silver-freight",
    ),
    FINISHLINE_CROWN(
        id = "finishline_crown", label = "终点金皇冠", subtitle = "终点旗标 · 鎏金桂冠", vipOnly = true,
        canvasBase = 0xfff5f1fc.toInt(), glowTopLeft = 0xbdffcddf.toInt(), glowTopRight = 0xbde7e4ff.toInt(),
        ctaStart = 0xff9550ba.toInt(), ctaEnd = 0xff644095.toInt(), ctaGlow = 0x44644095,
        accent = 0xff633484.toInt(), accentSoft = 0xffede2fb.toInt(), themePack = "theme-finishline-crown",
    ),
    NORTHSEA_BIRCH_HARBOR(
        id = "northsea_birch_harbor", label = "北海白桦藏宝港", subtitle = "北海运账 · 白桦码头", vipOnly = true,
        canvasBase = 0xfffbf7f1.toInt(), glowTopLeft = 0xbddfede5.toInt(), glowTopRight = 0xbdfff6e8.toInt(),
        ctaStart = 0xff297e61.toInt(), ctaEnd = 0xff165d47.toInt(), ctaGlow = 0x44165d47,
        accent = 0xff1a624b.toInt(), accentSoft = 0xffe5f0e7.toInt(), themePack = "theme-northsea-birch-harbor",
    ),
    UNICORN_CHART_LOG(
        id = "unicorn_chart_log", label = "白雪与独角兽号藏宝图", subtitle = "航海日志 · 羊皮海图", vipOnly = true,
        canvasBase = 0xfffcf6e7.toInt(), glowTopLeft = 0xbdd6e9e9.toInt(), glowTopRight = 0xbdfcf6e7.toInt(),
        ctaStart = 0xff366d82.toInt(), ctaEnd = 0xff285468.toInt(), ctaGlow = 0x44285468,
        accent = 0xff26536a.toInt(), accentSoft = 0xffdcecf0.toInt(), themePack = "theme-unicorn-chart-log",
    ),
    ;

    companion object {
        internal fun selectedOrPackDefault(storedId: String?, themeId: String): WidgetSkin? {
            if (!storedId.isNullOrBlank()) return fromId(storedId)
            return entries.firstOrNull { it.themePack == themeId }
        }

        fun fromId(raw: String?): WidgetSkin {
            val clean = raw?.trim()?.lowercase(Locale.ROOT).orEmpty()
            if (clean == "sea_glass") return NORDIC_TITANIUM
            return entries.firstOrNull { it.id == clean } ?: CLASSIC_PEACH
        }
    }
}

object QuickTapDebounceGuard {
    private val memoryTimestamps = HashMap<Long, Long>()

    /**
     * Pure JVM-testable debounce check preventing double-posting when a home screen
     * quick-tap capsule is tapped repeatedly within [windowMs].
     */
    fun shouldAllowTap(
        history: MutableMap<Long, Long>,
        templateId: Long,
        nowMs: Long,
        windowMs: Long = WidgetSharedSupport.DEBOUNCE_WINDOW_MS,
    ): Boolean {
        if (templateId <= 0L) return false
        val previous = history[templateId]
        if (previous != null && nowMs >= previous && (nowMs - previous) < windowMs) {
            return false
        }
        val pruneThreshold = windowMs * 4L
        if (history.size > 32) {
            val iterator = history.entries.iterator()
            while (iterator.hasNext()) {
                val entry = iterator.next()
                if (nowMs < entry.value || (nowMs - entry.value) >= pruneThreshold) {
                    iterator.remove()
                }
            }
        }
        history[templateId] = nowMs
        return true
    }

    @Synchronized
    fun tryAcquireTap(
        context: Context,
        templateId: Long,
        nowMs: Long = System.currentTimeMillis(),
        windowMs: Long = WidgetSharedSupport.DEBOUNCE_WINDOW_MS,
    ): Boolean {
        if (templateId <= 0L) return false
        val prefs = WidgetSharedSupport.prefs(context)
        val prefKey = "${WidgetSharedSupport.KEY_LAST_TAP_PREFIX}$templateId"
        val persistedLast = prefs.getLong(prefKey, Long.MIN_VALUE)
        if (persistedLast != Long.MIN_VALUE && nowMs >= persistedLast && (nowMs - persistedLast) < windowMs) {
            memoryTimestamps[templateId] = persistedLast
            return false
        }
        if (!shouldAllowTap(memoryTimestamps, templateId, nowMs, windowMs)) {
            return false
        }
        prefs.edit().putLong(prefKey, nowMs).commit()
        return true
    }

    @Synchronized
    fun refreshTapTimestamp(
        context: Context,
        templateId: Long,
        nowMs: Long = System.currentTimeMillis(),
    ) {
        if (templateId <= 0L) return
        memoryTimestamps[templateId] = nowMs
        val prefKey = "${WidgetSharedSupport.KEY_LAST_TAP_PREFIX}$templateId"
        WidgetSharedSupport.prefs(context).edit().putLong(prefKey, nowMs).commit()
    }

    @Synchronized
    internal fun resetForTests(context: Context? = null) {
        memoryTimestamps.clear()
        if (context != null) {
            val editor = WidgetSharedSupport.prefs(context).edit()
            WidgetSharedSupport.prefs(context).all.keys
                .filter { it.startsWith(WidgetSharedSupport.KEY_LAST_TAP_PREFIX) }
                .forEach(editor::remove)
            editor.commit()
        }
    }
}

object WidgetSharedSupport {
    const val PREFS_NAME = "ledger_widget_prefs"
    const val ACTION_TOGGLE_WIDGET_PRIVACY = "net.ankio.ledger.action.TOGGLE_WIDGET_PRIVACY"
    const val ACTION_EXECUTE_QUICK_TAP = "net.ankio.ledger.action.EXECUTE_QUICK_TAP"
    const val EXTRA_WIDGET_TOKEN = "widget_auth_token"
    const val EXTRA_TEMPLATE_ID = "template_id"
    const val SCREEN_QUICK_VOICE = "quick-voice"
    const val DEBOUNCE_WINDOW_MS = 1_200L
    const val MASKED_AMOUNT_TEXT = "¥ ****"
    const val MASKED_STARS = "****"

    internal const val KEY_PRIVACY_MASKED = "widget_privacy_masked"
    internal const val KEY_AUTH_TOKEN = "widget_auth_token"
    internal const val KEY_LAST_TAP_PREFIX = "last_tap_"
    internal const val KEY_WIDGET_SKIN = "widget_skin_id"

    private val ICON_ID_PATTERN = Regex("[a-z0-9-]+")

    private val EXPENSE_CATEGORY_ICONS = mapOf(
        "餐饮" to "dining",
        "交通" to "transit",
        "购物" to "shopping",
        "娱乐" to "entertainment",
        "居住" to "housing",
        "医疗" to "medical",
        "教育" to "education",
        "服饰" to "clothing",
        "日用" to "household",
        "通讯" to "phone",
        "人情" to "social",
        "其他" to "other",
    )

    private val INCOME_CATEGORY_ICONS = mapOf(
        "工资" to "salary",
        "奖金" to "bonus",
        "礼物" to "gift",
        "退款" to "refund",
        "其他收入" to "other-income",
    )

    private val KEYWORD_ICON_RULES: List<Pair<List<String>, String>> = listOf(
        listOf("地铁", "轻轨", "轨道", "metro") to "metro",
        listOf("美式", "拿铁", "瑞幸", "星巴克", "咖啡", "coffee") to "coffee",
        listOf("奶茶", "果茶", "霸王茶姬", "喜茶", "奈雪", "茶饮") to "milk-tea",
        listOf("早餐", "早饭", "早点") to "breakfast",
        listOf("外卖", "盒饭", "便当") to "takeout",
        listOf("火锅", "麻辣烫", "烤肉", "串串") to "hotpot",
        listOf("水果", "果切") to "fruit",
        listOf("零食", "坚果", "薯片") to "snack",
        listOf("甜点", "蛋糕", "面包", "烘焙", "冰淇淋") to "dessert",
        listOf("买菜", "蔬菜", "生鲜") to "vegetables",
        listOf("打车", "滴滴", "网约车", "出租") to "taxi",
        listOf("单车", "骑行", "自行车") to "bicycle",
        listOf("高铁", "火车", "动车", "12306") to "train",
        listOf("机票", "飞机", "航班") to "flight",
        listOf("加油", "油费", "汽油") to "fuel",
        listOf("停车") to "parking",
        listOf("超市", "便利店", "罗森", "全家", "711") to "supermarket",
        listOf("网购", "淘宝", "京东", "拼多多", "快递") to "online",
        listOf("美妆", "护肤", "口红") to "beauty",
        listOf("水费") to "water-bill",
        listOf("电费") to "power-bill",
        listOf("燃气", "煤气") to "gas-bill",
        listOf("宽带", "网费") to "internet",
        listOf("房租") to "rent",
        listOf("电影", "影院") to "cinema",
        listOf("健身", "运动", "羽毛球", "篮球") to "fitness",
        listOf("宠物", "猫粮", "狗粮", "猫咪", "狗狗") to "pet",
    )

    internal fun prefs(context: Context): SharedPreferences =
        (context.applicationContext ?: context).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @Synchronized
    fun isPrivacyMasked(context: Context): Boolean =
        prefs(context).getBoolean(KEY_PRIVACY_MASKED, false)

    @Synchronized
    fun setPrivacyMasked(context: Context, masked: Boolean) {
        prefs(context).edit().putBoolean(KEY_PRIVACY_MASKED, masked).commit()
    }

    @Synchronized
    fun togglePrivacyMasked(context: Context): Boolean {
        val next = !isPrivacyMasked(context)
        prefs(context).edit().putBoolean(KEY_PRIVACY_MASKED, next).commit()
        return next
    }

    @Synchronized
    fun selectedSkin(context: Context): WidgetSkin {
        val raw = prefs(context).getString(KEY_WIDGET_SKIN, null)
        WidgetSkin.selectedOrPackDefault(raw, net.ankio.ledger.ui.theme.AppAppearance.current(context).id)?.let { return it }
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-3") return WidgetSkin.NORDIC_TITANIUM
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-13") return WidgetSkin.POKEMON_CENTER
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-10") return WidgetSkin.MAHJONG
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-17") return WidgetSkin.BELLS_ISLAND
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-20") return WidgetSkin.WORLD_PROPERTY_BANK
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-18") return WidgetSkin.HYRULE_RUPEES
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-19") return WidgetSkin.EMERALD_EXCHANGE
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-14") return WidgetSkin.MARIGOLD_YARD
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-33") return WidgetSkin.VILLAGE_TILL
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-36") return WidgetSkin.STARRY_PAYDAY
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-48") return WidgetSkin.ARENDELLE_CRYSTAL
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-41") return WidgetSkin.TANGERINE_TREASURY
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-49") return WidgetSkin.CAMP_D20
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-52") return WidgetSkin.SHOHOKU_COURT
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-47") return WidgetSkin.CHUNTIAN_CAFE
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-44") return WidgetSkin.CARROT_DEFENSE
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-46") return WidgetSkin.ONSEN_PRESIDENT
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-45") return WidgetSkin.BRICK_STUD_VAULT
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-40") return WidgetSkin.MENDL_KEYS
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-43") return WidgetSkin.YOROZUYA_WAVE
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-57") return WidgetSkin.SEINE_MENU
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-58") return WidgetSkin.DUNHUANG_LOTUS
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-54") return WidgetSkin.BUTTERBEAR_BAKERY
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-50") return WidgetSkin.PIXIU_JADE
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-56") return WidgetSkin.WONKA_TICKET
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-53") return WidgetSkin.SUBWAY_BOARD
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-51") return WidgetSkin.UNCLE_ZODIAC
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-55") return WidgetSkin.YUZU_ONSEN
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-42") return WidgetSkin.NYANKO_BANK
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-37") return WidgetSkin.EGGY_RAINBOW_HOUSE
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-34") return WidgetSkin.JUXIALOU_CHEF
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-38") return WidgetSkin.GRASSLAND_PAN
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-32") return WidgetSkin.BANANA_MOON_LAB
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-39") return WidgetSkin.MOOMIN_HANDBAG
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-30") return WidgetSkin.KIRBY_MOCHI_HOUSE
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-31") return WidgetSkin.BANCHO_SUSHI
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-35") return WidgetSkin.ACE_COURT
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-29") return WidgetSkin.SAKURA_CLEAR_JOURNAL
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-25") return WidgetSkin.HAMM_CLOUD_BANK
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-24") return WidgetSkin.MOLE_BEAN_BANK
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-28") return WidgetSkin.PAWPSICLE_STAND
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-26") return WidgetSkin.JERRY_CHEESE_VAULT
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-27") return WidgetSkin.ANYA_PEANUT_VAULT
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-21") return WidgetSkin.TOPAZ_NUMBY
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-22") return WidgetSkin.MISAE_CHOCOBI
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-23") return WidgetSkin.B612_ROSE
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-16") return WidgetSkin.PALACE_ALLOWANCE
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-15") return WidgetSkin.TONGFU_INN
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-11") return WidgetSkin.WEEDING
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-12") return WidgetSkin.CLOUD_PATISSERIE
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-9") return WidgetSkin.BEIKA_OFFICE
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-7") return WidgetSkin.JOURNEY_WEST
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-8") return WidgetSkin.RIFT_SHOP
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-4") return WidgetSkin.MILKY_CAT
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-6") return WidgetSkin.QQ_FARM
        return if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-5")
            WidgetSkin.POCKET_FARM else WidgetSkin.fromId(raw)
    }

    @Synchronized
    fun setSelectedSkin(context: Context, skin: WidgetSkin) {
        prefs(context).edit().putString(KEY_WIDGET_SKIN, skin.id).commit()
    }

    fun resolveEffectiveSkin(selected: WidgetSkin, isVipActive: Boolean): WidgetSkin =
        if (selected.vipOnly && !isVipActive) WidgetSkin.CLASSIC_PEACH else selected

    fun effectiveSkin(context: Context, isVipActive: Boolean? = null): WidgetSkin {
        val vip = isVipActive ?: (((context.applicationContext ?: context) as? net.ankio.ledger.LedgerApp)?.cloud?.isVipActive() == true)
        val raw = prefs(context).getString(KEY_WIDGET_SKIN, null)
        WidgetSkin.selectedOrPackDefault(raw, net.ankio.ledger.ui.theme.AppAppearance.current(context).id)?.let { return resolveEffectiveSkin(it, vip) }
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-13") return resolveEffectiveSkin(WidgetSkin.POKEMON_CENTER, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-10") return resolveEffectiveSkin(WidgetSkin.MAHJONG, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-17") return resolveEffectiveSkin(WidgetSkin.BELLS_ISLAND, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-20") return resolveEffectiveSkin(WidgetSkin.WORLD_PROPERTY_BANK, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-18") return resolveEffectiveSkin(WidgetSkin.HYRULE_RUPEES, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-19") return resolveEffectiveSkin(WidgetSkin.EMERALD_EXCHANGE, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-14") return resolveEffectiveSkin(WidgetSkin.MARIGOLD_YARD, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-33") return resolveEffectiveSkin(WidgetSkin.VILLAGE_TILL, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-36") return resolveEffectiveSkin(WidgetSkin.STARRY_PAYDAY, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-48") return resolveEffectiveSkin(WidgetSkin.ARENDELLE_CRYSTAL, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-41") return resolveEffectiveSkin(WidgetSkin.TANGERINE_TREASURY, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-49") return resolveEffectiveSkin(WidgetSkin.CAMP_D20, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-52") return resolveEffectiveSkin(WidgetSkin.SHOHOKU_COURT, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-47") return resolveEffectiveSkin(WidgetSkin.CHUNTIAN_CAFE, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-44") return resolveEffectiveSkin(WidgetSkin.CARROT_DEFENSE, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-46") return resolveEffectiveSkin(WidgetSkin.ONSEN_PRESIDENT, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-45") return resolveEffectiveSkin(WidgetSkin.BRICK_STUD_VAULT, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-40") return resolveEffectiveSkin(WidgetSkin.MENDL_KEYS, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-43") return resolveEffectiveSkin(WidgetSkin.YOROZUYA_WAVE, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-57") return resolveEffectiveSkin(WidgetSkin.SEINE_MENU, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-58") return resolveEffectiveSkin(WidgetSkin.DUNHUANG_LOTUS, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-54") return resolveEffectiveSkin(WidgetSkin.BUTTERBEAR_BAKERY, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-50") return resolveEffectiveSkin(WidgetSkin.PIXIU_JADE, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-56") return resolveEffectiveSkin(WidgetSkin.WONKA_TICKET, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-53") return resolveEffectiveSkin(WidgetSkin.SUBWAY_BOARD, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-51") return resolveEffectiveSkin(WidgetSkin.UNCLE_ZODIAC, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-55") return resolveEffectiveSkin(WidgetSkin.YUZU_ONSEN, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-42") return resolveEffectiveSkin(WidgetSkin.NYANKO_BANK, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-37") return resolveEffectiveSkin(WidgetSkin.EGGY_RAINBOW_HOUSE, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-34") return resolveEffectiveSkin(WidgetSkin.JUXIALOU_CHEF, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-38") return resolveEffectiveSkin(WidgetSkin.GRASSLAND_PAN, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-32") return resolveEffectiveSkin(WidgetSkin.BANANA_MOON_LAB, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-39") return resolveEffectiveSkin(WidgetSkin.MOOMIN_HANDBAG, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-30") return resolveEffectiveSkin(WidgetSkin.KIRBY_MOCHI_HOUSE, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-31") return resolveEffectiveSkin(WidgetSkin.BANCHO_SUSHI, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-35") return resolveEffectiveSkin(WidgetSkin.ACE_COURT, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-29") return resolveEffectiveSkin(WidgetSkin.SAKURA_CLEAR_JOURNAL, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-25") return resolveEffectiveSkin(WidgetSkin.HAMM_CLOUD_BANK, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-24") return resolveEffectiveSkin(WidgetSkin.MOLE_BEAN_BANK, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-28") return resolveEffectiveSkin(WidgetSkin.PAWPSICLE_STAND, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-26") return resolveEffectiveSkin(WidgetSkin.JERRY_CHEESE_VAULT, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-27") return resolveEffectiveSkin(WidgetSkin.ANYA_PEANUT_VAULT, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-21") return resolveEffectiveSkin(WidgetSkin.TOPAZ_NUMBY, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-22") return resolveEffectiveSkin(WidgetSkin.MISAE_CHOCOBI, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-23") return resolveEffectiveSkin(WidgetSkin.B612_ROSE, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-16") return resolveEffectiveSkin(WidgetSkin.PALACE_ALLOWANCE, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-15") return resolveEffectiveSkin(WidgetSkin.TONGFU_INN, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-11") return resolveEffectiveSkin(WidgetSkin.WEEDING, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-12") return resolveEffectiveSkin(WidgetSkin.CLOUD_PATISSERIE, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-9") return resolveEffectiveSkin(WidgetSkin.BEIKA_OFFICE, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-7") return resolveEffectiveSkin(WidgetSkin.JOURNEY_WEST, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-8") return resolveEffectiveSkin(WidgetSkin.RIFT_SHOP, vip)
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-6") {
            return resolveEffectiveSkin(WidgetSkin.QQ_FARM, vip)
        }
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-5") {
            return resolveEffectiveSkin(WidgetSkin.POCKET_FARM, vip)
        }
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-4") {
            return resolveEffectiveSkin(WidgetSkin.MILKY_CAT, vip)
        }
        if (raw.isNullOrBlank() && net.ankio.ledger.ui.theme.AppAppearance.current(context).id == "theme-3") {
            return resolveEffectiveSkin(WidgetSkin.NORDIC_TITANIUM, vip)
        }
        return resolveEffectiveSkin(WidgetSkin.fromId(raw), vip)
    }

    @Synchronized
    fun ensureAuthToken(context: Context): String {
        val preferences = prefs(context)
        val existing = preferences.getString(KEY_AUTH_TOKEN, null)
        if (!existing.isNullOrBlank()) return existing
        val created = UUID.randomUUID().toString()
        preferences.edit().putString(KEY_AUTH_TOKEN, created).commit()
        return created
    }

    @Synchronized
    fun verifyAuthToken(context: Context, candidate: String?): Boolean {
        if (candidate.isNullOrBlank()) return false
        val expected = prefs(context).getString(KEY_AUTH_TOKEN, null) ?: return false
        return expected == candidate
    }

    fun splitYuanParts(cents: Long): YuanParts {
        val safeCents = abs(cents.coerceAtLeast(0L))
        val intVal = safeCents / 100L
        val decVal = (safeCents % 100L).toInt()
        val intFormatter = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US))
        val intText = intFormatter.format(intVal)
        val decText = ".${decVal.toString().padStart(2, '0')}"
        return YuanParts(symbol = "¥", integerPart = intText, decimalPart = decText)
    }

    fun formatCompactCapsulePrice(cents: Long): String {
        val safeCents = cents.coerceAtLeast(0L)
        val yuan = safeCents / 100L
        val rem = (safeCents % 100L).toInt()
        val intFormatter = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US))
        val intText = intFormatter.format(yuan)
        return when {
            rem == 0 -> "¥$intText"
            rem % 10 == 0 -> "¥$intText.${rem / 10}"
            else -> "¥$intText.${rem.toString().padStart(2, '0')}"
        }
    }

    fun shortenCapsuleTitle(title: String, merchant: String = ""): String {
        val cleanTitle = title.trim()
        val cleanMerchant = merchant.trim()
        val candidate = cleanTitle.ifEmpty { cleanMerchant.ifEmpty { "速记" } }
        return when {
            candidate == "地铁通勤" -> "地铁"
            candidate == "工作简餐" -> "简餐"
            candidate == "日常咖啡" -> if (cleanMerchant.contains("美式")) "美式" else "咖啡"
            candidate.length > 5 -> candidate.take(5)
            else -> candidate
        }
    }

    fun resolveStickerAssetId(
        category: String,
        direction: Direction = Direction.EXPENSE,
        title: String = "",
        merchant: String = "",
        subCategory: String = "",
        customIconId: String? = null,
    ): String {
        val cleanCustom = customIconId?.trim().orEmpty()
        if (cleanCustom.isNotEmpty() &&
            !cleanCustom.startsWith("photo:") &&
            cleanCustom != "default" &&
            ICON_ID_PATTERN.matches(cleanCustom)
        ) {
            return cleanCustom
        }

        val combined = "$title $merchant $subCategory $category".lowercase(Locale.ROOT)
        for ((keywords, iconId) in KEYWORD_ICON_RULES) {
            if (keywords.any { combined.contains(it) }) {
                return iconId
            }
        }

        val cleanCategory = category.trim()
        val fallbackMap = if (direction == Direction.INCOME) INCOME_CATEGORY_ICONS else EXPENSE_CATEGORY_ICONS
        return fallbackMap[cleanCategory]
            ?: EXPENSE_CATEGORY_ICONS[cleanCategory]
            ?: INCOME_CATEGORY_ICONS[cleanCategory]
            ?: "default"
    }
}
