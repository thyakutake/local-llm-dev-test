package register

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException

private val mapper = jacksonObjectMapper()
private val targets = mapOf("screen" to setOf("batch", "api"), "batch" to setOf("batch", "api", "table"),
    "api" to setOf("api", "table"))
private val documentKinds = listOf("プロジェクト憲章", "サブドメイン構成図", "サブドメイン構成の記述書")
private val subdomainKinds = listOf("概要記述書", "業務フロー（AS-IS）", "業務フロー（TO-BE）", "要件定義書",
    "基本設計書", "画面遷移図", "画面一覧", "データフロー", "バッチ一覧")

private fun Connection.query(sql: String, vararg args: Any?): List<Map<String, Any?>> =
    prepareStatement(sql).use { statement ->
        args.forEachIndexed { index, value -> statement.setObject(index + 1, value) }
        statement.executeQuery().use { rows ->
            buildList {
                while (rows.next()) add((1..rows.metaData.columnCount).associate {
                    rows.metaData.getColumnLabel(it) to rows.getObject(it)
                })
            }
        }
    }

private fun Connection.change(sql: String, vararg args: Any?) {
    prepareStatement(sql).use { statement ->
        args.forEachIndexed { index, value -> statement.setObject(index + 1, value) }
        require(statement.executeUpdate() == 1)
    }
}

private fun Connection.snapshot(): Map<String, Any> = mapOf(
    "subdomains" to query("SELECT * FROM subdomains ORDER BY name"),
    "items" to query("SELECT * FROM items ORDER BY kind,name"),
    "edges" to loadEdges(this),
    "documents" to query("SELECT * FROM domain_documents"),
    "subdocuments" to query("SELECT * FROM subdomain_documents"),
    "domainKinds" to documentKinds,
    "subdomainKinds" to subdomainKinds
)

private fun Connection.mutate(body: Map<String, Any?>) {
    fun text(key: String) = (body[key] as? String)?.trim().orEmpty()
    fun id(key: String) = (body[key] as? Int)?.also { require(it > 0) } ?: error("ID required")
    val name = text("name")
    val url = text("url").ifEmpty { null }
    if (url != null) require(java.net.URI(url).let { it.scheme in setOf("http","https") && it.host != null })
    when (text("action")) {
        "subdomain" -> {
            require(name.isNotEmpty())
            if (body["id"] == null) change("INSERT INTO subdomains(name) VALUES (?)", name)
            else change("UPDATE subdomains SET name=? WHERE id=?", name,id("id"))
        }
        "deleteSubdomain" -> change("DELETE FROM subdomains WHERE id=?",id("id"))
        "item" -> {
            require(name.isNotEmpty())
            if (body["id"] == null) change("INSERT INTO items(kind,name,subdomain_id,document_url) VALUES (?,?,?,?)",
                text("kind"), name, id("subdomain"), url)
            else change("UPDATE items SET name=?,subdomain_id=?,document_url=? WHERE id=?",
                name,id("subdomain"),url,id("id"))
        }
        "deleteItem" -> change("DELETE FROM items WHERE id=?",id("id"))
        "edge" -> {
            val source = id("source")
            val target = id("target")
            fun kind(key: Int) = query("SELECT kind FROM items WHERE id=?",key).single()["kind"] as String
            val targetKind = kind(target)
            require(targetKind in targets[kind(source)].orEmpty())
            val mode = text("mode").ifEmpty { null }
            require(if (targetKind == "table") mode in setOf("read","write","both") else mode == null)
            change("INSERT INTO dependencies(source_id,target_id,access_mode) VALUES (?,?,?) " +
                "ON CONFLICT(source_id,target_id) DO UPDATE SET access_mode=excluded.access_mode",source,target,mode)
        }
        "unlink" -> change("DELETE FROM dependencies WHERE source_id=? AND target_id=?",id("source"),id("target"))
        "document" -> {
            val kind = text("kind")
            if (body["subdomain"] == null) {
                require(kind in documentKinds)
                if (url == null) change("DELETE FROM domain_documents WHERE kind=?",kind)
                else change("INSERT INTO domain_documents(kind,url) VALUES (?,?) ON CONFLICT(kind) DO UPDATE SET url=excluded.url",kind,url)
            } else {
                require(kind in subdomainKinds)
                val sub = id("subdomain")
                if (url == null) change("DELETE FROM subdomain_documents WHERE subdomain_id=? AND kind=?",sub,kind)
                else change("INSERT INTO subdomain_documents(subdomain_id,kind,url) VALUES (?,?,?) ON CONFLICT(subdomain_id,kind) DO UPDATE SET url=excluded.url",sub,kind,url)
            }
        }
        else -> error("Unknown operation")
    }
}

fun main() {
    val db = System.getenv("JDBC_URL") ?: error("JDBC_URL is required")
    val server = HttpServer.create(InetSocketAddress(8080), 0)
    server.createContext("/api/") { exchange ->
        exchange.use {
            var status = 200
            val result: Any = try {
                DriverManager.getConnection(db, System.getenv("DB_USER"), System.getenv("DB_PASSWORD")).use { conn ->
                    when (exchange.requestMethod to exchange.requestURI.path) {
                        "GET" to "/api/register" -> conn.snapshot()
                        "POST" to "/api/register" -> {
                            require(exchange.requestHeaders.getFirst("Content-Type")?.startsWith("application/json") == true)
                            val data = exchange.requestBody.readNBytes(65537)
                            require(data.size <= 65536)
                            val input = mapper.readValue(data, Map::class.java)
                            conn.mutate(input.entries.associate { it.key.toString() to it.value })
                            conn.snapshot()
                        }
                        else -> {
                            require(exchange.requestMethod == "GET")
                            val start = exchange.requestURI.path.removePrefix("/api/dependencies/").toInt()
                            val edges = loadEdges(conn)
                            val before = System.nanoTime()
                            val paths = trace(start, edges)
                            val elapsed = (System.nanoTime() - before) / 1_000_000.0
                            exchange.responseHeaders.set("Server-Timing", "trace;dur=$elapsed")
                            paths
                        }
                    }
                }
            } catch (e: SQLException) {
                status = if (e.sqlState?.startsWith("23") == true) 409 else 500
                mapOf("error" to if (status == 409) "名称の重複または参照先の制約を確認してください" else "DBエラー")
            } catch (e: Exception) {
                status = 400
                mapOf("error" to "入力内容を確認してください")
            }
            val bytes = mapper.writeValueAsBytes(result)
            exchange.responseHeaders.set("Content-Type", "application/json; charset=utf-8")
            exchange.sendResponseHeaders(status, bytes.size.toLong())
            exchange.responseBody.write(bytes)
        }
    }
    server.start()
}
