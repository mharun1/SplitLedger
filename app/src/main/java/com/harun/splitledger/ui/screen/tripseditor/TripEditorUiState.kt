package com.harun.splitledger.ui.screen.tripseditor

import com.harun.splitledger.domain.model.Participant

data class TripEditorUiState (
    val isEditMode: Boolean = false,
    val isLoading: Boolean = true,
    val tripName: String = "",
    val homeCurrency: String = "",
    val participants: List<Participant> = emptyList(),
    val newParticipantName: String = "",
    val isSaving: Boolean = false,
) {
    val canSave: Boolean
        get() = tripName.isNotBlank() && participants.isNotEmpty() && !isSaving
}