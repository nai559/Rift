package com.example.data

import com.example.model.Champion
import com.example.model.ChampionBuildVariant
import com.example.model.ChampionTier
import com.example.model.Lane
import com.example.model.LiveChampionMeta
import com.example.model.ReleaseStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class LiveMetaSyncResult(
    val champions: List<Champion>,
    val metaMap: Map<String, LiveChampionMeta>,
    val updatedCount: Int,
    val discoveredCount: Int,
    val sourceLabel: String,
    val patchLabel: String,
    val syncedEpochMs: Long
)

class WildRiftMetaSyncService {

    companion object {
        private const val MERGED_CHAMPS_URL =
            "https://ry2x.github.io/WildRift-Merged-Champion-Data/data_en_us.json"
        private const val CN_RANKED_STATS_URL =
            "https://mlol.qt.qq.com/go/lgame_battle_info/hero_rank_list_v2"
    }

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun fetchLatestMeta(customFeedUrl: String = ""): Result<LiveMetaSyncResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                val nowMs = System.currentTimeMillis()
                val customTrimmed = customFeedUrl.trim()

                // 1. Prioritize custom user-provided JSON meta builds feed if configured
                if (customTrimmed.startsWith("https://") || customTrimmed.startsWith("http://")) {
                    val customBody = executeGet(customTrimmed)
                    val customParsed = parseCustomMetaFeed(customBody, nowMs)
                    if (customParsed != null) {
                        return@runCatching customParsed
                    }
                }

                // 2. Fetch live Merged Wild Rift Champion Data (all champions, hero_id, is_wr, is_free)
                val heroIdToChampId = mutableMapOf<String, String>()
                val freeRotationIds = mutableSetOf<String>()
                val discoveredOrPromoted = mutableListOf<Champion>()
                var mergedOk = false

                runCatching {
                    val mergedBody = executeGet(MERGED_CHAMPS_URL)
                    parseMergedChampionData(
                        rawJson = mergedBody,
                        heroIdToChampId = heroIdToChampId,
                        freeRotationIds = freeRotationIds,
                        discoveredOrPromoted = discoveredOrPromoted
                    )
                    if (discoveredOrPromoted.isNotEmpty()) {
                        ChampionCatalog.registerDynamicChampions(discoveredOrPromoted)
                    }
                    mergedOk = heroIdToChampId.isNotEmpty()
                }

                val fullRoster = ChampionCatalog.allChampions

                // 3. Fetch live Wild Rift Ranked Telemetry (win rate, pick rate, ban rate, strength)
                val liveStatsByHeroId = mutableMapOf<String, LiveHeroRankTelemetry>()
                var rankedOk = false
                var detectedDateLabel = "Wild Rift Live Meta"

                runCatching {
                    val rankedBody = executeGet(CN_RANKED_STATS_URL)
                    detectedDateLabel = parseRankedStats(rankedBody, liveStatsByHeroId)
                    rankedOk = liveStatsByHeroId.isNotEmpty()
                }

                if (!mergedOk && !rankedOk) {
                    error("Unable to reach live Wild Rift meta endpoints. Check internet connection.")
                }

                // 4. Analyze macro meta trends across the full live roster
                val tankHeavyMeta = detectTankHeavyMeta(heroIdToChampId, liveStatsByHeroId)
                val burstHeavyMeta = detectBurstHeavyMeta(heroIdToChampId, liveStatsByHeroId)

                val baseline = ChampionCatalog.defaultMetaMap(fullRoster)
                val updatedMap = mutableMapOf<String, LiveChampionMeta>()
                var updatedCount = 0

                fullRoster.forEach { champ ->
                    val defaultEntry = baseline[champ.id]!!
                    val matchedHeroId = heroIdToChampId.entries
                        .firstOrNull { it.value == champ.id }
                        ?.key
                    val telemetry = matchedHeroId?.let { liveStatsByHeroId[it] }
                    val isFree = champ.id in freeRotationIds

                    if (telemetry != null && !champ.isUpcoming) {
                        updatedCount++
                        val computedTier = computeLiveTier(telemetry.strength, telemetry.winRate, telemetry.banRate)
                        val (adaptedBuild, shiftReason) = selectAdaptedBuild(
                            champion = champ,
                            winRate = telemetry.winRate,
                            tankHeavyMeta = tankHeavyMeta,
                            burstHeavyMeta = burstHeavyMeta
                        )
                        updatedMap[champ.id] = LiveChampionMeta(
                            championId = champ.id,
                            tier = computedTier,
                            winRate = telemetry.winRate,
                            pickRate = telemetry.pickRate,
                            banRate = telemetry.banRate,
                            isFreeRotation = isFree,
                            activeBuildVariant = adaptedBuild,
                            metaShiftReason = shiftReason
                        )
                    } else if (champ.isUpcoming) {
                        // Dynamically adapt upcoming projected builds to current live meta trends
                        val (projectedBuild, shiftReason) = selectAdaptedBuild(
                            champion = champ,
                            winRate = defaultEntry.winRate,
                            tankHeavyMeta = tankHeavyMeta,
                            burstHeavyMeta = burstHeavyMeta
                        )
                        updatedMap[champ.id] = defaultEntry.copy(
                            activeBuildVariant = projectedBuild,
                            metaShiftReason = "Projected for current live meta · ${shiftReason ?: "Standard core"}"
                        )
                    } else {
                        if (isFree) updatedCount++
                        updatedMap[champ.id] = defaultEntry.copy(isFreeRotation = isFree)
                    }
                }

                val sourceDesc = when {
                    mergedOk && rankedOk -> "Live CN Ranked + Full WR Roster"
                    rankedOk -> "Live Wild Rift Ranked Telemetry"
                    else -> "Live Merged WR Champion Feed"
                }

                LiveMetaSyncResult(
                    champions = fullRoster,
                    metaMap = updatedMap,
                    updatedCount = updatedCount.coerceAtLeast(if (mergedOk) fullRoster.count { !it.isUpcoming } else 0),
                    discoveredCount = discoveredOrPromoted.size,
                    sourceLabel = sourceDesc,
                    patchLabel = detectedDateLabel,
                    syncedEpochMs = nowMs
                )
            }
        }

    private fun executeGet(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .header("User-Agent", "RiftAtlas-Android/1.0")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                error("HTTP ${response.code} from meta feed")
            }
            return response.body?.string() ?: error("Empty response body")
        }
    }

    private fun parseMergedChampionData(
        rawJson: String,
        heroIdToChampId: MutableMap<String, String>,
        freeRotationIds: MutableSet<String>,
        discoveredOrPromoted: MutableList<Champion>
    ) {
        val trimmed = rawJson.trim()
        val entries = mutableListOf<JSONObject>()
        if (trimmed.startsWith("[")) {
            val arr = JSONArray(trimmed)
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { entries += it }
            }
        } else if (trimmed.startsWith("{")) {
            val root = JSONObject(trimmed)
            val dataObj = root.optJSONObject("data") ?: root
            val keys = dataObj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                dataObj.optJSONObject(key)?.let { entries += it }
            }
        }

        entries.forEach { obj ->
            val apiId = obj.optString("id", "").ifBlank { obj.optString("name", "") }.trim()
            val name = obj.optString("name", apiId).trim()
            if (name.isBlank()) return@forEach

            val isWr = obj.optBoolean("is_wr", false)
            val heroId = obj.optString("hero_id", "")
                .ifBlank { obj.optInt("hero_id", -1).takeIf { it > 0 }?.toString().orEmpty() }
            val existing = ChampionCatalog.findByApiIdOrName(apiId, name)

            val resolvedChamp = when {
                existing != null && existing.isUpcoming && isWr -> {
                    // Automatically promote an upcoming champion to Live when detected in the feed!
                    val promoted = existing.copy(
                        releaseStatus = ReleaseStatus.NEW_RELEASE,
                        releaseNote = "Now Live — Auto-promoted from Wild Rift live roster"
                    )
                    discoveredOrPromoted += promoted
                    promoted
                }
                existing != null -> existing
                else -> {
                    // Dynamically ingest any brand-new released or PC-upcoming champion from the feed
                    val lanes = buildList {
                        if (obj.optBoolean("is_top", false)) add(Lane.BARON)
                        if (obj.optBoolean("is_jg", false)) add(Lane.JUNGLE)
                        if (obj.optBoolean("is_mid", false)) add(Lane.MID)
                        if (obj.optBoolean("is_ad", false)) add(Lane.DRAGON)
                        if (obj.optBoolean("is_sup", false)) add(Lane.SUPPORT)
                    }
                    val primary = lanes.firstOrNull() ?: inferDefaultLane(
                        isMarksman = obj.optBoolean("is_marksman", false),
                        isSupport = obj.optBoolean("is_support", false),
                        isMage = obj.optBoolean("is_mage", false),
                        isAssassin = obj.optBoolean("is_assassin", false)
                    )
                    val discovered = ChampionBlueprintFactory.fromLiveFeed(
                        apiId = apiId,
                        name = name,
                        title = obj.optString("title", ""),
                        primaryLane = primary,
                        secondaryLanes = lanes.drop(1),
                        isMage = obj.optBoolean("is_mage", false),
                        isAssassin = obj.optBoolean("is_assassin", false),
                        isMarksman = obj.optBoolean("is_marksman", false),
                        isSupport = obj.optBoolean("is_support", false),
                        isTank = obj.optBoolean("is_tank", false),
                        difficulty = obj.optInt("difficult", 2),
                        isReleasedInWr = isWr
                    )
                    discoveredOrPromoted += discovered
                    discovered
                }
            }

            if (heroId.isNotBlank()) {
                heroIdToChampId[heroId] = resolvedChamp.id
            }
            if (obj.optBoolean("is_free", false)) {
                freeRotationIds += resolvedChamp.id
            }
        }
    }

    private fun inferDefaultLane(
        isMarksman: Boolean,
        isSupport: Boolean,
        isMage: Boolean,
        isAssassin: Boolean
    ): Lane = when {
        isMarksman -> Lane.DRAGON
        isSupport -> Lane.SUPPORT
        isMage || isAssassin -> Lane.MID
        else -> Lane.BARON
    }

    private data class LiveHeroRankTelemetry(
        val heroId: String,
        val winRate: Double,
        val pickRate: Double,
        val banRate: Double,
        val strength: Double
    )

    private fun parseRankedStats(
        rawJson: String,
        outMap: MutableMap<String, LiveHeroRankTelemetry>
    ): String {
        val root = JSONObject(rawJson)
        val dataObj = root.optJSONObject("data") ?: return "Wild Rift Live Meta"
        var latestDate = "Wild Rift Live Meta"

        val preferredTierKeys = listOf("3", "2", "1", "4", "0")
        val tierBucket = preferredTierKeys.firstNotNullOfOrNull { dataObj.optJSONObject(it) }
            ?: run {
                val keys = dataObj.keys()
                var found: JSONObject? = null
                while (keys.hasNext() && found == null) {
                    found = dataObj.optJSONObject(keys.next())
                }
                found
            }
            ?: return latestDate

        val laneKeys = tierBucket.keys()
        while (laneKeys.hasNext()) {
            val laneKey = laneKeys.next()
            val arr = tierBucket.optJSONArray(laneKey) ?: continue
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                val heroId = item.optString("hero_id", "").trim()
                if (heroId.isBlank()) continue

                val dtstat = item.optString("dtstatdate", "")
                if (dtstat.length == 8) {
                    latestDate = "Telemetry ${dtstat.substring(0, 4)}-${dtstat.substring(4, 6)}-${dtstat.substring(6, 8)}"
                }

                val wr = parsePercent(item, "win_rate_percent", "win_rate", 50.0)
                val pr = parsePercent(item, "appear_rate_percent", "appear_rate", 6.0)
                val br = parsePercent(item, "forbid_rate_percent", "forbid_rate", 3.0)
                val strength = item.optString("strength", "").toDoubleOrNull()
                    ?: item.optDouble("strength", 50.0)

                val existing = outMap[heroId]
                if (existing == null || pr > existing.pickRate) {
                    outMap[heroId] = LiveHeroRankTelemetry(
                        heroId = heroId,
                        winRate = wr,
                        pickRate = pr,
                        banRate = br,
                        strength = strength
                    )
                }
            }
        }
        return latestDate
    }

    private fun parsePercent(
        obj: JSONObject,
        percentKey: String,
        rawKey: String,
        fallback: Double
    ): Double {
        val pctStr = obj.optString(percentKey, "").replace("%", "").trim()
        pctStr.toDoubleOrNull()?.let { if (it in 1.0..99.0) return it }

        val rawVal = obj.optString(rawKey, "").toDoubleOrNull()
            ?: obj.optDouble(rawKey, Double.NaN)
        if (!rawVal.isNaN() && rawVal > 0.0) {
            return if (rawVal <= 1.0) rawVal * 100.0 else rawVal
        }
        return fallback
    }

    private fun detectTankHeavyMeta(
        heroIdToChampId: Map<String, String>,
        telemetry: Map<String, LiveHeroRankTelemetry>
    ): Boolean {
        val tankIds = setOf("darius", "garen", "braum", "thresh", "ornn", "malphite", "maokai", "chogath", "poppy", "skarner")
        val tankRates = heroIdToChampId.entries
            .filter { it.value in tankIds }
            .mapNotNull { telemetry[it.key]?.winRate }
        return tankRates.isNotEmpty() && tankRates.average() >= 51.2
    }

    private fun detectBurstHeavyMeta(
        heroIdToChampId: Map<String, String>,
        telemetry: Map<String, LiveHeroRankTelemetry>
    ): Boolean {
        val assassinIds = setOf("evelynn", "khazix", "zed", "ahri", "lee_sin", "akali", "talon", "kayn", "nocturne", "sylas")
        val assassinBans = heroIdToChampId.entries
            .filter { it.value in assassinIds }
            .mapNotNull { telemetry[it.key]?.banRate }
        return assassinBans.isNotEmpty() && assassinBans.average() >= 14.0
    }

    private fun computeLiveTier(strength: Double, winRate: Double, banRate: Double): ChampionTier {
        val composite = (winRate - 50.0) * 2.2 + (banRate * 0.14) + if (strength in 1.0..5.0) (5.0 - strength) * 1.5 else 0.0
        return when {
            winRate >= 52.0 || composite >= 6.5 -> ChampionTier.S_PLUS
            winRate >= 50.5 || composite >= 2.5 -> ChampionTier.S
            winRate >= 48.8 -> ChampionTier.A
            else -> ChampionTier.B
        }
    }

    private fun selectAdaptedBuild(
        champion: Champion,
        winRate: Double,
        tankHeavyMeta: Boolean,
        burstHeavyMeta: Boolean
    ): Pair<ChampionBuildVariant, String?> {
        return when {
            tankHeavyMeta && champion.frontlineScore <= 6 -> {
                champion.antiTankBuild to "Auto-adapted for tank-heavy frontline win rates"
            }
            burstHeavyMeta && champion.frontlineScore <= 4 -> {
                champion.defensiveBuild to "Auto-adapted for high assassin ban/pick pressure"
            }
            winRate < 49.2 -> {
                champion.defensiveBuild to "Auto-shifted to safer high-consistency core"
            }
            else -> {
                champion.standardBuild to "Confirmed optimal in live ranked telemetry"
            }
        }
    }

    private fun parseCustomMetaFeed(rawJson: String, nowMs: Long): LiveMetaSyncResult? {
        val root = runCatching { JSONObject(rawJson) }.getOrNull() ?: return null
        val buildsObj = root.optJSONObject("builds") ?: return null
        val patch = root.optString("patch", "Custom Meta Feed")
        val fullRoster = ChampionCatalog.allChampions
        val baseline = ChampionCatalog.defaultMetaMap(fullRoster).toMutableMap()
        var updatedCount = 0

        val keys = buildsObj.keys()
        while (keys.hasNext()) {
            val champId = keys.next().lowercase()
            val champ = ChampionCatalog.findById(champId) ?: continue
            val entry = buildsObj.optJSONObject(champId) ?: continue

            val bootId = entry.optString("bootItemId", champ.standardBuild.bootItemId)
                .takeIf { ItemCatalog.findById(it) != null } ?: champ.standardBuild.bootItemId
            val coreArr = entry.optJSONArray("coreItemIds")
            val coreList = mutableListOf<String>()
            if (coreArr != null) {
                for (i in 0 until coreArr.length()) {
                    val itemId = coreArr.optString(i, "")
                    if (ItemCatalog.findById(itemId) != null) coreList += itemId
                }
            }
            val finalCore = if (coreList.isNotEmpty()) coreList.take(5) else champ.standardBuild.coreItemIds

            val tierStr = entry.optString("tier", champ.baseTier.label).uppercase()
            val tier = ChampionTier.entries.firstOrNull { it.label == tierStr } ?: champ.baseTier

            val current = baseline[champ.id]!!
            baseline[champ.id] = current.copy(
                tier = tier,
                winRate = entry.optDouble("winRate", current.winRate),
                pickRate = entry.optDouble("pickRate", current.pickRate),
                banRate = entry.optDouble("banRate", current.banRate),
                activeBuildVariant = champ.standardBuild.copy(
                    variantName = entry.optString("variantName", "Custom Feed Meta"),
                    contextTag = "Synced Feed",
                    bootItemId = bootId,
                    coreItemIds = finalCore,
                    keystone = entry.optString("keystone", champ.standardBuild.keystone)
                ),
                metaShiftReason = "Synced from custom meta builds JSON feed"
            )
            updatedCount++
        }

        return LiveMetaSyncResult(
            champions = fullRoster,
            metaMap = baseline,
            updatedCount = updatedCount,
            discoveredCount = 0,
            sourceLabel = "Custom Meta Feed",
            patchLabel = patch,
            syncedEpochMs = nowMs
        )
    }
}
