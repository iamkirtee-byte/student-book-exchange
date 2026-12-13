package com.bookexchange.controller;

import com.bookexchange.dto.NotificationResponse;
import com.bookexchange.entity.User;
import com.bookexchange.service.NotificationService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notifications;

    public NotificationController(NotificationService notifications) { this.notifications = notifications; }

    @GetMapping
    public List<NotificationResponse> list(@AuthenticationPrincipal User user) { return notifications.list(user); }

    @PutMapping("/{id}/read")
    public void markRead(@PathVariable Long id, @AuthenticationPrincipal User user) { notifications.markRead(id, user); }
}
