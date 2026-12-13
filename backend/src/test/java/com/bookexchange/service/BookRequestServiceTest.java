package com.bookexchange.service;

import com.bookexchange.dto.RequestCreateRequest;
import com.bookexchange.dto.RequestResponse;
import com.bookexchange.entity.Book;
import com.bookexchange.entity.User;
import com.bookexchange.enums.BookStatus;
import com.bookexchange.enums.ListingType;
import com.bookexchange.enums.RequestStatus;
import com.bookexchange.enums.RequestType;
import com.bookexchange.exception.BusinessRuleException;
import com.bookexchange.exception.DuplicateRequestException;
import com.bookexchange.repository.BookRepository;
import com.bookexchange.repository.BookRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookRequestServiceTest {
    @Mock private BookRequestRepository requests;
    @Mock private BookRepository books;
    @Mock private BookCatalogService catalog;
    @Mock private NotificationService notifications;
    @InjectMocks private BookRequestService service;

    private User requester;
    private User owner;
    private Book availableBorrowBook;

    @BeforeEach
    void setUp() {
        requester = mock(User.class);
        owner = mock(User.class);
        availableBorrowBook = mock(Book.class);
        lenient().when(requester.getId()).thenReturn(2L);
        lenient().when(requester.getName()).thenReturn("Riya Student");
        lenient().when(owner.getId()).thenReturn(1L);
        lenient().when(owner.getName()).thenReturn("Sam Student");
        lenient().when(catalog.lockBook(41L)).thenReturn(availableBorrowBook);
        lenient().when(availableBorrowBook.getId()).thenReturn(41L);
        lenient().when(availableBorrowBook.getTitle()).thenReturn("Database Systems");
        lenient().when(availableBorrowBook.getOwner()).thenReturn(owner);
        lenient().when(availableBorrowBook.getListingType()).thenReturn(ListingType.BORROW);
        lenient().when(availableBorrowBook.getStatus()).thenReturn(BookStatus.AVAILABLE);
    }

    @Test
    void createsBorrowRequestAndNotifiesOwner() {
        when(requests.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        LocalDate returnDate = LocalDate.now().plusDays(14);
        RequestCreateRequest input = new RequestCreateRequest(RequestType.BORROW, null, returnDate);

        RequestResponse result = service.create(41L, input, requester);

        assertEquals("Database Systems", result.bookTitle());
        assertEquals(RequestStatus.PENDING, result.status());
        assertEquals(returnDate, result.expectedReturnDate());
        verify(notifications).notify(eq(owner), any(), contains("Riya Student"));
    }

    @Test
    void preventsAStudentFromRequestingTheirOwnBook() {
        when(availableBorrowBook.getOwner()).thenReturn(requester);
        RequestCreateRequest input = new RequestCreateRequest(RequestType.BORROW, null, LocalDate.now().plusDays(7));

        assertThrows(BusinessRuleException.class, () -> service.create(41L, input, requester));
        verify(requests, never()).save(any());
    }

    @Test
    void requestTypeMustMatchListingType() {
        RequestCreateRequest input = new RequestCreateRequest(RequestType.DONATION, null, null);

        assertThrows(BusinessRuleException.class, () -> service.create(41L, input, requester));
        verify(requests, never()).save(any());
    }

    @Test
    void preventsDuplicatePendingRequests() {
        when(requests.existsByBookIdAndRequesterIdAndStatus(41L, 2L, RequestStatus.PENDING)).thenReturn(true);
        RequestCreateRequest input = new RequestCreateRequest(RequestType.BORROW, null, LocalDate.now().plusDays(7));

        assertThrows(DuplicateRequestException.class, () -> service.create(41L, input, requester));
        verify(requests, never()).save(any());
    }

    @Test
    void borrowingRequiresAValidReturnDate() {
        RequestCreateRequest input = new RequestCreateRequest(RequestType.BORROW, null, null);

        assertThrows(BusinessRuleException.class, () -> service.create(41L, input, requester));
        verify(requests, never()).save(any());
    }
}
