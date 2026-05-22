package university.models;
import university.enums.Degree;
import university.enums.Faculty;
import university.exceptions.LowHIndexException;
import university.interfaces.Researcher;
import java.util.*;

/**
 * GraduateStudent (Master or PhD) — ALWAYS a researcher.
 * Has a research supervisor whose h-index must be >= 3.
 * Implements Researcher directly (not via mixin — always active).
 */
public class GraduateStudent extends Student implements Researcher {
    private static final long serialVersionUID = 1L;

    private Degree graduateDegree;
    private Teacher supervisor = null;
    private List<ResearchPaper> diplomaPapers = new ArrayList<>();
    // GraduateStudents always have their own mixin (set in constructor)
    private ResearcherMixin mixin = new ResearcherMixin();

    public GraduateStudent(String id, String name, String surname, String login, String password,
                           int yearOfStudy, Faculty faculty, Degree degree) {
        super(id, name, surname, login, password, yearOfStudy, faculty);
        this.graduateDegree = degree;
        becomeResearcher(); // always researcher
    }

    /**
     * FIX: Assigns supervisor. Throws LowHIndexException if h-index < 3.
     */
    public void setSupervisor(Teacher supervisor) throws LowHIndexException {
        if (!supervisor.isResearcher()) {
            throw new LowHIndexException(supervisor.getName() + " " + supervisor.getSurname(), 0);
        }
        int hIdx = supervisor.calculateHIndex();
        if (hIdx < 3) {
            throw new LowHIndexException(supervisor.getName() + " " + supervisor.getSurname(), hIdx);
        }
        this.supervisor = supervisor;
        System.out.printf("[GradStudent] %s %s → supervisor: %s %s (h=%d)%n",
                getName(), getSurname(), supervisor.getName(), supervisor.getSurname(), hIdx);
    }

    /** Diploma paper = research paper required by spec. */
    public void addDiplomaPaper(ResearchPaper paper) {
        diplomaPapers.add(paper);
        mixin.addPaper(paper);
        System.out.println("[GradStudent] Diploma paper added: " + paper.getTitle());
    }

    // ── Researcher interface (own mixin, not parent's) ────────────────
    @Override public int calculateHIndex()                            { return mixin.calculateHIndex(); }
    @Override public void printPapers(java.util.Comparator<ResearchPaper> c) { mixin.printPapers(c); }
    @Override public void addPaper(ResearchPaper p)                   { mixin.addPaper(p); }
    @Override public void addProject(ResearchProject p)               { mixin.addProject(p); }
    @Override public List<ResearchPaper>   getPapers()                { return mixin.getPapers(); }
    @Override public List<ResearchProject> getProjects()              { return mixin.getProjects(); }

    @Override public String getRole() { return "GRADUATE_STUDENT"; }
    @Override public String toString() {
        return String.format("GradStudent[%s %s|%s|Supervisor:%s]",
                getName(), getSurname(), graduateDegree,
                supervisor != null ? supervisor.getName() + " " + supervisor.getSurname() : "NONE");
    }
    public Degree getGraduateDegree()             { return graduateDegree; }
    public Teacher getSupervisor()                { return supervisor; }
    public List<ResearchPaper> getDiplomaPapers() { return diplomaPapers; }
}
