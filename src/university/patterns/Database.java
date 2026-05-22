package university.patterns;

import university.enums.Faculty;
import university.interfaces.Researcher;
import university.models.*;

import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Database — Singleton pattern.
 * Central data store for the university. Supports serialization (save/load).
 *
 * FIX: Added printAllResearcherPapers, topCitedBySchool, topCitedByYear,
 *      generateTopCitedNews (auto-news on top cited researcher).
 */
public class Database implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String DB_FILE = "university_data.ser";

    // ── Singleton ────────────────────────────────────────────────────
    private static volatile Database instance = null;
    private Database() {}
    public static Database getInstance() {
        if (instance == null) {
            synchronized (Database.class) {
                if (instance == null) {
                    instance = load();
                    if (instance == null) instance = new Database();
                }
            }
        }
        return instance;
    }

    // ── Collections ──────────────────────────────────────────────────
    private Vector<User>              users        = new Vector<>();
    private Vector<Course>            courses      = new Vector<>();
    private Vector<Mark>              marks        = new Vector<>();
    private HashMap<String, Book>     books        = new HashMap<>();
    private Vector<News>              news         = new Vector<>();
    private Vector<UniversityJournal> journals     = new Vector<>();
    private Vector<TechRequest>       techRequests = new Vector<>();

    // ── Users ────────────────────────────────────────────────────────
    public void addUser(User user) {
        if (users.stream().noneMatch(u -> u.getLogin().equals(user.getLogin()))) users.add(user);
    }
    public boolean removeUser(String login) { return users.removeIf(u -> u.getLogin().equals(login)); }
    public User findByLogin(String login) {
        return users.stream().filter(u -> u.getLogin().equals(login)).findFirst().orElse(null);
    }
    public User authenticate(String login, String password) {
        return users.stream().filter(u -> u.signIn(login, password)).findFirst().orElse(null);
    }
    public List<User>    getUsers()       { return new ArrayList<>(users); }
    public List<Student> getAllStudents() {
        return users.stream().filter(u -> u instanceof Student).map(u -> (Student) u).toList();
    }
    public List<Teacher> getAllTeachers() {
        return users.stream().filter(u -> u instanceof Teacher).map(u -> (Teacher) u).toList();
    }
    /** All users who implement Researcher OR have researcher mixin active */
    public List<User> getAllResearchers() {
        return users.stream().filter(u -> {
            if (u instanceof Researcher) return true;
            if (u instanceof Teacher t && t.isResearcher()) return true;
            if (u instanceof Student s && s.isResearcher()) return true;
            return false;
        }).toList();
    }

    // ── Courses ──────────────────────────────────────────────────────
    public void   addCourse(Course c)     { courses.add(c); }
    public boolean removeCourse(String id){ return courses.removeIf(c -> c.getCourseId().equals(id)); }
    public Course getCourse(String id) {
        return courses.stream().filter(c -> c.getCourseId().equals(id)).findFirst().orElse(null);
    }
    public List<Course> getCourses() { return new ArrayList<>(courses); }

    // ── News ─────────────────────────────────────────────────────────
    public void addNews(News n) {
        news.removeIf(e -> e.getId().equals(n.getId()));
        news.add(n);
    }
    public boolean removeNews(String id) { return news.removeIf(n -> n.getId().equals(id)); }
    public List<News> getNews() {
        List<News> sorted = new ArrayList<>(news);
        Collections.sort(sorted); // pinned Research first
        return sorted;
    }

    // ── Journals ─────────────────────────────────────────────────────
    public void addJournal(UniversityJournal j) { journals.add(j); }
    public List<UniversityJournal> getJournals() { return new ArrayList<>(journals); }

    // ── TechRequests ─────────────────────────────────────────────────
    public void addTechRequest(TechRequest r) { techRequests.add(r); }
    public List<TechRequest> getTechRequests() { return new ArrayList<>(techRequests); }

    // ── Marks ────────────────────────────────────────────────────────
    public void addMark(Mark m) { marks.add(m); }
    public List<Mark> getMarks() { return new ArrayList<>(marks); }

    // ── Research utility methods (FIX: required by spec) ─────────────

    /** Prints ALL research papers from ALL researchers in the university, sorted by comparator. */
    public void printAllResearcherPapers(Comparator<ResearchPaper> comparator) {
        System.out.println("=== All Research Papers in University ===");
        getAllResearchers().stream()
                .flatMap(u -> getResearcherPapers(u).stream())
                .distinct()
                .sorted(comparator)
                .forEach(System.out::println);
    }

    /** FIX: Top cited researcher by school (Faculty). Now correctly filters Teachers and ResearcherEmployees too. */
    public Optional<User> topCitedResearcherBySchool(Faculty school) {
        return getAllResearchers().stream()
                .filter(u -> getUserFaculty(u) == school)
                .max(Comparator.comparingInt(u -> getTotalCitations(u)));
    }

    /** Helper: extracts the school/faculty of a user, or null if none. */
    private Faculty getUserFaculty(User u) {
        if (u instanceof Student s)             return s.getFaculty();
        if (u instanceof Teacher t)             return t.getFaculty();
        if (u instanceof ResearcherEmployee r)  return r.getFaculty();
        return null;
    }

    /** FIX: Top cited researcher by year (papers published in that year). */
    public Optional<User> topCitedResearcherByYear(int year) {
        return getAllResearchers().stream()
                .max(Comparator.comparingInt(u -> getPapersInYear(u, year).stream()
                        .mapToInt(ResearchPaper::getCitations).sum()));
    }

    /** FIX: Auto-generates and pins news about top cited researcher. Required by spec. */
    public void generateTopCitedNews() {
        getAllResearchers().stream()
                .max(Comparator.comparingInt(u -> getTotalCitations(u)))
                .ifPresent(top -> {
                    String title = "Top Cited Researcher: " + top.getName() + " " + top.getSurname();
                    int total = getTotalCitations(top);
                    News n = new News("top_cited_" + System.currentTimeMillis(), "Research",
                            title, top.getName() + " " + top.getSurname() +
                            " has " + total + " total citations.");
                    addNews(n);
                    System.out.println("[Auto-News] " + title + " (citations: " + total + ")");
                });
    }

    private List<ResearchPaper> getResearcherPapers(User u) {
        // Teacher and Student implement Researcher, but only return papers if mixin is active.
        if (u instanceof Teacher t && t.isResearcher()) return t.getPapers();
        if (u instanceof Student s && s.isResearcher()) return s.getPapers();
        if (u instanceof Researcher r)                  return r.getPapers();
        return Collections.emptyList();
    }
    private int getTotalCitations(User u) {
        return getResearcherPapers(u).stream().mapToInt(ResearchPaper::getCitations).sum();
    }
    private List<ResearchPaper> getPapersInYear(User u, int year) {
        return getResearcherPapers(u).stream()
                .filter(p -> p.getDatePublished().getYear() == year).toList();
    }

    // ── Serialization ────────────────────────────────────────────────
    public void save() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DB_FILE))) {
            oos.writeObject(this);
            System.out.println("[DB] Saved to " + DB_FILE);
        } catch (IOException e) { System.err.println("[DB] Save failed: " + e.getMessage()); }
    }
    private static Database load() {
        File f = new File(DB_FILE);
        if (!f.exists()) return null;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            System.out.println("[DB] Loaded from " + DB_FILE);
            return (Database) ois.readObject();
        } catch (Exception e) { System.err.println("[DB] Load failed: " + e.getMessage()); return null; }
    }
    protected Object readResolve() { return instance != null ? instance : this; }
}
