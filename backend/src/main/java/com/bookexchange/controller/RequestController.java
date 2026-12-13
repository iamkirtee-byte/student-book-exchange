package com.bookexchange.controller;

import com.bookexchange.dto.RequestCreateRequest;
import com.bookexchange.dto.RequestResponse;
import com.bookexchange.entity.User;
import com.bookexchange.service.RequestWorkflow;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
public class RequestController {
    private final RequestWorkflow workflow;

    public RequestController(RequestWorkflow workflow) { this.workflow = workflow; }

    @GetMapping
    public List<RequestResponse> mine(@AuthenticationPrincipal User user) { return workflow.myRequests(user); }

    @PostMapping("/books/{bookId}")
    public RequestResponse create(@PathVariable Long bookId, @Valid @RequestBody RequestCreateRequest request,
                                  @AuthenticationPrincipal User user) { return workflow.create(bookId, request, user); }

    @PutMapping("/{id}/approve")
    public RequestResponse approve(@PathVariable Long id, @AuthenticationPrincipal User user) { return workflow.approve(id, user); }

    @PutMapping("/{id}/reject")
    public RequestResponse reject(@PathVariable Long id, @AuthenticationPrincipal User user) { return workflow.reject(id, user); }

    @PutMapping("/{id}/return")
    public RequestResponse returnBook(@PathVariable Long id, @AuthenticationPrincipal User user) { return workflow.returnBook(id, user); }
}
