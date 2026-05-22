package university.exceptions;

/**
 * Thrown when a student tries to register for a course they have already
 * failed the maximum number of allowed times (3).
 */
public class MaxFailuresReachedException extends Exception {
    private final int failures;
    private final int maxAllowed;

    public MaxFailuresReachedException(String studentName, String courseName,
                                        int failures, int maxAllowed) {
        super(String.format(
                "Student '%s' cannot register for '%s': failed %d times (max %d).",
                studentName, courseName, failures, maxAllowed));
        this.failures = failures;
        this.maxAllowed = maxAllowed;
    }

    public int getFailures()    { return failures; }
    public int getMaxAllowed()  { return maxAllowed; }
}
