package register

data class Edge(val source: Int, val target: Int, val mode: String? = null)
data class PathResult(val ids: List<Int>, val mode: String?, val cycle: Boolean)

fun trace(start: Int, edges: List<Edge>): List<PathResult> {
    val result = mutableListOf<PathResult>()
    val edgeMap = edges.groupBy { it.source }

    fun dfs(current: Int, path: List<Int>, visited: Set<Int>, currentMode: String?) {
        val newPath = path + current

        // Check for cycle
        if (current in visited) {
            result.add(PathResult(newPath, currentMode, true))
            return
        }

        if (path.isNotEmpty()) {
            result.add(PathResult(newPath, currentMode, false))
        }
        val outgoingEdges = edgeMap[current].orEmpty()
        // Follow each edge
        for (edge in outgoingEdges) {
            val newVisited = visited + current
            dfs(edge.target, newPath, newVisited, edge.mode)
        }
    }

    dfs(start, emptyList(), emptySet(), null)
    return result
}
