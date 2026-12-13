CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    account_type VARCHAR(20) NOT NULL,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(160) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE TABLE books (
    id BIGINT NOT NULL AUTO_INCREMENT,
    version BIGINT NOT NULL DEFAULT 0,
    owner_id BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    author VARCHAR(120) NOT NULL,
    subject VARCHAR(100) NOT NULL,
    edition VARCHAR(40),
    description VARCHAR(800),
    book_condition VARCHAR(20) NOT NULL,
    listing_type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_books_owner FOREIGN KEY (owner_id) REFERENCES users(id),
    INDEX idx_books_status_type (status, listing_type),
    INDEX idx_books_title (title)
);

CREATE TABLE book_requests (
    id BIGINT NOT NULL AUTO_INCREMENT,
    book_id BIGINT NOT NULL,
    requester_id BIGINT NOT NULL,
    owner_id BIGINT NOT NULL,
    offered_book_id BIGINT,
    request_type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    expected_return_date DATE,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_requests_book FOREIGN KEY (book_id) REFERENCES books(id),
    CONSTRAINT fk_requests_requester FOREIGN KEY (requester_id) REFERENCES users(id),
    CONSTRAINT fk_requests_owner FOREIGN KEY (owner_id) REFERENCES users(id),
    CONSTRAINT fk_requests_offered_book FOREIGN KEY (offered_book_id) REFERENCES books(id),
    INDEX idx_requests_status (status),
    INDEX idx_requests_requester (requester_id)
);

CREATE TABLE notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    recipient_id BIGINT NOT NULL,
    request_id BIGINT,
    message VARCHAR(300) NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_notifications_recipient FOREIGN KEY (recipient_id) REFERENCES users(id),
    CONSTRAINT fk_notifications_request FOREIGN KEY (request_id) REFERENCES book_requests(id),
    INDEX idx_notifications_recipient (recipient_id, is_read)
);
