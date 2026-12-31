package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChampionCatalog
import com.example.data.DraftAnalyzer
import com.example.data.ItemCatalog
import com.example.data.RiftPreferencesStore
import com.example.data.WildRiftMetaSyncService
import com.example.model.Champion
import com.example.model.DraftAnalysis
import com.example.model.DraftSide
import com.example.model.DraftState
import com.example.model.ItemStats
import com.example.model.Lane
import com.example.model.LiveChampionMeta
import com.example.model.MetaSyncState
import com.example.model.SavedCustomBuild
import com.example.model.SyncIntervalHours
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.roundToInt

data class SimulatedCombatStats(
    val maxHealth: Int,
    val attackDamage: Int,
    val abilityPower: Int,
    val armor: Int,
    val magicResist: Int,
    val attackSpeed: Float,
    val critRatePercent: Int,
    val abilityHaste: Int,
    val armorPenPercent: Int,
    val flatArmorPen: Int,
    val magicPenPercent: Int,
    val vampPercent: Int,
    val moveSpeed: Int,
    val totalGold: Int
)

data class RiftAtlasUiState(
    val champions: List<Champion> = ChampionCatalog.allChampions,
    val liveMeta: Map<String, LiveChampionMeta> = ChampionCatalog.defaultMetaMap(),
    val metaSync: MetaSyncState = MetaSyncState(),
    val favoriteIds: Set<String> = emptySet(),
    val savedBuilds: List<SavedCustomBuild> = emptyList(),
    // Build Forge state
    val buildChampionId: String = "ahri",
    val buildChampionLevel: Int = 12,
    val equippedBootId: String? = ChampionCatalog.findById("ahri")?.standardBuild?.bootItemId,
    val equippedItemIds: List<String?> = ChampionCatalog.findById("ahri")?.standardBuild?.coreItemIds?.take(5)
        ?: List(5) { null },
    val activeBuildSlot: Int = 0, // -1 = Boots, 0..4 = Core slots
    val buildSyncedVariantLabel: String? = ChampionCatalog.findById("ahri")?.standardBuild?.variantName,
    val isBuildModifiedManually: Boolean = false,
    // Draft Lab state
    val draftState: DraftState = DraftState(),
    val draftAnalysis: DraftAnalysis = DraftAnalyzer.analyze(DraftState(), ChampionCatalog.defaultMetaMap()),
    // Transient feedback
    val snackbarMessage: String? = null
) {
    val selectedBuildChampion: Champion
        get() = ChampionCatalog.findById(buildChampionId) ?: champions.first()

    fun computeSimulatedStats(): SimulatedCombatStats {
        val champ = selectedBuildChampion
        val base = champ.baseStats
        val lvlDelta = (buildChampionLevel - 1).coerceIn(0, 14)

        val equippedItems = buildList {
            ItemCatalog.findById(equippedBootId)?.let { add(it) }
            equippedItemIds.mapNotNull { ItemCatalog.findById(it) }.forEach { add(it) }
        }

        val itemTotals = equippedItems.fold(ItemStats()) { acc, item -> acc + item.stats }
        val hasDeathcap = equippedItems.any { it.id == "rabadons_deathcap" }
        val deathcapMultiplier = if (hasDeathcap) 1.20f + (lvlDelta * 0.017f) else 1f
        val effectiveAp = (itemTotals.abilityPower * deathcapMultiplier).roundToInt()

        // Yasuo doubles crit rate from items (capped at 100%)
        val rawCrit = if (champ.id == "yasuo") itemTotals.critRatePercent * 2 else itemTotals.critRatePercent
        val totalAsBonus = (base.attackSpeedPerLevelPercent * lvlDelta) + itemTotals.attackSpeedPercent
        val effectiveAs = (base.baseAttackSpeed * (1f + totalAsBonus / 100f)).coerceAtMost(2.5f)

        return SimulatedCombatStats(
            maxHealth = base.healthBase + (base.healthPerLevel * lvlDelta) + itemTotals.health,
            attackDamage = base.adBase + (base.adPerLevel * lvlDelta) + itemTotals.attackDamage,
            abilityPower = effectiveAp,
            armor = base.armorBase + (base.armorPerLevel * lvlDelta) + itemTotals.armor,
            magicResist = base.mrBase + (base.mrPerLevel * lvlDelta) + itemTotals.magicResist,
            attackSpeed = effectiveAs,
            critRatePercent = rawCrit.coerceAtMost(100),
            abilityHaste = itemTotals.abilityHaste,
            armorPenPercent = itemTotals.armorPenPercent,
            flatArmorPen = itemTotals.flatArmorPen,
            magicPenPercent = itemTotals.magicPenPercent,
            vampPercent = itemTotals.vampPercent,
            moveSpeed = base.moveSpeed + itemTotals.moveSpeed,
            totalGold = equippedItems.sumOf { it.goldCost }
        )
    }
}

class RiftAtlasViewModel(application: Application) : AndroidViewModel(application) {

    private val store = RiftPreferencesStore(application.applicationContext)
    private val syncService = WildRiftMetaSyncService()

    private val _uiState = MutableStateFlow(RiftAtlasUiState())
    val uiState: StateFlow<RiftAtlasUiState> = _uiState.asStateFlow()

    init {
        observePersistence()
        bootstrapMetaAutoUpdate()
    }

    private fun observePersistence() {
        viewModelScope.launch {
            store.favoriteChampionIds.collect { favs ->
                _uiState.update { it.copy(favoriteIds = favs) }
            }
        }
        viewModelScope.launch {
            store.savedBuilds.collect { builds ->
                _uiState.update { it.copy(savedBuilds = builds) }
            }
        }
        viewModelScope.launch {
            store.metaSettingsFlow.collect { savedMeta ->
                _uiState.update { current ->
                    current.copy(
                        metaSync = current.metaSync.copy(
                            autoUpdateEnabled = savedMeta.autoUpdateEnabled,
                            syncInterval = savedMeta.syncInterval,
                            customFeedUrl = savedMeta.customFeedUrl,
                            lastSyncedEpochMs = maxOf(current.metaSync.lastSyncedEpochMs, savedMeta.lastSyncedEpochMs),
                            sourceLabel = if (current.metaSync.lastSyncedEpochMs > savedMeta.lastSyncedEpochMs) {
                                current.metaSync.sourceLabel
                            } else {
                                savedMeta.sourceLabel
                            },
                            patchLabel = if (current.metaSync.lastSyncedEpochMs > savedMeta.lastSyncedEpochMs) {
                                current.metaSync.patchLabel
                            } else {
                                savedMeta.patchLabel
                            },
                            liveChampionsUpdatedCount = maxOf(
                                current.metaSync.liveChampionsUpdatedCount,
                                savedMeta.liveChampionsUpdatedCount
                            )
                        )
                    )
                }
            }
        }
    }

    private fun bootstrapMetaAutoUpdate() {
        viewModelScope.launch {
            // 1. Restore cached live meta snapshot immediately if available
            val cached = store.loadCachedLiveMeta()
            if (cached != null) {
                applyMetaMapToState(cached, updateActiveBuildIfUnmodified = true)
            }

            // 2. Check auto-update policy and staleness threshold
            val settings = store.metaSettingsFlow.first()
            if (settings.autoUpdateEnabled) {
                val now = System.currentTimeMillis()
                val staleMs = settings.syncInterval.hours * 3_600_000L
                val isStale = settings.lastSyncedEpochMs == 0L ||
                    settings.syncInterval == SyncIntervalHours.ON_LAUNCH ||
                    (now - settings.lastSyncedEpochMs) >= staleMs
                if (isStale) {
                    syncLatestMeta(userInitiated = false, customFeedOverride = settings.customFeedUrl)
                }
            }
        }
    }

    fun syncLatestMeta(userInitiated: Boolean = true, customFeedOverride: String? = null) {
        if (_uiState.value.metaSync.isSyncing) return
        val feedUrl = customFeedOverride ?: _uiState.value.metaSync.customFeedUrl

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    metaSync = it.metaSync.copy(
                        isSyncing = true,
                        lastError = null
                    )
                )
            }

            val result = syncService.fetchLatestMeta(feedUrl)
            result.onSuccess { syncData ->
                store.persistLiveMetaResult(syncData)
                applyMetaMapToState(
                    champions = syncData.champions,
                    metaMap = syncData.metaMap,
                    updateActiveBuildIfUnmodified = true
                )
                _uiState.update { current ->
                    current.copy(
                        metaSync = current.metaSync.copy(
                            isSyncing = false,
                            lastSyncedEpochMs = syncData.syncedEpochMs,
                            sourceLabel = syncData.sourceLabel,
                            patchLabel = syncData.patchLabel,
                            liveChampionsUpdatedCount = syncData.updatedCount,
                            lastError = null
                        ),
                        snackbarMessage = if (userInitiated) {
                            val extra = if (syncData.discoveredCount > 0) " (+${syncData.discoveredCount} new)" else ""
                            "Updated ${syncData.updatedCount} champions$extra from ${syncData.sourceLabel}"
                        } else {
                            null
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update { current ->
                    current.copy(
                        metaSync = current.metaSync.copy(
                            isSyncing = false,
                            lastError = err.message ?: "Meta sync failed — using cached meta"
                        ),
                        snackbarMessage = if (userInitiated) {
                            "Offline or feed unreachable — kept cached meta builds"
                        } else {
                            null
                        }
                    )
                }
            }
        }
    }

    fun updateMetaSyncSettings(
        autoUpdateEnabled: Boolean,
        interval: SyncIntervalHours,
        customFeedUrl: String,
        syncNow: Boolean
    ) {
        viewModelScope.launch {
            store.updateSyncSettings(autoUpdateEnabled, interval, customFeedUrl)
            _uiState.update {
                it.copy(
                    metaSync = it.metaSync.copy(
                        autoUpdateEnabled = autoUpdateEnabled,
                        syncInterval = interval,
                        customFeedUrl = customFeedUrl.trim()
                    )
                )
            }
            if (syncNow) {
                syncLatestMeta(userInitiated = true, customFeedOverride = customFeedUrl.trim())
            } else {
                _uiState.update { it.copy(snackbarMessage = "Auto-update preferences saved") }
            }
        }
    }

    private fun applyMetaMapToState(
        metaMap: Map<String, LiveChampionMeta>,
        updateActiveBuildIfUnmodified: Boolean,
        champions: List<Champion> = ChampionCatalog.allChampions
    ) {
        _uiState.update { current ->
            val updatedDraftAnalysis = DraftAnalyzer.analyze(current.draftState, metaMap)
            if (updateActiveBuildIfUnmodified && !current.isBuildModifiedManually) {
                val variant = metaMap[current.buildChampionId]?.activeBuildVariant
                if (variant != null) {
                    val paddedItems = List(5) { idx -> variant.coreItemIds.getOrNull(idx) }
                    return@update current.copy(
                        champions = champions,
                        liveMeta = metaMap,
                        draftAnalysis = updatedDraftAnalysis,
                        equippedBootId = variant.bootItemId,
                        equippedItemIds = paddedItems,
                        buildSyncedVariantLabel = variant.variantName
                    )
                }
            }
            current.copy(
                champions = champions,
                liveMeta = metaMap,
                draftAnalysis = updatedDraftAnalysis
            )
        }
    }

    fun toggleFavorite(championId: String) {
        viewModelScope.launch {
            store.toggleFavorite(championId)
        }
    }

    // ==================== BUILD FORGE ACTIONS ====================

    fun selectBuildChampion(championId: String, loadLiveMeta: Boolean = true) {
        val champ = ChampionCatalog.findById(championId) ?: return
        val meta = _uiState.value.liveMeta[championId]
        val variant = meta?.activeBuildVariant ?: champ.standardBuild

        _uiState.update { current ->
            if (loadLiveMeta) {
                current.copy(
                    buildChampionId = championId,
                    equippedBootId = variant.bootItemId,
                    equippedItemIds = List(5) { idx -> variant.coreItemIds.getOrNull(idx) },
                    activeBuildSlot = 0,
                    buildSyncedVariantLabel = variant.variantName,
                    isBuildModifiedManually = false
                )
            } else {
                current.copy(buildChampionId = championId)
            }
        }
    }

    fun setBuildChampionLevel(level: Int) {
        _uiState.update { it.copy(buildChampionLevel = level.coerceIn(1, 15)) }
    }

    fun selectBuildSlot(slotIndex: Int) {
        _uiState.update { it.copy(activeBuildSlot = slotIndex.coerceIn(-1, 4)) }
    }

    fun equipItemInActiveSlot(itemId: String) {
        val item = ItemCatalog.findById(itemId) ?: return
        _uiState.update { current ->
            if (item.isBoot || current.activeBuildSlot == -1) {
                if (!item.isBoot) {
                    // Auto-route non-boot item into first empty or slot 0
                    val targetSlot = current.equippedItemIds.indexOfFirst { it == null }.takeIf { it >= 0 } ?: 0
                    val nextList = current.equippedItemIds.toMutableList()
                    nextList[targetSlot] = item.id
                    current.copy(
                        equippedItemIds = nextList,
                        activeBuildSlot = (targetSlot + 1).coerceAtMost(4),
                        buildSyncedVariantLabel = null,
                        isBuildModifiedManually = true
                    )
                } else {
                    current.copy(
                        equippedBootId = item.id,
                        activeBuildSlot = if (current.activeBuildSlot == -1) 0 else current.activeBuildSlot,
                        buildSyncedVariantLabel = null,
                        isBuildModifiedManually = true
                    )
                }
            } else {
                val nextList = current.equippedItemIds.toMutableList()
                val targetSlot = current.activeBuildSlot.coerceIn(0, 4)
                nextList[targetSlot] = item.id
                val nextSlot = if (targetSlot < 4) targetSlot + 1 else targetSlot
                current.copy(
                    equippedItemIds = nextList,
                    activeBuildSlot = nextSlot,
                    buildSyncedVariantLabel = null,
                    isBuildModifiedManually = true
                )
            }
        }
    }

    fun clearBuildSlot(slotIndex: Int) {
        _uiState.update { current ->
            if (slotIndex == -1) {
                current.copy(
                    equippedBootId = null,
                    activeBuildSlot = -1,
                    buildSyncedVariantLabel = null,
                    isBuildModifiedManually = true
                )
            } else if (slotIndex in 0..4) {
                val nextList = current.equippedItemIds.toMutableList()
                nextList[slotIndex] = null
                current.copy(
                    equippedItemIds = nextList,
                    activeBuildSlot = slotIndex,
                    buildSyncedVariantLabel = null,
                    isBuildModifiedManually = true
                )
            } else {
                current
            }
        }
    }

    fun loadLatestMetaBuildForCurrentChampion() {
        val current = _uiState.value
        val champ = current.selectedBuildChampion
        val variant = current.liveMeta[champ.id]?.activeBuildVariant ?: champ.standardBuild
        _uiState.update {
            it.copy(
                equippedBootId = variant.bootItemId,
                equippedItemIds = List(5) { idx -> variant.coreItemIds.getOrNull(idx) },
                buildSyncedVariantLabel = variant.variantName,
                isBuildModifiedManually = false,
                snackbarMessage = "Loaded ${variant.variantName} for ${champ.name}"
            )
        }
    }

    fun loadBuildVariant(variant: com.example.model.ChampionBuildVariant) {
        _uiState.update {
            it.copy(
                equippedBootId = variant.bootItemId,
                equippedItemIds = List(5) { idx -> variant.coreItemIds.getOrNull(idx) },
                buildSyncedVariantLabel = variant.variantName,
                isBuildModifiedManually = false,
                snackbarMessage = "Loaded ${variant.variantName}"
            )
        }
    }

    fun clearAllBuildSlots() {
        _uiState.update {
            it.copy(
                equippedBootId = null,
                equippedItemIds = List(5) { null },
                activeBuildSlot = -1,
                buildSyncedVariantLabel = null,
                isBuildModifiedManually = true
            )
        }
    }

    fun saveCurrentBuild(customName: String) {
        val state = _uiState.value
        val trimmed = customName.trim().ifBlank { "${state.selectedBuildChampion.name} Custom Build" }
        val build = SavedCustomBuild(
            id = UUID.randomUUID().toString(),
            name = trimmed,
            championId = state.buildChampionId,
            bootItemId = state.equippedBootId,
            itemIds = state.equippedItemIds,
            createdAtMs = System.currentTimeMillis()
        )
        viewModelScope.launch {
            store.saveCustomBuild(build)
            _uiState.update { it.copy(snackbarMessage = "Saved \"$trimmed\"") }
        }
    }

    fun loadSavedBuild(build: SavedCustomBuild) {
        _uiState.update {
            it.copy(
                buildChampionId = build.championId,
                equippedBootId = build.bootItemId,
                equippedItemIds = List(5) { idx -> build.itemIds.getOrNull(idx) },
                buildSyncedVariantLabel = build.name,
                isBuildModifiedManually = true,
                snackbarMessage = "Loaded \"${build.name}\""
            )
        }
    }

    fun deleteSavedBuild(buildId: String) {
        viewModelScope.launch {
            store.deleteCustomBuild(buildId)
        }
    }

    // ==================== DRAFT LAB ACTIONS ====================

    fun setDraftPick(side: DraftSide, lane: Lane, championId: String) {
        _uiState.update { current ->
            val cleanedAlly = current.draftState.allyPicks.filterValues { it != championId }.toMutableMap()
            val cleanedEnemy = current.draftState.enemyPicks.filterValues { it != championId }.toMutableMap()
            if (side == DraftSide.ALLY) {
                cleanedAlly[lane] = championId
            } else {
                cleanedEnemy[lane] = championId
            }
            val nextDraft = current.draftState.copy(
                allyPicks = cleanedAlly,
                enemyPicks = cleanedEnemy,
                allyBans = current.draftState.allyBans - championId,
                enemyBans = current.draftState.enemyBans - championId
            )
            current.copy(
                draftState = nextDraft,
                draftAnalysis = DraftAnalyzer.analyze(nextDraft, current.liveMeta)
            )
        }
    }

    fun clearDraftPick(side: DraftSide, lane: Lane) {
        _uiState.update { current ->
            val nextDraft = if (side == DraftSide.ALLY) {
                current.draftState.copy(allyPicks = current.draftState.allyPicks - lane)
            } else {
                current.draftState.copy(enemyPicks = current.draftState.enemyPicks - lane)
            }
            current.copy(
                draftState = nextDraft,
                draftAnalysis = DraftAnalyzer.analyze(nextDraft, current.liveMeta)
            )
        }
    }

    fun addDraftBan(side: DraftSide, championId: String) {
        _uiState.update { current ->
            val currentList = if (side == DraftSide.ALLY) current.draftState.allyBans else current.draftState.enemyBans
            if (championId in currentList || currentList.size >= 3) return@update current
            val nextDraft = if (side == DraftSide.ALLY) {
                current.draftState.copy(allyBans = currentList + championId)
            } else {
                current.draftState.copy(enemyBans = currentList + championId)
            }
            current.copy(
                draftState = nextDraft,
                draftAnalysis = DraftAnalyzer.analyze(nextDraft, current.liveMeta)
            )
        }
    }

    fun removeDraftBan(side: DraftSide, championId: String) {
        _uiState.update { current ->
            val nextDraft = if (side == DraftSide.ALLY) {
                current.draftState.copy(allyBans = current.draftState.allyBans - championId)
            } else {
                current.draftState.copy(enemyBans = current.draftState.enemyBans - championId)
            }
            current.copy(
                draftState = nextDraft,
                draftAnalysis = DraftAnalyzer.analyze(nextDraft, current.liveMeta)
            )
        }
    }

    fun autoFillSampleDraft() {
        val sample = DraftState(
            allyPicks = mapOf(
                Lane.BARON to "darius",
                Lane.JUNGLE to "lee_sin",
                Lane.MID to "yasuo",
                Lane.DRAGON to "kaisa",
                Lane.SUPPORT to "braum"
            ),
            enemyPicks = mapOf(
                Lane.BARON to "fiora",
                Lane.JUNGLE to "evelynn",
                Lane.MID to "ahri",
                Lane.DRAGON to "jinx",
                Lane.SUPPORT to "lux"
            ),
            allyBans = listOf("zed", "vi", "caitlyn"),
            enemyBans = listOf("thresh", "orianna", "camille")
        )
        _uiState.update { current ->
            current.copy(
                draftState = sample,
                draftAnalysis = DraftAnalyzer.analyze(sample, current.liveMeta)
            )
        }
    }

    fun resetDraft() {
        val empty = DraftState()
        _uiState.update { current ->
            current.copy(
                draftState = empty,
                draftAnalysis = DraftAnalyzer.analyze(empty, current.liveMeta)
            )
        }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
