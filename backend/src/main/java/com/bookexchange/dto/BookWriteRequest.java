package com.bookexchange.dto;

import com.bookexchange.entity.Book;
import com.bookexchange.enums.BookCondition;
import com.bookexchange.enums.ListingType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BookWriteRequest(
        @NotBlank @Size(max = Book.MAX_TITLE_LENGTH) String title,
        @NotBlank @Size(max = 120) String author,
        @NotBlank @Size(max = 100) String subject,
        @Size(max = 40) String edition,
        @Size(max = 800) String description,
        BookCondition condition,
        @NotNull ListingType listingType
) { }
