# Stage 4 Audit

The stage applies pagination to the REST book catalogue. It retains the existing REST and gRPC architecture and adds no runtime dependency. The [benchmark report](benchmark-stage-4.md) records the method, measurements, changes to the experimental setup, comparison, charts, and threats to validity.

## Verification

- The official baseline and after sets each contain 12 JMeter JTLs, 12 matching HTML dashboards, and 12 Apache Bench outputs across concurrencies 1, 10, 50 and 100. All 48 measured runs completed with zero errors. The committed evidence matches the original file bytes.
- The server ran on the same plugged-in Ryzen 7 5700U laptop with OpenJDK 27, a fixed 512 MiB heap, and the original SQLite benchmark file. The JMeter client used the same affinity at concurrency 100 in both phases. The report records the excluded Java 21 and connection-refusal trials.
- Gradle `build` and `test` passed. The seven tests include the existing gRPC tests and the focused `BookPaginationTest`. The pagination test failed at its contract assertion with the original full-list response and passed after restoration.
- The installed distribution passed all eight catalogue acceptance cases plus `GET /books/51`. The browser displayed books 1 through 100 and a catalogue total of 10,000.
- The `seedBench` task ran with its working directory set to an isolated scratch folder. The generated DB and original fixture each have 10,000 books, 1,000 members, 5,000 loans including 1,000 overdue, and 1,000 reservations. The original DB and CSV retained their SHA-256 hashes. Build output, databases and local IDE files stayed outside the Stage 4 commits.
- The report rendered to five A4 pages with both required charts. The README describes the new endpoint contract and points to the protocol and evidence.

## Architecture errors

| Error | Status | Evidence |
|---|---|---|
| #19 No performance baseline | Closed | [Benchmark report](benchmark-stage-4.md) and [raw baseline](bench/baseline/) |
| #20 Unbounded result set | Closed | Page limit, ID ordering, HTTP contract and `BookPaginationTest` |
| #21 No response compression | Unchanged by Stage 4. Absent in the measured baseline | `Content-Encoding: gzip` on baseline `GET /books` |
| #22 No read cache | Open | The paginated reads continue to query SQLite |

## Rubric review

| Criterion | Points | Evidence and status |
|---|---:|---|
| Benchmark data and DB switch | 3 | Verified seed, CSV, DB_URL and fixed heap |
| Baseline protocol | 12 | Verified three repetitions per tool and level, zero errors, raw outputs and computed statistics |
| Technique implementation | 12 | Verified the pagination contract through the installed app and checked the existing suite |
| Technique test | 2 | Verified a failing control with pagination removed and passing results with it restored |
| Before/after report | 5 | Verified both charts and a 98.04% p95 reduction at concurrency 50. The 3,952.50 ms improvement exceeds both observed spreads |
| README | 1 | Updated the endpoint row and Performance section |
| Prompt log | 5 | Recorded this execution verbatim with the actual model ID and files per commit. Preserved the older entries and added the technical planning and diagnostic messages available from the previous chat. The exact model ID and complete transcript for the earlier work were unavailable in the retrieved history |

The technical and documentation evidence supports 35 points. The remaining five depend on the evaluation of the prompt log and the verifiability of its historical coverage. See the [Stage 4 prompt log](prompts-stage-4.md).
