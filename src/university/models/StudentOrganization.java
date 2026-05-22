package university.models;
import java.io.Serializable;
import java.util.*;
/** Student organization with a head and members. */
public class StudentOrganization implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private String headStudentId;
    private List<String> memberIds = new ArrayList<>();

    public StudentOrganization(String name) { this.name = name; }

    public void setHead(String studentId) {
        this.headStudentId = studentId;
        if (!memberIds.contains(studentId)) memberIds.add(studentId);
        System.out.printf("[Org '%s'] Head set: %s%n", name, studentId);
    }
    public void addMember(String studentId) {
        if (!memberIds.contains(studentId)) {
            memberIds.add(studentId);
            System.out.printf("[Org '%s'] Member added: %s%n", name, studentId);
        }
    }
    public boolean removeMember(String studentId) { return memberIds.remove(studentId); }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof StudentOrganization s)) return false;
        return Objects.equals(name, s.name);
    }
    @Override public int hashCode()  { return Objects.hash(name); }
    @Override public String toString() {
        return String.format("StudentOrg['%s'|Head:%s|Members:%d]", name, headStudentId, memberIds.size());
    }
    public String getName()            { return name; }
    public String getHeadStudentId()   { return headStudentId; }
    public List<String> getMemberIds() { return memberIds; }
}
