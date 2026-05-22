package university.interfaces;
import university.models.User;
/**
 * Observer pattern — subject that users can subscribe to.
 * Used by UniversityJournal to notify subscribers on new paper publication.
 */
public interface Subscribable {
    void subscribe(User user);
    void unsubscribe(User user);
    void notifySubscribers(String paperTitle, String authorName);
}
