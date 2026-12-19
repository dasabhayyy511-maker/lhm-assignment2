package lhm.model;

import java.time.LocalDateTime;

/** Abstract appointment. WalkIn and Online appointments differ only in how they are attended. */
public abstract class Appointment {
    public enum Status { BOOKED, ATTENDED, CANCELLED }

    private final String id;
    private final Client client;
    private final LocalDateTime when;
    private Status status = Status.BOOKED;
    private TreatmentCourse course;          // 0..1

    protected Appointment(String id, Client client, LocalDateTime when) {
        this.id = id;
        this.client = client;
        this.when = when;
    }

    public String getId()               { return id; }
    public Client getClient()           { return client; }
    public LocalDateTime getWhen()      { return when; }
    public Status getStatus()           { return status; }
    public void setStatus(Status s)     { this.status = s; }
    public TreatmentCourse getCourse()  { return course; }
    public void setCourse(TreatmentCourse c) { this.course = c; }

    /** Describes how the appointment is attended (polymorphic). */
    public abstract String channel();
}
