package service;

import model.Book;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class BookService {
    private static final String DATA_FOLDER;
    static {
        String baseDir = System.getProperty("user.dir");
        if (baseDir.endsWith("src" + java.io.File.separator + "app") || baseDir.endsWith("src/app")) {
            baseDir = new java.io.File(baseDir).getParentFile().getParent();
        } else if (baseDir.endsWith("src")) {
            baseDir = new java.io.File(baseDir).getParent();
        }
        DATA_FOLDER = baseDir + java.io.File.separator + "src" + java.io.File.separator + "data" + java.io.File.separator;
    }
    private static final String FILE_PATH = DATA_FOLDER + "books.txt";

    public ArrayList<Book> loadBooks() {
        ArrayList<Book> books = new ArrayList<>();
        java.io.File file = new java.io.File(FILE_PATH);
        
        // System.out.println("Absolute Path:\n" + file.getAbsolutePath());
        // System.out.println("Exists:\n" + file.exists());
        
        if (!file.exists()) {
            return books;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    Book book = new Book(parts[0].trim(), parts[1].trim(), parts[2].trim(), parts[3].trim());
                    books.add(book);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading books: " + e.getMessage());
        }
        
        return books;
    }

    public void displayBooks() {
        ArrayList<Book> books = loadBooks();
        System.out.println("-------------------------------------------------------------");
        System.out.println("ID      TITLE                  AUTHOR");
        System.out.println("-------------------------------------------------------------");
        for (Book book : books) {
            System.out.printf("%-7s %-22s %s\n", book.getBookId(), book.getTitle(), book.getAuthor());
        }
        System.out.println("-------------------------------------------------------------");

        // Ask the user for AI recommendations (New Feature Integration)
        try {
            java.util.Scanner scanner = new java.util.Scanner(System.in);
            System.out.println("\nWould you like AI Book Recommendations? (Y/N)");
            String choice = scanner.nextLine().trim();
            if (choice.equalsIgnoreCase("Y")) {
                System.out.println("\nEnter your favorite topic:\n");
                String topic = scanner.nextLine().trim();
                System.out.println("\nGenerating recommendations...\n");

                AIRecommendationService aiRecommendationService = new AIRecommendationService();
                String recommendations = aiRecommendationService.getRecommendations(topic);
                System.out.println(recommendations);
                System.out.println("\n-------------------------------------------------------------");
            }
        } catch (Exception e) {
            System.out.println("\nUnable to fetch AI recommendations. Please try again later.");
            System.out.println("-------------------------------------------------------------");
        }
    }

    public Book searchBook(String title) {
        ArrayList<Book> books = loadBooks();
        for (Book book : books) {
            if (book.getTitle().toLowerCase().contains(title.toLowerCase())) {
                return book;
            }
        }
        return null;
    }

    public void removeBook(String bookId) {
        ArrayList<Book> books = loadBooks();
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getBookId().equalsIgnoreCase(bookId)) {
                books.remove(i);
                break;
            }
        }
        saveBooks(books);
    }

    public void addBook(Book book) {
        ArrayList<Book> books = loadBooks();
        books.add(book);
        saveBooks(books);
    }
    
    public Book getBookById(String bookId) {
        ArrayList<Book> books = loadBooks();
        for (Book book : books) {
            if (book.getBookId().equalsIgnoreCase(bookId)) {
                return book;
            }
        }
        return null;
    }

    private void saveBooks(ArrayList<Book> books) {
        java.io.File file = new java.io.File(FILE_PATH);
        System.out.println("Absolute Path:\n" + file.getAbsolutePath());
        System.out.println("Exists:\n" + file.exists());
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (Book book : books) {
                writer.write(book.getBookId() + "," + book.getTitle() + "," + book.getAuthor() + "," + book.getCategory());
                writer.newLine();
            }
            writer.flush();
        } catch (IOException e) {
            System.out.println("Error saving books.");
        }
        System.out.println("Exists:\n" + file.exists());
    }
}

