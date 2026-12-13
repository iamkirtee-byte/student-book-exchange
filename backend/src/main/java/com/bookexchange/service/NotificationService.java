package com.bookexchange.service;

import com.bookexchange.dto.NotificationResponse;
import com.bookexchange.entity.BookRequest;
import com.bookexchange.entity.Notification;
import com.bookexchange.entity.User;
import com.bookexchange.exception.ResourceNotFoundException;
import com.bookexchange.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class NotificationService {
    private final NotificationRepository notifications;

    public NotificationService(NotificationRepository notifications) { this.notifications = notifications; }

    public void notify(User recipient, BookRequest request, String message) {
        notifications.save(new Notification(recipient, request, message));
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> list(User recipient) {
        return notifications.findByRecipientIdOrderByCreatedAtDesc(recipient.getId()).stream()
                .map(NotificationResponse::from).toList();
    }

    public void markRead(Long id, User recipient) {
        Notification notification = notifications.findByIdAndRecipientId(id, recipient.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Notification " + id + " was not found."));
        notification.markRead();
    }
}
