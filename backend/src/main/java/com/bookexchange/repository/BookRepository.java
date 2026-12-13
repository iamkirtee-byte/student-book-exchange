package com.bookexchange.repository;

import com.bookexchange.entity.Book;
import com.bookexchange.enums.BookCondition;
import com.bookexchange.enums.BookStatus;
import com.bookexchange.enums.ListingType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.util.Optional;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Book b where b.id = :id")
    Optional<Book> lockById(@Param("id") Long id);

    @Query("select b from Book b where b.status = com.bookexchange.enums.BookStatus.AVAILABLE " +
            "and (:keyword = '' or lower(b.title) like lower(concat('%', :keyword, '%')) " +
            "or lower(b.author) like lower(concat('%', :keyword, '%')) " +
            "or lower(b.subject) like lower(concat('%', :keyword, '%'))) " +
            "and (:listingType is null or b.listingType = :listingType) " +
            "and (:condition is null or b.condition = :condition)")
    Page<Book> searchAvailable(@Param("keyword") String keyword,
                               @Param("listingType") ListingType listingType,
                               @Param("condition") BookCondition condition,
                               Pageable pageable);

    List<Book> findTop5ByOwnerIdOrderByCreatedAtDesc(Long ownerId);
    List<Book> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);
    long countByOwnerId(Long ownerId);
    long countByOwnerIdAndStatus(Long ownerId, BookStatus status);
    long countByStatus(BookStatus status);
    @Query("select b.status, count(b) from Book b group by b.status")
    List<Object[]> countBooksByStatus();
}
