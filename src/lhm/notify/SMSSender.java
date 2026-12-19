package lhm.notify;

import lhm.model.Client;

public class SMSSender extends AbstractSender {
    @Override public void send(Client to, String subject, String body) {
        record("SMS to " + to.getPhone() + " | " + subject + ": " + body);
    }
    @Override public String channelName() { return "SMS"; }
}
