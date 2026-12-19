package lhm.model;

import java.time.LocalDateTime;

/** An appointment attended by video call. */
public class OnlineAppointment extends Appointment {
    public OnlineAppointment(String id, Client client, LocalDateTime when) {
        super(id, client, when);
    }

    @Override public String channel() { return "Online"; }
}
