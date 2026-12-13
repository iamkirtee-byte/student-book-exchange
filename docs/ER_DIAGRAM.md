# Database model

Flyway creates four tables. `users` uses a single-table inheritance discriminator to store both student and admin accounts. Request rows also form the request and transaction history, so there is no duplicated transaction table.

```mermaid
erDiagram
    USERS ||--o{ BOOKS : owns
    USERS ||--o{ BOOK_REQUESTS : requests
    USERS ||--o{ BOOK_REQUESTS : originally_owns
    BOOKS ||--o{ BOOK_REQUESTS : requested_book
    BOOKS o|--o{ BOOK_REQUESTS : offered_book
    USERS ||--o{ NOTIFICATIONS : receives
    BOOK_REQUESTS o|--o{ NOTIFICATIONS : about

    USERS {
        bigint id PK
        varchar account_type
        varchar name
        varchar email UK
        varchar password_hash
        datetime created_at
    }
    BOOKS {
        bigint id PK
        bigint version
        bigint owner_id FK
        varchar title
        varchar author
        varchar subject
        varchar book_condition
        varchar listing_type
        varchar status
        datetime created_at
    }
    BOOK_REQUESTS {
        bigint id PK
        bigint book_id FK
        bigint requester_id FK
        bigint owner_id FK
        bigint offered_book_id FK
        varchar request_type
        varchar status
        date expected_return_date
        datetime created_at
    }
    NOTIFICATIONS {
        bigint id PK
        bigint recipient_id FK
        bigint request_id FK
        varchar message
        boolean is_read
        datetime created_at
    }
```

## Relationships and constraints

- Every book has one current owner. Users may own many books.
- A request points to the requested book, the student who asked, and the book's original owner at the time of the request. It may also point to an offered book for an exchange.
- A notification belongs to one recipient and may refer to the request that caused it.
- Email is unique. Foreign keys preserve history. Search, request status, and notification recipient/read state have indexes.
- `books.version` is maintained by JPA `@Version`. Approval also locks a book row while changing its availability.

The matching Java mappings are in `backend/src/main/java/com/bookexchange/entity/`. The SQL migration is `backend/src/main/resources/db/migration/V1__initial_schema.sql`.
