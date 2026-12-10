# Roadmap: Vacation Request App

Java + Maven + plain JDBC + SQLite. Phase 1 is a console prototype; phase 2 adds a REST API and a vibecoded GUI.
Tables follow the domain model: `ranks`, `departments`, `users`, `vacation_balances`, `vacation_requests`, `audit_logs`.

## Phase 1: prototype

### M0 · Planning ✅
- [x] Architecture and stack
- [x] Domain model (UML in `docs/uml-diagram.pdf` + classes)

### M0.5 · Project setup
- [x] Maven folder structure, `com.vacationapp` packages
- [x] Bug fixes and schema-related model changes
- [x] Move the project out of OneDrive to `C:\dev\vacation-app`
- [x] `git init`, `.gitignore`, first commit
- [x] Create GitHub repository and push
- [x] Fill in `pom.xml`: Java 21, `sqlite-jdbc`, JUnit 5
- [x] `mvn compile` works and VS Code recognises the Maven project

### M1 · Schema ← current
- [x] Decision: surrogate `id` keys (`INTEGER PRIMARY KEY`) + `UNIQUE` on natural keys
- [x] Decision: who approves (any approver in the department vs. `departments.manager_id`)
- [x] Decision: balances, store `used_days`/`pending_days` or derive them from requests
- [x] Decision: count calendar days or working days
- [x] `schema.sql`: `ranks`, `departments`, `users`, `vacation_balances`, `vacation_requests`, `audit_logs`
- [x] Constraints: `NOT NULL`, `UNIQUE`, foreign keys, `CHECK` on status and end ≥ start, `ON DELETE` behaviour
- [x] Indexes on foreign keys and on (employee, dates) for the overlap check
- [x] `seed.sql`: ranks, 1–2 departments, 1 admin, 1 manager, 2 employees, their balances
- [ ] Permissions table written up in the README

### M2 · Database infrastructure (JDBC)
- [x] `ConnectionFactory`: DB path configurable via environment variable, `PRAGMA foreign_keys = ON` on every connection
- [x] `DatabaseInitializer`: create `data/`, run `schema.sql`, enable WAL, seed only if the DB is empty
- [x] Smoke test: start the app, `vacation.db` exists and has data

### M3 · DAOs (interface + SQLite implementation each) (JDBC)
- [x ] `RankDao`, `DepartmentDao`
- [ x] `UserDao`: find by id / employeeId / email, by department; insert; update
- [ x] `VacationBalanceDao`: find by (user, year); update
- [ x] `VacationRequestDao`: find by employee / department / status; find overlapping; insert; update status
- [ x] `AuditLogDao`: insert; find all
- [ x] Mapping helpers: `ResultSet` → object, `LocalDate` / `LocalDateTime` / enum ↔ text, generated ids

### M4 · Services
- [ ] Refactor `AdminService` to use DAOs instead of in-memory lists
- [ ] `VacationService`: create, cancel, approve, reject, list (own / team / all)
- [ ] `UserService`: create, deactivate, assign rank, set balance
- [ ] Move role checks out of `VacationRequest` into the services
- [ ] `equals()` / `hashCode()` on entities, based on `id`
- [ ] Password hashing utility (PBKDF2)

### M5 · Business rules + transactions
- [ ] No overlapping requests
- [ ] Enough days left; pending days reserved when a request is created
- [ ] Managers approve only their own department; nobody approves their own request
- [ ] Inactive users can't request or approve
- [ ] Approve + update balance + write audit log in one transaction (commit / rollback)
- [ ] Cancel and reject release pending days
- [ ] Edge case: requests that span a year boundary

### M6 · Tests (JUnit 5, temporary DB)
- [ ] Test setup: fresh DB per test
- [ ] DAO tests: insert / find / update per DAO
- [ ] Service tests: employee creates, manager approves, employee can't approve, self-approval blocked, overlap rejected, not enough days, rollback on failure

### M7 · Console menu
- [ ] Choose the acting user at start
- [ ] Menus per rank: Employee, Manager, Admin
- [ ] Service errors shown as friendly messages

### M8 · README + release
- [ ] What it does, architecture diagram, permissions table, how to run, roadmap
- [ ] Push and tag `v0.1`

## Phase 2: web

### M9 · REST API
- [ ] Choose Spring Boot or Javalin
- [ ] DTOs (never expose `passwordHash`), endpoints per resource
- [ ] Map exceptions to HTTP status codes (400 / 403 / 404 / 409)
- [ ] Real login: sessions or JWT, replacing the "acting user" parameter
- [ ] CORS for the frontend, API tests

### M10 · GUI (vibecoded)
- [ ] Choose React or Thymeleaf
- [ ] Screens: login, my requests, new request, team approvals, admin users
- [ ] Connect to the API, then test the whole flow by hand

### M11 · Optional extras
- [ ] GitHub Actions running tests on every push
- [ ] Docker / deployment
