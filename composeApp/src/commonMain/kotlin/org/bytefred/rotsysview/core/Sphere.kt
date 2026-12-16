package org.bytefred.rotsysview.core

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.sin
import kotlin.math.sqrt

/** A vector in space; the points of a [SphereDrawing] are on the unit sphere. */
data class Vec3(val x: Double, val y: Double, val z: Double) {
    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
    operator fun times(s: Double) = Vec3(x * s, y * s, z * s)
    fun dot(o: Vec3) = x * o.x + y * o.y + z * o.z
    fun cross(o: Vec3) = Vec3(y * o.z - z * o.y, z * o.x - x * o.z, x * o.y - y * o.x)
    val length: Double get() = sqrt(dot(this))
    val isFinite: Boolean get() = x.isFinite() && y.isFinite() && z.isFinite()

    /** This vector scaled to length 1, or null for the zero vector or a non-finite one. */
    fun normalizedOrNull(): Vec3? = length.let { if (it > 0.0 && it.isFinite()) times(1 / it) else null }

    companion object {
        val X_AXIS = Vec3(1.0, 0.0, 0.0)
        val Y_AXIS = Vec3(0.0, 1.0, 0.0)
    }
}

/** The angle between the unit vectors [a] and [b] (the length of the shorter great-circle arc). */
fun angleBetween(a: Vec3, b: Vec3): Double = atan2(a.cross(b).length, a.dot(b))

/**
 * The signed area of the spherical triangle [a], [b], [c] (unit vectors, sides the shorter great-circle
 * arcs): positive when the corners are counterclockwise seen from outside the sphere, in (-2π, 2π)
 * (Van Oosterom and Strackee: `tan(E / 2) = det(a, b, c) / (1 + a·b + b·c + c·a)`).
 */
fun sphericalTriangleArea(a: Vec3, b: Vec3, c: Vec3): Double =
    2 * atan2(a.dot(b.cross(c)), 1 + a.dot(b) + b.dot(c) + c.dot(a))

/** [count] points on the shorter great-circle arc from [a] to [b], [a] excluded, [b] included. */
private fun greatArc(a: Vec3, b: Vec3, count: Int): List<Vec3> {
    val angle = angleBetween(a, b)
    if (count <= 1 || angle <= 0.0) return listOf(b)
    val s = sin(angle)
    return (1..count).map { i ->
        if (i == count) b else {
            val t = i.toDouble() / count
            (a * (sin((1 - t) * angle) / s) + b * (sin(t * angle) / s)).normalizedOrNull() ?: b
        }
    }
}

/**
 * The faces of [p] as vertex cycles, each counterclockwise (the face on the left) in a drawing with the
 * rotation system [Planarization.rs]. The faces of [Planarization.faces] are consistently oriented but in
 * an arbitrary direction; in a counterclockwise face cycle `.., q, v, r, ..` the vertex `r` is followed
 * by `q` in the counterclockwise rotation at `v`. Vertex 0 decides: its neighbors are the first
 * vertices of its edges, in the order of its rotation.
 */
fun counterclockwiseFaces(p: Planarization): List<IntArray> {
    val faces = p.faces.map { it.toIntArray() }
    // the K_n vertex x of the edge {0, x} through each neighbor of vertex 0
    val toward = HashMap<Int, Int>()
    for (x in 1 until p.n) toward[p.paths.getValue(Edge(0, x))[1]] = x
    val row = p.rs.rows[0]
    fun after(x: Int) = row[(row.indexOf(x) + 1) % row.size]
    for (f in faces) for (i in f.indices) {
        if (f[i] != 0) continue
        val q = toward.getValue(f[(i - 1 + f.size) % f.size])
        val r = toward.getValue(f[(i + 1) % f.size])
        return if (after(r) == q) faces else faces.map { it.reversedArray() }
    }
    return faces
}

/**
 * A drawing of K_n on the unit sphere (spec 2026-12-16 "Sphere view"), on the planarization: every
 * edge `i` of the plane graph (from `edges[2i]` to `edges[2i + 1]`, along its edge of K_n) is the
 * polyline [segments]`[i]` (both ends included), every face has a point [faceCenters]`[f]` inside, the
 * [faces] are counterclockwise seen from outside ([counterclockwiseFaces]). [valid] says that the
 * drawing is an embedding with the rotation system (checked by [SphereLayout.certifyDrawing]: every
 * face is covered by triangles from its center to its sides, all counterclockwise, and they cover the
 * sphere exactly once). [smoothSegments] counts the segments drawn as smooth curves (the others are
 * two great-circle pieces through the segment's middle vertex).
 */
class SphereDrawing(
    val planarization: Planarization,
    /** The style of the plane drawing it started from (the colors follow it). */
    val style: DrawStyle,
    val faces: List<IntArray>,
    val segments: List<List<Vec3>>,
    val faceCenters: List<Vec3>,
    val valid: Boolean,
    val smoothSegments: Int,
) {
    val rs: RotationSystem get() = planarization.rs

    /** The segment from `u` to `v` under the key `u * V + v` (V the number of vertices), forward or backward. */
    private val segmentOf: Map<Long, Int> by lazy {
        val e = planarization.edges
        val map = HashMap<Long, Int>()
        for (i in 0 until e.size / 2) {
            map[key(e[2 * i], e[2 * i + 1])] = 2 * i
            map[key(e[2 * i + 1], e[2 * i])] = 2 * i + 1
        }
        map
    }

    private fun key(u: Int, v: Int) = u.toLong() * planarization.vertexCount + v

    /** The polyline from vertex [u] to its neighbor [v] (both included). */
    fun side(u: Int, v: Int): List<Vec3> = segmentOf.getValue(key(u, v)).let { d ->
        if (d % 2 == 0) segments[d / 2] else segments[d / 2].asReversed()
    }

    /** The point of vertex [v] of the planarization (a vertex of K_n or a crossing). */
    fun vertex(v: Int): Vec3 = vertexPoints[v]

    private val vertexPoints: List<Vec3> by lazy {
        val e = planarization.edges
        val points = arrayOfNulls<Vec3>(planarization.vertexCount)
        for (i in 0 until e.size / 2) {
            points[e[2 * i]] = segments[i].first()
            points[e[2 * i + 1]] = segments[i].last()
        }
        points.map { it ?: Vec3(Double.NaN, Double.NaN, Double.NaN) }
    }

    /** The closed boundary of face [f] (each point once), with the face to the right, i.e. clockwise seen from outside. */
    fun boundary(f: Int): List<Vec3> {
        val c = faces[f]
        return c.indices.flatMap { side(c[it], c[(it + 1) % c.size]).dropLast(1) }.asReversed()
    }

    /** The curve of edge [e] of K_n from `e.a` to `e.b`. */
    fun curve(e: Edge): List<Vec3> {
        val path = planarization.paths.getValue(e)
        return listOf(vertex(path[0])) + (1 until path.size).flatMap { side(path[it - 1], path[it]).drop(1) }
    }
}

/**
 * The layout of a drawing of K_n on the sphere (spec 2026-12-16 "Sphere view", ArrView's sphere layout
 * of 2026-12-14 on RotSysView's planarization). The graph is the vertex-edge-face graph of the
 * planarization, with a vertex for every face (the outer one too): the vertices of the planarization
 * (vertices of K_n and crossings), segment vertices (one per edge of the planarization, adjacent to its
 * two ends and its two faces) and face vertices.
 *
 * 1. Start: the plane drawing [plane] (its straight-line embedding, [RotDrawing.positions]; a segment
 *    vertex at the middle of its segment, a face vertex at the mean of the face's corners), mapped to
 *    the sphere by the inverse stereographic projection, scaled so that the vertices are centered in
 *    height; the outer face's vertex is the north pole.
 * 2. Spread: a spherical Tutte iteration (uniform weights). In a sweep every vertex in turn moves
 *    halfway towards the normalized sum of its neighbors (Gauss-Seidel: from their current positions),
 *    or a half, a quarter, ... of that if its fan triangles would not stay counterclockwise, or not at
 *    all; then all are moved by minus the centroid of the planarization's vertices (scaled like the
 *    step, halved while it breaks the embedding) and normalized again (the centering keeps them from
 *    collapsing to one point). A sweep is kept only if the drawing is certified ([certify]); otherwise
 *    the step is halved (and doubled again, up to one half, after a kept sweep). It ends when nothing
 *    moves any more, after [maxSweeps] sweeps, or when the step has become tiny (ten rejected sweeps
 *    in a row). ArrView moves all vertices at once and halves the step for all; in the twisted
 *    drawings (T_n, n >= 8) that stalls at once (the plane drawing's tiny regions flip with any common
 *    step), the moves vertex by vertex spread them. ArrView's second phase, which pulls pseudocircles
 *    towards real circles, has no counterpart here: the edges of K_n are no circles.
 * 3. Curves: every segment is a smooth curve through its two ends (cubic Hermite pieces in space,
 *    tangents along its edge of K_n, projected to the sphere). If that curve leaves the triangle fans
 *    of its two faces, the curve also passes through its segment vertex (same tangents at the ends);
 *    then with its own tangents there; if all leave them, the segment is two great-circle pieces
 *    through its segment vertex.
 *
 * One [step] does a part of the work, so a caller can stop in between (cancellation).
 */
class SphereLayout(
    val plane: RotDrawing,
    private val maxSweeps: Int = MAX_SWEEPS,
) {
    private val p = plane.planarization
    private val graphVertices = p.vertexCount
    private val segmentCount = p.edges.size / 2
    private val faces = counterclockwiseFaces(p)

    /** Number of vertices: planarization vertices, segments, faces. */
    val vertexCount: Int = graphVertices + segmentCount + faces.size

    private fun segmentVertex(i: Int) = graphVertices + i
    private fun faceVertex(f: Int) = graphVertices + segmentCount + f

    private fun tail(i: Int) = p.edges[2 * i]
    private fun head(i: Int) = p.edges[2 * i + 1]

    /** The face on the left of segment `i` (from its tail to its head) and on its right. */
    private val leftFace = IntArray(segmentCount)
    private val rightFace = IntArray(segmentCount)

    /** Along the edge of K_n: the segment before / after segment `i` (-1 at a vertex of K_n). */
    private val before = IntArray(segmentCount) { -1 }
    private val after = IntArray(segmentCount) { -1 }

    init {
        val segmentOf = HashMap<Long, Int>()
        fun key(u: Int, v: Int) = u.toLong() * graphVertices + v
        for (i in 0 until segmentCount) {
            segmentOf[key(tail(i), head(i))] = 2 * i
            segmentOf[key(head(i), tail(i))] = 2 * i + 1
        }
        for ((f, c) in faces.withIndex()) for (j in c.indices) {
            val d = segmentOf.getValue(key(c[j], c[(j + 1) % c.size]))
            if (d % 2 == 0) leftFace[d / 2] = f else rightFace[d / 2] = f
        }
        // the segments of an edge of K_n are listed one after the other, along its path (Planarization's init)
        for (i in 1 until segmentCount) {
            if (p.edgeOwner[i - 1] == p.edgeOwner[i] && head(i - 1) == tail(i)) {
                before[i] = i - 1
                after[i - 1] = i
            }
        }
    }

    /** The segment between two adjacent vertices `u < v`, under the key `u * V + v`. */
    private val segmentIndex: Map<Long, Int> = HashMap<Long, Int>().also { map ->
        for (i in 0 until segmentCount) map[minOf(tail(i), head(i)).toLong() * graphVertices + maxOf(tail(i), head(i))] = i
    }

    private fun segmentBetween(u: Int, v: Int): Int = segmentIndex.getValue(minOf(u, v).toLong() * graphVertices + maxOf(u, v))

    private val neighbors: List<IntArray> = run {
        val adj = List(vertexCount) { ArrayList<Int>(4) }
        fun edge(u: Int, v: Int) { adj[u] += v; adj[v] += u }
        for (i in 0 until segmentCount) {
            val m = segmentVertex(i)
            edge(m, tail(i))
            edge(m, head(i))
            edge(m, faceVertex(leftFace[i]))
            edge(m, faceVertex(rightFace[i]))
        }
        adj.map { it.toIntArray() }
    }

    /**
     * The certifying triangles of the drawing with the segments bent at their segment vertices: per
     * face and side (u, segment vertex, v) the triangles (face, u, middle) and (face, middle, v).
     */
    private val fans: IntArray = run {
        val list = ArrayList<Int>()
        for ((f, c) in faces.withIndex()) for (j in c.indices) {
            val u = c[j]
            val v = c[(j + 1) % c.size]
            val m = segmentVertex(segmentBetween(u, v))
            list += listOf(faceVertex(f), u, m, faceVertex(f), m, v)
        }
        list.toIntArray()
    }

    /** `x, y, z` of vertex `v` at `3v .. 3v + 2`; set by the first [step]. */
    private var positions = DoubleArray(0)

    /** The current sweep's step (a fraction of the way to the neighbors' direction). */
    private var lambda = START_STEP

    /** Sweeps per [step]: about the same work per step for every size (the web has one thread). */
    private val sweepsPerStep = (WORK_PER_STEP / vertexCount).coerceIn(1, 10)

    /** Number of sweeps done (kept or not). */
    var sweeps = 0
        private set

    /** Whether the drawing is an embedding (after the start: the planar start mapped to the sphere is checked). */
    var valid = false
        private set

    var done = false
        private set

    /** Does a part of the work; returns true when the layout is finished. */
    fun step(): Boolean {
        if (done) return true
        if (positions.isEmpty()) {
            start()
            return false
        }
        repeat(sweepsPerStep) {
            if (sweeps >= maxSweeps || lambda < MIN_STEP) return finish()
            sweeps++
            val next = if (valid) localSweep(positions, lambda) else sweep(positions, lambda)
            val ok = next != null && (valid || certify(next))
            when {
                ok -> {
                    // the move of a full step (a short step moves less without being converged)
                    val moved = maxMove(positions, next) * START_STEP / lambda
                    positions = next
                    valid = true
                    lambda = minOf(START_STEP, lambda * 2)
                    if (moved < CONVERGED) return finish()
                }
                // a start that is no embedding (not seen so far): spread anyway
                !valid && next != null -> positions = next
                else -> lambda /= 2
            }
        }
        return false
    }

    private fun finish(): Boolean {
        done = true
        return true
    }

    /** Runs all remaining steps and returns the drawing. */
    fun run(): SphereDrawing {
        while (!step()) Unit
        return drawing()
    }

    private fun start() {
        positions = project(planeStart())
        valid = certify(positions)
    }

    private fun at(q: DoubleArray, v: Int) = Vec3(q[3 * v], q[3 * v + 1], q[3 * v + 2])

    /** The plane positions of all vertices but the outer face's (`x, y` at `2v, 2v + 1`). */
    private fun planeStart(): DoubleArray {
        val out = DoubleArray(2 * vertexCount)
        plane.positions.copyInto(out, endIndex = 2 * graphVertices)
        for (i in 0 until segmentCount) for (k in 0..1) {
            out[2 * segmentVertex(i) + k] = (out[2 * tail(i) + k] + out[2 * head(i) + k]) / 2
        }
        for ((f, c) in faces.withIndex()) for (k in 0..1) out[2 * faceVertex(f) + k] = c.sumOf { out[2 * it + k] } / c.size
        return out
    }

    /**
     * The plane positions on the sphere: inverse stereographic projection of the plane scaled by s
     * (the origin to the south pole), s chosen so that the mean height is 0 (bisection); the outer
     * face's vertex is the north pole. If the result is mirrored (its fans clockwise), x is negated.
     * If it is no embedding, s is halved (near the south pole the projection is almost affine, so the
     * planar embedding carries over) until it is one, at most [MAX_HALVINGS] times.
     */
    private fun project(planar: DoubleArray): DoubleArray {
        // the faces are in the order of the planarization's
        val north = faceVertex(plane.outerFace)
        fun map(s: Double): DoubleArray {
            val out = DoubleArray(3 * vertexCount)
            for (v in 0 until vertexCount) {
                val u = s * planar[2 * v]
                val w = s * planar[2 * v + 1]
                val r2 = u * u + w * w
                out[3 * v] = 2 * u / (1 + r2)
                out[3 * v + 1] = 2 * w / (1 + r2)
                out[3 * v + 2] = (r2 - 1) / (1 + r2)
            }
            out[3 * north] = 0.0
            out[3 * north + 1] = 0.0
            out[3 * north + 2] = 1.0
            return out
        }
        fun meanHeight(s: Double): Double { val q = map(s); return (0 until vertexCount).sumOf { q[3 * it + 2] } / vertexCount }
        var lo = 1e-3
        var hi = 1e3
        repeat(60) { val mid = sqrt(lo * hi); if (meanHeight(mid) < 0) lo = mid else hi = mid }
        var s = sqrt(lo * hi)
        var best = map(s)
        if (fanArea(best).let { it != null && it < 0 }) mirror(best)
        var tries = 0
        while (!certify(best) && tries < MAX_HALVINGS) {
            s /= 2
            best = map(s)
            if (fanArea(best).let { it != null && it < 0 }) mirror(best)
            tries++
        }
        return best
    }

    private fun mirror(q: DoubleArray) { for (v in 0 until vertexCount) q[3 * v] = -q[3 * v] }

    /** The signed total area of the fans, if they are all oriented alike (all positive or all negative), else null. */
    private fun fanArea(q: DoubleArray): Double? {
        var total = 0.0
        var pos = 0
        var neg = 0
        for (i in 0 until fans.size / 3) {
            val e = sphericalTriangleArea(at(q, fans[3 * i]), at(q, fans[3 * i + 1]), at(q, fans[3 * i + 2]))
            if (e > 0) pos++ else neg++
            total += e
        }
        return if (pos == 0 || neg == 0) total else null
    }

    /**
     * Whether [q] is an embedding with the rotation system (segments bent at their segment vertices):
     * every fan triangle counterclockwise and not degenerate, and together they cover the sphere once
     * (area 4π). Triangles that are all counterclockwise make a branched covering of the sphere; with
     * area 4π it has degree 1, so it is a homeomorphism; the faces are counterclockwise as the rotation
     * system says ([counterclockwiseFaces]).
     */
    private fun certify(q: DoubleArray): Boolean {
        if (q.any { !it.isFinite() }) return false
        var total = 0.0
        for (i in 0 until fans.size / 3) {
            val det = fanDet(q, i)
            if (det <= MIN_DET) return false
            // sphericalTriangleArea without allocations (this runs on every sweep)
            val a = 3 * fans[3 * i]
            val b = 3 * fans[3 * i + 1]
            val c = 3 * fans[3 * i + 2]
            val ab = q[a] * q[b] + q[a + 1] * q[b + 1] + q[a + 2] * q[b + 2]
            val bc = q[b] * q[c] + q[b + 1] * q[c + 1] + q[b + 2] * q[c + 2]
            val ca = q[c] * q[a] + q[c + 1] * q[a + 1] + q[c + 2] * q[a + 2]
            total += 2 * atan2(det, 1 + ab + bc + ca)
        }
        return abs(total - 4 * PI) < AREA_TOLERANCE
    }

    /** `a · (b × c)` of fan triangle [i] (a, b, c its corners in [q]): positive if counterclockwise. */
    private fun fanDet(q: DoubleArray, i: Int): Double {
        val a = 3 * fans[3 * i]
        val b = 3 * fans[3 * i + 1]
        val c = 3 * fans[3 * i + 2]
        return q[a] * (q[b + 1] * q[c + 2] - q[b + 2] * q[c + 1]) +
            q[a + 1] * (q[b + 2] * q[c] - q[b] * q[c + 2]) +
            q[a + 2] * (q[b] * q[c + 1] - q[b + 1] * q[c])
    }

    /** The fan triangles (indices into [fans] / 3) at every vertex. */
    private val star: List<IntArray> = run {
        val lists = List(vertexCount) { ArrayList<Int>() }
        for (i in 0 until fans.size / 3) for (k in 0..2) lists[fans[3 * i + k]] += i
        lists.map { it.toIntArray() }
    }

    /**
     * One sweep vertex by vertex (Gauss-Seidel), each from the current positions of its neighbors: a
     * vertex moves by [lambda] towards the direction of its neighbors' sum only if its fan triangles stay
     * counterclockwise; else by half that, a quarter, ..., or not at all ([LOCAL_HALVINGS]). Then the
     * centering as in [sweep] (halved while it breaks the embedding). Returns the result if it is
     * certified ([certify]), else null.
     */
    private fun localSweep(q: DoubleArray, lambda: Double): DoubleArray? {
        val next = q.copyOf()
        fun starCounterclockwise(v: Int): Boolean = star[v].all { fanDet(next, it) > MIN_DET }
        for (v in 0 until vertexCount) {
            var sx = 0.0
            var sy = 0.0
            var sz = 0.0
            for (u in neighbors[v]) { sx += next[3 * u]; sy += next[3 * u + 1]; sz += next[3 * u + 2] }
            val target = Vec3(sx, sy, sz).normalizedOrNull() ?: continue
            val here = at(next, v)
            var step = lambda
            for (attempt in 0 until LOCAL_HALVINGS) {
                val moved = (here + (target - here) * step).normalizedOrNull() ?: break
                next[3 * v] = moved.x; next[3 * v + 1] = moved.y; next[3 * v + 2] = moved.z
                if (starCounterclockwise(v)) break
                next[3 * v] = here.x; next[3 * v + 1] = here.y; next[3 * v + 2] = here.z
                step /= 2
            }
        }
        // the planarization's centroid; a shorter step centers less too
        var c = Vec3(0.0, 0.0, 0.0)
        for (v in 0 until graphVertices) c += at(next, v)
        c = c * (lambda / START_STEP / graphVertices)
        // a centering that breaks the embedding (a large one may) is halved
        repeat(LOCAL_HALVINGS) {
            val centered = DoubleArray(next.size)
            var finite = true
            for (v in 0 until vertexCount) {
                val r = (at(next, v) - c).normalizedOrNull()
                if (r == null) { finite = false; break }
                centered[3 * v] = r.x; centered[3 * v + 1] = r.y; centered[3 * v + 2] = r.z
            }
            if (finite && certify(centered)) return centered
            c = c * 0.5
        }
        return next.takeIf(::certify)
    }

    /**
     * One sweep of all vertices at once (ArrView's) with step [lambda] and the centering; null if a point
     * degenerates. Only for a start that is no embedding (not seen so far), where [localSweep] has
     * nothing to keep.
     */
    private fun sweep(q: DoubleArray, lambda: Double): DoubleArray? {
        val next = DoubleArray(q.size)
        var cx = 0.0
        var cy = 0.0
        var cz = 0.0
        for (v in 0 until vertexCount) {
            var sx = 0.0
            var sy = 0.0
            var sz = 0.0
            for (u in neighbors[v]) { sx += q[3 * u]; sy += q[3 * u + 1]; sz += q[3 * u + 2] }
            val here = at(q, v)
            val target = Vec3(sx, sy, sz).normalizedOrNull() ?: return null
            val moved = (here + (target - here) * lambda).normalizedOrNull() ?: return null
            next[3 * v] = moved.x; next[3 * v + 1] = moved.y; next[3 * v + 2] = moved.z
            if (v < graphVertices) { cx += moved.x; cy += moved.y; cz += moved.z }
        }
        // the planarization's centroid; a shorter step centers less too
        val c = Vec3(cx, cy, cz) * (lambda / START_STEP / graphVertices)
        for (v in 0 until vertexCount) {
            val r = (at(next, v) - c).normalizedOrNull() ?: return null
            next[3 * v] = r.x; next[3 * v + 1] = r.y; next[3 * v + 2] = r.z
        }
        return next
    }

    private fun maxMove(a: DoubleArray, b: DoubleArray): Double {
        var m = 0.0
        for (i in a.indices) m = maxOf(m, abs(a[i] - b[i]))
        return m
    }

    /** The drawing of the current positions (see [SphereLayout] point 3). */
    fun drawing(): SphereDrawing {
        // before any step: the planar start on the sphere
        if (positions.isEmpty()) start()
        val q = positions
        val faceCenters = faces.indices.map { at(q, faceVertex(it)) }
        val bent = (0 until segmentCount).map { i ->
            val x0 = at(q, tail(i))
            val m = at(q, segmentVertex(i))
            val x1 = at(q, head(i))
            listOf(x0) + greatArc(x0, m, pieces(x0, m)) + greatArc(m, x1, pieces(m, x1))
        }
        // a segment is drawn as the first of its curves whose two fans stay counterclockwise: through
        // the planarization's vertices only, through its segment vertex too, or bent there
        fun fits(i: Int, curve: List<Vec3>): Boolean {
            val left = faceCenters[leftFace[i]]
            val right = faceCenters[rightFace[i]]
            return curve.all { it.isFinite } && curve.zipWithNext().all { (a, b) ->
                left.dot(a.cross(b)) > MIN_DET && right.dot(b.cross(a)) > MIN_DET
            }
        }
        val segments = (0 until segmentCount).map { i ->
            val u = at(q, tail(i))
            val v = at(q, head(i))
            // at a vertex of K_n the curve starts towards its neighbor (window: the vertex twice)
            val prev = before[i].let { if (it >= 0) at(q, tail(it)) else u }
            val next = after[i].let { if (it >= 0) at(q, head(it)) else v }
            // the tangent at a crossing: from its neighbors along the edge ([tangent]), the same for
            // both segments through it, so tier changes do not kink
            val atStart = tangent(prev, u, v)
            val atEnd = tangent(u, v, next)
            val viaVertices = smoothCurve(listOf(prev, u, v, next))
            if (fits(i, viaVertices)) return@map viaVertices
            val m = at(q, segmentVertex(i))
            val mPrev = before[i].let { if (it >= 0) at(q, segmentVertex(it)) else u }
            val mNext = after[i].let { if (it >= 0) at(q, segmentVertex(it)) else v }
            val viaMiddle = smoothCurve(listOf(mPrev, u, m, v, mNext), atStart, atEnd)
            if (fits(i, viaMiddle)) return@map viaMiddle
            // its own tangents (a small kink at the ends rather than at the segment vertex)
            val free = smoothCurve(listOf(mPrev, u, m, v, mNext))
            if (fits(i, free)) free else bent[i]
        }
        val smoothCount = segments.indices.count { segments[it] !== bent[it] }
        fun drawingOf(curves: List<List<Vec3>>, smooth: Int, checked: Boolean) = SphereDrawing(p, plane.style, faces, curves, faceCenters, checked, smooth)
        if (valid && certifyDrawing(drawingOf(segments, smoothCount, checked = false))) return drawingOf(segments, smoothCount, checked = true)
        // the smooth segments together do not cover the sphere once (not seen so far): all bent
        return drawingOf(bent, 0, checked = valid && certifyDrawing(drawingOf(bent, 0, checked = false)))
    }

    /**
     * A smooth curve from `window[1]` through the inner points to `window[size - 2]`: cubic Hermite
     * pieces in space, the tangent at every point along the bisector of the directions from and to its
     * neighbors ([tangent]) and as long as the piece's chord, projected to the sphere. [startTangent]
     * and [endTangent] (unit vectors), if given, replace the directions at the two ends.
     */
    private fun smoothCurve(window: List<Vec3>, startTangent: Vec3? = null, endTangent: Vec3? = null): List<Vec3> {
        val out = arrayListOf(window[1])
        for (i in 1 until window.size - 2) {
            val a = window[i]
            val b = window[i + 1]
            val len = (b - a).length
            val ta = (startTangent?.takeIf { i == 1 } ?: tangent(window[i - 1], a, b)) * len
            val tb = (endTangent?.takeIf { i == window.size - 3 } ?: tangent(a, b, window[i + 2])) * len
            fun at(t: Double): Vec3 {
                val t2 = t * t
                val t3 = t2 * t
                val r = a * (2 * t3 - 3 * t2 + 1) + ta * (t3 - 2 * t2 + t) + b * (-2 * t3 + 3 * t2) + tb * (t3 - t2)
                return r.normalizedOrNull() ?: Vec3(Double.NaN, Double.NaN, Double.NaN)
            }
            // halves a piece until it is at most MAX_PIECE long on the sphere (the projection
            // spreads uniform parameters unevenly when the chord passes near the center), and at
            // least MIN_DEPTH times (short segments may still bend)
            fun sample(t0: Double, p0: Vec3, t1: Double, p1: Vec3, depth: Int) {
                if (depth < MIN_DEPTH || depth < MAX_DEPTH && !(angleBetween(p0, p1) <= MAX_PIECE)) {
                    val tm = (t0 + t1) / 2
                    val pm = at(tm)
                    sample(t0, p0, tm, pm, depth + 1)
                    sample(tm, pm, t1, p1, depth + 1)
                } else out += p1
            }
            sample(0.0, a, 1.0, b, 0)
        }
        return out
    }

    /**
     * The unit tangent at [b] between [a] and [c]: along the sum of the unit directions from [a] to
     * [b] and from [b] to [c] (the bisector; with [a] = [b], the direction to [c]), in the tangent
     * plane at [b].
     */
    private fun tangent(a: Vec3, b: Vec3, c: Vec3): Vec3 {
        val d = ((c - b).normalizedOrNull() ?: Vec3(0.0, 0.0, 0.0)) + ((b - a).normalizedOrNull() ?: Vec3(0.0, 0.0, 0.0))
        return (d - b * d.dot(b)).normalizedOrNull() ?: Vec3(0.0, 0.0, 0.0)
    }

    /** Number of great-circle pieces from [a] to [b]: at most [MAX_PIECE] radians each. */
    private fun pieces(a: Vec3, b: Vec3): Int = ceil(angleBetween(a, b) / MAX_PIECE).toInt().coerceIn(1, 64)

    companion object {
        /** At most this many sweeps. */
        const val MAX_SWEEPS = 400

        /** Vertex updates per [step] (a sweep updates every vertex once). */
        private const val WORK_PER_STEP = 20_000

        /** The first sweep goes halfway (the graph is bipartite: full steps would oscillate). */
        private const val START_STEP = 0.5

        /** Below this step the spreading stops. */
        private const val MIN_STEP = 1.0 / 1024

        /** Converged when no coordinate moves more than this in a sweep. */
        private const val CONVERGED = 1e-7

        /** How often a vertex halves its step in [localSweep] before it stays. */
        private const val LOCAL_HALVINGS = 12

        /** How often the projection's scale is halved at most to get an embedding. */
        private const val MAX_HALVINGS = 40

        /** Smallest determinant of a fan triangle that counts as counterclockwise (not degenerate). */
        private const val MIN_DET = 1e-15

        /** How far the fans' total area may be from 4π. */
        private const val AREA_TOLERANCE = 1e-6

        /** Longest piece of a drawn curve, in radians (about 2.3 degrees). */
        private const val MAX_PIECE = 0.04

        /** At most 2^10 pieces per Hermite piece of a smooth curve, at least 2^3. */
        private const val MAX_DEPTH = 10
        private const val MIN_DEPTH = 3

        /**
         * Whether [d] is an embedding with the rotation system: every face is covered by the triangles
         * from its center to the pieces of its boundary, all counterclockwise, and together they cover
         * the sphere once (see [certify]).
         */
        fun certifyDrawing(d: SphereDrawing): Boolean {
            var total = 0.0
            for ((f, c) in d.faces.withIndex()) {
                val center = d.faceCenters[f]
                for (j in c.indices) {
                    for ((a, b) in d.side(c[j], c[(j + 1) % c.size]).zipWithNext()) {
                        if (!a.isFinite || !b.isFinite || center.dot(a.cross(b)) <= MIN_DET) return false
                        total += sphericalTriangleArea(center, a, b)
                    }
                }
            }
            return abs(total - 4 * PI) < AREA_TOLERANCE
        }
    }
}
