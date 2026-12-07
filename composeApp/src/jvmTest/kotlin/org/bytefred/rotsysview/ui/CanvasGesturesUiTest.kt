package org.bytefred.rotsysview.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Long press (touch only) and the fit of the drawing to the canvas. */
@OptIn(ExperimentalTestApi::class)
class CanvasGesturesUiTest {
    private val web = MenuGestures(rightClick = true, longPress = true)

    private fun state() = AppState(CoroutineScope(SupervisorJob() + Dispatchers.Default))

    @BeforeTest
    fun clearPrefs() = clearInMemoryPrefs()

    private fun ComposeUiTest.showCanvas(s: AppState, view: ViewTransform) {
        setContent {
            CompositionLocalProvider(LocalMenuGestures provides web) { RotSysCanvas(s, view, Modifier.size(400.dp)) }
        }
        waitUntil(timeoutMillis = 10_000) { s.currentDrawing != null }
        waitForIdle()
    }

    /** A point inside an inner face (not the outer one: its menu always has "Make outer face"). */
    private fun innerFacePoint(s: AppState, view: ViewTransform): Offset {
        val d = assertNotNull(s.currentDrawing)
        for (y in 20 until 380 step 4) for (x in 20 until 380 step 4) {
            val p = Offset(x.toFloat(), y.toFloat())
            val f = d.faceAt(view.toWorld(p))
            if (f >= 0 && f != d.outerFace) return p
        }
        error("no inner face found")
    }

    @Test
    fun aTouchLongPressOpensTheFaceMenu() = runComposeUiTest {
        val s = state()
        val view = ViewTransform()
        showCanvas(s, view)
        val rs = s.rs
        onNodeWithTag("canvas").performTouchInput { longClick(innerFacePoint(s, view)) }
        waitForIdle()
        onNodeWithText("Make outer face").assertExists()
        // the release flipped nothing
        assertTrue(rs == s.rs)
    }

    @Test
    fun aMouseHeldStillOpensNoMenu() = runComposeUiTest {
        val s = state()
        val view = ViewTransform()
        showCanvas(s, view)
        val at = innerFacePoint(s, view)
        onNodeWithTag("canvas").performMouseInput {
            moveTo(at); press(); advanceEventTime(2 * viewConfiguration.longPressTimeoutMillis); release()
        }
        waitForIdle()
        onNodeWithText("Make outer face").assertDoesNotExist()
    }

    /** Phone: the drawing is fitted on the first layout and again when the canvas grows (the notice closed). */
    @Test
    fun theDrawingFillsTheCanvasAfterTheNoticeCloses() = runComposeUiTest {
        val s = state()
        val view = ViewTransform()
        setContent { Box(Modifier.requiredSize(400.dp, 850.dp)) { App(s, view) } }
        waitUntil(timeoutMillis = 10_000) { s.currentDrawing != null && view.fittedRequest == s.fitRequest }
        waitForIdle()
        onNodeWithTag("welcome-bar").assertExists()
        val d = assertNotNull(s.currentDrawing)
        fun filled(): Double {
            val w = (d.bounds[2] - d.bounds[0]) * view.scale
            val h = (d.bounds[3] - d.bounds[1]) * view.scale
            return maxOf(w / view.size.width, h / view.size.height)
        }
        assertTrue(filled() > 0.6, "fills ${filled()} of the canvas at the start")
        val before = view.scale
        onNodeWithTag("welcome-close").performClick()
        waitForIdle()
        assertTrue(view.scale > before, "scale ${view.scale}, before $before")
        assertTrue(filled() > 0.6, "fills ${filled()} of the canvas after the notice closed")
    }
}
