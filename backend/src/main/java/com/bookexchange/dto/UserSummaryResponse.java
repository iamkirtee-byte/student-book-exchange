package com.bookexchange.dto;

import com.bookexchange.entity.User;
import com.bookexchange.enums.UserRole;

import java.time.LocalDateTime;

public record UserSummaryResponse(Long id, String name, String email, UserRole role, LocalDateTime createdAt) {
    public static UserSummaryResponse from(User user) {
        return new UserSummaryResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getCreatedAt());
    }
}
