package lhm.model;

import java.time.LocalDate;

/** An estimate of what a course costs and who pays. Immutable once created. */
public class CostEstimate {
    private final LocalDate date;
    private final double total;
    private final double insurerPays;

    public CostEstimate(LocalDate date, double total, double insurerPays) {
        // R2 (invariant): 0 <= insurerPays <= total
        if (insurerPays < 0 || insurerPays > total)
            throw new RuleViolationException("R2", "Insurer share must be between 0 and the total");
        this.date = date;
        this.total = total;
        this.insurerPays = insurerPays;
    }

    public LocalDate getDate()    { return date; }
    public double getTotal()      { return total; }
    public double getInsurerPays(){ return insurerPays; }
    public double getClientPays() { return total - insurerPays; }
}
