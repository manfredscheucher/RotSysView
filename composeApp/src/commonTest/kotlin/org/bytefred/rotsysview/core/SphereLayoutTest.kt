package org.bytefred.rotsysview.core

import kotlin.math.PI
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.TimeSource

/** The layout on the sphere (spec 2026-12-16 "Sphere view"): an embedding with the rotation system. */
class SphereLayoutTest {
    /** The largest kink of a curve at a crossing (radians, about 3 degrees more than next to it). */
    private val maxKink = 0.05

    /** The plane drawing as the app makes it (routing, default outer face of [style], its iterations). */
    private fun plane(rs: RotationSystem, style: DrawStyle = DrawStyle.DRAW2): RotDrawing {
        val p = planarizeRouting(rs)!!
        val layout = RotLayout(p, defaultOuterFace(p, style))
        return layout.drawing(IteratedTutte(layout.problem, LayoutSettings(maxIterations = style.maxIterations)).run(), style)
    }

    private fun example(name: String, index: Int = 0) = Examples.byName(name)!!.rotationSystem(index)

    private val cases: List<Pair<String, RotationSystem>> by lazy {
        listOf(
            "C_4" to RotationSystem.perfectConvex(4),
            "T_5" to RotationSystem.perfectTwisted(5),
            "C_9" to RotationSystem.perfectConvex(9),
            "T_10" to RotationSystem.perfectTwisted(10),
            "n6-all #7" to example("n6-all", 6),
            "n7-all #100" to example("n7-all", 99),
            "start" to Examples.start.rotationSystem(),
        )
    }

    private fun check(label: String, rs: RotationSystem, style: DrawStyle = DrawStyle.DRAW2): SphereDrawing {
        val t = TimeSource.Monotonic.markNow()
        val layout = SphereLayout(plane(rs, style))
        val d = layout.run()
        println("$label: n=${rs.n} sweeps=${layout.sweeps} valid=${d.valid} smooth=${d.smoothSegments}/${d.segments.size} " +
            "ratio=${SphereCheck.segmentLengthRatio(d)} kink=${SphereCheck.largestKink(d)} ${t.elapsedNow()}")
        assertTrue(d.valid, "$label: certified embedding")
        assertEquals(0, SphereCheck.offSphere(d), "$label: on the unit sphere")
        assertEquals(0, SphereCheck.wrongRotations(d), "$label: rotation system kept")
        assertEquals(0, SphereCheck.crossingPieces(d), "$label: no pieces cross")
        assertTrue(SphereCheck.largestKink(d) < maxKink, "$label: smooth at the crossings, kink ${SphereCheck.largestKink(d)}")
        return d
    }

    @Test
    fun casesAreEmbeddings() {
        for ((label, rs) in cases) check(label, rs)
        // the other style has another outer face (and fewer iterations)
        check("start, Vertex colors", Examples.start.rotationSystem(), DrawStyle.ROTSYS)
    }

    @Test
    fun allDrawingsOfK4ToK6() {
        for (n in 4..6) {
            val set = Examples.byName("n$n-all")!!
            for (i in 0 until set.size) {
                val d = SphereLayout(plane(set.rotationSystem(i))).run()
                assertTrue(d.valid, "n$n-all #${i + 1}")
                assertEquals(0, SphereCheck.wrongRotations(d), "n$n-all #${i + 1}")
            }
        }
    }

    @Test
    fun largeFamilyMembers() {
        for (rs in listOf(RotationSystem.perfectConvex(16), RotationSystem.perfectTwisted(16))) {
            val t = TimeSource.Monotonic.markNow()
            val layout = SphereLayout(plane(rs))
            val d = layout.run()
            println("n=${rs.n}: sweeps=${layout.sweeps} valid=${d.valid} smooth=${d.smoothSegments}/${d.segments.size} ${t.elapsedNow()}")
            assertTrue(d.valid)
            assertEquals(0, SphereCheck.wrongRotations(d))
        }
    }

    @Test
    fun deterministic() {
        for ((label, rs) in cases.take(4)) {
            val drawing = plane(rs)
            val a = SphereLayout(drawing).run()
            val b = SphereLayout(drawing).run()
            assertEquals(a.segments, b.segments, label)
            assertEquals(a.faceCenters, b.faceCenters, label)
        }
    }

    @Test
    fun aDrawingBeforeAnyStepIsTheProjectedStart() {
        val drawing = plane(RotationSystem.perfectTwisted(7))
        val d = SphereLayout(drawing).drawing()
        assertTrue(d.valid, "the planar start on the sphere is an embedding")
        assertEquals(0, SphereCheck.wrongRotations(d))
        val none = SphereLayout(drawing, maxSweeps = 0).run()
        assertTrue(none.valid)
        assertEquals(0, SphereCheck.crossingPieces(none))
    }

    @Test
    fun theFacesAreCounterclockwiseAsTheRotationSystemSays() {
        // the mirror image has the reversed faces
        val rs = Examples.start.rotationSystem()
        val p = planarizeRouting(rs)!!
        val q = planarizeRouting(rs.mirrored())!!
        val ccw = counterclockwiseFaces(p).map { it.toList() }
        val mirrored = counterclockwiseFaces(q).map { it.toList() }
        // the same planarization up to the mirror (routing is deterministic on the same crossings)
        fun cyclic(c: List<Int>) = c.indices.map { c.drop(it) + c.take(it) }.minBy { it.joinToString(",") }
        if (p.paths == q.paths) assertEquals(ccw.map(::cyclic).toSet(), mirrored.map { cyclic(it.reversed()) }.toSet())
        val d = SphereLayout(plane(rs.mirrored())).run()
        assertTrue(d.valid)
        assertEquals(0, SphereCheck.wrongRotations(d))
    }

    @Test
    fun theCertificateRejectsAMirrorImage() {
        val d = SphereLayout(plane(Examples.start.rotationSystem())).run()
        fun Vec3.mirrored() = Vec3(-x, y, z)
        val mirrored = SphereDrawing(d.planarization, d.style, d.faces, d.segments.map { s -> s.map { it.mirrored() } }, d.faceCenters.map { it.mirrored() }, valid = false, smoothSegments = 0)
        assertTrue(SphereLayout.certifyDrawing(d))
        assertTrue(!SphereLayout.certifyDrawing(mirrored), "clockwise fans")
        assertTrue(SphereCheck.wrongRotations(mirrored) > 0)
    }

    @Test
    fun aBrokenDrawingFailsTheCertificateAndTheIndependentChecks() {
        val d = SphereLayout(plane(Examples.start.rotationSystem())).run()
        val p = d.planarization
        // move one crossing (the ends of its four segments) to the other side of the sphere
        val v = p.n
        val moved = d.vertex(v) * -1.0
        val segments = d.segments.mapIndexed { i, s ->
            when (v) {
                p.edges[2 * i] -> listOf(moved) + s.drop(1)
                p.edges[2 * i + 1] -> s.dropLast(1) + moved
                else -> s
            }
        }
        val broken = SphereDrawing(p, d.style, d.faces, segments, d.faceCenters, valid = false, smoothSegments = 0)
        assertTrue(!SphereLayout.certifyDrawing(broken))
        assertTrue(SphereCheck.crossingPieces(broken) > 0)
    }

    @Test
    fun sphericalTriangleAreas() {
        val x = Vec3(1.0, 0.0, 0.0)
        val y = Vec3(0.0, 1.0, 0.0)
        val z = Vec3(0.0, 0.0, 1.0)
        // an octant: 4π / 8, counterclockwise seen from outside
        assertEquals(PI / 2, sphericalTriangleArea(x, y, z), 1e-12)
        assertEquals(-PI / 2, sphericalTriangleArea(x, z, y), 1e-12)
    }

    @Test
    fun curvesRunAlongTheEdges() {
        val d = SphereLayout(plane(RotationSystem.perfectConvex(6))).run()
        for ((e, path) in d.planarization.paths) {
            val c = d.curve(e)
            assertEquals(d.vertex(e.a), c.first())
            assertEquals(d.vertex(e.b), c.last())
            for (v in path) assertTrue(c.contains(d.vertex(v)), "$e passes $v")
        }
    }
}
