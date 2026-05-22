package university.models;
import java.util.Comparator;
/** Standard comparators for sorting ResearchPaper collections. */
public final class ResearchPaperComparators {
    private ResearchPaperComparators() {}
    public static final Comparator<ResearchPaper> BY_CITATIONS =
            Comparator.comparingInt(ResearchPaper::getCitations).reversed();
    public static final Comparator<ResearchPaper> BY_DATE =
            Comparator.comparing(ResearchPaper::getDatePublished).reversed();
    public static final Comparator<ResearchPaper> BY_LENGTH =
            Comparator.comparingInt(ResearchPaper::getPages).reversed();
}
