package org.bytefred.rotsysview.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.withKeyDown
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import org.bytefred.rotsysview.core.Examples
import org.bytefred.rotsysview.core.Pattern
import org.bytefred.rotsysview.core.RotationSystem
import org.bytefred.rotsysview.core.Vec3
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The sphere view (spec 2026-12-16): View menu, drag to rotate (mouse and touch), wheel, keys, set steps, back to the plane. */
@OptIn(ExperimentalTestApi::class)
class SphereUiTest {
    private fun state() = AppState(CoroutineScope(SupervisorJob() + Dispatchers.Default))

    @BeforeTest
    fun clearPrefs() = clearInMemoryPrefs()

    private fun ComposeUiTest.awaitSphere(s: AppState) {
        waitForIdle()
        runBlocking { s.awaitLayout(); s.awaitSphere() }
        waitForIdle()
    }

    private fun ComposeUiTest.openFromViewMenu(s: AppState) {
        setContent { App(s, initialDialog = DialogKind.NONE) }
        waitUntil(timeoutMillis = 10_000) { s.currentDrawing != null }
        onNodeWithTag("menu-View").performClick()
        onNodeWithText("Sphere (3D)").performClick()
        // a check item keeps the menu open: Esc closes it
        onNodeWithTag("menu-bar").performKeyInput { pressKey(Key.Escape) }
        awaitSphere(s)
        assertEquals(null, s.openMenu)
    }

    @Test
    fun enterRotateZoomAndLeave() = runComposeUiTest {
        val s = state()
        openFromViewMenu(s)
        assertTrue(s.sphereView)
        assertEquals(s.rs, s.sphere?.rs)
        assertTrue(s.sphere!!.valid)
        onNodeWithTag("sphere-canvas").assertExists()
        onNodeWithTag("canvas").assertDoesNotExist()
        // a mouse drag turns the sphere
        val start = s.sphereTransform.rotation.toList()
        onNodeWithTag("sphere-canvas").performMouseInput {
            moveTo(center)
            press()
            moveBy(Offset(40f, 0f))
            moveBy(Offset(40f, 25f))
            release()
            // the cursor leaves, so the next gesture can be a finger
            exit()
        }
        waitForIdle()
        val dragged = s.sphereTransform.rotation.toList()
        assertNotEquals(start, dragged)
        // a finger too
        onNodeWithTag("sphere-canvas").performTouchInput { swipe(center, center + Offset(-60f, 80f), 300) }
        waitForIdle()
        assertNotEquals(dragged, s.sphereTransform.rotation.toList())
        // the wheel zooms, the arrows turn, + zooms, 0 resets
        onNodeWithTag("sphere-canvas").performMouseInput { scroll(-2f) }
        waitForIdle()
        assertTrue(s.sphereTransform.zoom > 1.0)
        val beforeArrow = s.sphereTransform.rotation.toList()
        val zoomBefore = s.sphereTransform.zoom
        onNodeWithTag("sphere-canvas").performKeyInput { pressKey(Key.DirectionLeft); pressKey(Key.DirectionUp); pressKey(Key.Plus) }
        waitForIdle()
        assertNotEquals(beforeArrow, s.sphereTransform.rotation.toList())
        assertTrue(s.sphereTransform.zoom > zoomBefore)
        onNodeWithTag("sphere-canvas").performKeyInput { pressKey(Key.Zero) }
        waitForIdle()
        assertEquals(SphereTransform.START.toList(), s.sphereTransform.rotation.toList())
        assertEquals(1.0, s.sphereTransform.zoom)
        // Reset view after another drag
        onNodeWithTag("sphere-canvas").performMouseInput { moveTo(center); press(); moveBy(Offset(0f, 60f)); release() }
        waitForIdle()
        assertNotEquals(SphereTransform.START.toList(), s.sphereTransform.rotation.toList())
        onNodeWithTag("sphere-reset").performClick()
        waitForIdle()
        assertEquals(SphereTransform.START.toList(), s.sphereTransform.rotation.toList())
        // View > Zoom in acts on the sphere, Fit reads Reset view
        onNodeWithTag("menu-View").performClick()
        onNodeWithText("Zoom in").performClick()
        waitForIdle()
        assertTrue(s.sphereTransform.zoom > 1.0)
        onNodeWithTag("menu-View").performClick()
        onNodeWithText("Fit").assertDoesNotExist()
        onNodeWithTag("menu-bar").performKeyInput { pressKey(Key.Escape) }
        waitForIdle()
        assertEquals(null, s.openMenu)
        // the (i) opens inline
        onNodeWithTag("info-sphere").performClick()
        onNodeWithTag("info-sphere-text").assertExists()
        onNodeWithTag("sphere-close").performClick()
        waitForIdle()
        assertFalse(s.sphereView)
        onNodeWithTag("canvas").assertExists()
    }

    @Test
    fun staysOnThroughSetStepsFlipsAndUndoEscLeaves() = runComposeUiTest {
        val s = state()
        openFromViewMenu(s)
        // the start example is n6-all: < > step through it
        val set = Examples.byName("n6-all")!!
        onNodeWithTag("set-next").performClick()
        awaitSphere(s)
        assertTrue(s.sphereView)
        assertEquals(set.rotationSystem(1), s.sphere?.rs)
        // a flip in the Flips widget
        val before = s.rs
        val f = s.flips.first()
        onNodeWithTag("flip-${f.a}-${f.b}-${f.c}").performClick()
        awaitSphere(s)
        assertNotEquals(before, s.rs)
        assertEquals(s.rs, s.sphere?.rs)
        // Ctrl+Z undoes it
        onNodeWithTag("sphere-canvas").performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.Z) } }
        awaitSphere(s)
        assertEquals(before, s.sphere?.rs)
        // not drawable: no sphere, the reason instead
        runOnIdle { s.load("pi4", RotationSystem(Pattern.PI4.rows)) }
        awaitSphere(s)
        assertNull(s.sphere)
        onNodeWithTag("sphere-message").assertTextContains("Cannot draw: not drawable", substring = true)
        onNodeWithTag("sphere-canvas").performKeyInput { pressKey(Key.Escape) }
        waitForIdle()
        assertFalse(s.sphereView)
        onNodeWithTag("canvas").assertExists()
    }

    @Test
    fun theTransformIgnoresDegenerateInputAndStaysARotation() {
        val t = SphereTransform()
        val start = t.rotation.toList()
        t.arcball(Double.NaN, 1.0, 5.0, 5.0, 100.0)
        t.arcball(1.0, 1.0, 8.0, 3.0, 0.0)
        t.arcball(7.0, 7.0, 7.0, 7.0, 100.0)
        t.zoomBy(Double.POSITIVE_INFINITY)
        t.zoomBy(-1.0)
        assertEquals(start, t.rotation.toList())
        assertEquals(1.0, t.zoom)
        repeat(5000) { t.arcball(0.0, 0.0, 13.0 * (it % 7), -5.0 * (it % 3), 200.0) }
        val m = t.rotation
        for (i in 0..2) for (j in 0..2) {
            val dot = (0..2).sumOf { m[3 * i + it] * m[3 * j + it] }
            assertEquals(if (i == j) 1.0 else 0.0, dot, 1e-9)
        }
        t.zoomBy(1e9)
        assertEquals(SphereTransform.MAX_ZOOM, t.zoom)
    }

    @Test
    fun arcballKeepsThePointUnderThePointer() {
        val t = SphereTransform()
        val r = 200.0
        val seen = lift(-50.0, 30.0, r)!!
        // lifting inverts the drawing's perspective projection
        val shown = SphereProjection(t, Offset.Zero, r.toFloat()).screen(seen)
        assertEquals(-50f, shown.x, 1e-3f)
        assertEquals(30f, shown.y, 1e-3f)
        // the world point under the pointer (transposed rotation) is under it after the drag
        val m = t.rotation
        val world = Vec3(m[0] * seen.x + m[3] * seen.y + m[6] * seen.z, m[1] * seen.x + m[4] * seen.y + m[7] * seen.z, m[2] * seen.x + m[5] * seen.y + m[8] * seen.z)
        t.arcball(-50.0, 30.0, 40.0, -20.0, r)
        val now = SphereProjection(t, Offset.Zero, r.toFloat()).screen(t.apply(world))
        assertEquals(40f, now.x, 1e-3f)
        assertEquals(-20f, now.y, 1e-3f)
        // outside the outline: a point of the horizon
        assertEquals(HORIZON, lift(500.0, 0.0, r)!!.z, 1e-12)
    }
}
