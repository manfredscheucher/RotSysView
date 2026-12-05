package org.bytefred.rotsysview.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The info element of all of Manfred's apps (UI conventions 2026-12-05): [header] (the compact,
 * essential part), then a small circled "i"; a click expands [info] inline below, a second click
 * folds it. Expert information (background, sources, theory) lives there, never in a modal dialog.
 * Test tags `info-[tag]` (the icon) and `info-[tag]-text` (the expanded part).
 */
@Composable
fun InfoRow(tag: String, header: @Composable RowScope.() -> Unit, info: @Composable ColumnScope.() -> Unit) {
    var open by remember { mutableStateOf(false) }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            header()
            InfoIcon(tag, open) { open = !open }
        }
        if (open) Column(
            Modifier.fillMaxWidth().padding(vertical = 2.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp).testTag("info-$tag-text"),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            content = info,
        )
    }
}

/** [InfoRow] whose info is the plain [text]. */
@Composable
fun InfoRow(tag: String, text: String, header: @Composable RowScope.() -> Unit) =
    InfoRow(tag, header) { Text(text, style = MaterialTheme.typography.bodySmall) }

/** The "i" in a circle (a glyph in a drawn circle, no icon font), filled while [open]. */
@Composable
private fun InfoIcon(tag: String, open: Boolean, onClick: () -> Unit) {
    val color = MaterialTheme.colorScheme.primary
    Box(
        Modifier.padding(4.dp).size(18.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onClick)
            .border(1.5.dp, color, CircleShape)
            .then(if (open) Modifier.background(color) else Modifier)
            .testTag("info-$tag"),
        contentAlignment = Alignment.Center,
    ) {
        Text("i", color = if (open) MaterialTheme.colorScheme.onPrimary else color, fontSize = 11.sp, fontWeight = FontWeight.Bold, lineHeight = 11.sp)
    }
}
