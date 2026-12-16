package org.bytefred.rotsysview.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The bundled examples load and are what their descriptions say. */
class ExamplesTest {
    private fun rs(name: String) = Examples.byName(name)!!.rotationSystem(0)

    @Test
    fun everyExampleLoadsWithItsN() {
        for (set in Examples.sets) {
            assertEquals(set.n, set.rotationSystem(0).n, set.name)
            assertTrue(set.size >= 1)
            assertEquals(set.name, readRotationSystems(GeneratedExamples.FILES.getValue(set.path).joinToString("")).first().name?.substringBefore(" #"))
        }
        // every bundled file is in the index, and the other way round
        assertEquals(GeneratedExamples.FILES.keys - Examples.INDEX, Examples.sets.map { it.path }.toSet())
        for (g in Examples.groups) Examples.inGroup(g).map { it.n }.let { assertEquals(it.sorted(), it, g.id) }
    }

    /** Example names and family ids are one namespace (the links `?example=<name or id>`): unique. */
    @Test
    fun namesAndFamilyIdsAreUnique() {
        val all = Examples.sets.map { it.name } + ExampleFamily.entries.map { it.id }
        assertEquals(all.size, all.toSet().size, all.groupBy { it }.filterValues { it.size > 1 }.keys.toString())
    }

    @Test
    fun groupsByProperty() {
        // by property, never by source (Manfred, 2026-12-05); the most basic first
        assertEquals(
            listOf(
                "All drawings of small K_{n}", "Obstructions to convexity", "Obstructions to h-convexity", "h-convex, every edge crossed",
                "h-convex, no 4-crossing family", "Avoiding C_{k} and T_{k}", "Empty triangles", "Plane Hamiltonian cycles",
            ),
            Examples.groups.map { it.title },
        )
        for (g in Examples.groups) assertTrue(!g.info.isNullOrEmpty(), g.id)
        assertEquals((4..7).map { "n$it-all" }, Examples.inGroup(Examples.group("all")).map { it.name })
        assertEquals(listOf(2, 5, 102, 11556), Examples.inGroup(Examples.group("all")).map { it.size })
        assertEquals(listOf("n5-not-convex-2", "n5-not-convex-1"), Examples.inGroup(Examples.group("convex-obstructions")).map { it.name })
        // the literature: papers with authors and year at their arXiv abs page (spec 2026-12-16), no websites
        for (set in Examples.sets) for (l in set.links) {
            assertTrue(l.authors != null && l.year != null && l.url.startsWith("https://arxiv.org/abs/"), "${set.name}: ${l.title}")
        }
        for (f in ExampleFamily.entries) assertEquals(
            listOf("Bergold, Scheucher 2025, Investigating simple drawings of K_{n} using SAT"), f.references.map { it.citation },
        )
        // what it is behind the "i": a sentence, no paper sections or projects, nothing that only repeats the tags
        for (set in Examples.sets) {
            assertTrue(set.description.isNotEmpty(), set.name)
            assertTrue(listOf("Section", "rotsys-sat", "paper").none { it in set.description }, "${set.name}: ${set.description}")
            val tags = set.properties.orEmpty().map { it.label.lowercase() }
            assertTrue(set.description.trimEnd('.').lowercase() !in tags, "${set.name}: ${set.description}")
        }
        // check needed (doc/CHECK_NEEDED.md): only the still open items
        assertEquals(listOf("avoiding"), Examples.groups.filter { it.checkNeeded }.map { it.id })
        assertEquals(
            setOf(
                "n11-noT5-HC-plus-star", "n11-hconvex-75-empty-triangles", "n12-hconvex-92-empty-triangles", "n20-hconvex-no-C6",
                "n15-hconvex-all-edges-crossed-sub", "n22-hconvex-all-edges-crossed-sub",
            ),
            Examples.sets.filter { it.checkNeeded }.map { it.name }.toSet(),
        )
    }

    /**
     * Labels: the paper's name (Pi_{5,1}^{oc}) or "n = k" / "n = k, <what tells it apart>", unique in
     * their group; the status line names them after their group (spec 2026-12-16, as ArrView).
     */
    @Test
    fun labelsAreAPapersNameOrNAndWhatTellsItApart() {
        for (g in Examples.groups) {
            val sets = Examples.inGroup(g)
            for (set in sets) assertTrue(
                set.label == "n = ${set.n}" || set.label.startsWith("n = ${set.n}, ") || set.label.startsWith("Pi_{"), set.label,
            )
            assertEquals(sets.size, sets.map { it.label }.toSet().size, g.id)
        }
        assertEquals(listOf("Pi_{5,1}^{oc}", "Pi_{5,2}^{oc}"), Examples.inGroup(Examples.group("convex-obstructions")).map { it.label })
        assertEquals("Empty triangles, unlucky", Examples.byName("n8-unlucky")!!.displayName)
        assertEquals("All drawings of small K_{n}", Examples.displayName("n6-all"))
        assertEquals("Pi_{6}^{oh}", Examples.displayName("n6-not-hconvex"))
        assertEquals("Perfect convex C_{n}", Examples.displayName(ExampleFamily.PERFECT_CONVEX.nameOf(7)))
        assertEquals("a-file", Examples.displayName("a-file"))
    }

    /** The stored properties are the computed ones, so the dialog can show and filter without computing. */
    @Test
    fun storedPropertiesAreRight() {
        for (set in Examples.sets) {
            if (set.size > 1) {
                assertNull(set.properties, set.name)
                continue
            }
            assertEquals(ExampleProperty.of(set.rotationSystem(0)), set.properties, set.name)
        }
        // the tags hold for every n (C_4 is also generalized twisted), exactly so from n = 5 on
        for (f in ExampleFamily.entries) for (n in 4..9) {
            val computed = ExampleProperty.of(f.generate(n))
            assertTrue(computed.containsAll(f.properties), "${f.id} n=$n")
            if (n >= 5) assertEquals(f.properties, computed, "${f.id} n=$n")
        }
        // the obstructions are what their group says
        for (name in listOf("n5-not-convex-1", "n5-not-convex-2")) assertTrue(ExampleProperty.CONVEX !in Examples.byName(name)!!.properties!!)
        assertEquals(setOf(ExampleProperty.CONVEX), Examples.byName("n6-not-hconvex")!!.properties)
    }

    @Test
    fun membersWithAProperty() {
        val n5 = Examples.byName("n5-all")!!
        val convex = n5.membersWith(setOf(ExampleProperty.CONVEX))
        assertEquals((0 until 5).filter { n5.rotationSystem(it).isConvex }, convex)
        assertTrue(convex.isNotEmpty() && convex.size < 5)
    }

    @Test
    fun claimsOfTheSatExamples() {
        for (n in 11..21) {
            val r = rs("n$n-hconvex-all-edges-crossed")
            assertTrue(r.isDrawable && r.isHConvex, "n$n")
            val crossed = r.crossings().flatMap { listOf(it.e, it.f) }.toSet()
            assertEquals(n * (n - 1) / 2, crossed.size, "n$n: every edge crossed")
        }
        assertTrue(rs("n16-hconvex-no-4-crossing-family").isHConvex)
        assertTrue(rs("n21-hconvex-no-C6").isHConvex)
        assertTrue(rs("n20-hconvex-no-C6").isHConvex)
        assertTrue(rs("n12-gtwisted-no-T8").isGeneralizedTwisted)
    }

    @Test
    fun convexityExamples() {
        for (name in listOf("n5-not-convex-1", "n5-not-convex-2")) {
            assertNull(rs(name).obstruction(), name)
            assertFalse(rs(name).isConvex, name)
        }
        assertTrue(rs("n6-not-hconvex").isConvex)
        assertFalse(rs("n6-not-hconvex").isHConvex)
    }

    @Test
    fun families() {
        for (f in ExampleFamily.entries) for (n in f.minN..f.maxN) {
            val r = f.generate(n)
            assertEquals(n, r.n)
            assertTrue(r.isDrawable, "${f.id} n=$n")
            assertTrue(crossingMaximal(n, r.crossings().size), "${f.id} n=$n")
        }
        for (n in 4..9) {
            assertTrue(ExampleFamily.PERFECT_CONVEX.generate(n).isHConvex, "C_$n")
            assertTrue(ExampleFamily.PERFECT_TWISTED.generate(n).isGeneralizedTwisted, "T_$n")
        }
    }
}
