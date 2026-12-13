package com.bookexchange.controller;

import com.bookexchange.dto.*;
import com.bookexchange.entity.User;
import com.bookexchange.enums.BookCondition;
import com.bookexchange.enums.ListingType;
import com.bookexchange.service.BookCatalog;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookCatalog catalog;

    public BookController(BookCatalog catalog) { this.catalog = catalog; }

    @GetMapping
    public PageResponse<BookResponse> search(@RequestParam(defaultValue = "") String q,
                                              @RequestParam(required = false) ListingType type,
                                              @RequestParam(required = false) BookCondition condition,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "12") int size,
                                              @RequestParam(defaultValue = "createdAt") String sort,
                                              @RequestParam(defaultValue = "desc") String direction) {
        return type == null && condition == null
                ? catalog.search(q, page, size, sort, direction)
                : catalog.search(BookSearchCriteria.of(q, type, condition), page, size, sort, direction);
    }

    @GetMapping("/my-listings")
    public List<BookResponse> myListings(@AuthenticationPrincipal User user) { return catalog.myListings(user); }

    @GetMapping("/{id}")
    public BookResponse get(@PathVariable Long id) { return catalog.findById(id); }

    @PostMapping
    public BookResponse add(@Valid @RequestBody BookWriteRequest request, @AuthenticationPrincipal User user) {
        return catalog.add(request, user);
    }

    @PutMapping("/{id}")
    public BookResponse update(@PathVariable Long id, @Valid @RequestBody BookWriteRequest request,
                               @AuthenticationPrincipal User user) { return catalog.update(id, request, user); }

    @DeleteMapping("/{id}")
    public void remove(@PathVariable Long id, @AuthenticationPrincipal User user) { catalog.remove(id, user); }
}
