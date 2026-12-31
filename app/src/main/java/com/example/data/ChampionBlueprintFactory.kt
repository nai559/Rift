package com.example.data

import com.example.model.Champion
import com.example.model.ChampionAbility
import com.example.model.ChampionBaseStats
import com.example.model.ChampionBuildVariant
import com.example.model.ChampionTier
import com.example.model.DamageType
import com.example.model.Lane
import com.example.model.ReleaseStatus

enum class ArchetypeTemplate {
    BRUISER_AD,
    SKIRMISHER_CRIT,
    TANK_VANGUARD,
    ASSASSIN_AD,
    ASSASSIN_AP,
    BURST_MAGE,
    CONTROL_MAGE,
    BATTLE_MAGE,
    CRIT_MARKSMAN,
    ONHIT_MARKSMAN,
    POKE_MARKSMAN,
    ENCHANTER_SUPPORT,
    TANK_SUPPORT,
    MAGE_SUPPORT
}

data class ChampionRosterSeed(
    val id: String,
    val apiId: String,
    val name: String,
    val title: String,
    val primaryLane: Lane,
    val secondaryLanes: List<Lane> = emptyList(),
    val archetype: ArchetypeTemplate,
    val roleClass: String,
    val tier: ChampionTier,
    val difficulty: Int = 2,
    val isRanged: Boolean = false,
    val hasKnockUp: Boolean = false,
    val releaseStatus: ReleaseStatus = ReleaseStatus.LIVE,
    val releaseNote: String? = null,
    val signatureKitHint: String = ""
) {
    val isUpcoming: Boolean
        get() = releaseStatus == ReleaseStatus.UPCOMING_CONFIRMED ||
            releaseStatus == ReleaseStatus.UPCOMING_WATCH
}

object ChampionBlueprintFactory {

    fun buildChampion(seed: ChampionRosterSeed): Champion {
        val damageType = damageTypeFor(seed.archetype)
        val (standard, antiTank, defensive) = buildsFor(seed.archetype, seed.primaryLane)
        val baseStats = statsFor(seed.archetype, seed.isRanged)
        val (engage, frontline, burst, scaling, objective) = draftScoresFor(seed.archetype)
        val (strong, weak, synergies) = matchupsFor(seed.primaryLane, seed.archetype, seed.id)
        val skillOrder = skillOrderFor(seed.archetype)
        val abilities = abilitiesFor(seed)
        val combos = combosFor(seed)
        val tips = tipsFor(seed)

        return Champion(
            id = seed.id,
            apiId = seed.apiId,
            name = seed.name,
            title = seed.title,
            primaryLane = seed.primaryLane,
            secondaryLanes = seed.secondaryLanes,
            roleClass = seed.roleClass,
            damageType = damageType,
            baseTier = seed.tier,
            difficulty = seed.difficulty.coerceIn(1, 3),
            isRanged = seed.isRanged,
            skillPriority = skillOrder,
            abilities = abilities,
            combos = combos,
            laneTips = tips,
            strongAgainst = strong,
            weakAgainst = weak,
            bestSynergies = synergies,
            baseStats = baseStats,
            standardBuild = standard,
            antiTankBuild = antiTank,
            defensiveBuild = defensive,
            engageScore = engage,
            frontlineScore = frontline,
            burstScore = burst,
            scalingScore = scaling,
            objectiveScore = objective,
            hasKnockUp = seed.hasKnockUp,
            releaseStatus = seed.releaseStatus,
            releaseNote = seed.releaseNote
        )
    }

    /**
     * Dynamically constructs a complete Champion entry when the live Wild Rift feed
     * publishes a brand-new champion not yet in the bundled catalog.
     */
    fun fromLiveFeed(
        apiId: String,
        name: String,
        title: String,
        primaryLane: Lane,
        secondaryLanes: List<Lane>,
        isMage: Boolean,
        isAssassin: Boolean,
        isMarksman: Boolean,
        isSupport: Boolean,
        isTank: Boolean,
        difficulty: Int,
        isReleasedInWr: Boolean
    ): Champion {
        val archetype = when {
            isMarksman -> ArchetypeTemplate.CRIT_MARKSMAN
            isSupport && isTank -> ArchetypeTemplate.TANK_SUPPORT
            isSupport && isMage -> ArchetypeTemplate.MAGE_SUPPORT
            isSupport -> ArchetypeTemplate.ENCHANTER_SUPPORT
            isAssassin && isMage -> ArchetypeTemplate.ASSASSIN_AP
            isAssassin -> ArchetypeTemplate.ASSASSIN_AD
            isMage -> ArchetypeTemplate.CONTROL_MAGE
            isTank -> ArchetypeTemplate.TANK_VANGUARD
            else -> ArchetypeTemplate.BRUISER_AD
        }
        val roleClass = when (archetype) {
            ArchetypeTemplate.CRIT_MARKSMAN -> "Marksman"
            ArchetypeTemplate.TANK_SUPPORT -> "Warden / Engage"
            ArchetypeTemplate.MAGE_SUPPORT -> "Mage Support"
            ArchetypeTemplate.ENCHANTER_SUPPORT -> "Enchanter"
            ArchetypeTemplate.ASSASSIN_AP -> "AP Assassin"
            ArchetypeTemplate.ASSASSIN_AD -> "AD Assassin"
            ArchetypeTemplate.CONTROL_MAGE -> "Control Mage"
            ArchetypeTemplate.TANK_VANGUARD -> "Vanguard Tank"
            else -> "Fighter"
        }
        val cleanId = apiId.lowercase().replace(Regex("[^a-z0-9]"), "")
        val seed = ChampionRosterSeed(
            id = cleanId.ifBlank { name.lowercase().replace(Regex("[^a-z0-9]"), "") },
            apiId = apiId,
            name = name,
            title = title.ifBlank { "Wild Rift Champion" },
            primaryLane = primaryLane,
            secondaryLanes = secondaryLanes,
            archetype = archetype,
            roleClass = roleClass,
            tier = ChampionTier.S,
            difficulty = difficulty.coerceIn(1, 3),
            isRanged = isMarksman || isMage || archetype == ArchetypeTemplate.ENCHANTER_SUPPORT,
            releaseStatus = if (isReleasedInWr) ReleaseStatus.NEW_RELEASE else ReleaseStatus.UPCOMING_WATCH,
            releaseNote = if (isReleasedInWr) "Auto-discovered from Live Wild Rift Feed"
            else "Tracked from Live Upcoming Feed"
        )
        return buildChampion(seed)
    }

    private fun damageTypeFor(archetype: ArchetypeTemplate): DamageType = when (archetype) {
        ArchetypeTemplate.BRUISER_AD,
        ArchetypeTemplate.SKIRMISHER_CRIT,
        ArchetypeTemplate.ASSASSIN_AD,
        ArchetypeTemplate.CRIT_MARKSMAN,
        ArchetypeTemplate.POKE_MARKSMAN -> DamageType.PHYSICAL

        ArchetypeTemplate.ASSASSIN_AP,
        ArchetypeTemplate.BURST_MAGE,
        ArchetypeTemplate.CONTROL_MAGE,
        ArchetypeTemplate.BATTLE_MAGE,
        ArchetypeTemplate.ENCHANTER_SUPPORT,
        ArchetypeTemplate.MAGE_SUPPORT -> DamageType.MAGIC

        ArchetypeTemplate.ONHIT_MARKSMAN -> DamageType.HYBRID
        ArchetypeTemplate.TANK_VANGUARD,
        ArchetypeTemplate.TANK_SUPPORT -> DamageType.MAGIC
    }

    private fun buildsFor(
        archetype: ArchetypeTemplate,
        lane: Lane
    ): Triple<ChampionBuildVariant, ChampionBuildVariant, ChampionBuildVariant> {
        val spells = when (lane) {
            Lane.JUNGLE -> listOf("Flash", "Smite")
            Lane.DRAGON -> listOf("Flash", "Exhaust")
            Lane.SUPPORT -> listOf("Flash", "Exhaust")
            Lane.BARON -> listOf("Flash", "Ignite")
            Lane.MID -> listOf("Flash", "Ignite")
        }

        return when (archetype) {
            ArchetypeTemplate.BRUISER_AD -> Triple(
                ChampionBuildVariant(
                    "Meta Fighter Core", "Standard Meta", "boots_steelcaps_stasis",
                    listOf("trinity_force", "black_cleaver", "steraks_gage", "eclipse", "guardian_angel"),
                    "Conqueror", listOf("Triumph", "Last Stand", "Bone Plating"), spells
                ),
                ChampionBuildVariant(
                    "Sunderer Tank Shred", "Anti-Tank Meta", "boots_gluttonous_gargoyle",
                    listOf("divine_sunderer", "black_cleaver", "blade_of_ruined_king", "steraks_gage", "mortal_reminder"),
                    "Conqueror", listOf("Giant Slayer", "Last Stand", "Perseverance"), spells
                ),
                ChampionBuildVariant(
                    "Frontline Bruiser", "Anti-Burst Meta", "boots_mercs_quicksilver",
                    listOf("divine_sunderer", "steraks_gage", "dead_mans_plate", "spirit_visage", "guardian_angel"),
                    "Grasp of the Undying", listOf("Bone Plating", "Second Wind", "Overgrowth"), spells
                )
            )
            ArchetypeTemplate.SKIRMISHER_CRIT -> Triple(
                ChampionBuildVariant(
                    "Lethal Crit Skirmisher", "Standard Meta", "boots_berserker_qss",
                    listOf("blade_of_ruined_king", "infinity_edge", "bloodthirster", "mortal_reminder", "guardian_angel"),
                    "Lethal Tempo", listOf("Brutal", "Last Stand", "Legend: Alacrity"), spells
                ),
                ChampionBuildVariant(
                    "On-Hit Armor Breaker", "Anti-Tank Meta", "boots_gluttonous_gargoyle",
                    listOf("blade_of_ruined_king", "mortal_reminder", "black_cleaver", "infinity_edge", "steraks_gage"),
                    "Conqueror", listOf("Giant Slayer", "Legend: Alacrity", "Perseverance"), spells
                ),
                ChampionBuildVariant(
                    "Bruiser Duelist", "Anti-Burst Meta", "boots_steelcaps_stasis",
                    listOf("blade_of_ruined_king", "bloodthirster", "steraks_gage", "infinity_edge", "guardian_angel"),
                    "Conqueror", listOf("Bone Plating", "Legend: Bloodline", "Overgrowth"), spells
                )
            )
            ArchetypeTemplate.TANK_VANGUARD -> Triple(
                ChampionBuildVariant(
                    "Colossal Vanguard", "Standard Meta", "boots_steelcaps_stasis",
                    listOf("heartsteel", "dead_mans_plate", "thornmail", "spirit_visage", "steraks_gage"),
                    "Grasp of the Undying", listOf("Courage of the Colossus", "Bone Plating", "Overgrowth"), spells
                ),
                ChampionBuildVariant(
                    "Anti-Heal Juggernaut", "Anti-Tank Meta", "boots_mercs_quicksilver",
                    listOf("heartsteel", "thornmail", "black_cleaver", "spirit_visage", "dead_mans_plate"),
                    "Aftershock", listOf("Demolish", "Second Wind", "Overgrowth"), spells
                ),
                ChampionBuildVariant(
                    "Unbreakable Frontline", "Anti-Burst Meta", "boots_mercs_quicksilver",
                    listOf("heartsteel", "thornmail", "spirit_visage", "protector_vow", "dead_mans_plate"),
                    "Aftershock", listOf("Font of Life", "Bone Plating", "Perseverance"), spells
                )
            )
            ArchetypeTemplate.ASSASSIN_AD -> Triple(
                ChampionBuildVariant(
                    "Lethality Tempo Burst", "Standard Meta", "boots_ionian_protobelt",
                    listOf("youmuus_ghostblade", "duskblade", "eclipse", "seryldas_grudge", "guardian_angel"),
                    "Electrocute", listOf("Sudden Impact", "Mark of the Weak", "Eyeball Collector"), spells
                ),
                ChampionBuildVariant(
                    "Armor-Piercing Hunter", "Anti-Tank Meta", "boots_gluttonous_gargoyle",
                    listOf("eclipse", "black_cleaver", "seryldas_grudge", "mortal_reminder", "guardian_angel"),
                    "First Strike", listOf("Giant Slayer", "Sudden Impact", "Transcendence"), spells
                ),
                ChampionBuildVariant(
                    "Skirmish Assassin", "Anti-Burst Meta", "boots_steelcaps_stasis",
                    listOf("eclipse", "youmuus_ghostblade", "steraks_gage", "seryldas_grudge", "guardian_angel"),
                    "Conqueror", listOf("Sudden Impact", "Bone Plating", "Overgrowth"), spells
                )
            )
            ArchetypeTemplate.ASSASSIN_AP -> Triple(
                ChampionBuildVariant(
                    "Arcane One-Shot", "Standard Meta", "boots_mana_stasis",
                    listOf("lich_bane", "infinity_orb", "rabadons_deathcap", "crown_shattered_queen", "horizon_focus"),
                    "Electrocute", listOf("Sudden Impact", "Mark of the Weak", "Eyeball Collector"), spells
                ),
                ChampionBuildVariant(
                    "Sustained Burn Diver", "Anti-Tank Meta", "boots_mana_stasis",
                    listOf("lich_bane", "liandrys_torment", "rabadons_deathcap", "infinity_orb", "crown_shattered_queen"),
                    "Conqueror", listOf("Giant Slayer", "Sudden Impact", "Transcendence"), spells
                ),
                ChampionBuildVariant(
                    "Safeguard Flanker", "Anti-Burst Meta", "boots_mana_stasis",
                    listOf("crown_shattered_queen", "lich_bane", "rabadons_deathcap", "infinity_orb", "liandrys_torment"),
                    "Electrocute", listOf("Bone Plating", "Sudden Impact", "Overgrowth"), spells
                )
            )
            ArchetypeTemplate.BURST_MAGE -> Triple(
                ChampionBuildVariant(
                    "High-AP Burst Core", "Standard Meta", "boots_mana_stasis",
                    listOf("ludens_echo", "infinity_orb", "rabadons_deathcap", "horizon_focus", "crown_shattered_queen"),
                    "Electrocute", listOf("Scorch", "Mark of the Weak", "Transcendence"), spells
                ),
                ChampionBuildVariant(
                    "Tank-Melt Artillery", "Anti-Tank Meta", "boots_mana_stasis",
                    listOf("ludens_echo", "liandrys_torment", "rabadons_deathcap", "horizon_focus", "infinity_orb"),
                    "First Strike", listOf("Giant Slayer", "Transcendence", "Gathering Storm"), spells
                ),
                ChampionBuildVariant(
                    "Crown Safe Caster", "Anti-Burst Meta", "boots_mana_stasis",
                    listOf("ludens_echo", "crown_shattered_queen", "rabadons_deathcap", "horizon_focus", "liandrys_torment"),
                    "Phase Rush", listOf("Bone Plating", "Transcendence", "Overgrowth"), spells
                )
            )
            ArchetypeTemplate.CONTROL_MAGE -> Triple(
                ChampionBuildVariant(
                    "Zone Control Mage", "Standard Meta", "boots_mana_stasis",
                    listOf("ludens_echo", "horizon_focus", "rabadons_deathcap", "liandrys_torment", "crown_shattered_queen"),
                    "Arcane Comet", listOf("Gathering Storm", "Transcendence", "Scorch"), spells
                ),
                ChampionBuildVariant(
                    "Liandry's Burn Control", "Anti-Tank Meta", "boots_mana_stasis",
                    listOf("liandrys_torment", "ludens_echo", "rabadons_deathcap", "horizon_focus", "infinity_orb"),
                    "First Strike", listOf("Giant Slayer", "Gathering Storm", "Transcendence"), spells
                ),
                ChampionBuildVariant(
                    "Anti-Dive Control", "Anti-Burst Meta", "boots_mana_stasis",
                    listOf("crown_shattered_queen", "ludens_echo", "horizon_focus", "rabadons_deathcap", "liandrys_torment"),
                    "Phase Rush", listOf("Bone Plating", "Transcendence", "Overgrowth"), spells
                )
            )
            ArchetypeTemplate.BATTLE_MAGE -> Triple(
                ChampionBuildVariant(
                    "Arcane Battlemage", "Standard Meta", "boots_mana_stasis",
                    listOf("liandrys_torment", "rabadons_deathcap", "crown_shattered_queen", "horizon_focus", "spirit_visage"),
                    "Conqueror", listOf("Gathering Storm", "Transcendence", "Overgrowth"), spells
                ),
                ChampionBuildVariant(
                    "Frontline Shredder AP", "Anti-Tank Meta", "boots_mana_stasis",
                    listOf("liandrys_torment", "horizon_focus", "rabadons_deathcap", "infinity_orb", "crown_shattered_queen"),
                    "Conqueror", listOf("Giant Slayer", "Last Stand", "Transcendence"), spells
                ),
                ChampionBuildVariant(
                    "Drain-Tank Battlemage", "Anti-Burst Meta", "boots_mercs_quicksilver",
                    listOf("liandrys_torment", "crown_shattered_queen", "spirit_visage", "rabadons_deathcap", "thornmail"),
                    "Phase Rush", listOf("Bone Plating", "Second Wind", "Overgrowth"), spells
                )
            )
            ArchetypeTemplate.CRIT_MARKSMAN -> Triple(
                ChampionBuildVariant(
                    "Meta Crit Carry", "Standard Meta", "boots_berserker_qss",
                    listOf("bloodthirster", "magnetic_blaster", "infinity_edge", "mortal_reminder", "guardian_angel"),
                    "Lethal Tempo", listOf("Brutal", "Coup de Grace", "Legend: Bloodline"), spells
                ),
                ChampionBuildVariant(
                    "Tank-Buster Crit", "Anti-Tank Meta", "boots_berserker_qss",
                    listOf("blade_of_ruined_king", "mortal_reminder", "infinity_edge", "magnetic_blaster", "bloodthirster"),
                    "Lethal Tempo", listOf("Giant Slayer", "Legend: Alacrity", "Coup de Grace"), spells
                ),
                ChampionBuildVariant(
                    "Anti-Dive Carry", "Anti-Burst Meta", "boots_steelcaps_stasis",
                    listOf("bloodthirster", "infinity_edge", "magnetic_blaster", "guardian_angel", "mortal_reminder"),
                    "Fleet Footwork", listOf("Bone Plating", "Legend: Bloodline", "Overgrowth"), spells
                )
            )
            ArchetypeTemplate.ONHIT_MARKSMAN -> Triple(
                ChampionBuildVariant(
                    "On-Hit Hypercarry", "Standard Meta", "boots_berserker_qss",
                    listOf("blade_of_ruined_king", "magnetic_blaster", "mortal_reminder", "bloodthirster", "guardian_angel"),
                    "Lethal Tempo", listOf("Brutal", "Giant Slayer", "Legend: Alacrity"), spells
                ),
                ChampionBuildVariant(
                    "Max-HP Tank Shred", "Anti-Tank Meta", "boots_berserker_qss",
                    listOf("blade_of_ruined_king", "mortal_reminder", "infinity_edge", "bloodthirster", "guardian_angel"),
                    "Lethal Tempo", listOf("Giant Slayer", "Last Stand", "Legend: Alacrity"), spells
                ),
                ChampionBuildVariant(
                    "Kite & Survive On-Hit", "Anti-Burst Meta", "boots_steelcaps_stasis",
                    listOf("blade_of_ruined_king", "bloodthirster", "guardian_angel", "mortal_reminder", "spirit_visage"),
                    "Fleet Footwork", listOf("Bone Plating", "Legend: Bloodline", "Overgrowth"), spells
                )
            )
            ArchetypeTemplate.POKE_MARKSMAN -> Triple(
                ChampionBuildVariant(
                    "Lethality & Crit Siege", "Standard Meta", "boots_ionian_protobelt",
                    listOf("manamune", "collector", "seryldas_grudge", "infinity_edge", "guardian_angel"),
                    "First Strike", listOf("Brutal", "Gathering Storm", "Transcendence"), spells
                ),
                ChampionBuildVariant(
                    "Armor-Shred Caster", "Anti-Tank Meta", "boots_berserker_qss",
                    listOf("manamune", "blade_of_ruined_king", "seryldas_grudge", "mortal_reminder", "bloodthirster"),
                    "Conqueror", listOf("Giant Slayer", "Transcendence", "Legend: Alacrity"), spells
                ),
                ChampionBuildVariant(
                    "Safe Poke Carry", "Anti-Burst Meta", "boots_steelcaps_stasis",
                    listOf("manamune", "bloodthirster", "seryldas_grudge", "guardian_angel", "collector"),
                    "Fleet Footwork", listOf("Bone Plating", "Transcendence", "Overgrowth"), spells
                )
            )
            ArchetypeTemplate.ENCHANTER_SUPPORT -> Triple(
                ChampionBuildVariant(
                    "Harmony Enchanter", "Standard Meta", "boots_ionian_locket",
                    listOf("harmonic_echo", "ardent_censer", "protector_vow", "crown_shattered_queen", "rabadons_deathcap"),
                    "Summon Aery", listOf("Font of Life", "Loyalty", "Transcendence"), spells
                ),
                ChampionBuildVariant(
                    "Carry-Buff Utility", "Anti-Tank Meta", "boots_ionian_locket",
                    listOf("ardent_censer", "harmonic_echo", "liandrys_torment", "horizon_focus", "rabadons_deathcap"),
                    "Summon Aery", listOf("Font of Life", "Transcendence", "Gathering Storm"), spells
                ),
                ChampionBuildVariant(
                    "Anti-Dive Peel", "Anti-Burst Meta", "boots_mercs_quicksilver",
                    listOf("harmonic_echo", "protector_vow", "crown_shattered_queen", "zekes_convergence", "ardent_censer"),
                    "Glacial Augment", listOf("Bone Plating", "Loyalty", "Perseverance"), spells
                )
            )
            ArchetypeTemplate.TANK_SUPPORT -> Triple(
                ChampionBuildVariant(
                    "Engage Warden Core", "Standard Meta", "boots_steelcaps_stasis",
                    listOf("zekes_convergence", "protector_vow", "dead_mans_plate", "thornmail", "spirit_visage"),
                    "Glacial Augment", listOf("Courage of the Colossus", "Bone Plating", "Overgrowth"), spells
                ),
                ChampionBuildVariant(
                    "Colossal Tank Support", "Anti-Tank Meta", "boots_mercs_quicksilver",
                    listOf("heartsteel", "thornmail", "zekes_convergence", "protector_vow", "spirit_visage"),
                    "Aftershock", listOf("Font of Life", "Bone Plating", "Overgrowth"), spells
                ),
                ChampionBuildVariant(
                    "Bodyguard Peel Tank", "Anti-Burst Meta", "boots_ionian_locket",
                    listOf("protector_vow", "zekes_convergence", "thornmail", "spirit_visage", "dead_mans_plate"),
                    "Aftershock", listOf("Font of Life", "Loyalty", "Perseverance"), spells
                )
            )
            ArchetypeTemplate.MAGE_SUPPORT -> Triple(
                ChampionBuildVariant(
                    "Lane Dominance AP", "Standard Meta", "boots_mana_stasis",
                    listOf("ludens_echo", "liandrys_torment", "horizon_focus", "rabadons_deathcap", "infinity_orb"),
                    "Arcane Comet", listOf("Scorch", "Mark of the Weak", "Transcendence"), spells
                ),
                ChampionBuildVariant(
                    "Max-HP Burn Support", "Anti-Tank Meta", "boots_mana_stasis",
                    listOf("liandrys_torment", "horizon_focus", "rabadons_deathcap", "infinity_orb", "ludens_echo"),
                    "First Strike", listOf("Giant Slayer", "Scorch", "Transcendence"), spells
                ),
                ChampionBuildVariant(
                    "Utility Control Support", "Anti-Burst Meta", "boots_ionian_locket",
                    listOf("crown_shattered_queen", "liandrys_torment", "harmonic_echo", "horizon_focus", "rabadons_deathcap"),
                    "Summon Aery", listOf("Bone Plating", "Transcendence", "Overgrowth"), spells
                )
            )
        }
    }

    private fun statsFor(archetype: ArchetypeTemplate, isRanged: Boolean): ChampionBaseStats = when (archetype) {
        ArchetypeTemplate.TANK_VANGUARD, ArchetypeTemplate.TANK_SUPPORT ->
            ChampionBaseStats(650, 126, 60, 4, 45, 5, 38, 2, 0.66f, 2.0f, 345)
        ArchetypeTemplate.BRUISER_AD ->
            ChampionBaseStats(630, 118, 64, 4, 40, 4, 38, 2, 0.70f, 2.4f, 350)
        ArchetypeTemplate.SKIRMISHER_CRIT ->
            ChampionBaseStats(600, 108, 63, 4, 37, 4, 38, 2, 0.72f, 2.8f, 350)
        ArchetypeTemplate.ASSASSIN_AD ->
            ChampionBaseStats(600, 104, 64, 4, 37, 4, 38, 2, 0.70f, 2.3f, 355)
        ArchetypeTemplate.ASSASSIN_AP ->
            ChampionBaseStats(590, 100, 58, 3, 35, 4, 36, 2, 0.68f, 2.1f, 350)
        ArchetypeTemplate.CRIT_MARKSMAN, ArchetypeTemplate.ONHIT_MARKSMAN, ArchetypeTemplate.POKE_MARKSMAN ->
            ChampionBaseStats(565, 94, 58, 4, 33, 4, 32, 1, 0.71f, 2.5f, 335)
        ArchetypeTemplate.BATTLE_MAGE ->
            ChampionBaseStats(590, 104, 54, 3, 33, 4, 34, 1, 0.67f, 1.9f, 340)
        ArchetypeTemplate.BURST_MAGE, ArchetypeTemplate.CONTROL_MAGE,
        ArchetypeTemplate.ENCHANTER_SUPPORT, ArchetypeTemplate.MAGE_SUPPORT ->
            ChampionBaseStats(if (isRanged) 555 else 590, 92, 53, 3, 30, 4, 34, 1, 0.66f, 1.8f, 335)
    }

    private fun draftScoresFor(archetype: ArchetypeTemplate): IntArray = when (archetype) {
        ArchetypeTemplate.BRUISER_AD -> intArrayOf(7, 8, 7, 7, 8)
        ArchetypeTemplate.SKIRMISHER_CRIT -> intArrayOf(6, 5, 8, 9, 8)
        ArchetypeTemplate.TANK_VANGUARD -> intArrayOf(9, 10, 4, 7, 7)
        ArchetypeTemplate.ASSASSIN_AD -> intArrayOf(5, 3, 10, 7, 7)
        ArchetypeTemplate.ASSASSIN_AP -> intArrayOf(6, 3, 10, 8, 7)
        ArchetypeTemplate.BURST_MAGE -> intArrayOf(6, 2, 9, 8, 7)
        ArchetypeTemplate.CONTROL_MAGE -> intArrayOf(7, 3, 8, 9, 8)
        ArchetypeTemplate.BATTLE_MAGE -> intArrayOf(7, 6, 8, 9, 8)
        ArchetypeTemplate.CRIT_MARKSMAN -> intArrayOf(2, 1, 8, 10, 9)
        ArchetypeTemplate.ONHIT_MARKSMAN -> intArrayOf(3, 2, 8, 10, 10)
        ArchetypeTemplate.POKE_MARKSMAN -> intArrayOf(3, 2, 8, 8, 8)
        ArchetypeTemplate.ENCHANTER_SUPPORT -> intArrayOf(5, 2, 4, 8, 6)
        ArchetypeTemplate.TANK_SUPPORT -> intArrayOf(9, 9, 3, 6, 6)
        ArchetypeTemplate.MAGE_SUPPORT -> intArrayOf(6, 2, 8, 7, 7)
    }

    private fun matchupsFor(
        lane: Lane,
        archetype: ArchetypeTemplate,
        selfId: String
    ): Triple<List<String>, List<String>, List<String>> {
        val (s, w, syn) = when (lane) {
            Lane.BARON -> when (archetype) {
                ArchetypeTemplate.TANK_VANGUARD -> Triple(listOf("yasuo", "zed", "camille"), listOf("fiora", "darius", "vayne"), listOf("orianna", "jinx", "kaisa"))
                ArchetypeTemplate.SKIRMISHER_CRIT -> Triple(listOf("garen", "darius", "camille"), listOf("vi", "lee_sin", "thresh"), listOf("nami", "lee_sin", "orianna"))
                else -> Triple(listOf("garen", "camille", "yasuo"), listOf("fiora", "caitlyn", "vi"), listOf("orianna", "thresh", "nami"))
            }
            Lane.JUNGLE -> when (archetype) {
                ArchetypeTemplate.ASSASSIN_AD, ArchetypeTemplate.ASSASSIN_AP ->
                    Triple(listOf("jinx", "caitlyn", "lux"), listOf("vi", "lee_sin", "braum"), listOf("ahri", "thresh", "camille"))
                ArchetypeTemplate.TANK_VANGUARD ->
                    Triple(listOf("khazix", "zed", "yasuo"), listOf("darius", "fiora", "kaisa"), listOf("yasuo", "jinx", "orianna"))
                else ->
                    Triple(listOf("evelynn", "khazix", "jinx"), listOf("vi", "braum", "darius"), listOf("ahri", "yasuo", "kaisa"))
            }
            Lane.MID -> when (archetype) {
                ArchetypeTemplate.ASSASSIN_AD, ArchetypeTemplate.ASSASSIN_AP ->
                    Triple(listOf("orianna", "lux", "jinx"), listOf("garen", "vi", "braum"), listOf("lee_sin", "thresh", "camille"))
                else ->
                    Triple(listOf("darius", "braum", "lux"), listOf("zed", "khazix", "yasuo"), listOf("lee_sin", "vi", "thresh"))
            }
            Lane.DRAGON -> Triple(
                listOf("braum", "garen", "ezreal"),
                listOf("evelynn", "khazix", "zed"),
                listOf("thresh", "braum", "nami")
            )
            Lane.SUPPORT -> when (archetype) {
                ArchetypeTemplate.TANK_SUPPORT -> Triple(listOf("lee_sin", "vi", "khazix"), listOf("lux", "nami", "ezreal"), listOf("kaisa", "jinx", "caitlyn"))
                else -> Triple(listOf("braum", "darius", "thresh"), listOf("evelynn", "zed", "khazix"), listOf("jinx", "caitlyn", "ezreal"))
            }
        }
        return Triple(s.filter { it != selfId }, w.filter { it != selfId }, syn.filter { it != selfId })
    }

    private fun skillOrderFor(archetype: ArchetypeTemplate): String = when (archetype) {
        ArchetypeTemplate.ENCHANTER_SUPPORT -> "W > E > Q"
        ArchetypeTemplate.MAGE_SUPPORT -> "E > Q > W"
        ArchetypeTemplate.TANK_VANGUARD -> "Q > W > E"
        else -> "Q > E > W"
    }

    private fun abilitiesFor(seed: ChampionRosterSeed): List<ChampionAbility> {
        val hint = seed.signatureKitHint.ifBlank { "${seed.roleClass} playstyle tailored for ${seed.primaryLane.displayName} lane tempo." }
        return listOf(
            ChampionAbility(
                "P",
                "${seed.name} Passive",
                "Passive",
                "None",
                listOf(seed.roleClass, "Core Identity"),
                hint
            ),
            ChampionAbility(
                "Q",
                "Primary Damage / Poke (1st)",
                "7–4s",
                "Primary",
                listOf("Bread & Butter", damageTypeFor(seed.archetype).label),
                "Core waveclear and trading ability — max first to accelerate lane priority and skirmish DPS."
            ),
            ChampionAbility(
                "W",
                "Tactical Utility / Trade (2nd)",
                "12–8s",
                "Utility",
                listOf("Tempo", "Outplay"),
                "Provides combat utility, sustain, or zone control during extended trades and river fights."
            ),
            ChampionAbility(
                "E",
                "Mobility / Crowd Control (3rd)",
                "14–9s",
                "Control",
                listOf(if (seed.hasKnockUp) "Knock-Up / CC" else "Reposition", "Skirmish"),
                "Key playmaking and spacing tool — hold carefully against enemy engage or to chase isolated targets."
            ),
            ChampionAbility(
                "R",
                "Signature Ultimate",
                "90–60s",
                "Ultimate",
                listOf("Game-Changer", "Objective Fight"),
                "High-impact ultimate defining ${seed.name}'s Level 5 power spike and Dragon/Baron teamfight presence."
            )
        )
    }

    private fun combosFor(seed: ChampionRosterSeed): List<String> = when (seed.archetype) {
        ArchetypeTemplate.ASSASSIN_AD, ArchetypeTemplate.ASSASSIN_AP -> listOf(
            "All-In Burst: Gap-Close (E/R) -> Core Burst (Q+W) -> Weave Auto -> Disengage",
            "Roam Pick: Sweep river vision -> Ambush over wall -> Execute carry before stasis"
        )
        ArchetypeTemplate.CRIT_MARKSMAN, ArchetypeTemplate.ONHIT_MARKSMAN, ArchetypeTemplate.POKE_MARKSMAN -> listOf(
            "Lane Trade: Auto -> Ability Cancel -> Auto -> Step back outside enemy range",
            "Teamfight DPS: Attack nearest safe frontline target while holding Flash/QSS for divers"
        )
        ArchetypeTemplate.ENCHANTER_SUPPORT, ArchetypeTemplate.MAGE_SUPPORT -> listOf(
            "Lane Harass: Poke enemy carry on cannon last-hit -> Shield/Heal trade back",
            "Objective Control: Layer CC & buffs around Dragon/Baron choke points"
        )
        ArchetypeTemplate.TANK_VANGUARD, ArchetypeTemplate.TANK_SUPPORT -> listOf(
            "Engage Sequence: Flash + Hard CC -> Lock down priority carry -> Peel for backline",
            "Frontline Absorb: Anchor river entrances and trigger Aftershock/Grasp on contact"
        )
        else -> listOf(
            "Level 5 Spike: Bait enemy mobility cooldown -> Full Q-W-E-R rotation",
            "Mid-Game Macro: Shove side wave then rotate first to Herald, Dragon, or Mid skirmish"
        )
    }

    private fun tipsFor(seed: ChampionRosterSeed): List<String> {
        val baseTips = mutableListOf(
            "Play around ${seed.name}'s ${seed.primaryLane.displayName} power spikes and sync item adaptation to enemy frontline/burst threats.",
            "Track enemy Stasis/Quicksilver boot enchants before committing your Ultimate in mid-to-late teamfights."
        )
        if (seed.isUpcoming) {
            baseTips.add(
                0,
                seed.releaseNote ?: "Upcoming Wild Rift release — builds and matchups reflect projected Patch 8.0 mobile meta."
            )
        }
        return baseTips
    }
}
