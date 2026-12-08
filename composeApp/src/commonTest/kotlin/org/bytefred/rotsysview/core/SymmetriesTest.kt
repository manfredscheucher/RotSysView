package org.bytefred.rotsysview.core

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

class SymmetriesTest {
    private fun permutations(n: Int): List<List<Int>> =
        if (n == 0) listOf(emptyList()) else permutations(n - 1).flatMap { p -> (0..p.size).map { i -> p.take(i) + (n - 1) + p.drop(i) } }

    /** The definition: all n! relabelings, those giving the system and those giving its mirror image. */
    private fun bruteForce(rs: RotationSystem): Symmetries {
        val mirror = rs.mirrored()
        val images = permutations(rs.n).map(rs::relabeled)
        return Symmetries(images.count { it == rs }, images.count { it == mirror })
    }

    private fun all(n: Int): List<RotationSystem> {
        val set = Examples.byName("n$n-all")!!
        return (0 until set.size).map(set::rotationSystem)
    }

    @Test
    fun smallN() {
        assertEquals(Symmetries(1, 1), RotationSystem(listOf(emptyList())).symmetries())
        assertEquals(Symmetries(2, 2), RotationSystem.perfectConvex(2).symmetries())
        assertEquals(Symmetries(6, 6), RotationSystem.perfectConvex(3).symmetries())
    }

    /** K_4 with one crossing: the square's 8; without a crossing: the tetrahedron's 24. */
    @Test
    fun k4() {
        assertEquals(listOf(Symmetries(4, 4), Symmetries(12, 12)), all(4).map { it.symmetries() })
    }

    @Test
    fun perfectConvexIsDihedral() {
        for (n in 4..24) assertEquals(Symmetries(n, n), RotationSystem.perfectConvex(n).symmetries(), "C_$n")
    }

    @Test
    fun perfectTwisted() {
        // T_4 is C_4 relabeled (the drawing of K_4 with one crossing)
        assertEquals(Symmetries(4, 4), RotationSystem.perfectTwisted(4).symmetries())
        // n >= 5: the identity and i -> n-1-i; T_n is not its own mirror image (brute force agrees for n <= 7)
        for (n in 5..24) {
            val t = RotationSystem.perfectTwisted(n)
            assertEquals(Symmetries(2, 0), t.symmetries(), "T_$n")
            assertEquals(t, t.relabeled((n - 1 downTo 0).toList()))
        }
    }

    @Test
    fun agreesWithBruteForce() {
        for (n in 1..3) assertEquals(bruteForce(RotationSystem.perfectConvex(n)), RotationSystem.perfectConvex(n).symmetries())
        for (n in 4..6) for (rs in all(n)) {
            assertEquals(bruteForce(rs), rs.symmetries(), "$rs")
            // another labeling and the mirror image have the same group
            val other = rs.relabeled((0 until n).shuffled(Random(n)))
            assertEquals(rs.symmetries(), other.symmetries(), "$other")
            assertEquals(rs.symmetries(), rs.mirrored().symmetries(), "$rs")
        }
        for (n in 4..7) assertEquals(bruteForce(RotationSystem.perfectTwisted(n)), RotationSystem.perfectTwisted(n).symmetries())
    }

    @Test
    fun preRotationSystemsAgreeWithBruteForce() {
        val random = Random(1)
        repeat(300) {
            val n = random.nextInt(4, 7)
            val rs = RotationSystem(List(n) { a -> (0 until n).filter { it != a }.shuffled(random) })
            assertEquals(bruteForce(rs), rs.symmetries(), "$rs")
        }
    }

    /** Every bundled example but the 11556 of n7-all: as many mirrored as rotations, or none (a coset). */
    @Test
    fun bundledExamples() {
        for (set in Examples.sets) {
            if (set.name == "n7-all") continue
            for (i in 0 until set.size) {
                val rs = set.rotationSystem(i)
                val s = rs.symmetries()
                if (rs.n >= 4) assertEquals(true, s.mirrored == 0 || s.mirrored == s.rotations, "${set.memberName(i)}: $s")
            }
        }
    }

    @Test
    fun text() {
        assertEquals("1", Symmetries(1, 0).toString())
        assertEquals("3 (3 rotations)", Symmetries(3, 0).toString())
        assertEquals("12 (6 rotations, 6 mirrored)", Symmetries(6, 6).toString())
        assertEquals("2 (1 rotation, 1 mirrored)", Symmetries(1, 1).toString())
    }
}
