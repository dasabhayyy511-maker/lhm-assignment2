package lhm.model;

import java.time.LocalDate;

/** A client's insurance policy with one insurer. */
public class InsurancePolicy {
    private final String policyNumber;
    private final Insurer insurer;
    private final int coveragePercent;   // 0..100
    private final LocalDate validFrom;
    private final LocalDate validTo;

    public InsurancePolicy(String policyNumber, Insurer insurer, int coveragePercent,
                           LocalDate validFrom, LocalDate validTo) {
        // R1 (invariant): coveragePercent between 0 and 100
        if (coveragePercent < 0 || coveragePercent > 100)
            throw new RuleViolationException("R1", "Coverage must be between 0 and 100 percent");
        this.policyNumber = policyNumber;
        this.insurer = insurer;
        this.coveragePercent = coveragePercent;
        this.validFrom = validFrom;
        this.validTo = validTo;
    }

    public String getPolicyNumber()  { return policyNumber; }
    public Insurer getInsurer()      { return insurer; }
    public int getCoveragePercent()  { return coveragePercent; }
    public LocalDate getValidFrom()  { return validFrom; }
    public LocalDate getValidTo()    { return validTo; }

    public boolean isValidOn(LocalDate date) {
        return !date.isBefore(validFrom) && !date.isAfter(validTo);
    }
}
