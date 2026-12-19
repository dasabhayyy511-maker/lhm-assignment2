package lhm.notify;

import lhm.model.Client;

/** Implementor side of the Bridge pattern: how a message physically travels. */
public interface NotificationSender {
    void send(Client to, String subject, String body);
    String channelName();
}
