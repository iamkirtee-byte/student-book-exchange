# Class and method guide

Use this as a source map before a code review or viva. The Java source remains the authoritative implementation.

## Domain entities

| Class | Purpose and important methods |
|---|---|
| `entity/User` | Abstract JPA account and Spring Security principal. `getAuthorities()` supplies the role; subclasses define `getRole()` and `canManage(Book)`. |
| `entity/Student` | Publicly registered account. `canManage(Book)` returns true only when the listing owner ID matches the student ID. |
| `entity/Admin` | Administrator account created from environment variables. Its `canManage(Book)` permits moderation of any existing book. |
| `entity/Book` | Encapsulates listing fields and state. Constructors initialize full or basic listings; `updateDetails`, `changeOwner`, and `setStatus` control changes. `@Version` detects stale writes. |
| `entity/BookRequest` | Represents an exchange, donation, or borrowing request and its lifecycle. Stores the original owner as well as the current book relation so history remains accurate after ownership changes. |
| `entity/Notification` | Stores an in-app message for a recipient. `markRead()` changes the unread flag. |

## Services and contracts

| Class | Important methods |
|---|---|
| `service/BookCatalog` | Contract for searching, looking up, creating, editing, removing, and listing books. It has simple-keyword and advanced-criteria `search` overloads. |
| `service/BookCatalogService` | Implements the catalog. `search` clamps page size and sorts only on allowed fields; `add` creates a listing; `update` validates ownership and republishes transferred books; `remove` soft-removes; `requireCanManage` dispatches to the actual account subtype. |
| `service/RequestWorkflow` | Contract for request creation, viewing, approval, rejection, and return. |
| `service/BookRequestService` | Enforces the request state machine. `create` checks ownership, availability, duplicates, exchange offers, and due dates. `approve` locks the book row and applies the request-type transition. `reject` and `returnBook` enforce actor permissions. |
| `service/NotificationService` | Creates notifications, lists a recipient's messages, and marks only that recipient's notification as read. |
| `service/AuthService` | Registers students with BCrypt-hashed passwords and creates the token response after login. |
| `service/DashboardService` | Computes student counts and real admin counts from repositories. The admin summary uses a `HashMap` keyed by book status. |
| `service/AdminService` | Lists students, books, and request history for administrator screens and delegates listing removal to the catalog service. |

## Controllers and transport objects

| Class or group | Purpose |
|---|---|
| `controller/AuthController` | Validated registration/login and the authenticated `/me` endpoint. Login delegates credential checking to Spring Security. |
| `controller/BookController` | Public catalog search/details and authenticated create/update/remove/my-listings routes. |
| `controller/RequestController` | Request submission, personal activity, approval/rejection, and borrow return endpoints. |
| `controller/NotificationController` | Lists notifications and marks one read. |
| `controller/DashboardController` | Returns current student's actual summary. |
| `controller/AdminController` | Exposes live platform statistics, students, books, and request history. Spring Security protects the entire route group. |
| `dto/*Request` | Request bodies use Bean Validation constraints, then become service inputs. |
| `dto/*Response` | Response records contain only fields intended for the client. Entity password hashes and persistence relationships are not serialized. |

## Persistence and security

| Class or group | Purpose |
|---|---|
| `repository/UserRepository` | Account lookup by email and admin student count. |
| `repository/BookRepository` | Paginated search, owner listing queries, dashboard counts, and a `PESSIMISTIC_WRITE` row lock. |
| `repository/BookRequestRepository` | Request history, active duplicate checks, pending request counts, and requests that must be closed after a decision. |
| `repository/NotificationRepository` | Recipient-scoped notification reads and updates. |
| `security/JwtService` | Signs an expiring token and reads its email subject. |
| `security/JwtAuthenticationFilter` | Validates bearer tokens and loads the account for protected routes. |
| `security/DatabaseUserDetailsService` | Finds the user record used by Spring Security's password authentication. |
| `config/SecurityConfig` | Configures BCrypt, stateless sessions, CORS, public catalog reads, authenticated routes, and admin-only routes. |
| `config/AdminBootstrap` | Creates the first admin only when explicit admin environment variables are present. |
| `exception/ApiExceptionHandler` | Converts known application, validation, data conflict, and optimistic-lock exceptions into HTTP responses. |

## Class relationship diagram

```mermaid
classDiagram
    class User {
        <<abstract>>
        -Long id
        -String name
        -String email
        -String passwordHash
        +getRole()* UserRole
        +canManage(Book)* boolean
    }
    class Student {
        +getRole() UserRole
        +canManage(Book) boolean
    }
    class Admin {
        +getRole() UserRole
        +canManage(Book) boolean
    }
    class Book {
        -String title
        -BookCondition condition
        -ListingType listingType
        -BookStatus status
        +updateDetails(...)
        +changeOwner(User)
        +setStatus(BookStatus)
    }
    class BookRequest {
        -RequestType requestType
        -RequestStatus status
        -LocalDate expectedReturnDate
    }
    class Notification {
        -String message
        -boolean read
        +markRead()
    }
    class BookCatalog {
        <<interface>>
        +search(...)
        +add(...)
        +update(...)
        +remove(...)
    }
    class RequestWorkflow {
        <<interface>>
        +create(...)
        +approve(...)
        +reject(...)
        +returnBook(...)
    }
    class BookCatalogService
    class BookRequestService

    User <|-- Student
    User <|-- Admin
    User "1" <-- "many" Book : owner
    Book "1" <-- "many" BookRequest : requested book
    User "1" <-- "many" BookRequest : requester and original owner
    Book "0..1" <-- "many" BookRequest : offered book
    User "1" <-- "many" Notification : recipient
    BookCatalog <|.. BookCatalogService
    RequestWorkflow <|.. BookRequestService
```
