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

## A3. Application components

```plantuml
@startuml
!include <C4/C4_Component>
skinparam nodesep 70
skinparam ranksep 90
title Level 3 | The Library application JVM
Container(ui, "Browser UI", "JavaScript", "Submits circulation and catalogue requests.")
Container(cli, "Member CLI", "Java 21", "Reads member records.")
Container_Boundary(server, "Application JVM | Java 21") {
 Component(web, "REST controllers", "Javalin handlers", "Translate requests and responses.")
 Component(adapter, "Member adapter", "grpc-java", "Maps protobuf messages.")
 Component(res, "ReservationService", "Java", "Reserves and fulfils requests.")
 Component(loan, "LoanService", "Java", "Checks books out and processes returns.")
 Component(member, "MemberService", "Java", "Registers and searches members.")
 Component(book, "BookService", "Java", "Manages stock and catalogue pages.")
 Component(policy, "LoanPolicy", "Java", "Defines due dates and fees.")
 Component(rd, "ReservationDao", "ORMLite", "Stores reservations.")
 Component(ld, "LoanDao", "ORMLite", "Stores loans.")
 Component(md, "MemberDao", "ORMLite", "Stores member records.")
 Component(bd, "BookDao", "ORMLite", "Stores and pages books.")
 Component(access, "Database access", "BaseDao, ORMLite, JDBC", "Uses the connection source supplied by Database.")
}
ContainerDb(db, "Library database", "SQLite", "Persists library records.")
Rel(ui,web,"Requests records","HTTP / JSON 7070")
Rel(cli,adapter,"Lists and reads members","gRPC / protobuf 50051")
Rel(adapter,member,"Calls member operations","Java")
Rel(web,res,"Reserves or fulfils","Java")
Rel(web,loan,"Checks out or returns","Java")
Rel_D(web,member,"Registers or lists","Java")
Rel_D(web,book,"Adds or lists","Java")
Rel(member,md,"Queries and inserts","Java")
Rel(res,rd,"Saves and fulfils","Java")
Rel_D(res,ld,"Creates a loan","Java")
Rel_D(res,md,"Looks up borrower","Java")
Rel_D(res,book,"Finds and borrows","Java")
Rel(res,policy,"Gets due date","Java")
Rel(loan,md,"Looks up borrower","Java")
Rel(loan,ld,"Creates and updates","Java")
Rel_D(loan,book,"Borrows and returns","Java")
Rel(loan,policy,"Reads fee and due date","Java")
Rel(book,bd,"Queries and updates","Java")
Rel(rd,access,"Persists reservations","ORMLite")
Rel(ld,access,"Persists loans","ORMLite")
Rel(md,access,"Persists members","ORMLite")
Rel(bd,access,"Persists stock","ORMLite")
Rel(access,db,"Reads and writes","JDBC / local file")
SHOW_LEGEND()
@enduml
```

ReservationService has the most connections (1 incoming, 5 outgoing). The controllers, LoanService and database access each have five.
In `src/main/java/cl/ucn/disc/arqsist/library/service/`, LoanService.java:68 (checkout) and ReservationService.java:80 (reserve) both read MemberDao.findById directly.
ReservationService.fulfill also writes via LoanDao.create (line 148).
Both services change stock through BookService and calculate due dates with LoanPolicy.
