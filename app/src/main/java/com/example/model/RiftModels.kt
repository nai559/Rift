package com.example.model

enum class Lane(val displayName: String, val shortName: String, val apiKey: String) {
    BARON("Baron", "TOP", "top"),
    JUNGLE("Jungle", "JGL", "jungle"),
    MID("Mid", "MID", "mid"),
    DRAGON("Dragon", "ADC", "adc"),
    SUPPORT("Support", "SUP", "support")
}

enum class DamageType(val label: String) {
    PHYSICAL("Physical AD"),
    MAGIC("Magic AP"),
    HYBRID("Hybrid"),
    TRUE("Mixed / True")
}

enum class ChampionTier(val label: String, val sortRank: Int) {
    S_PLUS("S+", 0),
    S("S", 1),
    A("A", 2),
    B("B", 3)
}

enum class ItemCategory(val label: String) {
    ALL("All"),
    PHYSICAL("Physical"),
    MAGIC("Magic"),
    DEFENSE("Defense"),
    BOOTS("Boots & Enchants")
}

data class ItemStats(
    val attackDamage: Int = 0,
    val abilityPower: Int = 0,
    val health: Int = 0,
    val armor: Int = 0,
    val magicResist: Int = 0,
    val attackSpeedPercent: Int = 0,
    val critRatePercent: Int = 0,
    val abilityHaste: Int = 0,
    val armorPenPercent: Int = 0,
    val flatArmorPen: Int = 0,
    val magicPenPercent: Int = 0,
    val vampPercent: Int = 0,
    val moveSpeed: Int = 0
) {
    operator fun plus(other: ItemStats): ItemStats = ItemStats(
        attackDamage = attackDamage + other.attackDamage,
        abilityPower = abilityPower + other.abilityPower,
        health = health + other.health,
        armor = armor + other.armor,
        magicResist = magicResist + other.magicResist,
        attackSpeedPercent = attackSpeedPercent + other.attackSpeedPercent,
        critRatePercent = critRatePercent + other.critRatePercent,
        abilityHaste = abilityHaste + other.abilityHaste,
        armorPenPercent = maxOf(armorPenPercent, other.armorPenPercent),
        flatArmorPen = flatArmorPen + other.flatArmorPen,
        magicPenPercent = maxOf(magicPenPercent, other.magicPenPercent),
        vampPercent = vampPercent + other.vampPercent,
        moveSpeed = moveSpeed + other.moveSpeed
    )
}

data class RiftItem(
    val id: String,
    val name: String,
    val shortCode: String,
    val category: ItemCategory,
    val goldCost: Int,
    val isBoot: Boolean = false,
    val stats: ItemStats,
    val passiveName: String,
    val passiveDescription: String,
    val tags: List<String> = emptyList()
)

data class ChampionAbility(
    val key: String, // P, Q, W, E, R
    val name: String,
    val cooldown: String,
    val cost: String,
    val tags: List<String>,
    val description: String
)

data class ChampionBaseStats(
    val healthBase: Int,
    val healthPerLevel: Int,
    val adBase: Int,
    val adPerLevel: Int,
    val armorBase: Int,
    val armorPerLevel: Int,
    val mrBase: Int,
    val mrPerLevel: Int,
    val baseAttackSpeed: Float,
    val attackSpeedPerLevelPercent: Float,
    val moveSpeed: Int
)

data class ChampionBuildVariant(
    val variantName: String,
    val contextTag: String,
    val bootItemId: String,
    val coreItemIds: List<String>,
    val keystone: String,
    val secondaryRunes: List<String>,
    val spells: List<String>
)

enum class ReleaseStatus(val badge: String) {
    LIVE("Live"),
    NEW_RELEASE("New 7.3"),
    UPCOMING_CONFIRMED("Patch 8.0"),
    UPCOMING_WATCH("Upcoming")
}

data class Champion(
    val id: String,
    val apiId: String,
    val name: String,
    val title: String,
    val primaryLane: Lane,
    val secondaryLanes: List<Lane> = emptyList(),
    val roleClass: String,
    val damageType: DamageType,
    val baseTier: ChampionTier,
    val difficulty: Int, // 1..3
    val isRanged: Boolean,
    val skillPriority: String,
    val abilities: List<ChampionAbility>,
    val combos: List<String>,
    val laneTips: List<String>,
    val strongAgainst: List<String>, // champion ids
    val weakAgainst: List<String>,   // champion ids
    val bestSynergies: List<String>, // champion ids
    val baseStats: ChampionBaseStats,
    val standardBuild: ChampionBuildVariant,
    val antiTankBuild: ChampionBuildVariant,
    val defensiveBuild: ChampionBuildVariant,
    // Draft composition ratings (1..10)
    val engageScore: Int,
    val frontlineScore: Int,
    val burstScore: Int,
    val scalingScore: Int,
    val objectiveScore: Int,
    val hasKnockUp: Boolean = false,
    val releaseStatus: ReleaseStatus = ReleaseStatus.LIVE,
    val releaseNote: String? = null
) {
    val isUpcoming: Boolean
        get() = releaseStatus == ReleaseStatus.UPCOMING_CONFIRMED ||
            releaseStatus == ReleaseStatus.UPCOMING_WATCH
}

data class LiveChampionMeta(
    val championId: String,
    val tier: ChampionTier,
    val winRate: Double,
    val pickRate: Double,
    val banRate: Double,
    val isFreeRotation: Boolean = false,
    val activeBuildVariant: ChampionBuildVariant,
    val metaShiftReason: String? = null
)

enum class SyncIntervalHours(val hours: Int, val label: String) {
    ON_LAUNCH(0, "Every Launch"),
    SIX_HOURS(6, "Every 6 Hours"),
    TWELVE_HOURS(12, "Every 12 Hours"),
    DAILY(24, "Daily")
}

data class MetaSyncState(
    val isSyncing: Boolean = false,
    val autoUpdateEnabled: Boolean = true,
    val syncInterval: SyncIntervalHours = SyncIntervalHours.SIX_HOURS,
    val customFeedUrl: String = "",
    val lastSyncedEpochMs: Long = 0L,
    val sourceLabel: String = "Bundled Meta Baseline",
    val patchLabel: String = "Wild Rift Live Meta",
    val liveChampionsUpdatedCount: Int = 0,
    val lastError: String? = null
)

data class SavedCustomBuild(
    val id: String,
    val name: String,
    val championId: String,
    val bootItemId: String?,
    val itemIds: List<String?>, // 5 core slots
    val createdAtMs: Long
)

enum class DraftSide(val label: String) {
    ALLY("Blue Side"),
    ENEMY("Red Side")
}

data class DraftState(
    val allyPicks: Map<Lane, String> = emptyMap(),
    val enemyPicks: Map<Lane, String> = emptyMap(),
    val allyBans: List<String> = emptyList(),
    val enemyBans: List<String> = emptyList()
)

enum class InsightSeverity {
    POSITIVE,
    WARNING,
    COUNTER
}

data class DraftInsight(
    val title: String,
    val detail: String,
    val severity: InsightSeverity
)

data class DraftPickSuggestion(
    val championId: String,
    val lane: Lane,
    val score: Int,
    val reason: String
)

data class DraftAnalysis(
    val physicalPercent: Int,
    val magicPercent: Int,
    val mixedPercent: Int,
    val engageRating: Int,    // 0..100
    val frontlineRating: Int, // 0..100
    val burstRating: Int,     // 0..100
    val scalingRating: Int,   // 0..100
    val objectiveRating: Int, // 0..100
    val insights: List<DraftInsight>,
    val suggestions: List<DraftPickSuggestion>
)
