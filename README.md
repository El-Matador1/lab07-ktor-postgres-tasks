# Laboratory Work 7: Connecting to PostgreSQL and Implementing CRUD

Ktor task API persisted in PostgreSQL using the Exposed ORM and HikariCP connection pool. Part of the Basics of Backend Development in Kotlin course.

## Stack

- Kotlin 2.4.20 · Gradle 9.6.0 · JDK 25 (JVM 21 bytecode target)
- Author: El-Matador1

## Build & Test

```bash
./gradlew build                # compile + run all tests
./gradlew test jacocoTestReport  # tests + coverage (build/reports/jacoco)
```

## Run

```bash
./gradlew run        # starts the Ktor server on http://localhost:8080
```

## Course

This project is part of the **Basics of Backend Development in Kotlin** course (12 laboratory works + final project). The combined monorepo is available at https://github.com/El-Matador1/backend-course.
