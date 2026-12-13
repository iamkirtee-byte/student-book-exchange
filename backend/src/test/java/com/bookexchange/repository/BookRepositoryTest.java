package com.bookexchange.repository;

import com.bookexchange.entity.Book;
import com.bookexchange.entity.Student;
import com.bookexchange.enums.BookCondition;
import com.bookexchange.enums.BookStatus;
import com.bookexchange.enums.ListingType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(showSql = false, properties = {"spring.flyway.enabled=false", "spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class BookRepositoryTest {
    @Autowired private UserRepository users;
    @Autowired private BookRepository books;

    @Test
    void storesListingsAndSearchesThemWithDatabaseFiltersAndPagination() {
        Student owner = users.saveAndFlush(new Student("Asha Reader", "asha@example.edu", "encoded-password"));
        Book available = books.saveAndFlush(new Book("Graph Theory", "M. Author", "Computer Science", null,
                "A graph algorithms text", BookCondition.GOOD, ListingType.BORROW, owner));
        books.saveAndFlush(new Book("Hidden Graphs", "N. Author", "Computer Science", null,
                null, BookCondition.GOOD, ListingType.BORROW, owner));
        Book removed = books.saveAndFlush(new Book("Old Graphs", "O. Author", "Computer Science", null,
                null, BookCondition.GOOD, ListingType.BORROW, owner));
        removed.setStatus(BookStatus.REMOVED);
        books.saveAndFlush(removed);

        Page<Book> result = books.searchAvailable("graph", ListingType.BORROW, BookCondition.GOOD,
                PageRequest.of(0, 1, Sort.by(Sort.Direction.ASC, "title")));

        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getId()).isEqualTo(available.getId());
        assertThat(result.getContent().get(0).getOwner().getEmail()).isEqualTo("asha@example.edu");
    }
}
