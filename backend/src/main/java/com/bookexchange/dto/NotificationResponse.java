package com.bookexchange.dto;

import com.bookexchange.entity.Notification;

import java.time.LocalDateTime;

public record NotificationResponse(Long id, Long requestId, String message, boolean read, LocalDateTime createdAt) {
    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(notification.getId(),
                notification.getRequest() == null ? null : notification.getRequest().getId(),
                notification.getMessage(), notification.isRead(), notification.getCreatedAt());
    }
}
