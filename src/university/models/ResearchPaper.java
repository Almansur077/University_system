package university.models;
import university.enums.CitationFormat;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.*;
/**
 * Research paper — supports citation in PLAIN_TEXT and BIBTEX.
 * Comparable by citations (descending) by default.
 */
public class ResearchPaper implements Serializable, Comparable<ResearchPaper> {
    private static final long serialVersionUID = 1L;
    private String title;
    private String journal;
    private List<String> authors;
    private int pages;
    private int citations;
    private String doi;
    private LocalDate datePublished;

    public ResearchPaper(String title, String journal, List<String> authors,
                         int pages, String doi, LocalDate datePublished) {
        this.title = title; this.journal = journal;
        this.authors = new ArrayList<>(authors);
        this.pages = pages; this.doi = doi;
        this.datePublished = datePublished;
    }

    /** getCitation — required by spec. Supports PLAIN_TEXT and BIBTEX formats. */
    public String getCitation(CitationFormat format) {
        String authorStr = String.join(", ", authors);
        if (format == CitationFormat.PLAIN_TEXT) {
            return authorStr + ". " + title + ". " + journal + ". " + datePublished.getYear() + ". DOI:" + doi;
        }
        // BIBTEX
        String key = (authors.isEmpty() ? "unknown" : authors.get(0).split(" ")[0].toLowerCase()) + datePublished.getYear();
        return "@article{" + key + ",\n  author={" + authorStr + "},\n  title={" + title +
               "},\n  journal={" + journal + "},\n  year={" + datePublished.getYear() +
               "},\n  pages={" + pages + "},\n  doi={" + doi + "}\n}";
    }

    public void addCitation() { citations++; }

    @Override public int compareTo(ResearchPaper o) { return Integer.compare(o.citations, this.citations); }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ResearchPaper p)) return false;
        return Objects.equals(doi, p.doi);
    }
    @Override public int hashCode()  { return Objects.hash(doi); }
    @Override public String toString() {
        return String.format("'%s' by %s (%s) — %d cit.", title, String.join(", ", authors), datePublished, citations);
    }

    public String   getTitle()            { return title; }
    public String   getJournal()          { return journal; }
    public List<String> getAuthors()      { return authors; }
    public int      getPages()            { return pages; }
    public int      getCitations()        { return citations; }
    public String   getDoi()              { return doi; }
    public LocalDate getDatePublished()   { return datePublished; }
    public void     setCitations(int c)   { this.citations = c; }
}
