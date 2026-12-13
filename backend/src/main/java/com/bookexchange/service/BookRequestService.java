package com.bookexchange.service;

import com.bookexchange.dto.RequestCreateRequest;
import com.bookexchange.dto.RequestResponse;
import com.bookexchange.entity.Book;
import com.bookexchange.entity.BookRequest;
import com.bookexchange.entity.User;
import com.bookexchange.enums.*;
import com.bookexchange.exception.BusinessRuleException;
import com.bookexchange.exception.DuplicateRequestException;
import com.bookexchange.exception.ResourceNotFoundException;
import com.bookexchange.repository.BookRepository;
import com.bookexchange.repository.BookRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class BookRequestService implements RequestWorkflow {
    private final BookRequestRepository requests;
    private final BookRepository books;
    private final BookCatalogService catalog;
    private final NotificationService notifications;

    public BookRequestService(BookRequestRepository requests, BookRepository books,
                              BookCatalogService catalog, NotificationService notifications) {
        this.requests = requests;
        this.books = books;
        this.catalog = catalog;
        this.notifications = notifications;
    }

    @Override
    public RequestResponse create(Long bookId, RequestCreateRequest input, User requester) {
        // Serialize request submissions for this listing so duplicate checks cannot race themselves.
        Book book = catalog.lockBook(bookId);
        if (book.getStatus() != BookStatus.AVAILABLE) throw new BusinessRuleException("This book is no longer available.");
        if (book.getOwner().getId().equals(requester.getId())) throw new BusinessRuleException("You cannot request your own book.");
        if (!book.getListingType().name().equals(input.requestType().name())) {
            throw new BusinessRuleException("The request type must match the listing type.");
        }
        if (requests.existsByBookIdAndRequesterIdAndStatus(bookId, requester.getId(), RequestStatus.PENDING)
                || requests.existsByBookIdAndRequesterIdAndStatus(bookId, requester.getId(), RequestStatus.APPROVED)) {
            throw new DuplicateRequestException("You already have an active request for this book.");
        }

        Book offeredBook = null;
        if (input.requestType() == RequestType.EXCHANGE) {
            if (input.offeredBookId() == null) throw new BusinessRuleException("Choose one of your available books to offer in exchange.");
            offeredBook = books.findById(input.offeredBookId())
                    .orElseThrow(() -> new ResourceNotFoundException("Offered book was not found."));
            if (!offeredBook.getOwner().getId().equals(requester.getId()) || offeredBook.getStatus() != BookStatus.AVAILABLE
                    || offeredBook.getListingType() != ListingType.EXCHANGE) {
                throw new BusinessRuleException("The offered book must be your available exchange listing.");
            }
            if (offeredBook.getId().equals(book.getId())) throw new BusinessRuleException("You cannot offer the requested book itself.");
        } else if (input.offeredBookId() != null) {
            throw new BusinessRuleException("An offered book is only used for exchanges.");
        }

        LocalDate dueDate = input.expectedReturnDate();
        if (input.requestType() == RequestType.BORROW) {
            if (dueDate == null || dueDate.isBefore(LocalDate.now()) || dueDate.isAfter(LocalDate.now().plusDays(90))) {
                throw new BusinessRuleException("Choose a return date within the next 90 days.");
            }
        } else if (dueDate != null) {
            throw new BusinessRuleException("A return date is only needed for borrowing.");
        }

        BookRequest request = requests.save(new BookRequest(book, requester, offeredBook, input.requestType(), dueDate));
        notifications.notify(book.getOwner(), request, requester.getName() + " requested “" + book.getTitle() + "”.");
        return RequestResponse.from(request);
    }

    @Override @Transactional(readOnly = true)
    public List<RequestResponse> myRequests(User user) {
        // The student can follow requests they sent and requests received for their own listings.
        List<BookRequest> combined = new ArrayList<>(requests.findByRequesterIdOrderByCreatedAtDesc(user.getId()));
        combined.addAll(requests.findByOwnerIdOrderByCreatedAtDesc(user.getId()));
        return combined.stream().distinct().map(RequestResponse::from).toList();
    }

    @Override
    public RequestResponse approve(Long requestId, User actor) {
        BookRequest request = getRequest(requestId);
        // The row lock makes competing approvals wait; the second approver then sees the changed status.
        Book target = catalog.lockBook(request.getBook().getId());
        requireOriginalOwnerOrAdmin(request, actor);
        if (request.getStatus() != RequestStatus.PENDING || target.getStatus() != BookStatus.AVAILABLE) {
            throw new BusinessRuleException("This request is no longer pending for an available book.");
        }

        User originalOwner = target.getOwner();
        if (request.getRequestType() == RequestType.BORROW) {
            target.setStatus(BookStatus.BORROWED);
            request.setStatus(RequestStatus.APPROVED);
        } else if (request.getRequestType() == RequestType.DONATION) {
            target.changeOwner(request.getRequester());
            target.setStatus(BookStatus.TRANSFERRED);
            request.setStatus(RequestStatus.COMPLETED);
        } else {
            Book offered = request.getOfferedBook();
            if (offered == null || offered.getStatus() != BookStatus.AVAILABLE
                    || !offered.getOwner().getId().equals(request.getRequester().getId())) {
                throw new BusinessRuleException("The offered exchange book is no longer available.");
            }
            target.changeOwner(request.getRequester());
            target.setStatus(BookStatus.TRANSFERRED);
            offered.changeOwner(originalOwner);
            offered.setStatus(BookStatus.TRANSFERRED);
            request.setStatus(RequestStatus.COMPLETED);
            closeOtherPendingRequests(offered, request);
        }
        closeOtherPendingRequests(target, request);
        notifications.notify(request.getRequester(), request, messageForApproval(request));
        return RequestResponse.from(request);
    }

    @Override
    public RequestResponse reject(Long requestId, User actor) {
        BookRequest request = getRequest(requestId);
        requireOriginalOwnerOrAdmin(request, actor);
        if (request.getStatus() != RequestStatus.PENDING) throw new BusinessRuleException("Only pending requests can be rejected.");
        request.setStatus(RequestStatus.REJECTED);
        notifications.notify(request.getRequester(), request, "Your request for “" + request.getBook().getTitle() + "” was declined.");
        return RequestResponse.from(request);
    }

    @Override
    public RequestResponse returnBook(Long requestId, User actor) {
        BookRequest request = getRequest(requestId);
        if (request.getRequestType() != RequestType.BORROW || request.getStatus() != RequestStatus.APPROVED) {
            throw new BusinessRuleException("Only an active borrowing can be returned.");
        }
        if (!request.getRequester().getId().equals(actor.getId())) {
            throw new BusinessRuleException("Only the student who borrowed this book can mark it returned.");
        }
        request.getBook().setStatus(BookStatus.AVAILABLE);
        request.setStatus(RequestStatus.RETURNED);
        notifications.notify(request.getBook().getOwner(), request, "“" + request.getBook().getTitle() + "” has been returned.");
        return RequestResponse.from(request);
    }

    @Transactional(readOnly = true)
    public long countActiveBorrowings(Long studentId) {
        return requests.countByRequesterIdAndRequestTypeAndStatus(studentId, RequestType.BORROW, RequestStatus.APPROVED);
    }

    private BookRequest getRequest(Long id) {
        return requests.findById(id).orElseThrow(() -> new ResourceNotFoundException("Request " + id + " was not found."));
    }

    private void requireOriginalOwnerOrAdmin(BookRequest request, User actor) {
        if (actor.getRole() != UserRole.ADMIN && !request.getOwner().getId().equals(actor.getId())) {
            throw new BusinessRuleException("Only the original listing owner can respond to this request.");
        }
    }

    private void closeOtherPendingRequests(Book book, BookRequest completedRequest) {
        for (BookRequest other : requests.findByBookIdAndStatusAndIdNot(book.getId(), RequestStatus.PENDING, completedRequest.getId())) {
            other.setStatus(RequestStatus.REJECTED);
            notifications.notify(other.getRequester(), other, "The listing for “" + book.getTitle() + "” is no longer available.");
        }
    }

    private String messageForApproval(BookRequest request) {
        return request.getRequestType() == RequestType.BORROW
                ? "Your borrowing request for “" + request.getBook().getTitle() + "” was approved."
                : "Your request for “" + request.getBook().getTitle() + "” is complete.";
    }
}
