package com.example.data

import com.example.data.ArchetypeTemplate.*
import com.example.model.Champion
import com.example.model.ChampionTier.*
import com.example.model.Lane.*
import com.example.model.ReleaseStatus.*

/**
 * Complete catalog of all remaining Live Wild Rift champions (through Patch 7.3i),
 * complementing the 20 deep-profile champions in ChampionCatalogCore & ChampionCatalogBotSide.
 */
internal val expandedLiveChampions: List<Champion> by lazy {
    liveRosterSeeds.map { ChampionBlueprintFactory.buildChampion(it) }
}

private val liveRosterSeeds: List<ChampionRosterSeed> = listOf(
    // A
    ChampionRosterSeed("aatrox", "Aatrox", "Aatrox", "The Darkin Blade", BARON, listOf(JUNGLE), BRUISER_AD, "Juggernaut", S_PLUS, 2, false, true, signatureKitHint = "Three-stage sweet-spot Darkin Blade knock-ups with massive drain-tank healing during World Ender."),
    ChampionRosterSeed("akali", "Akali", "Akali", "The Rogue Assassin", MID, listOf(BARON), ASSASSIN_AP, "AP Assassin", S, 3, false, false, signatureKitHint = "Twilight Shroud stealth outplays paired with high-mobility Shuriken Flip and Perfect Execution burst."),
    ChampionRosterSeed("akshan", "Akshan", "Akshan", "The Rogue Sentinel", MID, listOf(DRAGON, BARON), CRIT_MARKSMAN, "Marksman Assassin", S, 3, true, false, signatureKitHint = "Heroic Swing grapples across walls while Scoundrel takedowns revive fallen allies."),
    ChampionRosterSeed("alistar", "Alistar", "Alistar", "The Minotaur", SUPPORT, emptyList(), TANK_SUPPORT, "Engage Tank", S, 1, false, true, signatureKitHint = "Headbutt + Pulverize knock-up engage paired with Unbreakable Will damage reduction."),
    ChampionRosterSeed("ambessa", "Ambessa", "Ambessa", "Matriarch of War", BARON, listOf(JUNGLE), BRUISER_AD, "Diver / Skirmisher", S_PLUS, 3, false, false, NEW_RELEASE, "Recent Release — Dominant high-mobility Baron bruiser", "Dashes after every ability cast via Drakehound's Step, chaining energy-refunded strikes and backline dives."),
    ChampionRosterSeed("amumu", "Amumu", "Amumu", "The Sad Mummy", JUNGLE, listOf(SUPPORT), TANK_VANGUARD, "Vanguard Tank", S, 1, false, false, signatureKitHint = "Double Bandage Toss engages into team-wide Curse of the Sad Mummy stun lockdown."),
    ChampionRosterSeed("annie", "Annie", "Annie", "The Dark Child", MID, listOf(SUPPORT), BURST_MAGE, "Burst Mage", A, 1, true, false, signatureKitHint = "Pyromania stuns paired with instant Tibbers AoE burst and enraged bear dive."),
    ChampionRosterSeed("ashe", "Ashe", "Ashe", "The Frost Archer", DRAGON, listOf(SUPPORT), CRIT_MARKSMAN, "Utility Marksman", S, 1, true, false, signatureKitHint = "Perma-slowing Frost Shot kiting and steerable global Enchanted Crystal Arrow picks."),
    ChampionRosterSeed("aurelionsol", "AurelionSol", "Aurelion Sol", "The Star Forger", MID, emptyList(), CONTROL_MAGE, "Scaling Battlemage", S, 2, true, true, signatureKitHint = "Infinite Stardust scaling empowers Breath of Light and map-wide Skies Descend shockwaves."),
    ChampionRosterSeed("aurora", "Aurora", "Aurora", "The Witch Between Worlds", MID, listOf(BARON), ASSASSIN_AP, "Skirmish Mage", S_PLUS, 2, true, false, NEW_RELEASE, "Recent Release — High-tempo spirit realm mage", "Hops through the spirit realm with Between Worlds traps and rapid 3-hit Spirit Abjuration bursts."),

    // B
    ChampionRosterSeed("bard", "Bard", "Bard", "The Wandering Caretaker", SUPPORT, emptyList(), ENCHANTER_SUPPORT, "Roam Playmaker", S, 3, true, false, NEW_RELEASE, "Recent Release — Global chime roaming playmaker", "Collects Chimes to empower Meeps, opens Magical Journey wall portals, and catches teams with Tempered Fate."),
    ChampionRosterSeed("blitzcrank", "Blitzcrank", "Blitzcrank", "The Great Steam Golem", SUPPORT, emptyList(), TANK_SUPPORT, "Hook Catcher", S, 1, false, true, signatureKitHint = "Rocket Grab pulls priority targets directly into Power Fist knock-up and Static Field silence."),
    ChampionRosterSeed("brand", "Brand", "Brand", "The Burning Vengeance", SUPPORT, listOf(MID), MAGE_SUPPORT, "AoE Burn Mage", S, 1, true, false, signatureKitHint = "Three-stack Blaze detonations and bouncing Pyroclasm melt clustered teamfights."),

    // C
    ChampionRosterSeed("chogath", "Chogath", "Cho'Gath", "The Terror of the Void", BARON, listOf(JUNGLE), TANK_VANGUARD, "Colossal Tank", S, 1, false, true, NEW_RELEASE, "Recent Release — Infinite HP Feast colossus", "Rupture AoE knock-up, Feral Scream silence, and true-damage Feast objective executes that permanently grow max HP."),
    ChampionRosterSeed("corki", "Corki", "Corki", "The Daring Bombardier", MID, listOf(DRAGON), POKE_MARKSMAN, "Hybrid Marksman", A, 2, true, false, signatureKitHint = "Package roams and rapid Missile Barrage + Sheen poke shred squishies and objectives."),

    // D
    ChampionRosterSeed("diana", "Diana", "Diana", "Scorn of the Moon", JUNGLE, listOf(MID), ASSASSIN_AP, "AP Diver", S_PLUS, 2, false, true, signatureKitHint = "Moonlight dash resets into massive multi-champion Moonfall pull and detonation."),
    ChampionRosterSeed("drmundo", "DrMundo", "Dr. Mundo", "The Madman of Zaun", BARON, listOf(JUNGLE), TANK_VANGUARD, "Juggernaut Tank", S, 1, false, false, signatureKitHint = "CC-immune canister passive and massive Maximum Dosage regeneration make Mundo an unstoppable frontline."),
    ChampionRosterSeed("draven", "Draven", "Draven", "The Glorious Executioner", DRAGON, emptyList(), CRIT_MARKSMAN, "Snowball Marksman", S, 3, true, false, signatureKitHint = "Spinning Axe catching yields unmatched early lane damage and League of Draven cash-in snowballs."),

    // E
    ChampionRosterSeed("ekko", "Ekko", "Ekko", "The Boy Who Shattered Time", JUNGLE, listOf(MID), ASSASSIN_AP, "AP Skirmisher", S, 3, false, false, signatureKitHint = "3-hit Z-Drive bursts, Parallel Convergence AoE stuns, and Chronobreak time-rewind resets."),

    // F
    ChampionRosterSeed("fiddlesticks", "Fiddlesticks", "Fiddlesticks", "The Ancient Fear", JUNGLE, emptyList(), BATTLE_MAGE, "Ambush Mage", S, 2, true, false, signatureKitHint = "Unseen Crowstorm ambushes fear entire enemy teams from fog of war with heavy AoE drain."),
    ChampionRosterSeed("fizz", "Fizz", "Fizz", "The Tidal Trickster", MID, listOf(JUNGLE), ASSASSIN_AP, "AP Assassin", S, 2, false, true, signatureKitHint = "Playful/Trickster untargetability dodges key ultimates while Chum the Waters locks down carries."),

    // G
    ChampionRosterSeed("galio", "Galio", "Galio", "The Colossus", MID, listOf(SUPPORT), TANK_VANGUARD, "Anti-Magic Warden", S, 2, false, true, signatureKitHint = "AoE Shield of Durand taunt, Justice Punch knock-up, and semi-global Hero's Entrance saves."),
    ChampionRosterSeed("gnar", "Gnar", "Gnar", "The Missing Link", BARON, emptyList(), BRUISER_AD, "Transform Fighter", S, 3, true, true, NEW_RELEASE, "Recent Release — Dual-form Baron lane bully", "Kites bruisers in Mini Gnar before transforming into Mega Gnar for game-winning wall-slam ultimates."),
    ChampionRosterSeed("gragas", "Gragas", "Gragas", "The Rabble Rouser", JUNGLE, listOf(BARON, MID), BATTLE_MAGE, "Disruptor Bruiser", S, 2, false, true, signatureKitHint = "Body Slam knock-up and Explosive Cask displacement split enemy carries right into your team."),
    ChampionRosterSeed("graves", "Graves", "Graves", "The Outlaw", JUNGLE, listOf(BARON), CRIT_MARKSMAN, "Skirmish Marksman", S, 2, true, false, signatureKitHint = "Shotgun shells, True Grit armor stacking, and Smoke Screen vision denial dominate jungle invades."),
    ChampionRosterSeed("gwen", "Gwen", "Gwen", "The Hallowed Seamstress", BARON, listOf(JUNGLE), BATTLE_MAGE, "AP Anti-Tank", S_PLUS, 2, false, false, signatureKitHint = "Hallowed Mist immunity zones ranged threats while Snip Snip true damage shreds heavy tanks."),

    // H
    ChampionRosterSeed("hecarim", "Hecarim", "Hecarim", "The Shadow of War", JUNGLE, emptyList(), BRUISER_AD, "Tempo Diver", S, 2, false, false, signatureKitHint = "High-speed Devastating Charge flanks and Onslaught of Shadows fears overwhelm backlines."),
    ChampionRosterSeed("heimerdinger", "Heimerdinger", "Heimerdinger", "The Revered Inventor", MID, listOf(BARON, SUPPORT), CONTROL_MAGE, "Zone Turret Mage", S, 2, true, false, signatureKitHint = "H-28G Evolution Turrets lock down lane priority and melt Dragon/Baron with UPGRADE!!! spells."),
    ChampionRosterSeed("hwei", "Hwei", "Hwei", "The Visionary", MID, listOf(SUPPORT), CONTROL_MAGE, "Artillery Spellbook", S_PLUS, 3, true, false, NEW_RELEASE, "Patch 7.3 Release — 10-spell versatile control mage", "Combines Disaster, Serenity, and Torment spellbooks to adapt between burst, shields, fear, and zone control."),

    // I
    ChampionRosterSeed("irelia", "Irelia", "Irelia", "The Blade Dancer", BARON, listOf(MID), BRUISER_AD, "Diver Skirmisher", S, 3, false, false, signatureKitHint = "Bladesurge minion resets stack Ionian Fervor rapidly for relentless all-in duels."),

    // J
    ChampionRosterSeed("janna", "Janna", "Janna", "The Storm's Fury", SUPPORT, emptyList(), ENCHANTER_SUPPORT, "Disengage Enchanter", S, 1, true, true, NEW_RELEASE, "Patch 8.0 Rework Watch — Premier anti-dive support", "Howling Gale knock-ups, Eye of the Storm shields, and Monsoon resets completely shut down dive comps."),
    ChampionRosterSeed("jarvaniv", "JarvanIV", "Jarvan IV", "The Exemplar of Demacia", JUNGLE, listOf(BARON), BRUISER_AD, "Engage Diver", S, 1, false, true, signatureKitHint = "Flag-and-Drag knock-up into Cataclysm arena traps immobile carries for team follow-up."),
    ChampionRosterSeed("jax", "Jax", "Jax", "Grandmaster at Arms", BARON, listOf(JUNGLE), BRUISER_AD, "Scaling Duelist", S_PLUS, 2, false, false, signatureKitHint = "Counter Strike dodges all basic attacks before stunning, scaling into an unstoppable split-pusher."),
    ChampionRosterSeed("jayce", "Jayce", "Jayce", "The Defender of Tomorrow", BARON, listOf(MID), POKE_MARKSMAN, "Poke Fighter", S, 3, true, false, signatureKitHint = "Accelerated Shock Blasts poke from fog before Hammer stance executes low-HP targets."),
    ChampionRosterSeed("jhin", "Jhin", "Jhin", "The Virtuoso", DRAGON, emptyList(), CRIT_MARKSMAN, "Catcher Marksman", S_PLUS, 2, true, false, signatureKitHint = "Guaranteed 4th-shot crits, long-range Deadly Flourish roots, and Curtain Call finale snipes."),

    // K
    ChampionRosterSeed("ksante", "KSante", "K'Sante", "The Pride of Nazumah", BARON, emptyList(), TANK_VANGUARD, "Skirmisher Tank", S, 3, false, true, NEW_RELEASE, "Recent Release — Tank-to-duelist All Out fighter", "Absorbs frontline damage with Path Maker before kidnapping carries through walls with All Out."),
    ChampionRosterSeed("kalista", "Kalista", "Kalista", "The Spear of Vengeance", DRAGON, listOf(BARON), ONHIT_MARKSMAN, "Kite Marksman", S, 3, true, true, signatureKitHint = "Martial Poise dashes after every auto, stacking Rend spears for massive objective secures."),
    ChampionRosterSeed("karma", "Karma", "Karma", "The Enlightened One", SUPPORT, listOf(MID), ENCHANTER_SUPPORT, "Poke Enchanter", S_PLUS, 1, true, false, signatureKitHint = "Mantra-empowered Soulflare poke, team-wide shields, and Transcendent Embrace AoE tether."),
    ChampionRosterSeed("kassadin", "Kassadin", "Kassadin", "The Void Walker", MID, emptyList(), ASSASSIN_AP, "Hyper-Scaling Assassin", S, 2, false, false, signatureKitHint = "Anti-mage shield and ultra-low cooldown Riftwalk blinks dominate late-game skirmishes."),
    ChampionRosterSeed("katarina", "Katarina", "Katarina", "The Sinister Blade", MID, emptyList(), ASSASSIN_AP, "Reset Assassin", S, 3, false, false, signatureKitHint = "Voracity resets all cooldowns on takedowns while Wild Rift Death Lotus lets her move while spinning."),
    ChampionRosterSeed("kayle", "Kayle", "Kayle", "The Righteous", BARON, listOf(MID), ONHIT_MARKSMAN, "Hyper-Scaling Carry", S, 2, true, false, signatureKitHint = "Evolves at levels 5, 10, and 15 into a ranged AoE hypercarry backed by Divine Judgment invulnerability."),
    ChampionRosterSeed("kayn", "Kayn", "Kayn", "The Shadow Reaper", JUNGLE, emptyList(), ASSASSIN_AD, "Adaptive Fighter", S_PLUS, 2, false, true, signatureKitHint = "Walks through walls with Shadow Step; transforms into Blue Shadow Assassin or Red Rhaast drain-bruiser."),
    ChampionRosterSeed("kennen", "Kennen", "Kennen", "The Heart of the Tempest", BARON, listOf(MID), BURST_MAGE, "Teamfight Mage", A, 2, true, false, signatureKitHint = "Flash + Slicing Maelstrom + Stasis stuns entire teams inside objective choke points."),
    ChampionRosterSeed("kindred", "Kindred", "Kindred", "The Eternal Hunters", JUNGLE, emptyList(), CRIT_MARKSMAN, "Jungle Marksman", S, 3, true, false, signatureKitHint = "Stacking Marks extends attack range while Lamb's Respite prevents all deaths inside its zone."),
    ChampionRosterSeed("kogmaw", "KogMaw", "Kog'Maw", "The Mouth of the Abyss", DRAGON, emptyList(), ONHIT_MARKSMAN, "Tank-Melt Hypercarry", S, 2, true, false, NEW_RELEASE, "Recent Release — Long-range max-HP shredder", "Bio-Arcane Barrage extends attack range and shreds tanky frontlines with % max-HP magic damage."),

    // L
    ChampionRosterSeed("leona", "Leona", "Leona", "The Radiant Dawn", SUPPORT, emptyList(), TANK_SUPPORT, "Hard Engage Tank", S_PLUS, 1, false, false, signatureKitHint = "Chain-CC lockdown through Zenith Blade, Shield of Daybreak, and Solar Flare."),
    ChampionRosterSeed("lillia", "Lillia", "Lillia", "The Bashful Bloom", JUNGLE, listOf(BARON), BATTLE_MAGE, "Speed Skirmisher", S_PLUS, 2, false, false, signatureKitHint = "Prance stacks grant blazing kite speed while Lilting Lullaby puts marked teams to sleep."),
    ChampionRosterSeed("lissandra", "Lissandra", "Lissandra", "The Ice Witch", MID, listOf(SUPPORT), CONTROL_MAGE, "Anti-Dive Mage", S, 2, true, false, signatureKitHint = "Glacial Path flanks into Frozen Tomb lockdown and Iceborn Thrall chain explosions."),
    ChampionRosterSeed("lucian", "Lucian", "Lucian", "The Purifier", DRAGON, listOf(MID), CRIT_MARKSMAN, "Lane Bully Carry", S, 2, true, false, signatureKitHint = "Lightslinger double-shots after every spell deliver explosive early trades and rapid dashes."),
    ChampionRosterSeed("lulu", "Lulu", "Lulu", "The Fae Sorceress", SUPPORT, emptyList(), ENCHANTER_SUPPORT, "Hypercarry Enchanter", S_PLUS, 2, true, true, signatureKitHint = "Whimsy polymorph shuts down assassins while Wild Growth knock-up supercharges hypercarries."),

    // M
    ChampionRosterSeed("malphite", "Malphite", "Malphite", "Shard of the Monolith", BARON, listOf(SUPPORT, MID), TANK_VANGUARD, "Anti-AD Vanguard", S, 1, false, true, signatureKitHint = "Massive armor scaling against AD comps and instant Unstoppable Force AoE knock-up."),
    ChampionRosterSeed("maokai", "Maokai", "Maokai", "The Twisted Treant", SUPPORT, listOf(JUNGLE, BARON), TANK_SUPPORT, "Zone Control Tank", S_PLUS, 1, false, true, signatureKitHint = "Sapling vision traps, point-and-click Twisted Advance root, and lane-wide Nature's Grasp."),
    ChampionRosterSeed("masteryi", "MasterYi", "Master Yi", "The Wuju Bladesman", JUNGLE, emptyList(), ONHIT_MARKSMAN, "Reset Skirmisher", S, 1, false, false, signatureKitHint = "Alpha Strike untargetability and Highlander speed resets slice through low-CC teams."),
    ChampionRosterSeed("mel", "Mel", "Mel", "The Soul's Reflection", MID, listOf(SUPPORT), CONTROL_MAGE, "Reflective Mage", S_PLUS, 2, true, false, NEW_RELEASE, "Recent Release — Projectile-reflecting control mage", "Rebuttal reflects enemy projectiles back at casters while stacking Overwhelm executes across fights."),
    ChampionRosterSeed("milio", "Milio", "Milio", "The Gentle Flame", SUPPORT, emptyList(), ENCHANTER_SUPPORT, "Range & Cleanse Enchanter", S_PLUS, 1, true, false, NEW_RELEASE, "Recent Release — Team CC cleanse & range buffer", "Cozy Campfire extends ally attack range and heals while Breath of Life cleanses CC for the whole team."),
    ChampionRosterSeed("missfortune", "MissFortune", "Miss Fortune", "The Bounty Hunter", DRAGON, emptyList(), CRIT_MARKSMAN, "Lane Bully / AoE", S_PLUS, 1, true, false, signatureKitHint = "Double Up bounces punish lane positioning while Bullet Time shreds clustered objectives."),
    ChampionRosterSeed("mordekaiser", "Mordekaiser", "Mordekaiser", "The Iron Revenant", BARON, listOf(JUNGLE), BATTLE_MAGE, "AP Juggernaut", S_PLUS, 1, false, false, signatureKitHint = "Realm of Death isolates the enemy jungler or carry in a 1v1 duel, stealing their core stats."),
    ChampionRosterSeed("morgana", "Morgana", "Morgana", "The Fallen", SUPPORT, listOf(JUNGLE, MID), MAGE_SUPPORT, "Anti-CC Catcher", S, 1, true, false, signatureKitHint = "Black Shield completely blocks enemy crowd control while Dark Binding roots for up to 3 seconds."),

    // N
    ChampionRosterSeed("nasus", "Nasus", "Nasus", "The Curator of the Sands", BARON, emptyList(), TANK_VANGUARD, "Stacking Juggernaut", A, 1, false, false, signatureKitHint = "Infinite Siphoning Strike stacking and crippling Wither slows crush sidelane towers."),
    ChampionRosterSeed("nautilus", "Nautilus", "Nautilus", "The Titan of the Depths", SUPPORT, listOf(JUNGLE, BARON), TANK_SUPPORT, "Lockdown Vanguard", S_PLUS, 1, false, true, signatureKitHint = "Four sources of hard CC including passive snare, Dredge Line hook, and point-and-click Depth Charge."),
    ChampionRosterSeed("nidalee", "Nidalee", "Nidalee", "The Bestial Huntress", JUNGLE, emptyList(), ASSASSIN_AP, "Tempo AP Jungler", S, 3, true, false, NEW_RELEASE, "Recent Release — High-skill spear & cougar hunter", "Long-range Javelin Toss marks hunted targets for lethal Cougar-form Pounce and Takedown executes."),
    ChampionRosterSeed("nilah", "Nilah", "Nilah", "The Joy Unbound", DRAGON, listOf(JUNGLE), SKIRMISHER_CRIT, "Melee Crit Carry", S, 3, false, false, signatureKitHint = "Jubilant Veil dodges basic attacks while Apotheosis pulls enemies together and heals allies."),
    ChampionRosterSeed("nocturne", "Nocturne", "Nocturne", "The Eternal Nightmare", JUNGLE, emptyList(), ASSASSIN_AD, "Global Ambush Diver", S_PLUS, 2, false, false, NEW_RELEASE, "Recent Release — Map-darkening Paranoia diver", "Paranoia blinds the entire enemy map before diving isolated carries with spell-shielded fear."),
    ChampionRosterSeed("norra", "Norra", "Norra", "The Yordle Portal Keeper", SUPPORT, listOf(MID), ENCHANTER_SUPPORT, "Portal Enchanter", S, 2, true, false, NEW_RELEASE, "Wild Rift Exclusive — Portal utility & summon mage", "Opens arcane portals across the rift for creative flanks, ally repositioning, and playful zone disruption."),
    ChampionRosterSeed("nunu", "Nunu", "Nunu & Willump", "The Boy and His Yeti", JUNGLE, emptyList(), TANK_VANGUARD, "Objective Tank", S, 1, false, true, signatureKitHint = "Biggest Snowball Ever ganks and Consume + Smite double-secure every Dragon and Baron."),

    // O
    ChampionRosterSeed("olaf", "Olaf", "Olaf", "The Berserker", JUNGLE, listOf(BARON), BRUISER_AD, "Unstoppable Bruiser", S, 1, false, false, signatureKitHint = "Ragnarok ignores all crowd control, letting Olaf run straight through tanks onto enemy carries."),
    ChampionRosterSeed("ornn", "Ornn", "Ornn", "The Fire Below the Mountain", BARON, listOf(SUPPORT), TANK_VANGUARD, "Forge Vanguard", S_PLUS, 2, false, true, signatureKitHint = "Forges items in lane, shares bonus stat upgrades with allies, and engages globally with Call of the Forge God."),

    // P
    ChampionRosterSeed("pantheon", "Pantheon", "Pantheon", "The Unbreakable Spear", JUNGLE, listOf(BARON, MID, SUPPORT), BRUISER_AD, "Early-Game Diver", S, 1, false, false, signatureKitHint = "Point-and-click Shield Vault stun, directional invulnerability, and semi-global Grand Starfall roams."),
    ChampionRosterSeed("poppy", "Poppy", "Poppy", "Keeper of the Hammer", BARON, listOf(JUNGLE, SUPPORT), TANK_VANGUARD, "Anti-Dash Warden", S_PLUS, 2, false, true, NEW_RELEASE, "Recent Release — Premier dash-stopping warden", "Steadfast Presence cancels enemy dashes while Keeper's Verdict knocks enemy junglers away from Baron."),
    ChampionRosterSeed("pyke", "Pyke", "Pyke", "The Bloodharbor Ripper", SUPPORT, emptyList(), ASSASSIN_AD, "Assassin Support", S, 3, false, false, signatureKitHint = "Bone Skewer hooks and Death from Below resetting executes double gold for your carry."),

    // R
    ChampionRosterSeed("rakan", "Rakan", "Rakan", "The Charmer", SUPPORT, emptyList(), TANK_SUPPORT, "Mobile Playmaker", S, 2, false, true, signatureKitHint = "Lightning-fast The Quickness charm into Grand Entrance AoE knock-up with double Battle Dance escapes."),
    ChampionRosterSeed("rammus", "Rammus", "Rammus", "The Armordillo", JUNGLE, emptyList(), TANK_VANGUARD, "Anti-AD Tank", S, 1, false, true, signatureKitHint = "Powerball flanks into Puncturing Taunt force auto-attackers to melt against Thornmail reflection."),
    ChampionRosterSeed("reksai", "RekSai", "Rek'Sai", "The Void Burrower", JUNGLE, listOf(BARON), BRUISER_AD, "Tremor Sense Diver", S_PLUS, 2, false, true, NEW_RELEASE, "Patch 7.3 Latest Release (Dec 2026) — Burrowing ambush diver", "Detects unseen foes via Tremor Sense, tunnels across walls for surprise Unburrow knock-ups, and executes with Void Rush."),
    ChampionRosterSeed("rell", "Rell", "Rell", "The Iron Maiden", SUPPORT, listOf(JUNGLE), TANK_SUPPORT, "AoE Engage Tank", S, 2, false, true, NEW_RELEASE, "Recent Release — Armor-shredding AoE engage tank", "Breaks enemy shields, steals Armor/MR, and chains Ferromancy Crash Down into Magnet Storm wombo-combos."),
    ChampionRosterSeed("renekton", "Renekton", "Renekton", "The Butcher of the Sands", BARON, emptyList(), BRUISER_AD, "Lane Bully Fighter", S, 2, false, false, signatureKitHint = "Fury-empowered Ruthless Predator shatters shields and dominates early Rift Herald skirmishes."),
    ChampionRosterSeed("rengar", "Rengar", "Rengar", "The Pridestalker", JUNGLE, listOf(BARON), ASSASSIN_AD, "Brush Assassin", S, 3, false, false, signatureKitHint = "Unseen Predator bush leaps and Thrill of the Hunt camouflage delete isolated backline carries."),
    ChampionRosterSeed("riven", "Riven", "Riven", "The Exile", BARON, listOf(JUNGLE), BRUISER_AD, "Combo Skirmisher", S, 3, false, true, signatureKitHint = "Fast Q animation cancels, AoE Ki Burst stun, and Blade of the Exile wind-slash executes."),
    ChampionRosterSeed("rumble", "Rumble", "Rumble", "The Mechanized Menace", BARON, listOf(JUNGLE, MID), BATTLE_MAGE, "Heat Zone Mage", S_PLUS, 2, false, false, NEW_RELEASE, "Recent Release — Objective-melting Equalizer mage", "Danger Zone Flamespitter bullies melee tops while The Equalizer burns entire jungle choke points."),
    ChampionRosterSeed("ryze", "Ryze", "Ryze", "The Rune Mage", MID, listOf(BARON), BATTLE_MAGE, "Machine-Gun Mage", S, 3, true, false, NEW_RELEASE, "Recent Release — Rapid spell-combo & Realm Warp mage", "Flux-empowered Overload resets deal massive sustained magic DPS while Realm Warp teleports teams to Baron."),

    // S
    ChampionRosterSeed("samira", "Samira", "Samira", "The Desert Rose", DRAGON, emptyList(), CRIT_MARKSMAN, "Dive Marksman", S, 3, true, false, signatureKitHint = "Style Grade S unlocks Inferno Trigger spinning AoE devastation backed by Blade Whirl projectile block."),
    ChampionRosterSeed("senna", "Senna", "Senna", "The Redeemer", SUPPORT, listOf(DRAGON), POKE_MARKSMAN, "Marksman Support", S, 2, true, false, signatureKitHint = "Infinite Mist stacking boosts range and crit while Dawning Shadow shields and snipes globally."),
    ChampionRosterSeed("seraphine", "Seraphine", "Seraphine", "The Starry-Eyed Songstress", SUPPORT, listOf(MID), ENCHANTER_SUPPORT, "Teamfight Enchanter", S, 1, true, false, signatureKitHint = "Double-cast Surround Sound heals and screen-spanning Encore charm extend through allies and foes."),
    ChampionRosterSeed("sett", "Sett", "Sett", "The Boss", BARON, listOf(SUPPORT), BRUISER_AD, "Brawler Juggernaut", S, 1, false, true, signatureKitHint = "Haymaker converts absorbed damage into a massive true-damage blast; Show Stopper slams tanks into carries."),
    ChampionRosterSeed("shen", "Shen", "Shen", "The Eye of Twilight", BARON, listOf(JUNGLE, SUPPORT), TANK_VANGUARD, "Global Warden", S, 2, false, false, signatureKitHint = "Spirit's Refuge blocks all auto-attacks while Stand United teleports globally with a huge save shield."),
    ChampionRosterSeed("shyvana", "Shyvana", "Shyvana", "The Half-Dragon", JUNGLE, emptyList(), BRUISER_AD, "Objective Bruiser", A, 1, false, false, signatureKitHint = "Farm stacks empower Dragon's Descent fireballs and blazing AoE skirmish damage."),
    ChampionRosterSeed("singed", "Singed", "Singed", "The Mad Chemist", BARON, emptyList(), BATTLE_MAGE, "Disruptor Proxy", A, 2, false, false, signatureKitHint = "Poison Trail kiting, Mega Adhesive grounding, and Fling picks disrupt chaotic teamfights."),
    ChampionRosterSeed("sion", "Sion", "Sion", "The Undead Juggernaut", BARON, listOf(SUPPORT), TANK_VANGUARD, "Siege Tank", S, 2, false, true, signatureKitHint = "Soul Furnace infinitely stacks max HP while Unstoppable Onslaught charges down lanes for massive knock-ups."),
    ChampionRosterSeed("sivir", "Sivir", "Sivir", "The Battle Mistress", DRAGON, emptyList(), CRIT_MARKSMAN, "Waveclear Carry", S, 1, true, false, signatureKitHint = "Ricochet bounces clear waves instantly and shred whole teams while Spell Shield blocks engage hooks."),
    ChampionRosterSeed("skarner", "Skarner", "Skarner", "The Primordial Sovereign", JUNGLE, listOf(BARON), TANK_VANGUARD, "Wall-Walking Vanguard", S_PLUS, 2, false, true, NEW_RELEASE, "Recent Release — Wall-phase Impale juggernaut", "Phases through jungle terrain with Ixtal's Impact and suppresses up to 3 enemies at once with Impale."),
    ChampionRosterSeed("smolder", "Smolder", "Smolder", "The Fiery Fledgling", DRAGON, listOf(MID), POKE_MARKSMAN, "Scaling Dragon Carry", S, 2, true, false, NEW_RELEASE, "Recent Release — Infinite Dragon Practice stacker", "Stacks Dragon Practice into AoE true-damage burn and execute breath for unstoppable late-game teamfights."),
    ChampionRosterSeed("sona", "Sona", "Sona", "Maven of the Strings", SUPPORT, emptyList(), ENCHANTER_SUPPORT, "Scaling Aura Enchanter", S, 1, true, false, signatureKitHint = "Constant team heals, shields, haste, and Crescendo AoE stun scale into a teamfight powerhouse."),
    ChampionRosterSeed("soraka", "Soraka", "Soraka", "The Starchild", SUPPORT, emptyList(), ENCHANTER_SUPPORT, "Healer Enchanter", S_PLUS, 1, true, false, signatureKitHint = "Wild Rift Astral Infusion heals without sacrificing Soraka's HP, backed by global Wish saves."),
    ChampionRosterSeed("swain", "Swain", "Swain", "The Noxian Grand General", SUPPORT, listOf(MID, BARON), BATTLE_MAGE, "Drain Battlemage", S, 2, true, false, signatureKitHint = "Soul Fragments stack permanent max HP while Demonic Ascension drains entire teams continuously."),
    ChampionRosterSeed("sylas", "Sylas", "Sylas", "The Unshackled", MID, listOf(JUNGLE, BARON), BATTLE_MAGE, "Ultimate-Stealing Skirmisher", S_PLUS, 3, false, true, NEW_RELEASE, "Patch 7.3f Release (Nov 2026) — Ultimate thief skirmisher", "Hijacks the strongest enemy ultimates, heals massively with Kingslayer, and chains Abscond/Abduct knock-ups."),
    ChampionRosterSeed("syndra", "Syndra", "Syndra", "The Dark Sovereign", MID, emptyList(), BURST_MAGE, "Control Burst Mage", S_PLUS, 3, true, false, signatureKitHint = "Splinters of Wrath upgrades turn Scatter the Weak stuns and Unleashed Power executes lethal."),

    // T
    ChampionRosterSeed("talon", "Talon", "Talon", "The Blade's Shadow", JUNGLE, listOf(MID), ASSASSIN_AD, "Parkour Assassin", S, 2, false, false, signatureKitHint = "Assassin's Path vaults jungle walls effortlessly for unmatched roam speed and Shadow Assault burst."),
    ChampionRosterSeed("teemo", "Teemo", "Teemo", "The Swift Scout", BARON, listOf(MID), BURST_MAGE, "Trap Specialist", A, 1, true, false, signatureKitHint = "Blinding Dart shuts down auto-attackers while Noxious Trap mushrooms control Dragon and Baron rivers."),
    ChampionRosterSeed("tristana", "Tristana", "Tristana", "The Yordle Gunner", DRAGON, listOf(MID), CRIT_MARKSMAN, "Reset Hypercarry", S_PLUS, 1, true, false, signatureKitHint = "Explosive Charge melts turrets fast while Rocket Jump resets turn every takedown into a snowball."),
    ChampionRosterSeed("tryndamere", "Tryndamere", "Tryndamere", "The Barbarian King", BARON, listOf(JUNGLE), SKIRMISHER_CRIT, "Split-Push Carry", A, 1, false, false, signatureKitHint = "Undying Rage grants 5 seconds of death immunity for fearless tower dives and sidelane pressure."),
    ChampionRosterSeed("twistedfate", "TwistedFate", "Twisted Fate", "The Card Master", MID, emptyList(), CONTROL_MAGE, "Global Pick Mage", S, 2, true, false, signatureKitHint = "Gold Card point-and-click stun and Destiny global teleport create constant sidelane numbers advantages."),
    ChampionRosterSeed("twitch", "Twitch", "Twitch", "The Plague Rat", DRAGON, listOf(JUNGLE), CRIT_MARKSMAN, "Stealth Hypercarry", A, 2, true, false, signatureKitHint = "Ambush camouflage into Spray and Pray piercing bolts shreds entire backlines from fog."),

    // U - V
    ChampionRosterSeed("urgot", "Urgot", "Urgot", "The Dreadnought", BARON, emptyList(), BRUISER_AD, "Ranged Juggernaut", S, 2, true, false, signatureKitHint = "Shotgun Knees shred melee fighters while Fear Beyond Death executes below 25% HP and fears nearby foes."),
    ChampionRosterSeed("varus", "Varus", "Varus", "The Arrow of Retribution", DRAGON, listOf(MID), POKE_MARKSMAN, "Hybrid Marksman", S_PLUS, 2, true, false, signatureKitHint = "Flexible lethality poke or on-hit Blight % max-HP bursts backed by Chain of Corruption root."),
    ChampionRosterSeed("vayne", "Vayne", "Vayne", "The Night Hunter", DRAGON, listOf(BARON), ONHIT_MARKSMAN, "Tank-Shred Hypercarry", S, 3, true, false, signatureKitHint = "Silver Bolts % max-HP true damage and Final Hour stealth tumbles melt any frontline tank."),
    ChampionRosterSeed("veigar", "Veigar", "Veigar", "The Tiny Master of Evil", MID, listOf(SUPPORT), BURST_MAGE, "Infinite-AP Mage", S, 1, true, false, signatureKitHint = "Event Horizon cage zones entire fights while infinitely stacked AP makes Primordial Burst lethal."),
    ChampionRosterSeed("velkoz", "Velkoz", "Vel'Koz", "The Eye of the Void", MID, listOf(SUPPORT), CONTROL_MAGE, "True-Damage Artillery", S, 2, true, true, NEW_RELEASE, "Recent Release — Geometry poke & true-damage laser", "Deconstruction 3-hit true damage and Life Form Disintegration Ray melt tanks from long range."),
    ChampionRosterSeed("vex", "Vex", "Vex", "The Gloomist", MID, emptyList(), BURST_MAGE, "Anti-Dash Burst Mage", S, 2, true, false, signatureKitHint = "Doom passive fears dashing enemies while Shadow Surge resets chain backline assassinations."),
    ChampionRosterSeed("viego", "Viego", "Viego", "The Ruined King", JUNGLE, listOf(BARON), SKIRMISHER_CRIT, "Possession Skirmisher", S_PLUS, 3, false, false, signatureKitHint = "Possesses fallen enemy champions for untargetable healing, stolen kits, and Heartbreaker resets."),
    ChampionRosterSeed("viktor", "Viktor", "Viktor", "The Herald of the Arcane", MID, emptyList(), CONTROL_MAGE, "Hexcore Control Mage", S_PLUS, 2, true, false, NEW_RELEASE, "Recent Release — Scaling Hexcore beam mage", "Hex Fragments augment Death Ray, Gravity Field, and Arcane Storm into overwhelming late-game DPS."),
    ChampionRosterSeed("vladimir", "Vladimir", "Vladimir", "The Crimson Reaper", MID, listOf(BARON), BATTLE_MAGE, "Drain Hypercarry", S, 2, true, false, signatureKitHint = "Sanguine Pool untargetability and Hemoplague AoE amplification make late-game Vlad nearly unkillable."),
    ChampionRosterSeed("volibear", "Volibear", "Volibear", "The Relentless Storm", BARON, listOf(JUNGLE), BRUISER_AD, "Tower-Dive Juggernaut", S, 1, false, false, signatureKitHint = "Stormbringer disables enemy turrets completely while Frenzied Maul sustains through long brawls."),

    // W - Z
    ChampionRosterSeed("warwick", "Warwick", "Warwick", "The Uncaged Wrath of Zaun", JUNGLE, listOf(BARON), BRUISER_AD, "Drain Skirmisher", S, 1, false, false, signatureKitHint = "Blood Hunt tracks low-HP foes across the map into long-range Infinite Duress suppression."),
    ChampionRosterSeed("wukong", "MonkeyKing", "Wukong", "The Monkey King", JUNGLE, listOf(BARON), BRUISER_AD, "Teamfight Diver", S_PLUS, 2, false, true, signatureKitHint = "Warrior Trickster decoy clones double-cast Cyclone for devastating multi-target knock-ups."),
    ChampionRosterSeed("xayah", "Xayah", "Xayah", "The Rebel", DRAGON, emptyList(), CRIT_MARKSMAN, "Anti-Dive Marksman", S, 2, true, false, signatureKitHint = "Featherstorm untargetability dodges assassin engages before Bladecaller roots and bursts divers."),
    ChampionRosterSeed("xinzhao", "XinZhao", "Xin Zhao", "The Seneschal of Demacia", JUNGLE, emptyList(), BRUISER_AD, "Early Skirmisher", S, 1, false, true, signatureKitHint = "Early duel dominance and Crescent Guard immunity zone against long-range carries."),
    ChampionRosterSeed("yone", "Yone", "Yone", "The Unforgotten", MID, listOf(BARON), SKIRMISHER_CRIT, "Hybrid Crit Skirmisher", S_PLUS, 3, false, true, signatureKitHint = "Soul Unbound snap-back dives paired with double-crit scaling and Fate Sealed team knock-ups."),
    ChampionRosterSeed("yuumi", "Yuumi", "Yuumi", "The Magical Cat", SUPPORT, emptyList(), ENCHANTER_SUPPORT, "Attached Enchanter", S_PLUS, 1, true, false, signatureKitHint = "Untargetable ally attachment providing constant heals, attack speed, and Final Chapter waves."),
    ChampionRosterSeed("zeri", "Zeri", "Zeri", "The Spark of Zaun", DRAGON, emptyList(), CRIT_MARKSMAN, "Hyper-Mobile Carry", S, 3, true, false, signatureKitHint = "Spark Surge wall-rides and Lightning Crash chain electricity let Zeri kite whole teams."),
    ChampionRosterSeed("ziggs", "Ziggs", "Ziggs", "The Hexplosives Expert", MID, listOf(DRAGON), CONTROL_MAGE, "Siege Artillery", S, 2, true, true, signatureKitHint = "Satchel Charge executes low-HP turrets instantly while Mega Inferno Bomb controls objectives."),
    ChampionRosterSeed("zilean", "Zilean", "Zilean", "The Chronokeeper", SUPPORT, listOf(MID), ENCHANTER_SUPPORT, "Revive Utility Mage", S, 2, true, false, NEW_RELEASE, "Recent Release — Chronoshift revive specialist", "Double Time Bomb stuns, massive 99% speed/slows, and Chronoshift resurrections deny assassin comps."),
    ChampionRosterSeed("zoe", "Zoe", "Zoe", "The Aspect of Twilight", MID, emptyList(), BURST_MAGE, "Artillery Pick Mage", S, 3, true, false, signatureKitHint = "Long-range Sleepy Trouble Bubbles through walls set up devastating Portal Jump Paddle Stars."),
    ChampionRosterSeed("zyra", "Zyra", "Zyra", "Rise of the Thorns", SUPPORT, listOf(MID), MAGE_SUPPORT, "Zone Plant Mage", S, 2, true, true, signatureKitHint = "Thorn Spitter plants dominate lane poke and Dragon control before Stranglethorns knocks up divers.")
)
