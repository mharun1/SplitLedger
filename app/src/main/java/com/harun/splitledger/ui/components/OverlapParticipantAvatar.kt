package com.harun.splitledger.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.harun.splitledger.domain.model.Participant
import com.harun.splitledger.ui.theme.SplitLedgerTheme

@Composable
fun OverlapParticipantAvatar(
    modifier: Modifier = Modifier,
    members: List<Participant>,
    borderColor: Color,
    avatarSize: Dp = 28.dp,
) {
    val visible = members.take(4)
    val overlap = 8.dp
    Box(modifier = modifier) {
        visible.forEachIndexed { index, participant ->
            AvatarInitials(
                initials = participant.name.toInitials(),
                colorIndex = participant.avatarColorIndex,
                size = avatarSize,
                borderColor = borderColor,
                modifier = Modifier.offset(x = (avatarSize - overlap) * index),
            )
        }
    }
}

@Composable
fun AvatarInitials(
    modifier: Modifier = Modifier,
    initials: String,
    colorIndex: Int,
    size: Dp = 32.dp,
    borderColor: Color? = null,
) {
    val palette = SplitLedgerTheme.semanticColors.avatarColors
    val fill = palette[colorIndex % palette.size]
    val borderModifier = if (borderColor != null) {
        Modifier.border(1.5.dp, borderColor, CircleShape)
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(fill)
            .then(borderModifier),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
            ),
        )
    }
}

private fun String.toInitials(): String {
    val words = this.trim()
        .split("\\s+".toRegex())
        .filter { it.isNotBlank() }

    if (words.isEmpty()) return ""

    if (words.size == 1) {
        return words.first().take(2).uppercase()
    }

    return words.take(2)
        .mapNotNull { it.firstOrNull { ch -> ch.isLetterOrDigit() }?.uppercaseChar() }
        .joinToString("")
}