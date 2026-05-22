package university.models;
import java.io.Serializable;
import java.util.Objects;
/**
 * Mark = firstAtt (max 30) + secondAtt (max 30) + finalGrade (max 40).
 * Total max = 100. Pass threshold = 50.
 */
public class Mark implements Serializable, Comparable<Mark> {
    private static final long serialVersionUID = 1L;
    private String courseName;
    private String studentId;
    private double firstAtt;
    private double secondAtt;
    private double finalGrade;
    private double totalGrade;

    public Mark(String courseName, String studentId) {
        this.courseName = courseName;
        this.studentId  = studentId;
    }

    public void setMarks(double firstAtt, double secondAtt, double finalGrade) {
        this.firstAtt   = firstAtt;
        this.secondAtt  = secondAtt;
        this.finalGrade = finalGrade;
        this.totalGrade = firstAtt + secondAtt + finalGrade;
    }

    public boolean isPassed() { return totalGrade >= 50; }

    public String convertToLetter() {
        if (totalGrade >= 95) return "A+";
        if (totalGrade >= 90) return "A";
        if (totalGrade >= 85) return "A-";
        if (totalGrade >= 80) return "B+";
        if (totalGrade >= 75) return "B";
        if (totalGrade >= 70) return "B-";
        if (totalGrade >= 65) return "C+";
        if (totalGrade >= 60) return "C";
        if (totalGrade >= 55) return "C-";
        if (totalGrade >= 50) return "D+";
        if (totalGrade >= 45) return "D";
        return "F";
    }

    public double convertToGPA() {
        if (totalGrade >= 90) return 4.0;
        if (totalGrade >= 85) return 3.67;
        if (totalGrade >= 80) return 3.33;
        if (totalGrade >= 75) return 3.0;
        if (totalGrade >= 70) return 2.67;
        if (totalGrade >= 65) return 2.33;
        if (totalGrade >= 60) return 2.0;
        if (totalGrade >= 55) return 1.67;
        if (totalGrade >= 50) return 1.0;
        return 0.0;
    }

    @Override public int compareTo(Mark o)  { return Double.compare(o.totalGrade, this.totalGrade); }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Mark m)) return false;
        return Objects.equals(courseName, m.courseName) && Objects.equals(studentId, m.studentId);
    }
    @Override public int hashCode()  { return Objects.hash(courseName, studentId); }
    @Override public String toString() {
        return String.format("Mark[%s|%s] %.0f+%.0f+%.0f=%.0f (%s) %s",
                courseName, studentId, firstAtt, secondAtt, finalGrade,
                totalGrade, convertToLetter(), isPassed() ? "PASS" : "FAIL");
    }
    public String getCourseName() { return courseName; }
    public String getStudentId()  { return studentId; }
    public double getFirstAtt()   { return firstAtt; }
    public double getSecondAtt()  { return secondAtt; }
    public double getFinalGrade() { return finalGrade; }
    public double getTotalGrade() { return totalGrade; }
}
