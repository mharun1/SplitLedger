package com.harun.splitledger.ui.screen.tripeditor

sealed interface TripEditorEvent {
    data class ShowSnackbar(val message: String): TripEditorEvent
    data object NavigateBack : TripEditorEvent
}