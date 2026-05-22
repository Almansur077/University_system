package university.models;
import university.enums.Faculty;
import university.exceptions.CreditLimitExceededException;
import university.exceptions.MaxFailuresReachedException;
import university.interfaces.Reportable;
import university.interfaces.Researcher;
import java.util.*;

/**
 * Bachelor student.
 * - Max 21 credits total
 * - Max 3 failures per course
 * - Can optionally BECOME a researcher (Decorator/Mixin pattern)
 * - Can join/lead StudentOrganizations
 * - Can rate teachers
 */
public class Student extends User implements Reportable {
    private static final long serialVersionUID = 1L;
    private static final int MAX_CREDITS  = 21;
    private static final int MAX_FAILURES = 3;

    private int yearOfStudy;
    private Faculty faculty;
    private int currentCredits = 0;

    private Map<String, Integer> failCounts        = new HashMap<>();
    private List<String> registeredCourseIds       = new ArrayList<>();
    private List<Mark>   marks                     = new ArrayList<>();
    // FIX: organization reference
    private List<String> organizationNames         = new ArrayList<>();
    // Researcher mixin (Decorator pattern — optional)
    private ResearcherMixin researchMixin           = null;

    public Student(String id, String name, String surname, String login, String password,
                   int yearOfStudy, Faculty faculty) {
        super(id, name, surname, login, password);
        this.yearOfStudy = yearOfStudy;
        this.faculty = faculty;
    }

    // ── Course registration ──────────────────────────────────────────
    /**
     * Registers the student for a course.
     * @throws CreditLimitExceededException if total credits would exceed 21
     * @throws MaxFailuresReachedException if the student has failed this course 3+ times
     */
    public boolean registerToCourse(Course course)
            throws CreditLimitExceededException, MaxFailuresReachedException {
        if (!course.isAvailable()) {
            System.out.println("[Student] Course not available: " + course.getCourseName());
            return false;
        }
        if (currentCredits + course.getCredits() > MAX_CREDITS) {
            throw new CreditLimitExceededException(name + " " + surname,
                    currentCredits, course.getCredits(), MAX_CREDITS);
        }
        int fails = failCounts.getOrDefault(course.getCourseId(), 0);
        if (fails >= MAX_FAILURES) {
            throw new MaxFailuresReachedException(name + " " + surname,
                    course.getCourseName(), fails, MAX_FAILURES);
        }
        registeredCourseIds.add(course.getCourseId());
        currentCredits += course.getCredits();
        course.addStudent(this.id);
        System.out.printf("[Student] %s %s registered for '%s' (%d cr)%n",
                name, surname, course.getCourseName(), course.getCredits());
        return true;
    }
    public void dropCourse(String courseId) {
        registeredCourseIds.remove(courseId);
    }

    // ── Marks ────────────────────────────────────────────────────────
    public void addMark(Mark mark) {
        if (!mark.isPassed()) failCounts.merge(mark.getCourseName(), 1, Integer::sum);
        marks.add(mark);
    }
    public String viewMarks() {
        StringBuilder sb = new StringBuilder("=== Marks for " + name + " " + surname + " ===\n");
        marks.forEach(m -> sb.append("  ").append(m).append("\n"));
        return sb.toString();
    }
    public String getTranscript() {
        double gpa = calculateGPA();
        StringBuilder sb = new StringBuilder("=== ").append(localized("transcript")).append(" ===\n");
        sb.append(localized("greeting")).append(", ").append(name).append(" ").append(surname).append("\n");
        sb.append(localized("faculty")).append(": ").append(faculty)
          .append(" | ").append(localized("year")).append(": ").append(yearOfStudy).append("\n");
        sb.append(String.format("%s: %.2f%n", localized("gpa"), gpa));
        marks.forEach(m -> sb.append("  ").append(m).append("\n"));
        return sb.toString();
    }
    public double calculateGPA() {
        if (marks.isEmpty()) return 0.0;
        return marks.stream().mapToDouble(Mark::convertToGPA).average().orElse(0.0);
    }
    public double totalGpa() { return calculateGPA(); }

    // ── Rate teacher ─────────────────────────────────────────────────
    public void rateTeacher(Teacher teacher, double rating) {
        teacher.addRating(rating);
        System.out.printf("[Rate] %s %s rated teacher %s: %.1f%n", name, surname, teacher.getName(), rating);
    }

    // ── Organization ─────────────────────────────────────────────────
    public void joinOrganization(StudentOrganization org) {
        org.addMember(this.id);
        organizationNames.add(org.getName());
    }
    public void leadOrganization(StudentOrganization org) {
        org.setHead(this.id);
        organizationNames.add(org.getName());
    }

    // ── Researcher (Decorator/Mixin) ─────────────────────────────────
    public void becomeResearcher() {
        if (researchMixin == null) {
            researchMixin = new ResearcherMixin();
            System.out.printf("[Researcher] %s %s is now a researcher.%n", name, surname);
        }
    }
    public boolean isResearcher()              { return researchMixin != null; }

    /** Researcher-delegating methods (return safe defaults if mixin not active) */
    public List<ResearchPaper> getPapers() {
        return researchMixin != null ? researchMixin.getPapers() : Collections.emptyList();
    }
    public int calculateHIndex() {
        return researchMixin != null ? researchMixin.calculateHIndex() : 0;
    }
    public void addPaper(ResearchPaper p) {
        if (researchMixin != null) researchMixin.addPaper(p);
    }

    public String viewBook(String bookTitle)   { return "Viewing book: " + bookTitle; }

    @Override public String generateReport() {
        return String.format("Student Report: %s %s | Faculty:%s | GPA:%.2f | Credits:%d/%d",
                name, surname, faculty, calculateGPA(), currentCredits, MAX_CREDITS);
    }
    @Override public String getRole() { return "STUDENT"; }
    @Override public String toString() {
        return String.format("Student[%s %s|%s|Year%d|%dcr]", name, surname, faculty, yearOfStudy, currentCredits);
    }

    public int     getYearOfStudy()              { return yearOfStudy; }
    public Faculty getFaculty()                  { return faculty; }
    public int     getCurrentCredits()           { return currentCredits; }
    public List<String>  getRegisteredCourseIds(){ return Collections.unmodifiableList(registeredCourseIds); }
    public List<Mark>    getMarks()              { return Collections.unmodifiableList(marks); }
    public Map<String,Integer> getFailCounts()   { return Collections.unmodifiableMap(failCounts); }
    public List<String>  getOrganizationNames()  { return Collections.unmodifiableList(organizationNames); }
}
