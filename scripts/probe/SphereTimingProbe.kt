package org.bytefred.rotsysview.probe
// One-off timing probe of the sphere layout (2026-12-16); run by copying it into composeApp/src/jvmTest.

import org.bytefred.rotsysview.core.*
import kotlin.test.Test

class SphereProbe {
    private fun plane(rs: RotationSystem, style: DrawStyle = DrawStyle.DRAW2): RotDrawing {
        val p = planarizeRouting(rs)!!
        val layout = RotLayout(p, defaultOuterFace(p, style))
        return layout.drawing(IteratedTutte(layout.problem, LayoutSettings(maxIterations = style.maxIterations)).run(), style)
    }

    @Test
    fun probe() {
        for (rs in listOf(RotationSystem.perfectConvex(20), RotationSystem.perfectTwisted(18), Examples.byName("n23-no-C6-T5")!!.rotationSystem(0))) {
            val pd = plane(rs)
            val t = kotlin.time.TimeSource.Monotonic.markNow()
            val l = SphereLayout(pd, maxSweeps = 400)
            while (!l.step()) Unit
            val tl = t.elapsedNow()
            val d = l.drawing()
            println("layout $tl")
            val lengths = d.segments.map { s -> s.zipWithNext().sumOf { (a, b) -> angleBetween(a, b) } }
            println("n=${rs.n} sweeps=${l.sweeps} valid=${d.valid} smooth=${d.smoothSegments}/${d.segments.size} ratio=${lengths.max() / lengths.min()} min=${lengths.min()} ${t.elapsedNow()}")
        }
    }
}
