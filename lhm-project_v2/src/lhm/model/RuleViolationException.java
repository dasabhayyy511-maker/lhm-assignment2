package lhm.model;

/**
 * Thrown when a business rule (an OCL invariant, pre-condition or post-condition) is broken.
 * The rule id (for example "R8") links the failure back to the OCL list in the report.
 */
public class RuleViolationException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final String ruleId;

    public RuleViolationException(String ruleId, String message) {
        super("[" + ruleId + "] " + message);
        this.ruleId = ruleId;
    }

    public String getRuleId() { return ruleId; }
}
