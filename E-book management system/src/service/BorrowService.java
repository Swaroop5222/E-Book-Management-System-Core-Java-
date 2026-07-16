package service;

import model.Book;
import model.BorrowRecord;
import model.User;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;

public class BorrowService {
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
    private static final String FILE_PATH = DATA_FOLDER + "borrowed_books.txt";
    private BookService bookService = new BookService();

    public void borrowBook(User user, Book book) {
        ArrayList<BorrowRecord> records = loadBorrowRecords();
        
        // Generate Borrow ID
        String borrowId = "BR001";
        if (!records.isEmpty()) {
            String lastId = records.get(records.size() - 1).getBorrowId();
            int num = Integer.parseInt(lastId.substring(2)) + 1;
            borrowId = String.format("BR%03d", num);
        }

        String borrowDate = LocalDate.now().toString();

        BorrowRecord newRecord = new BorrowRecord(
                borrowId, book.getBookId(), book.getTitle(), book.getAuthor(),
                user.getEmail(), user.getName(), borrowDate, "Not Returned", "BORROWED"
        );
        records.add(newRecord);
        saveBorrowRecords(records);

        bookService.removeBook(book.getBookId());
        System.out.println("Book Borrowed Successfully.");
    }

    public void returnBook(User user, String borrowId) {
        ArrayList<BorrowRecord> records = loadBorrowRecords();
        boolean found = false;

        for (BorrowRecord record : records) {
            if (record.getBorrowId().equalsIgnoreCase(borrowId) && 
                record.getBorrowerEmail().equalsIgnoreCase(user.getEmail()) &&
                record.getStatus().equals("BORROWED")) {
                
                record.setStatus("RETURNED");
                record.setReturnDate(LocalDate.now().toString());
                
                // Add the book back to the catalogue
                Book bookToReturn = new Book(
                        record.getBookId(), record.getTitle(), record.getAuthor(), "General"
                );
                bookService.addBook(bookToReturn);
                
                found = true;
                break;
            }
        }

        if (found) {
            saveBorrowRecords(records);
            System.out.println("Book Returned Successfully.");
        } else {
            System.out.println("Invalid Borrow ID or you have not borrowed this book.");
        }
    }

    public void displayBorrowedBooks(User user) {
        ArrayList<BorrowRecord> records = loadBorrowRecords();
        System.out.println("Borrow ID\tBook Title\tBorrow Date");
        for (BorrowRecord record : records) {
            if (record.getBorrowerEmail().equalsIgnoreCase(user.getEmail()) &&
                record.getStatus().equals("BORROWED")) {
                System.out.println(record.getBorrowId() + "\t\t" + record.getTitle() + "\t" + record.getBorrowDate());
            }
        }
    }

    private ArrayList<BorrowRecord> loadBorrowRecords() {
        ArrayList<BorrowRecord> records = new ArrayList<>();
        java.io.File file = new java.io.File(FILE_PATH);
        
        System.out.println("Absolute Path:\n" + file.getAbsolutePath());
        System.out.println("Exists:\n" + file.exists());
        
        if (!file.exists()) {
            return records;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                // Expecting 9 parts: borrowId,bookId,title,author,borrowerEmail,borrowerName,borrowDate,returnDate,status
                if (parts.length >= 9) {
                    BorrowRecord record = new BorrowRecord(
                            parts[0].trim(), parts[1].trim(), parts[2].trim(), parts[3].trim(), parts[4].trim(), 
                            parts[5].trim(), parts[6].trim(), parts[7].trim(), parts[8].trim()
                    );
                    records.add(record);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading borrow records: " + e.getMessage());
        }
        
        return records;
    }

    private void saveBorrowRecords(ArrayList<BorrowRecord> records) {
        java.io.File file = new java.io.File(FILE_PATH);
        System.out.println("Absolute Path:\n" + file.getAbsolutePath());
        System.out.println("Exists:\n" + file.exists());
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (BorrowRecord record : records) {
                writer.write(record.getBorrowId() + "," + record.getBookId() + "," +
                             record.getTitle() + "," + record.getAuthor() + "," +
                             record.getBorrowerEmail() + "," + record.getBorrowerName() + "," +
                             record.getBorrowDate() + "," + record.getReturnDate() + "," +
                             record.getStatus());
                writer.newLine();
            }
            writer.flush();
        } catch (IOException e) {
            System.out.println("Error saving borrow records: " + e.getMessage());
        }
        System.out.println("Exists:\n" + file.exists());
    }
}

