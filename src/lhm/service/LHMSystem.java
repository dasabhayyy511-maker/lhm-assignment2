package lhm.service;

import lhm.model.*;
import lhm.notify.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The System class from the A1 class diagram. It aggregates clients, practitioners,
 * appointments and courses, and offers the operations used by the
 * "Start Treatment Course" use case.
 */
public class LHMSystem {
    private final List<Client> clients = new ArrayList<>();
    private final List<Practitioner> practitioners = new ArrayList<>();
    private final List<Appointment> appointments = new ArrayList<>();
    private final List<TreatmentCourse> courses = new ArrayList<>();

    private final EmailSender emailSender = new EmailSender();
    private final SMSSender smsSender = new SMSSender();
    private final PortalSender portalSender = new PortalSender();

    private int nextClient = 1, nextAppointment = 1, nextCourse = 1;

    // ---------- set-up and look-up ----------

    public Client registerClient(String name, String email, String phone) {
        Client c = new Client("C" + nextClient++, name, email, phone);
        clients.add(c);
        return c;
    }

    public void addPractitioner(Practitioner p) { practitioners.add(p); }

    public Client findClient(String id) {
        return clients.stream().filter(c -> c.getId().equals(id)).findFirst()
                .orElseThrow(() -> new RuleViolationException("LOOKUP", "Unknown client " + id));
    }

    public Practitioner findPractitioner(String id) {
        return practitioners.stream().filter(p -> p.getId().equals(id)).findFirst()
                .orElseThrow(() -> new RuleViolationException("LOOKUP", "Unknown practitioner " + id));
    }

    public TreatmentCourse findCourse(String id) {
        return courses.stream().filter(c -> c.getId().equals(id)).findFirst()
                .orElseThrow(() -> new RuleViolationException("LOOKUP", "Unknown course " + id));
    }

    public List<TreatmentCourse> listTreatmentCourses() { return Collections.unmodifiableList(courses); }

    public MedicalHistory retrieveMedicalHistory(String clientId) { return findClient(clientId).getHistory(); }

    // ---------- appointment and planning ----------

    public Appointment requestAppointment(String clientId, LocalDateTime when, boolean online) {
        Client c = findClient(clientId);
        String id = "A" + nextAppointment++;
        Appointment a = online ? new OnlineAppointment(id, c, when) : new WalkInAppointment(id, c, when);
        appointments.add(a);
        c.addAppointment(a);
        return a;
    }

    /** Creates a PLANNED course for a booked appointment that has no course yet. */
    public TreatmentCourse planTreatmentCourse(Appointment appointment) {
        BusinessRules.requireNonNull(appointment, "appointment");      // R14
        BusinessRules.checkPlanPre(appointment);                       // R3, R4
        TreatmentCourse course = new TreatmentCourse("T" + nextCourse++, appointment.getClient(), appointment);
        appointment.setCourse(course);
        appointment.setStatus(Appointment.Status.ATTENDED);
        appointment.getClient().addCourse(course);
        courses.add(course);
        BusinessRules.checkPlanPost(course, appointment);              // P1
        return course;
    }

    public void allocatePractitioner(String courseId, String practitionerId, String duty) {
        TreatmentCourse course = findCourse(courseId);
        course.addAssignment(new CourseAssignment(findPractitioner(practitionerId), duty));
    }

    public void addTreatmentItem(String courseId, TreatmentItem item) {
        BusinessRules.requireNonNull(item, "item");                    // R14
        TreatmentCourse course = findCourse(courseId);
        BusinessRules.checkAddItemPre(course, item);                   // R5, R6
        course.addItem(item);
        BusinessRules.checkAddItemPost(course, item);                  // P5
    }

    public boolean removeTreatmentItem(String courseId, String itemCode) {
        TreatmentCourse course = findCourse(courseId);
        BusinessRules.checkEditItemsPre(course);                       // R5
        return course.removeItem(itemCode);
    }

    /** True when the item is safe for this client (rule R6). */
    public boolean checkAllergies(Client client, TreatmentItem item) {
        return BusinessRules.isSafe(client, item);
    }

    public boolean verifyInsurance(InsurancePolicy policy, LocalDate on) {
        return policy.isValidOn(on) && policy.getInsurer().confirms(policy.getPolicyNumber());
    }

    public CostEstimate estimateCost(String courseId, LocalDate on) {
        BusinessRules.requireNonNull(on, "date");                      // R14
        TreatmentCourse course = findCourse(courseId);
        double total = course.totalCost();
        double insurerPays = 0;
        var policy = course.getClient().validPolicyOn(on);
        if (policy.isPresent() && verifyInsurance(policy.get(), on))
            insurerPays = total * policy.get().getCoveragePercent() / 100.0;
        CostEstimate e = new CostEstimate(on, total, insurerPays);
        course.addEstimate(e);
        BusinessRules.checkEstimatePost(course, e);                    // P4
        return e;
    }

    public void recordClientAgreement(String courseId) { findCourse(courseId).recordAgreement(); }

    // ---------- the use case ----------

    /** Main operation of the use case: start a planned course once everything is in place. */
    public void startTreatmentCourse(String courseId, LocalDate on) {
        BusinessRules.requireNonNull(on, "date");                      // R14
        TreatmentCourse course = findCourse(courseId);

        BusinessRules.checkStartPre(course);                           // R7 to R12
        int before = senderFor(course.getClient().getPreferredChannel()).getOutbox().size();

        course.start(on);
        sendNotification(course, false);

        int after = senderFor(course.getClient().getPreferredChannel()).getOutbox().size();
        BusinessRules.checkStartPost(course, on, before, after);       // P2, P3, invariants
    }

    /** Builds the right Notification and wires it to the client's preferred sender. */
    public void sendNotification(TreatmentCourse course, boolean reminder) {
        NotificationSender sender = senderFor(course.getClient().getPreferredChannel());
        Notification n = reminder ? new ReminderNotification(course, sender)
                                  : new TreatmentNotification(course, sender);
        n.deliver();
    }

    public AbstractSender senderFor(Channel channel) {
        switch (channel) {
            case SMS:    return smsSender;
            case PORTAL: return portalSender;
            default:     return emailSender;
        }
    }
}
