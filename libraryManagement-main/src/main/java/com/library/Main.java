package com.library;

import java.util.List;
import java.util.Scanner;

/**
 * Main class provides the console-based menu-driven interface
 * for the Library Management System.
 */
public class Main {
    private static LibraryManager libraryManager;
    private static Scanner scanner;

    public static void main(String[] args) {
        libraryManager = new LibraryManager();
        scanner = new Scanner(System.in);

        System.out.println("==============================================");
        System.out.println("   LIBRARY MANAGEMENT SYSTEM - Welcome!      ");
        System.out.println("==============================================\n");

        // Test database connection and initialize
        if (!libraryManager.testConnection()) {
            System.err.println("Cannot connect to database. Please check your database configuration.");
            return;
        }

        libraryManager.initializeDatabase();

        // Main menu loop
        boolean running = true;
        while (running) {
            try {
                displayMenu();
                int choice = getIntInput("Enter your choice: ");

                switch (choice) {
                    case 1:
                        addBook();
                        break;
                    case 2:
                        viewAllBooks();
                        break;
                    case 3:
                        issueBook();
                        break;
                    case 4:
                        returnBook();
                        break;
                    case 5:
                        deleteBook();
                        break;
                    case 6:
                        System.out.println("\n==============================================");
                        System.out.println("Thank you for using Library Management System!");
                        System.out.println("==============================================\n");
                        running = false;
                        break;
                    default:
                        System.out.println("\n❌ Invalid choice! Please select between 1-6.\n");
                }
            } catch (Exception e) {
                System.err.println("\n❌ Error: " + e.getMessage() + "\n");
                scanner.nextLine(); // Clear invalid input
            }
        }

        scanner.close();
    }

    /**
     * Displays the main menu options
     */
    private static void displayMenu() {
        System.out.println("==============================================");
        System.out.println("           LIBRARY MANAGEMENT MENU           ");
        System.out.println("==============================================");
        System.out.println("1. Add New Book");
        System.out.println("2. View All Books");
        System.out.println("3. Issue a Book");
        System.out.println("4. Return a Book");
        System.out.println("5. Delete a Book");
        System.out.println("6. Exit");
        System.out.println("==============================================");
    }

    /**
     * Adds a new book to the library
     */
    private static void addBook() {
        System.out.println("\n--- ADD NEW BOOK ---");
        
        scanner.nextLine(); // Clear buffer
        
        System.out.print("Enter book title: ");
        String title = scanner.nextLine().trim();
        
        if (title.isEmpty()) {
            System.out.println("❌ Title cannot be empty!\n");
            return;
        }

        System.out.print("Enter book author: ");
        String author = scanner.nextLine().trim();
        
        if (author.isEmpty()) {
            System.out.println("❌ Author cannot be empty!\n");
            return;
        }

        Book book = new Book(title, author, "available");

        if (libraryManager.addBook(book)) {
            System.out.println("✅ Book added successfully!\n");
        } else {
            System.out.println("❌ Failed to add book!\n");
        }
    }

    /**
     * Displays all books in the library
     */
    private static void viewAllBooks() {
        System.out.println("\n--- ALL BOOKS IN LIBRARY ---");
        
        List<Book> books = libraryManager.getAllBooks();

        if (books.isEmpty()) {
            System.out.println("No books found in the library.\n");
            return;
        }

        System.out.println("=".repeat(100));
        System.out.printf("%-5s | %-30s | %-25s | %-10s%n", "ID", "Title", "Author", "Status");
        System.out.println("=".repeat(100));

        for (Book book : books) {
            System.out.println(book);
        }

        System.out.println("=".repeat(100));
        System.out.println("Total books: " + books.size() + "\n");
    }

    /**
     * Issues a book to a student
     */
    private static void issueBook() {
        System.out.println("\n--- ISSUE BOOK ---");
        
        int bookId = getIntInput("Enter Book ID to issue: ");

        if (libraryManager.issueBook(bookId)) {
            System.out.println("✅ Book issued successfully!\n");
        } else {
            System.out.println("❌ Failed to issue book!\n");
        }
    }

    /**
     * Returns a book to the library
     */
    private static void returnBook() {
        System.out.println("\n--- RETURN BOOK ---");
        
        int bookId = getIntInput("Enter Book ID to return: ");

        if (libraryManager.returnBook(bookId)) {
            System.out.println("✅ Book returned successfully!\n");
        } else {
            System.out.println("❌ Failed to return book!\n");
        }
    }

    /**
     * Deletes a book from the library
     */
    private static void deleteBook() {
        System.out.println("\n--- DELETE BOOK ---");
        
        int bookId = getIntInput("Enter Book ID to delete: ");

        System.out.print("Are you sure you want to delete this book? (yes/no): ");
        scanner.nextLine(); // Clear buffer
        String confirmation = scanner.nextLine().trim().toLowerCase();

        if (confirmation.equals("yes") || confirmation.equals("y")) {
            if (libraryManager.deleteBook(bookId)) {
                System.out.println("✅ Book deleted successfully!\n");
            } else {
                System.out.println("❌ Failed to delete book!\n");
            }
        } else {
            System.out.println("❌ Deletion cancelled.\n");
        }
    }

    /**
     * Helper method to get integer input from user with error handling
     * @param prompt Message to display to user
     * @return Integer value entered by user
     */
    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.print("Invalid input! Please enter a number: ");
            scanner.next();
        }
        return scanner.nextInt();
    }
}
