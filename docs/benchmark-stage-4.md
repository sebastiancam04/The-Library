# REST API Performance Report

## 1. Objective and hypothesis

Measure how GET /books behaves at 1, 10, 50 and 100 concurrent users, then test one REST performance change. The primary metric and hypothesis are stated in Section 6.

## 2. Environment

| Item | Value |
|---|---|
| OS | Windows 11 Home Single Language 64-bit, 10.0.26200 |
| CPU | AMD Ryzen 7 5700U with Radeon Graphics, 8 cores / 16 logical processors |
| RAM | 13.85 GiB visible to Windows. About 6.6 GiB available during the preflight |
| Power | AC, Windows Balanced power plan |
| Java / Gradle | OpenJDK 27 for the server. OpenJDK 21.0.2 for JMeter and Gradle Wrapper 9.7.1 |
| JVM flags | `-Xms512m -Xmx512m` |
| Javalin / SQLite JDBC | 7.2.3 / 3.53.4.0 |
| JMeter / Apache Bench | JMeter 5.6.3 / Apache Lounge 2.4.71, reporting ApacheBench 2.3 |
| Dataset | 10,000 books, 1,000 members, 5,000 loans (1,000 overdue), 1,000 reservations |
| REST port | 7070, loopback |

The server and one load generator at a time ran on the same laptop. IntelliJ IDEA and Edge were closed, and the Gradle daemon was stopped during measurements.

## 3. Dataset

`seedBench` produces the synthetic fixture and [book-ids.csv](bench/book-ids.csv). `DB_URL=jdbc:sqlite:database-bench.db` selects the fixture. The default URL selects `database.db`. The fixture is for measurement. The generated loans do not reduce book availability.

- DB SHA-256: `A24288CA713FB26CF2CDE9F6DE1F5D4E61896FF2C20FCA66EF610CD75B6A5F3E`
- CSV SHA-256: `08AFB58208E603BEE91801CF22BBD827D19E4F357EF12AE1ADDE0086D2E12808`

## 4. Method

The baseline used the application at commit `c248841`. The after phase used the application at commit `2a8ed5e`. From the project root, use `./gradlew installDist` and `./gradlew --stop` with Java 21. On Windows set `$env:DB_URL = 'jdbc:sqlite:database-bench.db'` and set `JAVA_HOME` to OpenJDK 27 in the server terminal. Start `build/install/library/bin/library.bat`. Start a fresh process at each concurrency level and verify its heap with `jps -lv`. Warm that process with one Apache Bench run (500 requests, concurrency 10) and one JMeter run (60 seconds at the measured concurrency). Run three measured JMeter repetitions followed by three measured Apache Bench repetitions on the same process. Then stop it.

```powershell
ab -k -n 500 -c 10 -H "Accept-Encoding: gzip" http://localhost:7070/books
jmeter -n -t docs/bench/library.jmx -Jthreads=10 -Jramp=0 -Jduration=60 -l docs/bench/baseline/results-c10-run1.jtl -e -o docs/bench/baseline/report-c10-run1
ab -k -n 2000 -c 10 -H "Accept-Encoding: gzip" http://localhost:7070/books
```

Use fresh JTL and dashboard paths for each run. Apache Bench targets `GET /books`. The JMeter plan also cycles through `GET /books/{id}`, `GET /members`, and `GET /loans/overdue`. It takes book IDs from the CSV and sends `Accept-Encoding: gzip`. Measured JMeter runs used zero ramp-up, 60 seconds and HTTP KeepAlive. Discard any run with errors and retain only valid runs in the official evidence folders. All reported JMeter values use the `GET /books` label. Response bytes are the mean of the JTL `bytes` field per run, which includes HTTP overhead with the sampler settings used here. Apache Bench's document length is a separate body measurement.

The initial concurrency-1 set was archived outside the official evidence after the laptop switched from battery to AC during Apache Bench. A subsequent Java 21.0.2 sweep on AC hit Java heap space errors during JSON serialization in both Apache Bench trials at concurrency 50. A separate OpenJDK 27 diagnostic at concurrency 100 completed 2,000 Apache Bench requests with zero failures and a 512 MiB heap. We archived the Java 21 measurements and repeated every official level with OpenJDK 27 on AC. The DB fingerprint matched the original between server processes.

At concurrency 100, zero-ramp JMeter runs with unrestricted CPU affinity had loopback connection refusals clustered at startup. Failed runs are archived separately. For both phases, the JMeter launcher used affinity mask `0x100` at concurrency 100. This kept 100 threads and ramp-up 0. The server, Apache Bench, and JMeter at levels 1, 10 and 50 used their normal affinity. To reproduce the concurrency-100 launch from Command Prompt, prefix the JMeter arguments with `start "" /b /wait /affinity 100 cmd.exe /d /c jmeter.bat`. The CPU mask is hexadecimal. Use the same mask for the warm-up.

## 5. Baseline results

### JMeter (GET /books)

Values are median [minimum–maximum] across three runs.

| C | RPS | Mean ms | p50 ms | p95 ms | p99 ms | Bytes | Errors % |
|---:|---:|---:|---:|---:|---:|---:|---:|
| 1 | 6.78 [6.78–6.79] | 29.40 [29.35–29.53] | 29.00 [29.00–29.00] | 31.00 [31.00–31.00] | 32.94 [31.00–33.00] | 83057.00 [83057.00–83057.00] | 0.00 [0.00–0.00] |
| 10 | 2.70 [2.53–3.03] | 771.52 [696.89–847.13] | 763.50 [660.50–850.50] | 1100.60 [1069.30–1138.00] | 1195.61 [1186.26–1199.35] | 83057.00 [83057.00–83057.00] | 0.00 [0.00–0.00] |
| 50 | 3.39 [3.31–3.47] | 2839.48 [2758.50–2960.89] | 2851.50 [2694.50–2976.50] | 4031.50 [4011.00–4155.65] | 4681.31 [4543.99–4978.23] | 83057.00 [83057.00–83057.00] | 0.00 [0.00–0.00] |
| 100 | 3.43 [3.39–3.43] | 5816.69 [5750.09–6048.23] | 5795.00 [5573.00–5824.00] | 7805.70 [7611.65–7904.00] | 9039.85 [8827.93–9480.43] | 83057.00 [83057.00–83057.00] | 0.00 [0.00–0.00] |

### Apache Bench (GET /books)

Values are median [minimum–maximum] across three runs. Keep-alive gives the median request count.

| C | RPS | p50 ms | p95 ms | p99 ms | Body bytes | Failed | Keep-alive |
|---:|---:|---:|---:|---:|---:|---:|---:|
| 1 | 34.59 [34.47–34.60] | 29.00 [29.00–29.00] | 30.00 [30.00–30.00] | 32.00 [31.00–33.00] | 82888.00 [82888.00–82888.00] | 0 | 0 |
| 10 | 20.65 [20.50–20.69] | 485.00 [484.00–488.00] | 553.00 [553.00–567.00] | 580.00 [576.00–612.00] | 82888.00 [82888.00–82888.00] | 0 | 0 |
| 50 | 25.61 [25.60–25.65] | 1936.00 [1921.00–1942.00] | 2507.00 [2487.00–2540.00] | 2781.00 [2712.00–2784.00] | 82888.00 [82888.00–82888.00] | 0 | 0 |
| 100 | 18.36 [18.23–18.45] | 5431.00 [5393.00–5492.00] | 6245.00 [6243.00–6416.00] | 6642.00 [6593.00–6824.00] | 82888.00 [82888.00–82888.00] | 0 | 0 |

At concurrency 50, the primary endpoint had a median p95 of 4,031.50 ms and a 144.65 ms p95 spread. The p95 increased from 31.00 ms at concurrency 1 while the mean bytes stayed at 83,057. Apache Bench also showed longer tails as concurrency rose. It recorded zero keep-alive requests despite `-k`. The tools differ in connection handling and traffic mix.

## 6. Technique and configuration

**Selected technique: pagination.** At concurrency 50, the API returned 10,000 books per request, with a median p95 of 4,031.50 ms and 83,057 received bytes. The baseline had already responded with `Content-Encoding: gzip` during an explicit header check. Pagination bounds the rows fetched and serialized per request. A cache would remove repeated queries while retaining the full JSON serialization. The hypothesis is that querying the default 20 books in ascending ID order will reduce the p95 of `GET /books` at concurrency 50 by at least 20% and by more than the variation between runs. Response bytes are the secondary metric.

`GET /books` returns a page with `items`, `page`, `size`, and `total`. The default is page 1 with 20 books, and the maximum size is 100. The DAO orders by primary key and applies the limit and offset in SQLite. The browser requests the first 100 books and displays the collection total. The single-book response retains its contract.

## 7. After results

### JMeter (GET /books)

Values are median [minimum–maximum] across three runs.

| C | RPS | Mean ms | p50 ms | p95 ms | p99 ms | Bytes | Errors % |
|---:|---:|---:|---:|---:|---:|---:|---:|
| 1 | 7.46 [7.19–8.54] | 1.77 [1.63–2.03] | 2.00 [2.00–2.00] | 2.00 [2.00–3.00] | 3.00 [3.00–3.00] | 463.00 [463.00–463.00] | 0.00 [0.00–0.00] |
| 10 | 3.06 [2.76–3.18] | 6.51 [6.49–7.14] | 4.00 [4.00–5.00] | 42.00 [40.00–42.00] | 42.00 [40.00–42.00] | 463.00 [463.00–463.00] | 0.00 [0.00–0.00] |
| 50 | 3.02 [2.61–3.08] | 36.50 [36.42–36.86] | 25.00 [23.50–29.00] | 79.00 [74.00–82.00] | 79.00 [74.00–82.00] | 463.00 [463.00–463.00] | 0.00 [0.00–0.00] |
| 100 | 4.00 [3.92–4.00] | 89.84 [79.98–273.58] | 41.50 [39.00–166.50] | 702.50 [186.80–718.55] | 868.98 [729.92–1002.86] | 463.00 [463.00–463.00] | 0.00 [0.00–0.00] |

### Apache Bench (GET /books)

Values are median [minimum–maximum] across three runs. Keep-alive gives the median request count.

| C | RPS | p50 ms | p95 ms | p99 ms | Body bytes | Failed | Keep-alive |
|---:|---:|---:|---:|---:|---:|---:|---:|
| 1 | 1757.40 [1645.88–1793.47] | 1.00 [1.00–1.00] | 1.00 [1.00–1.00] | 1.00 [1.00–2.00] | 330.00 [330.00–330.00] | 0 | 2000 |
| 10 | 4622.64 [4003.31–4757.87] | 2.00 [2.00–2.00] | 4.00 [4.00–4.00] | 5.00 [5.00–5.00] | 330.00 [330.00–330.00] | 0 | 2000 |
| 50 | 4074.47 [3391.00–4142.03] | 11.00 [11.00–14.00] | 23.00 [23.00–27.00] | 31.00 [27.00–32.00] | 330.00 [330.00–330.00] | 0 | 2000 |
| 100 | 3674.60 [3201.78–3806.94] | 24.00 [24.00–29.00] | 51.00 [46.00–55.00] | 61.00 [57.00–68.00] | 330.00 [330.00–330.00] | 0 | 2000 |

All 24 after runs completed with zero errors. Both phases used the unchanged SQLite fixture and JMeter plan. With the same `-k` flag, Apache Bench recorded 2,000 keep-alive requests per after run and zero per baseline run. The difference in observed connection reuse can contribute to the Apache Bench speedup.

## 8. Comparison

The table and charts use medians of three JMeter runs for `GET /books`. The p95 chart uses a logarithmic vertical scale.

| Concurrency | Baseline RPS | After RPS | Baseline p95 (ms) | After p95 (ms) | Baseline bytes | After bytes |
|---:|---:|---:|---:|---:|---:|---:|
| 1 | 6.78 | 7.46 | 31.00 | 2.00 | 83057.00 | 463.00 |
| 10 | 2.70 | 3.06 | 1100.60 | 42.00 | 83057.00 | 463.00 |
| 50 | 3.39 | 3.02 | 4031.50 | 79.00 | 83057.00 | 463.00 |
| 100 | 3.43 | 4.00 | 7805.70 | 702.50 | 83057.00 | 463.00 |

![Throughput vs. concurrency for GET /books](bench/throughput-vs-concurrency.png)

![p95 latency vs. concurrency for GET /books](bench/p95-vs-concurrency.png)

At concurrency 50, p95 fell from **4,031.50 ms to 79.00 ms**. The decrease of **98.04%** is calculated as (baseline − after) / baseline. The absolute change of 3,952.50 ms exceeds both the baseline p95 spread of 144.65 ms and the after spread of 8.00 ms, each computed as maximum minus minimum. At this level, received bytes fell 99.44% and throughput changed from 3.39 to 3.02 RPS. Apache Bench independently showed a p95 change from 2,507 ms to 23 ms under its single-route traffic.

The mixed-plan JMeter throughput for GET /books fell at concurrency 50. The same dashboards show a median p95 for GET /loans/overdue of 15,665.75 ms before and 20,928.95 ms after. Each thread waits for its responses before sending the next request, so delays on the other routes also affect how often it calls GET /books. The measurements establish a large catalogue latency reduction and lower bytes per response. The cause of the change in overdue latency remains undetermined.

As a sanity check using Little's Law, the concurrency-50 baseline throughput and mean latency for `GET /books` give approximately 9.6 simultaneous requests to that endpoint. The JMeter threads also exercise three other routes, so the per-route estimate represents a share of the total concurrency.

## 9. Threats to validity

- The server and load generator share CPU and memory. Local scheduling, laptop temperature, and the Balanced power plan influence latency. The comparisons use the same plugged-in laptop.
- A fresh server and the warm-ups reduce variation from JIT and application startup. OS and SQLite file caches can persist between processes.
- Apache Bench sends only book-list requests. JMeter cycles through four paths, including the overdue route. Tool throughput measures different traffic mixes. The C100 CPU affinity change is held constant between phases and can also influence comparisons across concurrency levels.
- The default page returns 20 books while the baseline returned 10,000. This measures the change in the endpoint contract and the work per request. Retrieving the entire catalogue via successive pages would be a different workload.
- The database is synthetic and traffic uses loopback. Production data, write traffic and actual networks can have different costs.

## 10. Conclusion

Pagination met the 20% target and the dispersion rule. The capped result size reduces the rows queried and the JSON serialized for a typical catalogue request. The seven-test Gradle suite passed. The focused pagination test also failed when the old full-list response was temporarily restored.

## Appendix: raw evidence

- [JMeter plan](bench/library.jmx) and [book identifiers](bench/book-ids.csv).
- [Baseline raw results](bench/baseline/) and [after raw results](bench/after/). Each phase has 12 unmodified JTL files, 12 dashboards and 12 Apache Bench outputs.
- Example dashboards at concurrency 50 for [baseline](bench/baseline/report-c50-run1/index.html) and [after](bench/after/report-c50-run1/index.html). Open `index.html` from a local checkout.
