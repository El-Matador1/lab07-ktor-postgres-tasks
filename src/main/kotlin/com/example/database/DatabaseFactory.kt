package com.example.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {

    fun init(
        jdbcUrl: String = System.getenv("DATABASE_URL") ?: "jdbc:postgresql://localhost:5432/taskmanager",
        user: String = System.getenv("DATABASE_USER") ?: "postgres",
        password: String = System.getenv("DATABASE_PASSWORD") ?: "secret",
        driverClassName: String = "org.postgresql.Driver"
    ) {
        val config = HikariConfig().apply {
            this.jdbcUrl = jdbcUrl
            this.driverClassName = driverClassName
            this.username = user
            this.password = password
            maximumPoolSize = 10
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
            validate()
        }

        val dataSource = HikariDataSource(config)
        Database.connect(dataSource)

        transaction {
            SchemaUtils.create(Tasks)
        }

        println("Database connected and schema created.")
    }

    fun isHealthy(): Boolean = try {
        transaction {
            exec("SELECT 1") != null
        }
    } catch (_: Exception) {
        false
    }
}
