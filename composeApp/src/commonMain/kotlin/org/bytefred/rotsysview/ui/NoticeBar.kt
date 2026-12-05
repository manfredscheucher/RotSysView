package org.bytefred.rotsysview.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
            IconButton(onClick = onClose, modifier = Modifier.size(32.dp).testTag("notice-close")) { CloseCross() }
        }
    }
}

/** A drawn x (a text glyph such as U+2715 is missing in the web font: a box, and a font download attempt). */
@Composable
private fun CloseCross() {
    val color = MaterialTheme.colorScheme.onTertiaryContainer
    Canvas(Modifier.size(12.dp).semantics { contentDescription = "Close" }) {
        val w = 1.6.dp.toPx()
        drawLine(color, Offset(0f, 0f), Offset(size.width, size.height), w, StrokeCap.Round)
        drawLine(color, Offset(size.width, 0f), Offset(0f, size.height), w, StrokeCap.Round)
    }
}

/** The notice after a load of [count] rotation systems. */
internal fun setsNotice(count: Int) = "$count rotation systems loaded: step through them with < > (PageUp / PageDown)."
