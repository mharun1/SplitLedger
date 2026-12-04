package com.harun.splitledger.ui.motion

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.harun.splitledger.ui.helper.rememberReducedMotion

@Composable
fun Modifier.tripSharedBounds(
    key: TripSharedElementKey,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
): Modifier {
    val reduceMotion = rememberReducedMotion()

    return if (reduceMotion) {
        this
    } else {
        with(sharedTransitionScope) {
            this@tripSharedBounds.sharedBounds(
                sharedContentState = rememberSharedContentState(key),
                animatedVisibilityScope = animatedVisibilityScope,
            )
        }
    }
}

@Composable
fun Modifier.tripSharedElement(
    key: TripSharedElementKey,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
): Modifier {
    val reduceMotion = rememberReducedMotion()

    return if (reduceMotion) {
        this
    } else {
        with(sharedTransitionScope) {
            this@tripSharedElement.sharedElement(
                sharedContentState = rememberSharedContentState(key),
                animatedVisibilityScope = animatedVisibilityScope
            )
        }
    }
}
data class TripSharedElementKey(
    val tripId: String,
    val type: TripSharedElementType
)

enum class TripSharedElementType {
    CardBounds,
    Title,
    TotalAmount,
}