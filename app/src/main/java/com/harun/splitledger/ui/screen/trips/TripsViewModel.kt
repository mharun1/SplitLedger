package com.harun.splitledger.ui.screen.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.harun.splitledger.domain.repository.ExpenseRepository
import com.harun.splitledger.domain.repository.FxRateRepository
import com.harun.splitledger.domain.repository.FxSyncScheduler
import com.harun.splitledger.domain.repository.TripRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TripsViewModel @Inject constructor(
    private val tripRepository: TripRepository,
    private val expenseRepository: ExpenseRepository,
    private val fxRateRepository: FxRateRepository,
    private val fxSyncScheduler: FxSyncScheduler
): ViewModel() {

    private val selectedFilter = MutableStateFlow(TripFilter.ACTIVE)

    private val isFxStaleFlow: Flow<Boolean> = fxRateRepository.observeRates().map { rates ->
        rates.isEmpty() || rates.any { fxRateRepository.isRateStale(it, System.currentTimeMillis()) }
    }

    private val enrichedTripsFlow = tripRepository.observeTrips()
        .flatMapLatest { trips ->
            if (trips.isEmpty()) {
                flowOf(emptyList())
            } else {
                val perTripsFlow = trips.map { trip ->
                    combine(
                        tripRepository.observeParticipants(trip.id),
                        expenseRepository.observeExpenses(trip.id),
                    ) { participants, expenses ->
                        TripCardUiModel(
                            id = trip.id,
                            name = trip.name,
                            homeCurrency = trip.homeCurrency,
                            isSettled = trip.isSettled,
                            isDemo = trip.isDemo,
                            participants = participants,
                            memberCount = participants.size,
                            expenseCount = expenses.size,
                            totalSpendHomeMinor = expenses.sumOf { it.homeAmountMinor },
                            hasStaleFx = false,
                            createdAtEpochMs = trip.createdAtEpochMs
                        )
                    }
                }
                combine(perTripsFlow) { it.toList() }
            }
        }

    val uiState: StateFlow<TripsUiState> = combine(
        enrichedTripsFlow,
        selectedFilter,
        isFxStaleFlow,
        fxSyncScheduler.observeSyncStatus()
    ) { trips, filter, isFxStale, fxSyncState ->
        val activeCount = trips.count { !it.isSettled }
        val settledCount = trips.count { it.isSettled }
        val filteredTrips = trips.filter {
            when (filter) {
                TripFilter.ACTIVE -> !it.isSettled
                TripFilter.SETTLED -> it.isSettled
            }
        }.map { it.copy(hasStaleFx = isFxStale) }
        val totalSpendHomeMinorSummary = filteredTrips.sumOf { it.totalSpendHomeMinor }

        TripsUiState(
            isLoading = false,
            selectedFilter = filter,
            activeCount = activeCount,
            settledCount = settledCount,
            trips = filteredTrips,
            summaryCurrency = filteredTrips.firstOrNull()?.homeCurrency ?: "USD",
            totalSpendHomeMinorSummary = totalSpendHomeMinorSummary,
            isFxStale = isFxStale,
            fxSyncState = fxSyncState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TripsUiState(isLoading = true)
    )

    fun selectFilter(filter: TripFilter) {
        selectedFilter.value = filter
    }

    fun triggerFxSync() {
        fxSyncScheduler.syncNow()
    }

    fun deleteTrip(tripId: String) {
        viewModelScope.launch {
            tripRepository.deleteTrip(tripId)
        }
    }
}