package com.fortnitecloudsync.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fortnitecloudsync.data.PresenceController

/**
 * The "Players left" section of the Party tab.
 *
 * It shows one number, and only when Epic sent it: `N players left`, with the same
 * words as the content description so TalkBack reads the line itself. When there
 * is no number it shows one plain sentence about that, and never a stand-in count.
 *
 * The line is a polite live region, so a new number is read out when it arrives.
 * The view also announces the sentence once per change, so the number is heard
 * even when focus sits on the button.
 */
@Composable
internal fun PlayersLeftSection() {
    val state by PresenceController.state.collectAsState()
    val view = LocalView.current

    LaunchedEffect(state.sentence) {
        val sentence = state.sentence
        if (!sentence.isNullOrBlank()) view.announceForAccessibility(sentence)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "Players left in your match.",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )

        val sentence = state.sentence
        if (sentence != null) {
            Text(
                sentence,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        contentDescription = sentence
                        liveRegion = LiveRegionMode.Polite
                    }
            )
        } else {
            Text(
                "Players left. No number from Epic for this match.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        OutlinedButton(
            onClick = { PresenceController.refresh() },
            enabled = !state.busy,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .semantics {
                    contentDescription = "Refresh players left"
                }
        ) {
            Text(if (state.busy) "Refreshing players left" else "Refresh players left")
        }
    }
}
