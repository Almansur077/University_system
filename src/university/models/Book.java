package university.models;
import java.io.Serializable;
import java.util.Objects;
public class Book implements Serializable {
    private static final long serialVersionUID = 1L;
    private String title;
    private String author;
    public Book(String title, String author) { this.title = title; this.author = author; }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book b)) return false;
        return Objects.equals(title, b.title) && Objects.equals(author, b.author);
    }
    @Override public int hashCode()  { return Objects.hash(title, author); }
    @Override public String toString() { return "Book['" + title + "' by " + author + "]"; }
    public String getTitle()  { return title; }
    public String getAuthor() { return author; }
}
