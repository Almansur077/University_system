package university.models;
import university.enums.ManagerType;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Manager — assigns courses, approves registrations, generates reports,
 * views students sorted by GPA or alphabetically, manages news.
 */
public class Manager extends Employee {
    private static final long serialVersionUID = 1L;
    private ManagerType managerType;

    public Manager(String id, String name, String surname, String login, String password,
                   ManagerType managerType) {
        super(id, name, surname, login, password);
        this.managerType = managerType;
    }

    public void assignCourseToTeacher(Course course, Teacher teacher) {
        course.addTeacher(teacher.getLogin());
        System.out.printf("[Manager] '%s' assigned to %s %s%n",
                course.getCourseName(), teacher.getName(), teacher.getSurname());
    }
    public void approveRegistration(Student student, Course course) {
        System.out.printf("[Manager] Approved: %s %s → '%s'%n",
                student.getName(), student.getSurname(), course.getCourseName());
    }
    public void deleteCourse(Course course, university.patterns.Database db) {
        db.removeCourse(course.getCourseId());
        System.out.println("[Manager] Deleted course: " + course.getCourseName());
    }
    public void removeStudentFromCourse(String studentId, String courseId,
                                         university.patterns.Database db) {
        Course c = db.getCourse(courseId);
        if (c != null) c.removeStudent(studentId);
    }

    // FIX: view students sorted alphabetically
    public String infoStudents(List<Student> students) {
        return students.stream().sorted()
                .map(Student::toString).collect(Collectors.joining("\n"));
    }
    // FIX: view students sorted by GPA (descending)
    public String orderStudentsByGPA(List<Student> students) {
        return students.stream()
                .sorted(Comparator.comparingDouble(Student::totalGpa).reversed())
                .map(s -> s.getName() + " " + s.getSurname() + " | GPA: " + String.format("%.2f", s.totalGpa()))
                .collect(Collectors.joining("\n"));
    }

    public void addNews(News news, university.patterns.Database db)    { db.addNews(news); }
    public void removeNews(String id, university.patterns.Database db) { db.removeNews(id); }
    public void updateNews(News n, university.patterns.Database db)    { db.addNews(n); }

    @Override public String generateReport() {
        return "Manager Report: " + name + " " + surname + " | Type: " + managerType;
    }
    public String generateStudentReport(List<Student> students) {
        StringBuilder sb = new StringBuilder("=== Student Performance Report ===\n");
        students.stream().sorted(Comparator.comparingDouble(Student::totalGpa).reversed())
                .forEach(s -> sb.append(s.generateReport()).append("\n"));
        return sb.toString();
    }
    @Override public String getRole()  { return "MANAGER"; }
    public ManagerType getManagerType(){ return managerType; }
}
