-- ============================================================
-- Library Management System - Database Setup Script
-- Database: library_management
-- ============================================================

CREATE DATABASE IF NOT EXISTS library_management
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE library_management;

DROP TABLE IF EXISTS books;

CREATE TABLE books (
    book_id             VARCHAR(20)     NOT NULL,
    title               VARCHAR(200)    NOT NULL,
    author              VARCHAR(150)    NOT NULL,
    category            VARCHAR(100)    NOT NULL,
    publisher           VARCHAR(150)    NOT NULL,
    price               DECIMAL(10, 2)  NOT NULL,
    availability_status VARCHAR(20)     NOT NULL DEFAULT 'AVAILABLE',
    created_at          TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (book_id),
    CONSTRAINT chk_availability CHECK (availability_status IN ('AVAILABLE', 'ISSUED'))
) ENGINE=InnoDB;

INSERT INTO books (book_id, title, author, category, publisher, price, availability_status) VALUES
('B001', 'Effective Java', 'Joshua Bloch', 'Programming', 'Addison-Wesley', 45.99, 'AVAILABLE'),
('B002', 'Clean Code', 'Robert C. Martin', 'Programming', 'Prentice Hall', 39.99, 'AVAILABLE'),
('B003', 'Design Patterns', 'Gang of Four', 'Software Engineering', 'Addison-Wesley', 54.50, 'AVAILABLE'),
('B004', 'The Pragmatic Programmer', 'Hunt & Thomas', 'Programming', 'Addison-Wesley', 42.00, 'ISSUED'),
('B005', 'Head First Java', 'Kathy Sierra', 'Programming', 'O''Reilly Media', 35.75, 'AVAILABLE');

CREATE TABLE IF NOT EXISTS students (
    student_id          VARCHAR(20)     NOT NULL,
    name                VARCHAR(100)    NOT NULL,
    password            VARCHAR(100)    NOT NULL,
    email               VARCHAR(100),
    department          VARCHAR(100),
    member_type         VARCHAR(20)     NOT NULL DEFAULT 'STUDENT',
    created_at          TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (student_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS issued_books (
    issue_id            INT             AUTO_INCREMENT,
    book_id             VARCHAR(20)     NOT NULL,
    student_id          VARCHAR(20)     NOT NULL,
    issue_date          TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    due_date            TIMESTAMP       NOT NULL,
    PRIMARY KEY (issue_id),
    FOREIGN KEY (book_id) REFERENCES books(book_id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS borrow_history (
    history_id          INT             AUTO_INCREMENT,
    book_id             VARCHAR(20)     NOT NULL,
    student_id          VARCHAR(20)     NOT NULL,
    issue_date          TIMESTAMP       NOT NULL,
    due_date            TIMESTAMP       NOT NULL,
    return_date         TIMESTAMP       NULL,
    status              VARCHAR(20)     NOT NULL,
    PRIMARY KEY (history_id),
    FOREIGN KEY (book_id) REFERENCES books(book_id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS activity_logs (
    log_id              INT             AUTO_INCREMENT,
    log_timestamp       TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    username            VARCHAR(50)     NOT NULL,
    role                VARCHAR(20)     NOT NULL,
    action              VARCHAR(100)    NOT NULL,
    book_id             VARCHAR(20)     NULL,
    student_id          VARCHAR(20)     NULL,
    PRIMARY KEY (log_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS login_logs (
    login_log_id        INT             AUTO_INCREMENT,
    username            VARCHAR(50)     NOT NULL,
    role                VARCHAR(20)     NOT NULL,
    login_timestamp     TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    status              VARCHAR(20)     NOT NULL,
    PRIMARY KEY (login_log_id)
) ENGINE=InnoDB;

INSERT IGNORE INTO students (student_id, name, password, email, department) VALUES
('S1001', 'Hemanth M', 'password123', 'hemanth@atria.edu', 'Computer Science'),
('S1002', 'John Doe', 'password123', 'john.doe@atria.edu', 'Information Science'),
('S1003', 'Jane Smith', 'password123', 'jane.smith@atria.edu', 'Electronics');

