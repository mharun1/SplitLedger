package com.harun.splitledger.ui.navigation

import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay
import com.harun.splitledger.ui.screen.tripeditor.TripEditorScreen
import com.harun.splitledger.ui.screen.tripeditor.TripEditorViewModel
import com.harun.splitledger.ui.screen.trips.TripsScreen

@Composable
fun SplitLedgerNavHost(
    sharedTransitionScope: SharedTransitionScope,
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(TripsRoute)

    NavDisplay(
        backStack = backStack,
        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<TripsRoute> {
                val animatedScope = LocalNavAnimatedContentScope.current

                TripsScreen(
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedScope,
                    onTripClick = { tripId -> backStack.add(TripDetailRoute(tripId)) },
                    onCreateTripClick = dropUnlessResumed { backStack.add(TripEditorRoute()) },
                    onSettingsClick = dropUnlessResumed { backStack.add(SettingsRoute) },
                )
            }
            entry<TripDetailRoute> { route ->
                PlaceholderScreen(
                    title = "Trip Detail (${route.tripId})",
                    onBack = dropUnlessResumed { if (backStack.size > 1) backStack.removeLastOrNull() },
                    actions = listOf(
                        "Edit Trip" to dropUnlessResumed { backStack.add(TripEditorRoute(route.tripId)) },
                        "Add Expense" to dropUnlessResumed { backStack.add(ExpenseEditorRoute(route.tripId)) },
                    ),
                )
            }
            entry<ExpenseEditorRoute> { route ->
                PlaceholderScreen(
                    title = "Expense: ${route.expenseId} from Trip: ${route.tripId}",
                    onBack = dropUnlessResumed { if (backStack.size > 1) backStack.removeLastOrNull() },
                    actions = emptyList()
                )
            }
            entry<TripEditorRoute> { route ->
                val viewModel = hiltViewModel<TripEditorViewModel, TripEditorViewModel.Factory> { factory ->
                    factory.create(route.tripId)
                }

                TripEditorScreen(
                    onNavigateBack = dropUnlessResumed {
                        if (backStack.size > 1) backStack.removeLastOrNull()
                    },
                    viewModel = viewModel,
                )
            }
            entry<SettingsRoute> {
                PlaceholderScreen(
                    title = "Settings Screen",
                    onBack = dropUnlessResumed { if (backStack.size > 1) backStack.removeLastOrNull() },
                    actions = emptyList()
                )
            }
        },
        modifier = modifier
    )
}

@Composable
private fun PlaceholderScreen(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: List<Pair<String, () -> Unit>>,
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxSize()
    ) {
        Text(text = title)
        actions.forEach { (label, onClick) ->
            Button(onClick = onClick) {
                Text(text = label)
            }
        }
        onBack?.let {
            OutlinedButton(onClick = it) {
                Text(text = "Back")
            }
        }
    }
}