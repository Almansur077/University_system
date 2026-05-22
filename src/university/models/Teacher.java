package university.models;
import university.enums.ComplaintUrgency;
import university.enums.Faculty;
import university.enums.TeacherStatus;
import university.interfaces.Researcher;
import java.util.*;

/**
 * Teacher — puts marks, sends complaints, manages course files.
 * Professors are ALWAYS researchers (mixin set in constructor).
 * Other statuses can optionally becomeResearcher().
 */
public class Teacher extends Employee implements Researcher {
    private static final long serialVersionUID = 1L;

    private TeacherStatus teacherStatus;
    private Faculty       faculty;          // FIX: teacher belongs to a school
    private String experience;
    private double rating;
    private int    ratingCount;
    // Researcher mixin — never null for Professor, may be null for others
    private ResearcherMixin researchMixin = null;
    private List<String> courseFiles = new ArrayList<>();

    public Teacher(String id, String name, String surname, String login, String password,
                   TeacherStatus status) {
        this(id, name, surname, login, password, status, Faculty.FIT);
    }

    public Teacher(String id, String name, String surname, String login, String password,
                   TeacherStatus status, Faculty faculty) {
        super(id, name, surname, login, password);
        this.teacherStatus = status;
        this.faculty = faculty;
        if (status == TeacherStatus.PROFESSOR) becomeResearcher();
    }

    // ── Marks ────────────────────────────────────────────────────────
    public void putMark(Course course, Student student, double att1, double att2, double fin) {
        Mark mark = new Mark(course.getCourseName(), student.getId());
        mark.setMarks(att1, att2, fin);
        student.addMark(mark);
        System.out.printf("[Mark] %s → %s in '%s': %.0f+%.0f+%.0f=%.0f (%s)%n",
                name, student.getName(), course.getCourseName(),
                att1, att2, fin, mark.getTotalGrade(), mark.convertToLetter());
    }

    /** FIX: Teacher can generate a report of marks for a specific course. */
    public String generateMarkReport(Course course, List<Student> students) {
        StringBuilder sb = new StringBuilder("=== Mark Report: " + course.getCourseName() + " ===\n");
        students.stream()
                .filter(s -> s.getRegisteredCourseIds().contains(course.getCourseId()))
                .forEach(s -> {
                    s.getMarks().stream()
                            .filter(m -> m.getCourseName().equals(course.getCourseName()))
                            .forEach(m -> sb.append("  ").append(s.getName()).append(" ").append(s.getSurname())
                                    .append(": ").append(m).append("\n"));
                });
        return sb.toString();
    }

    // ── Complaint ────────────────────────────────────────────────────
    public void sendComplaint(Student student, String complaint,
                              ComplaintUrgency urgency, Manager manager) {
        String text = "[COMPLAINT|" + urgency + "] " + name + " " + surname +
                " about " + student.getName() + " " + student.getSurname() + ": " + complaint;
        System.out.println(text);
        manager.receiveMessage(new Message(login, manager.getLogin(), text));
    }

    // ── Course files ─────────────────────────────────────────────────
    public void addCourseFile(String f)    { courseFiles.add(f); System.out.println("[Teacher] Added file: " + f); }
    public void deleteCourseFile(String f) { courseFiles.remove(f); }

    // ── Rating ───────────────────────────────────────────────────────
    public void addRating(double r) { rating = (rating * ratingCount + r) / (++ratingCount); }
    public double viewRating()      { return rating; }

    // ── Researcher (Decorator/Mixin) ─────────────────────────────────
    public final void becomeResearcher() {
        if (researchMixin == null) {
            researchMixin = new ResearcherMixin();
            System.out.printf("[Researcher] %s %s is now a researcher.%n", name, surname);
        }
    }
    public boolean isResearcher()              { return researchMixin != null; }

    // ── Researcher interface delegation ──────────────────────────────
    @Override public int calculateHIndex() {
        return researchMixin != null ? researchMixin.calculateHIndex() : 0;
    }
    @Override public void printPapers(java.util.Comparator<ResearchPaper> c) {
        if (researchMixin != null) researchMixin.printPapers(c);
    }
    @Override public void addPaper(ResearchPaper p) {
        if (researchMixin != null) researchMixin.addPaper(p);
    }
    @Override public void addProject(ResearchProject p) {
        if (researchMixin != null) researchMixin.addProject(p);
    }
    @Override public List<ResearchPaper>   getPapers()   { return researchMixin != null ? researchMixin.getPapers()   : Collections.emptyList(); }
    @Override public List<ResearchProject> getProjects() { return researchMixin != null ? researchMixin.getProjects() : Collections.emptyList(); }

    @Override public String generateReport() {
        return String.format("Teacher Report: %s %s | Status:%s | Rating:%.2f | Researcher:%b",
                name, surname, teacherStatus, rating, isResearcher());
    }
    @Override public String getRole() { return "TEACHER"; }
    @Override public String toString() {
        return String.format("Teacher[%s %s|%s|Rating:%.1f%s]",
                name, surname, teacherStatus, rating, isResearcher() ? "|Researcher" : "");
    }

    public TeacherStatus getTeacherStatus()  { return teacherStatus; }
    public Faculty       getFaculty()        { return faculty; }
    public String        getExperience()     { return experience; }
    public void          setExperience(String e){ this.experience = e; }
    public List<String>  getCourseFiles()    { return courseFiles; }
}
