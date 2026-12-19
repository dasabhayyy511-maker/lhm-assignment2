package lhm.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** A registered client. Owns a MedicalHistory (composition) and holds insurance policies. */
public class Client extends Person {
    private final MedicalHistory history = new MedicalHistory();
    private final List<InsurancePolicy> policies = new ArrayList<>();
    private final List<Appointment> appointments = new ArrayList<>();
    private final List<TreatmentCourse> courses = new ArrayList<>();
    private Channel preferredChannel = Channel.EMAIL;

    public Client(String id, String name, String email, String phone) {
        super(id, name, email, phone);
    }

    @Override public String role() { return "Client"; }

    public MedicalHistory getHistory()           { return history; }
    public Channel getPreferredChannel()         { return preferredChannel; }
    public void setPreferredChannel(Channel c)   { this.preferredChannel = c; }

    public void addPolicy(InsurancePolicy p)     { policies.add(p); }
    public void addAppointment(Appointment a)    { appointments.add(a); }
    public void addCourse(TreatmentCourse c)     { courses.add(c); }

    public List<InsurancePolicy> getPolicies()     { return Collections.unmodifiableList(policies); }
    public List<Appointment> getAppointments()     { return Collections.unmodifiableList(appointments); }
    public List<TreatmentCourse> getCourses()      { return Collections.unmodifiableList(courses); }

    /** First policy that is valid on the given date, if any. */
    public Optional<InsurancePolicy> validPolicyOn(LocalDate date) {
        return policies.stream().filter(p -> p.isValidOn(date)).findFirst();
    }
}
