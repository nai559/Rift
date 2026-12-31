package com.example.data

import com.example.model.Champion
import com.example.model.ChampionAbility
import com.example.model.ChampionBaseStats
import com.example.model.ChampionBuildVariant
import com.example.model.ChampionTier
import com.example.model.DamageType
import com.example.model.Lane

internal val topJungleMidChampions: List<Champion> = listOf(
    // ==================== BARON LANE ====================
    Champion(
        id = "darius",
        apiId = "Darius",
        name = "Darius",
        title = "The Hand of Noxus",
        primaryLane = Lane.BARON,
        roleClass = "Juggernaut",
        damageType = DamageType.PHYSICAL,
        baseTier = ChampionTier.S_PLUS,
        difficulty = 1,
        isRanged = false,
        skillPriority = "Q > E > W",
        abilities = listOf(
            ChampionAbility("P", "Hemorrhage", "Passive", "None", listOf("Bleed", "AD Steroid"), "Attacks and abilities apply stacking bleeds. At 5 stacks, Noxian Might grants huge bonus AD and instant max stacks on new targets."),
            ChampionAbility("Q", "Decimate", "8–5s", "30 Mana", listOf("AoE", "Heal"), "Swings axe in a circle. Hitting enemies with the outer blade deals heavy damage and heals per champion struck."),
            ChampionAbility("W", "Crippling Strike", "5s", "40 Mana", listOf("AA Reset", "Slow"), "Empowers next basic attack to deal bonus physical damage and slow by 90% for 1s. Refunds mana on kill."),
            ChampionAbility("E", "Apprehend", "20–12s", "45 Mana", listOf("Pull", "Armor Pen"), "Passively grants armor penetration. Active pulls enemies in a cone directly into axe range and slows them."),
            ChampionAbility("R", "Noxian Guillotine", "85–65s", "100 Mana", listOf("True Damage", "Reset"), "Leaps to execute a target with true damage scaling per Hemorrhage stack. Resets cooldown on kill.")
        ),
        combos = listOf(
            "Trade: E -> AA -> W -> Q (walk back to land outer blade)",
            "Fast 5-Stack: AA -> W -> Q -> AA -> E -> AA -> R",
            "Flash Engage: Q windup -> Flash onto priority backline"
        ),
        laneTips = listOf(
            "Zone melee opponents off level 1 minions — few champions can survive a 5-stack bleed.",
            "Hold Apprehend (E) until the enemy uses their dash so they cannot escape your outer Q sweet spot."
        ),
        strongAgainst = listOf("garen", "camille", "yasuo"),
        weakAgainst = listOf("fiora", "caitlyn", "vayne"),
        bestSynergies = listOf("thresh", "orianna", "nami"),
        baseStats = ChampionBaseStats(650, 128, 64, 5, 45, 5, 38, 2, 0.67f, 2.2f, 345),
        standardBuild = ChampionBuildVariant(
            variantName = "Noxian Juggernaut",
            contextTag = "Standard Snowball",
            bootItemId = "boots_steelcaps_stasis",
            coreItemIds = listOf("trinity_force", "steraks_gage", "dead_mans_plate", "spirit_visage", "guardian_angel"),
            keystone = "Conqueror",
            secondaryRunes = listOf("Triumph", "Coup de Grace", "Overgrowth"),
            spells = listOf("Flash", "Ghost")
        ),
        antiTankBuild = ChampionBuildVariant(
            variantName = "Armor Shred Bruiser",
            contextTag = "Anti-Tank Meta",
            bootItemId = "boots_gluttonous_gargoyle",
            coreItemIds = listOf("black_cleaver", "divine_sunderer", "steraks_gage", "thornmail", "spirit_visage"),
            keystone = "Conqueror",
            secondaryRunes = listOf("Giant Slayer", "Last Stand", "Perseverance"),
            spells = listOf("Flash", "Ghost")
        ),
        defensiveBuild = ChampionBuildVariant(
            variantName = "Frontline Raid Boss",
            contextTag = "Anti-Burst Meta",
            bootItemId = "boots_mercs_quicksilver",
            coreItemIds = listOf("trinity_force", "steraks_gage", "thornmail", "spirit_visage", "dead_mans_plate"),
            keystone = "Phase Rush",
            secondaryRunes = listOf("Nimbus Cloak", "Bone Plating", "Overgrowth"),
            spells = listOf("Flash", "Ghost")
        ),
        engageScore = 6, frontlineScore = 9, burstScore = 7, scalingScore = 6, objectiveScore = 7
    ),
    Champion(
        id = "fiora",
        apiId = "Fiora",
        name = "Fiora",
        title = "The Grand Duelist",
        primaryLane = Lane.BARON,
        roleClass = "Skirmisher",
        damageType = DamageType.TRUE,
        baseTier = ChampionTier.S,
        difficulty = 3,
        isRanged = false,
        skillPriority = "Q > E > W",
        abilities = listOf(
            ChampionAbility("P", "Duelist's Dance", "Passive", "None", listOf("True Damage", "Heal"), "Reveals Vitals on nearby enemies. Striking a Vital deals max-HP true damage, heals Fiora, and grants burst speed."),
            ChampionAbility("Q", "Lunge", "11–6s", "25 Mana", listOf("Dash", "Poke"), "Dashes forward and strikes a nearby Vital or enemy. Refunding 50% cooldown on hit."),
            ChampionAbility("W", "Riposte", "20–14s", "50 Mana", listOf("Parry", "Stun"), "Parries all incoming damage and CC for 0.75s, then stabs forward. Parrying immobilizing CC stuns the target."),
            ChampionAbility("E", "Bladework", "11–6s", "40 Mana", listOf("AA Reset", "Crit"), "Empowers next two attacks: first slows target, second is a guaranteed critical strike."),
            ChampionAbility("R", "Grand Challenge", "90–65s", "100 Mana", listOf("4 Vitals", "Team Heal"), "Reveals all 4 Vitals on a target. Proccing all 4 creates a massive healing zone for your team.")
        ),
        combos = listOf(
            "Quick Poke: Q (Vital) -> walk out with MS boost",
            "Slide Parry: Q -> W simultaneously to dash through traps/CC",
            "Fast Ult Proc: R -> AA -> E1 -> Q (opposite side) -> E2"
        ),
        laneTips = listOf(
            "Reset awkward Vital angles by walking briefly out of vision range and stepping back in.",
            "Track enemy CC cooldowns carefully — winning Riposte (W) automatically wins every all-in."
        ),
        strongAgainst = listOf("darius", "garen", "camille"),
        weakAgainst = listOf("vi", "lee_sin", "jax"),
        bestSynergies = listOf("orianna", "nami", "lee_sin"),
        baseStats = ChampionBaseStats(610, 118, 66, 4, 38, 4, 38, 2, 0.72f, 2.8f, 350),
        standardBuild = ChampionBuildVariant(
            variantName = "Split-Push Duelist",
            contextTag = "Standard Core",
            bootItemId = "boots_gluttonous_gargoyle",
            coreItemIds = listOf("trinity_force", "blade_of_ruined_king", "eclipse", "steraks_gage", "guardian_angel"),
            keystone = "Grasp of the Undying",
            secondaryRunes = listOf("Brutal", "Demolish", "Second Wind"),
            spells = listOf("Flash", "Ignite")
        ),
        antiTankBuild = ChampionBuildVariant(
            variantName = "Vital Shredder",
            contextTag = "Anti-Tank Meta",
            bootItemId = "boots_gluttonous_gargoyle",
            coreItemIds = listOf("divine_sunderer", "blade_of_ruined_king", "black_cleaver", "mortal_reminder", "guardian_angel"),
            keystone = "Conqueror",
            secondaryRunes = listOf("Giant Slayer", "Legend: Alacrity", "Bone Plating"),
            spells = listOf("Flash", "Ignite")
        ),
        defensiveBuild = ChampionBuildVariant(
            variantName = "Teamfight Skirmisher",
            contextTag = "Anti-Burst Meta",
            bootItemId = "boots_steelcaps_stasis",
            coreItemIds = listOf("divine_sunderer", "steraks_gage", "spirit_visage", "dead_mans_plate", "guardian_angel"),
            keystone = "Conqueror",
            secondaryRunes = listOf("Triumph", "Bone Plating", "Overgrowth"),
            spells = listOf("Flash", "Teleport")
        ),
        engageScore = 4, frontlineScore = 6, burstScore = 7, scalingScore = 9, objectiveScore = 8
    ),
    Champion(
        id = "garen",
        apiId = "Garen",
        name = "Garen",
        title = "The Might of Demacia",
        primaryLane = Lane.BARON,
        roleClass = "Juggernaut",
        damageType = DamageType.PHYSICAL,
        baseTier = ChampionTier.A,
        difficulty = 1,
        isRanged = false,
        skillPriority = "E > Q > W",
        abilities = listOf(
            ChampionAbility("P", "Perseverance", "Passive", "None", listOf("Regen"), "Out of champion combat for 5s, rapidly regenerates missing max health."),
            ChampionAbility("Q", "Decisive Strike", "8s", "None", listOf("Cleanse Slow", "Silence"), "Breaks slows, gains speed, and empowers next strike to silence the target for 1.5s."),
            ChampionAbility("W", "Courage", "16–10s", "None", listOf("Damage Reduction", "Tenacity"), "Reduces incoming damage sharply and grants massive tenacity for the first 1s."),
            ChampionAbility("E", "Judgment", "9s", "None", listOf("AoE Spin", "Armor Shred"), "Spins sword rapidly around Garen; enemies hit on the outer edge take critical damage."),
            ChampionAbility("R", "Demacian Justice", "75–55s", "None", listOf("True Damage", "Execute"), "Calls down a giant sword dealing true damage scaling with target's missing health.")
        ),
        combos = listOf(
            "Short Trade: AA -> Q (Silence) -> E -> disengage",
            "Burst Execute: Q -> E -> Ignite -> R",
            "Tower Dive: W before turret shot -> Q -> R -> walk out"
        ),
        laneTips = listOf(
            "Take short trades and heal back with Perseverance passive whenever enemies spend mana.",
            "Time Courage (W) right before enemy crowd control lands to shrug off stuns."
        ),
        strongAgainst = listOf("yasuo", "zed", "camille"),
        weakAgainst = listOf("darius", "fiora", "caitlyn"),
        bestSynergies = listOf("lux", "orianna", "braum"),
        baseStats = ChampionBaseStats(660, 130, 66, 5, 46, 5, 38, 2, 0.66f, 2.0f, 345),
        standardBuild = ChampionBuildVariant(
            variantName = "Demacian Bruiser",
            contextTag = "Standard Core",
            bootItemId = "boots_steelcaps_stasis",
            coreItemIds = listOf("black_cleaver", "heartsteel", "dead_mans_plate", "steraks_gage", "spirit_visage"),
            keystone = "Grasp of the Undying",
            secondaryRunes = listOf("Demolish", "Second Wind", "Overgrowth"),
            spells = listOf("Flash", "Ignite")
        ),
        antiTankBuild = ChampionBuildVariant(
            variantName = "Armor Crusher",
            contextTag = "Anti-Tank Meta",
            bootItemId = "boots_gluttonous_gargoyle",
            coreItemIds = listOf("black_cleaver", "trinity_force", "mortal_reminder", "steraks_gage", "thornmail"),
            keystone = "Conqueror",
            secondaryRunes = listOf("Giant Slayer", "Last Stand", "Overgrowth"),
            spells = listOf("Flash", "Ignite")
        ),
        defensiveBuild = ChampionBuildVariant(
            variantName = "Unbreakable Vanguard",
            contextTag = "Anti-Burst Meta",
            bootItemId = "boots_mercs_quicksilver",
            coreItemIds = listOf("heartsteel", "black_cleaver", "thornmail", "spirit_visage", "dead_mans_plate"),
            keystone = "Grasp of the Undying",
            secondaryRunes = listOf("Bone Plating", "Perseverance", "Overgrowth"),
            spells = listOf("Flash", "Ghost")
        ),
        engageScore = 6, frontlineScore = 9, burstScore = 7, scalingScore = 6, objectiveScore = 6
    ),
    Champion(
        id = "camille",
        apiId = "Camille",
        name = "Camille",
        title = "The Steel Shadow",
        primaryLane = Lane.BARON,
        secondaryLanes = listOf(Lane.JUNGLE),
        roleClass = "Diver",
        damageType = DamageType.TRUE,
        baseTier = ChampionTier.S,
        difficulty = 3,
        isRanged = false,
        skillPriority = "Q > E > W",
        abilities = listOf(
            ChampionAbility("P", "Adaptive Defenses", "18–10s", "None", listOf("Adaptive Shield"), "Attacking a champion grants a physical or magic shield matching their primary damage type."),
            ChampionAbility("Q", "Precision Protocol", "9–5s", "25 Mana", listOf("AA Reset", "True Damage"), "Empowers two attacks. Waiting 1.5s converts the second hit into massive true damage."),
            ChampionAbility("W", "Tactical Sweep", "15–10s", "50 Mana", listOf("Slow", "Heal"), "Sweeps legs in a cone; outer half deals % max HP damage, slows by 80%, and heals Camille."),
            ChampionAbility("E", "Hookshot", "16–10s", "70 Mana", listOf("Long Dash", "Stun"), "Fires hook to a wall, then leaps off to stun and knock back enemies while gaining attack speed."),
            ChampionAbility("R", "The Hextech Ultimatum", "90–65s", "100 Mana", listOf("Lockdown", "Untargetable"), "Becomes briefly untargetable and traps target enemy inside a hextech cage they cannot dash out of.")
        ),
        combos = listOf(
            "Engage: E1 (wall) -> W -> E2 (stun) -> AA -> Q1 -> Q2",
            "Q2 Prep: Q1 minion -> E onto enemy -> instant Q2 true damage",
            "Carry Lockdown: E2 -> R (dodge skillshot) -> Q2 execute"
        ),
        laneTips = listOf(
            "Trade whenever Adaptive Defenses shield is ready — you automatically win short bursts.",
            "Use Hextech Ultimatum (R) invulnerability frames to dodge ultimates like Darius R or Lux R."
        ),
        strongAgainst = listOf("ahri", "jinx", "caitlyn"),
        weakAgainst = listOf("darius", "fiora", "garen"),
        bestSynergies = listOf("orianna", "yasuo", "lee_sin"),
        baseStats = ChampionBaseStats(625, 115, 64, 4, 40, 4, 38, 2, 0.70f, 2.5f, 345),
        standardBuild = ChampionBuildVariant(
            variantName = "Hextech Diver",
            contextTag = "Standard Core",
            bootItemId = "boots_steelcaps_stasis",
            coreItemIds = listOf("trinity_force", "eclipse", "steraks_gage", "guardian_angel", "spirit_visage"),
            keystone = "Grasp of the Undying",
            secondaryRunes = listOf("Sudden Impact", "Bone Plating", "Overgrowth"),
            spells = listOf("Flash", "Ignite")
        ),
        antiTankBuild = ChampionBuildVariant(
            variantName = "Sunderer True-Strike",
            contextTag = "Anti-Tank Meta",
            bootItemId = "boots_gluttonous_gargoyle",
            coreItemIds = listOf("divine_sunderer", "blade_of_ruined_king", "steraks_gage", "black_cleaver", "guardian_angel"),
            keystone = "Conqueror",
            secondaryRunes = listOf("Giant Slayer", "Last Stand", "Bone Plating"),
            spells = listOf("Flash", "Ignite")
        ),
        defensiveBuild = ChampionBuildVariant(
            variantName = "Backline Cage Tank",
            contextTag = "Anti-Burst Meta",
            bootItemId = "boots_mercs_quicksilver",
            coreItemIds = listOf("divine_sunderer", "steraks_gage", "thornmail", "spirit_visage", "guardian_angel"),
            keystone = "Grasp of the Undying",
            secondaryRunes = listOf("Bone Plating", "Perseverance", "Overgrowth"),
            spells = listOf("Flash", "Teleport")
        ),
        engageScore = 9, frontlineScore = 7, burstScore = 8, scalingScore = 9, objectiveScore = 7,
        hasKnockUp = true
    ),

    // ==================== JUNGLE ====================
    Champion(
        id = "lee_sin",
        apiId = "LeeSin",
        name = "Lee Sin",
        title = "The Blind Monk",
        primaryLane = Lane.JUNGLE,
        roleClass = "Diver / Playmaker",
        damageType = DamageType.PHYSICAL,
        baseTier = ChampionTier.S_PLUS,
        difficulty = 3,
        isRanged = false,
        skillPriority = "Q > W > E",
        abilities = listOf(
            ChampionAbility("P", "Flurry", "Passive", "Energy", listOf("Attack Speed", "Energy Restore"), "After casting an ability, your next 2 attacks gain 40% attack speed and restore energy."),
            ChampionAbility("Q", "Sonic Wave / Resonating Strike", "9–6s", "50 Energy", listOf("Skillshot", "Execute Dash"), "Fires a sonic blast; recast to dash to marked target dealing missing-HP physical damage."),
            ChampionAbility("W", "Safeguard / Iron Will", "13–10s", "50 Energy", listOf("Free Dash", "Shield"), "Dashes freely to target location, shielding Lee Sin and empowering next attacks with omnivamp."),
            ChampionAbility("E", "Tempest / Cripple", "9s", "50 Energy", listOf("AoE", "Slow"), "Smashes the ground revealing invisible foes; recast slows affected enemies."),
            ChampionAbility("R", "Dragon's Rage", "75–55s", "None", listOf("Knock-Up", "Displacement"), "Roundhouse kicks enemy back; colliding enemies take heavy damage and are knocked airborne.")
        ),
        combos = listOf(
            "Insec Kick: Q1 -> Q2 -> W behind target -> R into your team",
            "Kick-Flash: R cast -> immediately Flash behind target to redirect angle",
            "Fast Clear: Weave 2 basic attacks between every single spell cast"
        ),
        laneTips = listOf(
            "Wild Rift Safeguard (W) is a free-target dash — use it over jungle walls for creative gank angles.",
            "Force early Scuttle and Dragon fights where Lee Sin's level 3–5 power spike dominates."
        ),
        strongAgainst = listOf("evelynn", "khazix", "jinx"),
        weakAgainst = listOf("vi", "braum", "darius"),
        bestSynergies = listOf("yasuo", "ahri", "kaisa"),
        baseStats = ChampionBaseStats(630, 112, 66, 4, 40, 4, 38, 2, 0.72f, 2.5f, 355),
        standardBuild = ChampionBuildVariant(
            variantName = "Tempo Assassin Bruiser",
            contextTag = "Standard Meta",
            bootItemId = "boots_gluttonous_gargoyle",
            coreItemIds = listOf("youmuus_ghostblade", "eclipse", "black_cleaver", "steraks_gage", "guardian_angel"),
            keystone = "Conqueror",
            secondaryRunes = listOf("Sudden Impact", "Eyeball Collector", "Ingenious Hunter"),
            spells = listOf("Flash", "Smite")
        ),
        antiTankBuild = ChampionBuildVariant(
            variantName = "Skirmish Shredder",
            contextTag = "Anti-Tank Meta",
            bootItemId = "boots_steelcaps_stasis",
            coreItemIds = listOf("eclipse", "black_cleaver", "seryldas_grudge", "steraks_gage", "guardian_angel"),
            keystone = "Conqueror",
            secondaryRunes = listOf("Giant Slayer", "Last Stand", "Perseverance"),
            spells = listOf("Flash", "Smite")
        ),
        defensiveBuild = ChampionBuildVariant(
            variantName = "Playmaker Vanguard",
            contextTag = "Anti-Burst Meta",
            bootItemId = "boots_mercs_quicksilver",
            coreItemIds = listOf("black_cleaver", "steraks_gage", "dead_mans_plate", "spirit_visage", "guardian_angel"),
            keystone = "Conqueror",
            secondaryRunes = listOf("Triumph", "Bone Plating", "Overgrowth"),
            spells = listOf("Flash", "Smite")
        ),
        engageScore = 9, frontlineScore = 6, burstScore = 8, scalingScore = 5, objectiveScore = 9,
        hasKnockUp = true
    ),
    Champion(
        id = "vi",
        apiId = "Vi",
        name = "Vi",
        title = "The Piltover Enforcer",
        primaryLane = Lane.JUNGLE,
        roleClass = "Diver / Bruiser",
        damageType = DamageType.PHYSICAL,
        baseTier = ChampionTier.S,
        difficulty = 1,
        isRanged = false,
        skillPriority = "Q > E > W",
        abilities = listOf(
            ChampionAbility("P", "Denting Blows", "Passive", "None", listOf("Armor Shred", "% HP"), "Every 3rd hit deals max-HP physical damage, shreds 20% armor, and boosts Vi's attack speed."),
            ChampionAbility("Q", "Vault Breaker", "12–6s", "50 Mana", listOf("Charge Dash", "Knock-Up"), "Charges gauntlets then lunges forward, knocking back enemies and applying Denting Blows."),
            ChampionAbility("W", "Blast Shield", "12–9s", "35 Mana", listOf("Shield", "Speed"), "Stacks charges on hits; activating grants a thick shield and movement speed burst."),
            ChampionAbility("E", "Relentless Force", "12–7s", "30 Mana", listOf("AA Reset", "Cone AoE"), "Stores up to 2 charges; punches through targets in a shockwave cone."),
            ChampionAbility("R", "Cease and Desist", "95–65s", "100 Mana", listOf("Unstoppable", "Knock-Up"), "Charges unstoppable at target champion, knocking aside enemies and slamming the target airborne.")
        ),
        combos = listOf(
            "Standard Gank: Charge Q -> Flash -> Q release -> AA -> E -> R",
            "Instant Shield Trade: Q -> AA -> E -> W -> AA -> E",
            "Objective Secure: E + Smite simultaneously for huge burst"
        ),
        laneTips = listOf(
            "Lock down mobile hypercarries like Yasuo, Zed, or Kai'Sa with point-and-click Cease and Desist (R).",
            "Clear Raptors and Krugs quickly by lining up Relentless Force (E) cones."
        ),
        strongAgainst = listOf("lee_sin", "yasuo", "evelynn"),
        weakAgainst = listOf("darius", "braum", "lux"),
        bestSynergies = listOf("yasuo", "ahri", "jinx"),
        baseStats = ChampionBaseStats(650, 120, 64, 4, 40, 4, 38, 2, 0.70f, 2.3f, 350),
        standardBuild = ChampionBuildVariant(
            variantName = "Piltover Diver",
            contextTag = "Standard Core",
            bootItemId = "boots_steelcaps_stasis",
            coreItemIds = listOf("trinity_force", "steraks_gage", "black_cleaver", "dead_mans_plate", "guardian_angel"),
            keystone = "Conqueror",
            secondaryRunes = listOf("Sudden Impact", "Bone Plating", "Overgrowth"),
            spells = listOf("Flash", "Smite")
        ),
        antiTankBuild = ChampionBuildVariant(
            variantName = "Gauntlet Shredder",
            contextTag = "Anti-Tank Meta",
            bootItemId = "boots_gluttonous_gargoyle",
            coreItemIds = listOf("divine_sunderer", "black_cleaver", "blade_of_ruined_king", "steraks_gage", "thornmail"),
            keystone = "Conqueror",
            secondaryRunes = listOf("Giant Slayer", "Last Stand", "Perseverance"),
            spells = listOf("Flash", "Smite")
        ),
        defensiveBuild = ChampionBuildVariant(
            variantName = "Lockdown Vanguard",
            contextTag = "Anti-Burst Meta",
            bootItemId = "boots_mercs_quicksilver",
            coreItemIds = listOf("trinity_force", "heartsteel", "steraks_gage", "thornmail", "spirit_visage"),
            keystone = "Aftershock",
            secondaryRunes = listOf("Courage of the Colossus", "Bone Plating", "Overgrowth"),
            spells = listOf("Flash", "Smite")
        ),
        engageScore = 10, frontlineScore = 8, burstScore = 7, scalingScore = 6, objectiveScore = 9,
        hasKnockUp = true
    ),
    Champion(
        id = "evelynn",
        apiId = "Evelynn",
        name = "Evelynn",
        title = "Agony's Embrace",
        primaryLane = Lane.JUNGLE,
        roleClass = "AP Assassin",
        damageType = DamageType.MAGIC,
        baseTier = ChampionTier.S,
        difficulty = 2,
        isRanged = false,
        skillPriority = "Q > E > W",
        abilities = listOf(
            ChampionAbility("P", "Demon Shade", "Passive", "None", listOf("Camouflage", "Heal"), "From level 5, gains permanent camouflage out of combat and regenerates low HP."),
            ChampionAbility("Q", "Hate Spike", "4s", "30 Mana", listOf("Spam AP", "Clear"), "Fires 2 lines of spikes dealing rapid magic damage; core jungle clear and burst skill."),
            ChampionAbility("W", "Allure", "14–10s", "60 Mana", listOf("Charm", "MR Shred"), "Curses a target for 5s. After 2.5s cooking, hitting them charms and shreds Magic Resist."),
            ChampionAbility("E", "Whiplash", "8s", "40 Mana", listOf("Dash", "% Max HP"), "Empowered from stealth to dash onto target and deal max-HP magic damage."),
            ChampionAbility("R", "Last Caress", "100–70s", "100 Mana", listOf("Execute", "Untargetable"), "Slashes enemies in front (massive bonus damage below 35% HP) and blinks safely backward.")
        ),
        combos = listOf(
            "Assassinate: W (cook 2.5s) -> Q -> E -> Q -> R escape",
            "Instant Delete (Fed): E -> Q -> Q -> R (skip W wait)",
            "Steal Objective: Flash over pit -> Smite + R execute simultaneously"
        ),
        laneTips = listOf(
            "Power-farm cleanly to Level 5 before forcing risky ganks — camouflage transforms your map pressure.",
            "Place Allure (W) from behind an overextended laner so they walk straight into you when retreating."
        ),
        strongAgainst = listOf("jinx", "caitlyn", "lux"),
        weakAgainst = listOf("lee_sin", "vi", "khazix"),
        bestSynergies = listOf("thresh", "camille", "orianna"),
        baseStats = ChampionBaseStats(590, 102, 60, 3, 37, 4, 34, 1, 0.68f, 2.0f, 345),
        standardBuild = ChampionBuildVariant(
            variantName = "Shadow One-Shot",
            contextTag = "Standard Meta",
            bootItemId = "boots_mana_stasis",
            coreItemIds = listOf("lich_bane", "infinity_orb", "rabadons_deathcap", "crown_shattered_queen", "horizon_focus"),
            keystone = "Electrocute",
            secondaryRunes = listOf("Sudden Impact", "Mark of the Weak", "Eyeball Collector"),
            spells = listOf("Flash", "Smite")
        ),
        antiTankBuild = ChampionBuildVariant(
            variantName = "MR Shred Assassin",
            contextTag = "Anti-Tank Meta",
            bootItemId = "boots_mana_stasis",
            coreItemIds = listOf("lich_bane", "liandrys_torment", "rabadons_deathcap", "infinity_orb", "crown_shattered_queen"),
            keystone = "First Strike",
            secondaryRunes = listOf("Giant Slayer", "Sudden Impact", "Eyeball Collector"),
            spells = listOf("Flash", "Smite")
        ),
        defensiveBuild = ChampionBuildVariant(
            variantName = "Spell-Shield Flanker",
            contextTag = "Anti-Burst Meta",
            bootItemId = "boots_mana_stasis",
            coreItemIds = listOf("crown_shattered_queen", "lich_bane", "infinity_orb", "rabadons_deathcap", "liandrys_torment"),
            keystone = "Electrocute",
            secondaryRunes = listOf("Sudden Impact", "Bone Plating", "Eyeball Collector"),
            spells = listOf("Flash", "Smite")
        ),
        engageScore = 5, frontlineScore = 2, burstScore = 10, scalingScore = 8, objectiveScore = 9
    ),
    Champion(
        id = "khazix",
        apiId = "Khazix",
        name = "Kha'Zix",
        title = "The Voidreaver",
        primaryLane = Lane.JUNGLE,
        roleClass = "AD Assassin",
        damageType = DamageType.PHYSICAL,
        baseTier = ChampionTier.S,
        difficulty = 2,
        isRanged = false,
        skillPriority = "Q > W > E",
        abilities = listOf(
            ChampionAbility("P", "Unseen Threat", "Passive", "None", listOf("Bonus Burst", "Slow"), "When unseen by enemies, next basic attack deals bonus magic damage and slows."),
            ChampionAbility("Q", "Taste Their Fear", "4s", "20 Mana", listOf("Isolation Burst"), "Slashes target; deals massively increased damage to isolated enemies away from allies."),
            ChampionAbility("W", "Void Spike", "9s", "55 Mana", listOf("Poke", "Heal"), "Fires exploding spikes that heal Kha'Zix at close range. Evolution fires 3 spikes with heavy slow."),
            ChampionAbility("E", "Leap", "18–12s", "50 Mana", listOf("Jump", "Reset"), "Leaps to target area. Evolution extends jump range and resets cooldown on champion takedowns."),
            ChampionAbility("R", "Void Assault", "85–60s", "100 Mana", listOf("Invisibility", "Speed"), "Enters invisibility twice for 1.25s, refreshing Unseen Threat and boosting movement speed.")
        ),
        combos = listOf(
            "Ambush: R -> AA (Passive) -> Q -> W -> R -> AA -> Q",
            "Double Jump: E -> mid-air Q kill -> E reset out",
            "Evolution Path: Q (dueling/objectives) -> E (resets) -> W (utility)"
        ),
        laneTips = listOf(
            "Look for isolated junglers at Scuttle Crab — isolated Q melts objectives and duelists alike.",
            "Enter teamfights late after enemy crowd control is spent to chain Leap (E) resets."
        ),
        strongAgainst = listOf("evelynn", "jinx", "ezreal"),
        weakAgainst = listOf("lee_sin", "vi", "thresh"),
        bestSynergies = listOf("ahri", "camille", "lux"),
        baseStats = ChampionBaseStats(610, 108, 64, 4, 38, 4, 38, 2, 0.69f, 2.3f, 355),
        standardBuild = ChampionBuildVariant(
            variantName = "Void Lethality Hunter",
            contextTag = "Standard Meta",
            bootItemId = "boots_gluttonous_gargoyle",
            coreItemIds = listOf("duskblade", "youmuus_ghostblade", "seryldas_grudge", "eclipse", "guardian_angel"),
            keystone = "First Strike",
            secondaryRunes = listOf("Sudden Impact", "Mark of the Weak", "Zombie Ward"),
            spells = listOf("Flash", "Smite")
        ),
        antiTankBuild = ChampionBuildVariant(
            variantName = "Armor-Piercing Predator",
            contextTag = "Anti-Tank Meta",
            bootItemId = "boots_steelcaps_stasis",
            coreItemIds = listOf("eclipse", "black_cleaver", "seryldas_grudge", "mortal_reminder", "guardian_angel"),
            keystone = "Conqueror",
            secondaryRunes = listOf("Giant Slayer", "Sudden Impact", "Eyeball Collector"),
            spells = listOf("Flash", "Smite")
        ),
        defensiveBuild = ChampionBuildVariant(
            variantName = "Bruiser Skirmisher",
            contextTag = "Anti-Burst Meta",
            bootItemId = "boots_mercs_quicksilver",
            coreItemIds = listOf("eclipse", "duskblade", "steraks_gage", "seryldas_grudge", "guardian_angel"),
            keystone = "Conqueror",
            secondaryRunes = listOf("Sudden Impact", "Bone Plating", "Eyeball Collector"),
            spells = listOf("Flash", "Smite")
        ),
        engageScore = 5, frontlineScore = 3, burstScore = 10, scalingScore = 7, objectiveScore = 9
    ),

    // ==================== MID LANE ====================
    Champion(
        id = "ahri",
        apiId = "Ahri",
        name = "Ahri",
        title = "The Nine-Tailed Fox",
        primaryLane = Lane.MID,
        roleClass = "Mage / Assassin",
        damageType = DamageType.MAGIC,
        baseTier = ChampionTier.S_PLUS,
        difficulty = 2,
        isRanged = true,
        skillPriority = "Q > W > E",
        abilities = listOf(
            ChampionAbility("P", "Essence Theft", "Passive", "None", listOf("Sustain", "Takedown Heal"), "Gains stacks on minion kills to heal; scoring a champion takedown triggers a large burst heal."),
            ChampionAbility("Q", "Orb of Deception", "7s", "65 Mana", listOf("Waveclear", "True Damage"), "Throws an orb dealing magic damage out and true damage on the return path."),
            ChampionAbility("W", "Fox-Fire", "9–5s", "30 Mana", listOf("Speed Boost", "Auto-Target"), "Gains burst movement speed and unleashes 3 homing fox-fires prioritizing charmed targets."),
            ChampionAbility("E", "Charm", "12s", "60 Mana", listOf("Hard CC", "Pick"), "Blows a kiss that charms the first enemy hit, forcing them to walk harmlessly toward Ahri."),
            ChampionAbility("R", "Spirit Rush", "95–65s", "100 Mana", listOf("3 Dashes", "Reset"), "Dashes up to 3 times firing essence bolts. Champion takedowns extend duration and add extra charges.")
        ),
        combos = listOf(
            "Classic Pick: R1 -> E (Charm) -> Q -> W -> R2 reposition -> R3",
            "Charm-Flash: E -> immediately Flash to cancel windup and surprise foes",
            "Lane Poke: AA -> W -> Q -> Electrocute proc"
        ),
        laneTips = listOf(
            "Shove Mid waves with Orb of Deception (Q) and roam with your Jungler whenever Spirit Rush (R) is up.",
            "Hold your final R dash to dodge enemy engage spells or reposition for return true-damage Q."
        ),
        strongAgainst = listOf("orianna", "lux", "jinx"),
        weakAgainst = listOf("yasuo", "zed", "vi"),
        bestSynergies = listOf("lee_sin", "vi", "thresh"),
        baseStats = ChampionBaseStats(570, 96, 54, 3, 30, 4, 34, 1, 0.67f, 1.8f, 340),
        standardBuild = ChampionBuildVariant(
            variantName = "Arcane Pick Mage",
            contextTag = "Standard Meta",
            bootItemId = "boots_mana_stasis",
            coreItemIds = listOf("ludens_echo", "horizon_focus", "rabadons_deathcap", "infinity_orb", "crown_shattered_queen"),
            keystone = "Electrocute",
            secondaryRunes = listOf("Sudden Impact", "Mark of the Weak", "Transcendence"),
            spells = listOf("Flash", "Ignite")
        ),
        antiTankBuild = ChampionBuildVariant(
            variantName = "Kite & Burn Mage",
            contextTag = "Anti-Tank Meta",
            bootItemId = "boots_mana_stasis",
            coreItemIds = listOf("ludens_echo", "liandrys_torment", "rabadons_deathcap", "horizon_focus", "infinity_orb"),
            keystone = "First Strike",
            secondaryRunes = listOf("Giant Slayer", "Transcendence", "Gathering Storm"),
            spells = listOf("Flash", "Ignite")
        ),
        defensiveBuild = ChampionBuildVariant(
            variantName = "Safe Roam Playmaker",
            contextTag = "Anti-Burst Meta",
            bootItemId = "boots_mana_stasis",
            coreItemIds = listOf("ludens_echo", "crown_shattered_queen", "horizon_focus", "rabadons_deathcap", "liandrys_torment"),
            keystone = "Electrocute",
            secondaryRunes = listOf("Bone Plating", "Transcendence", "Overgrowth"),
            spells = listOf("Flash", "Barrier")
        ),
        engageScore = 7, frontlineScore = 2, burstScore = 9, scalingScore = 7, objectiveScore = 6
    ),
    Champion(
        id = "yasuo",
        apiId = "Yasuo",
        name = "Yasuo",
        title = "The Unforgiven",
        primaryLane = Lane.MID,
        secondaryLanes = listOf(Lane.BARON),
        roleClass = "Skirmisher",
        damageType = DamageType.PHYSICAL,
        baseTier = ChampionTier.S,
        difficulty = 3,
        isRanged = false,
        skillPriority = "Q > E > W",
        abilities = listOf(
            ChampionAbility("P", "Way of the Wanderer", "Passive", "Flow", listOf("Double Crit", "Shield"), "Doubles Critical Strike chance from items and builds a Flow shield simply by moving."),
            ChampionAbility("Q", "Steel Tempest", "4–1.3s", "None", listOf("Tornado", "Knock-Up"), "Thrusts sword forward. After 2 hits, the 3rd cast hurls a whirlwind knocking enemies airborne."),
            ChampionAbility("W", "Wind Wall", "22–14s", "None", listOf("Projectile Block"), "Creates a drifting wall for 4s that blocks all enemy projectiles and skillshots."),
            ChampionAbility("E", "Sweeping Blade", "0.5s", "None", listOf("Minion Dash"), "Dashes rapidly through an enemy unit. Casting Q during E creates a circular slash."),
            ChampionAbility("R", "Last Breath", "70–30s", "None", listOf("Blink", "Armor Pen"), "Blinks to any airborne enemy champion, extending suspension and granting 50% bonus armor penetration.")
        ),
        combos = listOf(
            "Beyblade: E -> Q3 (spin) -> Flash onto backline -> AA -> R",
            "Airblade: Knock up -> E + Q on nearby minion -> immediately R",
            "Lane Trade: E minion -> AA -> Q -> E back out through wave"
        ),
        laneTips = listOf(
            "Always fight inside enemy minion waves — minions are your mobility highway to dodge skillshots.",
            "Draft allies with knock-ups (Lee Sin, Vi, Braum, Orianna) for effortless Last Breath (R) engages."
        ),
        strongAgainst = listOf("ahri", "lux", "caitlyn"),
        weakAgainst = listOf("darius", "garen", "vi"),
        bestSynergies = listOf("lee_sin", "vi", "braum"),
        baseStats = ChampionBaseStats(600, 108, 62, 4, 36, 4, 38, 2, 0.72f, 2.8f, 355),
        standardBuild = ChampionBuildVariant(
            variantName = "Tempest Crit Carry",
            contextTag = "Standard Core",
            bootItemId = "boots_berserker_qss",
            coreItemIds = listOf("blade_of_ruined_king", "infinity_edge", "bloodthirster", "mortal_reminder", "guardian_angel"),
            keystone = "Lethal Tempo",
            secondaryRunes = listOf("Brutal", "Last Stand", "Bone Plating"),
            spells = listOf("Flash", "Ignite")
        ),
        antiTankBuild = ChampionBuildVariant(
            variantName = "Armor-Break Duelist",
            contextTag = "Anti-Tank Meta",
            bootItemId = "boots_gluttonous_gargoyle",
            coreItemIds = listOf("blade_of_ruined_king", "mortal_reminder", "infinity_edge", "bloodthirster", "steraks_gage"),
            keystone = "Lethal Tempo",
            secondaryRunes = listOf("Giant Slayer", "Legend: Alacrity", "Perseverance"),
            spells = listOf("Flash", "Exhaust")
        ),
        defensiveBuild = ChampionBuildVariant(
            variantName = "Bruiser Windwalker",
            contextTag = "Anti-Burst Meta",
            bootItemId = "boots_steelcaps_stasis",
            coreItemIds = listOf("blade_of_ruined_king", "bloodthirster", "infinity_edge", "steraks_gage", "guardian_angel"),
            keystone = "Conqueror",
            secondaryRunes = listOf("Bone Plating", "Overgrowth", "Last Stand"),
            spells = listOf("Flash", "Exhaust")
        ),
        engageScore = 7, frontlineScore = 5, burstScore = 8, scalingScore = 9, objectiveScore = 7,
        hasKnockUp = true
    ),
    Champion(
        id = "zed",
        apiId = "Zed",
        name = "Zed",
        title = "The Master of Shadows",
        primaryLane = Lane.MID,
        secondaryLanes = listOf(Lane.JUNGLE),
        roleClass = "AD Assassin",
        damageType = DamageType.PHYSICAL,
        baseTier = ChampionTier.S,
        difficulty = 3,
        isRanged = false,
        skillPriority = "Q > E > W",
        abilities = listOf(
            ChampionAbility("P", "Contempt for the Weak", "10s / target", "None", listOf("Execute Passive"), "Attacks against targets below 50% HP deal bonus % max-HP magic damage."),
            ChampionAbility("Q", "Razor Shuriken", "6s", "75 Energy", listOf("Poke", "Multi-Hit"), "Zed and his shadows throw spinning shurikens; landing multiple melts squishy targets."),
            ChampionAbility("W", "Living Shadow", "20–14s", "40 Energy", listOf("Shadow Clone", "Blink"), "Projects a shadow that mimics Q and E; recast to swap positions with the shadow."),
            ChampionAbility("E", "Shadow Slash", "5–3s", "50 Energy", listOf("AoE", "Slow"), "Slashes nearby enemies; shadow slashes slow enemies and reduce Living Shadow cooldown."),
            ChampionAbility("R", "Death Mark", "90–60s", "None", listOf("Untargetable", "Delayed Pop"), "Becomes untargetable, dashes behind target, and marks them to detonate for stored damage.")
        ),
        combos = listOf(
            "Lane Poke: W -> E (slow) -> double Q (Electrocute)",
            "Triple Shuriken Kill: R -> W behind enemy -> E -> Q -> swap W/R to escape",
            "Safe Dive: Place W outside tower -> R target -> E -> Q -> W back out"
        ),
        laneTips = listOf(
            "Play patiently until Level 3 — W-E-Q gives safe poke and wave control against ranged mages.",
            "Always keep track of your R shadow return location to juke skillshots after executing a carry."
        ),
        strongAgainst = listOf("ahri", "orianna", "lux"),
        weakAgainst = listOf("garen", "vi", "darius"),
        bestSynergies = listOf("evelynn", "thresh", "nami"),
        baseStats = ChampionBaseStats(610, 106, 63, 4, 37, 4, 38, 2, 0.69f, 2.2f, 355),
        standardBuild = ChampionBuildVariant(
            variantName = "Shadow Lethality",
            contextTag = "Standard Meta",
            bootItemId = "boots_ionian_protobelt",
            coreItemIds = listOf("youmuus_ghostblade", "duskblade", "seryldas_grudge", "eclipse", "guardian_angel"),
            keystone = "Electrocute",
            secondaryRunes = listOf("Sudden Impact", "Mark of the Weak", "Transcendence"),
            spells = listOf("Flash", "Ignite")
        ),
        antiTankBuild = ChampionBuildVariant(
            variantName = "Shadow Caster Shred",
            contextTag = "Anti-Tank Meta",
            bootItemId = "boots_ionian_protobelt",
            coreItemIds = listOf("eclipse", "black_cleaver", "seryldas_grudge", "mortal_reminder", "guardian_angel"),
            keystone = "First Strike",
            secondaryRunes = listOf("Giant Slayer", "Transcendence", "Scorch"),
            spells = listOf("Flash", "Ignite")
        ),
        defensiveBuild = ChampionBuildVariant(
            variantName = "Safe Outplay Assassin",
            contextTag = "Anti-Burst Meta",
            bootItemId = "boots_steelcaps_stasis",
            coreItemIds = listOf("eclipse", "youmuus_ghostblade", "seryldas_grudge", "steraks_gage", "guardian_angel"),
            keystone = "Electrocute",
            secondaryRunes = listOf("Sudden Impact", "Bone Plating", "Transcendence"),
            spells = listOf("Flash", "Ignite")
        ),
        engageScore = 4, frontlineScore = 2, burstScore = 10, scalingScore = 7, objectiveScore = 6
    ),
    Champion(
        id = "orianna",
        apiId = "Orianna",
        name = "Orianna",
        title = "The Lady of Clockwork",
        primaryLane = Lane.MID,
        secondaryLanes = listOf(Lane.SUPPORT),
        roleClass = "Control Mage",
        damageType = DamageType.MAGIC,
        baseTier = ChampionTier.S,
        difficulty = 2,
        isRanged = true,
        skillPriority = "Q > W > E",
        abilities = listOf(
            ChampionAbility("P", "Clockwork Windup", "Passive", "None", listOf("On-Hit AP"), "Basic attacks deal bonus magic damage that ramps up on consecutive strikes against the same target."),
            ChampionAbility("Q", "Command: Attack", "6–3s", "35 Mana", listOf("Ball Zone", "Poke"), "Sends the Ball to target location, damaging enemies along its path and granting vision."),
            ChampionAbility("W", "Command: Dissonance", "7s", "70 Mana", listOf("AoE Burst", "Speed/Slow"), "Emits an electric pulse damaging enemies, slowing foes, and speeding up allies."),
            ChampionAbility("E", "Command: Protect", "9s", "60 Mana", listOf("Ally Shield", "Resists"), "Attaches the Ball to an ally, shielding them and granting bonus Armor and Magic Resist."),
            ChampionAbility("R", "Command: Shockwave", "85–60s", "100 Mana", listOf("AoE Knock-Up", "Teamfight"), "Pulls all nearby enemies violently toward the Ball after a short delay, dealing massive magic damage.")
        ),
        combos = listOf(
            "Ball Delivery: E onto diving ally (Lee Sin/Camille/Vi) -> R -> W -> Q",
            "Lane Harass: Q -> W -> AA -> E back for shield",
            "Zone Control: Leave Ball inside choke points at Dragon/Baron to deny entry"
        ),
        laneTips = listOf(
            "Position your Ball behind enemy caster minions to deny CS without spending extra mana.",
            "Pair with diving junglers or Baron laners for guaranteed multi-person Shockwave combos."
        ),
        strongAgainst = listOf("darius", "lux", "jinx"),
        weakAgainst = listOf("zed", "ahri", "khazix"),
        bestSynergies = listOf("yasuo", "lee_sin", "camille"),
        baseStats = ChampionBaseStats(560, 94, 52, 3, 28, 4, 34, 1, 0.67f, 1.8f, 335),
        standardBuild = ChampionBuildVariant(
            variantName = "Clockwork Control",
            contextTag = "Standard Meta",
            bootItemId = "boots_mana_stasis",
            coreItemIds = listOf("ludens_echo", "horizon_focus", "rabadons_deathcap", "infinity_orb", "crown_shattered_queen"),
            keystone = "Phase Rush",
            secondaryRunes = listOf("Gathering Storm", "Transcendence", "Sweet Tooth"),
            spells = listOf("Flash", "Barrier")
        ),
        antiTankBuild = ChampionBuildVariant(
            variantName = "Sustained Burn Control",
            contextTag = "Anti-Tank Meta",
            bootItemId = "boots_mana_stasis",
            coreItemIds = listOf("ludens_echo", "liandrys_torment", "rabadons_deathcap", "horizon_focus", "crown_shattered_queen"),
            keystone = "Aery",
            secondaryRunes = listOf("Giant Slayer", "Gathering Storm", "Transcendence"),
            spells = listOf("Flash", "Ghost")
        ),
        defensiveBuild = ChampionBuildVariant(
            variantName = "Anti-Assassin Safeguard",
            contextTag = "Anti-Burst Meta",
            bootItemId = "boots_mana_stasis",
            coreItemIds = listOf("crown_shattered_queen", "ludens_echo", "rabadons_deathcap", "horizon_focus", "liandrys_torment"),
            keystone = "Phase Rush",
            secondaryRunes = listOf("Bone Plating", "Transcendence", "Overgrowth"),
            spells = listOf("Flash", "Exhaust")
        ),
        engageScore = 8, frontlineScore = 3, burstScore = 8, scalingScore = 9, objectiveScore = 8,
        hasKnockUp = true
    )
)
