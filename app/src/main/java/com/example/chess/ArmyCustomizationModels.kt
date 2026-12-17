package com.example.chess

import androidx.compose.ui.graphics.Color

enum class UnitCategory(val persianLabel: String, val shortSubtitle: String) {
    INFANTRY("پیاده", "پیاده‌نظام مسلح"),
    ARMORED("خودرو زرهی", "تانک و نفربر"),
    HELICOPTER("هلیکوپتر", "بالگرد تهاجمی"),
    AIRCRAFT("هواپیما", "جنگنده و بمب‌افکن"),
    SHIP("کشتی", "ناوگان دریایی");

    companion object {
        fun fromStorage(raw: String?): UnitCategory =
            entries.firstOrNull { it.name == raw } ?: INFANTRY
    }
}

enum class ArmyMode(val persianLabel: String, val description: String) {
    DEFAULT("پیش‌فرض", "ترکیب استاندارد شطرنج جنگی"),
    BY_COUNTRY("بر اساس کشور", "ادوات نظامی کشورهای منتخب"),
    BY_WAR("بر اساس جنگ", "یگان‌های تاریخی نبردها و کشورها"),
    BY_GAME("بر اساس بازی", "تجهیزات سری Call of Duty و Battlefield");

    companion object {
        fun fromStorage(raw: String?): ArmyMode =
            entries.firstOrNull { it.name == raw } ?: DEFAULT
    }
}

enum class ArmyCountry(val persianLabel: String) {
    IRAN("ایران"),
    RUSSIA("روسیه"),
    USA("آمریکا"),
    CHINA("چین");

    companion object {
        fun fromStorage(raw: String?): ArmyCountry =
            entries.firstOrNull { it.name == raw } ?: IRAN
    }
}

enum class WarFaction(val persianLabel: String) {
    GERMANY("آلمان"),
    SOVIET_UNION("شوروی"),
    USA_WAR("آمریکا"),
    BRITAIN("بریتانیا"),
    FRANCE("فرانسه"),
    RUSSIA_EMPIRE("روسیه تزاری"),
    IRAN_WAR("ایران"),
    IRAQ_WAR("عراق");

    companion object {
        fun fromStorage(raw: String?): WarFaction? =
            entries.firstOrNull { it.name == raw }
    }
}

enum class HistoricalWar(val persianLabel: String, val factions: List<WarFaction>) {
    WWI("جنگ جهانی اول", listOf(WarFaction.GERMANY, WarFaction.BRITAIN, WarFaction.FRANCE, WarFaction.RUSSIA_EMPIRE)),
    WWII("جنگ جهانی دوم", listOf(WarFaction.GERMANY, WarFaction.SOVIET_UNION, WarFaction.USA_WAR, WarFaction.BRITAIN)),
    IRAN_IRAQ("جنگ ایران و عراق", listOf(WarFaction.IRAN_WAR, WarFaction.IRAQ_WAR));

    companion object {
        fun fromStorage(raw: String?): HistoricalWar =
            entries.firstOrNull { it.name == raw } ?: WWII
    }
}

enum class GameFranchise(val persianLabel: String) {
    CALL_OF_DUTY("کال اف دیوتی"),
    BATTLEFIELD("بتلفیلد");

    companion object {
        fun fromStorage(raw: String?): GameFranchise =
            entries.firstOrNull { it.name == raw } ?: CALL_OF_DUTY
    }
}

enum class FactionColorPreset(
    val persianLabel: String,
    val primaryHex: Long,
    val accentHex: Long
) {
    BLUE("آبی", 0xFF1E88E5L, 0xFF00E5FFL),
    RED("قرمز", 0xFFE53935L, 0xFFFF5252L),
    WHITE("سفید", 0xFFF1F5F9L, 0xFFFFFFFFL),
    BLACK("مشکی", 0xFF262B33L, 0xFF94A3B8L),
    GREEN("سبز", 0xFF43A047L, 0xFF81B64CL),
    GOLD("طلایی", 0xFFF9A825L, 0xFFFFD54FL),
    PURPLE("بنفش", 0xFF8E24AAL, 0xFFCE93D8L),
    ORANGE("نارنجی", 0xFFFB8C00L, 0xFFFFB74DL);

    fun primaryColor(): Color = Color(primaryHex)
    fun accentColor(): Color = Color(accentHex)

    companion object {
        fun fromStorage(raw: String?, fallback: FactionColorPreset): FactionColorPreset =
            entries.firstOrNull { it.name == raw } ?: fallback
    }
}

enum class BattleEnvironment(
    val persianLabel: String,
    val subtitle: String,
    val isSeaOnly: Boolean = false
) {
    DESERT("صحرا", "بیابان و دره صخره‌ای"),
    FOREST("جنگل", "جنگل انبوه و درختان بلند"),
    BEACH("ساحل", "خط ساحلی و امواج اقیانوس"),
    SEA("دریا", "آب‌های آزاد و اقیانوس", isSeaOnly = true);

    companion object {
        fun fromStorage(raw: String?): BattleEnvironment =
            entries.firstOrNull { it.name == raw } ?: DESERT
    }
}

enum class DomainLockState {
    GROUND,
    HIGH_ALTITUDE_AIR,
    SEA_LOCKED
}

data class ResolvedBattleEnvironment(
    val environment: BattleEnvironment,
    val domainLock: DomainLockState,
    val lockReason: String?
)

data class MilitaryUnitSpec(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: UnitCategory,
    val mode: ArmyMode,
    val country: ArmyCountry? = null,
    val war: HistoricalWar? = null,
    val warFaction: WarFaction? = null,
    val game: GameFranchise? = null,
    val suggestedRole: PieceType? = null
)

data class FactionCustomization(
    val colorPreset: FactionColorPreset,
    val mode: ArmyMode = ArmyMode.DEFAULT,
    val country: ArmyCountry = ArmyCountry.IRAN,
    val war: HistoricalWar = HistoricalWar.WWII,
    val warFaction: WarFaction = WarFaction.GERMANY,
    val game: GameFranchise = GameFranchise.CALL_OF_DUTY,
    val activeCategory: UnitCategory = UnitCategory.INFANTRY,
    val unitIdsByPiece: Map<PieceType, String> = emptyMap()
) {
    fun effectiveCategoryFor(pieceType: PieceType, catalog: List<MilitaryUnitSpec>): UnitCategory {
        val unitId = unitIdsByPiece[pieceType]
        if (unitId != null) {
            val found = catalog.firstOrNull { it.id == unitId }
            if (found != null) return found.category
        }
        return activeCategory
    }

    fun unitSpecFor(pieceType: PieceType, catalog: List<MilitaryUnitSpec>): MilitaryUnitSpec? {
        val unitId = unitIdsByPiece[pieceType]
        if (unitId != null) {
            catalog.firstOrNull { it.id == unitId }?.let { return it }
        }
        val scoped = MilitaryArsenalCatalog.filterUnits(this, activeCategory)
        return scoped.firstOrNull { it.suggestedRole == pieceType }
            ?: scoped.firstOrNull()
            ?: catalog.firstOrNull { it.category == activeCategory && it.suggestedRole == pieceType }
            ?: catalog.firstOrNull { it.category == activeCategory }
    }
}
