package lhm.model;

import java.util.HashSet;
import java.util.Set;

/** An insurance company. It can confirm whether a policy number is genuine. */
public class Insurer {
    private final String name;
    private final Set<String> knownPolicyNumbers = new HashSet<>();

    public Insurer(String name) { this.name = name; }

    public String getName() { return name; }

    public void registerPolicyNumber(String number) { knownPolicyNumbers.add(number); }

    /** Stand-in for the external insurer check (the ILegacyGateway in the component model). */
    public boolean confirms(String policyNumber) { return knownPolicyNumbers.contains(policyNumber); }
}
