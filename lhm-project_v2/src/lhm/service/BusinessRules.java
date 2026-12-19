package lhm.service;

import lhm.model.*;

import java.time.LocalDate;

/**
 * Enforces the OCL rules listed in the report. Each method names the rule ids it checks,
 * so a failure can be traced back to its OCL statement. Rules R1 and R2 live in the
 * constructors of InsurancePolicy and CostEstimate.
 */
public final class BusinessRules {
    private BusinessRules() { }

    private static void require(boolean ok, String id, String message) {
        if (!ok) throw new RuleViolationException(id, message);
    }

    /** R14: an argument of a system operation must not be null. */
    public static void requireNonNull(Object value, String name) {
        require(value != null, "R14", name + " must not be null");
    }

    /** True when no item conflicts with any allergy of the client (used by R6). */
    public static boolean isSafe(Client client, TreatmentItem item) {
        for (Allergy a : client.getHistory().getAllergies())
            if (item.conflictsWith(a)) return false;
        return true;
    }

    // ---------- planTreatmentCourse ----------

    public static void checkPlanPre(Appointment a) {
        require(a.getStatus() == Appointment.Status.BOOKED, "R3", "Appointment must be BOOKED to plan a course");
        require(a.getCourse() == null, "R4", "An appointment can lead to at most one course");
    }

    public static void checkPlanPost(TreatmentCourse c, Appointment a) {
        require(c.getStatus() == CourseStatus.PLANNED && a.getCourse() == c
                && a.getStatus() == Appointment.Status.ATTENDED && c.getClient() == a.getClient()
                && c.getClient().getCourses().contains(c),
                "P1", "Planned course is not linked correctly to its appointment and client");
    }

    // ---------- addTreatmentItem / removeTreatmentItem ----------

    public static void checkEditItemsPre(TreatmentCourse c) {
        require(c.getStatus() == CourseStatus.PLANNED, "R5", "Items can only be changed while the course is PLANNED");
    }

    public static void checkAddItemPre(TreatmentCourse c, TreatmentItem item) {
        checkEditItemsPre(c);
        require(isSafe(c.getClient(), item), "R6", "Item " + item.getCode() + " conflicts with a recorded allergy");
    }

    public static void checkAddItemPost(TreatmentCourse c, TreatmentItem item) {
        require(c.getItems().contains(item), "P5", "Item was not added to the course");
    }

    // ---------- estimateCost ----------

    public static void checkEstimatePost(TreatmentCourse c, CostEstimate e) {
        require(c.getEstimates().contains(e) && Math.abs(e.getTotal() - c.totalCost()) < 0.005,
                "P4", "Estimate was not stored or does not match the course total");
    }

    // ---------- startTreatmentCourse ----------

    public static void checkStartPre(TreatmentCourse c) {
        require(c.getStatus() == CourseStatus.PLANNED, "R7", "Course must be PLANNED to start");
        require(!c.getItems().isEmpty(), "R8", "Course needs at least one treatment item");
        require(!c.getAssignments().isEmpty(), "R9", "Course needs at least one practitioner");
        for (TreatmentItem i : c.getItems()) {
            boolean covered = c.getAssignments().stream().anyMatch(a -> a.getPractitioner().canPerform(i));
            require(covered, "R10", "No assigned practitioner can perform item " + i.getCode());
        }
        CostEstimate e = c.latestEstimate();
        require(e != null && Math.abs(e.getTotal() - c.totalCost()) < 0.005,
                "R11", "Course needs an up-to-date cost estimate");
        require(c.isClientAgreed(), "R12", "Client has not agreed to the estimate");
    }

    public static void checkStartPost(TreatmentCourse c, LocalDate on, int outboxBefore, int outboxAfter) {
        require(c.getStatus() == CourseStatus.ACTIVE && on.equals(c.getStartDate()),
                "P2", "Course is not ACTIVE with the correct start date");
        require(outboxAfter == outboxBefore + 1, "P3", "Exactly one notification must be sent");
        checkInvariants(c);
    }

    // ---------- class invariant of TreatmentCourse ----------

    /** An ACTIVE course must satisfy R6, R8, R9, R10 and R12 at all times. */
    public static void checkInvariants(TreatmentCourse c) {
        if (c.getStatus() != CourseStatus.ACTIVE) return;
        require(!c.getItems().isEmpty(), "R8", "Active course has no items");
        require(!c.getAssignments().isEmpty(), "R9", "Active course has no practitioner");
        require(c.isClientAgreed(), "R12", "Active course without client agreement");
        for (TreatmentItem i : c.getItems()) {
            require(isSafe(c.getClient(), i), "R6", "Active course contains item " + i.getCode() + " that conflicts with an allergy");
            require(c.getAssignments().stream().anyMatch(a -> a.getPractitioner().canPerform(i)),
                    "R10", "Active course has item " + i.getCode() + " nobody can perform");
        }
    }
}
