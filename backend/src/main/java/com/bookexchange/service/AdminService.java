package com.bookexchange.service;

import com.bookexchange.dto.BookResponse;
import com.bookexchange.dto.RequestResponse;
import com.bookexchange.dto.UserSummaryResponse;
import com.bookexchange.entity.Book;
import com.bookexchange.entity.User;
import com.bookexchange.exception.ResourceNotFoundException;
import com.bookexchange.repository.BookRepository;
import com.bookexchange.repository.BookRequestRepository;
import com.bookexchange.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {
    private final BookRepository books;
    private final UserRepository users;
    private final BookRequestRepository requests;
    private final BookCatalogService catalog;

    public AdminService(BookRepository books, UserRepository users, BookRequestRepository requests, BookCatalogService catalog) {
        this.books = books;
        this.users = users;
        this.requests = requests;
        this.catalog = catalog;
    }

    @Transactional(readOnly = true)
    public List<UserSummaryResponse> users() {
        return users.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream().map(UserSummaryResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<BookResponse> books() { return books.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream().map(BookResponse::from).toList(); }

    @Transactional(readOnly = true)
    public List<RequestResponse> requests() { return requests.findAllByOrderByCreatedAtDesc().stream().map(RequestResponse::from).toList(); }

    public void removeListing(Long id, User admin) { catalog.remove(id, admin); }
}
