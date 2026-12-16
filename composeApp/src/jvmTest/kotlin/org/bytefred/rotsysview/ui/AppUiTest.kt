package org.bytefred.rotsysview.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runComposeUiTest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.bytefred.rotsysview.core.ExampleFamily
import org.bytefred.rotsysview.core.ExampleProperty
import org.bytefred.rotsysview.core.Examples
import org.bytefred.rotsysview.core.flipped
import org.bytefred.rotsysview.core.isHConvex
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** The real app driven by clicks and typing. */
@OptIn(ExperimentalTestApi::class)
class AppUiTest {
    private fun state() = AppState(CoroutineScope(SupervisorJob() + Dispatchers.Default))

    @BeforeTest
    fun clearPrefs() = clearInMemoryPrefs()

    @Test
    fun clickAFlipInTheListThenUndo() = runComposeUiTest {
        val s = state()
        setContent { App(s, initialDialog = DialogKind.NONE) }
        waitUntil(timeoutMillis = 10_000) { s.currentDrawing != null }
        val before = s.rs
        val f = s.flips.first()
        onNodeWithTag("flip-${f.a}-${f.b}-${f.c}").performClick()
        waitForIdle()
        assertEquals(before.flipped(f), s.rs)
        waitUntil(timeoutMillis = 10_000) { s.currentDrawing != null }
        onNodeWithText("Edit").performClick()
        onNodeWithText("Undo").performClick()
        waitForIdle()
        assertEquals(before, s.rs)
    }

    /** Properties shows the symmetry group; its "i" says what is counted. */
    @Test
    fun symmetriesRow() = runComposeUiTest {
        val s = state()
        setContent { App(s, initialDialog = DialogKind.NONE) }
        s.loadFamily(ExampleFamily.PERFECT_CONVEX, 7)
        waitForIdle()
        onNodeWithText("14 (7 rotations, 7 mirrored)").assertExists()
        onNodeWithTag("info-symmetries").performClick()
        onNodeWithText(SYMMETRIES_INFO).assertExists()
        s.loadFamily(ExampleFamily.PERFECT_TWISTED, 7)
        waitForIdle()
        onNodeWithText("2 (2 rotations)").assertExists()
    }

    @Test
    fun widgetsStartSetAndMaxWidgets() = runComposeUiTest {
        val s = state()
        // the start is the whole set n6-all
        assertEquals(102, s.rsSet.size)
        assertEquals(0, s.setIndex)
        // a third widget closes the least recently clicked one
        s.touchWidget(Widget.PROPERTIES)
        s.toggleWidget(Widget.SETTINGS)
        assertEquals(listOf(Widget.PROPERTIES, Widget.SETTINGS), s.openWidgets.toList())
        setContent { App(s, initialDialog = DialogKind.NONE) }
        onNodeWithTag("max-widgets-plus").performScrollTo().performClick()
        waitForIdle()
        assertEquals(3, s.maxColumns)
        // the compact field: typed, out of range refused
        onNodeWithTag("max-widgets").performTextReplacement("9")
        waitForIdle()
        assertEquals(3, s.maxColumns)
        onNodeWithTag("max-widgets").performTextReplacement("2")
        waitForIdle()
        assertEquals(2, s.maxColumns)
        onNodeWithTag("max-widgets-plus").performClick()
        waitForIdle()
        s.toggleWidget(Widget.FLIPS)
        assertEquals(3, s.openWidgets.size)
    }

    @Test
    fun welcomeIsANoticeBarUntilDontShowAgain() = runComposeUiTest {
        val s = state()
        setContent { App(s) }
        onNodeWithTag("welcome-text").assertIsDisplayed()
        onNodeWithText("Feedback", substring = true).assertExists()
        onNodeWithTag("big-dialog").assertDoesNotExist()
        // the app is usable while it shows
        onNodeWithText("Rotation system").performClick()
        onNodeWithText("Examples…").assertIsDisplayed()
        onNodeWithText("Cancel").assertDoesNotExist()
        onNodeWithText("Rotation system").performClick()
        onNodeWithTag("welcome-dont-show").performClick()
        waitForIdle()
        onNodeWithTag("welcome-bar").assertDoesNotExist()
        assertEquals("off", loadPref(WELCOME_PREF))
    }

    /** The notice spans the window under the toolbar, also above the widget columns. */
    @Test
    fun noticeBarFullWidth() = runComposeUiTest {
        val s = state()
        s.touchWidget(Widget.PROPERTIES)
        setContent { Box(Modifier.requiredSize(1100.dp, 600.dp)) { App(s) } }
        waitForIdle()
        assertEquals(1100.dp, onNodeWithTag("welcome-bar").getUnclippedBoundsInRoot().width)
    }

    /** The notice text is never cut (no line limit): the Source link stays. */
    @Test
    fun noticeBarNeverCut() = runComposeUiTest {
        val s = state()
        setContent { Box(Modifier.requiredSize(610.dp, 600.dp)) { App(s) } }
        waitForIdle()
        val layouts = mutableListOf<TextLayoutResult>()
        onNodeWithTag("welcome-text").performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        assertTrue(layouts.single().lineCount >= 3, "lines: ${layouts.single().lineCount}")
        assertTrue(!layouts.single().hasVisualOverflow)
        onNodeWithText("Source", substring = true).assertExists()
    }

    @Test
    fun infoIconHasA32DpTouchTarget() = runComposeUiTest {
        val s = state()
        setContent { App(s, initialDialog = DialogKind.NONE) }
        waitForIdle()
        val b = onNodeWithTag("info-flips").getUnclippedBoundsInRoot()
        assertEquals(32.dp, b.width)
        assertEquals(32.dp, b.height)
    }

    @Test
    fun setsNoticeIsABarNotADialog() = runComposeUiTest {
        val s = state()
        setContent { App(s, initialDialog = DialogKind.NONE) }
        s.loadSet("two", RsSet.of(listOf(s.rs, s.rs)))
        waitForIdle()
        onNodeWithTag("notice-text").assertTextEquals(setsNotice(2))
        onNodeWithTag("big-dialog").assertDoesNotExist()
        // the app stays usable: a flip while the notice shows
        waitUntil(timeoutMillis = 10_000) { s.currentDrawing != null }
        val f = s.flips.first()
        onNodeWithTag("flip-${f.a}-${f.b}-${f.c}").performClick()
        waitForIdle()
        assertNotNull(s.notice)
        // close (x): shown again with the next set
        onNodeWithTag("notice-close").performClick()
        waitForIdle()
        onNodeWithTag("notice-bar").assertDoesNotExist()
        s.loadSet("three", RsSet.of(listOf(s.rs, s.rs, s.rs)))
        waitForIdle()
        onNodeWithTag("notice-text").assertTextEquals(setsNotice(3))
        // a single system: the stale notice goes
        s.load("one", s.rs)
        waitForIdle()
        assertNull(s.notice)
        s.loadSet("two", RsSet.of(listOf(s.rs, s.rs)))
        waitForIdle()
        // Don't show again is stored: the next set loads without it
        onNodeWithTag("notice-dont-show").performClick()
        waitForIdle()
        assertNull(s.notice)
        assertEquals("off", loadPref(SETS_NOTICE_PREF))
        s.loadSet("two", RsSet.of(listOf(s.rs, s.rs)))
        waitForIdle()
        assertNull(s.notice)
    }

    @Test
    fun keyboardShortcuts() = runComposeUiTest {
        val s = state()
        setContent { App(s, initialDialog = DialogKind.NONE) }
        waitUntil(timeoutMillis = 10_000) { s.currentDrawing != null }
        val before = s.rs
        s.flip(s.flips.first())
        waitForIdle()
        onNodeWithTag("canvas").performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.Z) } }
        waitForIdle()
        assertEquals(before, s.rs)
        onNodeWithTag("canvas").performKeyInput { withKeyDown(Key.MetaLeft) { withKeyDown(Key.ShiftLeft) { pressKey(Key.Z) } } }
        waitForIdle()
        assertEquals(false, before == s.rs)
        onNodeWithTag("canvas").performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.S) } }
        onNodeWithText("Save JSON").assertIsDisplayed()
        onNodeWithText("Cancel").performClick()
        // also while a text field has focus
        onNodeWithText("Encoding").performClick()
        onNodeWithTag("editor-ROWS").performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.S) } }
        onNodeWithText("Save JSON").assertIsDisplayed()
    }

    @Test
    fun applyRowsValidAndInvalid() = runComposeUiTest {
        val s = state()
        setContent { App(s, initialDialog = DialogKind.NONE) }
        onNodeWithText("Encoding").performClick()
        val perfectTwisted = "1 2 3 4 5\n0 5 4 3 2\n0 1 5 4 3\n0 1 2 5 4\n0 1 2 3 5\n0 1 2 3 4"
        onNodeWithTag("editor-ROWS").performTextReplacement(perfectTwisted)
        onNodeWithTag("apply-ROWS").performClick()
        waitForIdle()
        assertEquals(perfectTwisted, s.rs.toText())
        onNodeWithTag("editor-ROWS").performTextReplacement("1 2\n0 2\n0")
        onNodeWithTag("apply-ROWS").performClick()
        onNodeWithText("Error").assertIsDisplayed()
        onNodeWithText("OK").performClick()
        waitForIdle()
        assertNull(s.error)
        assertEquals(perfectTwisted, s.rs.toText())
    }

    @Test
    fun menusAndDialogsOpen() = runComposeUiTest {
        val s = state()
        setContent { App(s, initialDialog = DialogKind.NONE) }
        onNodeWithText("Rotation system").performClick()
        onNodeWithText("Examples…").performClick()
        onNodeWithText("Families").performClick()
        assertEquals(listOf(FAMILIES_KEY), s.examples.expanded.toList())
        onNodeWithText("Perfect twisted Tn").performClick()
        onNodeWithText("Load").performClick()
        waitUntil(timeoutMillis = 10_000) { s.rs.n == 6 && s.currentDrawing != null }
        assertEquals(ExampleFamily.PERFECT_TWISTED.generate(6), s.rs)
        onNodeWithText("Rotation system").performClick()
        onNodeWithText("Examples…").performClick()
        onNodeWithText("Perfect twisted Tn").assertIsDisplayed()
        // collapsing the node that holds the selection clears it
        onNodeWithText("Families").performClick()
        assertNull(s.examples.family)
        onNodeWithText("Cancel").performClick()
        onNodeWithText("Help").performClick()
        onNodeWithText("Visualization…").performClick()
        onNodeWithText("Iterated Tutte", substring = true).assertIsDisplayed()
        onNodeWithText("OK").performClick()
        waitUntil(timeoutMillis = 10_000) { s.currentDrawing != null }
        assertNotNull(s.currentDrawing)
        // Further reading: the databases and websites, one link per line
        onNodeWithText("Help").performClick()
        onNodeWithText("Further reading…").performClick()
        onNodeWithText("OEIS A276110", substring = true).assertIsDisplayed()
        onNodeWithText("rotsys-sat examples on GitHub", substring = true).assertIsDisplayed()
        onNodeWithText("OK").performClick()
        // the flip definition behind the i of the Flips widget
        onNodeWithText("A flip (a, b, c)", substring = true).assertDoesNotExist()
        onNodeWithTag("info-flips").performClick()
        onNodeWithText(FLIP_INFO).assertIsDisplayed()
    }

    @Test
    fun aboutLayoutAsInAllApps() = runComposeUiTest {
        setContent { App(state(), initialDialog = DialogKind.ABOUT) }
        // top to bottom: description, open source line, related links, literature, buttons, feedback box last
        val texts = listOf(
            "RotSysView is a Kotlin viewer", "The code is open source (MIT): ", "Related links", "Literature",
            "Version information", "License texts", "Interesting rotation systems",
        )
        fun top(text: String) = onNodeWithText(text, substring = true).getUnclippedBoundsInRoot().top
        onNodeWithText("open source (MIT): github.com/manfredscheucher/RotSysView", substring = true).assertIsDisplayed()
        for (i in 0 until texts.size - 1) {
            onNodeWithText(texts[i + 1], substring = true).performScrollTo()
            assertTrue(top(texts[i]) < top(texts[i + 1]), "${texts[i]} above ${texts[i + 1]}")
        }
    }

    @Test
    fun aboutVersionInformationCollapses() = runComposeUiTest {
        setContent { App(state(), initialDialog = DialogKind.ABOUT) }
        onNodeWithText("Built: ", substring = true).assertDoesNotExist()
        onNodeWithText("Version information").performScrollTo().performClick()
        onNodeWithText("Built: ", substring = true).performScrollTo().assertIsDisplayed()
        onNodeWithText("Hide version information").performScrollTo().performClick()
        onNodeWithText("Built: ", substring = true).assertDoesNotExist()
    }

    @Test
    fun examplesByPropertyAndFilter() = runComposeUiTest {
        val s = state()
        setContent { App(s, initialDialog = DialogKind.NONE) }
        onNodeWithText("Rotation system").performClick()
        onNodeWithText("Examples…").performClick()
        // the families first, then the groups by property, the feedback box last; no source groups
        fun top(text: String) = onNodeWithText(text, substring = true).getUnclippedBoundsInRoot().top
        // exactly: the status line names the start example "All drawings of small Kn · set 1/102"
        val allTop = onNodeWithText("All drawings of small Kn").getUnclippedBoundsInRoot().top
        assertTrue(top("Families") < allTop)
        assertTrue(allTop < top("Obstructions to convexity"))
        assertTrue(top("Obstructions to convexity") < top("Obstructions to h-convexity"))
        assertTrue(top("Plane Hamiltonian cycles") < top("Know a rotation system"))
        onNodeWithText("SAT framework examples").assertDoesNotExist()
        onNodeWithText("Database").assertDoesNotExist()
        // the property behind the i of a group header
        onNodeWithTag("info-group-hconvex-obstruction").performClick()
        onNodeWithText("Pi6oh", substring = true).assertIsDisplayed()
        onNodeWithTag("info-group-hconvex-obstruction").performClick()
        // an entry is its label only, the paper's name where there is one (no property tags, spec 2026-12-16)
        onNodeWithText("Families").performClick()
        assertTrue(top("Perfect convex Cn") < top("Perfect twisted Tn"))
        onNodeWithText("Obstructions to h-convexity").performClick()
        onNodeWithText("Pi6oh").assertIsDisplayed()
        onNodeWithText("convex · h-convex", substring = true).assertDoesNotExist()
        // the filter h-convex: T_n, the obstructions and the not h-convex groups go, the lists stay
        onNodeWithText("Perfect twisted Tn").performClick()
        onNodeWithTag("filter-H_CONVEX").performClick()
        assertNull(s.examples.family)
        onNodeWithText("Perfect twisted Tn").assertDoesNotExist()
        onNodeWithText("Obstructions to convexity").assertDoesNotExist()
        onNodeWithText("Obstructions to h-convexity").assertDoesNotExist()
        onNodeWithText("Plane Hamiltonian cycles").assertDoesNotExist()
        onNodeWithText("h-convex, every edge crossed").assertExists()
        // a list under the filter: Load keeps the h-convex members
        onNodeWithText("All drawings of small Kn").performClick()
        onNodeWithText("n = 6, the matching ones").performScrollTo().performClick()
        onNodeWithText("Load keeps the h-convex ones.").assertExists()
        onNodeWithText("Load").performClick()
        // the start is n6-all too: wait for the filtered load (in the background)
        waitUntil(timeoutMillis = 10_000) { s.name == "n6-all (h-convex)" && s.currentDrawing != null }
        val n6 = Examples.byName("n6-all")!!
        assertEquals(n6.membersWith(setOf(ExampleProperty.H_CONVEX)).size, s.rsSet.size)
        assertTrue(s.rsSet.size in 2 until 102)
        assertEquals("n6-all (h-convex)", s.name)
        assertTrue(s.rs.isHConvex)
    }

    @Test
    fun checkNeededMarksTheOpenItems() = runComposeUiTest {
        val s = state()
        setContent { App(s, initialDialog = DialogKind.NONE) }
        onNodeWithText("Rotation system").performClick()
        onNodeWithText("Examples…").performClick()
        // the Symmetries row of Properties (behind the dialog), the reworded heading, the row of the
        // unreviewed example (also unselected) and, when selected, its details
        onAllNodesWithTag("check-needed").assertCountEquals(2)
        onNodeWithText("Avoiding Ck and Tk").performScrollTo().performClick()
        onAllNodesWithTag("check-needed").assertCountEquals(3)
        // selecting it adds nothing (the tag is on its row only, as in ArrView)
        onNodeWithText("n = 20, no C6").performScrollTo().performClick()
        onAllNodesWithTag("check-needed").assertCountEquals(3)
        onNodeWithText("n = 21, no C6").performScrollTo().performClick()
        onAllNodesWithTag("check-needed").assertCountEquals(3)
        // a click says why
        onAllNodesWithTag("check-needed")[2].performClick()
        onNodeWithText("check needed: Not yet reviewed by the author").assertExists()
    }

    /** Choosing a family or a set and changing its n computes nothing; Load generates or decodes member 1. */
    @Test
    fun choosingInTheExamplesComputesNothing() = runComposeUiTest {
        val s = state()
        setContent { App(s, initialDialog = DialogKind.NONE) }
        waitUntil(timeoutMillis = 10_000) { s.currentDrawing != null }
        val rs = s.rs
        val generations = ExampleFamily.generations
        val n7 = Examples.byName("n7-all")!!
        val decoded = n7.decodedCount
        onNodeWithText("Rotation system").performClick()
        onNodeWithText("Examples…").performClick()
        onNodeWithText("Families").performClick()
        onNodeWithText("Perfect convex Cn").performClick()
        onNodeWithTag("family-n-plus").performClick()
        onNodeWithTag("family-n").performTextReplacement("12")
        onNodeWithText("Perfect twisted Tn").performClick()
        onNodeWithTag("family-n-minus").performClick()
        onNodeWithText("All drawings of small Kn").performScrollTo().performClick()
        onNodeWithText("n = 7 (11556)").performScrollTo().performClick()
        // no member chooser (spec 2026-12-16): the toolbar's < > step through the list
        onNodeWithTag("example-index").assertDoesNotExist()
        waitForIdle()
        assertEquals(generations, ExampleFamily.generations)
        assertEquals(decoded, n7.decodedCount)
        assertEquals(rs, s.rs)
        assertTrue(!s.computing)
        // Load decodes just the first member
        onNodeWithText("Load").performClick()
        waitUntil(timeoutMillis = 10_000) { s.rs.n == 7 && s.currentDrawing != null }
        assertEquals(n7.rotationSystem(0), s.rs)
        assertEquals(0, s.setIndex)
        // a family: generated once, on Load
        onNodeWithText("Rotation system").performClick()
        onNodeWithText("Examples…").performClick()
        onNodeWithText("Perfect twisted Tn").performScrollTo().performClick()
        onNodeWithText("Load").performClick()
        waitUntil(timeoutMillis = 10_000) { s.rs.n == 5 && s.currentDrawing != null }
        assertEquals(generations + 1, ExampleFamily.generations)
    }

    @Test
    fun examplesSelectLoadAndSources() = runComposeUiTest {
        val s = state()
        setContent { App(s, initialDialog = DialogKind.NONE) }
        onNodeWithText("Rotation system").performClick()
        onNodeWithText("Examples…").performClick()
        // All drawings of small K_n > n = 5: the whole set of 5
        onNodeWithText("All drawings of small Kn").performClick()
        onNodeWithText("n = 5 (5)").performClick()
        // the description and the literature behind the i, nothing in front
        onNodeWithText("Up to relabeling and mirroring.").assertDoesNotExist()
        onNodeWithText("Aichholzer et al. 2015", substring = true).assertDoesNotExist()
        onNodeWithTag("info-example").performClick()
        onNodeWithText("Up to relabeling and mirroring.").assertIsDisplayed()
        onNodeWithText("Literature:").assertIsDisplayed()
        onNodeWithText("Bergold, Scheucher 2025, Investigating simple drawings of Kn using SAT").assertIsDisplayed()
        onNodeWithText("Aichholzer et al. 2015, Empty triangles in good drawings of the complete graph").assertIsDisplayed()
        // no "Found in:", no data source, no OEIS (spec 2026-12-16)
        for (t in listOf("Found in:", "Data:", "OEIS")) onNodeWithText(t, substring = true).assertDoesNotExist()
        onNodeWithTag("info-example").performClick()
        waitForIdle()
        // collapsing the group clears the selection, Load is disabled again
        onNodeWithText("All drawings of small Kn").performClick()
        assertNull(s.examples.selected)
        onNodeWithText("Load").assertIsNotEnabled()
        onNodeWithText("All drawings of small Kn").performClick()
        onNodeWithText("n = 5 (5)").performClick()
        onNodeWithText("Load").performClick()
        waitUntil(timeoutMillis = 10_000) { s.rs.n == 5 && s.currentDrawing != null }
        assertEquals(5, s.rsSet.size)
        onNodeWithTag("notice-text").assertTextEquals(setsNotice(5))
        // undo of the set load: the notice goes
        s.undo()
        waitForIdle()
        assertNull(s.notice)
        // Empty triangles > n = 8, unlucky, with its own papers
        onNodeWithText("Rotation system").performClick()
        onNodeWithText("Examples…").performClick()
        onNodeWithText("Empty triangles").performScrollTo().performClick()
        onNodeWithText("n = 8, unlucky").performScrollTo().performClick()
        onNodeWithTag("info-example").performClick()
        onNodeWithText("Bergold et al. 2023, Using SAT to study plane Hamiltonian substructures in simple drawings").assertExists()
        onNodeWithTag("info-example").performClick()
        waitForIdle()
        onNodeWithText("Load").performClick()
        waitUntil(timeoutMillis = 10_000) { s.rs.n == 8 && s.currentDrawing != null }
        assertEquals(Examples.byName("n8-unlucky")!!.rotationSystem(0), s.rs)
        // the tree is as it was left (both groups open, n = 8 selected)
        onNodeWithText("Rotation system").performClick()
        onNodeWithText("Examples…").performClick()
        onNodeWithText("n = 5 (5)").assertExists()
        onNodeWithText("n = 8, unlucky").assertIsDisplayed()
        assertEquals(Examples.byName("n8-unlucky"), s.examples.selected)
        onNodeWithTag("info-example").assertIsDisplayed()
        onNodeWithText("Cancel").performClick()
    }

    /** A loaded family has its n in the toolbar: a new value loads after 400 ms, undo goes back (spec 2026-12-16, as ArrView). */
    @Test
    fun theToolbarStepsALoadedFamily() = runComposeUiTest {
        val s = state()
        setContent { App(s, initialDialog = DialogKind.NONE) }
        onNodeWithTag("toolbar-family-n").assertDoesNotExist()
        s.loadFamily(ExampleFamily.PERFECT_CONVEX, 6)
        waitForIdle()
        assertEquals(ExampleFamily.PERFECT_CONVEX to 6, s.loadedFamily)
        onNodeWithTag("toolbar-status").assertTextContains("Perfect convex Cn  ·  n = 6", substring = true)
        onNodeWithTag("toolbar-family-n-plus").performClick()
        waitUntil(timeoutMillis = 3_000) { s.rs.n == 7 }
        assertEquals(ExampleFamily.PERFECT_CONVEX.generate(7), s.rs)
        assertEquals(ExampleUrl("perfect-convex", mapOf(FAMILY_N_PARAM to "7")), s.exampleUrl)
        s.undo()
        waitForIdle()
        assertEquals(6, s.rs.n)
        assertEquals(ExampleFamily.PERFECT_CONVEX to 6, s.loadedFamily)
        onNodeWithTag("toolbar-family-n").assertTextEquals("6")
        // a typed n out of range loads nothing; the minimum disables −
        onNodeWithTag("toolbar-family-n").performTextReplacement("99")
        mainClock.advanceTimeBy(1_000)
        waitForIdle()
        assertEquals(6, s.rs.n)
        s.loadFamily(ExampleFamily.PERFECT_CONVEX, 4)
        waitForIdle()
        onNodeWithTag("toolbar-family-n-minus").assertIsNotEnabled()
    }
}
