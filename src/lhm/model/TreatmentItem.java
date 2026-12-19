package lhm.model;

/** Abstract treatment item. Each subclass prices itself and states what skill it needs. */
public abstract class TreatmentItem {
    private final String code;
    private final String name;

    protected TreatmentItem(String code, String name) {
        this.code = code;
        this.name = name;
    }

    /** R15: a price or fee must not be negative. */
    protected static double nonNegative(double value, String what) {
        if (value < 0) throw new RuleViolationException("R15", what + " must not be negative");
        return value;
    }

    /** R15: a count (doses, sessions, quantity) must be at least 1. */
    protected static int atLeastOne(int value, String what) {
        if (value < 1) throw new RuleViolationException("R15", what + " must be at least 1");
        return value;
    }

    public String getCode() { return code; }
    public String getName() { return name; }

    /** Price of this item in pounds (polymorphic: every subclass calculates differently). */
    public abstract double cost();

    /** The practitioner skill this item requires. */
    public abstract Specialty requiredSpecialty();

    /** True if this item would harm a client with the given allergy. Default: no conflict. */
    public boolean conflictsWith(Allergy allergy) { return false; }
}
