-- SQL Script to Initialize Library Management System Database
-- Database: library_db
-- Table: books

-- Drop table if exists (for clean setup)
DROP TABLE IF EXISTS books;

-- Create books table
CREATE TABLE books (
    id SERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'available',
    CONSTRAINT chk_status CHECK (status IN ('available', 'issued'))
);

-- Insert sample data (optional)
INSERT INTO books (title, author, status) VALUES
('The Great Gatsby', 'F. Scott Fitzgerald', 'available'),
('To Kill a Mockingbird', 'Harper Lee', 'available'),
('1984', 'George Orwell', 'available');

-- Verify table creation
SELECT * FROM books;
