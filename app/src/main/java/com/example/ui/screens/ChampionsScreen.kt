package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Champion
import com.example.model.Lane
import com.example.model.LiveChampionMeta
import com.example.model.ReleaseStatus
import com.example.ui.components.ChampionMonogramBadge
import com.example.ui.components.DamagePill
import com.example.ui.components.HeroArtworkBanner
import com.example.ui.components.LanePill
import com.example.ui.components.MetaSyncStatusBar
import com.example.ui.theme.RiftTheme
import com.example.viewmodel.RiftAtlasUiState

private enum class RosterFilterMode {
    ALL,
    UPCOMING,
    NEW_RELEASES,
    FAVORITES
}

@Composable
fun ChampionsScreen(
    uiState: RiftAtlasUiState,
    onChampionClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSyncNow: () -> Unit,
    onOpenSyncSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedLaneName by rememberSaveable { mutableStateOf<String?>(null) }
    var filterModeName by rememberSaveable { mutableStateOf(RosterFilterMode.ALL.name) }

    val selectedLane = remember(selectedLaneName) {
        selectedLaneName?.let { name -> Lane.entries.firstOrNull { it.name == name } }
    }
    val filterMode = remember(filterModeName) {
        RosterFilterMode.entries.firstOrNull { it.name == filterModeName } ?: RosterFilterMode.ALL
    }

    val liveCount = remember(uiState.champions) { uiState.champions.count { !it.isUpcoming } }
    val upcomingCount = remember(uiState.champions) { uiState.champions.count { it.isUpcoming } }

    val filteredChampions by remember(uiState.champions, uiState.liveMeta, uiState.favoriteIds, searchQuery, selectedLane, filterMode) {
        derivedStateOf {
            uiState.champions
                .filter { champ ->
                    val matchesLane = selectedLane == null ||
                        champ.primaryLane == selectedLane ||
                        selectedLane in champ.secondaryLanes
                    val matchesMode = when (filterMode) {
                        RosterFilterMode.ALL -> true
                        RosterFilterMode.UPCOMING -> champ.isUpcoming
                        RosterFilterMode.NEW_RELEASES -> champ.releaseStatus == ReleaseStatus.NEW_RELEASE
                        RosterFilterMode.FAVORITES -> champ.id in uiState.favoriteIds
                    }
                    val q = searchQuery.trim().lowercase()
                    val matchesQuery = q.isBlank() ||
                        champ.name.lowercase().contains(q) ||
                        champ.title.lowercase().contains(q) ||
                        champ.roleClass.lowercase().contains(q) ||
                        champ.primaryLane.displayName.lowercase().contains(q) ||
                        (champ.releaseNote?.lowercase()?.contains(q) == true)
                    matchesLane && matchesMode && matchesQuery
                }
                .sortedWith(
                    compareBy<Champion> {
                        when (filterMode) {
                            RosterFilterMode.UPCOMING -> if (it.releaseStatus == ReleaseStatus.UPCOMING_CONFIRMED) 0 else 1
                            else -> if (it.isUpcoming) 1 else 0
                        }
                    }
                        .thenBy { (uiState.liveMeta[it.id]?.tier ?: it.baseTier).sortRank }
                        .thenByDescending { uiState.liveMeta[it.id]?.winRate ?: 50.0 }
                        .thenBy { it.name }
                )
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "hero_banner") {
            HeroArtworkBanner(
                drawableRes = R.drawable.img_hero_rift_1798758205490,
                contentDescription = stringResource(R.string.cd_hero_rift_banner),
                title = stringResource(R.string.champions_hero_title),
                subtitle = stringResource(R.string.champions_hero_subtitle),
                badgeText = stringResource(R.string.champions_count_format, liveCount, upcomingCount)
            )
        }

        item(key = "meta_sync_bar") {
            MetaSyncStatusBar(
                metaSync = uiState.metaSync,
                onSyncNow = onSyncNow,
                onOpenSettings = onOpenSyncSettings
            )
        }

        item(key = "search_bar") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(stringResource(R.string.champions_search_hint)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = stringResource(R.string.action_search)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.testTag("champions_search_clear")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Clear,
                                contentDescription = stringResource(R.string.action_clear)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("champions_search_input")
            )
        }

        item(key = "lane_filters") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "filter_all") {
                    FilterChip(
                        selected = selectedLane == null && filterMode == RosterFilterMode.ALL,
                        onClick = {
                            selectedLaneName = null
                            filterModeName = RosterFilterMode.ALL.name
                        },
                        label = { Text(stringResource(R.string.champions_filter_all)) },
                        modifier = Modifier.testTag("filter_lane_all")
                    )
                }
                item(key = "filter_upcoming") {
                    FilterChip(
                        selected = filterMode == RosterFilterMode.UPCOMING,
                        onClick = {
                            filterModeName = if (filterMode == RosterFilterMode.UPCOMING) {
                                RosterFilterMode.ALL.name
                            } else {
                                RosterFilterMode.UPCOMING.name
                            }
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text("${stringResource(R.string.champions_filter_upcoming)} ($upcomingCount)") },
                        modifier = Modifier.testTag("filter_roster_upcoming")
                    )
                }
                item(key = "filter_new") {
                    FilterChip(
                        selected = filterMode == RosterFilterMode.NEW_RELEASES,
                        onClick = {
                            filterModeName = if (filterMode == RosterFilterMode.NEW_RELEASES) {
                                RosterFilterMode.ALL.name
                            } else {
                                RosterFilterMode.NEW_RELEASES.name
                            }
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.NewReleases,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(stringResource(R.string.champions_filter_new)) },
                        modifier = Modifier.testTag("filter_roster_new")
                    )
                }
                item(key = "filter_fav") {
                    FilterChip(
                        selected = filterMode == RosterFilterMode.FAVORITES,
                        onClick = {
                            filterModeName = if (filterMode == RosterFilterMode.FAVORITES) {
                                RosterFilterMode.ALL.name
                            } else {
                                RosterFilterMode.FAVORITES.name
                            }
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (filterMode == RosterFilterMode.FAVORITES) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(stringResource(R.string.champions_filter_favorites)) },
                        modifier = Modifier.testTag("filter_lane_favorites")
                    )
                }
                items(Lane.entries, key = { it.name }) { lane ->
                    FilterChip(
                        selected = selectedLane == lane,
                        onClick = {
                            selectedLaneName = if (selectedLane == lane) null else lane.name
                        },
                        label = { Text(lane.displayName) },
                        modifier = Modifier.testTag("filter_lane_${lane.name.lowercase()}")
                    )
                }
            }
        }

        if (filteredChampions.isEmpty()) {
            item(key = "empty_state") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Explore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = stringResource(R.string.champions_empty_title),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = stringResource(R.string.champions_empty_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredChampions, key = { it.id }) { champion ->
                val meta = uiState.liveMeta[champion.id]
                ChampionAtlasCard(
                    champion = champion,
                    meta = meta,
                    isFavorite = champion.id in uiState.favoriteIds,
                    onClick = { onChampionClick(champion.id) },
                    onToggleFavorite = { onToggleFavorite(champion.id) }
                )
            }
        }
    }
}

@Composable
private fun ChampionAtlasCard(
    champion: Champion,
    meta: LiveChampionMeta?,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val riftColors = RiftTheme.colors
    val tier = meta?.tier ?: champion.baseTier
    val winRate = meta?.winRate ?: 50.5
    val pickRate = meta?.pickRate ?: 8.0
    val activeVariant = meta?.activeBuildVariant ?: champion.standardBuild

    val cardBorder = when (champion.releaseStatus) {
        ReleaseStatus.UPCOMING_CONFIRMED -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.65f)
        ReleaseStatus.UPCOMING_WATCH -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
        ReleaseStatus.NEW_RELEASE -> riftColors.sustain.copy(alpha = 0.45f)
        ReleaseStatus.LIVE -> MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("champion_card_${champion.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                ChampionMonogramBadge(
                    champion = champion,
                    tier = tier,
                    size = 54.dp
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = champion.name,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (champion.releaseStatus != ReleaseStatus.LIVE) {
                            ReleaseStatusBadge(status = champion.releaseStatus)
                        } else if (meta?.isFreeRotation == true) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = riftColors.sustainContainer
                            ) {
                                Text(
                                    text = stringResource(R.string.meta_sync_free_rotation),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = riftColors.sustain,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "${champion.roleClass} · ${champion.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LanePill(lane = champion.primaryLane)
                        DamagePill(damageType = champion.damageType)
                    }
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("favorite_button_${champion.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = stringResource(
                            if (isFavorite) R.string.cd_favorite_on else R.string.cd_favorite_off
                        ),
                        tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (champion.isUpcoming) {
                    Text(
                        text = "${stringResource(R.string.champions_projected_meta)} · ${champion.releaseNote ?: "Upcoming port"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = stringResource(R.string.meta_sync_win_rate_format, winRate),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (winRate >= 51.0) riftColors.sustain else MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.meta_sync_pick_rate_format, pickRate),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = activeVariant.variantName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun ReleaseStatusBadge(
    status: ReleaseStatus,
    modifier: Modifier = Modifier
) {
    val riftColors = RiftTheme.colors
    val (bg, fg) = when (status) {
        ReleaseStatus.UPCOMING_CONFIRMED -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.tertiary
        ReleaseStatus.UPCOMING_WATCH -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.secondary
        ReleaseStatus.NEW_RELEASE -> riftColors.sustainContainer to riftColors.sustain
        ReleaseStatus.LIVE -> MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = bg
    ) {
        Text(
            text = status.badge.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}
