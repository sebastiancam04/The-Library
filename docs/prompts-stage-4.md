# AI Prompt Log — Stage 4

## Commit 21 — Benchmark Dataset and Database Switch

**Model:** GPT-6.2

**Exact prompt:**

Comencemos con el Commit 21 del Stage 4 de The-Library. Basándonos en el documento refactor.stage-4.pdf, implementa el dataset experimental, la tarea seedBench, la variable DB_URL y la configuración del heap de la JVM.

**Files changed:**
- src/main/java/cl/ucn/disc/arqsist/library/bench/BenchmarkSeed.java
- build.gradle
- src/main/java/cl/ucn/disc/arqsist/library/App.java
- .gitignore
- docs/bench/book-ids.csv
- docs/prompts-stage-4.md

**Objective:**

Implement the benchmark infrastructure following Changes 1 and 5 of the official refactor.stage-4.pdf document.

Generate an independent SQLite benchmark database containing 10,000 books, 1,000 members, 5,000 loans, including 1,000 overdue loans, and 1,000 reservations.

Configure the seedBench Gradle task, externalize database selection through the DB_URL environment variable, and establish a fixed JVM heap of 512 MB.

Preserve the existing REST and gRPC architecture without introducing any performance optimization before collecting the baseline.

**Implementation:**

- Created BenchmarkSeed.java following the official document.
- Used a single transaction to insert 17,000 records.
- Registered the seedBench Gradle task.
- Configured JVM arguments -Xms512m and -Xmx512m.
- Implemented database selection through DB_URL.
- Preserved database.db as the default database.
- Excluded database-bench.db and auxiliary files from Git.
- Generated book-ids.csv containing 10,000 book identifiers.
- Preserved the existing REST and gRPC functionality.

**Validation:**

- Initial commit: 48fdab3.
- Java 21.0.2.
- Gradle 9.7.1.
- Windows 11.
- `compileJava`: BUILD SUCCESSFUL.
- `clean compileJava`: BUILD SUCCESSFUL.
- `seedBench`: BUILD SUCCESSFUL.
- `build`: BUILD SUCCESSFUL.
- `test`: BUILD SUCCESSFUL.
- `installDist`: BUILD SUCCESSFUL.
- `jps -lv`: confirmed -Xms512m and -Xmx512m.
- GET /books: 10,000 books.
- GET /books/1: Book 1.
- GET /members: 1,000 members.
- GET /loans: 5,000 loans.
- GET /loans/overdue: 1,000 overdue loans.
- GET /reservations: 1,000 reservations.
- book-ids.csv: 10,001 lines, including the header.
- gRPC member retrieval: verified.
- Default database: 3 books and 3 members.
- Benchmark database exclusion: verified with git check-ignore.

**Troubleshooting:**

The first execution of seedBench failed because Java could not find the main method in the compiled BenchmarkSeed class.

The issue was resolved by cleaning and recompiling the project, inspecting the compiled class using javap, and executing seedBench again.

No source code modifications were required to resolve this issue.

**Architectural considerations:**

- The benchmark database is independent of the demo database.
- No new runtime dependencies were introduced.
- The existing REST and gRPC implementations were preserved.
- No pagination, compression, or caching technique was implemented.
- The performance baseline remains pending.

---
## Commit 22 — JMeter Benchmark Configuration

**Model:** GPT-6.2

**Exact prompt:**

Comencemos con el Commit 22 del Stage 4 de The-Library. Basándonos en el documento refactor.stage-4.pdf, configura el plan de pruebas de Apache JMeter, incorporando los cuatro endpoints REST, los identificadores del CSV y los parámetros de concurrencia.

Explica la configuración de las herramientas y establece un protocolo de medición reproducible.

**Files changed:**
- docs/bench/library.jmx
- docs/prompts-stage-4.md

**Objective:**

Configure a reproducible JMeter benchmark plan following the requirements established in refactor.stage-4.pdf.

**Implementation:**

- Installed Apache JMeter 5.6.3.
- Created the benchmark plan using the JMeter GUI.
- Configured parameterized concurrency, ramp-up and duration.
- Configured HTTP Request Defaults and HTTP Header Manager.
- Added the Accept-Encoding: gzip header.
- Configured CSV Data Set Config using book-ids.csv.
- Configured the four required REST endpoints.
- Enabled HTTP KeepAlive.
- Added Summary Report and Aggregate Report.
- Saved the test plan as docs/bench/library.jmx.

**Validation:**

- Apache JMeter 5.6.3.
- Java 21.0.2.
- JMX configuration reviewed successfully.
- JVM heap: -Xms512m -Xmx512m.
- Benchmark database: 10,000 books.
- Smoke test: 1 thread, 10 seconds.
- Total requests: 148.
- Successful requests: 148.
- Failed requests: 0.
- Error rate: 0%.
- APDEX: 1.000.
- JTL file generated successfully.
- HTML dashboard generated successfully.

**Smoke test results:**

| Endpoint | Samples | Average (ms) | p50 (ms) | p95 (ms) | p99 (ms) | RPS | Error rate |
|---|---:|---:|---:|---:|---:|---:|---:|
| GET /books | 37 | 57.27 | 48.00 | 121.60 | 154.00 | 3.82 | 0% |
| GET /books/{id} | 37 | 2.78 | 3.00 | 5.20 | 7.00 | 3.87 | 0% |
| GET /members | 37 | 6.51 | 6.00 | 13.20 | 15.00 | 3.87 | 0% |
| GET /loans/overdue | 37 | 198.08 | 181.00 | 294.90 | 303.00 | 3.80 | 0% |

**Troubleshooting:**

The initial smoke test returned a 100% error rate because
the application server was not running.

The problem was diagnosed using jps, Test-NetConnection
and Invoke-RestMethod.

After starting the application with the benchmark database,
all 148 requests completed successfully.

**Architectural considerations:**

- No Java source code was modified.
- No runtime dependencies were introduced.
- The existing REST and gRPC architecture was preserved.
- No performance optimization was implemented.
- Preliminary results were stored outside the repository.
- Smoke test results are not part of the official baseline.

---
