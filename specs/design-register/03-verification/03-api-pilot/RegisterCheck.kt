package register

import com.sun.net.httpserver.HttpServer
import java.io.IOException
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.StandardCharsets

fun main() {
    val server = startRegister(0) { "{}" }
    val port = server.address.port

    try {
        // Test 1: GET /api/register should return empty JSON
        val client = HttpClient.newHttpClient()
        val request = HttpRequest.newBuilder()
            .uri(URI.create("http://127.0.0.1:$port/api/register"))
            .GET()
            .build()

        val response = client.send(request, HttpResponse.BodyHandlers.ofString())

        if (response.statusCode() == 200 && response.body() == "{}") {
            println("Test 1 passed: GET /api/register returns empty JSON")
        } else {
            println("Test 1 failed: Expected status 200 and body '{}', got status ${response.statusCode()} and body '${response.body()}'")
            System.exit(1)
        }

        // Test 1b: Check Content-Type header for GET /api/register
        val contentType = response.headers().firstValue("Content-Type").orElse("")
        if (contentType == "application/json") {
            println("Test 1b passed: GET /api/register returns correct Content-Type")
        } else {
            println("Test 1b failed: Expected Content-Type 'application/json', got '$contentType'")
            System.exit(1)
        }

        // Test 2: GET /api/register with data should return JSON with data
        val serverWithData = startRegister(0) { "{\"subdomains\": [\"test\"]}" }
        val portWithData = serverWithData.address.port

        val requestWithData = HttpRequest.newBuilder()
            .uri(URI.create("http://127.0.0.1:$portWithData/api/register"))
            .GET()
            .build()

        val responseWithData = client.send(requestWithData, HttpResponse.BodyHandlers.ofString())

        if (responseWithData.statusCode() == 200 && responseWithData.body() == "{\"subdomains\": [\"test\"]}") {
            println("Test 2 passed: GET /api/register returns JSON with data")
        } else {
            println("Test 2 failed: Expected status 200 and body '{\"subdomains\": [\"test\"]}', got status ${responseWithData.statusCode()} and body '${responseWithData.body()}'")
            System.exit(1)
        }

        // Test 2b: Check Content-Type header for GET /api/register with data
        val contentTypeWithData = responseWithData.headers().firstValue("Content-Type").orElse("")
        if (contentTypeWithData == "application/json") {
            println("Test 2b passed: GET /api/register returns correct Content-Type")
        } else {
            println("Test 2b failed: Expected Content-Type 'application/json', got '$contentTypeWithData'")
            System.exit(1)
        }

        // Test 3: Unknown path should return 404
        val requestUnknown = HttpRequest.newBuilder()
            .uri(URI.create("http://127.0.0.1:$port/api/unknown"))
            .GET()
            .build()

        val responseUnknown = client.send(requestUnknown, HttpResponse.BodyHandlers.ofString())

        if (responseUnknown.statusCode() == 404) {
            println("Test 3 passed: Unknown path returns 404")
        } else {
            println("Test 3 failed: Expected status 404 for unknown path, got ${responseUnknown.statusCode()}")
            System.exit(1)
        }

        // Test 4: POST to /api/register should return 405
        val requestPost = HttpRequest.newBuilder()
            .uri(URI.create("http://127.0.0.1:$port/api/register"))
            .POST(HttpRequest.BodyPublishers.ofString(""))
            .build()

        val responsePost = client.send(requestPost, HttpResponse.BodyHandlers.ofString())

        if (responsePost.statusCode() == 405) {
            println("Test 4 passed: POST to /api/register returns 405")
        } else {
            println("Test 4 failed: Expected status 405 for POST, got ${responsePost.statusCode()}")
            System.exit(1)
        }

        // Test 5: Empty JSON body should be handled correctly
        val serverWithEmpty = startRegister(0) { "" }
        val portWithEmpty = serverWithEmpty.address.port

        val requestWithEmpty = HttpRequest.newBuilder()
            .uri(URI.create("http://127.0.0.1:$portWithEmpty/api/register"))
            .GET()
            .build()

        val responseWithEmpty = client.send(requestWithEmpty, HttpResponse.BodyHandlers.ofString())

        if (responseWithEmpty.statusCode() == 200) {
            println("Test 5 passed: GET /api/register with empty JSON body returns 200")
        } else {
            println("Test 5 failed: Expected status 200 for empty JSON body, got ${responseWithEmpty.statusCode()}")
            System.exit(1)
        }

        // Test 6: Second call to different server instance should return correct data
        val requestSecond = HttpRequest.newBuilder()
            .uri(URI.create("http://127.0.0.1:$portWithData/api/register"))
            .GET()
            .build()

        val responseSecond = client.send(requestSecond, HttpResponse.BodyHandlers.ofString())

        if (responseSecond.statusCode() == 200 && responseSecond.body() == "{\"subdomains\": [\"test\"]}") {
            println("Test 6 passed: Second server instance returns correct data")
        } else {
            println("Test 6 failed: Expected status 200 and body '{\"subdomains\": [\"test\"]}', got status ${responseSecond.statusCode()} and body '${responseSecond.body()}'")
            System.exit(1)
        }

        serverWithEmpty.stop(0)
        serverWithData.stop(0)
    } finally {
        server.stop(0)
    }
}
