package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChampionCatalog
import com.example.data.DraftAnalyzer
import com.example.model.Champion
import com.example.model.DraftAnalysis
import com.example.model.DraftInsight
import com.example.model.DraftPickSuggestion
import com.example.model.DraftSide
import com.example.model.InsightSeverity
import com.example.model.Lane
import com.example.ui.components.ChampionMonogramBadge
import com.example.ui.components.HeroArtworkBanner
import com.example.ui.components.StatBarRow
import com.example.ui.theme.RiftTheme
import com.example.viewmodel.RiftAtlasUiState

private sealed interface DraftPickerTarget {
    data class Pick(val side: DraftSide, val lane: Lane) : DraftPickerTarget
    data class Ban(val side: DraftSide) : DraftPickerTarget
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DraftLabScreen(
    uiState: RiftAtlasUiState,
    onSetPick: (DraftSide, Lane, String) -> Unit,
    onClearPick: (DraftSide, Lane) -> Unit,
    onAddBan: (DraftSide, String) -> Unit,
    onRemoveBan: (DraftSide, String) -> Unit,
    onAutoFillSample: () -> Unit,
    onResetDraft: () -> Unit,
    modifier: Modifier = Modifier
) {
    val riftColors = RiftTheme.colors
    var activePicker by remember { mutableStateOf<DraftPickerTarget?>(null) }

    val draft = uiState.draftState
    val analysis = uiState.draftAnalysis

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "draft_hero") {
            HeroArtworkBanner(
                drawableRes = R.drawable.img_draft_arena_1798758208282,
                contentDescription = stringResource(R.string.cd_draft_banner),
                title = stringResource(R.string.draft_hero_title),
                subtitle = stringResource(R.string.draft_hero_subtitle),
                badgeText = "5v5 Tactical Analyzer"
            )
        }

        // Action bar
        item(key = "draft_actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = onAutoFillSample,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("draft_autofill_button")
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.draft_autofill))
                }
                OutlinedButton(
                    onClick = onResetDraft,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("draft_reset_button")
                ) {
                    Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.action_reset))
                }
            }
        }

        // Priority Bans Strip
        item(key = "draft_bans") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.draft_bans_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BanSideRow(
                            bans = draft.allyBans,
                            accent = riftColors.blueSide,
                            onAddClick = { activePicker = DraftPickerTarget.Ban(DraftSide.ALLY) },
                            onRemoveBan = { onRemoveBan(DraftSide.ALLY, it) },
                            modifier = Modifier.weight(1f)
                        )
                        BanSideRow(
                            bans = draft.enemyBans,
                            accent = riftColors.redSide,
                            onAddClick = { activePicker = DraftPickerTarget.Ban(DraftSide.ENEMY) },
                            onRemoveBan = { onRemoveBan(DraftSide.ENEMY, it) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 5v5 Lane Matchup Board
        item(key = "draft_board") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.draft_ally_side),
                            style = MaterialTheme.typography.labelLarge,
                            color = riftColors.blueSide
                        )
                        Text(
                            text = stringResource(R.string.draft_enemy_side),
                            style = MaterialTheme.typography.labelLarge,
                            color = riftColors.redSide
                        )
                    }

                    Lane.entries.forEach { lane ->
                        val allyChamp = ChampionCatalog.findById(draft.allyPicks[lane])
                        val enemyChamp = ChampionCatalog.findById(draft.enemyPicks[lane])
                        val matchupBadge = when {
                            allyChamp != null && enemyChamp != null && enemyChamp.id in allyChamp.strongAgainst -> "+"
                            allyChamp != null && enemyChamp != null && enemyChamp.id in allyChamp.weakAgainst -> "!"
                            else -> lane.shortName
                        }
                        val matchupColor = when (matchupBadge) {
                            "+" -> riftColors.sustain
                            "!" -> riftColors.physical
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DraftLaneSlot(
                                champion = allyChamp,
                                sideAccent = riftColors.blueSide,
                                onClick = { activePicker = DraftPickerTarget.Pick(DraftSide.ALLY, lane) },
                                onClear = { onClearPick(DraftSide.ALLY, lane) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("draft_ally_${lane.name.lowercase()}")
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.width(42.dp)
                            ) {
                                Text(
                                    text = matchupBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = matchupColor,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                            DraftLaneSlot(
                                champion = enemyChamp,
                                sideAccent = riftColors.redSide,
                                onClick = { activePicker = DraftPickerTarget.Pick(DraftSide.ENEMY, lane) },
                                onClear = { onClearPick(DraftSide.ENEMY, lane) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("draft_enemy_${lane.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        // Suggested Picks for Open Ally Lanes
        if (analysis.suggestions.isNotEmpty()) {
            item(key = "draft_suggestions") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.TrendingUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.draft_recommendations_title),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        analysis.suggestions.forEach { suggestion ->
                            SuggestedPickRow(
                                suggestion = suggestion,
                                onAccept = { onSetPick(DraftSide.ALLY, suggestion.lane, suggestion.championId) }
                            )
                        }
                    }
                }
            }
        }

        // Composition Analysis Card
        item(key = "draft_analysis") {
            DraftAnalysisCard(
                hasAnyPick = draft.allyPicks.isNotEmpty() || draft.enemyPicks.isNotEmpty(),
                analysis = analysis
            )
        }
    }

    // Champion Picker Modal Sheet
    activePicker?.let { target ->
        val sheetTitle = when (target) {
            is DraftPickerTarget.Pick -> stringResource(
                R.string.draft_pick_sheet_title,
                target.side.label,
                target.lane.displayName
            )
            is DraftPickerTarget.Ban -> "${stringResource(R.string.draft_ban_sheet_title)} (${target.side.label})"
        }
        val unavailable = (
            draft.allyPicks.values +
                draft.enemyPicks.values +
                draft.allyBans +
                draft.enemyBans
            ).toSet()

        val rankedList = remember(target, draft, uiState.liveMeta) {
            when (target) {
                is DraftPickerTarget.Pick -> DraftAnalyzer.rankPickerChampions(target.lane, draft, uiState.liveMeta)
                is DraftPickerTarget.Ban -> uiState.champions
                    .sortedByDescending { uiState.liveMeta[it.id]?.banRate ?: 0.0 }
                    .map { champ ->
                        val br = uiState.liveMeta[champ.id]?.banRate ?: 0.0
                        champ to "Ban Rate ${String.format("%.1f%%", br)}"
                    }
            }
        }

        var pickerSearch by remember(target) { mutableStateOf("") }
        val filteredRanked = remember(rankedList, pickerSearch) {
            val q = pickerSearch.trim().lowercase()
            if (q.isBlank()) rankedList
            else rankedList.filter { (champ, _) ->
                champ.name.lowercase().contains(q) ||
                    champ.primaryLane.displayName.lowercase().contains(q) ||
                    champ.roleClass.lowercase().contains(q) ||
                    champ.releaseStatus.badge.lowercase().contains(q)
            }
        }

        ModalBottomSheet(
            onDismissRequest = { activePicker = null },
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
                    text = sheetTitle,
                    style = MaterialTheme.typography.headlineSmall
                )
                OutlinedTextField(
                    value = pickerSearch,
                    onValueChange = { pickerSearch = it },
                    placeholder = { Text(stringResource(R.string.picker_search_hint)) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (pickerSearch.isNotEmpty()) {
                            IconButton(onClick = { pickerSearch = "" }) {
                                Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.action_clear))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("draft_picker_search")
                )
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredRanked, key = { it.first.id }) { (champ, badge) ->
                        val isTaken = champ.id in unavailable
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isTaken) MaterialTheme.colorScheme.surfaceContainerLowest
                            else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (badge?.startsWith("Counters") == true && !isTaken) riftColors.sustain
                                else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("draft_picker_item_${champ.id}")
                                .clickable(enabled = !isTaken) {
                                    when (target) {
                                        is DraftPickerTarget.Pick -> onSetPick(target.side, target.lane, champ.id)
                                        is DraftPickerTarget.Ban -> onAddBan(target.side, champ.id)
                                    }
                                    activePicker = null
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
                                        Text(
                                            text = champ.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (isTaken) MaterialTheme.colorScheme.onSurfaceVariant
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (champ.releaseStatus != com.example.model.ReleaseStatus.LIVE) {
                                            ReleaseStatusBadge(status = champ.releaseStatus)
                                        }
                                    }
                                    Text(
                                        text = "${champ.primaryLane.displayName} · ${champ.damageType.label}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isTaken) {
                                    Text(
                                        text = "Drafted",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else if (badge != null) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (badge.startsWith("Counters")) riftColors.sustainContainer
                                        else MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (badge.startsWith("Counters")) riftColors.sustain
                                            else MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
}

@Composable
private fun BanSideRow(
    bans: List<String>,
    accent: Color,
    onAddClick: () -> Unit,
    onRemoveBan: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (i in 0 until 3) {
            val champ = ChampionCatalog.findById(bans.getOrNull(i))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, accent.copy(alpha = if (champ != null) 0.65f else 0.25f)),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clickable {
                        if (champ != null) onRemoveBan(champ.id) else onAddClick()
                    }
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                    if (champ != null) {
                        Text(
                            text = champ.name.take(5),
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Block,
                            contentDescription = stringResource(R.string.draft_ban_empty_slot),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DraftLaneSlot(
    champion: Champion?,
    sideAccent: Color,
    onClick: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(54.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (champion != null) sideAccent.copy(alpha = 0.14f)
        else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            1.dp,
            if (champion != null) sideAccent.copy(alpha = 0.65f)
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 10.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (champion != null) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = champion.name,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = champion.damageType.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.action_clear),
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = sideAccent.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.draft_pick_empty_slot),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SuggestedPickRow(
    suggestion: DraftPickSuggestion,
    onAccept: () -> Unit
) {
    val champ = ChampionCatalog.findById(suggestion.championId) ?: return
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("draft_suggestion_${champ.id}")
            .clickable(onClick = onAccept)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${champ.name} · ${suggestion.lane.displayName}",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = suggestion.reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "Pick",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun DraftAnalysisCard(
    hasAnyPick: Boolean,
    analysis: DraftAnalysis
) {
    val riftColors = RiftTheme.colors
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.draft_analysis_title),
                style = MaterialTheme.typography.titleMedium
            )

            if (!hasAnyPick) {
                Text(
                    text = stringResource(R.string.draft_empty_analysis),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                // Damage Split Bar
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.draft_damage_split),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "AD ${analysis.physicalPercent}% · AP ${analysis.magicPercent}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    ) {
                        if (analysis.physicalPercent > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .weight(analysis.physicalPercent.toFloat())
                                    .background(riftColors.physical)
                            )
                        }
                        if (analysis.magicPercent > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .weight(analysis.magicPercent.toFloat())
                                    .background(riftColors.magic)
                            )
                        }
                        if (analysis.mixedPercent > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .weight(analysis.mixedPercent.toFloat())
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                }

                // Teamfight Readiness Metrics
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.draft_metrics_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    StatBarRow("Engage & CC", "${analysis.engageRating}/100", analysis.engageRating / 100f, MaterialTheme.colorScheme.secondary)
                    StatBarRow("Frontline Tankiness", "${analysis.frontlineRating}/100", analysis.frontlineRating / 100f, riftColors.sustain)
                    StatBarRow("Burst & Pick Potential", "${analysis.burstRating}/100", analysis.burstRating / 100f, riftColors.physical)
                    StatBarRow("Late-Game Scaling", "${analysis.scalingRating}/100", analysis.scalingRating / 100f, riftColors.magic)
                    StatBarRow("Objective Control", "${analysis.objectiveRating}/100", analysis.objectiveRating / 100f, MaterialTheme.colorScheme.primary)
                }

                // Insights List
                if (analysis.insights.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.draft_insights_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        analysis.insights.forEach { insight ->
                            InsightBanner(insight = insight)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightBanner(insight: DraftInsight) {
    val riftColors = RiftTheme.colors
    val (bg, accent, icon) = when (insight.severity) {
        InsightSeverity.POSITIVE -> Triple(riftColors.sustainContainer, riftColors.sustain, Icons.Filled.CheckCircle)
        InsightSeverity.WARNING -> Triple(riftColors.warningContainer, riftColors.warning, Icons.Filled.Warning)
        InsightSeverity.COUNTER -> Triple(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.secondary, Icons.Filled.Shield)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = insight.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = accent
                )
                Text(
                    text = insight.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
