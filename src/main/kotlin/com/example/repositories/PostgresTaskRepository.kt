package com.example.repositories

import com.example.database.Tasks
import com.example.models.Task
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime

class PostgresTaskRepository : TaskRepository {

    override fun findAll(): List<Task> = transaction {
        Tasks.selectAll()
            .orderBy(Tasks.createdAt to SortOrder.DESC)
            .map { it.toTask() }
    }

    override fun findById(id: Int): Task? = transaction {
        Tasks.selectAll()
            .where { Tasks.id eq id }
            .map { it.toTask() }
            .singleOrNull()
    }

    override fun create(title: String, description: String, priority: Int): Task = transaction {
        val now = LocalDateTime.now()
        val insertStatement = Tasks.insert {
            it[Tasks.title] = title
            it[Tasks.description] = description
            it[Tasks.completed] = false
            it[Tasks.priority] = priority
            it[Tasks.createdAt] = now
        }
        val generatedId = insertStatement[Tasks.id]
        Task(
            id = generatedId,
            title = title,
            description = description,
            completed = false,
            priority = priority,
            createdAt = now
        )
    }

    override fun update(id: Int, title: String, description: String, priority: Int): Task? = transaction {
        val updatedRows = Tasks.update({ Tasks.id eq id }) {
            it[Tasks.title] = title
            it[Tasks.description] = description
            it[Tasks.priority] = priority
        }
        if (updatedRows > 0) {
            Tasks.selectAll().where { Tasks.id eq id }.singleOrNull()?.toTask()
        } else {
            null
        }
    }

    override fun toggleCompleted(id: Int): Task? = transaction {
        val current = Tasks.selectAll().where { Tasks.id eq id }.singleOrNull() ?: return@transaction null
        val newValue = !current[Tasks.completed]
        Tasks.update({ Tasks.id eq id }) {
            it[completed] = newValue
        }
        Tasks.selectAll().where { Tasks.id eq id }.singleOrNull()?.toTask()
    }

    override fun delete(id: Int): Boolean = transaction {
        Tasks.deleteWhere { with(it) { Tasks.id eq id } } > 0
    }

    override fun findByCompleted(completed: Boolean): List<Task> = transaction {
        Tasks.selectAll()
            .where { Tasks.completed eq completed }
            .map { it.toTask() }
    }

    override fun findByPriorityGreaterThan(priority: Int): List<Task> = transaction {
        Tasks.selectAll()
            .where { Tasks.priority greater priority }
            .map { it.toTask() }
    }

    private fun ResultRow.toTask(): Task = Task(
        id = this[Tasks.id],
        title = this[Tasks.title],
        description = this[Tasks.description] ?: "",
        completed = this[Tasks.completed],
        priority = this[Tasks.priority],
        createdAt = this[Tasks.createdAt]
    )
}
