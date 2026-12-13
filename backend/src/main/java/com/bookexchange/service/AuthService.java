package com.bookexchange.service;

import com.bookexchange.dto.AuthResponse;
import com.bookexchange.dto.RegisterRequest;
import com.bookexchange.entity.Student;
import com.bookexchange.entity.User;
import com.bookexchange.exception.BusinessRuleException;
import com.bookexchange.repository.UserRepository;
import com.bookexchange.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (users.existsByEmailIgnoreCase(request.email())) throw new BusinessRuleException("An account with this email already exists.");
        User student = users.save(new Student(request.name(), request.email(), passwordEncoder.encode(request.password())));
        return response(student);
    }

    public AuthResponse login(User user) { return response(user); }

    private AuthResponse response(User user) {
        return new AuthResponse(jwtService.createToken(user), user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
