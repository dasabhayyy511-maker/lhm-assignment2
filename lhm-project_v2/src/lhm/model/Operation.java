package lhm.model;

/** A surgical operation: surgeon's fee plus a theatre fee. */
public class Operation extends TreatmentItem {
    private final double surgeonFee;
    private final double theatreFee;

    public Operation(String code, String name, double surgeonFee, double theatreFee) {
        super(code, name);
        this.surgeonFee = nonNegative(surgeonFee, "Surgeon fee");
        this.theatreFee = nonNegative(theatreFee, "Theatre fee");
    }

    @Override public double cost()                   { return surgeonFee + theatreFee; }
    @Override public Specialty requiredSpecialty()   { return Specialty.SURGERY; }
}
