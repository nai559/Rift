package com.example.data

import com.example.model.Champion
import com.example.model.ChampionAbility
import com.example.model.ChampionBaseStats
import com.example.model.ChampionBuildVariant
import com.example.model.ChampionTier
import com.example.model.DamageType
import com.example.model.Lane

internal val dragonAndSupportChampions: List<Champion> = listOf(
    // ==================== DRAGON LANE (ADC) ====================
    Champion(
        id = "kaisa",
        apiId = "Kaisa",
        name = "Kai'Sa",
        title = "Daughter of the Void",
        primaryLane = Lane.DRAGON,
        roleClass = "Hypercarry Assassin",
        damageType = DamageType.HYBRID,
        baseTier = ChampionTier.S_PLUS,
        difficulty = 2,
        isRanged = true,
        skillPriority = "Q > E > W",
        abilities = listOf(
            ChampionAbility("P", "Second Skin", "Passive", "None", listOf("Plasma Execute", "Evolutions"), "5 Plasma stacks deal missing-HP magic damage. Completing items evolves Q, W, and E in Wild Rift."),
            ChampionAbility("Q", "Icathian Rain", "8–5s", "55 Mana", listOf("Isolated Burst"), "Fires a swarm of missiles; hits isolated enemies with devastating concentrated damage."),
            ChampionAbility("W", "Void Seeker", "18–12s", "55 Mana", listOf("Long Poke", "2 Plasma"), "Fires a long-range plasma blast applying 2 Plasma stacks and revealing the target."),
            ChampionAbility("E", "Supercharge", "15–11s", "30 Mana", listOf("Invisibility", "AS Steroid"), "Charges movement speed then grants massive attack speed. Evolved E grants invisibility."),
            ChampionAbility("R", "Killer Instinct", "95–65s", "100 Mana", listOf("Long Dash", "Shield"), "Dashes at high speed to any Plasma-marked enemy champion while gaining a large shield.")
        ),
        combos = listOf(
            "Isolated Burst: AA -> Q (away from minions) -> W -> AA (Plasma pop)",
            "Dive Assassinate: Land W -> R behind target -> E stealth -> Q -> AA",
            "Wild Rift Tip: Buy 3 complete items to unlock all Q, E, and W evolutions smoothly"
        ),
        laneTips = listOf(
            "Position away from enemy minions when trading so every Icathian Rain (Q) missile hits the enemy champion.",
            "Pair with hard-CC supports (Thresh, Braum, Nautilus) who apply free Plasma stacks for instant Killer Instinct engages."
        ),
        strongAgainst = listOf("jinx", "ezreal", "evelynn"),
        weakAgainst = listOf("caitlyn", "vi", "darius"),
        bestSynergies = listOf("thresh", "braum", "lee_sin"),
        baseStats = ChampionBaseStats(570, 96, 58, 4, 33, 4, 32, 1, 0.72f, 2.7f, 335),
        standardBuild = ChampionBuildVariant(
            variantName = "Void Crit Evolution",
            contextTag = "Standard Meta",
            bootItemId = "boots_berserker_qss",
            coreItemIds = listOf("bloodthirster", "magnetic_blaster", "infinity_edge", "mortal_reminder", "guardian_angel"),
            keystone = "Lethal Tempo",
            secondaryRunes = listOf("Brutal", "Giant Slayer", "Legend: Bloodline"),
            spells = listOf("Flash", "Exhaust")
        ),
        antiTankBuild = ChampionBuildVariant(
            variantName = "On-Hit Plasma Shred",
            contextTag = "Anti-Tank Meta",
            bootItemId = "boots_berserker_qss",
            coreItemIds = listOf("blade_of_ruined_king", "mortal_reminder", "infinity_edge", "bloodthirster", "guardian_angel"),
            keystone = "Lethal Tempo",
            secondaryRunes = listOf("Giant Slayer", "Legend: Alacrity", "Coup de Grace"),
            spells = listOf("Flash", "Ghost")
        ),
        defensiveBuild = ChampionBuildVariant(
            variantName = "Safe Skirmish Carry",
            contextTag = "Anti-Burst Meta",
            bootItemId = "boots_steelcaps_stasis",
            coreItemIds = listOf("bloodthirster", "infinity_edge", "magnetic_blaster", "guardian_angel", "mortal_reminder"),
            keystone = "Fleet Footwork",
            secondaryRunes = listOf("Bone Plating", "Legend: Bloodline", "Overgrowth"),
            spells = listOf("Flash", "Barrier")
        ),
        engageScore = 4, frontlineScore = 2, burstScore = 9, scalingScore = 10, objectiveScore = 9
    ),
    Champion(
        id = "ezreal",
        apiId = "Ezreal",
        name = "Ezreal",
        title = "The Prodigal Explorer",
        primaryLane = Lane.DRAGON,
        roleClass = "Poke Marksman",
        damageType = DamageType.HYBRID,
        baseTier = ChampionTier.S,
        difficulty = 2,
        isRanged = true,
        skillPriority = "Q > E > W",
        abilities = listOf(
            ChampionAbility("P", "Rising Spell Force", "Passive", "None", listOf("Attack Speed"), "Landing abilities stacks up to 50% bonus attack speed for extended skirmishes."),
            ChampionAbility("Q", "Mystic Shot", "5.5–3.5s", "28 Mana", listOf("On-Hit", "CDR"), "Fires a bolt that applies on-hit effects and reduces all other ability cooldowns by 1.5s."),
            ChampionAbility("W", "Essence Flux", "10s", "50 Mana", listOf("Mark", "Turret Detonate"), "Attaches an orb to champions, monsters, or turrets; hitting it deals burst magic damage and refunds mana."),
            ChampionAbility("E", "Arcane Shift", "22–14s", "90 Mana", listOf("Blink", "Safety"), "Blinks to target location and fires a homing bolt prioritizing Essence Flux targets."),
            ChampionAbility("R", "Trueshot Barrage", "80s", "100 Mana", listOf("Global AoE"), "Fires a global arc of energy across the entire map dealing heavy magic damage.")
        ),
        combos = listOf(
            "Fast Poke: W -> Q (or W -> E for guaranteed detonation)",
            "Turret Melt: W directly onto tower -> AA -> Q wave for fast plates",
            "Teamfight Start: R into clustered enemies for instant 5-stack Passive"
        ),
        laneTips = listOf(
            "Weave basic attacks between Mystic Shots (Q) — Ezreal's passive attack speed wins extended early fights.",
            "Save Arcane Shift (E) defensively against hook supports like Thresh or Blitzcrank."
        ),
        strongAgainst = listOf("thresh", "caitlyn", "lux"),
        weakAgainst = listOf("kaisa", "khazix", "yasuo"),
        bestSynergies = listOf("nami", "lux", "braum"),
        baseStats = ChampionBaseStats(565, 96, 58, 3, 33, 4, 32, 1, 0.70f, 2.2f, 335),
        standardBuild = ChampionBuildVariant(
            variantName = "Trinity Muramana Tempo",
            contextTag = "Standard Meta",
            bootItemId = "boots_gluttonous_gargoyle",
            coreItemIds = listOf("trinity_force", "manamune", "seryldas_grudge", "blade_of_ruined_king", "guardian_angel"),
            keystone = "First Strike",
            secondaryRunes = listOf("Gathering Storm", "Transcendence", "Legend: Bloodline"),
            spells = listOf("Flash", "Exhaust")
        ),
        antiTankBuild = ChampionBuildVariant(
            variantName = "Sunderer Kite Shred",
            contextTag = "Anti-Tank Meta",
            bootItemId = "boots_ionian_locket",
            coreItemIds = listOf("divine_sunderer", "manamune", "blade_of_ruined_king", "seryldas_grudge", "mortal_reminder"),
            keystone = "Conqueror",
            secondaryRunes = listOf("Giant Slayer", "Transcendence", "Legend: Alacrity"),
            spells = listOf("Flash", "Ghost")
        ),
        defensiveBuild = ChampionBuildVariant(
            variantName = "Slippery Arcane Bruiser",
            contextTag = "Anti-Burst Meta",
            bootItemId = "boots_steelcaps_stasis",
            coreItemIds = listOf("trinity_force", "manamune", "crown_shattered_queen", "seryldas_grudge", "guardian_angel"),
            keystone = "Fleet Footwork",
            secondaryRunes = listOf("Bone Plating", "Transcendence", "Overgrowth"),
            spells = listOf("Flash", "Barrier")
        ),
        engageScore = 2, frontlineScore = 2, burstScore = 7, scalingScore = 8, objectiveScore = 8
    ),
    Champion(
        id = "jinx",
        apiId = "Jinx",
        name = "Jinx",
        title = "The Loose Cannon",
        primaryLane = Lane.DRAGON,
        roleClass = "Hypercarry Marksman",
        damageType = DamageType.PHYSICAL,
        baseTier = ChampionTier.S,
        difficulty = 1,
        isRanged = true,
        skillPriority = "Q > W > E",
        abilities = listOf(
            ChampionAbility("P", "Get Excited!", "Passive", "None", listOf("Takedown Reset", "Hyper Speed"), "Scoring a champion or turret takedown grants explosive movement speed and attack speed."),
            ChampionAbility("Q", "Switcheroo!", "0.9s", "20 Mana/rocket", listOf("Range Toggle", "AoE Rockets"), "Swaps between Pow-Pow minigun (high AS) and Fishbones rockets (long range + AoE splash)."),
            ChampionAbility("W", "Zap!", "8–4s", "50 Mana", listOf("Slow", "Vision"), "Fires a long-range shock blast that slows and reveals the first enemy struck."),
            ChampionAbility("E", "Flame Chompers!", "20–12s", "70 Mana", listOf("Root", "Self-Peel"), "Tosses 3 snare grenades that arm briefly and root enemies who step or dash over them."),
            ChampionAbility("R", "Super Mega Death Rocket!", "75–45s", "100 Mana", listOf("Global Execute", "AoE"), "Fires a global rocket scaling up in damage with distance and enemy missing health.")
        ),
        combos = listOf(
            "Chain CC: Drop E right under your support's stun/hook -> W -> Rocket autos",
            "Teamfight Snowball: Stay max Fishbones range -> get 1 assist -> Get Excited! cleanup",
            "Objective Steal: Fire R when Baron/Dragon drops near 1200 HP"
        ),
        laneTips = listOf(
            "Harass enemies through minions with Fishbones splash rockets whenever they step up to last-hit.",
            "Keep Flame Chompers (E) ready at your feet if assassins like Zed or Lee Sin try to dive you."
        ),
        strongAgainst = listOf("ezreal", "braum", "garen"),
        weakAgainst = listOf("evelynn", "khazix", "camille"),
        bestSynergies = listOf("thresh", "braum", "nami"),
        baseStats = ChampionBaseStats(560, 94, 57, 4, 32, 4, 32, 1, 0.71f, 2.5f, 330),
        standardBuild = ChampionBuildVariant(
            variantName = "Hypercarry Rocket Crit",
            contextTag = "Standard Meta",
            bootItemId = "boots_berserker_qss",
            coreItemIds = listOf("bloodthirster", "magnetic_blaster", "infinity_edge", "mortal_reminder", "guardian_angel"),
            keystone = "Lethal Tempo",
            secondaryRunes = listOf("Brutal", "Coup de Grace", "Legend: Alacrity"),
            spells = listOf("Flash", "Ghost")
        ),
        antiTankBuild = ChampionBuildVariant(
            variantName = "Tank-Melting Crit",
            contextTag = "Anti-Tank Meta",
            bootItemId = "boots_berserker_qss",
            coreItemIds = listOf("blade_of_ruined_king", "mortal_reminder", "infinity_edge", "magnetic_blaster", "bloodthirster"),
            keystone = "Lethal Tempo",
            secondaryRunes = listOf("Giant Slayer", "Legend: Alacrity", "Overgrowth"),
            spells = listOf("Flash", "Ghost")
        ),
        defensiveBuild = ChampionBuildVariant(
            variantName = "Survival Hypercarry",
            contextTag = "Anti-Burst Meta",
            bootItemId = "boots_steelcaps_stasis",
            coreItemIds = listOf("bloodthirster", "infinity_edge", "magnetic_blaster", "guardian_angel", "mortal_reminder"),
            keystone = "Fleet Footwork",
            secondaryRunes = listOf("Bone Plating", "Legend: Bloodline", "Overgrowth"),
            spells = listOf("Flash", "Exhaust")
        ),
        engageScore = 2, frontlineScore = 1, burstScore = 7, scalingScore = 10, objectiveScore = 10
    ),
    Champion(
        id = "caitlyn",
        apiId = "Caitlyn",
        name = "Caitlyn",
        title = "The Sheriff of Piltover",
        primaryLane = Lane.DRAGON,
        roleClass = "Lane Bully / Siege",
        damageType = DamageType.PHYSICAL,
        baseTier = ChampionTier.S,
        difficulty = 2,
        isRanged = true,
        skillPriority = "Q > W > E",
        abilities = listOf(
            ChampionAbility("P", "Headshot", "Passive", "None", listOf("Burst Crit"), "Every 6th attack (or faster from brush) fires a high-damage Headshot. Trapped or netted foes take instant Headshots."),
            ChampionAbility("Q", "Piltover Peacemaker", "9–5.5s", "55 Mana", listOf("Line Poke", "Waveclear"), "Fires a piercing shot; deals full damage to trapped targets regardless of minions."),
            ChampionAbility("W", "Yordle Snap Trap", "3s / charge", "20 Mana", listOf("Root", "Siege Zone"), "Places traps that root enemies and enable a super-range Headshot."),
            ChampionAbility("E", "90 Caliber Net", "15–9s", "75 Mana", listOf("Dash Back", "Slow"), "Fires a net that recoils Caitlyn backward, slows target, and unlocks an instant Headshot."),
            ChampionAbility("R", "Ace in the Hole", "80–50s", "100 Mana", listOf("Snipe Execute"), "Locks onto an enemy champion from huge distance to fire a lethal snipe (other champions can intercept).")
        ),
        combos = listOf(
            "Net-Trap Burst: E -> W (under target) -> Q -> Headshot -> Headshot",
            "Bush Control: Auto from Dragon lane brush to charge Headshot twice as fast",
            "Siege Lock: Line up W traps across enemy turret choke to punish defenders"
        ),
        laneTips = listOf(
            "Abuse Caitlyn's best-in-class attack range to poke enemy ADCs every time they walk up for a cannon minion.",
            "Place a Yordle Snap Trap (W) immediately whenever your Support lands a snare or stun."
        ),
        strongAgainst = listOf("kaisa", "darius", "garen"),
        weakAgainst = listOf("evelynn", "camille", "yasuo"),
        bestSynergies = listOf("lux", "thresh", "nami"),
        baseStats = ChampionBaseStats(560, 92, 58, 4, 32, 4, 32, 1, 0.70f, 2.3f, 330),
        standardBuild = ChampionBuildVariant(
            variantName = "Headshot Crit Sniper",
            contextTag = "Standard Meta",
            bootItemId = "boots_berserker_qss",
            coreItemIds = listOf("collector", "bloodthirster", "infinity_edge", "magnetic_blaster", "mortal_reminder"),
            keystone = "Lethal Tempo",
            secondaryRunes = listOf("Brutal", "Coup de Grace", "Legend: Bloodline"),
            spells = listOf("Flash", "Exhaust")
        ),
        antiTankBuild = ChampionBuildVariant(
            variantName = "Armor-Piercing Marksman",
            contextTag = "Anti-Tank Meta",
            bootItemId = "boots_berserker_qss",
            coreItemIds = listOf("bloodthirster", "mortal_reminder", "infinity_edge", "magnetic_blaster", "blade_of_ruined_king"),
            keystone = "Lethal Tempo",
            secondaryRunes = listOf("Giant Slayer", "Legend: Alacrity", "Coup de Grace"),
            spells = listOf("Flash", "Ghost")
        ),
        defensiveBuild = ChampionBuildVariant(
            variantName = "Siege Safety Sniper",
            contextTag = "Anti-Burst Meta",
            bootItemId = "boots_steelcaps_stasis",
            coreItemIds = listOf("bloodthirster", "magnetic_blaster", "infinity_edge", "guardian_angel", "mortal_reminder"),
            keystone = "Fleet Footwork",
            secondaryRunes = listOf("Bone Plating", "Legend: Bloodline", "Overgrowth"),
            spells = listOf("Flash", "Barrier")
        ),
        engageScore = 3, frontlineScore = 1, burstScore = 8, scalingScore = 9, objectiveScore = 9
    ),

    // ==================== SUPPORT ====================
    Champion(
        id = "thresh",
        apiId = "Thresh",
        name = "Thresh",
        title = "The Chain Warden",
        primaryLane = Lane.SUPPORT,
        roleClass = "Playmaker Catcher",
        damageType = DamageType.MAGIC,
        baseTier = ChampionTier.S_PLUS,
        difficulty = 3,
        isRanged = true,
        skillPriority = "Q > E > W",
        abilities = listOf(
            ChampionAbility("P", "Damnation", "Passive", "None", listOf("Infinite Scaling"), "Collects fallen Souls for permanent bonus Armor and Ability Power."),
            ChampionAbility("Q", "Death Sentence", "16–10s", "70 Mana", listOf("Hook", "Stun"), "Throws a chain hooking and stunning the first enemy hit; recast to pull yourself to them."),
            ChampionAbility("W", "Dark Passage", "20–14s", "50 Mana", listOf("Ally Rescue", "Shield"), "Tosses a lantern shielding allies; a teammate can tap it to dash straight to Thresh."),
            ChampionAbility("E", "Flay", "11–8s", "60 Mana", listOf("Displacement", "Cancel Dash"), "Sweeps chain forward or backward to knock enemies and interrupt enemy dashes mid-air."),
            ChampionAbility("R", "The Box", "110–80s", "100 Mana", listOf("Zone Trap", "99% Slow"), "Summons 5 spectral walls that deal magic damage and slow enemies by 99% on contact.")
        ),
        combos = listOf(
            "Guaranteed Hook: Flash -> E (Flay backward) -> Q (easy point-blank hook)",
            "Lantern Gank: Toss W behind you for Jungler -> Q2 onto enemy -> R",
            "Peel Carry: Save Flay (E) to interrupt Lee Sin Q2, Leona E, or Kha'Zix Leap"
        ),
        laneTips = listOf(
            "Walk up and threaten Flay (E) first — holding Death Sentence forces enemies to juke sideways and lose distance.",
            "Throw Dark Passage (W) slightly ahead of a fleeing ally's path so they can click it cleanly."
        ),
        strongAgainst = listOf("jinx", "khazix", "lux"),
        weakAgainst = listOf("ezreal", "braum", "nami"),
        bestSynergies = listOf("kaisa", "jinx", "caitlyn"),
        baseStats = ChampionBaseStats(610, 115, 56, 3, 40, 2, 36, 1, 0.66f, 2.0f, 340),
        standardBuild = ChampionBuildVariant(
            variantName = "Playmaker Warden",
            contextTag = "Standard Meta",
            bootItemId = "boots_ionian_locket",
            coreItemIds = listOf("dead_mans_plate", "zekes_convergence", "protector_vow", "thornmail", "spirit_visage"),
            keystone = "Aftershock",
            secondaryRunes = listOf("Courage of the Colossus", "Bone Plating", "Overgrowth"),
            spells = listOf("Flash", "Ignite")
        ),
        antiTankBuild = ChampionBuildVariant(
            variantName = "Anti-Heal Lockdown",
            contextTag = "Anti-Tank Meta",
            bootItemId = "boots_steelcaps_stasis",
            coreItemIds = listOf("thornmail", "zekes_convergence", "heartsteel", "protector_vow", "spirit_visage"),
            keystone = "Glacial Augment",
            secondaryRunes = listOf("Hexflash", "Bone Plating", "Overgrowth"),
            spells = listOf("Flash", "Exhaust")
        ),
        defensiveBuild = ChampionBuildVariant(
            variantName = "Guardian Peel Support",
            contextTag = "Anti-Burst Meta",
            bootItemId = "boots_mercs_quicksilver",
            coreItemIds = listOf("protector_vow", "zekes_convergence", "thornmail", "spirit_visage", "dead_mans_plate"),
            keystone = "Aftershock",
            secondaryRunes = listOf("Font of Life", "Bone Plating", "Perseverance"),
            spells = listOf("Flash", "Exhaust")
        ),
        engageScore = 9, frontlineScore = 8, burstScore = 4, scalingScore = 7, objectiveScore = 6,
        hasKnockUp = true
    ),
    Champion(
        id = "lux",
        apiId = "Lux",
        name = "Lux",
        title = "The Lady of Luminosity",
        primaryLane = Lane.SUPPORT,
        secondaryLanes = listOf(Lane.MID),
        roleClass = "Artillery / Enchanter",
        damageType = DamageType.MAGIC,
        baseTier = ChampionTier.S_PLUS,
        difficulty = 1,
        isRanged = true,
        skillPriority = "E > Q > W",
        abilities = listOf(
            ChampionAbility("P", "Illumination", "Passive", "None", listOf("Bonus Burst"), "Abilities mark enemies with light; basic attacks or Ultimate detonate marks for bonus magic damage."),
            ChampionAbility("Q", "Light Binding", "10–8s", "50 Mana", listOf("Double Root", "Pierces Minions"), "Fires a sphere of light passing through minions in Wild Rift to root up to 2 enemy champions."),
            ChampionAbility("W", "Prismatic Barrier", "12–9s", "60 Mana", listOf("Team Shield"), "Throws wand out and back, shielding all allies hit twice."),
            ChampionAbility("E", "Lucent Singularity", "9–7.5s", "70 Mana", listOf("AoE Poke", "Slow"), "Creates a light zone that slows and reveals brush before exploding for heavy magic damage."),
            ChampionAbility("R", "Final Spark", "60–40s", "100 Mana", listOf("Global Laser", "Burst"), "Fires a massive global beam of light across the entire map dealing huge magic damage.")
        ),
        combos = listOf(
            "One-Shot Combo: Q (Root) -> E -> R -> AA (Illumination pop)",
            "Vision Check: Throw E into unwarded river bushes before walking to ward",
            "Objective Snipe: Time Final Spark (R) on Dragon/Baron pit from safe range"
        ),
        laneTips = listOf(
            "In Wild Rift, Light Binding (Q) passes straight through minion waves — fish for roots from unexpected angles.",
            "Always weave W shields across both yourself and your carry during Dragon lane all-ins."
        ),
        strongAgainst = listOf("vi", "garen", "braum"),
        weakAgainst = listOf("yasuo", "zed", "evelynn"),
        bestSynergies = listOf("caitlyn", "ezreal", "jinx"),
        baseStats = ChampionBaseStats(550, 90, 52, 3, 30, 4, 34, 1, 0.66f, 1.8f, 335),
        standardBuild = ChampionBuildVariant(
            variantName = "Luminous Burst Support",
            contextTag = "Standard Meta",
            bootItemId = "boots_mana_stasis",
            coreItemIds = listOf("ludens_echo", "horizon_focus", "rabadons_deathcap", "infinity_orb", "crown_shattered_queen"),
            keystone = "First Strike",
            secondaryRunes = listOf("Scorch", "Transcendence", "Gathering Storm"),
            spells = listOf("Flash", "Ignite")
        ),
        antiTankBuild = ChampionBuildVariant(
            variantName = "Siege Burn Artillery",
            contextTag = "Anti-Tank Meta",
            bootItemId = "boots_mana_stasis",
            coreItemIds = listOf("ludens_echo", "liandrys_torment", "horizon_focus", "rabadons_deathcap", "infinity_orb"),
            keystone = "Comet",
            secondaryRunes = listOf("Giant Slayer", "Scorch", "Transcendence"),
            spells = listOf("Flash", "Exhaust")
        ),
        defensiveBuild = ChampionBuildVariant(
            variantName = "Shield Enchanter Lux",
            contextTag = "Anti-Burst Meta",
            bootItemId = "boots_ionian_locket",
            coreItemIds = listOf("harmonic_echo", "ardent_censer", "crown_shattered_queen", "horizon_focus", "rabadons_deathcap"),
            keystone = "Aery",
            secondaryRunes = listOf("Font of Life", "Loyalty", "Transcendence"),
            spells = listOf("Flash", "Exhaust")
        ),
        engageScore = 6, frontlineScore = 1, burstScore = 9, scalingScore = 8, objectiveScore = 8
    ),
    Champion(
        id = "braum",
        apiId = "Braum",
        name = "Braum",
        title = "The Heart of the Freljord",
        primaryLane = Lane.SUPPORT,
        roleClass = "Warden Tank",
        damageType = DamageType.MAGIC,
        baseTier = ChampionTier.S,
        difficulty = 1,
        isRanged = false,
        skillPriority = "Q > E > W",
        abilities = listOf(
            ChampionAbility("P", "Concussive Blows", "Passive", "None", listOf("Team Stun"), "Braum's attacks and Q apply stacks; ANY ally basic attacks stack it to 4 for a stun and bonus damage."),
            ChampionAbility("Q", "Winter's Bite", "9–6s", "45 Mana", listOf("Slow", "Stack"), "Propels ice from shield, slowing target by 70% and applying a Concussive Blows stack."),
            ChampionAbility("W", "Stand Behind Me", "12–9s", "50 Mana", listOf("Ally Dash", "Armor/MR"), "Leaps to an ally, granting both Braum and the ally substantial bonus Armor and Magic Resist."),
            ChampionAbility("E", "Unbreakable", "16–10s", "35 Mana", listOf("Shield Wall", "Intercept"), "Raises shield blocking the first projectile completely and reducing all further damage from that direction."),
            ChampionAbility("R", "Glacial Fissure", "110–80s", "100 Mana", listOf("AoE Knock-Up", "Slow Field"), "Slams ground creating an ice trench that knocks up enemies and leaves a persistent slow zone.")
        ),
        combos = listOf(
            "Counter-Engage: W onto dove ally -> E facing enemy damage -> Q -> R",
            "Pick Engage: W onto forward minion -> Q -> AA -> R knock-up",
            "Projectile Denial: Pop E to completely delete Jinx R, Ezreal R, or Lux Q"
        ),
        laneTips = listOf(
            "Braum is the premier counter-engage tank — let enemies dive your carry, then turn the fight with Concussive Blows.",
            "In teamfights, tag multiple enemies with one basic attack each so your whole team triggers rapid stuns."
        ),
        strongAgainst = listOf("lee_sin", "vi", "thresh"),
        weakAgainst = listOf("lux", "nami", "jinx"),
        bestSynergies = listOf("kaisa", "jinx", "yasuo"),
        baseStats = ChampionBaseStats(650, 126, 58, 3, 47, 5, 38, 2, 0.65f, 1.9f, 340),
        standardBuild = ChampionBuildVariant(
            variantName = "Freljord Warden",
            contextTag = "Standard Meta",
            bootItemId = "boots_steelcaps_stasis",
            coreItemIds = listOf("protector_vow", "zekes_convergence", "thornmail", "heartsteel", "spirit_visage"),
            keystone = "Glacial Augment",
            secondaryRunes = listOf("Font of Life", "Bone Plating", "Overgrowth"),
            spells = listOf("Flash", "Exhaust")
        ),
        antiTankBuild = ChampionBuildVariant(
            variantName = "Frontline Colossal Tank",
            contextTag = "Anti-Tank Meta",
            bootItemId = "boots_mercs_quicksilver",
            coreItemIds = listOf("heartsteel", "thornmail", "zekes_convergence", "protector_vow", "spirit_visage"),
            keystone = "Aftershock",
            secondaryRunes = listOf("Courage of the Colossus", "Bone Plating", "Overgrowth"),
            spells = listOf("Flash", "Exhaust")
        ),
        defensiveBuild = ChampionBuildVariant(
            variantName = "Anti-Burst Bodyguard",
            contextTag = "Anti-Burst Meta",
            bootItemId = "boots_ionian_locket",
            coreItemIds = listOf("protector_vow", "zekes_convergence", "spirit_visage", "thornmail", "dead_mans_plate"),
            keystone = "Glacial Augment",
            secondaryRunes = listOf("Font of Life", "Loyalty", "Perseverance"),
            spells = listOf("Flash", "Exhaust")
        ),
        engageScore = 7, frontlineScore = 10, burstScore = 2, scalingScore = 7, objectiveScore = 6,
        hasKnockUp = true
    ),
    Champion(
        id = "nami",
        apiId = "Nami",
        name = "Nami",
        title = "The Tidecaller",
        primaryLane = Lane.SUPPORT,
        roleClass = "Enchanter",
        damageType = DamageType.MAGIC,
        baseTier = ChampionTier.S,
        difficulty = 2,
        isRanged = true,
        skillPriority = "W > E > Q",
        abilities = listOf(
            ChampionAbility("P", "Surging Tides", "Passive", "None", listOf("Ally Speed"), "Allies touched by any of Nami's abilities gain a burst of movement speed."),
            ChampionAbility("Q", "Aqua Prison", "12–9s", "60 Mana", listOf("AoE Knock-Up", "Stun"), "Sends a bubble suspending all enemies inside for 1.5s."),
            ChampionAbility("W", "Ebb and Flow", "10s", "70 Mana", listOf("Bounce Heal", "Poke"), "Unleashes water bouncing between allies and enemies, healing teammates and damaging foes."),
            ChampionAbility("E", "Tidecaller's Blessing", "11s", "55 Mana", listOf("Carry Buff", "Slow"), "Empowers an ally's next 3 attacks or spells to deal bonus magic damage and slow."),
            ChampionAbility("R", "Tidal Wave", "105–75s", "100 Mana", listOf("Huge Knock-Up", "Engage"), "Summons a massive wave that knocks up, slows enemies, and doubles Surging Tides speed for allies.")
        ),
        combos = listOf(
            "Guaranteed Bubble: E yourself -> AA (slow) -> Q (easy hit) -> W",
            "Teamfight Wave: R through entire river -> Q stunned priority target -> E carry",
            "Lane Bounce: Cast W on enemy ADC when you are missing HP to get free heal bounce back"
        ),
        laneTips = listOf(
            "Buff your Dragon lane carry with Tidecaller's Blessing (E) mid-auto-attack to surprise foes with instant slow and burst.",
            "Hold Aqua Prison (Q) to follow up on Tidal Wave (R) or peel divers jumping onto your backline."
        ),
        strongAgainst = listOf("braum", "thresh", "darius"),
        weakAgainst = listOf("evelynn", "khazix", "zed"),
        bestSynergies = listOf("jinx", "ezreal", "caitlyn"),
        baseStats = ChampionBaseStats(545, 88, 52, 3, 30, 4, 34, 1, 0.65f, 1.8f, 340),
        standardBuild = ChampionBuildVariant(
            variantName = "Tidecaller Enchanter",
            contextTag = "Standard Meta",
            bootItemId = "boots_ionian_locket",
            coreItemIds = listOf("harmonic_echo", "ardent_censer", "protector_vow", "crown_shattered_queen", "rabadons_deathcap"),
            keystone = "Aery",
            secondaryRunes = listOf("Font of Life", "Loyalty", "Transcendence"),
            spells = listOf("Flash", "Exhaust")
        ),
        antiTankBuild = ChampionBuildVariant(
            variantName = "Hypercarry Buffer",
            contextTag = "Anti-Tank Meta",
            bootItemId = "boots_ionian_locket",
            coreItemIds = listOf("ardent_censer", "harmonic_echo", "liandrys_torment", "horizon_focus", "rabadons_deathcap"),
            keystone = "Aery",
            secondaryRunes = listOf("Font of Life", "Transcendence", "Gathering Storm"),
            spells = listOf("Flash", "Exhaust")
        ),
        defensiveBuild = ChampionBuildVariant(
            variantName = "Anti-Dive Safeguard",
            contextTag = "Anti-Burst Meta",
            bootItemId = "boots_mercs_quicksilver",
            coreItemIds = listOf("harmonic_echo", "protector_vow", "crown_shattered_queen", "ardent_censer", "zekes_convergence"),
            keystone = "Aery",
            secondaryRunes = listOf("Bone Plating", "Loyalty", "Overgrowth"),
            spells = listOf("Flash", "Exhaust")
        ),
        engageScore = 7, frontlineScore = 2, burstScore = 5, scalingScore = 8, objectiveScore = 6,
        hasKnockUp = true
    )
)
