package university.interfaces;
import university.models.ResearchPaper;
import university.models.ResearchProject;
import java.util.Comparator;
import java.util.List;
/**
 * Researcher interface — implemented by anyone who can do research.
 * Used by: Teacher (optional via mixin), GraduateStudent (always),
 * ResearcherEmployee (standalone), Student (optional via mixin).
 *
 * Allows ResearchProject.addParticipant() to use a clean instanceof check.
 */
public interface Researcher {
    int calculateHIndex();
    void printPapers(Comparator<ResearchPaper> comparator);
    void addPaper(ResearchPaper paper);
    void addProject(ResearchProject project);
    List<ResearchPaper> getPapers();
    List<ResearchProject> getProjects();
}
