package lhm.notify;

import lhm.model.Client;

public class PortalSender extends AbstractSender {
    @Override public void send(Client to, String subject, String body) {
        record("PORTAL message for " + to.getId() + " | " + subject + " | " + body);
    }
    @Override public String channelName() { return "Portal"; }
}
