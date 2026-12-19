package lhm;

import lhm.model.*;
import lhm.service.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Console demo of the "Start Treatment Course" use case with sample data. */
public class Main {
    public static void main(String[] args) {
        LHMSystem lhm = new LHMSystem();

        // Sample data
        Insurer insurer = new Insurer("HealthFirst");
        insurer.registerPolicyNumber("HF-1001");
        lhm.addPractitioner(new Surgeon("P1", "Dr Amina Rahman", "amina@lhm.example", "0700000001"));
        lhm.addPractitioner(new Consultant("P2", "Dr Peter Hall", "peter@lhm.example", "0700000002"));

        Client sara = lhm.registerClient("Sara Lewis", "sara@example.com", "0711111111");
        sara.addPolicy(new InsurancePolicy("HF-1001", insurer, 80,
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)));
        sara.getHistory().addAllergy(new Allergy("Penicillin"));
        sara.getHistory().addRecord(LocalDate.of(2025, 5, 10), "Knee injury, physiotherapy advised");
        sara.setPreferredChannel(Channel.SMS);

        // Use case steps
        LocalDate today = LocalDate.of(2026, 12, 1);
        Appointment appt = lhm.requestAppointment(sara.getId(), LocalDateTime.of(2026, 12, 1, 10, 0), false);
        TreatmentCourse course = lhm.planTreatmentCourse(appt);
        System.out.println("1. Course " + course.getId() + " planned, status " + course.getStatus());

        lhm.allocatePractitioner(course.getId(), "P1", "Lead surgeon");
        lhm.allocatePractitioner(course.getId(), "P2", "Consultant");
        lhm.addTreatmentItem(course.getId(), new Operation("OP1", "Knee arthroscopy", 1800, 700));
        lhm.addTreatmentItem(course.getId(), new Consultation("CO1", "Follow-up consultation", 120, 2));
        System.out.println("2. Items added, total GBP " + course.totalCost());

        try {
            lhm.addTreatmentItem(course.getId(), new MedicineItem("MD1", "Amoxicillin", 12.5, 2, "Penicillin"));
        } catch (RuleViolationException e) {
            System.out.println("3. Allergy check blocked item: " + e.getMessage());
        }

        CostEstimate est = lhm.estimateCost(course.getId(), today);
        System.out.printf("4. Estimate: total %.2f, insurer %.2f, client %.2f%n",
                est.getTotal(), est.getInsurerPays(), est.getClientPays());

        try {
            lhm.startTreatmentCourse(course.getId(), today);
        } catch (RuleViolationException e) {
            System.out.println("4b. Start refused before agreement: " + e.getMessage());
        }

        lhm.recordClientAgreement(course.getId());
        lhm.startTreatmentCourse(course.getId(), today);
        System.out.println("5. Course status now " + course.getStatus() + ", started " + course.getStartDate());

        System.out.println("6. Notification sent:");
        lhm.senderFor(Channel.SMS).getOutbox().forEach(m -> System.out.println("   " + m));
    }
}
