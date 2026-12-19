package lhm.model;

/** A medicine: unit price times quantity. It can conflict with a client's allergy. */
public class MedicineItem extends TreatmentItem {
    private final double unitPrice;
    private final int quantity;
    private final String activeIngredient;

    public MedicineItem(String code, String name, double unitPrice, int quantity, String activeIngredient) {
        super(code, name);
        this.unitPrice = nonNegative(unitPrice, "Unit price");
        this.quantity = atLeastOne(quantity, "Quantity");
        this.activeIngredient = activeIngredient;
    }

    public String getActiveIngredient() { return activeIngredient; }

    @Override public double cost()                 { return unitPrice * quantity; }
    @Override public Specialty requiredSpecialty() { return Specialty.GENERAL; }

    /** Overrides the default: a medicine conflicts if its ingredient matches the allergy. */
    @Override public boolean conflictsWith(Allergy allergy) { return allergy.matches(activeIngredient); }
}
