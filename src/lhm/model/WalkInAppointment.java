package lhm.model;

import java.time.LocalDateTime;

/** An appointment attended in person at reception. */
public class WalkInAppointment extends Appointment {
    public WalkInAppointment(String id, Client client, LocalDateTime when) {
        super(id, client, when);
    }

    @Override public String channel() { return "Walk-in"; }
}
