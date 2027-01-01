package register

import kotlin.test.*

class TraceTest {
    @Test fun cycleAndBranch() {
        val paths = trace(1, listOf(Edge(1,2), Edge(2,1), Edge(2,3,"read")))
        assertTrue(paths.any { it.ids == listOf(1,2,1) && it.cycle })
        assertTrue(paths.any { it.ids == listOf(1,2,3) && it.mode == "read" })
    }

    @Test fun selfReference() {
        assertTrue(trace(1, listOf(Edge(1,1))).single().cycle)
    }

    @Test fun convergence() {
        val paths = trace(1, listOf(Edge(1,2), Edge(1,3), Edge(2,4), Edge(3,4)))
        assertEquals(2, paths.count { it.ids.last() == 4 })
        assertFalse(paths.any { it.cycle })
    }

    @Test fun intermediateDependencies() {
        val paths = trace(1, listOf(Edge(1,2), Edge(2,3), Edge(3,4,"write")))
        assertTrue(paths.any { it.ids == listOf(1,2) })
        assertTrue(paths.any { it.ids == listOf(1,2,3) })
        assertTrue(paths.any { it.ids == listOf(1,2,3,4) && it.mode == "write" })
    }
}
