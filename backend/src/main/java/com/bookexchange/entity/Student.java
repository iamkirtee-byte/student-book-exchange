package com.bookexchange.entity;

import com.bookexchange.enums.UserRole;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("STUDENT")
public class Student extends User {
    protected Student() { }

    public Student(String name, String email, String encodedPassword) {
        super(name, email, encodedPassword);
    }

    @Override public UserRole getRole() { return UserRole.STUDENT; }

    @Override
    public boolean canManage(Book book) {
        return book != null && book.getOwner().getId().equals(getId());
    }
}
