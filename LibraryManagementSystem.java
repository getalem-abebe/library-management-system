import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Scanner;

// ABSTRACTION: Base contract for library items
abstract class LibraryItem {
    private final String id;
    private String title;
    private boolean borrowed;
    private LocalDate dueDate;

    public LibraryItem(String id, String title) {
        this.id = id;
        this.title = title;
        this.borrowed = false;
        this.dueDate = null;
    }

    // ENCAPSULATION: Controlled getters, setters, and state methods
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title != null && !title.trim().isEmpty()) {
            this.title = title.trim();
        }
    }

    public boolean isBorrowed() {
        return borrowed;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public boolean borrowItem(int daysAllowed) {
        if (borrowed) {
            return false;
        }
        this.borrowed = true;
        this.dueDate = LocalDate.now().plusDays(daysAllowed);
        return true;
    }

    public long returnItem(long finePerDay) {
        long fine = calculateFine(finePerDay);
        this.borrowed = false;
        this.dueDate = null;
        return fine;
    }

    public long calculateFine(long finePerDay) {
        if (!borrowed || dueDate == null) {
            return 0;
        }
        long overdueDays = ChronoUnit.DAYS.between(dueDate, LocalDate.now());
        return overdueDays > 0 ? overdueDays * finePerDay : 0;
    }

    public abstract void displayInfo();
}

// INHERITANCE & POLYMORPHISM: Book extends LibraryItem
class Book extends LibraryItem {
    private String author;
    private String category;
    private static final int LOAN_PERIOD_DAYS = 14;
    private static final long FINE_PER_DAY = 10;

    public Book(String id, String title, String author, String category) {
        super(id, title);
        this.author = author;
        this.category = category;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        if (author != null && !author.trim().isEmpty()) {
            this.author = author.trim();
        }
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        if (category != null && !category.trim().isEmpty()) {
            this.category = category.trim();
        }
    }

    public int getLoanPeriodDays() {
        return LOAN_PERIOD_DAYS;
    }

    public long getFinePerDay() {
        return FINE_PER_DAY;
    }

    @Override
    public void displayInfo() {
        String status = isBorrowed()
                ? "Borrowed (Due: " + getDueDate() + ", Fine: " + calculateFine(FINE_PER_DAY) + " Birr)"
                : "Available";
        System.out.printf("ID: %-6s | Title: %-25s | Author: %-20s | Category: %-14s | Status: %s%n",
                getId(), getTitle(), author, category, status);
    }
}

// ENCAPSULATION: Library manager handling CRUD, search, and circulation
class Library {
    private final List<Book> books;

    public Library() {
        this.books = new ArrayList<>();
    }

    public Book findById(String id) {
        for (Book book : books) {
            if (book.getId().equalsIgnoreCase(id)) {
                return book;
            }
        }
        return null;
    }

    // Option 1: Add Book
    public boolean addBook(Book book) {
        if (book == null || findById(book.getId()) != null) {
            return false;
        }
        books.add(book);
        return true;
    }

    // Option 2: View All Books
    public void viewAllBooks() {
        if (books.isEmpty()) {
            System.out.println("No books available in the library.");
            return;
        }
        System.out.println("\n--- All Library Books (" + books.size() + ") ---");
        for (Book book : books) {
            book.displayInfo();
        }
    }

    // Option 3: Search Book (by ID, Title, Author, or Category)
    public List<Book> searchBooks(String query) {
        String keyword = query.toLowerCase().trim();
        List<Book> matches = new ArrayList<>();
        for (Book book : books) {
            if (book.getId().toLowerCase().contains(keyword)
                    || book.getTitle().toLowerCase().contains(keyword)
                    || book.getAuthor().toLowerCase().contains(keyword)
                    || book.getCategory().toLowerCase().contains(keyword)) {
                matches.add(book);
            }
        }
        return matches;
    }

    // Option 4: Update Book
    public boolean updateBook(String id, String newTitle, String newAuthor, String newCategory) {
        Book book = findById(id);
        if (book == null) {
            return false;
        }
        if (!newTitle.isEmpty()) {
            book.setTitle(newTitle);
        }
        if (!newAuthor.isEmpty()) {
            book.setAuthor(newAuthor);
        }
        if (!newCategory.isEmpty()) {
            book.setCategory(newCategory);
        }
        return true;
    }

    // Option 5: Delete Book
    public String deleteBook(String id) {
        Iterator<Book> iterator = books.iterator();
        while (iterator.hasNext()) {
            Book book = iterator.next();
            if (book.getId().equalsIgnoreCase(id)) {
                if (book.isBorrowed()) {
                    return "Cannot delete '" + book.getTitle() + "' because it is currently borrowed.";
                }
                iterator.remove();
                return "Book '" + book.getTitle() + "' (" + book.getId() + ") deleted successfully.";
            }
        }
        return "Book with ID '" + id + "' not found.";
    }

    // Option 6: Borrow Book
    public String borrowBook(String id) {
        Book book = findById(id);
        if (book == null) {
            return "Book with ID '" + id + "' not found.";
        }
        if (book.borrowItem(book.getLoanPeriodDays())) {
            return "Borrowed '" + book.getTitle() + "'. Due date: " + book.getDueDate();
        }
        return "Book '" + book.getTitle() + "' is already borrowed.";
    }

    // Option 7: Return Book
    public String returnBook(String id) {
        Book book = findById(id);
        if (book == null) {
            return "Book with ID '" + id + "' not found.";
        }
        if (!book.isBorrowed()) {
            return "Book '" + book.getTitle() + "' is not currently borrowed.";
        }
        long fine = book.returnItem(book.getFinePerDay());
        return "Returned '" + book.getTitle() + "'. Late fine: " + fine + " Birr.";
    }
}

public class LibraryManagementSystem {
    private static void loadSampleBooks(Library library) {
        library.addBook(new Book("B01", "Clean Code", "Robert C. Martin", "Programming"));
        library.addBook(new Book("B02", "Data Structures", "Mark Allen Weiss", "Algorithms"));
        library.addBook(new Book("B03", "Database Systems", "Ramakrishnan", "Databases"));
        library.addBook(new Book("B04", "Operating Systems", "Abraham Silberschatz", "Systems"));
        library.addBook(new Book("B05", "Computer Networks", "Andrew S. Tanenbaum", "Networking"));
    }

    private static void printMenu() {
        System.out.println("\n================ LIBRARY MANAGEMENT SYSTEM ================");
        System.out.println("1. Add Book");
        System.out.println("2. View All Books");
        System.out.println("3. Search Book");
        System.out.println("4. Update Book");
        System.out.println("5. Delete Book");
        System.out.println("6. Borrow Book");
        System.out.println("7. Return Book");
        System.out.println("0. Exit");
        System.out.println("===========================================================");
        System.out.print("Enter your choice: ");
    }

    public static void main(String[] args) {
        Library library = new Library();
        loadSampleBooks(library);

        Scanner scanner = new Scanner(System.in);
        boolean active = true;

        while (active) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.print("Enter Book ID: ");
                    String id = scanner.nextLine().trim();
                    System.out.print("Enter Title: ");
                    String title = scanner.nextLine().trim();
                    System.out.print("Enter Author: ");
                    String author = scanner.nextLine().trim();
                    System.out.print("Enter Category: ");
                    String category = scanner.nextLine().trim();

                    if (id.isEmpty() || title.isEmpty() || author.isEmpty() || category.isEmpty()) {
                        System.out.println("All fields are required.");
                    } else if (library.addBook(new Book(id, title, author, category))) {
                        System.out.println("Book added successfully.");
                    } else {
                        System.out.println("Failed to add book. ID may already exist.");
                    }
                    break;

                case "2":
                    library.viewAllBooks();
                    break;

                case "3":
                    System.out.print("Enter keyword (ID, Title, Author, or Category): ");
                    String keyword = scanner.nextLine().trim();
                    List<Book> found = library.searchBooks(keyword);
                    if (found.isEmpty()) {
                        System.out.println("No matching books found.");
                    } else {
                        System.out.println("\n--- Search Results (" + found.size() + ") ---");
                        for (Book b : found) {
                            b.displayInfo();
                        }
                    }
                    break;

                case "4":
                    System.out.print("Enter Book ID to update: ");
                    String updateId = scanner.nextLine().trim();
                    Book existing = library.findById(updateId);
                    if (existing == null) {
                        System.out.println("Book not found.");
                    } else {
                        System.out.print("New Title [" + existing.getTitle() + "] (Enter to skip): ");
                        String newTitle = scanner.nextLine().trim();
                        System.out.print("New Author [" + existing.getAuthor() + "] (Enter to skip): ");
                        String newAuthor = scanner.nextLine().trim();
                        System.out.print("New Category [" + existing.getCategory() + "] (Enter to skip): ");
                        String newCategory = scanner.nextLine().trim();

                        library.updateBook(updateId, newTitle, newAuthor, newCategory);
                        System.out.println("Book updated successfully.");
                    }
                    break;

                case "5":
                    System.out.print("Enter Book ID to delete: ");
                    String deleteId = scanner.nextLine().trim();
                    System.out.println(library.deleteBook(deleteId));
                    break;

                case "6":
                    System.out.print("Enter Book ID to borrow: ");
                    String borrowId = scanner.nextLine().trim();
                    System.out.println(library.borrowBook(borrowId));
                    break;

                case "7":
                    System.out.print("Enter Book ID to return: ");
                    String returnId = scanner.nextLine().trim();
                    System.out.println(library.returnBook(returnId));
                    break;

                case "0":
                    active = false;
                    System.out.println("Exiting system. Goodbye!");
                    break;

                default:
                    System.out.println("Invalid option. Please choose between 0 and 7.");
                    break;
            }
        }

        scanner.close();
    }
}
