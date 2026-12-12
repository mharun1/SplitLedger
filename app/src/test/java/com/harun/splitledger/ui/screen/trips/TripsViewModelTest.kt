package com.harun.splitledger.ui.screen.trips

import app.cash.turbine.test
import com.harun.splitledger.domain.model.Expense
import com.harun.splitledger.domain.model.ExpenseCategory
import com.harun.splitledger.domain.model.ExpenseSplit
import com.harun.splitledger.domain.model.FxRate
import com.harun.splitledger.domain.model.FxSyncState
import com.harun.splitledger.domain.model.Participant
import com.harun.splitledger.domain.model.RateSource
import com.harun.splitledger.domain.model.SplitMode
import com.harun.splitledger.domain.model.Trip
import com.harun.splitledger.domain.repository.ExpenseRepository
import com.harun.splitledger.domain.repository.FxRateRepository
import com.harun.splitledger.domain.repository.FxSyncScheduler
import com.harun.splitledger.domain.repository.TripRepository
import com.harun.splitledger.ui.MainDispatcherRule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal

class TripsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val tokyoTrip = Trip(
        id = "demo-tokyo-2026",
        name = "Tokyo Trip 2026",
        homeCurrency = "USD",
        isSettled = false,
        isDemo = true,
        createdAtEpochMs = 1_000L,
    )

    private val baliTrip = Trip(
        id = "trip-bali",
        name = "Bali Retreat",
        homeCurrency = "USD",
        isSettled = true,
        isDemo = false,
        createdAtEpochMs = 2_000L,
    )

    private fun sampleParticipants(tripId: String): List<Participant> = listOf(
        Participant("p1-$tripId", tripId, "Alex", 0),
        Participant("p2-$tripId", tripId, "Maya", 1),
    )

    private fun sampleExpense(id: String, tripId: String, homeAmountMinor: Long): Expense = Expense(
        id = id,
        tripId = tripId,
        title = "Dinner",
        category = ExpenseCategory.FOOD,
        amountMinor = homeAmountMinor,
        currencyCode = "USD",
        homeAmountMinor = homeAmountMinor,
        fxRateDecimal = BigDecimal.ONE,
        rateSource = RateSource.LIVE,
        payerId = "p1-$tripId",
        splitMode = SplitMode.EQUAL,
        createdAtEpochMs = 3_000L,
        splits = listOf(
            ExpenseSplit("p1-$tripId", homeAmountMinor / 2, homeAmountMinor / 2, 5_000),
            ExpenseSplit("p2-$tripId", homeAmountMinor / 2, homeAmountMinor / 2, 5_000),
        ),
    )

    @Test
    fun `active vs settled filter updates emitted TripsUiState list reactively`() = runTest {
        val tripRepo = FakeTripRepository(
            initialTrips = listOf(tokyoTrip, baliTrip),
            initialParticipants = sampleParticipants(tokyoTrip.id) + sampleParticipants(baliTrip.id),
        )
        val expenseRepo = FakeExpenseRepository(
            listOf(
                sampleExpense("e1", tokyoTrip.id, 12_000L),
                sampleExpense("e2", baliTrip.id, 30_000L),
            )
        )
        val viewModel = TripsViewModel(
            tripRepository = tripRepo,
            expenseRepository = expenseRepo,
            fxRateRepository = FakeFxRateRepository(),
            fxSyncScheduler = FakeFxSyncScheduler(),
        )

        viewModel.uiState.test {
            val activeState = awaitItem()
            assertFalse(activeState.isLoading)
            assertEquals(TripFilter.ACTIVE, activeState.selectedFilter)
            assertEquals(1, activeState.activeCount)
            assertEquals(1, activeState.settledCount)
            assertEquals(listOf(tokyoTrip.id), activeState.trips.map { it.id })
            assertEquals(12_000L, activeState.totalSpendHomeMinorSummary)
            assertEquals(2, activeState.trips.first().memberCount)
            assertEquals(1, activeState.trips.first().expenseCount)

            viewModel.selectFilter(TripFilter.SETTLED)
            val settledState = awaitItem()
            assertEquals(TripFilter.SETTLED, settledState.selectedFilter)
            assertEquals(listOf(baliTrip.id), settledState.trips.map { it.id })
            assertEquals(30_000L, settledState.totalSpendHomeMinorSummary)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `triggerFxSync delegates to FxSyncScheduler and emits Syncing to Synced transitions`() = runTest {
        val scheduler = FakeFxSyncScheduler()
        val fxRateRepo = FakeFxRateRepository(
            initialRates = listOf(
                FxRate("USD", "EUR", BigDecimal("1.08"), updatedAtEpochMs = 1_000L, isBundledFallback = true),
            )
        )
        val viewModel = TripsViewModel(
            tripRepository = FakeTripRepository(listOf(tokyoTrip), sampleParticipants(tokyoTrip.id)),
            expenseRepository = FakeExpenseRepository(),
            fxRateRepository = fxRateRepo,
            fxSyncScheduler = scheduler,
        )

        viewModel.uiState.test {
            val initial = awaitItem()
            assertEquals(FxSyncState.Idle, initial.fxSyncState)
            assertTrue(initial.isFxStale)
            assertTrue(initial.trips.first().hasStaleFx)

            viewModel.triggerFxSync()
            assertEquals(1, scheduler.syncNowCount)

            val syncingState = awaitItem()
            assertEquals(FxSyncState.Syncing, syncingState.fxSyncState)

            scheduler.emitSyncState(FxSyncState.Synced(9_999L))
            val syncedState = awaitItem()
            assertEquals(FxSyncState.Synced(9_999L), syncedState.fxSyncState)

            fxRateRepo.setRates(
                listOf(
                    FxRate("USD", "EUR", BigDecimal("1.09"), updatedAtEpochMs = System.currentTimeMillis(), isBundledFallback = false),
                )
            )
            val freshState = awaitItem()
            assertFalse(freshState.isFxStale)
            assertFalse(freshState.trips.first().hasStaleFx)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `deleting demo trip updates uiState cleanly even when list becomes empty`() = runTest {
        val tripRepo = FakeTripRepository(
            initialTrips = listOf(tokyoTrip),
            initialParticipants = sampleParticipants(tokyoTrip.id),
        )
        val viewModel = TripsViewModel(
            tripRepository = tripRepo,
            expenseRepository = FakeExpenseRepository(listOf(sampleExpense("e1", tokyoTrip.id, 10_000L))),
            fxRateRepository = FakeFxRateRepository(),
            fxSyncScheduler = FakeFxSyncScheduler(),
        )

        viewModel.uiState.test {
            val loaded = awaitItem()
            assertEquals(1, loaded.trips.size)
            assertTrue(loaded.trips.first().isDemo)

            viewModel.deleteTrip(tokyoTrip.id)
            val afterDelete = awaitItem()
            assertFalse(afterDelete.isLoading)
            assertTrue(afterDelete.trips.isEmpty())
            assertEquals(0, afterDelete.activeCount)
            assertEquals(0L, afterDelete.totalSpendHomeMinorSummary)

            cancelAndIgnoreRemainingEvents()
        }
    }

    private class FakeTripRepository(
        initialTrips: List<Trip> = emptyList(),
        initialParticipants: List<Participant> = emptyList(),
    ) : TripRepository {
        private val tripsFlow = MutableStateFlow(initialTrips)
        private val participantsFlow = MutableStateFlow(initialParticipants)

        override fun observeTrips(): Flow<List<Trip>> = tripsFlow
        override fun observeSingleTrip(tripId: String): Flow<Trip?> =
            tripsFlow.map { list -> list.firstOrNull { it.id == tripId } }
        override suspend fun getTripById(tripId: String): Trip? =
            tripsFlow.value.firstOrNull { it.id == tripId }
        override fun observeParticipants(tripId: String): Flow<List<Participant>> =
            participantsFlow.map { list -> list.filter { it.tripId == tripId } }
        override suspend fun getParticipants(tripId: String): List<Participant> =
            participantsFlow.value.filter { it.tripId == tripId }
        override suspend fun upsertTrip(trip: Trip) = Unit
        override suspend fun setTripSettled(tripId: String, isSettled: Boolean) = Unit
        override suspend fun deleteTrip(tripId: String) {
            tripsFlow.update { list -> list.filterNot { it.id == tripId } }
            participantsFlow.update { list -> list.filterNot { it.tripId == tripId } }
        }
        override suspend fun upsertParticipant(participant: Participant) = Unit
        override suspend fun deleteParticipant(participantId: String) = Unit
        override suspend fun resetTripDemo() = Unit
    }

    private class FakeExpenseRepository(
        initialExpenses: List<Expense> = emptyList(),
    ) : ExpenseRepository {
        private val expensesFlow = MutableStateFlow(initialExpenses)

        override fun observeExpenses(tripId: String): Flow<List<Expense>> =
            expensesFlow.map { list -> list.filter { it.tripId == tripId } }
        override suspend fun getExpense(expenseId: String): Expense? = null
        override suspend fun upsertExpense(expense: Expense) = Unit
        override suspend fun deleteExpense(expenseId: String) = Unit
        override suspend fun isParticipantUseByExpense(participantId: String): Boolean = false
    }

    private class FakeFxRateRepository(
        initialRates: List<FxRate> = emptyList(),
    ) : FxRateRepository {
        private val ratesFlow = MutableStateFlow(initialRates)

        fun setRates(rates: List<FxRate>) {
            ratesFlow.value = rates
        }

        override fun observeRates(): Flow<List<FxRate>> = ratesFlow
        override suspend fun getRates(): List<FxRate> = ratesFlow.value
        override fun isRateStale(rate: FxRate, nowEpochMs: Long): Boolean =
            rate.isBundledFallback || (nowEpochMs - rate.updatedAtEpochMs) > 86_400_000L
    }

    private class FakeFxSyncScheduler : FxSyncScheduler {
        private val statusFlow = MutableStateFlow<FxSyncState>(FxSyncState.Idle)
        var syncNowCount = 0

        override fun schedulePeriodicSync() = Unit

        override fun syncNow() {
            syncNowCount++
            statusFlow.value = FxSyncState.Syncing
        }

        fun emitSyncState(state: FxSyncState) {
            statusFlow.value = state
        }

        override fun observeSyncStatus(): Flow<FxSyncState> = statusFlow
    }
}
