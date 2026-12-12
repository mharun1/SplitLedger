package com.harun.splitledger.ui.screen.tripeditor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.harun.splitledger.domain.model.Participant
import com.harun.splitledger.domain.model.Trip
import com.harun.splitledger.domain.repository.ExpenseRepository
import com.harun.splitledger.domain.repository.SettlementRepository
import com.harun.splitledger.domain.repository.TripRepository
import com.harun.splitledger.domain.repository.UserPreferencesRepository
import com.harun.splitledger.domain.usecase.DeleteParticipantUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

@HiltViewModel(assistedFactory = TripEditorViewModel.Factory::class)
class TripEditorViewModel @AssistedInject constructor(
    @Assisted private val tripId: String?,
    private val tripRepository: TripRepository,
    private val expenseRepository: ExpenseRepository,
    private val settlementRepository: SettlementRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val deleteParticipantUseCase: DeleteParticipantUseCase
): ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(tripId: String?): TripEditorViewModel
    }

    private val _events = Channel<TripEditorEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val _uiState = MutableStateFlow(TripEditorUiState())
    val uiState: StateFlow<TripEditorUiState> = _uiState.asStateFlow()

    private val resolvedTripId: String = tripId ?: UUID.randomUUID().toString()
    private var existingTrip: Trip? = null
    private val persistedParticipantIds = mutableSetOf<String>()

    init {
        viewModelScope.launch {
            if (tripId == null) {
                val defaultCurrency = userPreferencesRepository.observeUserPreferences().first().defaultHomeCurrency
                _uiState.value = TripEditorUiState(
                    isEditMode = false,
                    isLoading = false,
                    homeCurrency = defaultCurrency
                )
            } else {
                val trip = tripRepository.getTripById(tripId)
                val members = tripRepository.getParticipants(tripId)
                val participantItems: List<ParticipantItemUi> = members.map { participant ->
                    val isUsedByExpense = expenseRepository.isParticipantUseByExpense(participant.id)
                    val isUsedBySettlement = settlementRepository.isParticipantUseBySettlement(participant.id)
                    ParticipantItemUi(
                        participant = participant,
                        isUsedByExpense = isUsedByExpense,
                        isUsedBySettlement = isUsedBySettlement
                    )
                }

                existingTrip = trip
                persistedParticipantIds.addAll(members.map { it.id })
                _uiState.value = TripEditorUiState(
                    isEditMode = true,
                    isLoading = false,
                    tripName = trip?.name.orEmpty(),
                    participants = participantItems,
                    homeCurrency = trip?.homeCurrency ?: "USD"
                )
            }
        }
    }

    fun onTripNameChanged(name: String) {
        _uiState.update { it.copy(tripName = name) }
    }
    fun onHomeCurrencySelected(currencyCode: String) {
        _uiState.update { it.copy(homeCurrency = currencyCode) }
    }
    fun onNewParticipantNameChanged(name: String) {
        _uiState.update { it.copy(newParticipantName = name) }
    }

    fun addParticipant() {
        val participants = _uiState.value.participants
        val newParticipantName = _uiState.value.newParticipantName.trim()

        val isDuplicate = participants.any {
            it.participant.name.trim().equals(newParticipantName, ignoreCase = true)
        }

        if (newParticipantName.isBlank()) {
            return
        } else if (isDuplicate) {
            _events.trySend(TripEditorEvent.ShowSnackbar("Participant already added."))
            return
        }

        val newParticipant = Participant(
            id = UUID.randomUUID().toString(),
            tripId = resolvedTripId,
            name = newParticipantName,
            avatarColorIndex = participants.size
        )

        _uiState.update { currentState ->
            currentState.copy(
                participants = currentState.participants + ParticipantItemUi(
                    participant = newParticipant,
                    isUsedByExpense = false,
                    isUsedBySettlement = false,
                ),
                newParticipantName = ""
            )
        }
    }

    fun removeParticipant(participantId: String) {
        if (participantId !in persistedParticipantIds) {
            _uiState.update { state ->
                state.copy(participants = state.participants.filterNot { it.participant.id == participantId })
            }
            return
        } else {
            viewModelScope.launch {
                deleteParticipantUseCase(participantId)
                    .onSuccess {
                        persistedParticipantIds.remove(participantId)
                        _uiState.update { state ->
                            state.copy(participants = state.participants.filterNot { it.participant.id  == participantId })
                        }
                    }
                    .onFailure {
                        val name = _uiState.value.participants.firstOrNull { it.participant.id == participantId }?.participant?.name ?: "Member"
                        _events.send(
                            TripEditorEvent.ShowSnackbar(
                                "Cannot remove $name: already used in an expense or settlement."
                            )
                        )
                    }
            }
        }
    }

    fun saveTrip() {
        val state = _uiState.value

        if (!state.canSave) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val trip = existingTrip?.copy(
                name = state.tripName.trim(),
                homeCurrency = state.homeCurrency,
            ) ?: Trip(
                id = resolvedTripId,
                name = state.tripName.trim(),
                homeCurrency = state.homeCurrency,
                isSettled = false,
                isDemo = false,
                createdAtEpochMs = System.currentTimeMillis()
            )

            tripRepository.upsertTrip(trip)
            state.participants.forEach { tripRepository.upsertParticipant(it.participant) }
            _events.send(TripEditorEvent.NavigateBack)
        }
    }
}