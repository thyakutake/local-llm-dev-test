package register

data class Edge(val source:Int, val target:Int, val mode:String?=null)
data class PathResult(val ids:List<Int>, val mode:String?, val cycle:Boolean)

fun trace(start:Int, edges:List<Edge>):List<PathResult> {
    if (edges.isEmpty()) return emptyList()

    val edgeMap = edges.groupBy { it.source }
    val results = mutableListOf<PathResult>()
    val visited = mutableSetOf<Int>()

    fun dfs(currentPath: List<Int>, currentMode: String?) {
        val currentNode = currentPath.last()

        // Check for cycle
        if (currentPath.size > 1 && visited.contains(currentNode)) {
            results.add(PathResult(currentPath, currentMode, true))
            return
        }

        visited.add(currentNode)

        val outgoingEdges = edgeMap[currentNode] ?: emptyList()

        for (edge in outgoingEdges) {
            val newPath = currentPath + edge.target
            results.add(PathResult(newPath, edge.mode, false))
            dfs(newPath, edge.mode)
        }

        visited.remove(currentNode)
    }

    // Start DFS from each node that can be reached from start
    val startEdges = edgeMap[start] ?: emptyList()
    for (edge in startEdges) {
        val path = listOf(start, edge.target)
        results.add(PathResult(path, edge.mode, false))
        dfs(path, edge.mode)
    }

    return results
}