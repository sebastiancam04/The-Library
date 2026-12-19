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
