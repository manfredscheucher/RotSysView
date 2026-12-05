package org.bytefred.rotsysview.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * A slim notice above the canvas (ArrView's): one short [text], "Don't show again" and a close
 * button. It blocks nothing (no dialog for what is only information).
 */
@Composable
fun NoticeBar(text: String, onClose: () -> Unit, onDontShowAgain: () -> Unit) {
    Surface(Modifier.fillMaxWidth().testTag("notice-bar"), color = MaterialTheme.colorScheme.tertiaryContainer) {
        Row(Modifier.padding(start = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text, Modifier.weight(1f).testTag("notice-text"), style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            TextButton(onClick = onDontShowAgain, modifier = Modifier.testTag("notice-dont-show")) { Text("Don't show again") }
            TextButton(onClick = onClose, modifier = Modifier.testTag("notice-close")) { Text("✕") }
        }
    }
}

/** The notice after a load of [count] rotation systems. */
internal fun setsNotice(count: Int) = "$count rotation systems loaded: switch between them with < > at the top (PageUp / PageDown)."
