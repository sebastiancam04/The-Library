# AI Prompt Log — Stage 4

## Commit 21 — Benchmark Dataset and Database Switch

**Model:** `GPT-6.2`

**Exact prompt**

```text
Comencemos con el Commit 21 del Stage 4 de The-Library. Basándonos en el documento refactor.stage-4.pdf, implementa el dataset experimental, la tarea seedBench, la variable DB_URL y la configuración del heap de la JVM.
```

**Files changed**

- `src/main/java/cl/ucn/disc/arqsist/library/bench/BenchmarkSeed.java`
- `build.gradle`
- `src/main/java/cl/ucn/disc/arqsist/library/App.java`
- `.gitignore`
- `docs/bench/book-ids.csv`
- `docs/prompts-stage-4.md`

**Objective**

Implement the benchmark infrastructure following Changes 1 and 5 of the official refactor.stage-4.pdf document.

Generate an independent SQLite benchmark database containing 10,000 books, 1,000 members, 5,000 loans, including 1,000 overdue loans, and 1,000 reservations.

Configure the seedBench Gradle task, externalize database selection through the DB_URL environment variable, and establish a fixed JVM heap of 512 MB.

Preserve the existing REST and gRPC architecture without introducing any performance optimization before collecting the baseline.

**Implementation**

- Created BenchmarkSeed.java following the official document.
- Used a single transaction to insert 17,000 records.
- Registered the seedBench Gradle task.
- Configured JVM arguments -Xms512m and -Xmx512m.
- Implemented database selection through DB_URL.
- Preserved database.db as the default database.
- Excluded database-bench.db and auxiliary files from Git.
- Generated book-ids.csv containing 10,000 book identifiers.
- Preserved the existing REST and gRPC functionality.

**Validation**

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

**Troubleshooting**

The first execution of seedBench failed because Java could not find the main method in the compiled BenchmarkSeed class.

The issue was resolved by cleaning and recompiling the project, inspecting the compiled class using javap, and executing seedBench again.

No source code modifications were required to resolve this issue.

**Architectural considerations**

- The benchmark database is independent of the demo database.
- No new runtime dependencies were introduced.
- The existing REST and gRPC implementations were preserved.
- No pagination, compression, or caching technique was implemented.
- The performance baseline remains pending.

---

## Commit 22 — JMeter Benchmark Configuration

**Model:** `GPT-6.2`

**Exact prompt**

```text
Comencemos con el Commit 22 del Stage 4 de The-Library. Basándonos en el documento refactor.stage-4.pdf, configura el plan de pruebas de Apache JMeter, incorporando los cuatro endpoints REST, los identificadores del CSV y los parámetros de concurrencia.

Explica la configuración de las herramientas y establece un protocolo de medición reproducible.
```

**Files changed**

- `docs/bench/library.jmx`
- `docs/prompts-stage-4.md`

**Objective**

Configure a reproducible JMeter benchmark plan following the requirements established in refactor.stage-4.pdf.

**Implementation**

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

**Validation**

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

**Smoke test results**

| Endpoint | Samples | Average (ms) | p50 (ms) | p95 (ms) | p99 (ms) | RPS | Error rate |
|---|---:|---:|---:|---:|---:|---:|---:|
| GET /books | 37 | 57.27 | 48.00 | 121.60 | 154.00 | 3.82 | 0% |
| GET /books/{id} | 37 | 2.78 | 3.00 | 5.20 | 7.00 | 3.87 | 0% |
| GET /members | 37 | 6.51 | 6.00 | 13.20 | 15.00 | 3.87 | 0% |
| GET /loans/overdue | 37 | 198.08 | 181.00 | 294.90 | 303.00 | 3.80 | 0% |

**Troubleshooting**

The initial smoke test returned a 100% error rate because
the application server was not running.

The problem was diagnosed using jps, Test-NetConnection
and Invoke-RestMethod.

After starting the application with the benchmark database,
all 148 requests completed successfully.

**Architectural considerations**

- No Java source code was modified.
- No runtime dependencies were introduced.
- The existing REST and gRPC architecture was preserved.
- No performance optimization was implemented.
- Preliminary results were stored outside the repository.
- Smoke test results are not part of the official baseline.

---

## Commit 23 — Apache Bench Baseline

**Execution model:** `gpt-6.2-sol`

**Prompt supplied for this commit**

```text
Comencemos con el Commit 23 del Stage 4 de The-Library. Configura Apache Bench y ejecuta las pruebas de rendimiento con concurrencias de 1, 10, 50 y 100, respetando el protocolo establecido en refactor.stage-4.pdf.

Conserva las evidencias originales, explica las métricas obtenidas y coordina las mediciones con JMeter para garantizar un baseline reproducible.
```

**Files changed**

- `docs/bench/baseline/ab-books-c{concurrency}-run{number}.txt` (12 original Apache Bench outputs).
- `docs/bench/.gitattributes`.
- `docs/prompts-stage-4.md`.

---

## Commit 24 — JMeter Baseline and Initial Report

**Execution model:** `gpt-6.2-sol`

**Prompt supplied for this commit**

```text
Comencemos con el Commit 24 del Stage 4 de The-Library. Consolida y valida las mediciones del baseline recopiladas mediante JMeter, respetando las concurrencias, repeticiones y condiciones experimentales establecidas en refactor.stage-4.pdf.

Analiza el throughput, los percentiles p50, p95 y p99, los bytes por respuesta, la tasa de errores y la dispersión de las mediciones.

Documenta los resultados en docs/benchmark-stage-4.md y selecciona exclusivamente una técnica de optimización, justificando su elección mediante la evidencia experimental obtenida.
```

**Files changed**

- `docs/bench/baseline/results-c{concurrency}-run{number}.jtl` and matching dashboard directories.
- `docs/benchmark-stage-4.md`.
- `docs/prompts-stage-4.md`.

---

## Commit 25 — REST Performance Optimization

**Execution model:** `gpt-6.2-sol`

**Prompt supplied for this commit**

```text
Comencemos con el Commit 25 del Stage 4 de The-Library. Basándonos en los resultados del baseline y en refactor.stage-4.pdf, implementa exclusivamente la técnica de optimización seleccionada en el Commit 24.

Presenta los archivos completos, explica las decisiones arquitectónicas y verifica el cumplimiento del contrato establecido por el profesor, manteniendo la compatibilidad con las funcionalidades existentes.

No implementes técnicas adicionales ni modificaciones innecesarias que puedan alterar la validez de las mediciones experimentales.
```

**Files changed**

- `src/main/java/cl/ucn/disc/arqsist/library/dao/BookDao.java`.
- `src/main/java/cl/ucn/disc/arqsist/library/service/BookService.java`.
- `src/main/java/cl/ucn/disc/arqsist/library/model/Page.java`.
- `src/main/java/cl/ucn/disc/arqsist/library/controller/BookController.java`.
- `src/main/resources/public/app.js`.
- `docs/prompts-stage-4.md`.

---

## Commit 26 — Performance Technique Test

**Execution model:** `gpt-6.2-sol`

**Prompt supplied for this commit**

```text
Comencemos con el Commit 26 del Stage 4 de The-Library. Desarrolla la prueba automatizada correspondiente a la técnica de optimización implementada.

Verifica los casos de aceptación establecidos en refactor.stage-4.pdf, comprueba que la prueba detecte la ausencia o el funcionamiento incorrecto de la técnica y garantiza la compatibilidad con las pruebas existentes.

Presenta los archivos completos, explica los escenarios de prueba y verifica los resultados mediante Gradle.
```

**Files changed**

- `src/test/java/cl/ucn/disc/arqsist/library/BookPaginationTest.java`.
- `docs/prompts-stage-4.md`.

---

## Commit 27 — After Benchmark and Performance Comparison

**Execution model:** `gpt-6.2-sol`

**Prompt supplied for this commit**

```text
Comencemos con el Commit 27 del Stage 4 de The-Library. Repite las mediciones de Apache Bench y JMeter utilizando las mismas condiciones experimentales del baseline.

Compara los resultados Before y After mediante las medianas, mínimos, máximos, percentiles, throughput, bytes por respuesta y tasa de errores.

Genera los dos gráficos requeridos por refactor.stage-4.pdf y verifica que la métrica principal presente una mejora mínima del 20% con concurrencia 50, superior a la dispersión de las mediciones.

Completa el informe de rendimiento, incluyendo la interpretación de resultados, las amenazas a la validez y las conclusiones del experimento.
```

**Files changed**

- `docs/bench/after/` (12 original JTLs, 12 dashboards and 12 Apache Bench outputs).
- `docs/bench/throughput-vs-concurrency.png`.
- `docs/bench/p95-vs-concurrency.png`.
- `docs/benchmark-stage-4.md`.
- `docs/prompts-stage-4.md`.

---

## Commit 28 — Final Stage 4 Audit

**Execution model:** `gpt-6.2-sol`

**Prompt supplied for this commit**

```text
Comencemos con el Commit 28, correspondiente a la auditoría final del Stage 4 de The-Library.

Revisa exhaustivamente la implementación, las evidencias experimentales y el cumplimiento de la rúbrica de 40 puntos establecida en refactor.stage-4.pdf.

Actualiza el README, verifica el registro completo y literal de prompts, los errores arquitectónicos, las pruebas automatizadas y el informe de rendimiento.

Identifica posibles omisiones, evalúa el proyecto de manera exigente según la rúbrica del profesor y prepara el cierre definitivo del Stage 4 sin introducir cambios innecesarios.
```

**Files changed**

- `README.md`.
- `docs/stage-4-audit.md`.
- `docs/prompts-stage-4.md`.
