package lhm;

import lhm.model.*;
import lhm.service.BusinessRules;
import lhm.service.LHMSystem;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;

import static lhm.ModelTest.assertRule;
import static org.junit.Assert.*;

/** One test (or more) for each OCL pre-condition, post-condition and invariant. */
public class RulesTest {
    private SeedData seed;
    private LHMSystem lhm;

    @Before public void setUp() { seed = new SeedData(); lhm = seed.lhm; }

    // ---- planTreatmentCourse: R3, R4, P1 ----
    @Test public void r3_cancelledAppointmentCannotGetACourse() {
        Appointment a = lhm.requestAppointment("C1", LocalDateTime.now(), false);
        a.setStatus(Appointment.Status.CANCELLED);
        assertRule("R3", () -> lhm.planTreatmentCourse(a));
    }

    @Test public void r4_appointmentWithACourseCannotGetAnother() {
        Appointment a = lhm.requestAppointment("C1", LocalDateTime.now(), true);
        a.setCourse(new TreatmentCourse("TX", seed.sara, a));          // already has one, still BOOKED
        assertRule("R4", () -> lhm.planTreatmentCourse(a));
    }

    @Test public void r3_secondPlanOnSameAppointmentIsRejected() {
        Appointment a = lhm.requestAppointment("C1", LocalDateTime.now(), true);
        lhm.planTreatmentCourse(a);
        assertRule("R3", () -> lhm.planTreatmentCourse(a));            // now ATTENDED
    }

    @Test public void p1_plannedCourseIsLinkedBothWays() {
        Appointment a = lhm.requestAppointment("C2", LocalDateTime.now(), false);
        TreatmentCourse t = lhm.planTreatmentCourse(a);
        assertEquals(CourseStatus.PLANNED, t.getStatus());
        assertSame(t, a.getCourse());
        assertEquals(Appointment.Status.ATTENDED, a.getStatus());
        assertTrue(seed.omar.getCourses().contains(t));
    }

    // ---- addTreatmentItem / removeTreatmentItem: R5, R6, P5 ----
    @Test public void r5_itemsCannotBeAddedToAnActiveCourse() {
        TreatmentCourse t = seed.readyCourse(seed.omar);
        lhm.startTreatmentCourse(t.getId(), SeedData.TODAY);
        assertRule("R5", () -> lhm.addTreatmentItem(t.getId(), SeedData.knee()));
    }

    @Test public void r5_itemsCannotBeRemovedFromAnActiveCourse() {
        TreatmentCourse t = seed.readyCourse(seed.omar);
        lhm.startTreatmentCourse(t.getId(), SeedData.TODAY);
        assertRule("R5", () -> lhm.removeTreatmentItem(t.getId(), "CO1"));
    }

    @Test public void r6_allergicClientCannotGetConflictingMedicine() {
        TreatmentCourse t = seed.plannedCourse(seed.sara);
        assertRule("R6", () -> lhm.addTreatmentItem(t.getId(), SeedData.amox()));
        assertTrue(t.getItems().isEmpty());
    }

    @Test public void r6_sameMedicineIsFineForAClientWithoutThatAllergy() {
        TreatmentCourse t = seed.plannedCourse(seed.omar);
        lhm.addTreatmentItem(t.getId(), SeedData.amox());
        assertEquals(1, t.getItems().size());
    }

    @Test public void p5_addedItemIsInTheCourseAndRemovable() {
        TreatmentCourse t = seed.plannedCourse(seed.omar);
        lhm.addTreatmentItem(t.getId(), SeedData.flu());
        assertEquals("VA1", t.getItems().get(0).getCode());
        assertTrue(lhm.removeTreatmentItem(t.getId(), "VA1"));
        assertTrue(t.getItems().isEmpty());
    }

    // ---- estimateCost: P4 and the insurance cases ----
    @Test public void p4_estimateTotalEqualsSumOfItems() {
        TreatmentCourse t = seed.plannedCourse(seed.omar);
        lhm.addTreatmentItem(t.getId(), SeedData.knee());
        lhm.addTreatmentItem(t.getId(), SeedData.followUp());
        CostEstimate e = lhm.estimateCost(t.getId(), SeedData.TODAY);
        assertEquals(2740.0, e.getTotal(), 0.001);
        assertSame(e, t.latestEstimate());
    }

    @Test public void estimateWithValidPolicyUsesCoveragePercent() {
        TreatmentCourse t = seed.plannedCourse(seed.sara);
        lhm.addTreatmentItem(t.getId(), SeedData.knee());
        CostEstimate e = lhm.estimateCost(t.getId(), SeedData.TODAY);
        assertEquals(2000.0, e.getInsurerPays(), 0.001);
        assertEquals(500.0, e.getClientPays(), 0.001);
    }

    @Test public void estimateWithExpiredPolicyGivesNoInsurance() {
        TreatmentCourse t = seed.plannedCourse(seed.lina);
        lhm.addTreatmentItem(t.getId(), SeedData.knee());
        assertEquals(0.0, lhm.estimateCost(t.getId(), SeedData.TODAY).getInsurerPays(), 0.001);
    }

    @Test public void estimateWithPolicyUnknownToInsurerGivesNoInsurance() {
        Client c = lhm.registerClient("Fake Policy", "f@x", "1");
        c.addPolicy(new InsurancePolicy("NOT-REGISTERED", seed.insurer, 90,
                java.time.LocalDate.of(2026, 1, 1), java.time.LocalDate.of(2026, 12, 31)));
        TreatmentCourse t = seed.plannedCourse(c);
        lhm.addTreatmentItem(t.getId(), SeedData.knee());
        assertEquals(0.0, lhm.estimateCost(t.getId(), SeedData.TODAY).getInsurerPays(), 0.001);
    }

    // ---- startTreatmentCourse: R7 to R12, P2, P3 ----
    @Test public void r7_courseCannotBeStartedTwice() {
        TreatmentCourse t = seed.readyCourse(seed.omar);
        lhm.startTreatmentCourse(t.getId(), SeedData.TODAY);
        assertRule("R7", () -> lhm.startTreatmentCourse(t.getId(), SeedData.TODAY));
    }

    @Test public void r8_courseWithoutItemsCannotStart() {
        TreatmentCourse t = seed.plannedCourse(seed.omar);
        assertRule("R8", () -> lhm.startTreatmentCourse(t.getId(), SeedData.TODAY));
    }

    @Test public void r9_courseWithoutPractitionerCannotStart() {
        TreatmentCourse t = seed.plannedCourse(seed.omar);
        lhm.addTreatmentItem(t.getId(), SeedData.flu());
        assertRule("R9", () -> lhm.startTreatmentCourse(t.getId(), SeedData.TODAY));
    }

    @Test public void r10_surgeryNeedsASurgeon() {
        TreatmentCourse t = seed.plannedCourse(seed.omar);
        lhm.allocatePractitioner(t.getId(), "P2", "Consultant only");
        lhm.addTreatmentItem(t.getId(), SeedData.knee());
        lhm.estimateCost(t.getId(), SeedData.TODAY);
        lhm.recordClientAgreement(t.getId());
        assertRule("R10", () -> lhm.startTreatmentCourse(t.getId(), SeedData.TODAY));
    }

    @Test public void r10_passesWhenSurgeonAndConsultantAreBothAssigned() {
        TreatmentCourse t = seed.plannedCourse(seed.omar);
        lhm.allocatePractitioner(t.getId(), "P1", "Surgeon");
        lhm.allocatePractitioner(t.getId(), "P2", "Consultant");
        lhm.addTreatmentItem(t.getId(), SeedData.knee());
        lhm.addTreatmentItem(t.getId(), SeedData.followUp());
        lhm.estimateCost(t.getId(), SeedData.TODAY);
        lhm.recordClientAgreement(t.getId());
        lhm.startTreatmentCourse(t.getId(), SeedData.TODAY);
        assertEquals(CourseStatus.ACTIVE, t.getStatus());
    }

    @Test public void r11_courseWithoutEstimateCannotStart() {
        TreatmentCourse t = seed.plannedCourse(seed.omar);
        lhm.allocatePractitioner(t.getId(), "P2", "Consultant");
        lhm.addTreatmentItem(t.getId(), SeedData.flu());
        lhm.recordClientAgreement(t.getId());
        assertRule("R11", () -> lhm.startTreatmentCourse(t.getId(), SeedData.TODAY));
    }

    @Test public void r11_staleEstimateAfterChangingItemsIsRejected() {
        TreatmentCourse t = seed.readyCourse(seed.omar);
        lhm.addTreatmentItem(t.getId(), new Vaccination("VA2", "Tetanus", 30, 1));   // total changed
        assertRule("R11", () -> lhm.startTreatmentCourse(t.getId(), SeedData.TODAY));
        lhm.estimateCost(t.getId(), SeedData.TODAY);                                  // refresh fixes it
        lhm.startTreatmentCourse(t.getId(), SeedData.TODAY);
        assertEquals(CourseStatus.ACTIVE, t.getStatus());
    }

    @Test public void r12_courseWithoutAgreementCannotStart() {
        TreatmentCourse t = seed.plannedCourse(seed.omar);
        lhm.allocatePractitioner(t.getId(), "P2", "Consultant");
        lhm.addTreatmentItem(t.getId(), SeedData.flu());
        lhm.estimateCost(t.getId(), SeedData.TODAY);
        assertRule("R12", () -> lhm.startTreatmentCourse(t.getId(), SeedData.TODAY));
        assertEquals(CourseStatus.PLANNED, t.getStatus());   // the refusal must leave the course untouched
    }

    @Test public void p2_p3_startedCourseIsActiveWithDateAndOneMessage() {
        TreatmentCourse t = seed.readyCourse(seed.omar);
        int before = lhm.senderFor(Channel.EMAIL).getOutbox().size();
        lhm.startTreatmentCourse(t.getId(), SeedData.TODAY);
        assertEquals(CourseStatus.ACTIVE, t.getStatus());
        assertEquals(SeedData.TODAY, t.getStartDate());
        assertEquals(before + 1, lhm.senderFor(Channel.EMAIL).getOutbox().size());
    }

    @Test public void failedStartChangesNothing() {
        TreatmentCourse t = seed.plannedCourse(seed.omar);
        try { lhm.startTreatmentCourse(t.getId(), SeedData.TODAY); } catch (RuleViolationException ignored) { }
        assertEquals(CourseStatus.PLANNED, t.getStatus());
        assertNull(t.getStartDate());
        assertTrue(lhm.senderFor(Channel.EMAIL).getOutbox().isEmpty());
    }

    // ---- class invariant of TreatmentCourse ----
    @Test public void invariantDetectsAnActiveCourseThatWasTamperedWith() {
        TreatmentCourse t = seed.readyCourse(seed.sara);
        lhm.startTreatmentCourse(t.getId(), SeedData.TODAY);
        BusinessRules.checkInvariants(t);                       // holds after a proper start
        t.addItem(SeedData.amox());                             // bypasses LHMSystem on purpose
        assertRule("R6", () -> BusinessRules.checkInvariants(t));
    }

    // ---- look-ups ----
    @Test public void unknownClientIsReportedAsLookupFailure() {
        assertRule("LOOKUP", () -> lhm.findClient("C99"));
    }

    // ---- R13 (added test-first, see TDD section) ----
    @Test public void r13_clientNameCannotBeBlank() {
        assertRule("R13", () -> lhm.registerClient("   ", "x@example.com", "0700000000"));
    }

    @Test public void r13_validNameIsAccepted() {
        assertEquals("Ann", lhm.registerClient("Ann", "a@example.com", "0700000009").getName());
    }

    // ---- R14 (added test-first, see TDD section): arguments must not be null ----
    @Test public void r14_nullItemIsRejected() {
        TreatmentCourse t = seed.plannedCourse(seed.omar);
        assertRule("R14", () -> lhm.addTreatmentItem(t.getId(), null));
    }

    @Test public void r14_nullAppointmentIsRejected() {
        assertRule("R14", () -> lhm.planTreatmentCourse(null));
    }

    @Test public void r14_nullDateForEstimateIsRejected() {
        TreatmentCourse t = seed.plannedCourse(seed.omar);
        assertRule("R14", () -> lhm.estimateCost(t.getId(), null));
    }

    @Test public void r14_nullDateForStartIsRejectedAndNothingChanges() {
        TreatmentCourse t = seed.readyCourse(seed.omar);
        assertRule("R14", () -> lhm.startTreatmentCourse(t.getId(), null));
        assertEquals(CourseStatus.PLANNED, t.getStatus());
    }
}
