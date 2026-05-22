package university.models;
import university.interfaces.Reportable;
import java.util.ArrayList;
import java.util.List;
/**
 * Abstract Employee — all staff inherit from here.
 * Any employee can send/receive messages.
 */
public abstract class Employee extends User implements Reportable {
    private static final long serialVersionUID = 1L;
    protected List<Message> inbox = new ArrayList<>();

    public Employee(String id, String name, String surname, String login, String password) {
        super(id, name, surname, login, password);
    }

    public void sendMessage(Employee to, String title, String text) {
        Message msg = new Message(name + " " + surname, to.getName() + " " + to.getSurname(), text);
        to.receiveMessage(msg);
        System.out.printf("[MSG] %s → %s: %s%n", name, to.getName(), text);
    }
    public void receiveMessage(Message message) { inbox.add(message); }
    public List<Message> getMessages()          { return inbox; }

    @Override
    public String generateReport() {
        return String.format("Employee Report: %s %s | Role: %s", name, surname, getRole());
    }
}
