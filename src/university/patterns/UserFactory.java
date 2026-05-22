package university.patterns;

import university.enums.*;
import university.models.*;

/**
 * UserFactory — Factory pattern.
 * Centralizes all user creation.
 */
public class UserFactory {
    private UserFactory() {}

    public static User createUser(UserType type, String id, String name, String surname,
                                  String login, String password, Object... extra) {
        return switch (type) {
            case STUDENT -> {
                int year    = extra.length > 0 ? (int)    extra[0] : 1;
                Faculty fac = extra.length > 1 ? (Faculty) extra[1] : Faculty.FIT;
                yield new Student(id, name, surname, login, password, year, fac);
            }
            case GRADUATE_STUDENT -> {
                int year    = extra.length > 0 ? (int)    extra[0] : 1;
                Faculty fac = extra.length > 1 ? (Faculty) extra[1] : Faculty.FIT;
                Degree  deg = extra.length > 2 ? (Degree)  extra[2] : Degree.MASTER;
                yield new GraduateStudent(id, name, surname, login, password, year, fac, deg);
            }
            case TEACHER -> {
                TeacherStatus st = extra.length > 0 ? (TeacherStatus) extra[0] : TeacherStatus.LECTOR;
                Faculty       fac = extra.length > 1 ? (Faculty) extra[1] : Faculty.FIT;
                yield new Teacher(id, name, surname, login, password, st, fac);
            }
            case ADMIN               -> new Admin(id, name, surname, login, password);
            case MANAGER -> {
                ManagerType mt = extra.length > 0 ? (ManagerType) extra[0] : ManagerType.DEPARTMENT;
                yield new Manager(id, name, surname, login, password, mt);
            }
            case LIBRARIAN           -> new Librarian(id, name, surname, login, password);
            case TECH_SUPPORT_SPECIALIST -> new TechSupportSpecialist(id, name, surname, login, password);
            case RESEARCHER          -> {
                Faculty fac = extra.length > 0 ? (Faculty) extra[0] : Faculty.FIT;
                yield new ResearcherEmployee(id, name, surname, login, password, fac);
            }
        };
    }
}
