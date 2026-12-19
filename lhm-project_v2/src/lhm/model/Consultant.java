package lhm.model;

/** A consultant performs consultations and general items. */
public class Consultant extends Practitioner {
    public Consultant(String id, String name, String email, String phone) {
        super(id, name, email, phone);
    }

    @Override public String role() { return "Consultant"; }

    @Override public boolean canPerform(TreatmentItem item) {
        return item.requiredSpecialty() == Specialty.CONSULTATION
            || item.requiredSpecialty() == Specialty.GENERAL;
    }
}
