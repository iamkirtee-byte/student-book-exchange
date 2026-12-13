package com.bookexchange.controller;

import com.bookexchange.dto.AdminDashboardResponse;
import com.bookexchange.dto.BookResponse;
import com.bookexchange.dto.RequestResponse;
import com.bookexchange.dto.UserSummaryResponse;
import com.bookexchange.entity.User;
import com.bookexchange.service.AdminService;
import com.bookexchange.service.DashboardService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final DashboardService dashboard;
    private final AdminService admin;

    public AdminController(DashboardService dashboard, AdminService admin) {
        this.dashboard = dashboard;
        this.admin = admin;
    }

    @GetMapping("/dashboard")
    public AdminDashboardResponse dashboard() { return dashboard.admin(); }

    @GetMapping("/users")
    public List<UserSummaryResponse> users() { return admin.users(); }

    @GetMapping("/books")
    public List<BookResponse> books() { return admin.books(); }

    @GetMapping("/requests")
    public List<RequestResponse> requests() { return admin.requests(); }

    @DeleteMapping("/books/{id}")
    public void remove(@PathVariable Long id, @AuthenticationPrincipal User user) { admin.removeListing(id, user); }
}
