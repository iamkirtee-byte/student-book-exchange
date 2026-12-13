package com.bookexchange.dto;

import com.bookexchange.enums.UserRole;

public record AuthResponse(String token, Long userId, String name, String email, UserRole role) { }
