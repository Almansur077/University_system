package university.models;
import university.enums.Faculty;
import university.interfaces.Subscribable;
import java.io.Serializable;
import java.util.*;

/**
 * UniversityJournal — Observer pattern (Subject side).
 * All users can subscribe. When a paper is published, ALL subscribers are notified.
 * New journals can appear at runtime (dynamic creation).
 */
public class UniversityJournal implements Subscribable, Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private Faculty faculty;
    private List<ResearchPaper> papers      = new ArrayList<>();
    private List<User>          subscribers = new ArrayList<>();

    public UniversityJournal(String name, Faculty faculty) {
        this.name = name; this.faculty = faculty;
    }

    @Override public void subscribe(User user) {
        if (!subscribers.contains(user)) {
            subscribers.add(user);
            System.out.printf("[Journal '%s'] %s %s subscribed.%n", name, user.getName(), user.getSurname());
        }
    }
    @Override public void unsubscribe(User user) {
        subscribers.remove(user);
        System.out.printf("[Journal '%s'] %s %s unsubscribed.%n", name, user.getName(), user.getSurname());
    }
    @Override public void notifySubscribers(String paperTitle, String authorName) {
        System.out.printf("[Journal '%s'] New paper: '%s' by %s%n", name, paperTitle, authorName);
        for (User u : subscribers) u.onNewPaperPublished(paperTitle, name);
    }

    /**
     * FIX: Publishes paper → notifies subscribers + auto-creates Research news in DB.
     */
    public void publishPaper(ResearchPaper paper, String authorName,
                             university.patterns.Database db) {
        papers.add(paper);
        notifySubscribers(paper.getTitle(), authorName);
        // Auto-create research news announcement
        String newsId = "paper_" + System.currentTimeMillis();
        News announcement = new News(newsId, "Research",
                "New paper published: " + paper.getTitle(),
                authorName + " published '" + paper.getTitle() + "' in '" + name + "'.");
        db.addNews(announcement);
        System.out.println("[Auto-News] Research announcement created: " + announcement.getTitle());
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UniversityJournal j)) return false;
        return Objects.equals(name, j.name);
    }
    @Override public int hashCode()  { return Objects.hash(name); }
    @Override public String toString() {
        return String.format("Journal['%s'|%s|papers:%d|subs:%d]", name, faculty, papers.size(), subscribers.size());
    }
    public String              getName()        { return name; }
    public Faculty             getFaculty()     { return faculty; }
    public List<ResearchPaper> getPapers()      { return papers; }
    public List<User>          getSubscribers() { return subscribers; }
}
