package com.example.data

import com.example.model.Champion
import com.example.model.ChampionTier
import com.example.model.Lane
import com.example.model.LiveChampionMeta
import java.util.concurrent.ConcurrentHashMap

object ChampionCatalog {

    private val baseBundledChampions: List<Champion> by lazy {
        val core = topJungleMidChampions + dragonAndSupportChampions
        val coreIds = core.map { it.id }.toSet()
        val liveExtras = expandedLiveChampions.filter { it.id !in coreIds }
        val allLiveIds = (coreIds + liveExtras.map { it.id }).toSet()
        val upcoming = upcomingChampionsList.filter { it.id !in allLiveIds }
        (core + liveExtras + upcoming).sortedBy { it.name }
    }

    // Dynamic champions discovered from live Wild Rift JSON feeds at runtime
    private val dynamicChampions = ConcurrentHashMap<String, Champion>()

    val allChampions: List<Champion>
        get() {
            if (dynamicChampions.isEmpty()) return baseBundledChampions
            val merged = LinkedHashMap<String, Champion>(baseBundledChampions.size + dynamicChampions.size)
            baseBundledChampions.forEach { merged[it.id] = it }
            dynamicChampions.values.forEach { merged[it.id] = it }
            return merged.values.sortedBy { it.name }
        }

    fun registerDynamicChampions(discovered: List<Champion>) {
        discovered.forEach { champ ->
            dynamicChampions[champ.id] = champ
        }
    }

    fun findById(id: String?): Champion? {
        if (id == null) return null
        return dynamicChampions[id] ?: baseBundledChampions.firstOrNull { it.id == id }
    }

    fun findByApiIdOrName(apiId: String, name: String): Champion? {
        val normalizedApi = apiId.trim().lowercase()
        val normalizedName = name.trim().lowercase()
        return allChampions.firstOrNull {
            it.apiId.equals(normalizedApi, ignoreCase = true) ||
                it.id.equals(normalizedApi, ignoreCase = true) ||
                it.name.equals(normalizedName, ignoreCase = true)
        }
    }

    fun defaultMetaMap(champions: List<Champion> = allChampions): Map<String, LiveChampionMeta> =
        champions.associate { champ ->
            val defaultWr = when (champ.baseTier) {
                ChampionTier.S_PLUS -> 52.4
                ChampionTier.S -> 51.1
                ChampionTier.A -> 49.8
                ChampionTier.B -> 48.6
            }
            val defaultPr = when (champ.baseTier) {
                ChampionTier.S_PLUS -> 14.2
                ChampionTier.S -> 9.6
                ChampionTier.A -> 5.9
                ChampionTier.B -> 3.4
            }
            val defaultBr = when (champ.baseTier) {
                ChampionTier.S_PLUS -> 17.5
                ChampionTier.S -> 8.8
                ChampionTier.A -> 2.8
                ChampionTier.B -> 1.2
            }
            champ.id to LiveChampionMeta(
                championId = champ.id,
                tier = champ.baseTier,
                winRate = defaultWr,
                pickRate = defaultPr,
                banRate = defaultBr,
                isFreeRotation = false,
                activeBuildVariant = champ.standardBuild,
                metaShiftReason = if (champ.isUpcoming) {
                    "Projected Patch 8.0+ meta build"
                } else {
                    null
                }
            )
        }

    fun championsForLane(lane: Lane, includeUpcoming: Boolean = true): List<Champion> =
        allChampions.filter {
            (includeUpcoming || !it.isUpcoming) &&
                (it.primaryLane == lane || lane in it.secondaryLanes)
        }
}
