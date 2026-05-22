package university.models;
import university.enums.RequestStatus;
import java.util.*;

/**
 * TechSupportSpecialist — receives, views (auto-sets VIEWED), accepts/rejects/completes tech requests.
 */
public class TechSupportSpecialist extends Employee {
    private static final long serialVersionUID = 1L;
    private List<TechRequest> techRequests = new ArrayList<>();

    public TechSupportSpecialist(String id, String name, String surname,
                                  String login, String password) {
        super(id, name, surname, login, password);
    }

    public void receiveRequest(TechRequest request) {
        techRequests.add(request);
        System.out.println("[TechSupport] Received: " + request);
    }
    /** FIX: viewing auto-sets status to VIEWED as required by spec. */
    public String viewNewRequests() {
        StringBuilder sb = new StringBuilder("=== Tech Requests ===\n");
        techRequests.stream()
                .filter(r -> r.getStatus() == RequestStatus.NEW)
                .peek(r -> r.setStatus(RequestStatus.VIEWED))
                .forEach(r -> sb.append("  ").append(r).append("\n"));
        return sb.toString();
    }
    public void acceptRequest(String id) {
        find(id).ifPresent(r -> r.setStatus(RequestStatus.ACCEPTED));
    }
    public void rejectRequest(String id) {
        find(id).ifPresent(r -> r.setStatus(RequestStatus.REJECTED));
    }
    public void completeRequest(String id) {
        find(id).ifPresent(r -> r.setStatus(RequestStatus.DONE));
    }
    private Optional<TechRequest> find(String id) {
        return techRequests.stream().filter(r -> r.getId().equals(id)).findFirst();
    }
    @Override public String generateReport() {
        long done = techRequests.stream().filter(r -> r.getStatus() == RequestStatus.DONE).count();
        return "TechSupport Report: " + name + " | Total:" + techRequests.size() + " | Done:" + done;
    }
    @Override public String getRole() { return "TECH_SUPPORT_SPECIALIST"; }
    public List<TechRequest> getTechRequests() { return techRequests; }
}
