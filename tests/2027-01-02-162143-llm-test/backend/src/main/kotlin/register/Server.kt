package register

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.routing.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.http.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.serialization.gson.*
import java.sql.*

fun main() {
    embeddedServer(Netty, port = 8080) {
        install(ContentNegotiation) {
            gson()
        }
        routing {
            get("/api/register") {
                val response = getRegisterData()
                call.respond(response)
            }
            post("/api/register") {
                try {
                    val action = call.request.queryParameters["action"]
                    val result = when (action) {
                        "item" -> saveItem(call.receive())
                        "subdomain" -> saveSubdomain(call.receive())
                        "document" -> saveDocument(call.receive())
                        "edge" -> saveEdge(call.receive())
                        "unlink" -> unlinkEdge(call.receive())
                        "deleteItem" -> deleteItem(call.receive())
                        else -> throw IllegalArgumentException("Unknown action: $action")
                    }
                    call.respond(result)
                } catch (e: Exception) {
                    when (e) {
                        is SQLException -> call.response.status(HttpStatusCode.Conflict)
                        is IllegalArgumentException -> call.response.status(HttpStatusCode.BadRequest)
                        else -> call.response.status(HttpStatusCode.InternalServerError)
                    }
                    call.respond(e.message ?: "Internal server error")
                }
            }
            get("/api/dependencies/{id}") {
                val id = call.parameters["id"]?.toInt()
                if (id == null) {
                    call.response.status(HttpStatusCode.BadRequest)
                    call.respond("Missing ID parameter")
                    return@get
                }
                try {
                    val result = getDependencies(id)
                    call.respond(result)
                } catch (e: Exception) {
                    call.response.status(HttpStatusCode.InternalServerError)
                    call.respond(e.message ?: "Internal server error")
                }
            }
        }
    }.start(wait = true)
}

fun getRegisterData(): Any {
    val jdbcUrl = System.getenv("JDBC_URL")
    val dbUser = System.getenv("DB_USER")
    val dbPassword = System.getenv("DB_PASSWORD")

    Class.forName("org.postgresql.Driver")
    val connection = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword)

    val subdomains = mutableListOf<Map<String, Any?>>()
    val items = mutableListOf<Map<String, Any?>>()
    val edges = mutableListOf<Map<String, Any?>>()

    // Get subdomains
    val subdomainStmt = connection.prepareStatement("SELECT id, name FROM subdomains")
    val subdomainRs = subdomainStmt.executeQuery()
    while (subdomainRs.next()) {
        subdomains.add(mapOf(
            "id" to subdomainRs.getInt("id"),
            "name" to subdomainRs.getString("name")
        ))
    }

    // Get items
    val itemStmt = connection.prepareStatement(
        "SELECT id, kind, name, subdomain_id, document_url FROM items"
    )
    val itemRs = itemStmt.executeQuery()
    while (itemRs.next()) {
        items.add(mapOf(
            "id" to itemRs.getInt("id"),
            "kind" to itemRs.getString("kind"),
            "name" to itemRs.getString("name"),
            "subdomain_id" to itemRs.getInt("subdomain_id"),
            "document_url" to itemRs.getString("document_url")
        ))
    }

    // Get edges
    val edgeStmt = connection.prepareStatement(
        "SELECT source_id, target_id, access_mode FROM dependencies"
    )
    val edgeRs = edgeStmt.executeQuery()
    while (edgeRs.next()) {
        edges.add(mapOf(
            "source" to edgeRs.getInt("source_id"),
            "target" to edgeRs.getInt("target_id"),
            "mode" to edgeRs.getString("access_mode")
        ))
    }

    val documents = mutableListOf<Map<String, Any?>>()
    val subdocuments = mutableListOf<Map<String, Any?>>()

    // Get domain documents
    val domainDocStmt = connection.prepareStatement("SELECT kind, url FROM domain_documents")
    val domainDocRs = domainDocStmt.executeQuery()
    while (domainDocRs.next()) {
        documents.add(mapOf(
            "kind" to domainDocRs.getString("kind"),
            "url" to domainDocRs.getString("url")
        ))
    }

    // Get subdomain documents
    val subdocStmt = connection.prepareStatement(
        "SELECT subdomain_id, kind, url FROM subdomain_documents"
    )
    val subdocRs = subdocStmt.executeQuery()
    while (subdocRs.next()) {
        subdocuments.add(mapOf(
            "subdomain_id" to subdocRs.getInt("subdomain_id"),
            "kind" to subdocRs.getString("kind"),
            "url" to subdocRs.getString("url")
        ))
    }

    connection.close()

    return mapOf(
        "subdomains" to subdomains,
        "items" to items,
        "edges" to edges,
        "documents" to documents,
        "subdocuments" to subdocuments,
        "domainKinds" to listOf("brief", "requirement", "design"),
        "subdomainKinds" to listOf(
            "overview", "business_flow", "requirement", "design", "screen_transition",
            "screen_list", "data_flow", "batch_list"
        )
    )
}

fun saveItem(item: Map<String, Any?>): Any {
    val jdbcUrl = System.getenv("JDBC_URL")
    val dbUser = System.getenv("DB_USER")
    val dbPassword = System.getenv("DB_PASSWORD")

    Class.forName("org.postgresql.Driver")
    val connection = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword)

    try {
        val id = item["id"] as? Int
        val kind = item["kind"] as? String
        val name = item["name"] as? String
        val subdomainId = item["subdomain"] as? Int
        val url = item["url"] as? String

        if (kind == null || name == null || subdomainId == null) {
            throw IllegalArgumentException("Missing required fields")
        }

        // Check for duplicate name in the same kind and subdomain
        val checkStmt = connection.prepareStatement(
            "SELECT id FROM items WHERE kind = ? AND name = ? AND subdomain_id = ? AND id != ?"
        )
        checkStmt.setString(1, kind)
        checkStmt.setString(2, name)
        checkStmt.setInt(3, subdomainId)
        checkStmt.setInt(4, id ?: -1)
        val checkRs = checkStmt.executeQuery()
        if (checkRs.next()) {
            throw SQLException("Duplicate name for kind: $kind")
        }

        val urlValue = if (url.isNullOrEmpty()) null else url

        if (id != null) {
            // Update existing item
            val updateStmt = connection.prepareStatement(
                "UPDATE items SET name = ?, subdomain_id = ?, document_url = ? WHERE id = ?"
            )
            updateStmt.setString(1, name)
            updateStmt.setInt(2, subdomainId)
            updateStmt.setString(3, urlValue)
            updateStmt.setInt(4, id)
            updateStmt.executeUpdate()
        } else {
            // Insert new item
            val insertStmt = connection.prepareStatement(
                "INSERT INTO items (kind, name, subdomain_id, document_url) VALUES (?, ?, ?, ?) RETURNING id"
            )
            insertStmt.setString(1, kind)
            insertStmt.setString(2, name)
            insertStmt.setInt(3, subdomainId)
            insertStmt.setString(4, urlValue)
            val rs = insertStmt.executeQuery()
            if (rs.next()) {
                id = rs.getInt("id")
            }
        }

        connection.close()
        return getRegisterData()
    } catch (e: Exception) {
        connection.close()
        throw e
    }
}

fun saveSubdomain(subdomain: Map<String, Any?>): Any {
    val jdbcUrl = System.getenv("JDBC_URL")
    val dbUser = System.getenv("DB_USER")
    val dbPassword = System.getenv("DB_PASSWORD")

    Class.forName("org.postgresql.Driver")
    val connection = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword)

    try {
        val id = subdomain["id"] as? Int
        val name = subdomain["name"] as? String

        if (name == null) {
            throw IllegalArgumentException("Missing required field: name")
        }

        if (id != null) {
            // Update existing subdomain
            val updateStmt = connection.prepareStatement(
                "UPDATE subdomains SET name = ? WHERE id = ?"
            )
            updateStmt.setString(1, name)
            updateStmt.setInt(2, id)
            updateStmt.executeUpdate()
        } else {
            // Insert new subdomain
            val insertStmt = connection.prepareStatement(
                "INSERT INTO subdomains (name) VALUES (?) RETURNING id"
            )
            insertStmt.setString(1, name)
            val rs = insertStmt.executeQuery()
            if (rs.next()) {
                id = rs.getInt("id")
            }
        }

        connection.close()
        return getRegisterData()
    } catch (e: Exception) {
        connection.close()
        throw e
    }
}

fun saveDocument(document: Map<String, Any?>): Any {
    val jdbcUrl = System.getenv("JDBC_URL")
    val dbUser = System.getenv("DB_USER")
    val dbPassword = System.getenv("DB_PASSWORD")

    Class.forName("org.postgresql.Driver")
    val connection = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword)

    try {
        val kind = document["kind"] as? String
        val subdomainId = document["subdomain"] as? Int
        val url = document["url"] as? String

        if (kind == null) {
            throw IllegalArgumentException("Missing required field: kind")
        }

        val urlValue = if (url.isNullOrEmpty()) null else url

        if (subdomainId != null) {
            // Update subdomain document
            val updateStmt = connection.prepareStatement(
                "INSERT INTO subdomain_documents (subdomain_id, kind, url) VALUES (?, ?, ?) ON CONFLICT (subdomain_id, kind) DO UPDATE SET url = EXCLUDED.url"
            )
            updateStmt.setInt(1, subdomainId)
            updateStmt.setString(2, kind)
            updateStmt.setString(3, urlValue)
            updateStmt.executeUpdate()
        } else {
            // Update domain document
            val updateStmt = connection.prepareStatement(
                "INSERT INTO domain_documents (kind, url) VALUES (?, ?) ON CONFLICT (kind) DO UPDATE SET url = EXCLUDED.url"
            )
            updateStmt.setString(1, kind)
            updateStmt.setString(2, urlValue)
            updateStmt.executeUpdate()
        }

        connection.close()
        return getRegisterData()
    } catch (e: Exception) {
        connection.close()
        throw e
    }
}

fun saveEdge(edge: Map<String, Any?>): Any {
    val jdbcUrl = System.getenv("JDBC_URL")
    val dbUser = System.getenv("DB_USER")
    val dbPassword = System.getenv("DB_PASSWORD")

    Class.forName("org.postgresql.Driver")
    val connection = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword)

    try {
        val sourceId = edge["source"] as? Int
        val targetId = edge["target"] as? Int
        val mode = edge["mode"] as? String

        if (sourceId == null || targetId == null) {
            throw IllegalArgumentException("Missing required fields: source, target")
        }

        // Check if the edge already exists
        val checkStmt = connection.prepareStatement(
            "SELECT id FROM dependencies WHERE source_id = ? AND target_id = ?"
        )
        checkStmt.setInt(1, sourceId)
        checkStmt.setInt(2, targetId)
        val checkRs = checkStmt.executeQuery()

        if (checkRs.next()) {
            // Update existing edge
            val updateStmt = connection.prepareStatement(
                "UPDATE dependencies SET access_mode = ? WHERE source_id = ? AND target_id = ?"
            )
            updateStmt.setString(1, mode)
            updateStmt.setInt(2, sourceId)
            updateStmt.setInt(3, targetId)
            updateStmt.executeUpdate()
        } else {
            // Insert new edge
            val insertStmt = connection.prepareStatement(
                "INSERT INTO dependencies (source_id, target_id, access_mode) VALUES (?, ?, ?)"
            )
            insertStmt.setInt(1, sourceId)
            insertStmt.setInt(2, targetId)
            insertStmt.setString(3, mode)
            insertStmt.executeUpdate()
        }

        connection.close()
        return getRegisterData()
    } catch (e: Exception) {
        connection.close()
        throw e
    }
}

fun unlinkEdge(edge: Map<String, Any?>): Any {
    val jdbcUrl = System.getenv("JDBC_URL")
    val dbUser = System.getenv("DB_USER")
    val dbPassword = System.getenv("DB_PASSWORD")

    Class.forName("org.postgresql.Driver")
    val connection = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword)

    try {
        val sourceId = edge["source"] as? Int
        val targetId = edge["target"] as? Int

        if (sourceId == null || targetId == null) {
            throw IllegalArgumentException("Missing required fields: source, target")
        }

        // Delete the edge
        val deleteStmt = connection.prepareStatement(
            "DELETE FROM dependencies WHERE source_id = ? AND target_id = ?"
        )
        deleteStmt.setInt(1, sourceId)
        deleteStmt.setInt(2, targetId)
        deleteStmt.executeUpdate()

        connection.close()
        return getRegisterData()
    } catch (e: Exception) {
        connection.close()
        throw e
    }
}

fun deleteItem(item: Map<String, Any?>): Any {
    val jdbcUrl = System.getenv("JDBC_URL")
    val dbUser = System.getenv("DB_USER")
    val dbPassword = System.getenv("DB_PASSWORD")

    Class.forName("org.postgresql.Driver")
    val connection = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword)

    try {
        val id = item["id"] as? Int

        if (id == null) {
            throw IllegalArgumentException("Missing required field: id")
        }

        // Check if the item is referenced by other items
        val checkStmt = connection.prepareStatement(
            "SELECT COUNT(*) FROM dependencies WHERE source_id = ? OR target_id = ?"
        )
        checkStmt.setInt(1, id)
        checkStmt.setInt(2, id)
        val checkRs = checkStmt.executeQuery()
        checkRs.next()
        val count = checkRs.getInt(1)

        if (count > 0) {
            throw SQLException("Item is referenced by other items")
        }

        // Delete the item
        val deleteStmt = connection.prepareStatement(
            "DELETE FROM items WHERE id = ?"
        )
        deleteStmt.setInt(1, id)
        deleteStmt.executeUpdate()

        connection.close()
        return getRegisterData()
    } catch (e: Exception) {
        connection.close()
        throw e
    }
}

fun getDependencies(id: Int): Any {
    val jdbcUrl = System.getenv("JDBC_URL")
    val dbUser = System.getenv("DB_USER")
    val dbPassword = System.getenv("DB_PASSWORD")

    Class.forName("org.postgresql.Driver")
    val connection = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword)

    val result = mutableListOf<Map<String, Any?>>()

    try {
        // Get the dependencies using a recursive query
        val query = """
            WITH RECURSIVE dependency_paths(source_id, target_id, path, depth, cycle) AS (
                SELECT source_id, target_id, ARRAY[source_id], 0, false
                FROM dependencies
                WHERE source_id = ?

                UNION ALL

                SELECT d.source_id, d.target_id, dp.path || d.source_id, dp.depth + 1, d.source_id = ANY(dp.path)
                FROM dependencies d
                JOIN dependency_paths dp ON d.source_id = dp.target_id
                WHERE NOT dp.cycle AND dp.depth < 20
            )
            SELECT source_id, target_id, path, cycle FROM dependency_paths
        """

        val stmt = connection.prepareStatement(query)
        stmt.setInt(1, id)
        val rs = stmt.executeQuery()

        while (rs.next()) {
            result.add(mapOf(
                "ids" to rs.getArray("path").array as? Array<Int> ?: arrayOf(),
                "mode" to getAccessMode(id, rs.getInt("target_id")),
                "cycle" to rs.getBoolean("cycle")
            ))
        }

        connection.close()
        return result
    } catch (e: Exception) {
        connection.close()
        throw e
    }
}

fun getAccessMode(sourceId: Int, targetId: Int): String? {
    val jdbcUrl = System.getenv("JDBC_URL")
    val dbUser = System.getenv("DB_USER")
    val dbPassword = System.getenv("DB_PASSWORD")

    Class.forName("org.postgresql.Driver")
    val connection = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword)

    try {
        val stmt = connection.prepareStatement(
            "SELECT access_mode FROM dependencies WHERE source_id = ? AND target_id = ?"
        )
        stmt.setInt(1, sourceId)
        stmt.setInt(2, targetId)
        val rs = stmt.executeQuery()

        if (rs.next()) {
            return rs.getString("access_mode")
        }

        connection.close()
        return null
    } catch (e: Exception) {
        connection.close()
        throw e
    }
}