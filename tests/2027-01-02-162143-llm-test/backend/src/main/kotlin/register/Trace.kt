package register

data class Edge(val source:Int, val target:Int, val mode:String?=null)
data class PathResult(val ids:List<Int>, val mode:String?, val cycle:Boolean)

fun trace(start:Int, edges:List<Edge>):List<PathResult> {
    val result = mutableListOf<PathResult>()
    val edgeMap = mutableMapOf<Int, List<Edge>>()

    // すべての辺をsourceごとに分類
    for (edge in edges) {
        edgeMap[edge.source] = edgeMap.getOrDefault(edge.source, emptyList()) + edge
    }

    // 探索用スタック (現在のパス, 現在のパスの最後のノード, 訪問済みノード)
    val stack = mutableListOf<Pair<Pair<List<Int>, Int>, Set<Int>>>()

    // 初期状態をスタックに追加
    if (edgeMap.containsKey(start)) {
        for (edge in edgeMap[start]!!) {
            val path = listOf(start, edge.target)
            stack.add(Pair(Pair(path, edge.target), setOf(start)))

            // 経路の途中を結果に追加
            result.add(PathResult(path, edge.mode, false))
        }
    }

    // DFSで探索
    while (stack.isNotEmpty()) {
        val (currentPath, currentNode) = stack.last().first
        val visited = stack.last().second
        stack.removeAt(stack.size - 1)

        // 現在のノードから出る辺を取得
        val outgoingEdges = edgeMap.getOrDefault(currentNode, emptyList())

        for (edge in outgoingEdges) {
            val nextNode = edge.target

            // 経路内での循環チェック
            if (currentPath.contains(nextNode)) {
                // 循環が見つかった場合
                val cyclePath = currentPath + nextNode
                result.add(PathResult(cyclePath, edge.mode, true))
                continue
            }

            // 自己ループ（startからstartへの辺）の特別処理
            if (start == nextNode && currentNode == start) {
                // 自己ループの場合は最初の辺で循環と判定し、探索を終了
                val cyclePath = currentPath + nextNode
                result.add(PathResult(cyclePath, edge.mode, true))
                continue
            }

            // 新しいパスを構築
            val newPath = currentPath + nextNode
            val newVisited = visited + currentNode

            // 経路の途中を結果に追加
            result.add(PathResult(newPath, edge.mode, false))

            // 次の探索のためにスタックに追加
            stack.add(Pair(Pair(newPath, nextNode), newVisited))
        }
    }

    return result
}