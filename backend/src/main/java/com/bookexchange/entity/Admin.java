package com.bookexchange.entity;

import com.bookexchange.enums.UserRole;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends User {
    protected Admin() { }

    public Admin(String name, String email, String encodedPassword) {
        super(name, email, encodedPassword);
    }

    @Override public UserRole getRole() { return UserRole.ADMIN; }
    @Override public boolean canManage(Book book) { return book != null; }
}
