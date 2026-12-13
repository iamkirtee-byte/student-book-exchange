package com.bookexchange.service;

import com.bookexchange.dto.AdminDashboardResponse;
import com.bookexchange.dto.BookResponse;
import com.bookexchange.dto.DashboardResponse;
import com.bookexchange.entity.User;
import com.bookexchange.enums.BookStatus;
import com.bookexchange.enums.RequestStatus;
import com.bookexchange.repository.BookRepository;
import com.bookexchange.repository.BookRequestRepository;
import com.bookexchange.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class DashboardService {
    private final BookRepository books;
    private final BookRequestRepository requests;
    private final UserRepository users;
    private final BookRequestService requestService;

    public DashboardService(BookRepository books, BookRequestRepository requests, UserRepository users,
                            BookRequestService requestService) {
        this.books = books;
        this.requests = requests;
        this.users = users;
        this.requestService = requestService;
    }

    @Transactional(readOnly = true)
    public DashboardResponse student(User user) {
        return new DashboardResponse(books.countByOwnerId(user.getId()),
                books.countByOwnerIdAndStatus(user.getId(), BookStatus.AVAILABLE),
                requests.countByOwnerIdAndStatus(user.getId(), RequestStatus.PENDING),
                requestService.countActiveBorrowings(user.getId()),
                books.findTop5ByOwnerIdOrderByCreatedAtDesc(user.getId()).stream().map(BookResponse::from).toList());
    }

    @Transactional(readOnly = true)
    public AdminDashboardResponse admin() {
        Map<String, Long> statusCounts = new HashMap<>();
        for (Object[] row : books.countBooksByStatus()) {
            statusCounts.put(((BookStatus) row[0]).name(), (Long) row[1]);
        }
        return new AdminDashboardResponse(users.countStudents(), books.count(), requests.countByStatus(RequestStatus.PENDING), statusCounts);
    }
}
