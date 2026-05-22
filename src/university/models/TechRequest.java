package university.models;
import university.enums.RequestStatus;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;
/**
 * Tech support request. Status flow: NEW → VIEWED → ACCEPTED/REJECTED → DONE.
 */
public class TechRequest implements Serializable, Comparable<TechRequest> {
    private static final long serialVersionUID = 1L;
    private String id;
    private String description;
    private String requestedLogin;
    private RequestStatus status;
    private LocalDate createdAt;

    public TechRequest(String id, String description, String requestedLogin) {
        this.id = id; this.description = description;
        this.requestedLogin = requestedLogin;
        this.status = RequestStatus.NEW;
        this.createdAt = LocalDate.now();
    }
    public void setStatus(RequestStatus status) {
        System.out.printf("[TechRequest %s] %s → %s%n", id, this.status, status);
        this.status = status;
    }
    @Override public int compareTo(TechRequest o) { return this.createdAt.compareTo(o.createdAt); }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TechRequest t)) return false;
        return Objects.equals(id, t.id);
    }
    @Override public int hashCode()  { return Objects.hash(id); }
    @Override public String toString() {
        return String.format("TechRequest[%s|%s|'%s'|%s]", id, status, description, requestedLogin);
    }
    public String getId()             { return id; }
    public String getDescription()    { return description; }
    public String getRequestedLogin() { return requestedLogin; }
    public RequestStatus getStatus()  { return status; }
    public LocalDate getCreatedAt()   { return createdAt; }
}
