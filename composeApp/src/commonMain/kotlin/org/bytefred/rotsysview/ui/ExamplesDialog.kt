package org.bytefred.rotsysview.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.bytefred.rotsysview.core.ExampleFamily
import org.bytefred.rotsysview.core.ExampleGroup
import org.bytefred.rotsysview.core.ExampleSet
import org.bytefred.rotsysview.core.ExampleProperty
import org.bytefred.rotsysview.core.Examples

/**
 * What the Examples dialog remembers between openings ([AppState.examples]): the expanded groups
 * (everything starts collapsed), the property filter, the selected set, the chosen member per set
 * and the scroll position. Reopening shows the tree exactly as it was left.
 */
class ExamplesState {
    val expanded = mutableStateListOf<String>()
    /** The selected set, or null (then maybe [family] is selected). */
    var selected by mutableStateOf<ExampleSet?>(null)
    var family by mutableStateOf<ExampleFamily?>(null)

    /** Show only examples with all of these properties (a list keeps its matching members on Load). */
    val filter = mutableStateListOf<ExampleProperty>()

    /** The chosen n per family. */
    val familyN = mutableStateMapOf<ExampleFamily, Int>()

    fun nOf(f: ExampleFamily): Int = familyN[f] ?: DEFAULT_FAMILY_N

    /** The chosen member (0-based) per set name; 0 if none was chosen. */
    val index = mutableStateMapOf<String, Int>()
    val scroll = ScrollState(0)

    fun indexOf(set: ExampleSet): Int = index[set.name] ?: 0

    /** Shown under the [filter]: a list always (its members differ), else if it has the properties. */
    fun shows(set: ExampleSet): Boolean = set.properties?.containsAll(filter) ?: true

    fun shows(f: ExampleFamily): Boolean = f.properties.containsAll(filter)

    /** Adds or removes [p] from the filter; a selection it hides is cleared. */
    fun toggleFilter(p: ExampleProperty) {
        if (p in filter) filter.remove(p) else filter.add(p)
        if (selected?.let(::shows) == false) selected = null
        if (family?.let(::shows) == false) family = null
    }

    /** Expands or collapses the node [key]; collapsing a node that holds the selection clears it (as ArrView, PoCoView). */
    fun toggle(key: String) {
        if (key !in expanded) expanded.add(key)
        else {
            expanded.remove(key)
            if (selected?.let { key == treeKey(it.group) } == true) selected = null
            if (key == FAMILIES_KEY) family = null
        }
    }
}

/** The tree keys, as ArrView's and PoCoView's: "G/<group>" and [FAMILIES_KEY]. */
internal fun treeKey(group: ExampleGroup): String = "G/${group.id}"

/** The tree key of the families. */
internal const val FAMILIES_KEY = "Families"

/**
 * The bundled examples ([Examples]) by property: a filter row (show only examples with the chosen
 * properties), the generated families first, then the groups, each named by the property its examples
 * show or obstruct (never by a paper). Every entry shows its properties as small tags. The selected
 * entry shows its parameters, its description and sources behind an [InfoRow]. Choosing an entry, its
 * n / member or a filter computes nothing (the properties of the files are stored); only Load
 * generates or decodes and replaces the rotation system (after "Save changes?", [AppState.leave]). A
 * list loaded under a filter keeps its matching members (decided on Load). The feedback box is last.
 */
@Composable
fun ExamplesDialog(state: AppState, close: () -> Unit) {
    val ex = state.examples
    val open = ex.expanded
    // a typed member number out of range: Load waits until it is fixed
    var indexError by remember { mutableStateOf(false) }
    // the notice is about the link that opened the dialog only
    DisposableEffect(Unit) { onDispose { state.examplesNotice = null } }
    fun load() {
        ex.family?.let { f ->
            val n = ex.nOf(f)
            state.leave { state.loadFamily(f, n); close() }
            return
        }
        val set = ex.selected ?: return
        val filter = ex.filter.toSet()
        if (set.size == 1 || filter.isEmpty()) {
            // the whole set, shown at member i (< > steps through it)
            state.leave { state.loadSet(set.name, RsSet(set.size, set::rotationSystem), ex.indexOf(set), ExampleUrl(set.name)); close() }
            return
        }
        state.leave { state.loadMatching(set, filter, filterText(filter)); close() }
    }
    BigDialog(
        "Examples",
        onDismiss = close,
        buttons = {
            TextButton(onClick = close) { Text("Cancel") }
            TextButton(onClick = ::load, enabled = (ex.selected != null || ex.family != null) && !indexError) { Text("Load") }
        },
    ) {
        // "Example not found" of a link: here, the status line is behind the dialog
        state.examplesNotice?.let { ExamplesNotice(it) }
        // a typed member number is hidden (and moot) under a filter
        FilterRow(ex) { indexError = false }
        ScrollColumn(Modifier.fillMaxSize(), ex.scroll) {
            val families = ExampleFamily.entries.filter(ex::shows)
            if (families.isNotEmpty()) {
                TreeHeader(FAMILIES_KEY, 0, FAMILIES_KEY in open) { ex.toggle(FAMILIES_KEY) }
                HorizontalDivider()
            }
            if (FAMILIES_KEY in open) for (f in families) {
                TreeLeaf(f.title, f.properties, 1, ex.family == f) {
                    if (ex.family != f) indexError = false
                    ex.family = f
                    ex.selected = null
                }
                if (ex.family == f) FamilyDetails(state, f, ex.nOf(f)) { n ->
                    if (n != null) ex.familyN[f] = n
                    indexError = n == null
                }
            }
            for (group in Examples.groups) {
                val sets = Examples.inGroup(group).filter(ex::shows)
                if (sets.isEmpty()) continue
                TreeHeader(group.title, 0, treeKey(group) in open, group.info, group.id, group.checkNeeded) { ex.toggle(treeKey(group)) }
                HorizontalDivider()
                if (treeKey(group) in open) for (set in sets) {
                    TreeLeaf(leafLabel(set, ex.filter.isNotEmpty()), set.properties.orEmpty(), 1, ex.selected == set, set.checkNeeded) {
                        // the same leaf again keeps its (maybe invalid) number field
                        if (ex.selected != set) indexError = false
                        ex.selected = set
                        ex.family = null
                    }
                    if (ex.selected == set) key(set.name) {
                        ExampleDetails(state, set, ex.indexOf(set), ex.filter.toSet()) { i ->
                            if (i != null) ex.index[set.name] = i
                            indexError = i == null
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            FeedbackBox("Know a rotation system that belongs here, or have general feedback?")
        }
    }
}

/** "convex and h-convex": the chosen properties as words. */
private fun filterText(filter: Set<ExampleProperty>): String = filter.joinToString(" and ") { it.label }

/** "Show only:" and a chip per property; several chosen: all of them. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterRow(ex: ExamplesState, onChange: () -> Unit) {
    FlowRow(
        Modifier.fillMaxWidth().padding(bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Show only:", style = MaterialTheme.typography.bodyMedium)
        for (p in ExampleProperty.entries) FilterChip(
            selected = p in ex.filter,
            onClick = { ex.toggleFilter(p); onChange() },
            label = { Text(p.label) },
            modifier = Modifier.testTag("filter-${p.name}"),
        )
    }
}

/** The text of a leaf: the label and, for a list, how many rotation systems it has ([filtered]: decided on Load). */
internal fun leafLabel(set: ExampleSet, filtered: Boolean = false): String = when {
    set.size == 1 -> set.label
    filtered -> "${set.label}, the matching ones"
    else -> "${set.label}, ${set.size} rotation systems"
}

/** The details of the selected family: its n (typed or with − and +) and an [InfoRow] (description, paper). [onN] gets null while n is invalid. */
@Composable
private fun FamilyDetails(state: AppState, f: ExampleFamily, n: Int, onN: (Int?) -> Unit) {
    Column(
        Modifier.padding(start = INDENT + 48.dp, bottom = 8.dp).testTag("family-info"),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        CompactNumberField(
            state, n.toString(), { it.toIntOrNull()?.takeIf { k -> k in f.minN..f.maxN } },
            "${f.minN} to ${f.maxN}", f.maxN.toString().length, "family-n",
            Steppers({ onN(n - 1) }, n > f.minN, { onN(n + 1) }, n < f.maxN), label = "n",
        ) { k -> onN(k) }
        InfoRow("family", { Text(f.description, style = MaterialTheme.typography.bodySmall) }) {
            LinkText("Found in: " + f.link.title.removePrefix("Paper: "), f.link.url, MaterialTheme.typography.bodySmall)
            Text("Generated (rotsys-sat rotsys.py)", style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** The n a family starts with. */
internal const val DEFAULT_FAMILY_N = 6

/** Indentation per tree level. */
private val INDENT = 16.dp

/**
 * A clickable, expand/collapse node at [depth] with a drawn arrow (no glyph: the web font lacks them),
 * the whole width toggles (ArrView's); [checkNeeded] adds the [CheckNeeded] tag, and [info] an "i"
 * (test tag `info-group-[tag]`) that unfolds it below the header.
 */
@Composable
private fun TreeHeader(
    label: String,
    depth: Int,
    open: Boolean,
    info: String? = null,
    tag: String = "",
    checkNeeded: Boolean = false,
    onToggle: () -> Unit,
) {
    var infoOpen by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().clickable { onToggle() }.padding(start = INDENT * depth).padding(vertical = 8.dp).heightIn(min = 32.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TreeArrow(open)
        // gives way, so the tag and the "i" stay visible next to a long heading, and right after the text when it wraps
        TightText(
            label,
            Modifier.weight(1f, fill = false).padding(start = 8.dp),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
        if (checkNeeded) CheckNeeded()
        if (info != null) InfoIcon("group-$tag", infoOpen) { infoOpen = !infoOpen }
    }
    if (info != null && infoOpen) InfoBox("group-$tag", Modifier.padding(start = INDENT * depth + 20.dp, end = 8.dp, bottom = 4.dp)) {
        Text(info, style = MaterialTheme.typography.bodySmall)
    }
}

/** A triangle pointing right (collapsed) or down (expanded). */
@Composable
private fun TreeArrow(open: Boolean) {
    val color = MaterialTheme.colorScheme.onSurface
    Canvas(Modifier.size(12.dp)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            if (open) {
                moveTo(0.05f * w, 0.25f * h)
                lineTo(0.95f * w, 0.25f * h)
                lineTo(0.5f * w, 0.85f * h)
            } else {
                moveTo(0.25f * w, 0.05f * h)
                lineTo(0.85f * w, 0.5f * h)
                lineTo(0.25f * w, 0.95f * h)
            }
            close()
        }
        drawPath(path, color)
    }
}

/** An example leaf: a radio button, its name and its [properties] as small tags; a click selects it. */
@Composable
private fun TreeLeaf(
    name: String,
    properties: Set<ExampleProperty>,
    depth: Int,
    selected: Boolean,
    checkNeeded: Boolean = false,
    onSelect: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth()
            .selectable(selected = selected, onClick = onSelect, role = Role.RadioButton)
            .padding(start = INDENT * depth)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        // name and tags share a narrow row (phones): neither squeezes the other
        NameAndTags(Modifier.weight(1f, fill = false), {
            TightText(name, Modifier.padding(start = 8.dp), MaterialTheme.typography.bodyLarge)
        }) {
            if (properties.isNotEmpty()) Text(
                ExampleProperty.entries.filter { it in properties }.joinToString(" · ") { it.label },
                Modifier.padding(start = 12.dp).testTag("tags-$name"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (checkNeeded) CheckNeeded()
    }
}

/**
 * The info of the selected set: its description if any (with [CheckNeeded] if not yet approved) and an
 * [InfoRow] (its note, papers, data pages and where its data is from), for a list the member number, typed or with − and + (under a [filter] instead the note
 * that Load keeps the matching members). [onIndex] gets the 0-based member, or null while the typed
 * number is invalid.
 */
@Composable
private fun ExampleDetails(state: AppState, set: ExampleSet, index: Int, filter: Set<ExampleProperty>, onIndex: (Int?) -> Unit) {
    Column(
        Modifier.padding(start = INDENT + 48.dp, bottom = 8.dp).testTag("example-info"),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        // what it shows first, where it is from behind the i
        InfoRow("example", {
            // no fallback text: the label already says what it is
            if (set.description.isNotEmpty()) Text(set.description, style = MaterialTheme.typography.bodySmall)
            if (set.checkNeeded) CheckNeeded()
        }) {
            set.note?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            // a paper: where it was found; OEIS and data pages under their own titles
            for (l in set.links.distinctBy { it.url }) {
                LinkText(if (l.title.startsWith("Paper: ")) "Found in: " + l.title.removePrefix("Paper: ") else l.title, l.url, MaterialTheme.typography.bodySmall)
            }
            Text(set.source?.let { "Data: $it" } ?: "Computed", style = MaterialTheme.typography.bodySmall)
        }
        // under a filter, Load keeps the matching members (which they are is decided then)
        if (set.size > 1 && filter.isNotEmpty()) Text("Load keeps the ${filterText(filter)} ones.", style = MaterialTheme.typography.bodySmall)
        else if (set.size > 1) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CompactNumberField(
                state, (index + 1).toString(), { it.toIntOrNull()?.takeIf { i -> i in 1..set.size } },
                "1 to ${set.size}", set.size.toString().length, "example-index",
                Steppers({ onIndex(index - 1) }, index > 0, { onIndex(index + 1) }, index < set.size - 1),
            ) { i -> onIndex(i?.minus(1)) }
            Text("of ${set.size}", Modifier.padding(top = 10.dp), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** A notice line at the top of the Examples dialog ("Example not found: <name>"). */
@Composable
private fun ExamplesNotice(text: String) =
    Text(text, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(bottom = 8.dp).testTag("examples-notice"))
