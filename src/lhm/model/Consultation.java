package lhm.model;

/** A specialist consultation: fee per session times number of sessions. */
public class Consultation extends TreatmentItem {
    private final double feePerSession;
    private final int sessions;

    public Consultation(String code, String name, double feePerSession, int sessions) {
        super(code, name);
        this.feePerSession = nonNegative(feePerSession, "Fee per session");
        this.sessions = atLeastOne(sessions, "Number of sessions");
    }

    @Override public double cost()                 { return feePerSession * sessions; }
    @Override public Specialty requiredSpecialty() { return Specialty.CONSULTATION; }
}
