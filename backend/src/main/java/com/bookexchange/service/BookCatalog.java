package com.bookexchange.service;

import com.bookexchange.dto.*;
import com.bookexchange.entity.User;

import java.util.List;

public interface BookCatalog {
    PageResponse<BookResponse> search(String keyword, int page, int size, String sortBy, String direction);
    PageResponse<BookResponse> search(BookSearchCriteria criteria, int page, int size, String sortBy, String direction);
    BookResponse findById(Long id);
    BookResponse add(BookWriteRequest request, User owner);
    BookResponse update(Long id, BookWriteRequest request, User actor);
    void remove(Long id, User actor);
    List<BookResponse> myListings(User owner);
}
