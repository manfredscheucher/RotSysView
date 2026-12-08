package org.bytefred.rotsysview.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runComposeUiTest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.bytefred.rotsysview.core.ExampleFamily
import org.bytefred.rotsysview.core.ExampleProperty
import org.bytefred.rotsysview.core.Examples
import org.bytefred.rotsysview.core.RotationSystem
import org.bytefred.rotsysview.core.readRotationSystems
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The example links `?example=<name>&number=<k>`, `?example=<family id>&n=<n>` (doc/SPEC.md, 2026-12-08), with a fake address bar. */
@OptIn(ExperimentalTestApi::class)
class ExampleLinksUiTest {
    private class FakeAddressBar(override var search: String) : AddressBar

    private fun state() = AppState(CoroutineScope(SupervisorJob() + Dispatchers.Default))

    @BeforeTest
    fun clearPrefs() = clearInMemoryPrefs()

    @Test
    fun theAddressFollowsTheExampleShown() = runComposeUiTest {
        val s = state()
        val bar = FakeAddressBar("?lang=de")
        setContent { App(s, initialDialog = DialogKind.NONE, addressBar = bar) }
        waitForIdle()
        // the start example leaves the address clean
        assertEquals("?lang=de", bar.search)
        // a set from the Examples dialog: its name and member
        onNodeWithText("Rotation system").performClick()
        onNodeWithText("Examples…").performClick()
        onNodeWithText("All drawings of small K_n").performClick()
        onNodeWithText("n = 5, 5 rotation systems").performClick()
        onNodeWithText("Load").performClick()
        waitForIdle()
        assertEquals("?lang=de&example=n5-all&number=1", bar.search)
        // < > step: the member follows
        onNodeWithTag("set-next").performClick()
        waitForIdle()
        assertEquals("?lang=de&example=n5-all&number=2", bar.search)
        // a flip changes the rotation system: no example any more; undo brings it back
        waitUntil(timeoutMillis = 10_000) { s.currentDrawing != null }
        s.flip(s.flips.first())
        waitForIdle()
        assertEquals("?lang=de", bar.search)
        s.undo()
        waitForIdle()
        assertEquals("?lang=de&example=n5-all&number=2", bar.search)
        // a single example: no i
        onNodeWithText("Rotation system").performClick()
        onNodeWithText("Examples…").performClick()
        onNodeWithText("Empty triangles").performScrollTo().performClick()
        onNodeWithText("n = 8, unlucky").performScrollTo().performClick()
        onNodeWithText("Load").performClick()
        waitForIdle()
        assertEquals("?lang=de&example=n8-unlucky", bar.search)
        // a family member
        onNodeWithText("Rotation system").performClick()
        onNodeWithText("Examples…").performClick()
        onNodeWithText("Families").performScrollTo().performClick()
        onNodeWithText("Perfect convex C_n").performClick()
        onNodeWithText("Load").performClick()
        waitForIdle()
        assertEquals("?lang=de&example=perfect-convex&n=6", bar.search)
        // an import is no example
        s.loadImport(readRotationSystems(RotationSystem.perfectTwisted(5).toJson()))
        waitForIdle()
        assertEquals("?lang=de", bar.search)
    }

    @Test
    fun aFilteredListIsNoExample() = runComposeUiTest {
        val s = state()
        val bar = FakeAddressBar("")
        setContent { App(s, initialDialog = DialogKind.NONE, addressBar = bar) }
        s.loadSet("n5-all", Examples.byName("n5-all")!!.let { RsSet(it.size, it::rotationSystem) }, example = ExampleUrl("n5-all"))
        waitForIdle()
        assertEquals("?example=n5-all&number=1", bar.search)
        s.loadMatching(Examples.byName("n6-all")!!, setOf(ExampleProperty.H_CONVEX), "h-convex")
        waitUntil(timeoutMillis = 10_000) { s.name == "n6-all (h-convex)" }
        waitForIdle()
        assertEquals("", bar.search)
    }

    @Test
    fun aLinkOpensItsExampleAndMember() = runComposeUiTest {
        val s = state()
        val bar = FakeAddressBar("?example=n6-all&number=12")
        setContent { App(s, addressBar = bar) }
        waitForIdle()
        assertEquals("n6-all", s.name)
        assertEquals(11, s.setIndex)
        assertEquals(Examples.byName("n6-all")!!.rotationSystem(11), s.rs)
        // as the start: nothing to undo
        assertFalse(s.canUndo)
        assertEquals("?example=n6-all&number=12", bar.search)
        onNodeWithTag("set-position").assertIsDisplayed()
    }

    @Test
    fun aLinkToAFamilyMember() = runComposeUiTest {
        val s = state()
        val bar = FakeAddressBar("?example=perfect-twisted&n=9")
        setContent { App(s, addressBar = bar) }
        waitForIdle()
        assertEquals(ExampleFamily.PERFECT_TWISTED.generate(9), s.rs)
        assertEquals("perfect-twisted-n9", s.name)
        assertEquals("?example=perfect-twisted&n=9", bar.search)
        assertFalse(s.canUndo)
        // no n: the default; an invalid n: the default with a note
        val t = state()
        assertTrue(t.openExampleUrl("?example=perfect-convex"))
        assertEquals(ExampleFamily.PERFECT_CONVEX.generate(DEFAULT_FAMILY_N), t.rs)
        assertNull(t.status)
        for (n in listOf("99", "3", "x")) {
            val u = state()
            assertTrue(u.openExampleUrl("?example=perfect-convex&n=$n"))
            assertEquals(ExampleFamily.PERFECT_CONVEX.generate(DEFAULT_FAMILY_N), u.rs)
            assertEquals("perfect-convex: no n = $n, showing n = $DEFAULT_FAMILY_N", u.status?.text)
            assertEquals(ExampleUrl("perfect-convex", mapOf("n" to "$DEFAULT_FAMILY_N")), u.exampleUrl)
        }
        // the loaded name is no link
        assertFalse(state().openExampleUrl("?example=perfect-twisted-n9"))
    }

    @Test
    fun aBadMemberShowsMemberOneWithANote() = runComposeUiTest {
        val s = state()
        val bar = FakeAddressBar("?example=n6-all&number=999")
        setContent { App(s, addressBar = bar) }
        waitForIdle()
        assertEquals(0, s.setIndex)
        assertEquals("n6-all has no number 999, showing number 1", s.status?.text)
        // the address names what is shown
        assertEquals("?example=n6-all&number=1", bar.search)
        for (i in listOf("0", "x", "")) {
            val t = state()
            assertTrue(t.openExampleUrl("?example=n5-all&number=$i"))
            assertEquals(0, t.setIndex)
            assertEquals("n5-all has no number $i, showing number 1", t.status?.text)
        }
        // a single example has member 1 only
        val u = state()
        u.openExampleUrl("?example=n8-unlucky&number=2")
        assertEquals("n8-unlucky has no number 2, showing number 1", u.status?.text)
        assertEquals(ExampleUrl("n8-unlucky"), u.exampleUrl)
    }

    @Test
    fun anUnknownNameOpensTheExamplesWithANote() = runComposeUiTest {
        val s = state()
        val bar = FakeAddressBar("?example=no-such-example&number=2")
        setContent { App(s, addressBar = bar) }
        waitForIdle()
        onNodeWithText("Load").assertIsDisplayed()
        // the notice is in the dialog (the status line is behind it) and goes with it
        onNodeWithTag("examples-notice").assertTextEquals("Example not found: no-such-example")
        // the start example is shown, so the address names none
        assertEquals("", bar.search)
        assertEquals(Examples.start.rotationSystem(), s.rs)
        onNodeWithText("Cancel").performClick()
        waitForIdle()
        assertNull(s.examplesNotice)
    }

    @Test
    fun withoutAnAddressBarNothingChanges() {
        val s = state()
        assertTrue(s.openExampleUrl(""))
        assertNull(s.exampleUrl)
        assertEquals(Examples.start.rotationSystem(), s.rs)
    }
}
