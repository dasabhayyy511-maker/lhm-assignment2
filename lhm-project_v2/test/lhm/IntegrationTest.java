package lhm;

import lhm.model.*;
import lhm.notify.*;
import lhm.service.LHMSystem;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.*;

/** Integration tests: the whole use case across LHMSystem, the model and the Bridge senders. */
public class IntegrationTest {
    private SeedData seed;
    private LHMSystem lhm;

    @Before public void setUp() { seed = new SeedData(); lhm = seed.lhm; }

    @Test public void fullUseCaseForInsuredClientNotifiesBySms() {
        Appointment a = lhm.requestAppointment("C1", LocalDateTime.of(2026, 12, 1, 10, 0), false);
        TreatmentCourse t = lhm.planTreatmentCourse(a);
        lhm.allocatePractitioner(t.getId(), "P1", "Lead surgeon");
        lhm.allocatePractitioner(t.getId(), "P2", "Consultant");
        lhm.addTreatmentItem(t.getId(), SeedData.knee());
        lhm.addTreatmentItem(t.getId(), SeedData.followUp());
        CostEstimate e = lhm.estimateCost(t.getId(), SeedData.TODAY);
        lhm.recordClientAgreement(t.getId());
        lhm.startTreatmentCourse(t.getId(), SeedData.TODAY);

        assertEquals(2740.0, e.getTotal(), 0.001);
        assertEquals(2192.0, e.getInsurerPays(), 0.001);
        assertEquals(548.0, e.getClientPays(), 0.001);
        assertEquals(CourseStatus.ACTIVE, t.getStatus());
        assertEquals(1, lhm.listTreatmentCourses().size());
        assertEquals(1, lhm.senderFor(Channel.SMS).getOutbox().size());
        assertTrue(lhm.senderFor(Channel.SMS).getOutbox().get(0).contains("0711111111"));
        assertTrue(lhm.senderFor(Channel.SMS).getOutbox().get(0).contains("548.00"));
        assertTrue(lhm.senderFor(Channel.EMAIL).getOutbox().isEmpty());
        assertTrue(lhm.senderFor(Channel.PORTAL).getOutbox().isEmpty());
    }

    @Test public void bridgeSendsEachClientThroughTheirOwnChannelOnly() {
        for (Client c : new Client[] { seed.sara, seed.omar, seed.lina })
            lhm.startTreatmentCourse(seed.readyCourse(c).getId(), SeedData.TODAY);

        assertEquals(1, lhm.senderFor(Channel.SMS).getOutbox().size());
        assertEquals(1, lhm.senderFor(Channel.EMAIL).getOutbox().size());
        assertEquals(1, lhm.senderFor(Channel.PORTAL).getOutbox().size());
        assertTrue(lhm.senderFor(Channel.EMAIL).getOutbox().get(0).contains("omar@example.com"));
        assertTrue(lhm.senderFor(Channel.PORTAL).getOutbox().get(0).contains("C3"));
    }

    @Test public void sameMessageTypeWorksOnAnySenderAndReminderUsesAppointmentText() {
        TreatmentCourse t = seed.readyCourse(seed.omar);
        new ReminderNotification(t, new EmailSender()).deliver();           // new sender, same abstraction
        PortalSender p = new PortalSender();
        new ReminderNotification(t, p).deliver();
        assertTrue(p.getOutbox().get(0).contains("Walk-in appointment"));
        assertEquals("Portal", new TreatmentNotification(t, p).channelName());
    }

    @Test public void removingAnItemAfterEstimateForcesANewEstimateBeforeStart() {
        TreatmentCourse t = seed.readyCourse(seed.omar);
        assertTrue(lhm.removeTreatmentItem(t.getId(), "VA1"));
        try { lhm.startTreatmentCourse(t.getId(), SeedData.TODAY); fail("R11 expected"); }
        catch (RuleViolationException e) { assertEquals("R11", e.getRuleId()); }
        lhm.estimateCost(t.getId(), SeedData.TODAY);
        lhm.startTreatmentCourse(t.getId(), SeedData.TODAY);
        assertEquals(CourseStatus.ACTIVE, t.getStatus());
    }

    @Test public void clientCanHaveSeveralCoursesFromSeveralAppointments() {
        TreatmentCourse t1 = seed.readyCourse(seed.omar);
        TreatmentCourse t2 = seed.readyCourse(seed.omar);
        lhm.startTreatmentCourse(t1.getId(), SeedData.TODAY);
        assertEquals(2, seed.omar.getCourses().size());
        assertEquals(CourseStatus.PLANNED, t2.getStatus());
    }

    @Test public void medicalHistoryIsRetrievableFromTheSystem() {
        assertEquals(1, lhm.retrieveMedicalHistory("C1").getAllergies().size());
    }
}
