# Margin — Student Book Exchange

Margin is a Java full-stack mini project for students to list, find, exchange, donate, borrow, and return academic books. The backend owns the business rules and persists data in MySQL; the React client is a thin interface to the REST API.

## Technology

- Java 21, Spring Boot 3.5, Maven
- Spring Web, Spring Security, BCrypt, signed JWT authentication
- Spring Data JPA, Hibernate, JDBC, MySQL, Flyway
- React 18, React Router, Axios, Vite
- JUnit 5, Mockito, Spring Boot Test

## Features

- Student registration, login, and protected student/admin routes
- Admin account creation from environment variables; public registration always creates students
- Book listing, editing, soft removal, paginated search, filters, and allowlisted sorting
- Exchange requests with an offered book, donation requests, and borrowing requests with return dates
- Owner approval/rejection, borrower return confirmation, request history, and in-app notifications
- Live student dashboard and admin student, listing, request, and status summaries
- Flyway-created relational schema with foreign keys and indexes

## Run the backend

Install JDK 21, Maven 3.6.3 or later, and MySQL. Create a local database or allow the JDBC URL below to create it:

```sql
CREATE DATABASE book_exchange CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

From the project root, configure database and JWT values, then start Spring Boot:

```sh
export DB_URL='jdbc:mysql://localhost:3306/book_exchange?serverTimezone=UTC'
export DB_USERNAME='root'
export DB_PASSWORD='your-local-mysql-password'
export JWT_SECRET='replace-this-with-a-random-secret-at-least-32-characters-long'

# Optional: create the first admin account if this email is not already registered.
export ADMIN_EMAIL='admin@campus.edu'
export ADMIN_PASSWORD='choose-a-strong-local-password'
export ADMIN_NAME='Campus Admin'

cd backend
mvn spring-boot:run
```

Flyway applies `backend/src/main/resources/db/migration/V1__initial_schema.sql` at startup. Hibernate validates the schema and does not alter it. If `ADMIN_EMAIL` or `ADMIN_PASSWORD` is absent, no admin account is created. Keep real credentials and JWT secrets out of source control.

The backend listens at `http://localhost:8080`. Configure a different frontend origin with `FRONTEND_ORIGIN` if needed.

## Run the frontend

In a second terminal:

```sh
cd frontend
npm install
npm run dev
```

Vite serves the app at `http://localhost:5173`. To use a different API URL, set `VITE_API_URL` to the backend API root, for example `http://localhost:8080/api`.

## Run checks

```sh
cd backend
mvn test
mvn package

cd ../frontend
npm run build
```

The current backend suite has 11 passing tests: request validation, user permissions, a Spring Data JPA repository integration on H2, full application-context startup, and an API integration flow covering registration, authorization, listing, borrowing, donation, exchange, return, and admin login. A local MySQL server is still required to verify the production Flyway/JPA schema together.

## Main API routes

| Area | Routes |
|---|---|
| Auth | `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/me` |
| Books | `GET /api/books`, `GET /api/books/{id}`, `GET /api/books/my-listings`, `POST /api/books`, `PUT /api/books/{id}`, `DELETE /api/books/{id}` |
| Requests | `GET /api/requests`, `POST /api/requests/books/{bookId}`, `PUT /api/requests/{id}/approve`, `/reject`, `/return` |
| Dashboard | `GET /api/dashboard` |
| Notifications | `GET /api/notifications`, `PUT /api/notifications/{id}/read` |
| Admin | `GET /api/admin/dashboard`, `/users`, `/books`, `/requests`; `DELETE /api/admin/books/{id}` |

Search accepts `q`, `type`, `condition`, `page`, `size`, `sort`, and `direction`. `sort` is restricted to title, author, or created date.

## Workflow notes

- A student can only create a listing, request another student's available listing, or respond to a request for a listing they originally owned.
- Exchange and donation completion transfers ownership and marks the old listing as transferred. A new owner can edit it to relist it.
- Borrow approval marks the book borrowed. Only the borrower can mark it returned.
- Deleting a listing is a soft removal so request history keeps its references.
- Request creation and approval lock the book row inside a transaction, and the entity has a JPA version field. This serializes duplicate active-request checks and prevents conflicting approvals from both completing against the same available status.

## Academic documentation

- [Java concept guide](JAVA_CONCEPTS_EXPLANATION.md)
- [Viva questions and answers](docs/VIVA_QUESTIONS.md)
- [Professor review](docs/PROFESSOR_REVIEW.md)
- [Database model](docs/ER_DIAGRAM.md)
- [Class and method guide](docs/CLASS_GUIDE.md)
- [Implementation notes](docs/IMPLEMENTATION_NOTES.md)
- [Postman API collection](postman/BookExchange.postman_collection.json)
- [Live database demo in VS Code](docs/DATABASE_DEMO.md)

Read the guide alongside the Java source. The best viva preparation is to trace one request from controller to service, repository, database, and notification.
