package com.bookexchange.dto;

import com.bookexchange.entity.Book;
import com.bookexchange.enums.BookCondition;
import com.bookexchange.enums.BookStatus;
import com.bookexchange.enums.ListingType;

import java.time.LocalDateTime;

public record BookResponse(Long id, Long ownerId, String ownerName, String title, String author,
                           String subject, String edition, String description, BookCondition condition,
                           ListingType listingType, BookStatus status, LocalDateTime createdAt) {
    public static BookResponse from(Book book) {
        return new BookResponse(book.getId(), book.getOwner().getId(), book.getOwner().getName(),
                book.getTitle(), book.getAuthor(), book.getSubject(), book.getEdition(), book.getDescription(),
                book.getCondition(), book.getListingType(), book.getStatus(), book.getCreatedAt());
    }
}
