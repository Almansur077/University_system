package university.models;
import university.exceptions.NotAResearcherException;
import university.interfaces.Researcher;
import java.io.Serializable;
import java.util.*;
/**
 * Research project — only Researcher participants allowed.
 * addParticipant() throws NotAResearcherException if user doesn't implement Researcher.
 */
public class ResearchProject implements Serializable {
    private static final long serialVersionUID = 1L;
    private String topic;
    private List<ResearchPaper> publishedPapers = new ArrayList<>();
    private List<User> participants             = new ArrayList<>();

    public ResearchProject(String topic) { this.topic = topic; }

    /**
     * Adds participant. Throws NotAResearcherException if user is not a Researcher.
     * Teacher and Student implement Researcher directly but may have a null mixin —
     * for them we additionally check isResearcher() to ensure mixin is active.
     */
    public void addParticipant(User user) throws NotAResearcherException {
        boolean ok;
        if (user instanceof Teacher t)              ok = t.isResearcher();
        else if (user instanceof Student s)         ok = s.isResearcher();
        else                                         ok = user instanceof Researcher;

        if (!ok) throw new NotAResearcherException(user.getName() + " " + user.getSurname());
        participants.add(user);
        System.out.printf("[Project '%s'] Added participant: %s %s%n", topic, user.getName(), user.getSurname());
    }

    public void addPublishedPaper(ResearchPaper p) { publishedPapers.add(p); }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ResearchProject r)) return false;
        return Objects.equals(topic, r.topic);
    }
    @Override public int hashCode() { return Objects.hash(topic); }
    @Override public String toString() {
        return "ResearchProject[" + topic + " | " + participants.size() + " participants, " + publishedPapers.size() + " papers]";
    }
    public String getTopic()                          { return topic; }
    public List<ResearchPaper> getPublishedPapers()   { return publishedPapers; }
    public List<User> getParticipants()               { return participants; }
}
