package com.bookexchange.entity;

import com.bookexchange.enums.BookCondition;
import com.bookexchange.enums.BookStatus;
import com.bookexchange.enums.ListingType;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "books", indexes = {
        @Index(name = "idx_books_status_type", columnList = "status, listing_type"),
        @Index(name = "idx_books_title", columnList = "title")
})
public class Book {
    public static final int MAX_TITLE_LENGTH = 160;

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Version
    private Long version;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;
    @Column(nullable = false, length = MAX_TITLE_LENGTH)
    private String title;
    @Column(nullable = false, length = 120)
    private String author;
    @Column(nullable = false, length = 100)
    private String subject;
    @Column(length = 40)
    private String edition;
    @Column(length = 800)
    private String description;
    @Enumerated(EnumType.STRING) @Column(name = "book_condition", nullable = false, length = 20)
    private BookCondition condition;
    @Enumerated(EnumType.STRING) @Column(name = "listing_type", nullable = false, length = 20)
    private ListingType listingType;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private BookStatus status;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Book() { }

    /** Used when the student enters all listing details. */
    public Book(String title, String author, String subject, String edition, String description,
                BookCondition condition, ListingType listingType, User owner) {
        this.title = title.trim();
        this.author = author.trim();
        this.subject = subject.trim();
        this.edition = edition;
        this.description = description;
        this.condition = condition;
        this.listingType = listingType;
        this.owner = owner;
        this.status = BookStatus.AVAILABLE;
        this.createdAt = LocalDateTime.now();
    }

    /** Convenience overload for a basic listing with optional fields omitted. */
    public Book(String title, String author, String subject, ListingType listingType, User owner) {
        this(title, author, subject, null, null, BookCondition.GOOD, listingType, owner);
    }

    public void updateDetails(String title, String author, String subject, String edition,
                              String description, BookCondition condition, ListingType listingType) {
        this.title = title.trim();
        this.author = author.trim();
        this.subject = subject.trim();
        this.edition = edition;
        this.description = description;
        this.condition = condition;
        this.listingType = listingType;
    }

    public void changeOwner(User owner) { this.owner = owner; }
    public void setStatus(BookStatus status) { this.status = status; }
    public Long getId() { return id; }
    public User getOwner() { return owner; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getSubject() { return subject; }
    public String getEdition() { return edition; }
    public String getDescription() { return description; }
    public BookCondition getCondition() { return condition; }
    public ListingType getListingType() { return listingType; }
    public BookStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
