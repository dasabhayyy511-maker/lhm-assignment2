package lhm.model;

/** Links one practitioner to one course (an association class in the class diagram). */
public class CourseAssignment {
    private final Practitioner practitioner;
    private final String duty;

    public CourseAssignment(Practitioner practitioner, String duty) {
        this.practitioner = practitioner;
        this.duty = duty;
    }

    public Practitioner getPractitioner() { return practitioner; }
    public String getDuty()               { return duty; }
}
