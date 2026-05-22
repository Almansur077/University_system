package university.exceptions;

/**
 * Thrown when a student tries to register for a course that would push
 * their total credits beyond the allowed maximum (21).
 */
public class CreditLimitExceededException extends Exception {
    private final int currentCredits;
    private final int attemptedAdd;
    private final int maxAllowed;

    public CreditLimitExceededException(String studentName, int currentCredits,
                                         int attemptedAdd, int maxAllowed) {
        super(String.format(
                "Student '%s' cannot register: %d (current) + %d (new) = %d > %d (max).",
                studentName, currentCredits, attemptedAdd,
                currentCredits + attemptedAdd, maxAllowed));
        this.currentCredits = currentCredits;
        this.attemptedAdd = attemptedAdd;
        this.maxAllowed = maxAllowed;
    }

    public int getCurrentCredits() { return currentCredits; }
    public int getAttemptedAdd()   { return attemptedAdd; }
    public int getMaxAllowed()     { return maxAllowed; }
}
