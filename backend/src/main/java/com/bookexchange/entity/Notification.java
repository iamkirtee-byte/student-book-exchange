package com.bookexchange.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications", indexes = @Index(name = "idx_notifications_recipient", columnList = "recipient_id, is_read"))
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id", nullable = false)
    private User recipient;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id")
    private BookRequest request;
    @Column(nullable = false, length = 300)
    private String message;
    @Column(name = "is_read", nullable = false)
    private boolean read;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Notification() { }

    public Notification(User recipient, BookRequest request, String message) {
        this.recipient = recipient;
        this.request = request;
        this.message = message;
        this.read = false;
        this.createdAt = LocalDateTime.now();
    }

    public void markRead() { this.read = true; }
    public Long getId() { return id; }
    public User getRecipient() { return recipient; }
    public BookRequest getRequest() { return request; }
    public String getMessage() { return message; }
    public boolean isRead() { return read; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
