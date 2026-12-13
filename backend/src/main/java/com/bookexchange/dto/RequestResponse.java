package com.bookexchange.dto;

import com.bookexchange.entity.BookRequest;
import com.bookexchange.enums.RequestStatus;
import com.bookexchange.enums.RequestType;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record RequestResponse(Long id, Long bookId, String bookTitle, Long ownerId, String ownerName,
                              Long requesterId, String requesterName, Long offeredBookId, String offeredBookTitle,
                              RequestType requestType, RequestStatus status, LocalDate expectedReturnDate,
                              LocalDateTime createdAt) {
    public static RequestResponse from(BookRequest request) {
        return new RequestResponse(request.getId(), request.getBook().getId(), request.getBook().getTitle(),
                request.getOwner().getId(), request.getOwner().getName(),
                request.getRequester().getId(), request.getRequester().getName(),
                request.getOfferedBook() == null ? null : request.getOfferedBook().getId(),
                request.getOfferedBook() == null ? null : request.getOfferedBook().getTitle(),
                request.getRequestType(), request.getStatus(), request.getExpectedReturnDate(), request.getCreatedAt());
    }
}
