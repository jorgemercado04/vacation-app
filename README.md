# Vacation Request App

[![Build](https://github.com/jorgemercado04/vacation-app/actions/workflows/ci.yml/badge.svg)](https://github.com/jorgemercado04/vacation-app/actions/workflows/ci.yml)

A console app for requesting and approving vacation days, built with **Java 21, Maven, plain JDBC and SQLite**. No frameworks: the database layer, transactions and business rules are written by hand to learn how they work underneath.

Employees request days off, HR approves or rejects them, and every balance change goes through one database transaction together with its audit log entry.

## Features

- Request vacation by date range. Only working days (Mon–Fri) are counted
- Days are **reserved** when a request is created, **confirmed** on approval and **released** on reject or cancel
- Overlapping requests and requests with more days than are left are rejected
- HR approves or rejects requests from every department, but never their own
- HR creates users, deactivates them, assigns ranks and sets yearly balances
- Every admin and approval action is written to an audit log
- Passwords are stored as PBKDF2 hashes (600,000 iterations, random salt)

## Permissions

| Action | EMPLOYEE | ADMIN_HR |
|---|:---:|:---:|
| See own balance and requests | ✅ | ✅ |
| Create and cancel own requests | ✅ | ✅ |
| See pending / all / department requests | | ✅ |
| Approve or reject a request | | ✅ (not their own) |
| Create and deactivate users | | ✅ (not themselves) |
| Assign ranks | | ✅ (not their own) |
| Set balances | | ✅ |
| Read the audit log | | ✅ |

Inactive users can't log in, request or approve.

## Architecture

```mermaid
flowchart TD
    Main --> ConsoleApp
    ConsoleApp --> VacationService
    ConsoleApp --> AdminService
    VacationService --> TransactionRunner
    AdminService --> TransactionRunner
    VacationService --> DAOs["DAO interfaces"]
    AdminService --> DAOs
    DAOs --> Sqlite["SQLite DAO classes (JDBC)"]
    TransactionRunner --> ConnectionFactory
    Sqlite --> DB[("vacation.db")]
    ConnectionFactory --> DB
```

- **Services** hold the business rules and own the transactions. `TransactionRunner` opens a connection, runs the work, then commits, or rolls back on any error.
- **DAOs** take the `Connection` as a parameter, so several DAO calls share one transaction.
- **Model** classes check their own state, for example a request can only be approved while it is `PENDING`.
- The schema uses SQLite `STRICT` tables, foreign keys, `CHECK` constraints and WAL mode.

The UML diagram is in [`docs/uml-diagram.pdf`](docs/uml-diagram.pdf).

```
src/main/java/com/vacationapp/
├── Main.java
├── console/      ConsoleApp (menu)
├── service/      VacationService, AdminService
├── dao/          DAO interfaces
│   └── sqlite/   JDBC implementations
├── db/           ConnectionFactory, DatabaseInitializer, TransactionRunner
├── model/        User, Rank, Department, VacationBalance, VacationRequest, AuditLog
└── util/         WorkingDays, PasswordHasher
src/main/resources/
├── schema.sql
└── seed.sql
```

## How to run

You need **Java 21** and **Maven 3.9+**.

```bash
git clone https://github.com/jorgemercado04/vacation-app.git
cd vacation-app
mvn compile exec:java
```

On the first run the app creates `data/vacation.db` and fills it with sample data. To start over, delete the database:

```bash
rm data/vacation.db*
```

To use another database file, set `VACATION_DB_PATH` before running.

### Sample users

Log in with an employee ID:

| ID | Name | Rank | Department |
|---|---|---|---|
| E001 | Elena Poniatowska | ADMIN_HR | Human Resources |
| E002 | Octavio Paz | ADMIN_HR | Human Resources |
| E003 | Gabriel García Márquez | EMPLOYEE | Engineering |
| E004 | Isabel Allende | EMPLOYEE | Sales |
| E005 | Jorge Luis Borges | EMPLOYEE | Engineering |
| E006 | Gabriela Mistral | EMPLOYEE | Marketing |
| E007 | Juan Rulfo | EMPLOYEE | Sales (inactive) |

### Example session

An employee asks for a week off, then HR approves it:

```
Employee ID (empty to exit): E004
Hello Isabel Allende (EMPLOYEE, Sales)

--- My vacations ---
 1. My balance
 2. My requests
 3. New request
 4. Cancel a request
 0. Switch user
Option: 3
Start date (YYYY-MM-DD): 2026-12-14
End date (YYYY-MM-DD): 2026-12-18
Reason (optional): Trip to Valparaiso
Request 7 created: 5 working days, status PENDING

Balance 2026 for Isabel Allende
  Annual days:  12
  Carried over: 0
  Used:         0
  Pending:      5
  Remaining:    7

Option: 0

Employee ID (empty to exit): E001
Hello Elena Poniatowska (ADMIN_HR, Human Resources)
...
Option: 6

ID   Employee                 Start       End         Days  Status     Reviewed by
5    Gabriela Mistral         2026-12-21  2026-12-24  4     PENDING    -
6    Octavio Paz              2026-12-28  2026-12-31  4     PENDING    -
7    Isabel Allende           2026-12-14  2026-12-18  5     PENDING    -
Request ID to approve: 7
Comment (optional): Enjoy
Request 7 approved.
```

## Tests

```bash
mvn test
```

Tests use JUnit 6 and a fresh temporary database for each test. They run on every push with GitHub Actions (see the badge at the top).

## Roadmap

- **Phase 1:** console prototype (this version, `v0.1`)
- **Phase 2:** REST API and a web GUI

Details in [`docs/ROADMAP.md`](docs/ROADMAP.md).
