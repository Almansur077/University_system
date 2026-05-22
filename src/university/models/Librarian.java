package university.models;
import java.util.*;

public class Librarian extends Employee {
    private static final long serialVersionUID = 1L;
    private Map<String, Book>   books  = new HashMap<>();
    private Map<String, String> orders = new HashMap<>();

    public Librarian(String id, String name, String surname, String login, String password) {
        super(id, name, surname, login, password);
    }
    public void addBook(String title, String author) {
        books.put(title, new Book(title, author));
        System.out.printf("[Librarian] Added: '%s' by %s%n", title, author);
    }
    public boolean removeBook(String title) { return books.remove(title) != null; }
    public String viewBooks() {
        StringBuilder sb = new StringBuilder("=== Library ===\n");
        books.values().forEach(b -> sb.append("  ").append(b).append("\n"));
        return sb.toString();
    }
    public void updateOrderBook(String studentId, String bookId, String req) {
        orders.put(studentId, bookId);
        System.out.printf("[Librarian] Order: %s → %s (%s)%n", studentId, bookId, req);
    }
    @Override public String generateReport() {
        return "Librarian Report: " + name + " | Books: " + books.size();
    }
    @Override public String getRole() { return "LIBRARIAN"; }
}
