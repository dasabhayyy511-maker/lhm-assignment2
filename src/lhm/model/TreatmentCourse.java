package lhm.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A treatment course. It owns its items, estimates and assignments (composition),
 * so they are created and destroyed with it.
 */
public class TreatmentCourse {
    private final String id;
    private final Client client;
    private final Appointment appointment;
    private final List<TreatmentItem> items = new ArrayList<>();
    private final List<CostEstimate> estimates = new ArrayList<>();
    private final List<CourseAssignment> assignments = new ArrayList<>();
    private CourseStatus status = CourseStatus.PLANNED;
    private boolean clientAgreed = false;
    private LocalDate startDate;

    public TreatmentCourse(String id, Client client, Appointment appointment) {
        this.id = id;
        this.client = client;
        this.appointment = appointment;
    }

    public String getId()               { return id; }
    public Client getClient()           { return client; }
    public Appointment getAppointment() { return appointment; }
    public CourseStatus getStatus()     { return status; }
    public boolean isClientAgreed()     { return clientAgreed; }
    public LocalDate getStartDate()     { return startDate; }

    public List<TreatmentItem> getItems()            { return Collections.unmodifiableList(items); }
    public List<CostEstimate> getEstimates()         { return Collections.unmodifiableList(estimates); }
    public List<CourseAssignment> getAssignments()   { return Collections.unmodifiableList(assignments); }

    public void addItem(TreatmentItem item)          { items.add(item); }
    public boolean removeItem(String code)           { return items.removeIf(i -> i.getCode().equals(code)); }
    public void addAssignment(CourseAssignment a)    { assignments.add(a); }
    public void addEstimate(CostEstimate e)          { estimates.add(e); }
    public void recordAgreement()                    { clientAgreed = true; }

    public CostEstimate latestEstimate() {
        return estimates.isEmpty() ? null : estimates.get(estimates.size() - 1);
    }

    public double totalCost() {
        double sum = 0;
        for (TreatmentItem i : items) sum += i.cost();
        return sum;
    }

    /** Moves the course to ACTIVE. The checks that allow this are made by LHMSystem. */
    public void start(LocalDate date) {
        this.status = CourseStatus.ACTIVE;
        this.startDate = date;
    }
}
