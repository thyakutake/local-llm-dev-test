package register

data class Edge(val source:Int, val target:Int, val mode:String?=null)
data class PathResult(val ids:List<Int>, val mode:String?, val cycle:Boolean)

fun trace(start:Int, edges:List<Edge>):List<PathResult> {
    val result = mutableListOf<PathResult>()
    val edgeMap = edges.groupBy { it.source }

    fun dfs(currentPath: List<Int>, visited: Set<Int>) {
        val currentId = currentPath.last()
        val currentEdges = edgeMap[currentId] ?: emptyList()

        for (edge in currentEdges) {
            val nextId = edge.target
            val newPath = currentPath + nextId

            if (nextId in visited) {
                // 経路内で再訪した場合
                result.add(PathResult(newPath, edge.mode, true))
            } else {
                // 新しいノードを追加
                result.add(PathResult(newPath, edge.mode, false))
                dfs(newPath, visited + nextId)
            }
        }
    }

    // 初期状態のパスを追加
    val initialEdges = edgeMap[start] ?: emptyList()
    for (edge in initialEdges) {
        val newPath = listOf(start, edge.target)
        if (newPath.size > 1) {
            // 自己ループの場合、最初の到達でもサイクルフラグをtrueにする
            val isCycle = newPath.contains(edge.target) && newPath.size > 2
            result.add(PathResult(newPath, edge.mode, isCycle))
            dfs(newPath, setOf(start, edge.target))
        }
    }

    return result
}