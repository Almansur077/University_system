package university.models;
import university.enums.Faculty;
import university.interfaces.Researcher;
import java.util.*;

/**
 * ResearcherEmployee — an employee who is NEITHER a teacher NOR a student,
 * but is a researcher. Required by spec.
 *
 * Examples: lab scientist, visiting researcher, research coordinator.
 * Implements Researcher interface directly via ResearcherMixin.
 */
public class ResearcherEmployee extends Employee implements Researcher {
    private static final long serialVersionUID = 1L;
    private final ResearcherMixin mixin = new ResearcherMixin();
    private Faculty faculty;

    public ResearcherEmployee(String id, String name, String surname,
                               String login, String password) {
        this(id, name, surname, login, password, Faculty.FIT);
    }

    public ResearcherEmployee(String id, String name, String surname,
                               String login, String password, Faculty faculty) {
        super(id, name, surname, login, password);
        this.faculty = faculty;
        System.out.printf("[ResearcherEmployee] %s %s created (%s).%n", name, surname, faculty);
    }

    public Faculty getFaculty() { return faculty; }

    @Override public int calculateHIndex()                            { return mixin.calculateHIndex(); }
    @Override public void printPapers(java.util.Comparator<ResearchPaper> c) { mixin.printPapers(c); }
    @Override public void addPaper(ResearchPaper p)                   { mixin.addPaper(p); }
    @Override public void addProject(ResearchProject p)               { mixin.addProject(p); }
    @Override public List<ResearchPaper>   getPapers()                { return mixin.getPapers(); }
    @Override public List<ResearchProject> getProjects()              { return mixin.getProjects(); }

    @Override public String generateReport() {
        return String.format("ResearcherEmployee Report: %s %s | Papers:%d | h-index:%d",
                name, surname, mixin.getPapers().size(), mixin.calculateHIndex());
    }
    @Override public String getRole() { return "RESEARCHER_EMPLOYEE"; }
}
