package com.library;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * LibraryManager class handles all database operations for the library system.
 * Uses JDBC to connect to PostgreSQL database and perform CRUD operations.
 */
public class LibraryManager {
    private String url;
    private String username;
    private String password;

    /**
     * Constructor initializes database connection parameters from environment variables
     */
    public LibraryManager() {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("PostgreSQL JDBC Driver not found: " + e.getMessage());
        }
        
        String dbUrl = System.getenv("DATABASE_URL");
        
        if (dbUrl != null && !dbUrl.isEmpty()) {
            if (dbUrl.startsWith("postgresql://")) {
                String cleanUrl = dbUrl.substring("postgresql://".length());
                int atIndex = cleanUrl.indexOf('@');
                if (atIndex > 0) {
                    String credentials = cleanUrl.substring(0, atIndex);
                    String connectionString = cleanUrl.substring(atIndex + 1);
                    String[] credParts = credentials.split(":", 2);
                    this.username = credParts[0];
                    this.password = credParts.length > 1 ? credParts[1] : "";
                    this.url = "jdbc:postgresql://" + connectionString;
                } else {
                    this.url = "jdbc:" + dbUrl;
                    this.username = System.getenv("PGUSER");
                    this.password = System.getenv("PGPASSWORD");
                }
            } else if (dbUrl.startsWith("jdbc:")) {
                this.url = dbUrl;
                this.username = System.getenv("PGUSER");
                this.password = System.getenv("PGPASSWORD");
            } else {
                this.url = dbUrl;
                this.username = System.getenv("PGUSER");
                this.password = System.getenv("PGPASSWORD");
            }
        } else {
            this.url = "jdbc:postgresql://localhost:5432/library_db";
            this.username = "postgres";
            this.password = "password";
        }
    }

    /**
     * Establishes connection to PostgreSQL database
     * @return Connection object
     * @throws SQLException if connection fails
     */
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * Initializes the database by creating the books table
     */
    public void initializeDatabase() {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS books (" +
                "id SERIAL PRIMARY KEY, " +
                "title VARCHAR(255) NOT NULL, " +
                "author VARCHAR(255) NOT NULL, " +
                "status VARCHAR(20) NOT NULL DEFAULT 'available', " +
                "CONSTRAINT chk_status CHECK (status IN ('available', 'issued'))" +
                ")";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSQL);
            System.out.println("Database initialized successfully!");
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }

    /**
     * Adds a new book to the library database
     * @param book Book object to add
     * @return true if book is added successfully, false otherwise
     */
    public boolean addBook(Book book) {
        String insertSQL = "INSERT INTO books (title, author, status) VALUES (?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(insertSQL)) {
            
            pstmt.setString(1, book.getTitle());
            pstmt.setString(2, book.getAuthor());
            pstmt.setString(3, book.getStatus());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error adding book: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves all books from the database
     * @return List of all books
     */
    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        String selectSQL = "SELECT * FROM books ORDER BY id";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(selectSQL)) {

            while (rs.next()) {
                Book book = new Book(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("status")
                );
                books.add(book);
            }

        } catch (SQLException e) {
            System.err.println("Error retrieving books: " + e.getMessage());
        }

        return books;
    }

    /**
     * Issues a book to a student (marks book as issued)
     * @param bookId ID of the book to issue
     * @return true if book is issued successfully, false otherwise
     */
    public boolean issueBook(int bookId) {
        String checkSQL = "SELECT status FROM books WHERE id = ?";
        String updateSQL = "UPDATE books SET status = 'issued' WHERE id = ?";

        try (Connection conn = getConnection()) {
            
            // Check if book exists and is available
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSQL)) {
                checkStmt.setInt(1, bookId);
                ResultSet rs = checkStmt.executeQuery();

                if (!rs.next()) {
                    System.out.println("Book with ID " + bookId + " not found!");
                    return false;
                }

                String status = rs.getString("status");
                if ("issued".equals(status)) {
                    System.out.println("Book is already issued!");
                    return false;
                }
            }

            // Update book status to issued
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSQL)) {
                updateStmt.setInt(1, bookId);
                int rowsAffected = updateStmt.executeUpdate();
                return rowsAffected > 0;
            }

        } catch (SQLException e) {
            System.err.println("Error issuing book: " + e.getMessage());
            return false;
        }
    }

    /**
     * Returns a book (marks book as available)
     * @param bookId ID of the book to return
     * @return true if book is returned successfully, false otherwise
     */
    public boolean returnBook(int bookId) {
        String checkSQL = "SELECT status FROM books WHERE id = ?";
        String updateSQL = "UPDATE books SET status = 'available' WHERE id = ?";

        try (Connection conn = getConnection()) {
            
            // Check if book exists and is issued
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSQL)) {
                checkStmt.setInt(1, bookId);
                ResultSet rs = checkStmt.executeQuery();

                if (!rs.next()) {
                    System.out.println("Book with ID " + bookId + " not found!");
                    return false;
                }

                String status = rs.getString("status");
                if ("available".equals(status)) {
                    System.out.println("Book is already available!");
                    return false;
                }
            }

            // Update book status to available
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSQL)) {
                updateStmt.setInt(1, bookId);
                int rowsAffected = updateStmt.executeUpdate();
                return rowsAffected > 0;
            }

        } catch (SQLException e) {
            System.err.println("Error returning book: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes a book from the database
     * @param bookId ID of the book to delete
     * @return true if book is deleted successfully, false otherwise
     */
    public boolean deleteBook(int bookId) {
        String deleteSQL = "DELETE FROM books WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(deleteSQL)) {
            
            pstmt.setInt(1, bookId);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected == 0) {
                System.out.println("Book with ID " + bookId + " not found!");
                return false;
            }

            return true;

        } catch (SQLException e) {
            System.err.println("Error deleting book: " + e.getMessage());
            return false;
        }
    }

    /**
     * Tests the database connection
     * @return true if connection is successful, false otherwise
     */
    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            System.out.println("Database connection successful!");
            return true;
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            return false;
        }
    }
}
