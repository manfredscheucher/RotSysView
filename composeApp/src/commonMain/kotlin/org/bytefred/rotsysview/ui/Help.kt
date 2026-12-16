package org.bytefred.rotsysview.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp

/** The Help menu's pages, in menu order (About has its own dialog). */
enum class HelpPage(val title: String) {
    GENERAL("General"),
    VISUALIZATION("Visualization"),
    WIDGETS("Widgets"),
    FORMATS("Formats"),
    SHORTCUTS("Keyboard shortcuts"),
    FURTHER_READING("Further reading"),
}

/** One Help page in a [BigDialog]: plain paragraphs; the shortcuts page lists the keys in bold, Further reading one link per line. */
@Composable
fun HelpDialog(page: HelpPage, onDismiss: () -> Unit) {
    BigDialog(page.title, onDismiss, buttons = { TextButton(onClick = onDismiss) { Text("OK") } }) {
        val vScroll = rememberScrollState()
        ScrollbarBox(vScroll, Modifier.weight(1f).fillMaxWidth()) {
            Column(
                Modifier.verticalScroll(vScroll).padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(if (page == HelpPage.SHORTCUTS) 4.dp else 12.dp),
            ) {
                when (page) {
                    HelpPage.SHORTCUTS -> {
                        for ((key, action) in SHORTCUTS) KeyLine(key, action)
                        Paragraph(SHORTCUTS_NOTE)
                    }
                    HelpPage.FURTHER_READING -> for ((line, url) in FURTHER_READING) ReadingLine(line, url, MaterialTheme.typography.bodyLarge)
                    else -> for (text in helpText(page)) Paragraph(text, checkNeeded = text in CHECK_NEEDED_HELP)
                }
            }
        }
    }
}

/** The paragraphs of [page] as plain text (the shortcuts page: "key: action" per key). */
internal fun helpText(page: HelpPage): List<String> = when (page) {
    HelpPage.GENERAL -> GENERAL_TEXT
    HelpPage.VISUALIZATION -> VISUALIZATION_TEXT
    HelpPage.WIDGETS -> WIDGETS_TEXT
    HelpPage.FORMATS -> FORMATS_TEXT
    HelpPage.SHORTCUTS -> SHORTCUTS.map { (key, action) -> "$key: $action" } + SHORTCUTS_NOTE
    HelpPage.FURTHER_READING -> FURTHER_READING.map { it.first }
}

/** A paragraph; [checkNeeded]: not yet approved by Manfred (the amber tag right after its text). */
@Composable
private fun Paragraph(text: String, checkNeeded: Boolean = false) {
    if (!checkNeeded) {
        Text(text, style = MaterialTheme.typography.bodyLarge)
        return
    }
    Row {
        TightText(text, Modifier.weight(1f, fill = false), MaterialTheme.typography.bodyLarge)
        CheckNeeded()
    }
}

/** A shortcut: the key in bold, then what it does. */
@Composable
private fun KeyLine(key: String, action: String) {
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(key) }
            append(": $action")
        },
        style = MaterialTheme.typography.bodyLarge,
    )
}

/** [eps] as typed and shown: `1e-8`, not `1.0E-8` (the JVM's toString). */
fun epsText(eps: Double): String = eps.toString().replace("E", "e").replace(".0e", "e")

/** What rotation systems are (the first Help paragraph). */
internal const val ROTSYS_INTRO = "RotSysView shows rotation systems of complete graphs K_n: the counterclockwise " +
    "order of the edges at each vertex. A drawable rotation system determines which edges cross; RotSysView " +
    "draws a simple drawing of K_n with it, in which every two edges meet at most once."

private val GENERAL_TEXT = listOf(
    ROTSYS_INTRO,
    "Click a light yellow face to flip (a menu if there are several flips). A flip (a, b, c) swaps b and c around " +
        "a and a and c around b; only flips that keep the system drawable are offered. Right-click a face (Ctrl+click " +
        "on a Mac, long press on touch screens) for its flips and Make outer face. Drag to pan, zoom with the wheel " +
        "or by pinching.",
    "A rotation system that is not drawable is shown with the obstruction it contains (Pi4o, Pi5,1o or Pi5,2o).",
    SPHERE_TEXT,
    "The Rotation system menu has Examples…, Import… and Export… (text), Open file…, Save file… and " +
        "Export SVG…; a set of several systems: < > in the toolbar or PageUp / PageDown step through it. Examples… " +
        "opens an entry at its first system; for a family the toolbar's n field changes n. The (i) of the selected entry says " +
        "what it is and lists its literature. Undo and Redo are in the Edit menu.",
    EXAMPLE_LINK_TEXT,
)

/** The example links (web, 2026-12-08). */
private const val EXAMPLE_LINK_TEXT = "On the web, the address of the page names the example shown (?example=<name>, " +
    "&number=<k> for member k of a set, &n=<n> for C_n and T_n), so it can be shared as a link to that example."

/** The sphere view (2026-12-16). */
private const val SPHERE_TEXT = "View > Sphere (3D) shows the drawing on a sphere, the back side faint. Drag to rotate, " +
    "wheel or pinch to zoom, arrow keys turn it, 0 resets. It stays on while you flip, undo or step through a set; " +
    "Back to plane or Esc returns."

/** The Symmetries row of Properties (2026-12-08). */
private const val SYMMETRIES_TEXT = "Symmetries (in Properties): how many vertex relabelings keep every rotation " +
    "(rotations) or reverse every rotation (mirrored), e.g. 12 (6 rotations, 6 mirrored)."

/** Paragraphs not yet approved by Manfred (doc/CHECK_NEEDED.md). */
private val CHECK_NEEDED_HELP = setOf(EXAMPLE_LINK_TEXT, SYMMETRIES_TEXT, SPHERE_TEXT)

private val VISUALIZATION_TEXT = listOf(
    "Every crossing becomes a vertex (the planarization). Settings > Planarization chooses how the order of the " +
        "crossings along the edges is found: routing (default: the edges are inserted one by one, leaving and " +
        "entering their vertices where the rotations say and crossing exactly the right edges), SAT, or a " +
        "search. Each gives a drawing with this rotation system, not always the same one; SAT and the search " +
        "are slow from n = 6 on.",
    "Iterated Tutte embedding: the outer face is a regular polygon, every other vertex sits at the weighted " +
        "average of its neighbors. Then each edge weight moves towards the squared edge length and grows with the " +
        "areas of its two faces, and the graph is embedded again, up to Max. iterations " +
        "times (Edge colors: 100, Vertex colors: 20). Every edge is a B-spline through its crossings.",
    "The outer face is the face with the fewest crossings (Edge colors), or a face of vertices only, else the " +
        "largest (Vertex colors); right-click a face for Make outer face.",
)

private val WIDGETS_TEXT = listOf(
    "Widgets are columns next to the canvas (below it on a narrow window); the toolbar and the View menu show " +
        "and hide them.",
    "Properties: n, crossings, flips, drawable, crossing-maximal (every K4 crossed), naturally or lex-min " +
        "labeled, convex, h-convex, generalized twisted, and the size of the planarization.",
    SYMMETRIES_TEXT,
    "Encoding: the rotations and the JSON line; edit them and press Apply. Relabel switches to the lex-min labeling.",
    "Crossings: every crossing pair and the crossings per edge; pointing at one highlights its edges.",
    "Flips: the possible flips; click one to flip, pointing at one highlights its edges and faces.",
    "Settings: style, colors, line width, vertex numbers, the number of widgets open at once, the planarization " +
        "and the Tutte iteration.",
)

private val FORMATS_TEXT = listOf(
    "Rotations: one line per vertex 0, 1, ..., n-1, its rotation (0-based, as pyrslib's to_string). Lines with the numbers 1..n are " +
        "read as 1-based. Several systems are separated by an empty line.",
    "JSON: [[1,2,3],[0,2,3],[0,1,3],[0,1,2]], one system per line (rotsys-sat's output).",
    "Lidický's lines: n 0  1:432 2:431 3:412 4:123, 1-based (the data of Balogh, Lidický, Salazar).",
    "Save file writes JSON {\"name\": ..., \"rotation_systems\": [...]} or the JSON lines as text. A file with " +
        "several systems is loaded as a set.",
)

/** Databases and websites (not in the Examples dialog): one line per link ("name: description", url; the name is the link). */
private val FURTHER_READING = listOf(
    "rotsys-sat examples on GitHub: data of most examples" to "https://github.com/manfredscheucher/rotsys-sat/tree/main/examples",
    "OEIS A276110: number of simple drawings of K_n" to "https://oeis.org/A276110",
    "Balogh, Lidický, Salazar: drawings of small K_n (mirror images counted separately)" to "https://lidicky.name/pub/hill/",
)

/** The keyboard shortcuts page: key and action. */
private val SHORTCUTS = listOf(
    "Esc" to "close the open menu; leave the sphere view",
    "Ctrl+O" to "open a file",
    "Ctrl+S" to "save to a file",
    "Ctrl+Z" to "undo",
    "Ctrl+Shift+Z or Ctrl+Y" to "redo",
    "+ / −" to "zoom in / out",
    "Home or 0" to "fit (on the sphere: reset the view)",
    "Arrow keys" to "turn the sphere",
    "PageUp or , / PageDown or ." to "previous / next rotation system of a file or example set",
    "Mouse" to "click a light yellow face to flip, right-click a face (long press on touch screens) for its " +
        "menu, drag to pan (on the sphere: to rotate), wheel or pinch to zoom",
)

private const val SHORTCUTS_NOTE = "On a Mac, Cmd works like Ctrl and Ctrl+click like a right-click. The keys " +
    "do nothing while you type in a field or a menu is open (except Esc, Ctrl+O and Ctrl+S)."
