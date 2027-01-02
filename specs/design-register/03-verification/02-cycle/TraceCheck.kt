package register

private fun verify(start: Int, edges: List<Edge>, expected: Set<PathResult>) {
    val actual = trace(start, edges)
    println("start=$start edges=$edges expected=$expected actual=$actual")
    check(actual.size == expected.size && actual.toSet() == expected) {
        "start=$start edges=$edges expected=$expected actual=$actual"
    }
}

fun main(args: Array<String>) {
    when (args.single()) {
        "DR-010" -> {
            verify(1, listOf(Edge(1,2), Edge(2,3), Edge(3,4,"read")), setOf(
                PathResult(listOf(1,2),null,false),
                PathResult(listOf(1,2,3),null,false),
                PathResult(listOf(1,2,3,4),"read",false)))
            verify(7, emptyList(), emptySet())
        }
        "DR-011" -> {
            val edges = listOf(Edge(1,5), Edge(5,4,"both"))
            verify(5, edges, setOf(PathResult(listOf(5,4),"both",false)))
            verify(1, edges, setOf(PathResult(listOf(1,5),null,false),
                PathResult(listOf(1,5,4),"both",false)))
            verify(1, listOf(Edge(1,2),Edge(1,3),Edge(2,4,"read"),Edge(3,4,"write")), setOf(
                PathResult(listOf(1,2),null,false),PathResult(listOf(1,3),null,false),
                PathResult(listOf(1,2,4),"read",false),PathResult(listOf(1,3,4),"write",false)))
        }
        "DR-018" -> {
            verify(1, listOf(Edge(1,1)), setOf(PathResult(listOf(1,1),null,true)))
            verify(1, listOf(Edge(1,2),Edge(2,6),Edge(6,2),Edge(6,4,"read")), setOf(
                PathResult(listOf(1,2),null,false),PathResult(listOf(1,2,6),null,false),
                PathResult(listOf(1,2,6,2),null,true),PathResult(listOf(1,2,6,4),"read",false)))
        }
        else -> error("Unknown criterion")
    }
}
