package register

fun loadEdges(connection: java.sql.Connection): List<Edge> {
    val edges = mutableListOf<Edge>()
    val query = "SELECT source_id, target_id, access_mode FROM dependencies"

    connection.prepareStatement(query).use { statement ->
        statement.executeQuery().use { resultSet ->
            while (resultSet.next()) {
                val source = resultSet.getInt("source_id")
                val target = resultSet.getInt("target_id")
                val mode = resultSet.getString("access_mode")
                edges.add(Edge(source, target, mode))
            }
        }
    }

    return edges
}
