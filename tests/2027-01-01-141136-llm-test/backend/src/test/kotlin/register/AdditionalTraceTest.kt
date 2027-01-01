package register

import kotlin.test.*

class AdditionalTraceTest {
    @Test
    fun multiLevelCycleBranching() {
        // Test multiple levels of cycles and branching
        val paths = trace(1, listOf(
            Edge(1, 2),
            Edge(2, 3),
            Edge(3, 4),
            Edge(4, 2), // creates cycle: 2->3->4->2
            Edge(2, 5),
            Edge(5, 6, "read"),
            Edge(1, 7),
            Edge(7, 8, "write")
        ))

        // Should return paths that start from 1 and reach vertices reachable from 1
        val reachableVertices = paths.flatMap { it.ids }.toSet()
        assertTrue(reachableVertices.contains(1))
        assertTrue(reachableVertices.contains(2))
        assertTrue(reachableVertices.contains(3))
        assertTrue(reachableVertices.contains(4))
        assertTrue(reachableVertices.contains(5))
        assertTrue(reachableVertices.contains(6))
        assertTrue(reachableVertices.contains(7))
        assertTrue(reachableVertices.contains(8))

        // Check for cycle detection
        val cycles = paths.filter { it.cycle }
        assertTrue(cycles.isNotEmpty())
        assertTrue(cycles.any { it.ids == listOf(1, 2, 3, 4, 2) })

        // Check for different modes on same table (different operations)
        val readPaths = paths.filter { it.mode == "read" }
        val writePaths = paths.filter { it.mode == "write" }
        assertTrue(readPaths.isNotEmpty())
        assertTrue(writePaths.isNotEmpty())
    }

    @Test
    fun independentPaths() {
        // Test independent paths that don't connect
        val paths = trace(1, listOf(
            Edge(1, 2),
            Edge(1, 3),
            Edge(2, 4, "read"),
            Edge(3, 5, "write")
        ))

        // Should return paths from start vertex 1 to all reachable vertices
        val pathIds = paths.map { it.ids }
        assertTrue(pathIds.contains(listOf(1, 2, 4)))
        assertTrue(pathIds.contains(listOf(1, 3, 5)))
        assertTrue(paths.any { it.mode == "read" })
        assertTrue(paths.any { it.mode == "write" })
    }

    @Test
    fun unrelatedVertices() {
        // Test vertices that are not connected to the start vertex
        val paths = trace(1, listOf(
            Edge(1, 2),
            Edge(2, 3),
            Edge(4, 5), // Unrelated to start vertex 1
            Edge(5, 6)
        ))

        // Should only return paths that reach vertices reachable from 1
        val reachableVertices = paths.flatMap { it.ids }.toSet()
        assertTrue(reachableVertices.contains(1))
        assertTrue(reachableVertices.contains(2))
        assertTrue(reachableVertices.contains(3))
        assertFalse(reachableVertices.contains(4))
        assertFalse(reachableVertices.contains(5))
        assertFalse(reachableVertices.contains(6))
    }

    @Test
    fun differentOperationsOnSameTable() {
        // Test different operations on the same table (different API calls)
        val paths = trace(1, listOf(
            Edge(1, 2),
            Edge(2, 3, "read"),
            Edge(2, 4, "write"),
            Edge(3, 5),
            Edge(4, 6)
        ))

        // Should have separate paths for different operations
        val readPath = paths.find { it.ids == listOf(1, 2, 3) && it.mode == "read" }
        val writePath = paths.find { it.ids == listOf(1, 2, 4) && it.mode == "write" }

        assertNotNull(readPath)
        assertNotNull(writePath)

        // Both should reach the same table vertex (3 and 4 respectively) but with different modes
        assertTrue(paths.any { it.ids == listOf(1, 2) })
        assertTrue(paths.any { it.ids == listOf(1, 2, 3, 5) })
        assertTrue(paths.any { it.ids == listOf(1, 2, 4, 6) })
    }
}
