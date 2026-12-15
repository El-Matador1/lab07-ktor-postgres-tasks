package com.example

import com.example.database.DatabaseFactory
import com.example.models.CreateTaskRequest
import com.example.repositories.PostgresTaskRepository
import com.example.repositories.TaskRepository
import com.example.routes.HealthResponse
import com.example.routes.taskRoutes
import com.example.services.TaskService
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.module(
    taskService: TaskService = TaskService(PostgresTaskRepository()),
    initDatabase: Boolean = true
) {
    if (initDatabase) {
        DatabaseFactory.init()
    }

    install(ContentNegotiation) {
        json()
    }

    routing {
        get("/health") {
            val dbUp = DatabaseFactory.isHealthy()
            val status = if (dbUp) HttpStatusCode.OK else HttpStatusCode.ServiceUnavailable
            call.respond(
                status,
                HealthResponse(
                    status = if (dbUp) "UP" else "DOWN",
                    database = if (dbUp) "UP" else "DOWN"
                )
            )
        }
        taskRoutes(taskService)
    }
}

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        module()
    }.start(wait = true)
}
