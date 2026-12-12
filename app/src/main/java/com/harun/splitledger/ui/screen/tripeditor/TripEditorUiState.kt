package com.harun.splitledger.ui.screen.tripeditor

import com.harun.splitledger.domain.model.Participant

data class TripEditorUiState (
    val isEditMode: Boolean = false,
    val isLoading: Boolean = true,
    val tripName: String = "",
    val homeCurrency: String = "",
    val participants: List<ParticipantItemUi> = emptyList(),
    val newParticipantName: String = "",
    val isSaving: Boolean = false,
) {
    val canSave: Boolean
        get() = tripName.isNotBlank() && participants.isNotEmpty() && !isSaving
}

data class ParticipantItemUi(
    val participant: Participant,
    val isUsedByExpense: Boolean,
    val isUsedBySettlement: Boolean
) {
    val canDelete: Boolean get() = !isUsedBySettlement && !isUsedByExpense
}