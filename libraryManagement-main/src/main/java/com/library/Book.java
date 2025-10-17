package com.library;

/**
 * Book class represents a book entity in the library system.
 * Contains book details: ID, title, author, and availability status.
 */
public class Book {
    private int id;
    private String title;
    private String author;
    private String status;

    /**
     * Default constructor
     */
    public Book() {
    }

    /**
     * Parameterized constructor without ID (for new books)
     * @param title Book title
     * @param author Book author
     * @param status Availability status (available/issued)
     */
    public Book(String title, String author, String status) {
        this.title = title;
        this.author = author;
        this.status = status;
    }

    /**
     * Parameterized constructor with all fields
     * @param id Book ID
     * @param title Book title
     * @param author Book author
     * @param status Availability status
     */
    public Book(int id, String title, String author, String status) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.status = status;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * String representation of Book object
     * @return Formatted book details
     */
    @Override
    public String toString() {
        return String.format("ID: %-5d | Title: %-30s | Author: %-25s | Status: %s",
                id, title, author, status);
    }
}
