# Viva Questions and Answers

These questions refer to the current source code in `backend/src/main/java/com/bookexchange/`. Answers are phrased for a student to explain in their own words.

## Java and OOP

1. **What is the difference between a class and an object in this project?**  
   `Book` is a class. One saved listing, with its own title, owner, condition, and status, is a `Book` object.

2. **Where is encapsulation used?**  
   Entity fields such as `Book.title` and `User.email` are private. Other classes read values through getters and change selected state through methods such as `Book.setStatus`.

3. **Why is `User` abstract?**  
   The application has role-specific accounts, students and admins. The abstract parent keeps their common account data and requires each subtype to define its role and listing permission.

4. **Which classes inherit from `User`?**  
   `Student` and `Admin` extend `User` and supply their own role and `canManage(Book)` behavior.

5. **How is runtime polymorphism demonstrated?**  
   `BookCatalogService.requireCanManage` receives a `User` reference and calls `canManage`. At runtime Java runs the `Student` or `Admin` override.

6. **What does the student permission check do?**  
   It compares the book owner's ID with the student's ID, so a student can manage only their own listing.

7. **What does the admin permission check do?**  
   It allows an admin to manage any non-null book. Sensitive admin API routes are also restricted by Spring Security.

8. **Give an example of method overriding.**  
   `Student.canManage(Book)` and `Admin.canManage(Book)` override the abstract method declared in `User`.

9. **Where is compile-time polymorphism used?**  
   `BookCatalog.search` is overloaded for a plain keyword and a `BookSearchCriteria`. The compiler chooses based on the argument list.

10. **Where is constructor overloading used?**  
    `Book` has a full constructor and a shorter one for basic listings. The shorter form defaults optional fields and condition.

11. **What is the purpose of `this(...)` in the short `Book` constructor?**  
    It calls the full constructor in the same class so the default and full listing paths share initialization logic.

12. **Where is `super(...)` used?**  
    The `Student` and `Admin` constructors call the `User` constructor to initialize their shared name, email, and encoded password fields.

13. **Why are entity fields private?**  
    It protects object state and makes the allowed read/change operations visible through methods.

14. **Name one static variable and one static method.**  
    `Book.MAX_TITLE_LENGTH` is a shared constant. `BookSearchCriteria.of(...)` is a factory method for normalized search criteria.

15. **What does `@Override` help with?**  
    It tells the compiler that a method should replace an inherited method. The compiler can report a mistake if the signature does not match.

16. **Why use enums instead of strings for request status?**  
    `RequestStatus` restricts state to a known set of values and helps avoid typos such as `"APPROVEED"`.

17. **How does the project use `ArrayList`?**  
    `BookCatalogService` converts the database page into a new list of `BookResponse` objects, keeping entity objects out of the API result.

18. **How does the project use `HashMap`?**  
    `DashboardService` groups book totals by status for the admin dashboard.

19. **Where is a stream or lambda used?**  
    `BookCatalogService.myListings` streams repository results and maps each `Book` into a `BookResponse`.

## Backend and business rules

20. **What is the purpose of the controller layer?**  
    Controllers define REST routes, read request data, use validation, and delegate work to services.

21. **Why are DTOs used instead of returning JPA entities?**  
    DTOs control what the API exposes, avoid serializing lazy relationships, and keep password hashes and persistence details private.

22. **Where is registration handled?**  
    `AuthController` accepts a validated `RegisterRequest`; `AuthService` checks for an existing email, hashes the password, and saves a `Student`.

23. **How are passwords stored?**  
    `AuthService` uses Spring's `PasswordEncoder`, configured as `BCryptPasswordEncoder`. The database stores the encoded hash, not the submitted password.

24. **How are admin accounts created?**  
    `AdminBootstrap` creates one only when `ADMIN_EMAIL` and `ADMIN_PASSWORD` environment variables are set and the email is not already used. Public registration creates students only.

25. **How does JWT authentication work in this application?**  
    Login returns a signed token. `JwtAuthenticationFilter` reads a bearer token on later requests, validates it, loads the account, and sets the Spring Security authentication.

26. **Is the backend session based?**  
    No. `SecurityConfig` sets stateless session management. The client sends the bearer token on each protected request.

27. **How does backend role authorization differ from hiding a button in React?**  
    Hiding a button only changes the screen. `SecurityConfig` protects `/api/admin/**`, and Java services check ownership, so a direct API call is still authorized on the server.

28. **How does a student search for books?**  
    The frontend sends query and filter parameters to `GET /api/books`. `BookRepository.searchAvailable` filters in the database and returns a page.

29. **Why is the allowed sort list important?**  
    The service accepts only `title`, `author`, or `createdAt`. This keeps sorting predictable and avoids letting arbitrary client strings become sort properties.

30. **Why does the backend cap the page size?**  
    `BookCatalogService` limits it to 50 so a request cannot ask the database to return an unbounded page.

31. **How does an exchange request differ from a donation request?**  
    An exchange requires the requester to select one of their own available exchange listings. A donation does not require an offered book.

32. **Why does a borrow request need an expected return date?**  
    The service requires a date between today and 90 days ahead so the owner and borrower have a clear return expectation.

33. **Who can approve or reject a request?**  
    The original listing owner can respond. An admin can also act through the protected request route. A later owner cannot respond to an old request for someone else's listing.

34. **What happens when a donation is approved?**  
    The book owner changes to the requester, the old listing is marked `TRANSFERRED`, the request becomes `COMPLETED`, and a notification is created.

35. **What happens when a borrow request is approved and returned?**  
    Approval changes the book to `BORROWED` and request to `APPROVED`. Only the requester can return it; return changes the book to `AVAILABLE` and the request to `RETURNED`.

36. **How does the application avoid duplicate requests and conflicting approvals for the same book?**  
    Request creation and approval run in transactions and lock the book row with `PESSIMISTIC_WRITE`. The entity also has `@Version` for optimistic conflict detection.

37. **What happens to other pending requests after an approval?**  
    They are rejected and their requesters receive notifications, so they do not remain stuck after the book changes state.

38. **Why does a book use `TRANSFERRED` instead of being deleted after an exchange?**  
    Keeping the row preserves foreign-key references and request history. The new owner can edit the transferred listing to relist it.

39. **How are notifications marked as read?**  
    The service looks up a notification by both its ID and recipient's user ID, then calls `markRead()`.

## Database and error handling

40. **What does JPA do in this project?**  
    JPA maps entity objects to relational tables. Spring Data repositories provide CRUD and query operations; Hibernate implements JPA and sends database work through JDBC.

41. **Does this project use hand-written JDBC?**  
    No. It uses Spring Data JPA and Hibernate over the MySQL JDBC driver. That is a simpler way to demonstrate database connectivity while focusing on the domain logic.

42. **What is Flyway used for?**  
    Flyway applies the versioned SQL migration to create tables, constraints, and indexes. Hibernate then validates the schema rather than changing it automatically.

43. **What does the `@Version` field do?**  
    JPA uses it to detect when another transaction changed a book since it was read. That helps prevent silently overwriting a concurrent update.

44. **What is a custom exception in this project?**  
    `DuplicateRequestException` represents the case where a student already has a pending or approved request for the same book.

45. **How does `ApiExceptionHandler` help the frontend?**  
    It maps project exceptions to consistent HTTP status codes and JSON messages so the UI can display a useful error.

46. **What does the unique email constraint add beyond checking in Java?**  
    The service check gives a friendly response, while the database unique constraint is the final protection against duplicate emails in concurrent registrations.

47. **Why is a listing removal a soft removal?**  
    Setting status to `REMOVED` keeps request and notification foreign keys valid and preserves a student's history.

48. **What does `@Transactional` do in the request service?**  
    It groups related changes—book state, request status, and notifications—into one transaction. If the operation fails, the database can roll back the change set.

49. **What does `@Transactional(readOnly = true)` communicate?**  
    It marks query-only service work as read-only, helping make the service intent clear and allowing the persistence framework to optimize it.

50. **What has actually been tested, and what still needs checking?**  
    “`mvn test` passed 11 tests, including an H2 repository test, full Spring context startup, and a MockMvc flow through registration, listing, borrowing, donation, exchange, return, and admin login. `npm run build` also passed. A MySQL startup with Flyway and browser end-to-end flows still need to be checked before submission.”
