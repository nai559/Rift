package com.example.data

import com.example.model.Champion
import com.example.model.ChampionTier
import com.example.model.Lane
import com.example.model.LiveChampionMeta

object ChampionCatalog {
    val allChampions: List<Champion> = topJungleMidChampions + dragonAndSupportChampions

    val byId: Map<String, Champion> = allChampions.associateBy { it.id }

    val byApiIdLower: Map<String, Champion> = allChampions.associateBy { it.apiId.lowercase() }

    fun findById(id: String?): Champion? = if (id == null) null else byId[id]

    fun defaultMetaMap(): Map<String, LiveChampionMeta> = allChampions.associate { champ ->
        val defaultWr = when (champ.baseTier) {
            ChampionTier.S_PLUS -> 52.4
            ChampionTier.S -> 51.1
            ChampionTier.A -> 49.8
            ChampionTier.B -> 48.6
        }
        val defaultPr = when (champ.baseTier) {
            ChampionTier.S_PLUS -> 14.8
            ChampionTier.S -> 10.2
            ChampionTier.A -> 6.8
            ChampionTier.B -> 4.2
        }
        val defaultBr = when (champ.baseTier) {
            ChampionTier.S_PLUS -> 18.5
            ChampionTier.S -> 9.4
            ChampionTier.A -> 3.1
            ChampionTier.B -> 1.4
        }
        champ.id to LiveChampionMeta(
            championId = champ.id,
            tier = champ.baseTier,
            winRate = defaultWr,
            pickRate = defaultPr,
            banRate = defaultBr,
            isFreeRotation = false,
            activeBuildVariant = champ.standardBuild,
            metaShiftReason = null
        )
    }

    fun championsForLane(lane: Lane): List<Champion> =
        allChampions.filter { it.primaryLane == lane || lane in it.secondaryLanes }
}
