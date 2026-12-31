package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ChampionBuildVariant
import com.example.model.ChampionTier
import com.example.model.LiveChampionMeta
import com.example.model.MetaSyncState
import com.example.model.SavedCustomBuild
import com.example.model.SyncIntervalHours
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.riftDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "rift_atlas_prefs"
)

class RiftPreferencesStore(private val context: Context) {

    private object Keys {
        val FAVORITES = stringSetPreferencesKey("favorite_champions")
        val SAVED_BUILDS_JSON = stringPreferencesKey("saved_builds_json")
        val AUTO_UPDATE_ENABLED = booleanPreferencesKey("meta_auto_update_enabled")
        val SYNC_INTERVAL_HOURS = intPreferencesKey("meta_sync_interval_hours")
        val CUSTOM_FEED_URL = stringPreferencesKey("meta_custom_feed_url")
        val LAST_SYNC_EPOCH_MS = longPreferencesKey("meta_last_sync_epoch_ms")
        val LAST_SOURCE_LABEL = stringPreferencesKey("meta_last_source_label")
        val LAST_PATCH_LABEL = stringPreferencesKey("meta_last_patch_label")
        val LAST_UPDATED_COUNT = intPreferencesKey("meta_last_updated_count")
        val CACHED_LIVE_META_JSON = stringPreferencesKey("cached_live_meta_json")
    }

    val favoriteChampionIds: Flow<Set<String>> = context.riftDataStore.data
        .map { prefs -> prefs[Keys.FAVORITES] ?: emptySet() }

    val savedBuilds: Flow<List<SavedCustomBuild>> = context.riftDataStore.data
        .map { prefs -> decodeSavedBuilds(prefs[Keys.SAVED_BUILDS_JSON]) }

    val metaSettingsFlow: Flow<MetaSyncState> = context.riftDataStore.data
        .map { prefs ->
            val intervalHours = prefs[Keys.SYNC_INTERVAL_HOURS] ?: SyncIntervalHours.SIX_HOURS.hours
            val interval = SyncIntervalHours.entries.firstOrNull { it.hours == intervalHours }
                ?: SyncIntervalHours.SIX_HOURS
            MetaSyncState(
                autoUpdateEnabled = prefs[Keys.AUTO_UPDATE_ENABLED] ?: true,
                syncInterval = interval,
                customFeedUrl = prefs[Keys.CUSTOM_FEED_URL] ?: "",
                lastSyncedEpochMs = prefs[Keys.LAST_SYNC_EPOCH_MS] ?: 0L,
                sourceLabel = prefs[Keys.LAST_SOURCE_LABEL] ?: "Bundled Meta Baseline",
                patchLabel = prefs[Keys.LAST_PATCH_LABEL] ?: "Wild Rift Live Meta",
                liveChampionsUpdatedCount = prefs[Keys.LAST_UPDATED_COUNT] ?: 0
            )
        }

    suspend fun loadCachedLiveMeta(): Map<String, LiveChampionMeta>? {
        val raw = context.riftDataStore.data.first()[Keys.CACHED_LIVE_META_JSON] ?: return null
        return decodeLiveMeta(raw)
    }

    suspend fun toggleFavorite(championId: String) {
        context.riftDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES] ?: emptySet()
            prefs[Keys.FAVORITES] = if (championId in current) current - championId else current + championId
        }
    }

    suspend fun saveCustomBuild(build: SavedCustomBuild) {
        context.riftDataStore.edit { prefs ->
            val current = decodeSavedBuilds(prefs[Keys.SAVED_BUILDS_JSON]).toMutableList()
            current.removeAll { it.id == build.id }
            current.add(0, build)
            prefs[Keys.SAVED_BUILDS_JSON] = encodeSavedBuilds(current.take(25))
        }
    }

    suspend fun deleteCustomBuild(buildId: String) {
        context.riftDataStore.edit { prefs ->
            val updated = decodeSavedBuilds(prefs[Keys.SAVED_BUILDS_JSON]).filterNot { it.id == buildId }
            prefs[Keys.SAVED_BUILDS_JSON] = encodeSavedBuilds(updated)
        }
    }

    suspend fun updateSyncSettings(
        autoUpdateEnabled: Boolean,
        interval: SyncIntervalHours,
        customFeedUrl: String
    ) {
        context.riftDataStore.edit { prefs ->
            prefs[Keys.AUTO_UPDATE_ENABLED] = autoUpdateEnabled
            prefs[Keys.SYNC_INTERVAL_HOURS] = interval.hours
            prefs[Keys.CUSTOM_FEED_URL] = customFeedUrl.trim()
        }
    }

    suspend fun persistLiveMetaResult(result: LiveMetaSyncResult) {
        context.riftDataStore.edit { prefs ->
            prefs[Keys.LAST_SYNC_EPOCH_MS] = result.syncedEpochMs
            prefs[Keys.LAST_SOURCE_LABEL] = result.sourceLabel
            prefs[Keys.LAST_PATCH_LABEL] = result.patchLabel
            prefs[Keys.LAST_UPDATED_COUNT] = result.updatedCount
            prefs[Keys.CACHED_LIVE_META_JSON] = encodeLiveMeta(result.metaMap)
        }
    }

    private fun encodeSavedBuilds(builds: List<SavedCustomBuild>): String {
        val arr = JSONArray()
        builds.forEach { b ->
            val obj = JSONObject().apply {
                put("id", b.id)
                put("name", b.name)
                put("championId", b.championId)
                put("bootItemId", b.bootItemId ?: "")
                put("createdAtMs", b.createdAtMs)
                val itemsArr = JSONArray()
                b.itemIds.forEach { itemsArr.put(it ?: "") }
                put("itemIds", itemsArr)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun decodeSavedBuilds(raw: String?): List<SavedCustomBuild> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val itemsArr = obj.optJSONArray("itemIds")
                    val slots = MutableList<String?>(5) { null }
                    if (itemsArr != null) {
                        for (j in 0 until minOf(5, itemsArr.length())) {
                            slots[j] = itemsArr.optString(j, "").ifBlank { null }
                        }
                    }
                    add(
                        SavedCustomBuild(
                            id = obj.optString("id"),
                            name = obj.optString("name"),
                            championId = obj.optString("championId"),
                            bootItemId = obj.optString("bootItemId", "").ifBlank { null },
                            itemIds = slots,
                            createdAtMs = obj.optLong("createdAtMs", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeLiveMeta(metaMap: Map<String, LiveChampionMeta>): String {
        val root = JSONObject()
        metaMap.forEach { (champId, meta) ->
            val v = meta.activeBuildVariant
            val variantObj = JSONObject().apply {
                put("variantName", v.variantName)
                put("contextTag", v.contextTag)
                put("bootItemId", v.bootItemId)
                put("keystone", v.keystone)
                put("coreItemIds", JSONArray(v.coreItemIds))
                put("secondaryRunes", JSONArray(v.secondaryRunes))
                put("spells", JSONArray(v.spells))
            }
            val obj = JSONObject().apply {
                put("tier", meta.tier.name)
                put("winRate", meta.winRate)
                put("pickRate", meta.pickRate)
                put("banRate", meta.banRate)
                put("isFreeRotation", meta.isFreeRotation)
                put("metaShiftReason", meta.metaShiftReason ?: "")
                put("variant", variantObj)
            }
            root.put(champId, obj)
        }
        return root.toString()
    }

    private fun decodeLiveMeta(raw: String): Map<String, LiveChampionMeta>? {
        return runCatching {
            val root = JSONObject(raw)
            val result = ChampionCatalog.defaultMetaMap().toMutableMap()
            val keys = root.keys()
            while (keys.hasNext()) {
                val champId = keys.next()
                val champ = ChampionCatalog.findById(champId) ?: continue
                val obj = root.optJSONObject(champId) ?: continue
                val vObj = obj.optJSONObject("variant")
                val variant = if (vObj != null) {
                    val core = jsonArrayToList(vObj.optJSONArray("coreItemIds"))
                        .ifEmpty { champ.standardBuild.coreItemIds }
                    val sec = jsonArrayToList(vObj.optJSONArray("secondaryRunes"))
                        .ifEmpty { champ.standardBuild.secondaryRunes }
                    val spells = jsonArrayToList(vObj.optJSONArray("spells"))
                        .ifEmpty { champ.standardBuild.spells }
                    ChampionBuildVariant(
                        variantName = vObj.optString("variantName", champ.standardBuild.variantName),
                        contextTag = vObj.optString("contextTag", champ.standardBuild.contextTag),
                        bootItemId = vObj.optString("bootItemId", champ.standardBuild.bootItemId),
                        coreItemIds = core,
                        keystone = vObj.optString("keystone", champ.standardBuild.keystone),
                        secondaryRunes = sec,
                        spells = spells
                    )
                } else {
                    champ.standardBuild
                }

                val tier = runCatching { ChampionTier.valueOf(obj.optString("tier")) }
                    .getOrDefault(champ.baseTier)

                result[champId] = LiveChampionMeta(
                    championId = champId,
                    tier = tier,
                    winRate = obj.optDouble("winRate", 50.0),
                    pickRate = obj.optDouble("pickRate", 8.0),
                    banRate = obj.optDouble("banRate", 5.0),
                    isFreeRotation = obj.optBoolean("isFreeRotation", false),
                    activeBuildVariant = variant,
                    metaShiftReason = obj.optString("metaShiftReason", "").ifBlank { null }
                )
            }
            result
        }.getOrNull()
    }

    private fun jsonArrayToList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val s = arr.optString(i, "")
                if (s.isNotBlank()) add(s)
            }
        }
    }
}
