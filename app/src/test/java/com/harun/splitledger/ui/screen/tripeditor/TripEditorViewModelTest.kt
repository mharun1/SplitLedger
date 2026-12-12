package com.harun.splitledger.ui.screen.tripeditor

import app.cash.turbine.test
import com.harun.splitledger.domain.model.AppThemeMode
import com.harun.splitledger.domain.model.Expense
import com.harun.splitledger.domain.model.ExpenseCategory
import com.harun.splitledger.domain.model.ExpenseSplit
import com.harun.splitledger.domain.model.Participant
import com.harun.splitledger.domain.model.RateSource
import com.harun.splitledger.domain.model.Settlement
import com.harun.splitledger.domain.model.SplitMode
import com.harun.splitledger.domain.model.Trip
import com.harun.splitledger.domain.model.UserPreferences
import com.harun.splitledger.domain.repository.ExpenseRepository
import com.harun.splitledger.domain.repository.SettlementRepository
import com.harun.splitledger.domain.repository.TripRepository
import com.harun.splitledger.domain.repository.UserPreferencesRepository
import com.harun.splitledger.domain.usecase.DeleteParticipantUseCase
import com.harun.splitledger.ui.MainDispatcherRule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.math.BigDecimal

class TripEditorViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val tripId = "trip-tokyo"
    private val alex = Participant("p-alex", tripId, "Alex", 0)
    private val maya = Participant("p-maya", tripId, "Maya", 1)
    private val nina = Participant("p-nina", tripId, "Nina", 2)

    private val existingTrip = Trip(
        id = tripId,
        name = "Tokyo Trip",
        homeCurrency = "JPY",
        isSettled = false,
        isDemo = false,
        createdAtEpochMs = 1_000L,
    )

    private fun createViewModel(
        routeTripId: String?,
        tripRepo: FakeTripRepository = FakeTripRepository(),
        expenseRepo: FakeExpenseRepository = FakeExpenseRepository(),
        settlementRepo: FakeSettlementRepository = FakeSettlementRepository(),
        prefsRepo: FakeUserPreferencesRepository = FakeUserPreferencesRepository(),
    ): TripEditorViewModel = TripEditorViewModel(
        tripId = routeTripId,
        tripRepository = tripRepo,
        expenseRepository = expenseRepo,
        settlementRepository = settlementRepo,
        userPreferencesRepository = prefsRepo,
        deleteParticipantUseCase = DeleteParticipantUseCase(tripRepo, expenseRepo, settlementRepo),
    )

    @Test
    fun `removing referenced participant emits error snackbar without deleting member`() = runTest {
        val tripRepo = FakeTripRepository(
            trips = mutableListOf(existingTrip),
            participants = mutableListOf(alex, maya, nina),
        )
        val expenseRepo = FakeExpenseRepository(
            expenses = listOf(
                Expense(
                    id = "e1",
                    tripId = tripId,
                    title = "Ramen",
                    category = ExpenseCategory.FOOD,
                    amountMinor = 2_000L,
                    currencyCode = "JPY",
                    homeAmountMinor = 2_000L,
                    fxRateDecimal = BigDecimal.ONE,
                    rateSource = RateSource.LIVE,
                    payerId = alex.id,
                    splitMode = SplitMode.EQUAL,
                    createdAtEpochMs = 2_000L,
                    splits = listOf(ExpenseSplit(alex.id, 2_000L, 2_000L, 10_000)),
                )
            )
        )
        val settlementRepo = FakeSettlementRepository(
            settlements = listOf(
                Settlement("s1", tripId, maya.id, alex.id, 500L, 3_000L)
            )
        )
        val viewModel = createViewModel(
            routeTripId = tripId,
            tripRepo = tripRepo,
            expenseRepo = expenseRepo,
            settlementRepo = settlementRepo,
        )

        val initial = viewModel.uiState.value
        assertTrue(initial.isEditMode)
        assertFalse(initial.participants.first { it.participant.id == alex.id }.canDelete)
        assertFalse(initial.participants.first { it.participant.id == maya.id }.canDelete)
        assertTrue(initial.participants.first { it.participant.id == nina.id }.canDelete)

        viewModel.events.test {
            viewModel.removeParticipant(alex.id)
            val expenseBlocked = awaitItem() as TripEditorEvent.ShowSnackbar
            assertTrue(expenseBlocked.message.contains("Alex"))

            viewModel.removeParticipant(maya.id)
            val settlementBlocked = awaitItem() as TripEditorEvent.ShowSnackbar
            assertTrue(settlementBlocked.message.contains("Maya"))

            // Both referenced members remain in UI state and repository
            assertEquals(listOf(alex.id, maya.id, nina.id), viewModel.uiState.value.participants.map { it.participant.id })
            assertEquals(listOf(alex.id, maya.id, nina.id), tripRepo.participants.map { it.id })

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `removing unreferenced persisted participant deletes cleanly`() = runTest {
        val tripRepo = FakeTripRepository(
            trips = mutableListOf(existingTrip),
            participants = mutableListOf(alex, nina),
        )
        val expenseRepo = FakeExpenseRepository(
            expenses = listOf(
                Expense(
                    id = "e1",
                    tripId = tripId,
                    title = "Metro",
                    category = ExpenseCategory.TRANSPORT,
                    amountMinor = 500L,
                    currencyCode = "JPY",
                    homeAmountMinor = 500L,
                    fxRateDecimal = BigDecimal.ONE,
                    rateSource = RateSource.LIVE,
                    payerId = alex.id,
                    splitMode = SplitMode.EQUAL,
                    createdAtEpochMs = 2_000L,
                    splits = listOf(ExpenseSplit(alex.id, 500L, 500L, 10_000)),
                )
            )
        )
        val viewModel = createViewModel(
            routeTripId = tripId,
            tripRepo = tripRepo,
            expenseRepo = expenseRepo,
        )

        viewModel.removeParticipant(nina.id)

        assertEquals(listOf(alex.id), viewModel.uiState.value.participants.map { it.participant.id })
        assertEquals(listOf(alex.id), tripRepo.participants.map { it.id })
    }

    @Test
    fun `create mode uses default currency, blocks duplicate participant, and saves trip`() = runTest {
        val tripRepo = FakeTripRepository()
        val prefsRepo = FakeUserPreferencesRepository(UserPreferences(defaultHomeCurrency = "EUR"))
        val viewModel = createViewModel(routeTripId = null, tripRepo = tripRepo, prefsRepo = prefsRepo)

        assertFalse(viewModel.uiState.value.isEditMode)
        assertEquals("EUR", viewModel.uiState.value.homeCurrency)
        assertFalse(viewModel.uiState.value.canSave)

        viewModel.onTripNameChanged("Paris Weekend")
        viewModel.onNewParticipantNameChanged("Sam")
        viewModel.addParticipant()
        assertEquals(1, viewModel.uiState.value.participants.size)
        assertTrue(viewModel.uiState.value.canSave)

        viewModel.events.test {
            viewModel.onNewParticipantNameChanged("sam")
            viewModel.addParticipant()
            val duplicateEvent = awaitItem()
            assertTrue(duplicateEvent is TripEditorEvent.ShowSnackbar)
            assertEquals(1, viewModel.uiState.value.participants.size)

            viewModel.saveTrip()
            assertEquals(TripEditorEvent.NavigateBack, awaitItem())
            assertEquals(1, tripRepo.trips.size)
            assertEquals("Paris Weekend", tripRepo.trips.first().name)
            assertEquals("EUR", tripRepo.trips.first().homeCurrency)
            assertEquals(1, tripRepo.participants.size)

            cancelAndIgnoreRemainingEvents()
        }
    }

    private class FakeTripRepository(
        val trips: MutableList<Trip> = mutableListOf(),
        val participants: MutableList<Participant> = mutableListOf(),
    ) : TripRepository {
        override fun observeTrips(): Flow<List<Trip>> = emptyFlow()
        override fun observeSingleTrip(tripId: String): Flow<Trip?> = emptyFlow()
        override suspend fun getTripById(tripId: String): Trip? = trips.firstOrNull { it.id == tripId }
        override fun observeParticipants(tripId: String): Flow<List<Participant>> = emptyFlow()
        override suspend fun getParticipants(tripId: String): List<Participant> =
            participants.filter { it.tripId == tripId }
        override suspend fun upsertTrip(trip: Trip) {
            trips.removeAll { it.id == trip.id }
            trips.add(trip)
        }
        override suspend fun setTripSettled(tripId: String, isSettled: Boolean) = Unit
        override suspend fun deleteTrip(tripId: String) = Unit
        override suspend fun upsertParticipant(participant: Participant) {
            participants.removeAll { it.id == participant.id }
            participants.add(participant)
        }
        override suspend fun deleteParticipant(participantId: String) {
            participants.removeAll { it.id == participantId }
        }
        override suspend fun resetTripDemo() = Unit
    }

    private class FakeExpenseRepository(
        private val expenses: List<Expense> = emptyList(),
    ) : ExpenseRepository {
        override fun observeExpenses(tripId: String): Flow<List<Expense>> = emptyFlow()
        override suspend fun getExpense(expenseId: String): Expense? = null
        override suspend fun upsertExpense(expense: Expense) = Unit
        override suspend fun deleteExpense(expenseId: String) = Unit
        override suspend fun isParticipantUseByExpense(participantId: String): Boolean =
            expenses.any { e -> e.payerId == participantId || e.splits.any { it.participantId == participantId } }
    }

    private class FakeSettlementRepository(
        private val settlements: List<Settlement> = emptyList(),
    ) : SettlementRepository {
        override fun observeSettlements(tripId: String): Flow<List<Settlement>> = emptyFlow()
        override suspend fun saveSettlement(settlement: Settlement) = Unit
        override suspend fun deleteSettlement(settlementId: String) = Unit
        override suspend fun isParticipantUseBySettlement(participantId: String): Boolean =
            settlements.any { it.fromParticipantId == participantId || it.toParticipantId == participantId }
    }

    private class FakeUserPreferencesRepository(
        initial: UserPreferences = UserPreferences(),
    ) : UserPreferencesRepository {
        private val flow = MutableStateFlow(initial)
        override fun observeUserPreferences(): Flow<UserPreferences> = flow
        override suspend fun setHomeCurrency(currencyCode: String) = Unit
        override suspend fun setAppTheme(themeMode: AppThemeMode) = Unit
    }
}
