package com.bookexchange.service;

import com.bookexchange.dto.RequestCreateRequest;
import com.bookexchange.dto.RequestResponse;
import com.bookexchange.entity.User;

import java.util.List;

public interface RequestWorkflow {
    RequestResponse create(Long bookId, RequestCreateRequest request, User requester);
    List<RequestResponse> myRequests(User user);
    RequestResponse approve(Long requestId, User actor);
    RequestResponse reject(Long requestId, User actor);
    RequestResponse returnBook(Long requestId, User actor);
}
