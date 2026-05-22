package university.exceptions;
/** Thrown when a non-researcher tries to join a ResearchProject. */
public class NotAResearcherException extends Exception {
    public NotAResearcherException(String userName) {
        super(String.format("User '%s' is not a researcher and cannot join a research project.", userName));
    }
}
