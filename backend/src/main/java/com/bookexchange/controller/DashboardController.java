package com.bookexchange.controller;

import com.bookexchange.dto.DashboardResponse;
import com.bookexchange.entity.User;
import com.bookexchange.service.DashboardService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService dashboard;

    public DashboardController(DashboardService dashboard) { this.dashboard = dashboard; }

    @GetMapping
    public DashboardResponse student(@AuthenticationPrincipal User user) { return dashboard.student(user); }
}
