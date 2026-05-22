package university.models;
import university.enums.CourseType;
import university.enums.Faculty;
import java.io.Serializable;
import java.util.*;
/**
 * Course — can have multiple teachers (one per lesson type: lecture + practice).
 * Connected to Lesson objects (one course has a list of lessons).
 * Students can subscribe (Observer).
 */
public class Course implements Serializable {
    private static final long serialVersionUID = 1L;
    private String courseName;
    private String courseId;
    private int credits;
    private CourseType courseType;
    private Faculty school;
    private boolean isAvailable = true;
    private List<String> teachers    = new ArrayList<>();
    private List<String> studentIds  = new ArrayList<>();
    // FIX: Lessons are now connected directly to Course
    private List<Lesson> lessons     = new ArrayList<>();

    public Course(String courseName, String courseId, int credits,
                  CourseType courseType, Faculty school) {
        this.courseName = courseName; this.courseId = courseId;
        this.credits = credits; this.courseType = courseType; this.school = school;
    }

    public void addTeacher(String teacherLogin) { teachers.add(teacherLogin); }
    public void addLesson(Lesson lesson)         { lessons.add(lesson); }
    public void addStudent(String studentId) {
        if (!studentIds.contains(studentId)) studentIds.add(studentId);
    }
    public boolean removeStudent(String studentId) { return studentIds.remove(studentId); }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course c)) return false;
        return Objects.equals(courseId, c.courseId);
    }
    @Override public int hashCode()  { return Objects.hash(courseId); }
    @Override public String toString() {
        return String.format("Course[%s|%s|%dcr|%s|%s]", courseId, courseName, credits, courseType, school);
    }
    public String   getCourseName()     { return courseName; }
    public String   getCourseId()       { return courseId; }
    public int      getCredits()        { return credits; }
    public CourseType getCourseType()   { return courseType; }
    public Faculty  getSchool()         { return school; }
    public boolean  isAvailable()       { return isAvailable; }
    public List<String> getTeachers()   { return teachers; }
    public List<String> getStudentIds() { return studentIds; }
    public List<Lesson> getLessons()    { return lessons; }
    public void setAvailable(boolean b) { isAvailable = b; }
}
