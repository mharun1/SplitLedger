package com.harun.splitledger.ui.screen.trips

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.harun.splitledger.domain.model.FxSyncState
import com.harun.splitledger.ui.components.FxSyncStatusChip
import com.harun.splitledger.ui.components.OverlapParticipantAvatar
import com.harun.splitledger.ui.helper.MoneyFormatter
import com.harun.splitledger.ui.motion.AnimatedMoneyCounter
import com.harun.splitledger.ui.motion.TripSharedElementKey
import com.harun.splitledger.ui.motion.TripSharedElementType
import com.harun.splitledger.ui.motion.tripSharedBounds
import com.harun.splitledger.ui.motion.tripSharedElement
import com.harun.splitledger.ui.theme.SplitLedgerTheme
import com.harun.splitledger.ui.theme.tabular
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TripsContent(
    uiState: TripsUiState,
    onTripClick: (String) -> Unit,
    onCreateTripClick: () -> Unit,
    onFxSyncClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onFilterSelected: (TripFilter) -> Unit,
    onDeleteTripClick: (String) -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SplitLedger") },
                actions = {
                    FxSyncStatusChip(
                        fxSyncState = uiState.fxSyncState,
                        isStale = uiState.isFxStale,
                        label = fxSyncLabel(uiState.fxSyncState, uiState.isFxStale),
                        onClick = onFxSyncClick,
                    )
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateTripClick,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null
                    )
                },
                text = { Text("New Trip") }
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 88.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item("summary_header") {
                Column {
                    AnimatedMoneyCounter(
                        formattedAmount = MoneyFormatter.format(uiState.summaryCurrency, uiState.totalSpendHomeMinorSummary),
                        targetAmountMinor = uiState.totalSpendHomeMinorSummary,
                        style = MaterialTheme.typography.displaySmall,
                    )
                    if (uiState.selectedFilter == TripFilter.ACTIVE) {
                        Text(
                            text = "Active grouped spend across ${uiState.activeCount} trips",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        Text(
                            text = "Settled grouped spend across ${uiState.settledCount} trips",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }

            item(key = "filter_button") {
                val filters = TripFilter.entries
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    filters.forEachIndexed { index, filter ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = filters.size),
                            onClick = { onFilterSelected(filter) },
                            selected = filter == uiState.selectedFilter
                        ) {
                            if (filter == TripFilter.ACTIVE) {
                                Text("Active (${uiState.activeCount})")
                            } else {
                                Text("Settled (${uiState.settledCount})")
                            }
                        }
                    }
                }
            }

            when {
                uiState.isLoading -> item(key = "loading") {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(48.dp)
                    ) {
                        CircularProgressIndicator()
                    }
                }
                uiState.trips.isEmpty() -> item(key = "empty_trips") {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(48.dp)
                    ) {
                        if (uiState.selectedFilter == TripFilter.ACTIVE) {
                            Text("No active trips yet.")
                        } else {
                            Text("No settled trips yet.")
                        }
                    }
                }
                else -> {
                    items(items = uiState.trips, key = { it.id }) { trip ->
                        TripCard(
                            onTripClick = onTripClick,
                            onDeleteTripClick = onDeleteTripClick,
                            trip = trip,
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TripCard(
    onTripClick: (String) -> Unit,
    onDeleteTripClick: (String) -> Unit,
    trip: TripCardUiModel,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier = Modifier
) {
    val openDialog = rememberSaveable { mutableStateOf(false) }
    Card(
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onTripClick(trip.id) }
            .tripSharedBounds(
                key = TripSharedElementKey(trip.id, TripSharedElementType.CardBounds),
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope
            )
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = trip.name,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .tripSharedElement(
                                    key = TripSharedElementKey(
                                        trip.id,
                                        TripSharedElementType.Title
                                    ),
                                    sharedTransitionScope = sharedTransitionScope,
                                    animatedVisibilityScope = animatedVisibilityScope
                                )
                        )
                        if (trip.isDemo) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                            ) {
                                Text(
                                    text = "Demo",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = "Created at ${trip.createdAtEpochMs.toDate()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = MoneyFormatter.format(trip.homeCurrency, trip.totalSpendHomeMinor),
                        style = MaterialTheme.typography.titleLarge.tabular(),
                        modifier = Modifier.tripSharedElement(
                            key = TripSharedElementKey(trip.id, TripSharedElementType.TotalAmount),
                            sharedTransitionScope = sharedTransitionScope,
                            animatedVisibilityScope = animatedVisibilityScope
                        )
                    )
                    Text(
                        text = trip.homeCurrency,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (trip.participants.isNotEmpty()) {
                    val visibleCount = trip.participants.take(4).size
                    val stackWidth = (28 + (visibleCount - 1) * 20).dp
                    OverlapParticipantAvatar(
                        members = trip.participants,
                        borderColor = MaterialTheme.colorScheme.background,
                        modifier = Modifier.width(stackWidth),
                    )
                }
                Text(
                    text = "${trip.memberCount} people \u2022 ${trip.expenseCount} expenses",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (trip.hasStaleFx) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccessTime,
                            contentDescription = null,
                            tint = SplitLedgerTheme.semanticColors.warning,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Stale FX",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = SplitLedgerTheme.semanticColors.warning
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { openDialog.value = true }) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteForever,
                        contentDescription = "Delete trip",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                }
                if (openDialog.value) {
                    AlertDialog(
                        onDismissRequest = { openDialog.value = false },
                        title = { Text(text = "Delete Trip") },
                        text = {
                            Text(text = "Are you sure you want to delete ${trip.name}?")
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    openDialog.value = false
                                    onDeleteTripClick(trip.id)
                                }) { Text("Confirm") }
                        },
                        dismissButton = { TextButton(onClick = { openDialog.value = false }) { Text("Cancel") }}
                    )
                }
            }
        }
    }
}

private fun fxSyncLabel(fxSyncState: FxSyncState, isStale: Boolean): String = when {
    fxSyncState is FxSyncState.Syncing -> "Syncing"
    fxSyncState is FxSyncState.Error -> "Offline"
    isStale -> "FX stale"
    fxSyncState is FxSyncState.Synced -> "Synced"
    else -> "FX live"
}

private fun Long.toDate(): String =
    SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(this))