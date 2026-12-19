# The Library | Architecture at Stage 5

## A1. System context

```plantuml
@startuml
!include <C4/C4_Context>
title Level 1 | The Library and its users
Person(staff, "Librarian", "Manages the collection and circulation.")
Person(operator, "Member lookup operator", "Checks member records from the command line.")
System(sys, "The Library", "Tracks books, members, loans and reservations.")
System_Ext(css, "jsDelivr", "Distributes the Bulma stylesheet.")
System_Ext(icons, "cdnjs", "Distributes Font Awesome styles and fonts.")
Rel(staff,sys,"Registers members and manages books and loans")
Rel(operator,sys,"Lists members and checks IDs")
Rel(sys,css,"Loads page styles")
Rel(sys,icons,"Loads icons")
SHOW_LEGEND()
@enduml
```

The same person can perform both roles. Borrowers are records, with no separate login or workflow (README lines 8–32, 226–241).
MemberClientApp belongs to the system because the project ships the lookup tool and defines its calls.
SQLite also belongs inside because the application owns its schema and file.
Only the browser contacts the two asset providers (public/index.html lines 11–12).

## A2. Containers

```plantuml
@startuml
!include <C4/C4_Container>
title Level 2 | The Library at runtime
System_Ext(css, "jsDelivr", "Serves Bulma.")
System_Ext(icons, "cdnjs", "Serves Font Awesome.")
System_Boundary(lib, "The Library") {
 Container(ui, "Browser UI", "HTML, CSS, JavaScript", "Displays forms and tables.")
 Container(cli, "Member CLI", "Java 21, grpc-java", "Lists members and reads IDs.")
 Container_Boundary(jvm, "Application process | one JVM") {
  Container(rest, "Web server", "Java 21, Javalin 7", "Serves /public and the REST API.")
  Container(rpc, "Member server", "Java 21, grpc-java", "Exposes member operations.")
 }
 ContainerDb(db, "Library database", "SQLite", "Stores circulation and catalogue records.")
}
Rel(ui,css,"Fetches Bulma","HTTPS 443")
Rel(ui,icons,"Fetches styles and fonts","HTTPS 443")
Rel(ui,rest,"Loads HTML and JS, uses REST","HTTP / JSON 7070")
Rel(cli,rpc,"Lists and retrieves members","gRPC / protobuf 50051")
Rel(rest,db,"Reads and writes through services","ORMLite / JDBC, local file")
Rel(rpc,db,"Reads and registers members via services","ORMLite / JDBC, local file")
SHOW_LEGEND()
@enduml
```

Both servers share one MemberService and see the same committed data without replication.
A JVM failure stops both APIs. App.java wires both servers and mounts classpath resources at the web root.

| C4 container | Compose service |
|---|---|
| Browser UI | None. Runs on the user's device. |
| Web server | `library` |
| Member server | `library` |
| Library database | `library-data` volume under /data in `library` |
| Member CLI | `member-client` on demand |
