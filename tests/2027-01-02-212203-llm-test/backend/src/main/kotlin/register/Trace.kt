package register

data class Edge(val source:Int, val target:Int, val mode:String?=null)
data class PathResult(val ids:List<Int>, val mode:String?, val cycle:Boolean)
fun trace(start:Int, edges:List<Edge>):List<PathResult> {
    val result = mutableListOf<PathResult>()
    val edgeMap = mutableMapOf<Int, MutableList<Edge>>()

    for (edge in edges) {
        edgeMap.getOrPut(edge.source) { mutableListOf() }.add(edge)
    }

    fun dfs(currentPath:List<Int>, visited:Set<Int>) {
        val currentId = currentPath.last()
        val outgoingEdges = edgeMap[currentId] ?: emptyList()

        for (edge in outgoingEdges) {
            val nextId = edge.target
            val newPath = currentPath + nextId

            if (nextId in visited) {
                // Found a cycle
                result.add(PathResult(newPath, edge.mode, true))
                continue
            }

            result.add(PathResult(newPath, edge.mode, false))
            dfs(newPath, visited + nextId)
        }
    }

    // Start DFS from the start node
    val startEdges = edgeMap[start] ?: emptyList()
    for (edge in startEdges) {
        val newPath = listOf(start, edge.target)
        if (edge.target == start) {
            // Direct cycle
            result.add(PathResult(newPath, edge.mode, true))
        } else {
            result.add(PathResult(newPath, edge.mode, false))
            dfs(newPath, setOf(start, edge.target))
        }
    }

    return result
}