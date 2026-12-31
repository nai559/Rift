package com.example.data

import com.example.model.Champion
import com.example.model.DamageType
import com.example.model.DraftAnalysis
import com.example.model.DraftInsight
import com.example.model.DraftPickSuggestion
import com.example.model.DraftState
import com.example.model.InsightSeverity
import com.example.model.Lane
import com.example.model.LiveChampionMeta
import kotlin.math.roundToInt

object DraftAnalyzer {

    fun analyze(
        draft: DraftState,
        liveMeta: Map<String, LiveChampionMeta>
    ): DraftAnalysis {
        val allies = draft.allyPicks.values.mapNotNull { ChampionCatalog.findById(it) }
        val enemies = draft.enemyPicks.values.mapNotNull { ChampionCatalog.findById(it) }

        if (allies.isEmpty() && enemies.isEmpty()) {
            return DraftAnalysis(
                physicalPercent = 0,
                magicPercent = 0,
                mixedPercent = 0,
                engageRating = 0,
                frontlineRating = 0,
                burstRating = 0,
                scalingRating = 0,
                objectiveRating = 0,
                insights = emptyList(),
                suggestions = recommendTopOpenPicks(draft, liveMeta)
            )
        }

        // Damage profile calculation for ally team
        var adWeight = 0f
        var apWeight = 0f
        var mixedWeight = 0f
        allies.forEach { champ ->
            when (champ.damageType) {
                DamageType.PHYSICAL -> adWeight += 1f
                DamageType.MAGIC -> apWeight += 1f
                DamageType.HYBRID -> {
                    adWeight += 0.5f
                    apWeight += 0.5f
                    mixedWeight += 0.35f
                }
                DamageType.TRUE -> {
                    adWeight += 0.55f
                    mixedWeight += 0.45f
                }
            }
        }
        val totalWeight = (adWeight + apWeight + mixedWeight).coerceAtLeast(1f)
        val physPct = if (allies.isEmpty()) 0 else ((adWeight / totalWeight) * 100f).roundToInt()
        val magicPct = if (allies.isEmpty()) 0 else ((apWeight / totalWeight) * 100f).roundToInt()
        val mixedPct = if (allies.isEmpty()) 0 else (100 - physPct - magicPct).coerceAtLeast(0)

        val avgEngage = scaleMetric(allies.map { it.engageScore })
        val avgFrontline = scaleMetric(allies.map { it.frontlineScore })
        val avgBurst = scaleMetric(allies.map { it.burstScore })
        val avgScaling = scaleMetric(allies.map { it.scalingScore })
        val avgObjective = scaleMetric(allies.map { it.objectiveScore })

        val insights = mutableListOf<DraftInsight>()

        // 1. Damage balance check
        if (allies.size >= 3) {
            when {
                physPct >= 78 -> insights += DraftInsight(
                    title = "Heavy Physical Damage ($physPct% AD)",
                    detail = "Enemies can stack Plated Steelcaps and Thornmail cheaply. Add an AP Mid, Jungle, or Support.",
                    severity = InsightSeverity.WARNING
                )
                magicPct >= 75 -> insights += DraftInsight(
                    title = "Heavy Magic Damage ($magicPct% AP)",
                    detail = "Enemy frontline can neutralize fights with Mercury's Treads and Spirit Visage.",
                    severity = InsightSeverity.WARNING
                )
                else -> insights += DraftInsight(
                    title = "Balanced Mixed Damage",
                    detail = "Healthy AD/AP spread makes itemizing resistances difficult for the Red Side frontline.",
                    severity = InsightSeverity.POSITIVE
                )
            }
        }

        // 2. Frontline & Engage check
        if (allies.size >= 3 && avgFrontline < 45) {
            insights += DraftInsight(
                title = "Fragile Frontline",
                detail = "No durable tank or bruiser to soak engage. Consider Darius, Garen, Braum, or Thresh.",
                severity = InsightSeverity.WARNING
            )
        } else if (allies.size >= 3 && avgEngage >= 72) {
            insights += DraftInsight(
                title = "Strong Teamfight Engage",
                detail = "High initiation potential — force Dragon and Baron skirmishes on power spikes.",
                severity = InsightSeverity.POSITIVE
            )
        }

        // 3. Signature Yasuo / Knock-Up synergy detection
        val hasYasuo = allies.any { it.id == "yasuo" }
        val knockUpAllies = allies.filter { it.id != "yasuo" && it.hasKnockUp }
        if (hasYasuo && knockUpAllies.isNotEmpty()) {
            insights += DraftInsight(
                title = "Knock-Up Combo Online",
                detail = "Yasuo pairs cleanly with ${knockUpAllies.joinToString { it.name }} for guaranteed Last Breath engages.",
                severity = InsightSeverity.POSITIVE
            )
        } else if (hasYasuo && allies.size >= 3) {
            insights += DraftInsight(
                title = "Yasuo Needs Knock-Up Setup",
                detail = "Consider adding Lee Sin, Vi, Orianna, Braum, or Nami to unlock reliable teamfight ultimates.",
                severity = InsightSeverity.WARNING
            )
        }

        // 4. Synergy pairs among allies
        allies.forEach { ally ->
            val matchedSynergies = allies.filter { other -> other.id in ally.bestSynergies }
            if (matchedSynergies.isNotEmpty() && insights.size < 6) {
                insights += DraftInsight(
                    title = "${ally.name} + ${matchedSynergies.first().name} Synergy",
                    detail = "High-synergy duo with complementary CC, burst windows, and objective pressure.",
                    severity = InsightSeverity.POSITIVE
                )
            }
        }

        // 5. Direct lane matchup advantages & counter warnings
        Lane.entries.forEach { lane ->
            val ally = ChampionCatalog.findById(draft.allyPicks[lane])
            val enemy = ChampionCatalog.findById(draft.enemyPicks[lane])
            if (ally != null && enemy != null) {
                when {
                    enemy.id in ally.strongAgainst -> insights += DraftInsight(
                        title = "${lane.displayName} Advantage: ${ally.name} > ${enemy.name}",
                        detail = "${ally.name} naturally counters ${enemy.name}'s kit — play for lane priority and early plates.",
                        severity = InsightSeverity.COUNTER
                    )
                    enemy.id in ally.weakAgainst -> insights += DraftInsight(
                        title = "${lane.displayName} Counter Alert: ${enemy.name} > ${ally.name}",
                        detail = "Tough matchup for ${ally.name}. Rush defensive boots or play around Jungle ganks.",
                        severity = InsightSeverity.WARNING
                    )
                }
            }
        }

        return DraftAnalysis(
            physicalPercent = physPct,
            magicPercent = magicPct,
            mixedPercent = mixedPct,
            engageRating = avgEngage,
            frontlineRating = avgFrontline,
            burstRating = avgBurst,
            scalingRating = avgScaling,
            objectiveRating = avgObjective,
            insights = insights.distinctBy { it.title }.take(6),
            suggestions = recommendTopOpenPicks(draft, liveMeta)
        )
    }

    private fun scaleMetric(scores: List<Int>): Int {
        if (scores.isEmpty()) return 0
        val avg = scores.average()
        val maxBonus = (scores.max() * 0.25)
        return ((avg * 8.2 + maxBonus * 2.2).roundToInt()).coerceIn(10, 100)
    }

    private fun recommendTopOpenPicks(
        draft: DraftState,
        liveMeta: Map<String, LiveChampionMeta>
    ): List<DraftPickSuggestion> {
        val unavailable = (
            draft.allyPicks.values +
                draft.enemyPicks.values +
                draft.allyBans +
                draft.enemyBans
            ).toSet()

        val allies = draft.allyPicks.values.mapNotNull { ChampionCatalog.findById(it) }
        val openLanes = Lane.entries.filter { it !in draft.allyPicks }
        if (openLanes.isEmpty()) return emptyList()

        val needAp = allies.count { it.damageType == DamageType.MAGIC } == 0 && allies.size >= 2
        val needFrontline = allies.none { it.frontlineScore >= 7 } && allies.size >= 2
        val hasYasuo = allies.any { it.id == "yasuo" }

        val candidates = mutableListOf<DraftPickSuggestion>()
        openLanes.forEach { lane ->
            val enemyLaner = ChampionCatalog.findById(draft.enemyPicks[lane])
            val lanePool = ChampionCatalog.championsForLane(lane, includeUpcoming = false)
                .filter { it.id !in unavailable }

            lanePool.forEach { champ ->
                var score = 50
                val reasons = mutableListOf<String>()

                val meta = liveMeta[champ.id]
                val tier = meta?.tier ?: champ.baseTier
                score += (3 - tier.sortRank) * 8
                if (meta != null && meta.winRate >= 51.5) {
                    score += 6
                    reasons += "Hot ${String.format("%.1f%%", meta.winRate)} WR"
                }

                if (enemyLaner != null) {
                    if (enemyLaner.id in champ.strongAgainst) {
                        score += 26
                        reasons += "Counters ${enemyLaner.name}"
                    }
                    if (enemyLaner.id in champ.weakAgainst) {
                        score -= 22
                    }
                }

                val matchedAlly = allies.firstOrNull { it.id in champ.bestSynergies }
                if (matchedAlly != null) {
                    score += 14
                    reasons += "Synergy w/ ${matchedAlly.name}"
                }

                if (hasYasuo && champ.hasKnockUp) {
                    score += 16
                    reasons += "Knock-up for Yasuo"
                }
                if (needAp && champ.damageType == DamageType.MAGIC) {
                    score += 12
                    reasons += "Adds AP damage"
                }
                if (needFrontline && champ.frontlineScore >= 7) {
                    score += 12
                    reasons += "Adds frontline"
                }

                if (reasons.isEmpty()) {
                    reasons += "${tier.label}-tier ${lane.displayName} meta pick"
                }

                candidates += DraftPickSuggestion(
                    championId = champ.id,
                    lane = lane,
                    score = score.coerceIn(1, 99),
                    reason = reasons.take(2).joinToString(" · ")
                )
            }
        }

        return candidates
            .sortedByDescending { it.score }
            .distinctBy { it.championId }
            .take(4)
    }

    fun rankPickerChampions(
        lane: Lane,
        draft: DraftState,
        liveMeta: Map<String, LiveChampionMeta>
    ): List<Pair<Champion, String?>> {
        val enemyLaner = ChampionCatalog.findById(draft.enemyPicks[lane])
        val allies = draft.allyPicks.values.mapNotNull { ChampionCatalog.findById(it) }

        return ChampionCatalog.allChampions
            .sortedWith(
                compareByDescending<Champion> { it.primaryLane == lane }
                    .thenByDescending { lane in it.secondaryLanes }
                    .thenByDescending { enemyLaner != null && enemyLaner.id in it.strongAgainst }
                    .thenBy { (liveMeta[it.id]?.tier ?: it.baseTier).sortRank }
            )
            .map { champ ->
                val badge = when {
                    enemyLaner != null && enemyLaner.id in champ.strongAgainst -> "Counters ${enemyLaner.name}"
                    allies.any { it.id in champ.bestSynergies } -> "Great Synergy"
                    champ.primaryLane == lane -> "Primary ${lane.displayName}"
                    lane in champ.secondaryLanes -> "Flex ${lane.displayName}"
                    else -> null
                }
                champ to badge
            }
    }
}
