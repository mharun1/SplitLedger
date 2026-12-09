package com.harun.splitledger.ui.screen.tripseditor

sealed interface TripEditorEvent {
    data class ShowSnackbar(val message: String): TripEditorEvent
    data object NavigateBack : TripEditorEvent
}