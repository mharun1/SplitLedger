package com.harun.splitledger.ui.motion

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.harun.splitledger.ui.helper.rememberReducedMotion
import com.harun.splitledger.ui.theme.SplitLedgerTheme

@Composable
fun DivergingBalanceBar(
    netFraction: Float,
    modifier: Modifier = Modifier
) {
    val clamped = netFraction.coerceIn(-1f, 1f)

    val debtFraction = if (clamped < 0f) -clamped else 0f
    val creditFraction = if (clamped > 0f) clamped else 0f

    val reduceMotion = rememberReducedMotion()
    val animationSpec: AnimationSpec<Float> = if (reduceMotion) {
        snap()
    } else {
        spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMediumLow)
    }

    val animatedDebtFraction: Float by animateFloatAsState(
        targetValue = debtFraction,
        animationSpec = animationSpec
    )

    val animatedCreditFraction: Float by animateFloatAsState(
        targetValue = creditFraction,
        animationSpec = animationSpec
    )

    Row(
        modifier = modifier
            .height(10.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(100))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Box(
            contentAlignment = Alignment.CenterEnd,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            if (animatedDebtFraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedDebtFraction.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
                        .background(SplitLedgerTheme.semanticColors.debt)
                )
            }
        }
        Box(
            modifier = Modifier
                .width(2.dp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.outline)
        )
        Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            if (animatedCreditFraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedCreditFraction.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp))
                        .background(SplitLedgerTheme.semanticColors.credit)
                )
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    SplitLedgerTheme {
        DivergingBalanceBar(
            netFraction = 1f
        )
    }
}