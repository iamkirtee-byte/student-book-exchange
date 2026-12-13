package com.bookexchange.dto;

import com.bookexchange.enums.BookCondition;
import com.bookexchange.enums.ListingType;

/** Optional filters for the catalog search. */
public record BookSearchCriteria(String keyword, ListingType listingType, BookCondition condition) {
    public static BookSearchCriteria of(String keyword, ListingType listingType, BookCondition condition) {
        String cleaned = keyword == null ? "" : keyword.trim();
        return new BookSearchCriteria(cleaned, listingType, condition);
    }
}
