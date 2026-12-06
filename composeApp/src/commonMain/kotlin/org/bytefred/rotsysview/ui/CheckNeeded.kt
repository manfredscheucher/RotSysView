package org.bytefred.rotsysview.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The "check needed" marker of all of Manfred's apps (UI convention 7, like Wikipedia's "citation
 * needed"): a small amber tag after content he has not approved yet; a click shows why inline ("Not yet
 * reviewed by the author"). Every marked item is listed in doc/CHECK_NEEDED.md.
 */
@Composable
fun CheckNeeded(modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    Text(
        if (open) "check needed: $NOT_REVIEWED" else "check needed",
        modifier.padding(start = 6.dp)
            .clickable(role = Role.Button) { open = !open }
            .semantics { contentDescription = NOT_REVIEWED }
            .testTag("check-needed"),
        color = AMBER,
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
    )
}

private const val NOT_REVIEWED = "Not yet reviewed by the author"

/** Amber, readable on the light and the dialog background. */
private val AMBER = Color(0xFFB26A00)
