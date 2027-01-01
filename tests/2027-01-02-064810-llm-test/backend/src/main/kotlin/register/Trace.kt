package register

data class Edge(val source:Int,val target:Int,val mode:String?=null)
data class PathResult(val ids:List<Int>,val mode:String?,val cycle:Boolean)
fun trace(start:Int, edges:List<Edge>):List<PathResult> {
    val result = mutableListOf<PathResult>()
    val edgeMap = edges.groupBy { it.source }

    fun dfs(current:Int, path:List<Int>, visited:MutableSet<Int>, isCycle:Boolean) {
        if (current in visited) {
            // 経路内で再訪問があればサイクルと判定
            result.add(PathResult(path + current, null, true))
            return
        }

        val nextEdges = edgeMap[current] ?: emptyList()
        if (nextEdges.isEmpty()) {
            // 終端ノード
            result.add(PathResult(path + current, null, isCycle))
            return
        }

        visited.add(current)
        for (edge in nextEdges) {
            dfs(edge.target, path + current, visited.toMutableSet(), isCycle || edge.mode != null)
        }
    }

    // 各エッジのsourceから始まる経路を探索
    val startEdges = edges.filter { it.source == start }
    for (edge in startEdges) {
        dfs(edge.target, listOf(start), mutableSetOf(), edge.mode != null)
    }

    return result
}