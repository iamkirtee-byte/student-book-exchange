# Java Concepts Explanation

This guide refers to the implementation in `backend/src/main/java/com/bookexchange/`. Each example comes from the project source. Read the class named in each section for the complete method and its surrounding rules.

## 1. Classes and objects

**Definition:** A class describes the data and behavior of a kind of thing. An object is one instance of that class with its own values.

**Implemented at:** `entity/Book.java`, `entity/BookRequest.java`, `entity/Notification.java`.

**Code:**

```java
Book book = new Book(title, author, subject, listingType, owner);
BookRequest request = new BookRequest(book, requester, offeredBook, type, dueDate);
```

**Why it is used:** Each listing and request has its own state and behavior. The service creates these objects from validated API input.

**Application benefit:** Book data and request state stay together instead of being scattered across unrelated variables.

**Viva:** “`Book` is the class. A particular copy of a listing stored in the database is a `Book` object.”

## 2. Encapsulation

**Definition:** Encapsulation keeps an object's data private and exposes controlled methods to read or change it.

**Implemented at:** `entity/Book.java`, `entity/User.java`, `entity/BookRequest.java`.

**Code:**

```java
private String title;
private BookStatus status;

public void setStatus(BookStatus status) { this.status = status; }
public String getTitle() { return title; }
```

**Why it is used:** Services change book state through methods and apply business rules before making changes.

**Application benefit:** Other code cannot directly assign arbitrary values to a book's private fields.

**Viva:** “The fields are private. The class exposes only the methods the rest of the application needs.”

## 3. Inheritance

**Definition:** Inheritance lets a child class reuse and specialize the fields and methods of a parent class.

**Implemented at:** `entity/User.java`, `entity/Student.java`, `entity/Admin.java`.

**Code:**

```java
public class Student extends User { ... }
public class Admin extends User { ... }
```

**Why it is used:** Students and administrators share account identity, email, password hash, and creation date.

**Application benefit:** Common account behavior is written once. JPA stores both subclasses in the `users` table using the `account_type` discriminator.

**Viva:** “`Student` and `Admin` are specialized kinds of `User`. They share account fields but define different roles and permissions.”

## 4. Runtime polymorphism

**Definition:** Runtime polymorphism means a parent type can refer to different child objects, and the object's actual class determines which overridden method runs.

**Implemented at:** `service/BookCatalogService.java`, `entity/Student.java`, `entity/Admin.java`.

**Code:**

```java
public void requireCanManage(User actor, Book book) {
    if (!actor.canManage(book)) {
        throw new BusinessRuleException("You do not have permission to manage this listing.");
    }
}
```

`actor` can be a `Student` or `Admin`; Java dispatches to that object's `canManage` override.

**Why it is used:** Listing permissions differ by role while the catalog service can work with the common `User` type.

**Application benefit:** The service avoids duplicating the listing permission call at each edit/remove endpoint.

**Viva:** “At runtime, Java checks whether the user object is a student or admin and calls that class's version of `canManage`.”

## 5. Compile-time polymorphism through method overloading

**Definition:** Method overloading uses the same method name with different parameter lists. The compiler selects the matching method from the arguments.

**Implemented at:** `service/BookCatalog.java`, `service/BookCatalogService.java`.

**Code:**

```java
PageResponse<BookResponse> search(String keyword, int page, int size, String sortBy, String direction);
PageResponse<BookResponse> search(BookSearchCriteria criteria, int page, int size, String sortBy, String direction);
```

**Why it is used:** Quick search can pass a keyword; the filtered search can pass a criteria object with type and condition.

**Application benefit:** Both search paths share one clear operation name while supporting simple and advanced search input.

**Viva:** “The compiler chooses the string or criteria overload based on the argument type, so this is compile-time polymorphism.”

## 6. Abstraction

**Definition:** Abstraction exposes the important operation while hiding implementation details behind a smaller contract.

**Implemented at:** `service/BookCatalog.java`, `service/RequestWorkflow.java`.

**Code:**

```java
public interface BookCatalog {
    PageResponse<BookResponse> search(String keyword, int page, int size, String sortBy, String direction);
    BookResponse findById(Long id);
    BookResponse add(BookWriteRequest request, User owner);
}
```

**Why it is used:** Controllers need catalog operations, not the details of repositories, transactions, or mapping.

**Application benefit:** API code depends on the service contract and stays smaller and easier to follow.

**Viva:** “The interface tells the controller what the catalog can do. `BookCatalogService` contains how those operations work.”

## 7. Abstract classes

**Definition:** An abstract class cannot be instantiated directly. It can hold shared state and require subclasses to implement abstract behavior.

**Implemented at:** `entity/User.java`.

**Code:**

```java
public abstract class User implements UserDetails {
    public abstract UserRole getRole();
    public abstract boolean canManage(Book book);
}
```

**Why it is used:** All persisted accounts need common identity and Spring Security behavior, but role and listing permission depend on account type.

**Application benefit:** Student and admin records reuse common account code while keeping different behavior explicit.

**Viva:** “We cannot create a generic `User` account because it has no role-specific permission. We create a `Student` or `Admin`.”

## 8. Interfaces

**Definition:** An interface declares a contract that implementing classes agree to provide.

**Implemented at:** `service/BookCatalog.java`, `service/RequestWorkflow.java`; implemented by `BookCatalogService` and `BookRequestService`.

**Code:**

```java
public class BookRequestService implements RequestWorkflow { ... }
```

**Why it is used:** Controllers are injected with the operation contract, and the service class supplies the actual business logic.

**Application benefit:** The code separates “what the API needs” from “how the workflow is carried out.”

**Viva:** “`RequestWorkflow` is the contract. `BookRequestService` implements its create, approve, reject, and return operations.”

## 9. Constructors and constructor overloading

**Definition:** A constructor initializes a new object. Constructor overloading provides multiple parameter lists for creating the same class.

**Implemented at:** `entity/Book.java`, `entity/Student.java`, `entity/Admin.java`.

**Code:**

```java
public Book(String title, String author, String subject, String edition, String description,
            BookCondition condition, ListingType listingType, User owner) { ... }

public Book(String title, String author, String subject, ListingType listingType, User owner) {
    this(title, author, subject, null, null, BookCondition.GOOD, listingType, owner);
}
```

**Why it is used:** A short listing can omit optional fields and get the default `GOOD` condition; a full listing can supply all fields.

**Application benefit:** Both valid creation paths use the same initialization rules. The protected no-argument constructor is available to JPA.

**Viva:** “The shorter constructor is an overload. It delegates to the full constructor so the default behavior is not duplicated.”

## 10. Method overriding

**Definition:** Overriding replaces an inherited method's behavior in a subclass using the same signature.

**Implemented at:** `entity/Student.java`, `entity/Admin.java`, `entity/User.java`.

**Code:**

```java
// Student
@Override public boolean canManage(Book book) {
    return book != null && book.getOwner().getId().equals(getId());
}

// Admin
@Override public boolean canManage(Book book) { return book != null; }
```

**Why it is used:** Student and admin accounts need different rules for managing a listing.

**Application benefit:** Permissions stay with the account type that owns the behavior.

**Viva:** “Both subclasses override the same parent method. Their permission rules are different.”

## 11. Access modifiers

**Definition:** Access modifiers control where a class, field, constructor, or method can be used.

**Implemented at:** Entity and service classes throughout the backend.

**Code:**

```java
private String email;
protected User() { }
public String getEmail() { return email; }
```

**Why it is used:** Sensitive fields stay private, JPA can use protected constructors, and API/service methods are public where other packages need them.

**Application benefit:** The class structure communicates which parts are internal and which parts are part of the application contract.

**Viva:** “`private` hides the field, `protected` allows the JPA subclass construction path, and `public` exposes the getter to other layers.”

## 12. `this` and `super`

**Definition:** `this` refers to the current object. `super` refers to the parent-class constructor or behavior.

**Implemented at:** `entity/Book.java`, `entity/Student.java`, `entity/Admin.java`.

**Code:**

```java
this.title = title.trim();
// Student constructor
super(name, email, encodedPassword);
```

**Why it is used:** `this.title` distinguishes the object's field from the constructor parameter. `super(...)` initializes shared account fields in the parent class.

**Application benefit:** Values are assigned to the right object fields, and subclass construction consistently initializes common account data.

**Viva:** “`this` means this book object; `super` calls the `User` constructor when creating a student.”

## 13. Static variables and methods

**Definition:** A static member belongs to the class itself rather than to one particular object.

**Implemented at:** `entity/Book.java`, `dto/BookSearchCriteria.java`.

**Code:**

```java
public static final int MAX_TITLE_LENGTH = 160;

public static BookSearchCriteria of(String keyword, ListingType type, BookCondition condition) { ... }
```

**Why it is used:** The title limit is shared by all book listings. The criteria factory normalizes optional query text without requiring an existing criteria object.

**Application benefit:** Shared rules are defined once and search input normalization is a named operation.

**Viva:** “The limit and factory are used through the class name; they do not depend on one book or criteria object already existing.”

## 14. Exception handling

**Definition:** Exception handling catches or translates failures so the application can respond in a controlled way.

**Implemented at:** `exception/ApiExceptionHandler.java`.

**Code:**

```java
@ExceptionHandler(ResourceNotFoundException.class)
public ResponseEntity<Map<String, Object>> notFound(ResourceNotFoundException exception) {
    return response(HttpStatus.NOT_FOUND, exception.getMessage());
}
```

**Why it is used:** Services can report a missing book or invalid workflow state without building HTTP responses themselves.

**Application benefit:** The frontend receives consistent status codes and readable error messages.

**Viva:** “The controller advice catches exceptions from any controller and translates them into an HTTP response.”

## 15. Custom exceptions

**Definition:** A custom exception is a project-defined exception type for a meaningful application failure.

**Implemented at:** `exception/ResourceNotFoundException.java`, `exception/BusinessRuleException.java`, `exception/DuplicateRequestException.java`.

**Code:**

```java
public class DuplicateRequestException extends RuntimeException {
    public DuplicateRequestException(String message) { super(message); }
}
```

**Why it is used:** “Duplicate request” and “book not found” describe application problems more clearly than a generic exception.

**Application benefit:** The global handler can map expected failures to a useful HTTP response instead of exposing database details.

**Viva:** “This exception is raised when the student already has an active request for the same book.”

## 16. Collections Framework: `ArrayList` and `HashMap`

**Definition:** Collections store groups of objects. `ArrayList` is an ordered resizable list; `HashMap` stores key/value pairs.

**Implemented at:** `service/BookCatalogService.java`, `service/DashboardService.java`.

**Code:**

```java
List<BookResponse> content = new ArrayList<>();
result.getContent().forEach(book -> content.add(BookResponse.from(book)));

Map<String, Long> statusCounts = new HashMap<>();
statusCounts.put(((BookStatus) row[0]).name(), (Long) row[1]);
```

**Why it is used:** The catalog builds a list of response objects; the admin dashboard groups counts by book status.

**Application benefit:** Search results preserve order and platform counts can be looked up by status.

**Viva:** “The `ArrayList` holds the current page of book responses. The map uses status names as keys and count values.”

## 17. Searching and sorting

**Definition:** Searching selects records that match criteria. Sorting arranges matching records in a chosen order.

**Implemented at:** `repository/BookRepository.java`, `service/BookCatalogService.java`.

**Code:**

```java
Page<Book> result = books.searchAvailable(keyword, type, condition, pageRequest);
Sort.by(sortDirection, sortField);
```

`BookCatalogService` accepts only `title`, `author`, or `createdAt` as sort fields and asks the database for one page.

**Why it is used:** Students need to find books by title, author, or subject and browse them in a useful order.

**Application benefit:** The application searches and sorts in MySQL instead of loading the entire catalog into React.

**Viva:** “The repository query searches available books. `PageRequest` carries both pagination and the validated sort rule to JPA.”

## 18. Database connectivity

**Definition:** Database connectivity lets a program store and retrieve information from a database.

**Implemented at:** `application.yml`, `db/migration/V1__initial_schema.sql`, and `repository/*Repository.java`.

**Code:**

```yaml
spring:
  datasource:
    url: ${DB_URL:jdbc:mysql://localhost:3306/book_exchange?createDatabaseIfNotExist=true&serverTimezone=UTC}
```

**Why it is used:** Users, books, requests, and notifications must remain available after the application restarts.

**Application benefit:** MySQL provides persistent storage with keys, foreign keys, uniqueness, and indexes.

**Viva:** “The connection details come from environment variables, and Flyway creates the schema before Hibernate validates it.”

## 19. JDBC and JPA concepts

**Definition:** JDBC is Java's low-level API for database operations. JPA is a higher-level persistence specification that maps Java objects to relational tables. Hibernate implements JPA and uses JDBC with the MySQL driver.

**Implemented at:** `entity/*`, `repository/*`, `backend/pom.xml`.

**Code:**

```java
public interface BookRepository extends JpaRepository<Book, Long> {
    Page<Book> searchAvailable(String keyword, ListingType type,
                               BookCondition condition, Pageable pageable);
}
```

**Why it is used:** Repository methods let the project express persistence needs in terms of Java entities and queries.

**Application benefit:** Spring Data handles common CRUD and parameterized query execution while the student code remains focused on business rules.

**Viva:** “We use JPA in our code, not direct JDBC calls. Hibernate translates the repository operations into JDBC calls to MySQL.”

## 20. Packages and modular programming

**Definition:** A package groups related Java classes and gives the program a modular namespace.

**Implemented at:** `com.bookexchange.controller`, `service`, `repository`, `entity`, `dto`, `security`, `exception`, and `enums`.

**Code:**

```java
package com.bookexchange.service;

public class BookCatalogService implements BookCatalog { ... }
```

**Why it is used:** Controllers, business services, database access, domain classes, and error types have separate responsibilities.

**Application benefit:** Students can find the code for an API route or business rule without reading one large class.

**Viva:** “The package name reflects the layer. For example, repository interfaces are separate from service business logic.”

## 21. Enums

**Definition:** An enum defines a fixed set of named values.

**Implemented at:** `enums/UserRole.java`, `BookCondition.java`, `BookStatus.java`, `ListingType.java`, `RequestType.java`, and `RequestStatus.java`.

**Code:**

```java
public enum RequestStatus { PENDING, APPROVED, REJECTED, RETURNED, COMPLETED }
```

**Why it is used:** Book and request states come from known values rather than arbitrary strings.

**Application benefit:** Java catches many misspelled or invalid states at compile time, and JPA stores enum names in readable columns.

**Viva:** “A request cannot have a random status string. It must use one of the declared `RequestStatus` values.”

## Extra: streams and lambdas

**Implemented at:** `service/BookCatalogService.java`, `service/AdminService.java`, and `service/NotificationService.java`.

**Code:**

```java
return books.findByOwnerIdOrderByCreatedAtDesc(owner.getId())
        .stream().map(BookResponse::from).toList();
```

The stream maps each entity to a response DTO. This keeps database entities inside the backend and returns only the API data needed by the client.
