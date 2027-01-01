package register

data class Edge(val source:Int,val target:Int,val mode:String?=null)
data class PathResult(val ids:List<Int>,val mode:String?,val cycle:Boolean)
fun trace(start:Int, edges:List<Edge>):List<PathResult> {
    val result = mutableListOf<PathResult>()
    val edgeMap = edges.groupBy { it.source }

    fun dfs(current:Int, path:List<Int>, visited:MutableSet<Int>, isCycle:Boolean, currentMode:String?) {
        if (current in visited) {
            // 経路内で再訪問があればサイクルと判定
            result.add(PathResult(path + current, currentMode, true))
            return
        }

        val nextEdges = edgeMap[current] ?: emptyList()
        if (nextEdges.isEmpty()) {
            // 終端ノード
            result.add(PathResult(path + current, currentMode, isCycle))
            return
        }

        val newVisited = visited.toMutableSet()
        newVisited.add(current)
        for (edge in nextEdges) {
            val newMode = if (currentMode == null) edge.mode else (currentMode + "," + (edge.mode ?: ""))
            dfs(edge.target, path + current, newVisited, isCycle || edge.mode != null, newMode)
        }
    }

    // startノード自身を経路の開始点として扱う
    val startEdges = edges.filter { it.source == start }
    if (startEdges.isEmpty()) {
        // startノードから出るエッジがない場合、startノード単体のパスを追加
        result.add(PathResult(listOf(start), null, false))
    } else {
        for (edge in startEdges) {
            dfs(edge.target, listOf(start), mutableSetOf(), edge.mode != null, edge.mode)
        }
    }

    return result
}