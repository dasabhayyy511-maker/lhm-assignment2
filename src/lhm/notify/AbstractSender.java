package lhm.notify;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Shared outbox behaviour. Real senders would call an email, SMS or portal service here. */
public abstract class AbstractSender implements NotificationSender {
    private final List<String> outbox = new ArrayList<>();

    protected void record(String line) { outbox.add(line); }

    /** What this sender has "sent" so far. Used by the demo and by tests. */
    public List<String> getOutbox() { return Collections.unmodifiableList(outbox); }
}
