package university.models;
import java.io.Serializable;
import java.util.*;
/**
 * Message between users/employees.
 * Any employee can send a message to any other employee.
 */
public class Message implements Serializable, Comparable<Message> {
    private static final long serialVersionUID = 1L;
    private String messageFrom;
    private String messageTo;
    private String text;
    private Date msgDate;
    private List<String> comments = new ArrayList<>();

    public Message(String messageFrom, String messageTo, String text) {
        this.messageFrom = messageFrom;
        this.messageTo   = messageTo;
        this.text        = text;
        this.msgDate     = new Date();
    }
    public void addComment(String comment) { comments.add(comment); }
    @Override public int compareTo(Message o) { return this.msgDate.compareTo(o.msgDate); }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Message m)) return false;
        return Objects.equals(messageFrom, m.messageFrom) && Objects.equals(msgDate, m.msgDate) && Objects.equals(text, m.text);
    }
    @Override public int hashCode() { return Objects.hash(messageFrom, msgDate, text); }
    @Override public String toString() {
        return String.format("From: %s → To: %s | %s | \"%s\"", messageFrom, messageTo, msgDate, text);
    }
    public String getMessageFrom() { return messageFrom; }
    public String getMessageTo()   { return messageTo; }
    public String getText()        { return text; }
    public Date   getMsgDate()     { return msgDate; }
    public List<String> getComments() { return comments; }
}
