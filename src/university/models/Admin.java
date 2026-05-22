package university.models;
import university.enums.Faculty;
import university.enums.ManagerType;
import university.enums.TeacherStatus;
import java.util.*;

/**
 * Admin — manages users, views action logs, manages news.
 */
public class Admin extends Employee {
    private static final long serialVersionUID = 1L;
    private List<String> actionLog = new ArrayList<>();

    public Admin(String id, String name, String surname, String login, String password) {
        super(id, name, surname, login, password);
    }

    public Teacher createTeacher(String id, String nm, String sn, String lg, String pwd,
                              TeacherStatus status, Faculty fac, university.patterns.Database db) {
        Teacher t = new Teacher(id, nm, sn, lg, pwd, status, fac);
        db.addUser(t); log("Created teacher: " + lg + " (" + status + ", " + fac + ")");
        return t;
    }
    public Manager createManager(String id, String nm, String sn, String lg, String pwd,
                              ManagerType type, university.patterns.Database db) {
        Manager m = new Manager(id, nm, sn, lg, pwd, type);
        db.addUser(m); log("Created manager: " + lg + " (" + type + ")");
        return m;
    }
    public Student createStudent(String id, String nm, String sn, String lg, String pwd,
                              int year, Faculty fac, university.patterns.Database db) {
        Student s = new Student(id, nm, sn, lg, pwd, year, fac);
        db.addUser(s); log("Created student: " + lg + " (" + fac + ", year " + year + ")");
        return s;
    }
    public void deleteUserLogin(String login, university.patterns.Database db) {
        boolean r = db.removeUser(login); log((r ? "Deleted" : "Not found") + ": " + login);
    }
    public void addNews(News news, university.patterns.Database db)    { db.addNews(news);         log("Added news: " + news.getTitle()); }
    public void removeNews(String id, university.patterns.Database db) { db.removeNews(id);        log("Removed news: " + id); }
    public void updateNews(News n, university.patterns.Database db)    { db.addNews(n);            log("Updated news: " + n.getTitle()); }
    public void addUserEmail(String email)                             { log("Email added: " + email); }
    public void infoStudents()                                         { System.out.println("[Admin] Viewing all students..."); }

    private void log(String action) {
        String e = "[" + new java.util.Date() + "] " + action;
        actionLog.add(e); System.out.println("[Admin Log] " + e);
    }
    public String getActionLog() {
        StringBuilder sb = new StringBuilder("=== Admin Action Log ===\n");
        actionLog.forEach(e -> sb.append(e).append("\n"));
        return sb.toString();
    }
    @Override public String generateReport() {
        return "Admin Report: " + name + " " + surname + " | Log entries: " + actionLog.size();
    }
    @Override public String getRole() { return "ADMIN"; }
}
