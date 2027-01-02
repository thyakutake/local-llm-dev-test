package register

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import org.postgresql.ds.PGSimpleDataSource
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException
import java.util.*
import kotlin.collections.HashMap

data class Item(val id: Int, val kind: String, val name: String, val subdomain_id: Int, val document_url: String?)
data class Subdomain(val id: Int, val name: String)
data class Edge(val source: Int, val target: Int, val mode: String? = null)
data class Document(val kind: String, val url: String?)
data class Subdocument(val subdomain_id: Int, val kind: String, val url: String?)

val mapper = jacksonObjectMapper()
var dbUrl: String? = null
var dbUser: String? = null
var dbPassword: String? = null

fun getConnection(): Connection {
    val dataSource = PGSimpleDataSource()
    dataSource.setURL(dbUrl!!)
    dataSource.setUser(dbUser!!)
    dataSource.setPassword(dbPassword!!)
    return dataSource.getConnection()
}

fun getItems(conn: Connection): List<Item> {
    val stmt = conn.prepareStatement("SELECT id, kind, name, subdomain_id, document_url FROM items")
    val rs = stmt.executeQuery()
    val items = mutableListOf<Item>()
    while (rs.next()) {
        items.add(Item(
            rs.getInt("id"),
            rs.getString("kind"),
            rs.getString("name"),
            rs.getInt("subdomain_id"),
            rs.getString("document_url")
        ))
    }
    return items
}

fun getSubdomains(conn: Connection): List<Subdomain> {
    val stmt = conn.prepareStatement("SELECT id, name FROM subdomains")
    val rs = stmt.executeQuery()
    val subdomains = mutableListOf<Subdomain>()
    while (rs.next()) {
        subdomains.add(Subdomain(
            rs.getInt("id"),
            rs.getString("name")
        ))
    }
    return subdomains
}

fun getEdges(conn: Connection): List<Edge> {
    val stmt = conn.prepareStatement("SELECT source_id, target_id, access_mode FROM dependencies")
    val rs = stmt.executeQuery()
    val edges = mutableListOf<Edge>()
    while (rs.next()) {
        edges.add(Edge(
            rs.getInt("source_id"),
            rs.getInt("target_id"),
            rs.getString("access_mode")
        ))
    }
    return edges
}

fun getDomainDocuments(conn: Connection): List<Document> {
    val stmt = conn.prepareStatement("SELECT id, name, description FROM domains")
    val rs = stmt.executeQuery()
    val documents = mutableListOf<Document>()
    while (rs.next()) {
        documents.add(Document(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("description")
        ))
    }
    return documents
}

fun getDomainSubdomains(conn: Connection, domainId: Int): List<Subdomain> {
    val stmt = conn.prepareStatement("SELECT id, name FROM subdomains WHERE domain_id = ?")
    stmt.setInt(1, domainId)
    val rs = stmt.executeQuery()
    val subdomains = mutableListOf<Subdomain>()
    while (rs.next()) {
        subdomains.add(Subdomain(
            rs.getInt("id"),
            rs.getString("name")
        ))
    }
    return subdomains
}

fun getSubdomainDocuments(conn: Connection, subdomainId: Int): List<Document> {
    val stmt = conn.prepareStatement("SELECT id, name, description FROM documents WHERE subdomain_id = ?")
    stmt.setInt(1, subdomainId)
    val rs = stmt.executeQuery()
    val documents = mutableListOf<Document>()
    while (rs.next()) {
        documents.add(Document(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("description")
        ))
    }
    return documents
}

fun getSubdomainEdges(conn: Connection, subdomainId: Int): List<Edge> {
    val stmt = conn.prepareStatement(
        "SELECT d.source_id, d.target_id, d.access_mode FROM dependencies d JOIN documents doc ON d.source_id = doc.id WHERE doc.subdomain_id = ?"
    )
    stmt.setInt(1, subdomainId)
    val rs = stmt.executeQuery()
    val edges = mutableListOf<Edge>()
    while (rs.next()) {
        edges.add(Edge(
            rs.getInt("source_id"),
            rs.getInt("target_id"),
            rs.getString("access_mode")
        ))
    }
    return edges
}

fun handleGetRegister(conn: Connection): Map<String, Any> {
    val domains = getDomainDocuments(conn)
    val subdomains = getDomainSubdomains(conn, 1) // Default to first domain
    val documents = getSubdomainDocuments(conn, 1) // Default to first subdomain
    val edges = getSubdomainEdges(conn, 1) // Default to first subdomain

    return mapOf(
        "domains" to domains,
        "subdomains" to subdomains,
        "documents" to documents,
        "edges" to edges
    )
}

fun handlePostRegister(conn: Connection, payload: Map<String, Any>): Map<String, Any> {
    val source = payload["source"] as Int
    val target = payload["target"] as Int
    val mode = payload["mode"] as String

    // Validate access mode
    if (mode != "read" && mode != "write" && mode != "both") {
        throw IllegalArgumentException("入力不正")
    }

    // Check if source and target exist
    val sourceStmt = conn.prepareStatement("SELECT id FROM documents WHERE id = ?")
    sourceStmt.setInt(1, source)
    val sourceRs = sourceStmt.executeQuery()
    if (!sourceRs.next()) {
        throw IllegalArgumentException("入力不正")
    }

    val targetStmt = conn.prepareStatement("SELECT id FROM documents WHERE id = ?")
    targetStmt.setInt(1, target)
    val targetRs = targetStmt.executeQuery()
    if (!targetRs.next()) {
        throw IllegalArgumentException("入力不正")
    }

    // Check for existing items
    val checkStmt = conn.prepareStatement(
        "SELECT source_id, target_id FROM dependencies WHERE source_id = ? AND target_id = ?"
    )
    checkStmt.setInt(1, source)
    checkStmt.setInt(2, target)
    val checkRs = checkStmt.executeQuery()

    if (checkRs.next()) {
        // Update existing edge
        val updateStmt = conn.prepareStatement(
            "UPDATE dependencies SET access_mode = ? WHERE source_id = ? AND target_id = ?"
        )
        updateStmt.setString(1, mode)
        updateStmt.setInt(2, source)
        updateStmt.setInt(3, target)
        updateStmt.executeUpdate()
    } else {
        // Insert new edge
        val insertStmt = conn.prepareStatement(
            "INSERT INTO dependencies (source_id, target_id, access_mode) VALUES (?, ?, ?)"
        )
        insertStmt.setInt(1, source)
        insertStmt.setInt(2, target)
        insertStmt.setString(3, mode)
        insertStmt.executeUpdate()
    }

    return mapOf("status" to "success")
}

fun main() {
    val mapper = jacksonObjectMapper()

    val server = java.net.ServerSocket(8080)
    println("Server started on port 8080")

    while (true) {
        val socket = server.accept()
        Thread {
            try {
                val conn = getConnection()
                val reader = socket.getInputStream().bufferedReader()
                val requestLine = reader.readLine()
                val requestParts = requestLine.split(" ")
                val method = requestParts[0]
                val path = requestParts[1]

                val response = when {
                    method == "GET" && path == "/api/register" -> {
                        handleGetRegister(conn)
                    }

                    method == "POST" && path == "/api/register" -> {
                        val requestBody = reader.readText()
                        val payload: Map<String, Any> = mapper.readValue(requestBody)
                        handlePostRegister(conn, payload)
                    }

                    method == "GET" && path.startsWith("/api/dependencies/") -> {
                        val id = path.split("/")[4].toInt()
                        val edges = getEdges(conn)
                        mapOf("edges" to edges)
                    }

                    else -> {
                        mapOf("error" to "Not Found")
                    }
                }

                val responseBody = mapper.writeValueAsString(response)
                val responseHeaders = "HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: ${responseBody.length}\r\n\r\n"
                socket.getOutputStream().write(responseHeaders.toByteArray())
                socket.getOutputStream().write(responseBody.toByteArray())
                conn.close()
            } catch (e: Exception) {
                try {
                    val errorResponse = mapOf("error" to e.message)
                    val responseBody = mapper.writeValueAsString(errorResponse)
                    val responseHeaders = if (e.message == "名称重複" || e.message == "参照制約") {
                        "HTTP/1.1 409 Conflict\r\nContent-Type: application/json\r\nContent-Length: ${responseBody.length}\r\n\r\n"
                    } else {
                        "HTTP/1.1 400 Bad Request\r\nContent-Type: application/json\r\nContent-Length: ${responseBody.length}\r\n\r\n"
                    }
                    socket.getOutputStream().write(responseHeaders.toByteArray())
                    socket.getOutputStream().write(responseBody.toByteArray())
                } catch (e2: Exception) {
                    // Ignore
                }
            }
            socket.close()
        }.start()
    }
}
    }
    return subdomains
}

fun getEdges(conn: Connection): List<Edge> {
    val stmt = conn.prepareStatement("SELECT source_id, target_id, access_mode FROM dependencies")
    val rs = stmt.executeQuery()
    val edges = mutableListOf<Edge>()
    while (rs.next()) {
        edges.add(Edge(
            rs.getInt("source_id"),
            rs.getInt("target_id"),
            rs.getString("access_mode")
        ))
    }
    return edges
}

fun getDomainDocuments(conn: Connection): List<Document> {
    val stmt = conn.prepareStatement("SELECT kind, url FROM domain_documents")
    val rs = stmt.executeQuery()
    val documents = mutableListOf<Document>()
    while (rs.next()) {
        documents.add(Document(
            rs.getString("kind"),
            rs.getString("url")
        ))
    }
    return documents
}

fun getSubdomainDocuments(conn: Connection): List<Subdocument> {
    val stmt = conn.prepareStatement("SELECT subdomain_id, kind, url FROM subdomain_documents")
    val rs = stmt.executeQuery()
    val documents = mutableListOf<Subdocument>()
    while (rs.next()) {
        documents.add(Subdocument(
            rs.getInt("subdomain_id"),
            rs.getString("kind"),
            rs.getString("url")
        ))
    }
    return documents
}

fun getAllData(conn: Connection): Map<String, Any> {
    val items = getItems(conn)
    val subdomains = getSubdomains(conn)
    val edges = getEdges(conn)
    val documents = getDomainDocuments(conn)
    val subdocuments = getSubdomainDocuments(conn)

    return mapOf(
        "items" to items,
        "subdomains" to subdomains,
        "edges" to edges,
        "documents" to documents,
        "subdocuments" to subdocuments,
        "domainKinds" to listOf("brief", "overview", "specification"),
        "subdomainKinds" to listOf(
            "screen", "batch", "api", "table",
            "overview", "flow", "requirement", "design",
            "transition", "list", "dataflow", "batchlist"
        )
    )
}

fun trace(startId: Int, edges: List<Edge>): List<Map<String, Any>> {
    val result = mutableListOf<Map<String, Any>>()
    val edgeMap = mutableMapOf<Int, MutableList<Edge>>()

    for (edge in edges) {
        edgeMap.getOrPut(edge.source) { mutableListOf() }.add(edge)
    }

    fun dfs(currentPath: List<Int>, visited: Set<Int>) {
        val currentId = currentPath.last()
        val outgoingEdges = edgeMap[currentId] ?: emptyList()

        for (edge in outgoingEdges) {
            val nextId = edge.target
            val newPath = currentPath + nextId

            if (nextId in visited) {
                // Found a cycle
                result.add(mapOf(
                    "ids" to newPath,
                    "mode" to edge.mode,
                    "cycle" to true
                ))
                continue
            }

            result.add(mapOf(
                "ids" to newPath,
                "mode" to edge.mode,
                "cycle" to false
            ))
            dfs(newPath, visited + nextId)
        }
    }

    // Start DFS from the start node
    val startEdges = edgeMap[startId] ?: emptyList()
    for (edge in startEdges) {
        val newPath = listOf(startId, edge.target)
        if (edge.target == startId) {
            // Direct cycle
            result.add(mapOf(
                "ids" to newPath,
                "mode" to edge.mode,
                "cycle" to true
            ))
        } else {
            result.add(mapOf(
                "ids" to newPath,
                "mode" to edge.mode,
                "cycle" to false
            ))
            dfs(newPath, setOf(startId, edge.target))
        }
    }

    return result
}

fun handleGetRegister(conn: Connection): Map<String, Any> {
    val data = getAllData(conn)
    return data
}

fun handlePostRegister(conn: Connection, payload: Map<String, Any>): Map<String, Any> {
    val action = payload["action"] as? String

    when (action) {
        "item" -> {
            val id = payload["id"] as? Int
            val kind = payload["kind"] as? String
            val name = payload["name"] as? String
            val subdomain = payload["subdomain"] as? Int
            val url = payload["url"] as? String

            if (kind == null || name == null || subdomain == null) {
                throw IllegalArgumentException("入力不正")
            }

            // Check for duplicate name in the same kind and subdomain
            val checkStmt = conn.prepareStatement(
                "SELECT id FROM items WHERE kind = ? AND name = ? AND subdomain_id = ?"
            )
            checkStmt.setString(1, kind)
            checkStmt.setString(2, name)
            checkStmt.setInt(3, subdomain)
            val checkRs = checkStmt.executeQuery()

            if (checkRs.next()) {
                val existingId = checkRs.getInt("id")
                if (id != null && id != existingId) {
                    throw IllegalArgumentException("名称重複")
                }
            }

            if (id == null) {
                // Create new item
                val insertStmt = conn.prepareStatement(
                    "INSERT INTO items (kind, name, subdomain_id, document_url) VALUES (?, ?, ?, ?) RETURNING id"
                )
                insertStmt.setString(1, kind)
                insertStmt.setString(2, name)
                insertStmt.setInt(3, subdomain)
                insertStmt.setString(4, url)
                val rs = insertStmt.executeQuery()
                rs.next()
                val newId = rs.getInt("id")
                return mapOf("id" to newId)
            } else {
                // Update existing item
                val updateStmt = conn.prepareStatement(
                    "UPDATE items SET name = ?, subdomain_id = ?, document_url = ? WHERE id = ?"
                )
                updateStmt.setString(1, name)
                updateStmt.setInt(2, subdomain)
                updateStmt.setString(3, url)
                updateStmt.setInt(4, id)
                updateStmt.executeUpdate()
                return mapOf("id" to id)
            }
        }

        "document" -> {
            val kind = payload["kind"] as? String
            val subdomain = payload["subdomain"] as? Int
            val url = payload["url"] as? String

            if (kind == null) {
                throw IllegalArgumentException("入力不正")
            }

            if (subdomain == null) {
                // Domain document
                val stmt = conn.prepareStatement(
                    "INSERT INTO domain_documents (kind, url) VALUES (?, ?) ON CONFLICT (kind) DO UPDATE SET url = ?"
                )
                stmt.setString(1, kind)
                stmt.setString(2, url)
                stmt.setString(3, url)
                stmt.executeUpdate()
            } else {
                // Subdomain document
                val stmt = conn.prepareStatement(
                    "INSERT INTO subdomain_documents (subdomain_id, kind, url) VALUES (?, ?, ?) ON CONFLICT (subdomain_id, kind) DO UPDATE SET url = ?"
                )
                stmt.setInt(1, subdomain)
                stmt.setString(2, kind)
                stmt.setString(3, url)
                stmt.setString(4, url)
                stmt.executeUpdate()
            }
        }

        "edge" -> {
            val source = payload["source"] as? Int
            val target = payload["target"] as? Int
            val mode = payload["mode"] as? String

            if (source == null || target == null) {
                throw IllegalArgumentException("入力不正")
            }

            // Check if the source and target items exist
            val checkStmt = conn.prepareStatement(
                "SELECT id FROM items WHERE id IN (?, ?)"
            )
            checkStmt.setInt(1, source)
            checkStmt.setInt(2, target)
            val checkRs = checkStmt.executeQuery()

            val existingItems = mutableSetOf<Int>()
            while (checkRs.next()) {
                existingItems.add(checkRs.getInt("id"))
            }

            if (existingItems.size < 2) {
                throw IllegalArgumentException("入力不正")
            }

            // Insert or update edge
            val stmt = conn.prepareStatement(
                "INSERT INTO dependencies (source_id, target_id, access_mode) VALUES (?, ?, ?) ON CONFLICT (source_id, target_id) DO UPDATE SET access_mode = ?"
            )
            stmt.setInt(1, source)
            stmt.setInt(2, target)
            stmt.setString(3, mode)
            stmt.setString(4, mode)
            stmt.executeUpdate()
        }

        "unlink" -> {
            val source = payload["source"] as? Int
            val target = payload["target"] as? Int

            if (source == null || target == null) {
                throw IllegalArgumentException("入力不正")
            }

            // Delete edge
            val stmt = conn.prepareStatement(
                "DELETE FROM dependencies WHERE source_id = ? AND target_id = ?"
            )
            stmt.setInt(1, source)
            stmt.setInt(2, target)
            stmt.executeUpdate()
        }

        "deleteItem" -> {
            val id = payload["id"] as? Int

            if (id == null) {
                throw IllegalArgumentException("入力不正")
            }

            // Check if item has dependencies
            val checkStmt = conn.prepareStatement(
                "SELECT COUNT(*) FROM dependencies WHERE source_id = ? OR target_id = ?"
            )
            checkStmt.setInt(1, id)
            checkStmt.setInt(2, id)
            val checkRs = checkStmt.executeQuery()
            checkRs.next()
            val dependencyCount = checkRs.getInt(1)

            if (dependencyCount > 0) {
                throw IllegalArgumentException("参照制約")
            }

            // Delete item
            val stmt = conn.prepareStatement(
                "DELETE FROM items WHERE id = ?"
            )
            stmt.setInt(1, id)
            stmt.executeUpdate()
        }

        "deleteSubdomain" -> {
            val id = payload["id"] as? Int

            if (id == null) {
                throw IllegalArgumentException("入力不正")
            }

            // Check if subdomain has items
            val checkStmt = conn.prepareStatement(
                "SELECT COUNT(*) FROM items WHERE subdomain_id = ?"
            )
            checkStmt.setInt(1, id)
            val checkRs = checkStmt.executeQuery()
            checkRs.next()
            val itemCount = checkRs.getInt(1)

            if (itemCount > 0) {
                throw IllegalArgumentException("参照制約")
            }

            // Delete subdomain
            val stmt = conn.prepareStatement(
                "DELETE FROM subdomains WHERE id = ?"
            )
            stmt.setInt(1, id)
            stmt.executeUpdate()
        }

        else -> {
            throw IllegalArgumentException("未知のアクション")
        }
    }

    return getAllData(conn)
}

fun main(args: Array<String>) {
    dbUrl = System.getenv("JDBC_URL")
    dbUser = System.getenv("DB_USER")
    dbPassword = System.getenv("DB_PASSWORD")

    if (dbUrl == null || dbUser == null || dbPassword == null) {
        println("JDBC_URL, DB_USER, DB_PASSWORD environment variables must be set.")
        return
    }

    val server = java.net.ServerSocket(8080)
    println("Server started on port 8080")

    while (true) {
        val socket = server.accept()
        Thread {
            try {
                val conn = getConnection()
                val reader = socket.getInputStream().bufferedReader()
                val requestLine = reader.readLine()
                val requestParts = requestLine.split(" ")
                val method = requestParts[0]
                val path = requestParts[1]

                val response = when {
                    method == "GET" && path == "/api/register" -> {
                        handleGetRegister(conn)
                    }

                    method == "POST" && path == "/api/register" -> {
                        val requestBody = reader.readText()
                        val payload: Map<String, Any> = mapper.readValue(requestBody)
                        handlePostRegister(conn, payload)
                    }

                    method == "GET" && path.startsWith("/api/dependencies/") -> {
                        val id = path.split("/")[4].toInt()
                        val edges = getEdges(conn)
                        trace(id, edges)
                    }

                    else -> {
                        mapOf("error" to "Not Found")
                    }
                }

                val responseBody = mapper.writeValueAsString(response)
                val responseHeaders = "HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: ${responseBody.length}\r\n\r\n"
                socket.getOutputStream().write(responseHeaders.toByteArray())
                socket.getOutputStream().write(responseBody.toByteArray())
                conn.close()
            } catch (e: Exception) {
                try {
                    val errorResponse = mapOf("error" to e.message)
                    val responseBody = mapper.writeValueAsString(errorResponse)
                    val responseHeaders = if (e.message == "名称重複" || e.message == "参照制約") {
                        "HTTP/1.1 409 Conflict\r\nContent-Type: application/json\r\nContent-Length: ${responseBody.length}\r\n\r\n"
                    } else {
                        "HTTP/1.1 400 Bad Request\r\nContent-Type: application/json\r\nContent-Length: ${responseBody.length}\r\n\r\n"
                    }
                    socket.getOutputStream().write(responseHeaders.toByteArray())
                    socket.getOutputStream().write(responseBody.toByteArray())
                } catch (e2: Exception) {
                    // Ignore
                }
            }
                socket.close()
            }
        }.start()
    }
}