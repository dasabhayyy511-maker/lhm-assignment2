package lhm;

import lhm.model.*;
import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.*;

/** Unit tests for single classes: polymorphism, qualifications and the constructor invariants. */
public class ModelTest {

    @Test public void operationCostIsSurgeonPlusTheatre() { assertEquals(2500.0, SeedData.knee().cost(), 0.001); }
    @Test public void vaccinationCostIsDosesTimesPrice()  { assertEquals(75.0, new Vaccination("V", "x", 25, 3).cost(), 0.001); }
    @Test public void consultationCostIsSessionsTimesFee(){ assertEquals(240.0, SeedData.followUp().cost(), 0.001); }
    @Test public void medicineCostIsQuantityTimesPrice()  { assertEquals(25.0, SeedData.amox().cost(), 0.001); }

    @Test public void medicineConflictsWithMatchingAllergyIgnoringCase() {
        assertTrue(SeedData.amox().conflictsWith(new Allergy("penicillin")));
        assertFalse(SeedData.amox().conflictsWith(new Allergy("Latex")));
    }

    @Test public void nonMedicineItemsNeverConflict() { assertFalse(SeedData.knee().conflictsWith(new Allergy("Penicillin"))); }

    @Test public void surgeonCanOperateButNotConsult() {
        Practitioner s = new Surgeon("P9", "S", "s@x", "1");
        assertTrue(s.canPerform(SeedData.knee()));
        assertFalse(s.canPerform(SeedData.followUp()));
        assertTrue(s.canPerform(SeedData.flu()));
    }

    @Test public void consultantCanConsultButNotOperate() {
        Practitioner c = new Consultant("P9", "C", "c@x", "1");
        assertTrue(c.canPerform(SeedData.followUp()));
        assertFalse(c.canPerform(SeedData.knee()));
    }

    @Test public void appointmentTypesDescribeThemselves() {
        Client c = new Client("C9", "Test", "t@x", "1");
        assertEquals("Walk-in", new WalkInAppointment("A9", c, java.time.LocalDateTime.now()).channel());
        assertEquals("Online",  new OnlineAppointment("A9", c, java.time.LocalDateTime.now()).channel());
    }

    // R1
    @Test public void r1_coverageOver100IsRejected() { assertRule("R1", () -> policy(101)); }
    @Test public void r1_negativeCoverageIsRejected(){ assertRule("R1", () -> policy(-1)); }
    @Test public void r1_boundaryValuesAreAccepted() { policy(0); policy(100); }

    // R2
    @Test public void r2_insurerShareAboveTotalIsRejected() { assertRule("R2", () -> new CostEstimate(LocalDate.now(), 100, 100.01)); }
    @Test public void r2_negativeInsurerShareIsRejected()   { assertRule("R2", () -> new CostEstimate(LocalDate.now(), 100, -1)); }
    @Test public void r2_insurerShareEqualToTotalIsAccepted() { assertEquals(0.0, new CostEstimate(LocalDate.now(), 100, 100).getClientPays(), 0.001); }

    // R15 (added test-first): prices must not be negative and counts must be at least 1
    @Test public void r15_negativeSurgeonFeeIsRejected()        { assertRule("R15", () -> new Operation("O", "x", -1, 0)); }
    @Test public void r15_negativePricePerDoseIsRejected()      { assertRule("R15", () -> new Vaccination("V", "x", -5, 1)); }
    @Test public void r15_zeroSessionsAreRejected()             { assertRule("R15", () -> new Consultation("C", "x", 100, 0)); }
    @Test public void r15_negativeMedicineQuantityIsRejected()  { assertRule("R15", () -> new MedicineItem("M", "x", 5, -2, "Ibuprofen")); }
    @Test public void r15_zeroPriceIsAcceptedAsAFreeItem()      { assertEquals(0.0, new Vaccination("V", "Free jab", 0, 1).cost(), 0.001); }

    private static void policy(int pct) {
        new InsurancePolicy("P", new Insurer("I"), pct, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
    }

    static void assertRule(String id, Runnable action) {
        try {
            action.run();
            fail("Expected rule " + id + " to be violated");
        } catch (RuleViolationException e) {
            assertEquals(id, e.getRuleId());
        }
    }
}
