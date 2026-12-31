package com.example.data

import com.example.model.ItemCategory
import com.example.model.ItemStats
import com.example.model.RiftItem

object ItemCatalog {
    val allItems: List<RiftItem> = listOf(
        // PHYSICAL ITEMS
        RiftItem(
            id = "trinity_force",
            name = "Trinity Force",
            shortCode = "TF",
            category = ItemCategory.PHYSICAL,
            goldCost = 3333,
            stats = ItemStats(attackDamage = 30, health = 250, attackSpeedPercent = 30, abilityHaste = 25),
            passiveName = "Spellblade & Valor",
            passiveDescription = "After casting an ability, your next attack deals 200% base AD bonus physical damage and grants 20 movement speed on hit.",
            tags = listOf("Fighter", "Sheen", "Burst")
        ),
        RiftItem(
            id = "black_cleaver",
            name = "Black Cleaver",
            shortCode = "BC",
            category = ItemCategory.PHYSICAL,
            goldCost = 3000,
            stats = ItemStats(attackDamage = 40, health = 350, abilityHaste = 20),
            passiveName = "Sunder",
            passiveDescription = "Dealing physical damage shreds 4% armor per stack (up to 24% armor reduction) and grants bonus movement speed.",
            tags = listOf("Anti-Tank", "Bruiser", "Shred")
        ),
        RiftItem(
            id = "divine_sunderer",
            name = "Divine Sunderer",
            shortCode = "DS",
            category = ItemCategory.PHYSICAL,
            goldCost = 3450,
            stats = ItemStats(attackDamage = 30, health = 425, abilityHaste = 25),
            passiveName = "Spellblade",
            passiveDescription = "After using an ability, your next attack deals 10% target max HP bonus physical damage and heals you.",
            tags = listOf("Anti-Tank", "Sustain", "Sheen")
        ),
        RiftItem(
            id = "blade_of_ruined_king",
            name = "Blade of the Ruined King",
            shortCode = "BOTRK",
            category = ItemCategory.PHYSICAL,
            goldCost = 3000,
            stats = ItemStats(attackDamage = 20, attackSpeedPercent = 35, vampPercent = 10),
            passiveName = "Ruined Strikes",
            passiveDescription = "Attacks deal 6%–9% of target's current HP as bonus physical damage; 3 hits siphon movement speed.",
            tags = listOf("Anti-Tank", "On-Hit", "Sustain")
        ),
        RiftItem(
            id = "infinity_edge",
            name = "Infinity Edge",
            shortCode = "IE",
            category = ItemCategory.PHYSICAL,
            goldCost = 3400,
            stats = ItemStats(attackDamage = 55, critRatePercent = 25),
            passiveName = "Infinity",
            passiveDescription = "Critical strikes deal 205% damage instead of 175%, massively amplifying marksman and melee crit scaling.",
            tags = listOf("Crit", "Carry", "Scaling")
        ),
        RiftItem(
            id = "bloodthirster",
            name = "Bloodthirster",
            shortCode = "BT",
            category = ItemCategory.PHYSICAL,
            goldCost = 3300,
            stats = ItemStats(attackDamage = 50, critRatePercent = 25, vampPercent = 15, attackSpeedPercent = 10),
            passiveName = "Bloodsworn",
            passiveDescription = "Grants extra Attack Damage and Attack Speed while above 50% HP, pairing high crit with sustained lifesteal.",
            tags = listOf("Crit", "Sustain", "Carry")
        ),
        RiftItem(
            id = "magnetic_blaster",
            name = "Magnetic Blaster",
            shortCode = "MB",
            category = ItemCategory.PHYSICAL,
            goldCost = 2900,
            stats = ItemStats(attackSpeedPercent = 35, critRatePercent = 25, moveSpeed = 15),
            passiveName = "Energized",
            passiveDescription = "Energized attacks gain +125 bonus range and chain lightning magic damage across nearby targets.",
            tags = listOf("Crit", "Range", "Poke")
        ),
        RiftItem(
            id = "mortal_reminder",
            name = "Mortal Reminder",
            shortCode = "MR",
            category = ItemCategory.PHYSICAL,
            goldCost = 3000,
            stats = ItemStats(attackDamage = 35, critRatePercent = 25, armorPenPercent = 33),
            passiveName = "Sepsis",
            passiveDescription = "Physical damage applies 50% Grievous Wounds for 3s while slicing through heavy armor frontlines.",
            tags = listOf("Anti-Heal", "Anti-Tank", "Armor Pen")
        ),
        RiftItem(
            id = "youmuus_ghostblade",
            name = "Youmuu's Ghostblade",
            shortCode = "YG",
            category = ItemCategory.PHYSICAL,
            goldCost = 3000,
            stats = ItemStats(attackDamage = 55, abilityHaste = 15, flatArmorPen = 15, moveSpeed = 20),
            passiveName = "Momentum",
            passiveDescription = "Moving builds Momentum stacks for bonus roaming speed and grants 25% attack speed burst on first strike.",
            tags = listOf("Assassin", "Lethality", "Roam")
        ),
        RiftItem(
            id = "duskblade",
            name = "Duskblade of Draktharr",
            shortCode = "DB",
            category = ItemCategory.PHYSICAL,
            goldCost = 3000,
            stats = ItemStats(attackDamage = 55, abilityHaste = 15, flatArmorPen = 18),
            passiveName = "Nightstalker",
            passiveDescription = "Being unseen empowers your next attack to deal bonus physical damage and slow the target by 99% briefly.",
            tags = listOf("Assassin", "Lethality", "Burst")
        ),
        RiftItem(
            id = "seryldas_grudge",
            name = "Serylda's Grudge",
            shortCode = "SG",
            category = ItemCategory.PHYSICAL,
            goldCost = 3100,
            stats = ItemStats(attackDamage = 40, abilityHaste = 15, armorPenPercent = 30),
            passiveName = "Bitter Cold",
            passiveDescription = "Damaging abilities slow affected enemies by 30% for 1s, letting casters and assassins kite tanks.",
            tags = listOf("Anti-Tank", "Slow", "Armor Pen")
        ),
        RiftItem(
            id = "collector",
            name = "The Collector",
            shortCode = "COL",
            category = ItemCategory.PHYSICAL,
            goldCost = 2900,
            stats = ItemStats(attackDamage = 45, critRatePercent = 25, flatArmorPen = 12),
            passiveName = "Death and Taxes",
            passiveDescription = "Dealing damage that leaves an enemy below 5% HP executes them immediately and grants +25 bonus gold.",
            tags = listOf("Snowball", "Crit", "Execute")
        ),
        RiftItem(
            id = "manamune",
            name = "Muramana",
            shortCode = "MM",
            category = ItemCategory.PHYSICAL,
            goldCost = 2800,
            stats = ItemStats(attackDamage = 55, abilityHaste = 20),
            passiveName = "Shock",
            passiveDescription = "Attacks and single-target abilities consume current mana to deal heavy bonus physical damage on hit.",
            tags = listOf("Scaling", "Poke", "Caster")
        ),
        RiftItem(
            id = "eclipse",
            name = "Eclipse",
            shortCode = "ECL",
            category = ItemCategory.PHYSICAL,
            goldCost = 2900,
            stats = ItemStats(attackDamage = 55, abilityHaste = 20),
            passiveName = "Ever Rising Moon",
            passiveDescription = "Hitting a champion with 2 separate attacks/abilities deals 6% max HP physical damage and grants a short shield.",
            tags = listOf("Duelist", "Burst", "Shield")
        ),

        // MAGIC ITEMS
        RiftItem(
            id = "ludens_echo",
            name = "Luden's Echo",
            shortCode = "LE",
            category = ItemCategory.MAGIC,
            goldCost = 3000,
            stats = ItemStats(abilityPower = 85, abilityHaste = 20),
            passiveName = "Discordic Echo",
            passiveDescription = "Moving and casting charges Echo; at 100 stacks your next ability splashes bonus magic damage to 4 targets.",
            tags = listOf("Burst", "Waveclear", "Poke")
        ),
        RiftItem(
            id = "rabadons_deathcap",
            name = "Rabadon's Deathcap",
            shortCode = "RDC",
            category = ItemCategory.MAGIC,
            goldCost = 3400,
            stats = ItemStats(abilityPower = 110, magicPenPercent = 7),
            passiveName = "Overkill",
            passiveDescription = "Amplifies your total Ability Power by 20%–45% (scales with level) for unmatched late-game spell power.",
            tags = listOf("Scaling", "Burst", "Core AP")
        ),
        RiftItem(
            id = "infinity_orb",
            name = "Infinity Orb",
            shortCode = "IO",
            category = ItemCategory.MAGIC,
            goldCost = 2900,
            stats = ItemStats(abilityPower = 85, magicPenPercent = 7, moveSpeed = 15),
            passiveName = "Inevitable Demise",
            passiveDescription = "Abilities and empowered attacks critically strike for 20% bonus magic damage against targets below 35% HP.",
            tags = listOf("Execute", "Assassin AP", "Burst")
        ),
        RiftItem(
            id = "liandrys_torment",
            name = "Liandry's Torment",
            shortCode = "LT",
            category = ItemCategory.MAGIC,
            goldCost = 3000,
            stats = ItemStats(abilityPower = 75, health = 250, magicPenPercent = 7),
            passiveName = "Torment",
            passiveDescription = "Ability damage burns enemies for max-HP magic damage over 3 seconds, melting high-health tanks and bruisers.",
            tags = listOf("Anti-Tank", "Burn", "DPS")
        ),
        RiftItem(
            id = "crown_shattered_queen",
            name = "Crown of the Shattered Queen",
            shortCode = "CSQ",
            category = ItemCategory.MAGIC,
            goldCost = 3000,
            stats = ItemStats(abilityPower = 70, abilityHaste = 20, magicPenPercent = 7),
            passiveName = "Safeguard",
            passiveDescription = "Grants a spell shield that blocks the next enemy ability and reduces incoming damage by 50% for 1s afterward.",
            tags = listOf("Anti-Burst", "Safety", "AP")
        ),
        RiftItem(
            id = "horizon_focus",
            name = "Horizon Focus",
            shortCode = "HF",
            category = ItemCategory.MAGIC,
            goldCost = 2800,
            stats = ItemStats(abilityPower = 90, health = 150, abilityHaste = 20),
            passiveName = "Hypershot",
            passiveDescription = "Long-range abilities or immobilizing crowd control mark targets, triggering explosive bonus magic damage.",
            tags = listOf("Poke", "Control", "CC")
        ),
        RiftItem(
            id = "lich_bane",
            name = "Lich Bane",
            shortCode = "LB",
            category = ItemCategory.MAGIC,
            goldCost = 2950,
            stats = ItemStats(abilityPower = 80, abilityHaste = 15, magicPenPercent = 7, moveSpeed = 15),
            passiveName = "Spellblade",
            passiveDescription = "Casting an ability empowers your next basic attack to deal heavy AP-scaling magic damage.",
            tags = listOf("Assassin AP", "Burst", "Sheen")
        ),
        RiftItem(
            id = "harmonic_echo",
            name = "Harmonic Echo",
            shortCode = "HE",
            category = ItemCategory.MAGIC,
            goldCost = 2700,
            stats = ItemStats(abilityPower = 55, abilityHaste = 20),
            passiveName = "Harmonic Echo",
            passiveDescription = "Moving and casting builds Harmony; your next heal or shield bounces bonus healing to up to 3 nearby allies.",
            tags = listOf("Enchanter", "Heal", "Support")
        ),
        RiftItem(
            id = "ardent_censer",
            name = "Ardent Censer",
            shortCode = "AC",
            category = ItemCategory.MAGIC,
            goldCost = 2600,
            stats = ItemStats(abilityPower = 55, health = 250, abilityHaste = 10, moveSpeed = 10),
            passiveName = "Ardent",
            passiveDescription = "Healing or shielding an ally grants both of you 10%–30% Attack Speed and bonus on-hit magic damage.",
            tags = listOf("Enchanter", "Carry Buff", "Support")
        ),

        // DEFENSE ITEMS
        RiftItem(
            id = "steraks_gage",
            name = "Sterak's Gage",
            shortCode = "STG",
            category = ItemCategory.DEFENSE,
            goldCost = 3000,
            stats = ItemStats(attackDamage = 45, health = 400),
            passiveName = "Lifeline",
            passiveDescription = "Taking damage that drops you below 35% HP triggers a massive decaying shield and tenacity boost.",
            tags = listOf("Bruiser", "Anti-Burst", "Shield")
        ),
        RiftItem(
            id = "guardian_angel",
            name = "Guardian Angel",
            shortCode = "GA",
            category = ItemCategory.DEFENSE,
            goldCost = 3400,
            stats = ItemStats(attackDamage = 40, armor = 40),
            passiveName = "Resurrect",
            passiveDescription = "Upon taking lethal damage, enter stasis for 4 seconds and revive with 50% base HP and 30% max mana.",
            tags = listOf("Revive", "Anti-Burst", "Late Game")
        ),
        RiftItem(
            id = "heartsteel",
            name = "Heartsteel",
            shortCode = "HS",
            category = ItemCategory.DEFENSE,
            goldCost = 2800,
            stats = ItemStats(health = 700, abilityHaste = 20),
            passiveName = "Colossal Consumption",
            passiveDescription = "Charge a powerful attack near enemy champions to deal bonus physical damage and permanently gain max HP.",
            tags = listOf("Tank", "Scaling", "Frontline")
        ),
        RiftItem(
            id = "dead_mans_plate",
            name = "Dead Man's Plate",
            shortCode = "DMP",
            category = ItemCategory.DEFENSE,
            goldCost = 2800,
            stats = ItemStats(health = 250, armor = 50, moveSpeed = 25),
            passiveName = "Momentum",
            passiveDescription = "Build movement speed while roaming; melee attacks discharge Momentum to slow targets by 50%.",
            tags = listOf("Engage", "Roam", "Armor")
        ),
        RiftItem(
            id = "thornmail",
            name = "Thornmail",
            shortCode = "TM",
            category = ItemCategory.DEFENSE,
            goldCost = 2700,
            stats = ItemStats(health = 200, armor = 75),
            passiveName = "Thorns",
            passiveDescription = "Reflects magic damage to attackers and inflicts 60% Grievous Wounds when struck or when immobilizing foes.",
            tags = listOf("Anti-Heal", "Anti-AD", "Tank")
        ),
        RiftItem(
            id = "spirit_visage",
            name = "Spirit Visage",
            shortCode = "SV",
            category = ItemCategory.DEFENSE,
            goldCost = 2800,
            stats = ItemStats(health = 350, magicResist = 50, abilityHaste = 20),
            passiveName = "Blessed",
            passiveDescription = "Increases all incoming healing, regeneration, and shields on yourself by 30%.",
            tags = listOf("Anti-AP", "Sustain", "Tank")
        ),
        RiftItem(
            id = "zekes_convergence",
            name = "Zeke's Convergence",
            shortCode = "ZC",
            category = ItemCategory.DEFENSE,
            goldCost = 2700,
            stats = ItemStats(health = 350, armor = 40, magicResist = 40, abilityHaste = 10),
            passiveName = "Harbinger",
            passiveDescription = "Casting your Ultimate surrounds you in a frost storm that slows enemies and empowers your ally's attacks.",
            tags = listOf("Engage Support", "Aura", "Tank")
        ),
        RiftItem(
            id = "protector_vow",
            name = "Protector's Vow",
            shortCode = "PV",
            category = ItemCategory.DEFENSE,
            goldCost = 2700,
            stats = ItemStats(health = 350, armor = 40, abilityHaste = 10),
            passiveName = "Protector",
            passiveDescription = "When you or a nearby ally take champion damage, grant both of you a shield and bonus movement speed.",
            tags = listOf("Peel", "Support", "Shield")
        ),

        // BOOTS & ENCHANTS
        RiftItem(
            id = "boots_steelcaps_stasis",
            name = "Plated Steelcaps · Stasis",
            shortCode = "ST-Z",
            category = ItemCategory.BOOTS,
            goldCost = 2400,
            isBoot = true,
            stats = ItemStats(armor = 35, health = 150, moveSpeed = 45),
            passiveName = "Block & Stasis Enchant",
            passiveDescription = "Reduces physical damage taken by 10%. Active: Become invulnerable and untargetable for 2.5s.",
            tags = listOf("Anti-AD", "Stasis", "Boots")
        ),
        RiftItem(
            id = "boots_mercs_quicksilver",
            name = "Mercury's Treads · QSS",
            shortCode = "MT-Q",
            category = ItemCategory.BOOTS,
            goldCost = 2200,
            isBoot = true,
            stats = ItemStats(magicResist = 35, health = 150, moveSpeed = 45),
            passiveName = "Dissolve & Quicksilver",
            passiveDescription = "Reduces magic damage by 12%. Active: Immediately cleanses crowd control and grants brief immunity.",
            tags = listOf("Anti-CC", "Anti-AP", "Boots")
        ),
        RiftItem(
            id = "boots_gluttonous_gargoyle",
            name = "Gluttonous Greaves · Gargoyle",
            shortCode = "GG-G",
            category = ItemCategory.BOOTS,
            goldCost = 1900,
            isBoot = true,
            stats = ItemStats(attackDamage = 30, vampPercent = 7, moveSpeed = 45),
            passiveName = "Omnivamp & Stoneplate",
            passiveDescription = "7% Omnivamp. Active: Gain a massive decaying shield scaled by nearby enemy champions.",
            tags = listOf("Fighter", "Sustain", "Shield")
        ),
        RiftItem(
            id = "boots_berserker_qss",
            name = "Berserker's Greaves · QSS",
            shortCode = "BG-Q",
            category = ItemCategory.BOOTS,
            goldCost = 2200,
            isBoot = true,
            stats = ItemStats(attackDamage = 18, attackSpeedPercent = 30, moveSpeed = 45),
            passiveName = "Marksman Tempo & Cleanse",
            passiveDescription = "High attack speed spike for Dragon lane carries. Active: Removes crowd control instantly.",
            tags = listOf("ADC", "Attack Speed", "Cleanse")
        ),
        RiftItem(
            id = "boots_mana_stasis",
            name = "Boots of Mana · Stasis",
            shortCode = "BM-Z",
            category = ItemCategory.BOOTS,
            goldCost = 2400,
            isBoot = true,
            stats = ItemStats(abilityPower = 55, magicPenPercent = 8, moveSpeed = 45),
            passiveName = "Arcane Surge & Stasis",
            passiveDescription = "Grants flat AP, mana regen, and magic penetration. Active: 2.5s golden stasis invulnerability.",
            tags = listOf("Mage", "AP", "Stasis")
        ),
        RiftItem(
            id = "boots_ionian_locket",
            name = "Ionian Boots · Locket",
            shortCode = "IB-L",
            category = ItemCategory.BOOTS,
            goldCost = 1900,
            isBoot = true,
            stats = ItemStats(health = 150, abilityHaste = 30, moveSpeed = 45),
            passiveName = "Lucidity & Locket Shield",
            passiveDescription = "Reduces spell cooldowns significantly. Active: Shields all nearby allies against burst damage.",
            tags = listOf("Support", "Haste", "Team Shield")
        ),
        RiftItem(
            id = "boots_ionian_protobelt",
            name = "Ionian Boots · Protobelt",
            shortCode = "IB-P",
            category = ItemCategory.BOOTS,
            goldCost = 1900,
            isBoot = true,
            stats = ItemStats(health = 150, abilityHaste = 30, moveSpeed = 45),
            passiveName = "Lucidity & Rocket Dash",
            passiveDescription = "Reduces spell & summoner cooldowns. Active: Dash forward firing a cone of arcane bolts.",
            tags = listOf("Engage", "Mobility", "Boots")
        )
    )

    val byId: Map<String, RiftItem> = allItems.associateBy { it.id }

    fun findById(id: String?): RiftItem? = if (id == null) null else byId[id]
}
