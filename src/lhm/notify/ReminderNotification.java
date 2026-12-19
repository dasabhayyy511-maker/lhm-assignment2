package lhm.notify;

import lhm.model.TreatmentCourse;

/** Reminds the client about the appointment linked to the course. */
public class ReminderNotification extends Notification {
    public ReminderNotification(TreatmentCourse course, NotificationSender sender) {
        super(course, sender);
    }

    @Override protected String subject() { return "Appointment reminder"; }

    @Override protected String message() {
        return "Reminder: your " + course.getAppointment().channel() + " appointment is on "
             + course.getAppointment().getWhen() + ".";
    }
}
