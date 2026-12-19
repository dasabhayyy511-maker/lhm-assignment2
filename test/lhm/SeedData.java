package lhm;

import lhm.model.*;
import lhm.service.LHMSystem;

import java.time.LocalDate;

/** Seed data shared by all tests: one insurer, two practitioners and three clients. */
public class SeedData {
    public static final LocalDate TODAY = LocalDate.of(2026, 12, 1);

    public final LHMSystem lhm = new LHMSystem();
    public final Insurer insurer = new Insurer("HealthFirst");
    public final Client sara;   // SMS, valid 80% policy, allergic to Penicillin
    public final Client omar;   // EMAIL, no insurance
    public final Client lina;   // PORTAL, expired policy

    public SeedData() {
        insurer.registerPolicyNumber("HF-1001");
        insurer.registerPolicyNumber("HF-2002");

        lhm.addPractitioner(new Surgeon("P1", "Dr Amina Rahman", "amina@lhm.example", "0700000001"));
        lhm.addPractitioner(new Consultant("P2", "Dr Peter Hall", "peter@lhm.example", "0700000002"));

        sara = lhm.registerClient("Sara Lewis", "sara@example.com", "0711111111");
        sara.addPolicy(new InsurancePolicy("HF-1001", insurer, 80, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)));
        sara.getHistory().addAllergy(new Allergy("Penicillin"));
        sara.setPreferredChannel(Channel.SMS);

        omar = lhm.registerClient("Omar Khan", "omar@example.com", "0722222222");
        omar.setPreferredChannel(Channel.EMAIL);

        lina = lhm.registerClient("Lina Moore", "lina@example.com", "0733333333");
        lina.addPolicy(new InsurancePolicy("HF-2002", insurer, 50, LocalDate.of(2024, 1, 1), LocalDate.of(2025, 12, 31)));
        lina.setPreferredChannel(Channel.PORTAL);
    }

    public static Operation knee()       { return new Operation("OP1", "Knee arthroscopy", 1800, 700); }
    public static Consultation followUp(){ return new Consultation("CO1", "Follow-up", 120, 2); }
    public static Vaccination flu()      { return new Vaccination("VA1", "Flu jab", 25, 1); }
    public static MedicineItem amox()    { return new MedicineItem("MD1", "Amoxicillin", 12.5, 2, "Penicillin"); }

    /** A PLANNED course for the given client with a practitioner, one item and nothing else. */
    public TreatmentCourse plannedCourse(Client c) {
        Appointment a = lhm.requestAppointment(c.getId(), LocalDate.of(2026, 12, 1).atTime(10, 0), false);
        return lhm.planTreatmentCourse(a);
    }

    /** A course that satisfies every start rule (items, practitioners, estimate, agreement). */
    public TreatmentCourse readyCourse(Client c) {
        TreatmentCourse t = plannedCourse(c);
        lhm.allocatePractitioner(t.getId(), "P2", "Consultant");
        lhm.addTreatmentItem(t.getId(), followUp());
        lhm.addTreatmentItem(t.getId(), flu());
        lhm.estimateCost(t.getId(), TODAY);
        lhm.recordClientAgreement(t.getId());
        return t;
    }
}
