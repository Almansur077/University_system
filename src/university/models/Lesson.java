package university.models;
import university.enums.LessonType;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;
/**
 * A lesson (lecture or practice) belongs to a course.
 * A course can have separate teachers for lecture and practice.
 */
public class Lesson implements Serializable {
    private static final long serialVersionUID = 1L;
    private LessonType lessonType;
    private String room;
    private String courseId;
    private String teacherLogin;
    private LocalDateTime time;

    public Lesson(LessonType lessonType, String room, String courseId,
                  String teacherLogin, LocalDateTime time) {
        this.lessonType   = lessonType;
        this.room         = room;
        this.courseId     = courseId;
        this.teacherLogin = teacherLogin;
        this.time         = time;
    }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Lesson l)) return false;
        return Objects.equals(room, l.room) && Objects.equals(time, l.time);
    }
    @Override public int hashCode() { return Objects.hash(room, time); }
    @Override public String toString() {
        return String.format("Lesson[%s|%s|Room:%s|Teacher:%s|%s]",
                courseId, lessonType, room, teacherLogin, time);
    }
    public LessonType   getLessonType() { return lessonType; }
    public String       getRoom()       { return room; }
    public String       getCourseId()   { return courseId; }
    public String       getTeacherLogin(){ return teacherLogin; }
    public LocalDateTime getTime()      { return time; }
    public void         setRoom(String r){ this.room = r; }
}
