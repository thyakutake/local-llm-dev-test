package register

data class Edge(val source:Int, val target:Int, val mode:String?=null)
data class PathResult(val ids:List<Int>, val mode:String?, val cycle:Boolean)
fun trace(start:Int, edges:List<Edge>):List<PathResult> {
    val edgeMap = edges.groupBy { it.source }
    val results = mutableListOf<PathResult>()

    fun dfs(currentPath: List<Int>, currentMode: String?) {
        val currentId = currentPath.last()
        val currentEdges = edgeMap[currentId] ?: emptyList()

        for (edge in currentEdges) {
            // 循環チェック: 現在のパスに既に含まれている場合のみ循環と判断
            if (currentPath.contains(edge.target)) {
                // 起点から直接循環する場合は、最初の1辺で探索を終了
                if (currentPath.size == 1 && currentPath[0] == edge.target) {
                    results.add(PathResult(currentPath + edge.target, edge.mode, true))
                }
                continue
            }

            val newPath = currentPath + edge.target
            results.add(PathResult(newPath, edge.mode, false))
            dfs(newPath, edge.mode)
        }
    }

    // 起点から出る辺を探索
    val startEdges = edgeMap[start] ?: emptyList()
    for (edge in startEdges) {
        val path = listOf(start, edge.target)

        // 循環チェック: 起点から直接循環する場合
        if (path.indexOf(edge.target) != path.lastIndexOf(edge.target)) {
            results.add(PathResult(path, edge.mode, true))
        } else {
            results.add(PathResult(path, edge.mode, false))
            dfs(path, edge.mode)
        }
    }

    // 結果を返す前に、起点単体のパスは除外する
    return results.filter { it.ids.size > 1 }
}