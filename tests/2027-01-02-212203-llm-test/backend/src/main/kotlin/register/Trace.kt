package register

data class Edge(val source: Int, val target: Int, val mode: String? = null)
data class PathResult(val ids: List<Int>, val mode: String?, val cycle: Boolean)

fun trace(start: Int, edges: List<Edge>): List<PathResult> {
    val edgeMap = edges.groupBy { it.source }.mapValues { it.value.toMutableList() }
    val results = mutableListOf<PathResult>()
    val visited = mutableSetOf<Int>()

    fun dfs(currentPath: List<Int>, currentMode: String?) {
        val currentId = currentPath.last()

        // Check for cycle
        if (currentId in visited) {
            results.add(PathResult(currentPath, currentMode, true))
            return
        }

        // Mark as visited
        visited.add(currentId)

        // Get outgoing edges
        val outgoingEdges = edgeMap[currentId] ?: emptyList()

        for (edge in outgoingEdges) {
            val newPath = currentPath + edge.target
            val newMode = edge.mode

            // Add result for this step
            results.add(PathResult(newPath, newMode, false))

            // Continue DFS if not cycle
            if (edge.target != currentId) {
                dfs(newPath, newMode)
            }
        }

        // Unmark as visited for backtracking
        visited.remove(currentId)
    }

    // Start DFS from start node
    val initialEdges = edgeMap[start] ?: emptyList()
    for (edge in initialEdges) {
        val path = listOf(start, edge.target)
        val mode = edge.mode

        // Add result for this step
        results.add(PathResult(path, mode, false))

        // Continue DFS if not self-referencing
        if (edge.target != start) {
            dfs(path, mode)
        } else {
            // For self-referencing edges, we still need to add the cycle result
            // But we don't continue DFS
            results.add(PathResult(path, mode, true))
        }
    }

    return results
}