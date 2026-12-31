package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChampionCatalog
import com.example.data.ItemCatalog
import com.example.model.ChampionBuildVariant
import com.example.model.ItemCategory
import com.example.model.RiftItem
import com.example.model.SavedCustomBuild
import com.example.ui.components.ChampionMonogramBadge
import com.example.ui.components.HeroArtworkBanner
import com.example.ui.components.MetaSyncStatusBar
import com.example.ui.components.StatBarRow
import com.example.ui.theme.RiftTheme
import com.example.viewmodel.RiftAtlasUiState
import com.example.viewmodel.SimulatedCombatStats
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BuildForgeScreen(
    uiState: RiftAtlasUiState,
    onSelectChampion: (String) -> Unit,
    onSetLevel: (Int) -> Unit,
    onSelectSlot: (Int) -> Unit,
    onEquipItem: (String) -> Unit,
    onClearSlot: (Int) -> Unit,
    onLoadLiveMeta: () -> Unit,
    onLoadVariant: (ChampionBuildVariant) -> Unit,
    onClearAll: () -> Unit,
    onSaveBuild: (String) -> Unit,
    onLoadSavedBuild: (SavedCustomBuild) -> Unit,
    onDeleteSavedBuild: (String) -> Unit,
    onSyncNow: () -> Unit,
    onOpenSyncSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategoryName by rememberSaveable { mutableStateOf(ItemCategory.ALL.name) }
    var itemSearch by rememberSaveable { mutableStateOf("") }
    var showChampionSheet by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showSavedBuildsSheet by remember { mutableStateOf(false) }

    val selectedCategory = remember(selectedCategoryName) {
        ItemCategory.entries.firstOrNull { it.name == selectedCategoryName } ?: ItemCategory.ALL
    }

    val champion = uiState.selectedBuildChampion
    val liveMeta = uiState.liveMeta[champion.id]
    val stats = remember(
        uiState.buildChampionId,
        uiState.buildChampionLevel,
        uiState.equippedBootId,
        uiState.equippedItemIds
    ) {
        uiState.computeSimulatedStats()
    }

    val filteredItems by remember(selectedCategory, itemSearch, uiState.activeBuildSlot) {
        derivedStateOf {
            ItemCatalog.allItems.filter { item ->
                val matchesCat = selectedCategory == ItemCategory.ALL || item.category == selectedCategory
                val q = itemSearch.trim().lowercase()
                val matchesSearch = q.isBlank() ||
                    item.name.lowercase().contains(q) ||
                    item.passiveName.lowercase().contains(q) ||
                    item.passiveDescription.lowercase().contains(q) ||
                    item.tags.any { it.lowercase().contains(q) }
                matchesCat && matchesSearch
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "forge_hero") {
            HeroArtworkBanner(
                drawableRes = R.drawable.img_forge_banner_1798758206415,
                contentDescription = stringResource(R.string.cd_forge_banner),
                title = stringResource(R.string.builds_hero_title),
                subtitle = stringResource(R.string.builds_hero_subtitle),
                badgeText = uiState.buildSyncedVariantLabel ?: "Custom Loadout"
            )
        }

        item(key = "forge_sync_bar") {
            MetaSyncStatusBar(
                metaSync = uiState.metaSync,
                onSyncNow = onSyncNow,
                onOpenSettings = onOpenSyncSettings
            )
        }

        // Champion & Level Selector Card
        item(key = "champion_selector") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("build_select_champion_row")
                            .clickable { showChampionSheet = true },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ChampionMonogramBadge(
                            champion = champion,
                            tier = liveMeta?.tier ?: champion.baseTier,
                            size = 50.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.builds_champion_select),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${champion.name} · ${champion.primaryLane.displayName}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Tap to switch champion target",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = stringResource(R.string.builds_total_gold_format, stats.totalGold),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Level Slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.builds_level_format, uiState.buildChampionLevel),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (uiState.isBuildModifiedManually) "Custom Path" else "Auto-Synced Meta",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (uiState.isBuildModifiedManually) MaterialTheme.colorScheme.onSurfaceVariant
                                else MaterialTheme.colorScheme.secondary
                            )
                        }
                        Slider(
                            value = uiState.buildChampionLevel.toFloat(),
                            onValueChange = { onSetLevel(it.roundToInt()) },
                            valueRange = 1f..15f,
                            steps = 13,
                            modifier = Modifier.testTag("build_level_slider")
                        )
                    }

                    // Situational Meta Preset Switcher
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item(key = "preset_live") {
                            FilterChip(
                                selected = !uiState.isBuildModifiedManually &&
                                    uiState.buildSyncedVariantLabel == liveMeta?.activeBuildVariant?.variantName,
                                onClick = onLoadLiveMeta,
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Live Meta") },
                                modifier = Modifier.testTag("preset_live_meta")
                            )
                        }
                        item(key = "preset_antitank") {
                            FilterChip(
                                selected = uiState.buildSyncedVariantLabel == champion.antiTankBuild.variantName,
                                onClick = { onLoadVariant(champion.antiTankBuild) },
                                label = { Text("Anti-Tank") },
                                modifier = Modifier.testTag("preset_anti_tank")
                            )
                        }
                        item(key = "preset_defensive") {
                            FilterChip(
                                selected = uiState.buildSyncedVariantLabel == champion.defensiveBuild.variantName,
                                onClick = { onLoadVariant(champion.defensiveBuild) },
                                label = { Text("Anti-Burst") },
                                modifier = Modifier.testTag("preset_anti_burst")
                            )
                        }
                    }
                }
            }
        }

        // 6-Slot Interactive Build Bar
        item(key = "build_slots") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.builds_equip_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Row 1: Boots + Slots 1-2
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BuildSlotCard(
                            label = stringResource(R.string.builds_slot_boots),
                            item = ItemCatalog.findById(uiState.equippedBootId),
                            isSelected = uiState.activeBuildSlot == -1,
                            onSelect = { onSelectSlot(-1) },
                            onClear = { onClearSlot(-1) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("build_slot_boots")
                        )
                        for (idx in 0..1) {
                            BuildSlotCard(
                                label = stringResource(R.string.builds_slot_item_format, idx + 1),
                                item = ItemCatalog.findById(uiState.equippedItemIds.getOrNull(idx)),
                                isSelected = uiState.activeBuildSlot == idx,
                                onSelect = { onSelectSlot(idx) },
                                onClear = { onClearSlot(idx) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("build_slot_$idx")
                            )
                        }
                    }
                    // Row 2: Slots 3-5
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (idx in 2..4) {
                            BuildSlotCard(
                                label = stringResource(R.string.builds_slot_item_format, idx + 1),
                                item = ItemCatalog.findById(uiState.equippedItemIds.getOrNull(idx)),
                                isSelected = uiState.activeBuildSlot == idx,
                                onSelect = { onSelectSlot(idx) },
                                onClear = { onClearSlot(idx) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("build_slot_$idx")
                            )
                        }
                    }

                    // Action Buttons Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showSaveDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("build_save_button")
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.builds_save_build), maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = { showSavedBuildsSheet = true },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("build_open_saved_button")
                        ) {
                            Icon(
                                Icons.Filled.FolderOpen,
                                contentDescription = stringResource(R.string.cd_saved_builds_sheet),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("${uiState.savedBuilds.size}")
                        }
                        OutlinedButton(
                            onClick = onClearAll,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("build_clear_all_button")
                        ) {
                            Text(stringResource(R.string.action_clear))
                        }
                    }
                }
            }
        }

        // Simulated Combat Stats Card
        item(key = "simulated_stats") {
            SimulatedStatsCard(stats = stats)
        }

        // Item Armory Header & Filters
        item(key = "armory_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.builds_catalog_title),
                    style = MaterialTheme.typography.titleLarge
                )
                OutlinedTextField(
                    value = itemSearch,
                    onValueChange = { itemSearch = it },
                    placeholder = { Text(stringResource(R.string.builds_search_hint)) },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.action_search))
                    },
                    trailingIcon = {
                        if (itemSearch.isNotEmpty()) {
                            IconButton(onClick = { itemSearch = "" }) {
                                Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.action_clear))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("build_item_search_input")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ItemCategory.entries, key = { it.name }) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategoryName = cat.name },
                            label = { Text(cat.label) },
                            modifier = Modifier.testTag("item_cat_${cat.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // Item List
        items(filteredItems, key = { it.id }) { item ->
            ArmoryItemRow(
                item = item,
                isEquipped = item.id == uiState.equippedBootId || item.id in uiState.equippedItemIds,
                onEquip = { onEquipItem(item.id) }
            )
        }
    }

    // Champion Picker Sheet
    if (showChampionSheet) {
        var champSearch by remember { mutableStateOf("") }
        val filteredChamps = remember(uiState.champions, champSearch) {
            val q = champSearch.trim().lowercase()
            if (q.isBlank()) uiState.champions
            else uiState.champions.filter {
                it.name.lowercase().contains(q) ||
                    it.primaryLane.displayName.lowercase().contains(q) ||
                    it.roleClass.lowercase().contains(q) ||
                    it.releaseStatus.badge.lowercase().contains(q)
            }
        }
        ModalBottomSheet(
            onDismissRequest = { showChampionSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(520.dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.builds_champion_select),
                    style = MaterialTheme.typography.headlineSmall
                )
                OutlinedTextField(
                    value = champSearch,
                    onValueChange = { champSearch = it },
                    placeholder = { Text(stringResource(R.string.picker_search_hint)) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (champSearch.isNotEmpty()) {
                            IconButton(onClick = { champSearch = "" }) {
                                Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.action_clear))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("build_champ_picker_search")
                )
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredChamps, key = { it.id }) { champ ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (champ.id == uiState.buildChampionId) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pick_build_champ_${champ.id}")
                                .clickable {
                                    onSelectChampion(champ.id)
                                    showChampionSheet = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ChampionMonogramBadge(
                                    champion = champ,
                                    tier = uiState.liveMeta[champ.id]?.tier ?: champ.baseTier,
                                    size = 44.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(champ.name, style = MaterialTheme.typography.titleMedium)
                                        if (champ.releaseStatus != com.example.model.ReleaseStatus.LIVE) {
                                            ReleaseStatusBadge(status = champ.releaseStatus)
                                        }
                                    }
                                    Text(
                                        "${champ.primaryLane.displayName} · ${champ.roleClass}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Save Build Dialog
    if (showSaveDialog) {
        var buildName by remember { mutableStateOf("${champion.name} Custom") }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text(stringResource(R.string.builds_save_dialog_title)) },
            text = {
                OutlinedTextField(
                    value = buildName,
                    onValueChange = { buildName = it },
                    placeholder = { Text(stringResource(R.string.builds_save_dialog_hint)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_build_name_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveBuild(buildName)
                        showSaveDialog = false
                    },
                    modifier = Modifier.testTag("confirm_save_build_button")
                ) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text(stringResource(R.string.action_close))
                }
            }
        )
    }

    // Saved Builds Sheet
    if (showSavedBuildsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSavedBuildsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.builds_saved_builds_title),
                    style = MaterialTheme.typography.headlineSmall
                )
                if (uiState.savedBuilds.isEmpty()) {
                    Text(
                        text = stringResource(R.string.builds_saved_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 18.dp)
                    )
                } else {
                    uiState.savedBuilds.forEach { saved ->
                        val cName = ChampionCatalog.findById(saved.championId)?.name ?: saved.championId
                        val codes = (listOfNotNull(saved.bootItemId) + saved.itemIds.filterNotNull())
                            .mapNotNull { ItemCatalog.findById(it)?.shortCode }
                            .joinToString(" · ")
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onLoadSavedBuild(saved)
                                    showSavedBuildsSheet = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(saved.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "$cName · $codes",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { onDeleteSavedBuild(saved.id) }) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = stringResource(R.string.action_delete),
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BuildSlotCard(
    label: String,
    item: RiftItem?,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    val bgColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    else MaterialTheme.colorScheme.surfaceContainerHigh

    Surface(
        modifier = modifier
            .height(78.dp)
            .clickable {
                if (isSelected && item != null) onClear() else onSelect()
            },
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.TopStart)
            )
            if (item != null) {
                Column(
                    modifier = Modifier.align(Alignment.BottomStart),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = item.shortCode,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
private fun SimulatedStatsCard(stats: SimulatedCombatStats) {
    val riftColors = RiftTheme.colors

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.builds_stats_title),
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatBarRow("Max Health", "${stats.maxHealth}", stats.maxHealth / 4200f, riftColors.sustain)
                    StatBarRow("Attack Damage", "${stats.attackDamage}", stats.attackDamage / 380f, riftColors.physical)
                    StatBarRow("Ability Power", "${stats.abilityPower}", stats.abilityPower / 750f, riftColors.magic)
                    StatBarRow("Armor", "${stats.armor}", stats.armor / 300f, MaterialTheme.colorScheme.primary)
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatBarRow("Magic Resist", "${stats.magicResist}", stats.magicResist / 220f, MaterialTheme.colorScheme.secondary)
                    StatBarRow("Attack Speed", String.format("%.2f", stats.attackSpeed), stats.attackSpeed / 2.5f, riftColors.warning)
                    StatBarRow("Crit / Haste", "${stats.critRatePercent}% / ${stats.abilityHaste}", (stats.critRatePercent + stats.abilityHaste) / 160f, MaterialTheme.colorScheme.tertiary)
                    StatBarRow("Move Speed", "${stats.moveSpeed}", (stats.moveSpeed - 280) / 180f, MaterialTheme.colorScheme.secondary)
                }
            }

            // Secondary Pen & Vamp summary pill row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (stats.armorPenPercent > 0 || stats.flatArmorPen > 0) {
                    StatMiniTag("Arm Pen ${stats.armorPenPercent}% / +${stats.flatArmorPen}")
                }
                if (stats.magicPenPercent > 0) {
                    StatMiniTag("Magic Pen ${stats.magicPenPercent}%")
                }
                if (stats.vampPercent > 0) {
                    StatMiniTag("Vamp ${stats.vampPercent}%")
                }
            }
        }
    }
}

@Composable
private fun StatMiniTag(text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ArmoryItemRow(
    item: RiftItem,
    isEquipped: Boolean,
    onEquip: () -> Unit
) {
    val riftColors = RiftTheme.colors
    val catAccent = when (item.category) {
        ItemCategory.PHYSICAL -> riftColors.physical
        ItemCategory.MAGIC -> riftColors.magic
        ItemCategory.DEFENSE -> riftColors.sustain
        ItemCategory.BOOTS -> MaterialTheme.colorScheme.secondary
        ItemCategory.ALL -> MaterialTheme.colorScheme.primary
    }

    val statChips = remember(item.id) {
        buildList {
            if (item.stats.attackDamage > 0) add("+${item.stats.attackDamage} AD")
            if (item.stats.abilityPower > 0) add("+${item.stats.abilityPower} AP")
            if (item.stats.health > 0) add("+${item.stats.health} HP")
            if (item.stats.armor > 0) add("+${item.stats.armor} AR")
            if (item.stats.magicResist > 0) add("+${item.stats.magicResist} MR")
            if (item.stats.attackSpeedPercent > 0) add("+${item.stats.attackSpeedPercent}% AS")
            if (item.stats.critRatePercent > 0) add("+${item.stats.critRatePercent}% Crit")
            if (item.stats.abilityHaste > 0) add("+${item.stats.abilityHaste} AH")
            if (item.stats.armorPenPercent > 0) add("+${item.stats.armorPenPercent}% APen")
            if (item.stats.flatArmorPen > 0) add("+${item.stats.flatArmorPen} Leth")
            if (item.stats.magicPenPercent > 0) add("+${item.stats.magicPenPercent}% MPen")
            if (item.stats.vampPercent > 0) add("+${item.stats.vampPercent}% Vamp")
            if (item.stats.moveSpeed > 0) add("+${item.stats.moveSpeed} MS")
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("armory_item_${item.id}")
            .clickable(onClick = onEquip),
        shape = RoundedCornerShape(16.dp),
        color = if (isEquipped) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
        else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = 1.dp,
            color = if (isEquipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = catAccent.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, catAccent.copy(alpha = 0.6f)),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = item.shortCode,
                        style = MaterialTheme.typography.labelMedium,
                        color = catAccent,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${item.goldCost}g",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    statChips.forEach { stat ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = stat,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${item.passiveName}: ${item.passiveDescription}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
