package lhm.model;

/** Abstract superclass of everyone the system knows about (Client, Practitioner). */
public abstract class Person {
    private final String id;
    private String name;
    private String email;
    private String phone;

    protected Person(String id, String name, String email, String phone) {
        // R13 (invariant): name must not be blank
        if (name == null || name.trim().isEmpty())
            throw new RuleViolationException("R13", "Name must not be blank");
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public String getId()    { return id; }
    public String getName()  { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }

    public void setName(String name)   { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }

    /** Each subclass states its own role (polymorphism). */
    public abstract String role();

    @Override
    public String toString() { return role() + " " + id + " (" + name + ")"; }
}
