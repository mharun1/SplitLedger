package com.harun.splitledger.ui.motion

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.harun.splitledger.ui.helper.rememberReducedMotion
import com.harun.splitledger.ui.theme.tabular

@Composable
fun AnimatedMoneyCounter(
    formattedAmount: String,
    targetAmountMinor: Long,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
) {
    val textStyle = style.tabular()
    val reduceMotion = rememberReducedMotion()

    AnimatedContent(
        targetState = targetAmountMinor to formattedAmount,
        label = "money counter animation",
        transitionSpec = {
            when {
                reduceMotion -> {
                    EnterTransition.None togetherWith ExitTransition.None
                }

                targetState.first == initialState.first -> {
                    fadeIn() togetherWith fadeOut()
                }

                targetState.first > initialState.first -> {
                    slideInVertically { height -> height } + fadeIn() togetherWith
                            slideOutVertically { height -> -height } + fadeOut()
                }

                else -> {
                    slideInVertically { height -> -height } + fadeIn() togetherWith
                            slideOutVertically { height -> height } + fadeOut()
                }
            }.using(SizeTransform(clip = false))
        },
        modifier = modifier
    ) { (_, formatted) ->
        Text(
            text = formatted,
            style = textStyle,
            color = color,
            maxLines = 1,
            softWrap = false,
        )
    }
}