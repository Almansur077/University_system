package university;

import university.enums.*;
import university.exceptions.*;
import university.models.*;
import university.patterns.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Main — full demonstration of all requirements.
 * Run with: ./build.sh   (or: javac --release 21 -d out -sourcepath src $(find src -name "*.java") && java -cp out university.Main)
 *
 * Structured into clear demo sections for easier defense.
 */
public class Main {
    public static void main(String[] args) {
        banner("KBTU Research University System");

        Database db = Database.getInstance(); // Singleton

        // Admin is the only "root" we instantiate directly — afterwards
        // all user creation goes through admin (so actionLog is populated).
        Admin admin = (Admin) UserFactory.createUser(
                UserType.ADMIN, "A1", "Aizhan", "Bekova", "aizhan", "admin123");
        db.addUser(admin);

        Manager dean = admin.createManager(
                "M1", "Bolat", "Seitkali", "bolat", "dean123", ManagerType.DEAN, db);
        Teacher prof = admin.createTeacher(
                "T1", "James", "Smith", "jsmith", "pass",
                TeacherStatus.PROFESSOR, Faculty.FIT, db);          // → auto-researcher
        Teacher tutor = admin.createTeacher(
                "T2", "Anna", "Lee", "alee", "pass",
                TeacherStatus.TUTOR, Faculty.FIT, db);              // not auto-researcher
        Student alice = admin.createStudent(
                "S1", "Alice", "Nurova", "alice", "pass", 2, Faculty.FIT, db);
        // GraduateStudent and TechSupport still go through factory (specialized constructors)
        GraduateStudent bob = (GraduateStudent) UserFactory.createUser(
                UserType.GRADUATE_STUDENT, "GS1", "Bob", "Ahmetov", "bob", "pass",
                1, Faculty.FIT, Degree.MASTER);
        TechSupportSpecialist tech = (TechSupportSpecialist) UserFactory.createUser(
                UserType.TECH_SUPPORT_SPECIALIST, "TS1", "Dias", "Seilov", "dias", "pass");
        Librarian lib = (Librarian) UserFactory.createUser(
                UserType.LIBRARIAN, "L1", "Saule", "Kenzhe", "saule", "pass");
        ResearcherEmployee labScientist = (ResearcherEmployee) UserFactory.createUser(
                UserType.RESEARCHER, "R1", "Zarina", "Kasym", "zarina", "pass", Faculty.OIL_AND_GAS);

        for (User u : new User[]{bob, tech, lib, labScientist}) db.addUser(u);
        System.out.println("Total users created: " + db.getUsers().size());

        demoAuth(db);
        demoLocalization(alice, bob);
        Course oop = demoCourses(db, dean, prof, tutor, alice);
        demoMarks(prof, tutor, alice, oop, db);
        demoComplaint(prof, alice, dean);
        demoResearch(prof, bob, alice);
        demoSupervisor(bob, prof, tutor);
        demoResearchProject(prof, bob, alice, labScientist);
        demoJournals(db, alice, bob, dean, labScientist);
        demoUniversityWideResearch(db, labScientist);
        demoTopCited(db);
        demoAutoNews(db);
        demoTechSupport(tech);
        demoLibrary(lib);
        demoOrganization(alice, bob);
        demoRating(alice, prof, tutor);
        demoReports(alice, dean, admin, db);
        demoMessages(prof, dean);
        demoPasswordChange(alice, db);
        demoSerialization(db);

        banner("All requirements demonstrated!");
    }

    // ─────────────────────────────────────────────────────────────
    private static void demoAuth(Database db) {
        section("Authentication");
        User logged = db.authenticate("alice", "pass");
        System.out.println("Login: " + (logged != null ? logged : "FAILED"));
        System.out.println("Bad login: " + db.authenticate("alice", "wrong"));
    }

    private static void demoLocalization(Student alice, GraduateStudent bob) {
        section("Language Switching (KZ/EN/RU — real i18n)");
        // English is default
        System.out.println("EN: " + alice.localized("welcome"));
        alice.switchLanguage(Language.KZ);
        System.out.println("KZ: " + alice.localized("welcome"));
        bob.switchLanguage(Language.RU);
        System.out.println("RU: " + bob.localized("welcome"));
    }

    private static Course demoCourses(Database db, Manager dean, Teacher prof, Teacher tutor, Student alice) {
        section("Courses & Registration (with custom exceptions)");
        Course oop  = new Course("OOP", "CS101", 5, CourseType.MAJOR, Faculty.FIT);
        Course math = new Course("Calculus", "MATH101", 6, CourseType.MAJOR, Faculty.FIT);
        Course oilG = new Course("Oil Basics", "OG101", 3, CourseType.FREE_ELECTIVE, Faculty.OIL_AND_GAS);
        Course big  = new Course("Big Course", "BIG999", 15, CourseType.MINOR, Faculty.FGCE);
        dean.assignCourseToTeacher(oop, prof);
        dean.assignCourseToTeacher(math, tutor);
        db.addCourse(oop); db.addCourse(math); db.addCourse(oilG); db.addCourse(big);

        // Lessons: lecture & practice with DIFFERENT teachers
        oop.addLesson(new Lesson(LessonType.LECTURE,  "Room 301", "CS101", "jsmith",
                LocalDateTime.of(2024, 9, 5, 9, 0)));
        oop.addLesson(new Lesson(LessonType.PRACTICE, "Lab 201",  "CS101", "alee",
                LocalDateTime.of(2024, 9, 5, 11, 0)));
        System.out.println("OOP lessons: " + oop.getLessons().size() + " (lecture by prof, practice by tutor)");

        try {
            alice.registerToCourse(oop);
            alice.registerToCourse(math);
            alice.registerToCourse(oilG); // FIT student → OilGas as FREE_ELECTIVE is OK
            alice.registerToCourse(big);  // should throw
        } catch (CreditLimitExceededException e) {
            System.out.println("Expected exception caught: " + e.getMessage());
        } catch (MaxFailuresReachedException e) {
            System.err.println("Unexpected: " + e.getMessage());
        }
        return oop;
    }

    private static void demoMarks(Teacher prof, Teacher tutor, Student alice, Course oop, Database db) {
        section("Putting Marks");
        Course math = db.getCourse("MATH101");
        prof.putMark(oop,  alice, 28, 27, 38); // 93 → A
        tutor.putMark(math, alice, 20, 18, 30); // 68 → C+
        System.out.println(alice.viewMarks());

        section("Teacher Mark Report");
        System.out.println(prof.generateMarkReport(oop, db.getAllStudents()));
    }

    private static void demoComplaint(Teacher prof, Student alice, Manager dean) {
        section("Complaint (HIGH urgency)");
        prof.sendComplaint(alice, "Missed 3 lectures", ComplaintUrgency.HIGH, dean);
    }

    private static void demoResearch(Teacher prof, GraduateStudent bob, Student alice) {
        section("Research Papers & h-index");
        ResearchPaper p1 = new ResearchPaper("LMS Logs & Performance", "IEEE Trans. Edu.",
                List.of("James Smith", "Alice Nurova"), 12, "10.1109/TE.2023.001",
                LocalDate.of(2023, 3, 15));
        p1.setCitations(25);
        ResearchPaper p2 = new ResearchPaper("Deep Learning for Grades", "Computers & Edu.",
                List.of("James Smith"), 8, "10.1016/comp.2022.002",
                LocalDate.of(2022, 7, 20));
        p2.setCitations(18);
        ResearchPaper p3 = new ResearchPaper("Adaptive Learning Systems", "J. Edu. Tech.",
                List.of("James Smith", "Bob Ahmetov"), 15, "10.1007/JET.2021.003",
                LocalDate.of(2021, 1, 10));
        p3.setCitations(10);
        prof.addPaper(p1); prof.addPaper(p2); prof.addPaper(p3);

        System.out.println("h-index: " + prof.calculateHIndex());
        System.out.println("Sorted by citations:");
        prof.printPapers(ResearchPaperComparators.BY_CITATIONS);
        System.out.println("Sorted by date:");
        prof.printPapers(ResearchPaperComparators.BY_DATE);
        System.out.println("Sorted by pages:");
        prof.printPapers(ResearchPaperComparators.BY_LENGTH);

        System.out.println("\nPLAIN_TEXT:\n" + p1.getCitation(CitationFormat.PLAIN_TEXT));
        System.out.println("\nBIBTEX:\n"     + p1.getCitation(CitationFormat.BIBTEX));
    }

    private static void demoSupervisor(GraduateStudent bob, Teacher prof, Teacher tutor) {
        section("Graduate Student & Supervisor (LowHIndexException)");
        try {
            bob.setSupervisor(prof); // h=3 → OK
        } catch (LowHIndexException e) { System.err.println(e.getMessage()); }
        try {
            bob.setSupervisor(tutor); // h=0 → exception
        } catch (LowHIndexException e) { System.out.println("Expected exception: " + e.getMessage()); }

        ResearchPaper bobThesis = new ResearchPaper("AI in Education (Thesis)", "KBTU Journal",
                List.of("Bob Ahmetov"), 20, "10.kbtu/2024.bob", LocalDate.of(2024, 5, 1));
        bob.addDiplomaPaper(bobThesis);
    }

    private static void demoResearchProject(Teacher prof, GraduateStudent bob,
                                            Student alice, ResearcherEmployee labScientist) {
        section("Research Project (NotAResearcherException)");
        ResearchProject project = new ResearchProject("AI-Powered Adaptive Learning");
        tryAdd(project, prof);
        tryAdd(project, bob);
        tryAdd(project, alice); // should fail — alice is not yet a researcher
        alice.becomeResearcher();
        tryAdd(project, alice); // now ok
        tryAdd(project, labScientist);
        System.out.println(project);
    }
    private static void tryAdd(ResearchProject p, User u) {
        try { p.addParticipant(u); }
        catch (NotAResearcherException e) { System.out.println("Expected: " + e.getMessage()); }
    }

    private static void demoJournals(Database db, Student alice, GraduateStudent bob,
                                     Manager dean, ResearcherEmployee labScientist) {
        section("Observer Pattern: University Journal");
        UniversityJournal journal = new UniversityJournal("KBTU Research Journal", Faculty.FIT);
        db.addJournal(journal);
        journal.subscribe(alice); journal.subscribe(bob); journal.subscribe(dean);

        ResearchPaper p = labScientist.getPapers().isEmpty()
                ? new ResearchPaper("New Discovery", "IEEE", List.of("James Smith"), 10,
                "10.fake/2024", LocalDate.of(2024, 1, 1))
                : labScientist.getPapers().get(0);

        journal.publishPaper(p, "James Smith", db);

        // Demonstrates: "new journals appear from time to time"
        section("New Journal Appears at Runtime");
        UniversityJournal oilJournal = new UniversityJournal("Oil & Gas Quarterly", Faculty.OIL_AND_GAS);
        db.addJournal(oilJournal);
        oilJournal.subscribe(alice); // alice subscribes dynamically
        ResearchPaper labPaper = new ResearchPaper("Oil Refining Methods", "O&G Quarterly",
                List.of("Zarina Kasym"), 14, "10.og/2024.z", LocalDate.of(2024, 6, 1));
        labScientist.addPaper(labPaper);
        oilJournal.publishPaper(labPaper, "Zarina Kasym", db);

        System.out.println("\nNews feed (Research always pinned):");
        db.getNews().forEach(n -> System.out.println("  " + n));
    }

    private static void demoUniversityWideResearch(Database db, ResearcherEmployee labScientist) {
        section("All Researcher Papers (University-wide)");
        if (labScientist.getPapers().size() < 2) {
            labScientist.addPaper(new ResearchPaper("Lab Science Study", "Sci. Journal",
                    List.of("Zarina Kasym"), 6, "10.sci/2023.z", LocalDate.of(2023, 6, 1)));
        }
        db.printAllResearcherPapers(ResearchPaperComparators.BY_CITATIONS);
    }

    private static void demoTopCited(Database db) {
        section("Top Cited by School / Year");
        db.topCitedResearcherBySchool(Faculty.FIT)
                .ifPresent(u -> System.out.println("Top in FIT: " + u.getName() + " " + u.getSurname()));
        db.topCitedResearcherBySchool(Faculty.OIL_AND_GAS)
                .ifPresent(u -> System.out.println("Top in Oil&Gas: " + u.getName() + " " + u.getSurname()));
        db.topCitedResearcherByYear(2023)
                .ifPresent(u -> System.out.println("Top in 2023: " + u.getName() + " " + u.getSurname()));
    }

    private static void demoAutoNews(Database db) {
        section("Auto-News: Top Cited Researcher");
        db.generateTopCitedNews();
    }

    private static void demoTechSupport(TechSupportSpecialist tech) {
        section("Tech Support: NEW → VIEWED → ACCEPTED/REJECTED → DONE");
        TechRequest req1 = new TechRequest("REQ001", "Fix projector room 301", "alice");
        TechRequest req2 = new TechRequest("REQ002", "Replace keyboard lab 201", "bob");
        tech.receiveRequest(req1); tech.receiveRequest(req2);
        System.out.println(tech.viewNewRequests());
        tech.acceptRequest("REQ001");
        tech.completeRequest("REQ001");
        tech.rejectRequest("REQ002");
    }

    private static void demoLibrary(Librarian lib) {
        section("Library");
        lib.addBook("Clean Code", "Robert Martin");
        lib.addBook("Effective Java", "Joshua Bloch");
        System.out.println(lib.viewBooks());
    }

    private static void demoOrganization(Student alice, GraduateStudent bob) {
        section("Student Organization");
        StudentOrganization acm = new StudentOrganization("ACM Student Chapter");
        alice.leadOrganization(acm);
        bob.joinOrganization(acm);
        System.out.println(acm);
    }

    private static void demoRating(Student alice, Teacher prof, Teacher tutor) {
        section("Teacher Rating");
        alice.rateTeacher(prof, 4.9);
        alice.rateTeacher(tutor, 3.5);
        System.out.printf("Prof rating: %.2f | Tutor rating: %.2f%n",
                prof.viewRating(), tutor.viewRating());
    }

    private static void demoReports(Student alice, Manager dean, Admin admin, Database db) {
        section("Reports & Sorted Views");
        System.out.println(alice.getTranscript()); // localized to KZ since switched earlier
        System.out.println("Students sorted alphabetically:\n" + dean.infoStudents(db.getAllStudents()));
        System.out.println("Students sorted by GPA:\n" + dean.orderStudentsByGPA(db.getAllStudents()));
        System.out.println("\nAdmin Action Log (populated because admin.createXxx was used):");
        System.out.println(admin.getActionLog());
    }

    private static void demoMessages(Teacher prof, Manager dean) {
        section("Employee Messages");
        prof.sendMessage(dean, "Meeting", "Can we discuss the curriculum for next semester?");
        System.out.println("Dean inbox: " + dean.getMessages().size() + " message(s)");
    }

    private static void demoPasswordChange(Student alice, Database db) {
        section("Password Change");
        System.out.println("Change pwd: " + alice.changePassword("pass", "newpass123"));
        System.out.println("Auth with new pwd: " + (db.authenticate("alice", "newpass123") != null));
    }

    private static void demoSerialization(Database db) {
        section("Serialization (Save to Disk)");
        db.save();
    }

    // ─────────────────────────────────────────────────────────────
    private static void section(String s) {
        System.out.println("\n=== " + s + " ===");
    }
    private static void banner(String s) {
        System.out.println("\n========================================");
        System.out.println("  " + s);
        System.out.println("========================================");
    }
}
