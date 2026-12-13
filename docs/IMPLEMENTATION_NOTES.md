# Implementation notes

## Deliberate mini-project scope

The implementation keeps the project understandable for a third-semester Java course:

- One `BookRequest` model represents borrow, exchange, and donation workflows. Its `requestType` and `status` define the path, while the same row preserves history.
- Notifications are in-app records. There is no email, push, or real-time delivery service.
- Public registration creates students only. An administrator is bootstrapped from explicit environment variables.
- Images, refresh tokens, profile editing, and issue-report tickets are left out of this first version. These would add separate infrastructure or tables without improving the core OOP demonstration.
- Database search is paginated. The admin overview is intentionally a small student-project dashboard.

## Important state transitions

| Action | Book status | Request status |
|---|---|---|
| Student creates listing | `AVAILABLE` | — |
| Student submits request | `AVAILABLE` | `PENDING` |
| Borrow owner approves | `BORROWED` | `APPROVED` |
| Borrower returns | `AVAILABLE` | `RETURNED` |
| Donation owner approves | `TRANSFERRED` | `COMPLETED` |
| Exchange owner approves | Both books `TRANSFERRED` | `COMPLETED` |
| Listing owner removes | `REMOVED` | Existing history retained |
| New owner edits a transferred book | `AVAILABLE` | Existing history retained |

After an approval, any other pending requests for the involved listing are rejected with a notification. A borrower cannot remove a book while it is checked out.

## Security and database notes

- Passwords are encoded with BCrypt and never included in response DTOs.
- The JWT filter loads the user from MySQL on protected requests, so deleting or changing a user account takes effect on the next request.
- Backend role rules protect `/api/admin/**`. Listing ownership is checked in Java services.
- New requests and approvals lock the target book row. This serializes active-request checks and state transitions for one listing.
- Spring Data JPA generates parameterized database operations; the project does not concatenate user search terms into SQL.
- Flyway creates the schema, while Hibernate uses `ddl-auto: validate` to detect a mismatch at startup.
- JPA is the application-facing persistence API. Hibernate implements it using JDBC and the MySQL driver underneath; the project does not contain hand-written JDBC connection code.

## Review limits

Java 21 and Maven were fetched into a temporary directory for local verification. The 11-test backend suite and Maven package build passed, including H2 repository integration, full application-context startup, and a MockMvc API flow through registration, authorization, listing, borrowing, donation, exchange, return, and admin login. The React production build passed, the Postman collection parses as JSON, and npm audit reported zero vulnerabilities. A live MySQL run and browser end-to-end check remain outstanding because this environment has no MySQL server or browser test setup.

## Postman sequence

Import `postman/BookExchange.postman_collection.json`. Register two distinct student accounts, then log in each account to populate the `studentToken` and `requesterToken` collection variables. The owner token creates the requested listing; the requester token sends the request. The default `bookId` example is a borrow listing. For donation or exchange calls, change `bookId` to a listing with the matching type; exchanges also need an available exchange `offeredBookId` owned by the requester. Set `adminEmail` and `adminPassword` to the values used when bootstrapping the admin.
