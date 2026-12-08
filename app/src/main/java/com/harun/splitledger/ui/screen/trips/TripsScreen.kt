package com.harun.splitledger.ui.screen.trips

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.harun.splitledger.domain.model.FxSyncState
import com.harun.splitledger.domain.model.Participant
import com.harun.splitledger.ui.theme.SplitLedgerTheme

@Composable
fun TripsScreen(
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onTripClick: (String) -> Unit,
    onCreateTripClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TripsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TripsContent(
        uiState = uiState,
        onTripClick = onTripClick,
        onCreateTripClick = onCreateTripClick,
        onFxSyncClick = viewModel::triggerFxSync,
        onSettingsClick = onSettingsClick,
        onFilterSelected = viewModel::selectFilter,
        onDeleteTripClick = viewModel::deleteTrip,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
        modifier = modifier
    )
}


@Preview(showSystemUi = true)
@Composable
private fun Preview() {
    val sampleParticipants = listOf(
        Participant(id = "p1", tripId = "t1", name = "Alex", avatarColorIndex = 0),
        Participant(id = "p2", tripId = "t1", name = "Maya", avatarColorIndex = 1),
        Participant(id = "p3", tripId = "t1", name = "Kenji", avatarColorIndex = 2),
        Participant(id = "p4", tripId = "t1", name = "Sam", avatarColorIndex = 3),
    )
    val sampleState = TripsUiState(
        isLoading = false,
        selectedFilter = TripFilter.ACTIVE,
        activeCount = 2,
        settledCount = 1,
        summaryCurrency = "USD",
        totalSpendHomeMinorSummary = 248_650L,
        fxSyncState = FxSyncState.Synced(1_765_000_000_000L),
        isFxStale = false,
        trips = listOf(
            TripCardUiModel(
                id = "t1",
                name = "Tokyo Trip 2026",
                homeCurrency = "USD",
                isSettled = false,
                isDemo = true,
                memberCount = sampleParticipants.size,
                participants = sampleParticipants,
                expenseCount = 5,
                totalSpendHomeMinor = 184_290L,
                hasStaleFx = true,
                createdAtEpochMs = 1_765_000_000_000L,
            ),
        ),
    )

    SplitLedgerTheme {
        SharedTransitionLayout {
            AnimatedVisibility(visible = true) {
                TripsContent(
                    uiState = sampleState,
                    onTripClick = {},
                    onCreateTripClick = {},
                    onFxSyncClick = {},
                    onSettingsClick = {},
                    onFilterSelected = {},
                    onDeleteTripClick = {},
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this,
                )
            }
        }
    }
}