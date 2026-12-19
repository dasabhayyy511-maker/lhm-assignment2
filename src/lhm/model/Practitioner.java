package lhm.model;

/** A medical practitioner. Subclasses decide which items they are qualified to perform. */
public abstract class Practitioner extends Person {
    protected Practitioner(String id, String name, String email, String phone) {
        super(id, name, email, phone);
    }

    /** Whether this practitioner may perform the given item (polymorphic). */
    public abstract boolean canPerform(TreatmentItem item);
}
