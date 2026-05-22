package university.models;
import university.interfaces.Researcher;
import java.io.Serializable;
import java.util.*;

/**
 * ResearcherMixin — Decorator/Mixin pattern.
 * Implements the Researcher interface.
 * Teacher and Student acquire researcher capabilities by holding this object.
 */
public class ResearcherMixin implements Researcher, Serializable {
    private static final long serialVersionUID = 1L;
    private List<ResearchPaper> papers   = new ArrayList<>();
    private List<ResearchProject> projects = new ArrayList<>();

    /**
     * Hirsch h-index: largest h such that h papers each have >= h citations.
     */
    @Override
    public int calculateHIndex() {
        List<Integer> citations = papers.stream()
                .map(ResearchPaper::getCitations)
                .sorted(Comparator.reverseOrder())
                .toList();
        int h = 0;
        for (int i = 0; i < citations.size(); i++) {
            if (citations.get(i) >= i + 1) h = i + 1; else break;
        }
        return h;
    }

    /** Prints papers sorted by the given comparator. */
    @Override
    public void printPapers(Comparator<ResearchPaper> comparator) {
        papers.stream().sorted(comparator).forEach(System.out::println);
    }

    @Override public void addPaper(ResearchPaper p)   { papers.add(p); }
    @Override public void addProject(ResearchProject p){ projects.add(p); }
    @Override public List<ResearchPaper> getPapers()   { return papers; }
    @Override public List<ResearchProject> getProjects(){ return projects; }
}
