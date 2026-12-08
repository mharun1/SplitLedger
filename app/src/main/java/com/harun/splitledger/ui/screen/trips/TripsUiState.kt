package com.harun.splitledger.ui.screen.trips

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.harun.splitledger.domain.model.FxSyncState
import com.harun.splitledger.domain.model.Participant
import com.harun.splitledger.ui.theme.SplitLedgerTheme

data class TripCardUiModel(
    val id: String,
    val name: String,
    val homeCurrency: String,
    val isSettled: Boolean,
    val isDemo: Boolean,
    val memberCount: Int,
    val participants: List<Participant>,
    val expenseCount: Int,
    val totalSpendHomeMinor: Long,
    val hasStaleFx: Boolean,
    val createdAtEpochMs: Long
)

data class TripsUiState(
    val isLoading: Boolean = true,
    val selectedFilter: TripFilter = TripFilter.ACTIVE,
    val trips: List<TripCardUiModel> = emptyList(),
    val activeCount: Int = 0,
    val summaryCurrency: String = "USD",
    val settledCount: Int = 0,
    val totalSpendHomeMinorSummary: Long = 0L,
    val fxSyncState: FxSyncState = FxSyncState.Idle,
    val isFxStale: Boolean = false
)