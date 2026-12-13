package com.bookexchange.repository;

import com.bookexchange.entity.BookRequest;
import com.bookexchange.enums.RequestStatus;
import com.bookexchange.enums.RequestType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookRequestRepository extends JpaRepository<BookRequest, Long> {
    List<BookRequest> findByRequesterIdOrderByCreatedAtDesc(Long requesterId);
    List<BookRequest> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);
    List<BookRequest> findAllByOrderByCreatedAtDesc();
    List<BookRequest> findByBookIdAndStatusAndIdNot(Long bookId, RequestStatus status, Long id);
    boolean existsByBookIdAndRequesterIdAndStatus(Long bookId, Long requesterId, RequestStatus status);
    long countByOwnerIdAndStatus(Long ownerId, RequestStatus status);
    long countByStatus(RequestStatus status);
    long countByRequesterIdAndRequestTypeAndStatus(Long requesterId, RequestType type, RequestStatus status);
}
