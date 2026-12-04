package com.harun.splitledger.ui.motion

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.harun.splitledger.ui.helper.rememberReducedMotion
import com.harun.splitledger.ui.theme.SplitLedgerTheme
import com.harun.splitledger.ui.theme.tabular

@Composable
fun RemainderValidationPill(
    isBalanced: Boolean,
    message: String,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReducedMotion()
    val semantic = SplitLedgerTheme.semanticColors

    val backgroundColor = if (isBalanced) semantic.creditContainer else semantic.debtContainer
    val contentColor = if (isBalanced) semantic.onCreditContainer else semantic.onDebtContainer
    val animationSpec: AnimationSpec<Color> = if (reduceMotion) {
        snap()
    } else {
        tween()
    }

    val isBalancedSemanticBackgroundColor: Color by animateColorAsState(
        targetValue = backgroundColor,
        animationSpec = animationSpec,
        label = "isBalanced semantic background",
    )

    val isBalancedSemanticContentColor: Color by animateColorAsState(
        targetValue = contentColor,
        animationSpec = animationSpec,
        label = "isBalanced semantic content",
    )

    Surface(
        color = isBalancedSemanticBackgroundColor,
        contentColor = isBalancedSemanticContentColor,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.animateContentSize(
            if (reduceMotion) {
                snap()
            } else {
                tween()
            }
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(8.dp)
        ) {
            Icon(
                imageVector = if (isBalanced) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.labelLarge.tabular(),
            )
        }
    }
}

@Preview
@Composable
private fun PreviewTrue() {
    SplitLedgerTheme {
        RemainderValidationPill(
            isBalanced = true,
            message = "The balanced is balancing",
        )
    }
}

@Preview
@Composable
private fun PreviewFalse() {
    SplitLedgerTheme {
        RemainderValidationPill(
            isBalanced = false,
            message = "The balanced is not balancing",
        )
    }
}