package lhm.notify;

import lhm.model.Client;
import lhm.model.TreatmentCourse;

/**
 * Abstraction side of the Bridge pattern. A Notification decides WHAT is said;
 * the NotificationSender it holds decides HOW it is delivered.
 */
public abstract class Notification {
    protected final TreatmentCourse course;
    private final NotificationSender sender;     // the bridge

    protected Notification(TreatmentCourse course, NotificationSender sender) {
        this.course = course;
        this.sender = sender;
    }

    protected abstract String subject();
    protected abstract String message();

    public void deliver() {
        Client to = course.getClient();
        sender.send(to, subject(), message());
    }

    public String channelName() { return sender.channelName(); }
}
