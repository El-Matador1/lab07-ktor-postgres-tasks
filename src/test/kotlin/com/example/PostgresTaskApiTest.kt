package com.example

import com.example.database.DatabaseFactory
import com.example.repositories.PostgresTaskRepository
import com.example.services.TaskService
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.*

class PostgresTaskApiTest {

    companion object {
        private var initialized = false

        fun ensureDb() {
            if (!initialized) {
                DatabaseFactory.init(
                    jdbcUrl = "jdbc:h2:mem:lab07_tasks;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
                    user = "sa",
                    password = "",
                    driverClassName = "org.h2.Driver"
                )
                initialized = true
            }
        }
    }

    private fun ApplicationTestBuilder.setupApp() {
        ensureDb()
        application {
            module(TaskService(PostgresTaskRepository()), initDatabase = false)
        }
    }

    @Test
    fun `full CRUD lifecycle persists tasks via Exposed SQL repository`() = testApplication {
        setupApp()

        // Create task
        val createResponse = client.post("/api/tasks") {
            contentType(ContentType.Application.Json)
            setBody("""{"title":"Learn PostgreSQL","description":"Database integration","priority":5}""")
        }
        assertEquals(HttpStatusCode.Created, createResponse.status)
        val createdBody = createResponse.bodyAsText()
        assertTrue(createdBody.contains("Learn PostgreSQL"))

        // Fetch all tasks
        val allResponse = client.get("/api/tasks")
        assertEquals(HttpStatusCode.OK, allResponse.status)
        assertTrue(allResponse.bodyAsText().contains("Learn PostgreSQL"))

        // Fetch by ID
        val byId = client.get("/api/tasks/1")
        assertEquals(HttpStatusCode.OK, byId.status)

        // Update task
        val updated = client.put("/api/tasks/1") {
            contentType(ContentType.Application.Json)
            setBody("""{"title":"Master PostgreSQL","description":"Exposed ORM","priority":4}""")
        }
        assertEquals(HttpStatusCode.OK, updated.status)
        assertTrue(updated.bodyAsText().contains("Master PostgreSQL"))

        // Toggle completion
        val toggled = client.patch("/api/tasks/1/toggle")
        assertEquals(HttpStatusCode.OK, toggled.status)
        assertTrue(toggled.bodyAsText().contains(""""completed":true"""))

        // Filter completed
        val completed = client.get("/api/tasks/completed")
        assertEquals(HttpStatusCode.OK, completed.status)
        assertTrue(completed.bodyAsText().contains("Master PostgreSQL"))

        // Delete task
        val deleted = client.delete("/api/tasks/1")
        assertEquals(HttpStatusCode.NoContent, deleted.status)

        // Verify deleted
        val afterDelete = client.get("/api/tasks/1")
        assertEquals(HttpStatusCode.NotFound, afterDelete.status)
    }

    @Test
    fun `validation rejects blank title and invalid priority`() = testApplication {
        setupApp()

        val invalid = client.post("/api/tasks") {
            contentType(ContentType.Application.Json)
            setBody("""{"title":"","description":"Bad","priority":9}""")
        }
        assertEquals(HttpStatusCode.BadRequest, invalid.status)
        val body = invalid.bodyAsText()
        assertTrue(body.contains("title"))
        assertTrue(body.contains("priority"))
    }
}
