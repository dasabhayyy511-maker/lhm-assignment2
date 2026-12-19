package lhm.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A client's medical history. It is composed into Client, so it cannot exist without one. */
public class MedicalHistory {
    /** One dated entry in the history (MedicalRecord in the class diagram). */
    public static class MedicalRecord {
        private final LocalDate date;
        private final String note;

        public MedicalRecord(LocalDate date, String note) {
            this.date = date;
            this.note = note;
        }
        public LocalDate getDate() { return date; }
        public String getNote()    { return note; }
    }

    private final List<MedicalRecord> records = new ArrayList<>();
    private final List<Allergy> allergies = new ArrayList<>();

    public void addRecord(LocalDate date, String note) { records.add(new MedicalRecord(date, note)); }
    public void addAllergy(Allergy a)                   { allergies.add(a); }

    public List<MedicalRecord> getRecords() { return Collections.unmodifiableList(records); }
    public List<Allergy> getAllergies()     { return Collections.unmodifiableList(allergies); }
}
