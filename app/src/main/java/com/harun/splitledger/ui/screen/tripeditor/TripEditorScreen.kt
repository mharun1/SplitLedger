package com.harun.splitledger.ui.screen.tripeditor

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle

@Composable
fun TripEditorScreen(
    onNavigateBack: () -> Unit,
    viewModel: TripEditorViewModel,
    modifier: Modifier = Modifier,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackBarHostState = remember { SnackbarHostState() }

    LaunchedEffect(lifecycleOwner, viewModel) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.events.collect { event ->
                when (event) {
                    is TripEditorEvent.NavigateBack -> { onNavigateBack() }
                    is TripEditorEvent.ShowSnackbar -> {
                        snackBarHostState.showSnackbar(event.message)
                    }
                }
            }
        }
    }

    TripEditorContent(
        uiState = uiState,
        snackBarHostState = snackBarHostState,
        onNavigateBackClick = onNavigateBack,
        onSave = viewModel::saveTrip,
        onTripNameChange = viewModel::onTripNameChanged,
        onHomeCurrencySelected = viewModel::onHomeCurrencySelected,
        onAddParticipantClick = viewModel::addParticipant,
        onNewParticipantNameChange = viewModel::onNewParticipantNameChanged,
        onDeleteClick = viewModel::removeParticipant,
        modifier = modifier
    )
}