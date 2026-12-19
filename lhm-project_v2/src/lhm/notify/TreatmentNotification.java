package lhm.notify;

import lhm.model.TreatmentCourse;

/** Tells the client their course has started. */
public class TreatmentNotification extends Notification {
    public TreatmentNotification(TreatmentCourse course, NotificationSender sender) {
        super(course, sender);
    }

    @Override protected String subject() { return "Treatment course " + course.getId() + " started"; }

    @Override protected String message() {
        return "Dear " + course.getClient().getName() + ", your treatment course began on "
             + course.getStartDate() + ". Estimated cost to you: GBP "
             + String.format("%.2f", course.latestEstimate().getClientPays()) + ".";
    }
}
