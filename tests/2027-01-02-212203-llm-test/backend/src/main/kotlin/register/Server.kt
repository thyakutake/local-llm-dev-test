package register

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import io.javalin.Javalin
import io.javalin.http.Context
import java.sql.*

val mapper = jacksonObjectMapper()

fun main() {
    val dbUrl = System.getenv("JDBC_URL") ?: "jdbc:postgresql://localhost:5432/register"
    val dbUser = System.getenv("DB_USER") ?: "postgres"
    val dbPassword = System.getenv("DB_PASSWORD") ?: "password"

    val app = Javalin.create().apply {
        // Add CORS handling if needed
        enableCorsForAllOrigins()
    }

    app.get("/api/register") { ctx ->
        val connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword)
        try {
            val subdomains = mutableListOf<Subdomain>()
            val items = mutableListOf<Item>()
            val edges = mutableListOf<Edge>()
            val domainDocuments = mutableMapOf<String, String?>()
            val subdomainDocuments = mutableMapOf<Int, Map<String, String?>>()

            // Fetch subdomains
            connection.prepareStatement("SELECT id, name FROM subdomains").executeQuery().use { rs ->
                while (rs.next()) {
                    subdomains.add(Subdomain(rs.getInt("id"), rs.getString("name")))
                }
            }

            // Fetch items
            connection.prepareStatement(
                "SELECT id, kind, name, subdomain_id, document_url FROM items"
            ).executeQuery().use { rs ->
                while (rs.next()) {
                    items.add(Item(
                        rs.getInt("id"),
                        rs.getString("kind"),
                        rs.getString("name"),
                        rs.getInt("subdomain_id"),
                        rs.getString("document_url")
                    ))
                }
            }

            // Fetch edges
            connection.prepareStatement(
                "SELECT source_id, target_id, access_mode FROM dependencies"
            ).executeQuery().use { rs ->
                while (rs.next()) {
                    edges.add(Edge(
                        rs.getInt("source_id"),
                        rs.getInt("target_id"),
                        rs.getString("access_mode")
                    ))
                }
            }

            // Fetch domain documents
            connection.prepareStatement("SELECT kind, url FROM domain_documents").executeQuery().use { rs ->
                while (rs.next()) {
                    domainDocuments[rs.getString("kind")] = rs.getString("url")
                }
            }

            // Fetch subdomain documents
            connection.prepareStatement(
                "SELECT subdomain_id, kind, url FROM subdomain_documents"
            ).executeQuery().use { rs ->
                while (rs.next()) {
                    val subdomainId = rs.getInt("subdomain_id")
                    val kind = rs.getString("kind")
                    val url = rs.getString("url")
                    subdomainDocuments.getOrPut(subdomainId) { mutableMapOf() }[kind] = url
                }
            }

            val response = mapOf(
                "subdomains" to subdomains,
                "items" to items,
                "edges" to edges,
                "documents" to domainDocuments,
                "subdocuments" to subdomainDocuments,
                "domainKinds" to listOf("project_charter", "subdomain_diagram", "subdomain_description"),
                "subdomainKinds" to listOf(
                    "overview_document",
                    "business_flow_as_is",
                    "business_flow_to_be",
                    "requirement_document",
                    "basic_design_document",
                    "screen_transition_diagram",
                    "screen_list",
                    "data_flow_diagram",
                    "batch_list"
                )
            )

            ctx.json(response)
        } finally {
            connection.close()
        }
    }

    app.get("/api/dependencies/{id}") { ctx ->
        val id = ctx.pathParam("id").toInt()
        val connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword)
        try {
            // Fetch edges for the given ID
            val edges = mutableListOf<Edge>()
            connection.prepareStatement(
                "SELECT source_id, target_id, access_mode FROM dependencies WHERE source_id = ?"
            ).apply { setInt(1, id) }.executeQuery().use { rs ->
                while (rs.next()) {
                    edges.add(Edge(
                        rs.getInt("source_id"),
                        rs.getInt("target_id"),
                        rs.getString("access_mode")
                    ))
                }
            }

            val traceResult = trace(id, edges)
            ctx.json(traceResult)
        } catch (e: Exception) {
            ctx.status(400).result("Invalid ID")
        } finally {
            connection.close()
        }
    }

    app.post("/api/register") { ctx ->
        val connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword)
        try {
            val action = ctx.formParam("action")
            when (action) {
                "item" -> {
                    val kind = ctx.formParam("kind")
                    val name = ctx.formParam("name")
                    val subdomainId = ctx.formParam("subdomain")?.toInt()
                    val id = ctx.formParam("id")?.toInt()
                    val url = ctx.formParam("url")

                    if (kind == null || name == null || subdomainId == null) {
                        ctx.status(400).result("Missing required fields")
                        return@post
                    }

                    // Check for duplicates (except for updates)
                    val exists = if (id != null) {
                        connection.prepareStatement(
                            "SELECT COUNT(*) FROM items WHERE kind = ? AND name = ? AND id != ?"
                        ).apply {
                            setString(1, kind)
                            setString(2, name)
                            setInt(3, id)
                        }.executeQuery().use { rs ->
                            rs.next() && rs.getInt(1) > 0
                        }
                    } else {
                        connection.prepareStatement(
                            "SELECT COUNT(*) FROM items WHERE kind = ? AND name = ?"
                        ).apply {
                            setString(1, kind)
                            setString(2, name)
                        }.executeQuery().use { rs ->
                            rs.next() && rs.getInt(1) > 0
                        }
                    }

                    if (exists) {
                        ctx.status(409).result("Duplicate name")
                        return@post
                    }

                    if (id != null) {
                        // Update existing item
                        connection.prepareStatement(
                            "UPDATE items SET name = ?, subdomain_id = ?, document_url = ? WHERE id = ?"
                        ).apply {
                            setString(1, name)
                            setInt(2, subdomainId)
                            setString(3, url)
                            setInt(4, id)
                        }.executeUpdate()
                    } else {
                        // Insert new item
                        connection.prepareStatement(
                            "INSERT INTO items (kind, name, subdomain_id, document_url) VALUES (?, ?, ?, ?)"
                        ).apply {
                            setString(1, kind)
                            setString(2, name)
                            setInt(3, subdomainId)
                            setString(4, url)
                        }.executeUpdate()
                    }
                }

                "subdomain" -> {
                    val name = ctx.formParam("name")
                    val id = ctx.formParam("id")?.toInt()

                    if (name == null) {
                        ctx.status(400).result("Missing required fields")
                        return@post
                    }

                    // Check for duplicates (except for updates)
                    val exists = if (id != null) {
                        connection.prepareStatement(
                            "SELECT COUNT(*) FROM subdomains WHERE name = ? AND id != ?"
                        ).apply {
                            setString(1, name)
                            setInt(2, id)
                        }.executeQuery().use { rs ->
                            rs.next() && rs.getInt(1) > 0
                        }
                    } else {
                        connection.prepareStatement(
                            "SELECT COUNT(*) FROM subdomains WHERE name = ?"
                        ).apply {
                            setString(1, name)
                        }.executeQuery().use { rs ->
                            rs.next() && rs.getInt(1) > 0
                        }
                    }

                    if (exists) {
                        ctx.status(409).result("Duplicate subdomain name")
                        return@post
                    }

                    if (id != null) {
                        // Update existing subdomain
                        connection.prepareStatement(
                            "UPDATE subdomains SET name = ? WHERE id = ?"
                        ).apply {
                            setString(1, name)
                            setInt(2, id)
                        }.executeUpdate()
                    } else {
                        // Insert new subdomain
                        connection.prepareStatement(
                            "INSERT INTO subdomains (name) VALUES (?)"
                        ).apply {
                            setString(1, name)
                        }.executeUpdate()
                    }
                }

                "document" -> {
                    val kind = ctx.formParam("kind")
                    val subdomainId = ctx.formParam("subdomain")?.toInt()
                    val url = ctx.formParam("url")

                    if (kind == null) {
                        ctx.status(400).result("Missing required fields")
                        return@post
                    }

                    // Handle domain documents (no subdomain_id)
                    if (subdomainId == null) {
                        connection.prepareStatement(
                            "INSERT INTO domain_documents (kind, url) VALUES (?, ?) ON CONFLICT (kind) DO UPDATE SET url = EXCLUDED.url"
                        ).apply {
                            setString(1, kind)
                            setString(2, url)
                        }.executeUpdate()
                    } else {
                        // Handle subdomain documents
                        connection.prepareStatement(
                            "INSERT INTO subdomain_documents (subdomain_id, kind, url) VALUES (?, ?, ?) ON CONFLICT (subdomain_id, kind) DO UPDATE SET url = EXCLUDED.url"
                        ).apply {
                            setInt(1, subdomainId)
                            setString(2, kind)
                            setString(3, url)
                        }.executeUpdate()
                    }
                }

                "edge" -> {
                    val sourceId = ctx.formParam("source")?.toInt()
                    val targetId = ctx.formParam("target")?.toInt()
                    val mode = ctx.formParam("mode")

                    if (sourceId == null || targetId == null || mode == null) {
                        ctx.status(400).result("Missing required fields")
                        return@post
                    }

                    // Validate access_mode against contract
                    if (mode != "read" && mode != "write" && mode != "both" && mode != null) {
                        ctx.status(400).result("Invalid access_mode. Must be 'read', 'write', 'both', or null")
                        return@post
                    }

                    // Check if the edge already exists
                    val exists = connection.prepareStatement(
                        "SELECT COUNT(*) FROM dependencies WHERE source_id = ? AND target_id = ?"
                    ).apply {
                        setInt(1, sourceId)
                        setInt(2, targetId)
                    }.executeQuery().use { rs ->
                        rs.next() && rs.getInt(1) > 0
                    }

                    if (exists) {
                        ctx.status(409).result("Edge already exists")
                        return@post
                    }

                    // Insert new edge
                    connection.prepareStatement(
                        "INSERT INTO dependencies (source_id, target_id, access_mode) VALUES (?, ?, ?)"
                    ).apply {
                        setInt(1, sourceId)
                        setInt(2, targetId)
                        setString(3, mode)
                    }.executeUpdate()
                }

                "unlink" -> {
                    val sourceId = ctx.formParam("source")?.toInt()
                    val targetId = ctx.formParam("target")?.toInt()

                    if (sourceId == null || targetId == null) {
                        ctx.status(400).result("Missing required fields")
                        return@post
                    }

                    // Delete the edge
                    connection.prepareStatement(
                        "DELETE FROM dependencies WHERE source_id = ? AND target_id = ?"
                    ).apply {
                        setInt(1, sourceId)
                        setInt(2, targetId)
                    }.executeUpdate()
                }

                "deleteItem" -> {
                    val id = ctx.formParam("id")?.toInt()

                    if (id == null) {
                        ctx.status(400).result("Missing required fields")
                        return@post
                    }

                    // Check if the item is referenced by other items
                    val isReferenced = connection.prepareStatement(
                        "SELECT COUNT(*) FROM dependencies WHERE target_id = ?"
                    ).apply {
                        setInt(1, id)
                    }.executeQuery().use { rs ->
                        rs.next() && rs.getInt(1) > 0
                    }

                    if (isReferenced) {
                        ctx.status(409).result("Item is referenced by other items")
                        return@post
                    }

                    // Delete the item
                    connection.prepareStatement(
                        "DELETE FROM items WHERE id = ?"
                    ).apply {
                        setInt(1, id)
                    }.executeUpdate()
                }

                "deleteSubdomain" -> {
                    val id = ctx.formParam("id")?.toInt()

                    if (id == null) {
                        ctx.status(400).result("Missing required fields")
                        return@post
                    }

                    // Check if the subdomain has any items
                    val hasItems = connection.prepareStatement(
                        "SELECT COUNT(*) FROM items WHERE subdomain_id = ?"
                    ).apply {
                        setInt(1, id)
                    }.executeQuery().use { rs ->
                        rs.next() && rs.getInt(1) > 0
                    }

                    if (hasItems) {
                        ctx.status(409).result("Subdomain has items and cannot be deleted")
                        return@post
                    }

                    // Delete the subdomain
                    connection.prepareStatement(
                        "DELETE FROM subdomains WHERE id = ?"
                    ).apply {
                        setInt(1, id)
                    }.executeUpdate()
                }

                else -> {
                    ctx.status(400).result("Invalid action")
                }
            }

            // Return updated state
            ctx.redirect("/api/register")
        } catch (e: Exception) {
            ctx.status(500).result("Internal server error")
        } finally {
            connection.close()
        }
    }

    app.start(8080)
}

// Data classes

data class Subdomain(val id: Int, val name: String)
data class Item(
    val id: Int,
    val kind: String,
    val name: String,
    val subdomainId: Int,
    val documentUrl: String?
)
data class Edge(val source: Int, val target: Int, val mode: String? = null)
