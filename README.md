# Library Management System

Production-quality Java Swing application for managing a library catalog with MySQL persistence.

**Database:** `library_management`

## Architecture

```
main/          → Application entry point
ui/            → Swing presentation layer (no SQL)
service/       → Business logic and validation
dao/           → JDBC data access (no Swing)
interfaces/    → Contracts and exceptions
model/         → Domain entities
database/      → Connection utility
utility/       → Validation, dialogs, constants
```

## Prerequisites

- Java 17 or higher
- MySQL Server 8.x / 9.x
- Maven 3.8+ (optional)

## Database Setup

```bat
setup-db.bat your_mysql_password
```

Or run manually:

```bat
mysql -u root -p < sql/library_management.sql
```

## Build & Run

```bat
build.bat
run.bat
```

On first launch, enter MySQL credentials in the connection dialog if needed.
Credentials are saved to `%USERPROFILE%\.library-management\database.properties`.

## Features

- Add New Book (validates all fields, prevents duplicate IDs)
- Search Book by ID
- Issue Book (confirmation dialog, prevents issuing unavailable books)
- Return Book (confirmation dialog, prevents returning available books)
- Display Available Books with auto-refreshing JTable

## OOP Highlights

- **Encapsulation** — private fields in domain entities
- **Abstraction** — `BookRepository`, `LibraryService` interfaces
- **Inheritance** — `Book extends LibraryEntity`, `BookDAO extends AbstractDAO`
- **Polymorphism** — UI depends on `LibraryService` interface
- **Constructor overloading** — `Book`, `BookService`

See [EVALUATION_CHECKLIST.md](EVALUATION_CHECKLIST.md) for full rubric audit.
