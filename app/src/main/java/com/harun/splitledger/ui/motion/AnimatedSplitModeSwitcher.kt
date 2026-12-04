package com.harun.splitledger.ui.motion

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.harun.splitledger.domain.model.SplitMode
import com.harun.splitledger.ui.helper.rememberReducedMotion

@Composable
fun AnimatedSplitModeSwitcher(
    splitMode: SplitMode,
    modifier: Modifier = Modifier,
    content: @Composable (SplitMode) -> Unit,
) {
    val reduceMotion = rememberReducedMotion()

    AnimatedContent(
        targetState = splitMode,
        transitionSpec = {
            when {
                reduceMotion -> {
                    EnterTransition.None togetherWith ExitTransition.None
                }

                targetState.ordinal == initialState.ordinal -> {
                    fadeIn() togetherWith fadeOut()
                }

                targetState.ordinal > initialState.ordinal -> {
                    slideInHorizontally { width -> width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> -width } + fadeOut()
                }

                else -> {
                    slideInHorizontally { width -> -width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> width } + fadeOut()
                }
            }.using(SizeTransform(clip = false))
        },
        label = "split mode animation",
        modifier = modifier
    ) { targetMode ->
        content(targetMode)
    }
}