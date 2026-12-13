package com.bookexchange.entity;

import com.bookexchange.enums.RequestStatus;
import com.bookexchange.enums.RequestType;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "book_requests", indexes = {
        @Index(name = "idx_requests_status", columnList = "status"),
        @Index(name = "idx_requests_requester", columnList = "requester_id")
})
public class BookRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;
    // Keep the original owner so completed exchanges remain understandable after ownership changes.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "offered_book_id")
    private Book offeredBook;
    @Enumerated(EnumType.STRING) @Column(name = "request_type", nullable = false, length = 20)
    private RequestType requestType;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private RequestStatus status;
    @Column(name = "expected_return_date")
    private LocalDate expectedReturnDate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected BookRequest() { }

    public BookRequest(Book book, User requester, Book offeredBook, RequestType requestType, LocalDate expectedReturnDate) {
        this.book = book;
        this.requester = requester;
        this.owner = book.getOwner();
        this.offeredBook = offeredBook;
        this.requestType = requestType;
        this.expectedReturnDate = expectedReturnDate;
        this.status = RequestStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public void setStatus(RequestStatus status) { this.status = status; }
    public Long getId() { return id; }
    public Book getBook() { return book; }
    public User getRequester() { return requester; }
    public User getOwner() { return owner; }
    public Book getOfferedBook() { return offeredBook; }
    public RequestType getRequestType() { return requestType; }
    public RequestStatus getStatus() { return status; }
    public LocalDate getExpectedReturnDate() { return expectedReturnDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
