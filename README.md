# Vacation Request App

A Java console application for requesting and approving vacation days, using plain JDBC and a SQLite database.

## Overview

The Vacation Request App simulates how a company handles vacation requests. Employees check their balance and request days off, while HR reviews the requests and manages users.

The project was built without frameworks so that the database layer, transactions and business rules are written by hand. Every change to a request, a balance and the audit log happens in a single database transaction, so the data never ends up half-updated.

## Features

- Log in as any sample employee by their employee ID.
- Check the vacation balance for any year.
- Request vacation by date range. Only working days (Mon–Fri) are counted.
- Cancel pending requests.
- Approve or reject requests as HR.
- Create users, deactivate them, assign ranks and set yearly balances as HR.
- See every admin and approval action in an audit log.

## Technology Stack

| Technology | Purpose |
| --- | --- |
| Java 21 | Application logic |
| JDBC | Communication between Java and SQLite |
| SQLite | Storage of users, balances, requests and audit logs |
| SQL | Schema, constraints and queries |
| Maven | Dependency and project management |
| JUnit | Testing |
| GitHub Actions | Builds the project on every push |

## Business Rules

- Days are **reserved** when a request is created, **confirmed** when it is approved and **released** when it is rejected or cancelled.
- A request can't overlap another pending or approved request.
- A request can't use more days than are left in the balance.
- A request can't span two years.
- Nobody can approve their own request.
- Inactive users can't log in, request or approve.

| Action | EMPLOYEE | ADMIN_HR |
| --- | :---: | :---: |
| See own balance and requests | ✅ | ✅ |
| Create and cancel own requests | ✅ | ✅ |
| See pending / all / department requests | | ✅ |
| Approve or reject requests | | ✅ |
| Create, deactivate users and assign ranks | | ✅ |
| Set balances and read the audit log | | ✅ |

## Database

The database has six tables: `ranks`, `departments`, `users`, `vacation_balances`, `vacation_requests` and `audit_logs`.

The schema in `schema.sql` uses SQLite `STRICT` tables, foreign keys, `UNIQUE` and `CHECK` constraints, for example a request's end date can't be before its start date. On the first run the app creates `data/vacation.db` and fills it with the sample data in `seed.sql`.

Passwords are never stored as plain text. They are hashed with PBKDF2 and a random salt.

## Java Application

The code is split into layers, each with its own package:

- `model`: the entities, such as `User`, `VacationRequest` and `VacationBalance`.
- `dao`: one interface per table, with its SQLite implementation in `dao/sqlite`. All SQL lives here.
- `service`: `VacationService` and `AdminService` hold the business rules and permission checks.
- `db`: `ConnectionFactory`, `DatabaseInitializer` and `TransactionRunner`, which commits the work or rolls it back if anything fails.
- `console`: `ConsoleApp`, the menu the user interacts with.

### Project Flow

`Console menu` → `Services` → `DAOs` → `JDBC` → `SQLite`

## How to Run

### Requirements

- Java 21
- Maven

### Running the Application

1. Clone or download the repository.
2. Open a terminal in the project folder.
3. Run `mvn compile exec:java`.
4. Log in with one of the sample employee IDs below.

To start over with the original sample data, delete the `data/vacation.db` files and run the app again.

### Sample Users

| ID | Name | Rank |
| --- | --- | --- |
| E001 | Elena Poniatowska | ADMIN_HR |
| E002 | Octavio Paz | ADMIN_HR |
| E003 | Gabriel García Márquez | EMPLOYEE |
| E004 | Isabel Allende | EMPLOYEE |
| E005 | Jorge Luis Borges | EMPLOYEE |
| E006 | Gabriela Mistral | EMPLOYEE |
| E007 | Juan Rulfo | EMPLOYEE (inactive) |
