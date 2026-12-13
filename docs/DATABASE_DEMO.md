# Showing database changes in VS Code

The Spring Boot API writes to MySQL through Spring Data JPA. These steps let you inspect the same rows while you use the React app.

## 1. Start MySQL and the API

Start your local MySQL server and create the database if needed:

```sql
CREATE DATABASE book_exchange CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

From a terminal in the project, set the connection values and start the API from `backend`:

```sh
export DB_URL='jdbc:mysql://localhost:3306/book_exchange?serverTimezone=UTC'
export DB_USERNAME='root'
export DB_PASSWORD='your-local-mysql-password'
export JWT_SECRET='replace-this-with-a-random-secret-at-least-32-characters-long'

cd backend
mvn spring-boot:run
```

Flyway creates the tables on first startup. Keep your real MySQL password and JWT secret out of the repository.

## 2. Connect VS Code to MySQL

This workspace recommends the SQLTools MySQL/MariaDB driver. Install the recommendation from the VS Code Extensions view, then open the SQLTools sidebar and add a MySQL connection with:

- Host: `127.0.0.1`
- Port: `3306`
- Database: `book_exchange`
- User and password: the same local values used for `DB_USERNAME` and `DB_PASSWORD`

Keep the connection password in your local VS Code connection settings. Do not put it in a tracked settings file or SQL script.

## 3. Show a live workflow

Open `database/demo_queries.sql` and select the MySQL connection in SQLTools. Run the first query after adding a book. Run the second after a student requests it, then run the second and third queries again after the owner approves or rejects the request. The result grids show the rows and status changes saved by the Java application.

For a clear class demonstration, register two student accounts in the app: one owner and one requester. The owner creates a BORROW, DONATION, or EXCHANGE listing; the requester sends the matching request; then the owner approves it. You can show the related records in `books`, `book_requests`, and `notifications` as each step completes.

The current in-chat preview was run with an in-memory H2 database, which is temporary and is not the MySQL database described here. Use the MySQL startup instructions above when you want VS Code to inspect persistent MySQL tables.
