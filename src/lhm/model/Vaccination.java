package lhm.model;

/** A vaccination: price per dose times number of doses. */
public class Vaccination extends TreatmentItem {
    private final double pricePerDose;
    private final int doses;

    public Vaccination(String code, String name, double pricePerDose, int doses) {
        super(code, name);
        this.pricePerDose = nonNegative(pricePerDose, "Price per dose");
        this.doses = atLeastOne(doses, "Number of doses");
    }

    @Override public double cost()                 { return pricePerDose * doses; }
    @Override public Specialty requiredSpecialty() { return Specialty.GENERAL; }
}
