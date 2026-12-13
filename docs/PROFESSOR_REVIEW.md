# Professor Review

## Strict source review

**Provisional mark: 81 / 100.** This review includes source inspection, a passing backend test/package build, passing H2 repository integration, application-context startup, and MockMvc API-flow checks, a passing React production build, and a clean npm audit. A live MySQL application run and browser end-to-end check are still outstanding.

| Evaluation area | Mark | Review |
|---|---:|---|
| Java fundamentals | 17 / 20 | Private fields, constructors, methods, enums, collections, packages, exception handling, and repository-backed persistence are visible in actual features. Maven compilation and tests pass. |
| Four OOP pillars | 18 / 20 | Encapsulation is consistent. `User` → `Student`/`Admin`, overridden permissions, the service interfaces, and the abstract user base are directly connected to application behavior. The team should be ready to justify why these types belong in the domain model. |
| Inheritance and polymorphism | 9 / 10 | `User` references dispatch to student/admin `canManage` implementations. The JPA single-table discriminator is understandable and avoids separate identity tables. |
| Database connectivity | 13 / 15 | Flyway schema, JPA repositories, MySQL driver, foreign keys, indexes, enum columns, and transaction handling are present. The repository mapping passes on H2; a live MySQL run is still needed to verify the migration and Hibernate validation together. |
| Exception handling | 8 / 10 | Custom not-found, business-rule, and duplicate-request errors map to HTTP responses. Authentication and authorization failures still use Spring Security's default response handling. |
| Readability | 8 / 10 | The layered package structure and service names are clear. A few services carry several workflow steps and should be traced slowly during a viva. |
| Functional completeness | 8 / 10 | The core listing, search, borrow, exchange, donation, return, notification, and admin monitoring paths are implemented. Profile editing, issue-report tickets, refresh tokens, images, and admin account suspension are outside this mini-project scope. |

## Strengths to demonstrate

- Trace a listing from `BookController` → `BookCatalogService` → `BookRepository` → MySQL.
- Trace borrow, donation, and exchange requests from `BookRequestService.create` through owner notification and their completion paths.
- Explain how `BookRequest.owner` preserves the original listing owner after book ownership changes.
- Explain how the book row lock protects duplicate-request checks and prevents conflicting approvals from both succeeding.
- Explain the difference between application-level duplicate checks and the database unique email constraint.

## Questions the professor should ask

1. Why does `Student` inherit from `User` instead of duplicating name and email?
2. What exact behavior changes when `actor` is an `Admin` rather than a `Student`?
3. What is the difference between JPA and JDBC in this project?
4. Why is the `Book` status changed in a transaction with the request status?
5. What would happen if an exchange offer becomes unavailable before approval?
6. Why is a transferred listing kept in the database instead of deleted?
7. Which tests were run, and which ones need a local database?

## Submission gate

Before claiming this application runs successfully against the intended database, install MySQL and verify:

```sh
cd backend && mvn test && mvn package
cd ../frontend && npm install && npm run build
```

Then start it with MySQL and verify registration, login, search, each request type, return, notifications, and admin authorization from a browser or API client. Do not describe the MySQL runtime or end-to-end behavior as verified until those checks pass.
