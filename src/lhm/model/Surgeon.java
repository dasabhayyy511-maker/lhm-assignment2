package lhm.model;

/** A surgeon performs surgery and general items. */
public class Surgeon extends Practitioner {
    public Surgeon(String id, String name, String email, String phone) {
        super(id, name, email, phone);
    }

    @Override public String role() { return "Surgeon"; }

    @Override public boolean canPerform(TreatmentItem item) {
        return item.requiredSpecialty() == Specialty.SURGERY
            || item.requiredSpecialty() == Specialty.GENERAL;
    }
}
