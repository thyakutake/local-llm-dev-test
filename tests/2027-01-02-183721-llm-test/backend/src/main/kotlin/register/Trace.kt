package register

data class Edge(val source:Int, val target:Int, val mode:String?=null)
data class PathResult(val ids:List<Int>, val mode:String?, val cycle:Boolean)
fun trace(start:Int, edges:List<Edge>):List<PathResult> {
    val edgeMap = edges.groupBy { it.source }
    val results = mutableListOf<PathResult>()
    val visited = mutableSetOf<Int>()

    fun dfs(currentPath: List<Int>, currentMode: String?) {
        val currentId = currentPath.last()
        if (visited.contains(currentId)) {
            // 既に訪問済みのノードに到達した場合、循環と判断
            results.add(PathResult(currentPath, currentMode, true))
            return
        }

        visited.add(currentId)
        val currentEdges = edgeMap[currentId] ?: emptyList()

        for (edge in currentEdges) {
            val newPath = currentPath + edge.target
            // 循環が発見された場合、そのパスは追加しない
            if (newPath.contains(edge.target)) {
                results.add(PathResult(newPath, edge.mode, true))
            } else {
                results.add(PathResult(newPath, edge.mode, false))
                dfs(newPath, edge.mode)
            }
        }

        visited.remove(currentId)
    }

    // 起点から出る辺を探索
    val startEdges = edgeMap[start] ?: emptyList()
    for (edge in startEdges) {
        val path = listOf(start, edge.target)
        // 循環が発見された場合、そのパスは追加しない
        if (path.contains(edge.target)) {
            results.add(PathResult(path, edge.mode, true))
        } else {
            results.add(PathResult(path, edge.mode, false))
            dfs(path, edge.mode)
        }
    }

    // 結果を返す前に、起点単体のパスは除外する
    return results.filter { it.ids.size > 1 }
}