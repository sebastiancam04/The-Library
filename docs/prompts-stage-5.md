# Stage 5 | Verification

## Verification record

The starting revision was 3b592c4. The working tree was clean. No AGENTS.md, docs/grpc.md or docs/refactor.stage-3.md was present.
The README and Java sources describe the RPCs. All Java paths below start at `src/main/java/cl/ucn/disc/arqsist/library/`.

* App.java:59–85 opens SQLite, calls Database.seedIfEmpty (db/Database.java:68), wires four DAOs and services, and starts gRPC.
* App.java:96–131 registers the HTTP handlers, serves classpath /public at / and starts port 7070. grpc/MemberGrpcService.java defines port 50051.
* MemberClientApp.java:33–48 lists all members before it reads any requested IDs. The browser loads two external stylesheets (src/main/resources/public/index.html:11–12).
* PlantUML rendered all three extracted blocks. Level 3 has 12 components and 23 directed relations including the outer containers.
* Windows, Microsoft OpenJDK 21.0.12.1. Baseline `gradlew.bat build` passed. After B1, `gradlew.bat build installDist --rerun-tasks` reported BUILD SUCCESSFUL in 7s. All seven tests passed.
* In two empty temporary directories run `java -cp "<project>/build/install/library/lib/*" cl.ucn.disc.arqsist.library.App`. Repeat with DB_PATH set to an absolute temporary test.db path and GRPC_BIND_HOST=0.0.0.0. Both files were created. The first log showed DB_PATH=database.db and GRPC_BIND_HOST=127.0.0.1. The second showed the selected path and 0.0.0.0.
* In another process run the same Java command with MemberClientApp instead of App. GRPC_TARGET_HOST logged 127.0.0.1 by default and localhost in the explicit run. Both runs returned three members over HTTP. In each run the CLI printed three records without IDs (exit 0), five with 1 2 (exit 0) and member not found for 9999 (exit 1).
* The Dockerfile cache task passed locally with `gradlew.bat -I <extracted-cache-script> warmCache --offline`. This does not verify a Docker layer.
* Standalone Docker Compose v2.39.4 passed `config -q` and `--profile tools config -q` (exit 0). The service lists were library, then library and member-client. During the initial review the Windows Docker CLI and engine were unavailable. Compose ps and images could not open //./pipe/docker_engine. No image, container or volume was created.

## Acceptance checks

Final run on 2026-12-18, Windows 11, WSL 3.0.5, Docker Engine 29.10.2, Compose 5.8.1. Project `stage5-kviiq8ksp3r` had no prior resources.
Both configuration checks passed again. The standalone image build succeeded. The image ran as uid=999(library).
The /app directory contained bin and lib. The /data directory was empty. No javac or gradle command was found.
The runtime scan of /app and /data found no Java sources, database files, private key files or .env files.
The existing project database was outside the test volume. Only the temporary volume was removed after checking its Compose labels.
The initial Compose v2 validation and the Docker Desktop runtime tests used different versions.
Use a fresh test copy. In PowerShell set `$env:COMPOSE_PROJECT_NAME = 'stage5-' + [guid]::NewGuid().ToString('N')`.
Check `docker compose ls -a` and `docker volume ls` for collisions before the initial `docker compose down -v`.
Before each later volume removal, inspect `docker volume inspect "${env:COMPOSE_PROJECT_NAME}_library-data"`. Verify the project label and disposable test data. Stop if ownership is unclear.
Run `docker build -t library:stage5 .` and `docker run --rm library:stage5 id` for the separate image check. Inspect /app and check that javac, Gradle, source files and local databases are absent.

| Case | Command or action and pass condition | Actual output / exit | Status |
|---|---|---|---|
| 1 | `docker compose up -d --build`, then `docker compose ps` until healthy | Healthy, HTTP 7070 and loopback gRPC 50051 / 0 | Pass |
| 2 | Open http://localhost:7070 in a browser. Record seeded books and members in both tabs. | Browser showed 3 books and 3 members / UI | Pass |
| 3 | `curl.exe http://localhost:7070/members` returns a JSON list. | JSON array with IDs 1, 2 and 3 / 0 | Pass |
| 4 | `docker compose run --rm member-client` prints each member once and exits 0. Repeat with IDs 1 2. | 3 lines without IDs, 5 with IDs 1 2 / 0 for both | Pass |
| 5 | `docker compose run --rm member-client 9999` prints member not found and exits 1. | member not found: Member not found: 9999 / 1 as expected | Pass |
| 6 | Register Stage5Test with stage5@example.org in Members. Run `docker compose down`, then `docker compose up -d`. Reload and verify the record. | Member 4 Stage5Test remained visible after recreation / 0 | Pass |
| 7 | Check volume ownership. Run `docker compose down -v`, then `docker compose up -d`. Compare with case 2. | Books and members matched the original JSON files byte for byte / 0 | Pass |
| 8 | `docker compose exec library id` shows a nonzero UID. | uid=999(library) gid=999(library) / 0 | Pass |
| 9 | `Measure-Command { docker compose stop library }` takes under 10 seconds. Check `docker compose logs library` for stopping the gRPC server and stopping the web server. | 0.988 s, both shutdown messages present / 0 | Pass |
| 10 | Add one Java comment in the test copy. Run `docker compose --progress plain build` and check warmCache for CACHED. Undo only that comment. | Step #13 warmCache CACHED, source copied again, original image rebuilt / 0 | Pass |
| 11 | Run `docker compose up -d` without profiles. Verify only library starts with `docker compose ps -a`. | Only library appeared in ps -a --services / 0 | Pass |
| 12 | `docker image ls library:stage5` must report less than 400 MB. Record the size in README.md. | CONTENT SIZE 141 MB, DISK USAGE 490 MB / 0 | Pass by image size. Disk usage exceeds 400 MB. |

After the checks, verify ownership again and remove only the temporary project with `docker compose down -v`.

The final build, healthy server and three-member client were checked again after the cache test. No test volume remained.

### Image size verification

Docker Engine 29.10.2 lists two values for case 12. CONTENT SIZE is 141 MB. DISK USAGE is 490 MB.
For image fbdf1d0e82bb, the eight layers total 140,898,932 compressed bytes and 336,373,248 uncompressed bytes.
Both sizes are under 400,000,000 bytes. The local disk footprint is above that threshold.
The result uses image size. An assessment based on DISK USAGE would give a different result.

To reproduce, export the image with `docker image save -o library.tar library:stage5` outside the repository.
Read the Layers list in manifest.json. Sum the stored lengths of those blobs, then sum their lengths after gzip decompression.
Exclude manifest and configuration files from both totals.

### Pre-publication check

The Gradle build executed all 15 tasks again. Seven tests passed, with no failures, errors or skips.
All three PlantUML sources rendered again. Both Compose configuration checks passed.
In the isolated project `s5finalkaspyp55k3`, `docker compose up -d --wait --no-build` reported a healthy service.
The server ran as UID 999. GET /members and the client each returned three members. The client exited 0.
The temporary project and its verified test volume were removed.
