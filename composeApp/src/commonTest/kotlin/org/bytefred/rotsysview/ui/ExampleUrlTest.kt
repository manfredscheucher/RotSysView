package org.bytefred.rotsysview.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ExampleUrlTest {
    private fun numbered(name: String, number: String) = ExampleUrl(name, mapOf(NUMBER_PARAM to number))

    @Test
    fun parse() {
        assertEquals(numbered("n6-all", "12"), parseExampleUrl("?example=n6-all&number=12"))
        assertEquals(ExampleUrl("n8-unlucky"), parseExampleUrl("?example=n8-unlucky"))
        assertEquals(numbered("n6-all", "12"), parseExampleUrl("?x=1&number=12&example=n6-all"))
        assertEquals(ExampleUrl("perfect-convex", mapOf("n" to "7")), parseExampleUrl("?example=perfect-convex&n=7&lang=de"))
        // as written, also if it is no number; the first of a parameter given twice
        assertEquals(numbered("n6-all", "abc"), parseExampleUrl("?example=n6-all&number=abc&number=3"))
        assertEquals(ExampleUrl("a b/ä"), parseExampleUrl("?example=a+b%2F%C3%A4"))
        assertNull(parseExampleUrl(""))
        assertNull(parseExampleUrl("?example="))
        assertNull(parseExampleUrl("?"))
        assertNull(parseExampleUrl("?number=3&x"))
    }

    @Test
    fun format() {
        assertEquals("?example=n6-all&number=12", withExampleUrl("", numbered("n6-all", "12")))
        assertEquals("?example=n8-unlucky", withExampleUrl("?example=n6-all&number=12", ExampleUrl("n8-unlucky")))
        assertEquals("?example=perfect-twisted&n=9", withExampleUrl("?example=n6-all&number=12", ExampleUrl("perfect-twisted", mapOf("n" to "9"))))
        assertEquals("", withExampleUrl("?example=perfect-twisted&n=9", null))
        assertEquals("", withExampleUrl("", null))
        // other parameters stay, as written and in their order
        assertEquals("?x=1&flag&y=a%20b&example=n5-all&number=2", withExampleUrl("?x=1&example=n4-all&flag&number=1&y=a%20b", numbered("n5-all", "2")))
        assertEquals("?x=1", withExampleUrl("?x=1&example=n4-all", null))
        assertEquals("?example=a%20b%2F%C3%A4", withExampleUrl("", ExampleUrl("a b/ä")))
    }

    @Test
    fun roundTrip() {
        for (url in listOf(numbered("n6-all", "12"), ExampleUrl("perfect-convex", mapOf("n" to "7")), numbered("x&y=z", "1 2"))) {
            assertEquals(url, parseExampleUrl(withExampleUrl("?keep=1", url)))
        }
    }
}
