package com.bookexchange.entity;

import com.bookexchange.enums.ListingType;
import com.bookexchange.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserPolymorphismTest {
    @Test
    void studentCanManageOnlyTheirOwnBook() {
        Student student = new Student("Asha", "asha@example.edu", "encoded");
        ReflectionTestUtils.setField(student, "id", 7L);
        User anotherOwner = mock(User.class);
        when(anotherOwner.getId()).thenReturn(8L);
        Book book = mock(Book.class);
        when(book.getOwner()).thenReturn(anotherOwner);

        assertFalse(student.canManage(book));
        assertEquals(UserRole.STUDENT, student.getRole());
    }

    @Test
    void adminCanManageAnyExistingBook() {
        Admin admin = new Admin("Admin", "admin@example.edu", "encoded");
        Book book = mock(Book.class);

        assertTrue(admin.canManage(book));
        assertEquals(UserRole.ADMIN, admin.getRole());
    }

    @Test
    void overloadedBookConstructorAppliesUsefulDefaults() {
        User owner = mock(User.class);
        Book book = new Book("Algorithms", "A. Author", "Computer Science", ListingType.BORROW, owner);

        assertEquals("Algorithms", book.getTitle());
        assertEquals("A. Author", book.getAuthor());
        assertEquals(com.bookexchange.enums.BookCondition.GOOD, book.getCondition());
        assertEquals(com.bookexchange.enums.BookStatus.AVAILABLE, book.getStatus());
    }
}
