package lhm.notify;

import lhm.model.Client;

public class EmailSender extends AbstractSender {
    @Override public void send(Client to, String subject, String body) {
        record("EMAIL to " + to.getEmail() + " | " + subject + " | " + body);
    }
    @Override public String channelName() { return "Email"; }
}
