package university.models;
import java.io.Serializable;
import java.util.*;
/**
 * News item. Topic "Research" is automatically PINNED (pinned=true).
 * Comparable: pinned first, then by date descending.
 */
public class News implements Serializable, Comparable<News> {
    private static final long serialVersionUID = 1L;
    private String id;
    private String topic;
    private String title;
    private String text;
    private boolean pinned;
    private List<String> comments = new ArrayList<>();
    private Date createdAt;

    public News(String id, String topic, String title, String text) {
        this.id = id; this.topic = topic; this.title = title; this.text = text;
        this.createdAt = new Date();
        // Research news is auto-pinned
        this.pinned = topic.equalsIgnoreCase("Research");
    }

    public void addComment(String comment) { comments.add(comment); }

    @Override public int compareTo(News o) {
        if (this.pinned && !o.pinned) return -1;
        if (!this.pinned && o.pinned) return  1;
        return o.createdAt.compareTo(this.createdAt);
    }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof News n)) return false;
        return Objects.equals(id, n.id);
    }
    @Override public int hashCode()  { return Objects.hash(id); }
    @Override public String toString() {
        return String.format("News[%s|%s] '%s' %s", id, topic, title, pinned ? "[PINNED]" : "");
    }
    public String getId()              { return id; }
    public String getTopic()           { return topic; }
    public String getTitle()           { return title; }
    public String getText()            { return text; }
    public boolean isPinned()          { return pinned; }
    public List<String> getComments()  { return comments; }
    public Date getCreatedAt()         { return createdAt; }
    public void setPinned(boolean p)   { this.pinned = p; }
}
