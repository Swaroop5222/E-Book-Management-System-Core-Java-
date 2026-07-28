package app;

import model.Book;
import model.User;
import service.BookService;
import service.BorrowService;
import service.UserService;

import java.util.Scanner;

public class Main {
    private static UserService userService = new UserService();
    private static BookService bookService = new BookService();
    private static BorrowService borrowService = new BorrowService();
    private static User loggedInUser = null;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            if (loggedInUser == null) {
                System.out.println("\n===== E BOOK MANAGEMENT SYSTEM =====");
                System.out.println("1. Register");
                System.out.println("2. Login");
                System.out.println("3. Exit");
                System.out.print("Enter choice: ");
                
                String choice = scanner.nextLine();
                
                if (choice.equals("1")) {
                    System.out.println("\n===== REGISTER =====");
                    System.out.print("Enter Name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter Email: ");
                    String email = scanner.nextLine();
                    System.out.print("Enter Password: ");
                    String password = scanner.nextLine();
                    
                    if (userService.register(name, email, password)) {
                        System.out.println("Registration Successful.");
                    }
                } else if (choice.equals("2")) {
                    System.out.println("\n===== LOGIN =====");
                    System.out.print("Enter Email: ");
                    String email = scanner.nextLine();
                    System.out.print("Enter Password: ");
                    String password = scanner.nextLine();
                    
                    loggedInUser = userService.login(email, password);
                    if (loggedInUser != null) {
                        System.out.println("Login Successful.");
                        System.out.println("Welcome " + loggedInUser.getName());
                    }
                } else if (choice.equals("3")) {
                    System.exit(0);
                } else {
                    System.out.println("Invalid choice.");
                }
            } else {
                System.out.println("\n==============================");
                System.out.println("E BOOK MANAGEMENT SYSTEM");
                System.out.println("==============================");
                System.out.println("1. View All Books");
                System.out.println("2. Search Book");
                System.out.println("3. View My Borrowed Books");
                System.out.println("4. Return Book");
                System.out.println("5. Logout");
                System.out.print("Enter choice: ");
                
                String choice = scanner.nextLine();
                
                if (choice.equals("1")) {
                    bookService.displayBooks();
                    System.out.println("\nWould you like to select a book?");
                    System.out.println("1.Yes");
                    System.out.println("2.No");
                    System.out.print("Enter choice: ");
                    String selChoice = scanner.nextLine();
                    
                    if (selChoice.equals("1")) {
                        System.out.print("Enter Book ID: ");
                        String bookId = scanner.nextLine();
                        Book book = bookService.getBookById(bookId);
                        
                        if (book != null) {
                            System.out.println("\nSelected Book");
                            System.out.println("Title: " + book.getTitle());
                            System.out.println("Author: " + book.getAuthor());
                            System.out.println("Category: " + book.getCategory());
                            
                            System.out.println("\nDo you want to borrow this book?");
                            System.out.println("1.Yes");
                            System.out.println("2.No");
                            System.out.print("Enter choice: ");
                            String borrowChoice = scanner.nextLine();
                            
                            if (borrowChoice.equals("1")) {
                                borrowService.borrowBook(loggedInUser, book);
                            }
                        } else {
                            System.out.println("Book Not Found.");
                        }
                    }
                } else if (choice.equals("2")) {
                    System.out.print("Enter Book Title: ");
                    String title = scanner.nextLine();
                    Book book = bookService.searchBook(title);
                    
                    if (book != null) {
                        System.out.println("\nSelected Book");
                        System.out.println("Title: " + book.getTitle());
                        System.out.println("Author: " + book.getAuthor());
                        System.out.println("Category: " + book.getCategory());
                        
                        System.out.println("\nDo you want to borrow this book?");
                        System.out.println("1.Yes");
                        System.out.println("2.No");
                        System.out.print("Enter choice: ");
                        String borrowChoice = scanner.nextLine();
                        
                        if (borrowChoice.equals("1")) {
                            borrowService.borrowBook(loggedInUser, book);
                        }
                    } else {
                        System.out.println("Book Not Found.");
                    }
                } else if (choice.equals("3")) {
                    borrowService.displayBorrowedBooks(loggedInUser);
                } else if (choice.equals("4")) {
                    borrowService.displayBorrowedBooks(loggedInUser);
                    System.out.print("\nEnter Borrow ID to return: ");
                    String borrowId = scanner.nextLine();
                    borrowService.returnBook(loggedInUser, borrowId);
                } else if (choice.equals("5")) {
                    loggedInUser = null;
                    System.out.println("Logout Successful.");
                } else {
                    System.out.println("Invalid choice.");
                }
            }
        }
    }
}
