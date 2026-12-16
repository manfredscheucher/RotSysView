package org.bytefred.rotsysview.ui

import androidx.compose.ui.graphics.Color
import org.bytefred.rotsysview.core.Cubic
import org.bytefred.rotsysview.core.DrawStyle
import org.bytefred.rotsysview.core.Edge
import org.bytefred.rotsysview.core.Point
import org.bytefred.rotsysview.core.RotDrawing

/** One curve to draw: an edge of K_n in a color, maybe dashed (canvas and SVG draw the same list). */
class CurveStroke(val edge: Edge, val pieces: List<Cubic>, val color: Color, val dashed: Boolean)

/** A vertex mark: position, fill and label (as `graph_2_ipe` writes them). */
class VertexMark(val vertex: Int, val at: Point, val fill: Color, val labelColor: Color)

/**
 * The colors of the [edges] (sorted) of K_n in [scheme]: draw2, each edge in its own color (edges in
 * `combinations` order); rotsys_draw, edge ab in the color of a with [EdgeColors.dashed] in the color of b
 * on top (the canvas, the SVG and the sphere view color the same way).
 */
fun edgeColors(edges: List<Edge>, n: Int, style: DrawStyle, scheme: ColorScheme): Map<Edge, EdgeColors> = when (style) {
    DrawStyle.DRAW2 -> edges.withIndex().associate { (i, e) -> e to EdgeColors(scheme.color(i, edges.size, style), null) }
    DrawStyle.ROTSYS -> edges.associateWith { e -> EdgeColors(scheme.color(e.a, n, style), scheme.color(e.b, n, style)) }
}

/** The color of an edge, and the color dashed on top of it (rotsys_draw) or null. */
class EdgeColors(val color: Color, val dashed: Color?)

/** The curves of [d] in [scheme] ([edgeColors]): a solid one per edge, for rotsys_draw a dashed one on top. */
fun curveStrokes(d: RotDrawing, scheme: ColorScheme): List<CurveStroke> {
    val edges = d.curves.keys.sorted()
    val colors = edgeColors(edges, d.rs.n, d.style, scheme)
    return edges.flatMap { e ->
        val c = d.curves.getValue(e)
        val ec = colors.getValue(e)
        listOfNotNull(CurveStroke(e, c, ec.color, false), ec.dashed?.let { CurveStroke(e, c, it, true) })
    }
}

/** The vertices: black disks (draw2) or disks in the vertex colors (rotsys_draw), labeled with their number. */
fun vertexMarks(d: RotDrawing, scheme: ColorScheme): List<VertexMark> =
    d.vertices.mapIndexed { v, at -> VertexMark(v, at, vertexFill(v, d.rs.n, d.style, scheme), Color.Black) }

/** The fill of vertex [v] of K_n: black (draw2) or its color (rotsys_draw). */
fun vertexFill(v: Int, n: Int, style: DrawStyle, scheme: ColorScheme): Color = when (style) {
    DrawStyle.DRAW2 -> Color.Black
    DrawStyle.ROTSYS -> scheme.color(v, n, style)
}
