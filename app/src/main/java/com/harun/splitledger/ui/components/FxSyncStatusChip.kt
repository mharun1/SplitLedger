package com.harun.splitledger.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.harun.splitledger.domain.model.FxSyncState
import com.harun.splitledger.ui.theme.SplitLedgerTheme
import com.harun.splitledger.ui.theme.tabular

@Composable
fun FxSyncStatusChip(
    fxSyncState: FxSyncState,
    isStale: Boolean,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val (containerColor, contentColor, icon) = when {
        fxSyncState is FxSyncState.Syncing -> {
            Triple(
                MaterialTheme.colorScheme.primaryContainer,
                MaterialTheme.colorScheme.onPrimaryContainer,
                null
            )
        }
        fxSyncState is FxSyncState.Error -> {
            Triple(
                SplitLedgerTheme.semanticColors.debtContainer,
                SplitLedgerTheme.semanticColors.onDebtContainer,
                Icons.Rounded.ErrorOutline
            )
        }
        isStale -> {
            Triple(
                SplitLedgerTheme.semanticColors.warningContainer,
                SplitLedgerTheme.semanticColors.onWarningContainer,
                Icons.Rounded.CloudOff
            )
        }
        else -> {
            Triple(
                SplitLedgerTheme.semanticColors.creditContainer,
                SplitLedgerTheme.semanticColors.onCreditContainer,
                Icons.Rounded.CloudDone
            )
        }
    }

    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(100),
        onClick = onClick,
        modifier = modifier.semantics { contentDescription = label }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            if (icon == null) {
                CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(14.dp),
                    color = contentColor
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }

            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.tabular(),
            )
        }
    }
}