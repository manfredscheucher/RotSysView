package org.bytefred.rotsysview.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import org.bytefred.rotsysview.core.Point
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The view fits the drawing again when the canvas grows (phone: the notice closed), until the user zooms or pans. */
class ViewTransformTest {
    private val bounds = doubleArrayOf(-1.0, -1.0, 1.0, 1.0)

    @Test
    fun aGrowingCanvasRefitsTheDrawing() {
        val v = ViewTransform()
        // first layout: a small canvas (e.g. squeezed under a notice), fitted there
        v.resize(IntSize(400, 120), bounds)
        v.fit(bounds)
        val small = v.scale
        // the canvas grows: fitted again, centered
        v.resize(IntSize(400, 600), bounds)
        assertTrue(v.scale > 2 * small, "scale ${v.scale} after growing, $small before")
        assertEquals(Offset(200f, 300f), v.toScreen(Point(0.0, 0.0)))
    }

    @Test
    fun afterZoomOrPanTheViewIsKept() {
        val v = ViewTransform()
        v.resize(IntSize(400, 120), bounds)
        v.fit(bounds)
        v.zoomCenter(1.5)
        val zoomed = v.scale
        v.resize(IntSize(400, 600), bounds)
        assertEquals(zoomed, v.scale)
        // a fit (Load, View > Fit) refits on resize again; a pan stops that
        v.fit(bounds)
        v.pan(10.0, 0.0)
        val panned = v.scale
        v.resize(IntSize(800, 600), bounds)
        assertEquals(panned, v.scale)
    }

    @Test
    fun withoutADrawingTheViewKeepsItsCenter() {
        val v = ViewTransform()
        v.resize(IntSize(400, 300), null)
        val center = v.toScreen(Point(0.0, 0.0))
        v.resize(IntSize(600, 500), null)
        assertEquals(center + Offset(100f, 100f), v.toScreen(Point(0.0, 0.0)))
    }
}
