package org.bytefred.rotsysview.core

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2

/** Independent checks of a [SphereDrawing]: crossing pieces and the order of the edges at every vertex. */
object SphereCheck {
    /** Points that are not on the unit sphere (up to [tolerance]). */
    fun offSphere(d: SphereDrawing, tolerance: Double = 1e-9): Int =
        d.segments.sumOf { s -> s.count { abs(it.length - 1) > tolerance } } + d.faceCenters.count { abs(it.length - 1) > tolerance }

    /**
     * Pairs of pieces (great-circle segments of the curves) that meet anywhere but at a common end
     * (brute force over all pairs with overlapping caps): 0 for an embedding.
     */
    fun crossingPieces(d: SphereDrawing): Int {
        class Piece(val a: Vec3, val b: Vec3) {
            val center = (a + b).normalizedOrNull() ?: a
            val radius = angleBetween(a, b) / 2 + 1e-9
            val normal = a.cross(b)
        }
        val pieces = d.segments.flatMap { s -> s.zipWithNext().map { (a, b) -> Piece(a, b) } }
        fun same(p: Vec3, q: Vec3) = (p - q).length < 1e-12
        fun within(x: Vec3, s: Piece) = s.a.cross(x).dot(s.normal) >= 0 && x.cross(s.b).dot(s.normal) >= 0
        var count = 0
        for (i in pieces.indices) for (j in i + 1 until pieces.size) {
            val s = pieces[i]
            val t = pieces[j]
            if (angleBetween(s.center, t.center) > s.radius + t.radius) continue
            if (same(s.a, t.a) || same(s.a, t.b) || same(s.b, t.a) || same(s.b, t.b)) continue
            val line = s.normal.cross(t.normal).normalizedOrNull()
            if (line == null) {
                // on the same great circle: they overlap if an end of one lies inside the other
                if (listOf(t.a, t.b).any { within(it, s) } || listOf(s.a, s.b).any { within(it, t) }) count++
            } else if (listOf(line, line * -1.0).any { within(it, s) && within(it, t) }) count++
        }
        return count
    }

    /** The neighbors of planarization vertex [v] in the counterclockwise order (seen from outside) in which its curves leave it. */
    private fun leaving(d: SphereDrawing, v: Int): List<Int> {
        val p = d.planarization
        val x = d.vertex(v)
        val nbs = p.adjacency[v].toList()
        val e1 = (d.side(v, nbs[0])[1] - x).let { it - x * it.dot(x) }.normalizedOrNull() ?: return emptyList()
        val e2 = x.cross(e1)
        return nbs.sortedBy { w ->
            val dir = d.side(v, w)[1] - x
            atan2(dir.dot(e2), dir.dot(e1)).let { if (it < -1e-12) it + 2 * PI else maxOf(it, 0.0) }
        }
    }

    /**
     * Vertices of K_n where the edges do not leave in the counterclockwise order of the rotation system
     * (seen from outside), plus crossings where the two edges do not alternate (they touch instead of
     * crossing): 0 if the drawing has the rotation system.
     */
    fun wrongRotations(d: SphereDrawing): Int {
        val p = d.planarization
        var wrong = 0
        for (a in 0 until p.n) {
            // the vertex of K_n at the other end of the edge through each neighbor
            val ends = leaving(d, a).map { w -> (0 until p.n).first { b -> b != a && p.paths.getValue(Edge(minOf(a, b), maxOf(a, b))).let { it[1] == w || it[it.size - 2] == w } } }
            // rows start at their smallest entry
            val k = ends.indexOf(ends.minOrNull())
            if (ends.isEmpty() || ends.drop(k) + ends.take(k) != p.rs.rows[a]) wrong++
        }
        for (v in p.n until p.vertexCount) {
            val (e, f) = p.crossings[v - p.n]
            val owner = leaving(d, v).map { w -> if (onEdge(p, e, v, w)) 0 else if (onEdge(p, f, v, w)) 1 else 2 }
            if (owner != listOf(0, 1, 0, 1) && owner != listOf(1, 0, 1, 0)) wrong++
        }
        return wrong
    }

    private fun onEdge(p: Planarization, e: Edge, v: Int, w: Int): Boolean {
        val path = p.paths.getValue(e)
        return (1 until path.size).any { (path[it - 1] == v && path[it] == w) || (path[it - 1] == w && path[it] == v) }
    }

    /** The ratio of the longest to the shortest segment (along the curve): how even the drawing is. */
    fun segmentLengthRatio(d: SphereDrawing): Double {
        val lengths = d.segments.map { s -> s.zipWithNext().sumOf { (a, b) -> angleBetween(a, b) } }
        return lengths.max() / lengths.min()
    }

    /**
     * The largest kink of an edge's curve at a crossing: how much more the curve turns there than at
     * the sample points next to it (0 for a smooth curve; a polyline turns a little everywhere).
     */
    fun largestKink(d: SphereDrawing): Double {
        fun turn(a: Vec3, b: Vec3, c: Vec3): Double {
            fun dir(v: Vec3) = (v - b).let { it - b * it.dot(b) }.normalizedOrNull()
            val back = dir(a) ?: return PI
            val ahead = dir(c) ?: return PI
            return angleBetween(back * -1.0, ahead)
        }
        var worst = 0.0
        for ((_, path) in d.planarization.paths) for (i in 1 until path.size - 1) {
            val before = d.side(path[i - 1], path[i])
            val after = d.side(path[i], path[i + 1])
            val x = after[0]
            val atCrossing = turn(before[before.size - 2], x, after[1])
            val nextTo = maxOf(
                if (before.size >= 3) turn(before[before.size - 3], before[before.size - 2], x) else 0.0,
                if (after.size >= 3) turn(x, after[1], after[2]) else 0.0,
            )
            worst = maxOf(worst, atCrossing - nextTo)
        }
        return worst
    }
}
