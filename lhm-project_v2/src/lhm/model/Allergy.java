package lhm.model;

/** A substance a client is allergic to. */
public class Allergy {
    private final String substance;

    public Allergy(String substance) { this.substance = substance; }

    public String getSubstance() { return substance; }

    public boolean matches(String ingredient) {
        return substance.equalsIgnoreCase(ingredient);
    }
}
