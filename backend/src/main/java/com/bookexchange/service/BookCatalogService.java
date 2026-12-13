package com.bookexchange.service;

import com.bookexchange.dto.*;
import com.bookexchange.entity.Book;
import com.bookexchange.entity.Student;
import com.bookexchange.entity.User;
import com.bookexchange.enums.BookCondition;
import com.bookexchange.enums.BookStatus;
import com.bookexchange.exception.BusinessRuleException;
import com.bookexchange.exception.ResourceNotFoundException;
import com.bookexchange.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class BookCatalogService implements BookCatalog {
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("title", "author", "createdAt");
    private final BookRepository books;

    public BookCatalogService(BookRepository books) {
        this.books = books;
    }

    @Override @Transactional(readOnly = true)
    public PageResponse<BookResponse> search(String keyword, int page, int size, String sortBy, String direction) {
        return search(BookSearchCriteria.of(keyword, null, null), page, size, sortBy, direction);
    }

    @Override @Transactional(readOnly = true)
    public PageResponse<BookResponse> search(BookSearchCriteria criteria, int page, int size, String sortBy, String direction) {
        String sortField = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "createdAt";
        Sort.Direction sortDirection = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        PageRequest pageRequest = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by(sortDirection, sortField));
        Page<Book> result = books.searchAvailable(criteria.keyword(), criteria.listingType(), criteria.condition(), pageRequest);

        // ArrayList makes the DTO conversion step explicit and keeps entity objects out of API responses.
        List<BookResponse> content = new ArrayList<>();
        result.getContent().forEach(book -> content.add(BookResponse.from(book)));
        return new PageResponse<>(content, result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Override @Transactional(readOnly = true)
    public BookResponse findById(Long id) {
        Book book = getBook(id);
        if (book.getStatus() != BookStatus.AVAILABLE) throw new ResourceNotFoundException("Book " + id + " was not found.");
        return BookResponse.from(book);
    }

    @Override
    public BookResponse add(BookWriteRequest request, User owner) {
        if (!(owner instanceof Student)) throw new BusinessRuleException("Only student accounts can create listings.");
        BookCondition condition = request.condition() == null ? BookCondition.GOOD : request.condition();
        Book book;
        if (request.edition() == null && request.description() == null && request.condition() == null) {
            // The overloaded constructor supplies the sensible default condition for a short listing form.
            book = new Book(request.title(), request.author(), request.subject(), request.listingType(), owner);
        } else {
            book = new Book(request.title(), request.author(), request.subject(), request.edition(),
                    request.description(), condition, request.listingType(), owner);
        }
        return BookResponse.from(books.save(book));
    }

    @Override
    public BookResponse update(Long id, BookWriteRequest request, User actor) {
        Book book = getBook(id);
        requireCanManage(actor, book);
        if (book.getStatus() != BookStatus.AVAILABLE && book.getStatus() != BookStatus.TRANSFERRED) {
            throw new BusinessRuleException("Only available or newly transferred listings can be edited.");
        }
        book.updateDetails(request.title(), request.author(), request.subject(), request.edition(),
                request.description(), request.condition() == null ? BookCondition.GOOD : request.condition(), request.listingType());
        book.setStatus(BookStatus.AVAILABLE);
        return BookResponse.from(book);
    }

    @Override
    public void remove(Long id, User actor) {
        Book book = getBook(id);
        requireCanManage(actor, book);
        if (book.getStatus() == BookStatus.BORROWED) throw new BusinessRuleException("A borrowed book cannot be removed.");
        book.setStatus(BookStatus.REMOVED);
    }

    @Override @Transactional(readOnly = true)
    public List<BookResponse> myListings(User owner) {
        return books.findByOwnerIdOrderByCreatedAtDesc(owner.getId()).stream().map(BookResponse::from).toList();
    }

    public Book getBook(Long id) {
        return books.findById(id).orElseThrow(() -> new ResourceNotFoundException("Book " + id + " was not found."));
    }

    public Book lockBook(Long id) {
        return books.lockById(id).orElseThrow(() -> new ResourceNotFoundException("Book " + id + " was not found."));
    }

    public void requireCanManage(User actor, Book book) {
        // Runtime polymorphism: Student and Admin decide this permission differently.
        if (!actor.canManage(book)) throw new BusinessRuleException("You do not have permission to manage this listing.");
    }
}
