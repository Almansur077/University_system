package university.models;
import university.enums.Language;
import university.patterns.Localization;
import java.io.Serializable;
import java.util.Objects;
/**
 * Abstract base for ALL users.
 * Handles authentication, language switching, and observer notification.
 */
public abstract class User implements Serializable, Comparable<User> {
    private static final long serialVersionUID = 1L;
    protected String id;
    protected String name;
    protected String surname;
    protected String login;
    protected String password;
    protected Language language = Language.EN;

    public User(String id, String name, String surname, String login, String password) {
        this.id = id; this.name = name; this.surname = surname;
        this.login = login; this.password = password;
    }

    public boolean signIn(String login, String password) {
        return this.login.equals(login) && this.password.equals(password);
    }
    public boolean changePassword(String oldPwd, String newPwd) {
        if (!this.password.equals(oldPwd)) return false;
        this.password = newPwd; return true;
    }
    public void switchLanguage(Language lang) {
        this.language = lang;
        System.out.println("[System] " + Localization.t("greeting", lang) + ", " + name + "!");
    }

    /** Localized string lookup using this user's current language. */
    public String localized(String key) {
        return Localization.t(key, language);
    }
    /** Called by Observer (Subscribable) when a new paper is published in a subscribed journal. */
    public void onNewPaperPublished(String paperTitle, String journalName) {
        System.out.printf("[NOTIFICATION → %s %s] New paper '%s' in '%s'%n", name, surname, paperTitle, journalName);
    }

    public abstract String getRole();

    @Override public int compareTo(User o) {
        int c = this.surname.compareTo(o.surname);
        return c != 0 ? c : this.name.compareTo(o.name);
    }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User u)) return false;
        return Objects.equals(id, u.id);
    }
    @Override public int hashCode() { return Objects.hash(id); }
    @Override public String toString() {
        return String.format("[%s] %s %s (login: %s)", getRole(), name, surname, login);
    }

    public String getId()        { return id; }
    public String getName()      { return name; }
    public String getSurname()   { return surname; }
    public String getLogin()     { return login; }
    public Language getLanguage(){ return language; }
    public void setName(String n)    { this.name = n; }
    public void setSurname(String s) { this.surname = s; }
}
