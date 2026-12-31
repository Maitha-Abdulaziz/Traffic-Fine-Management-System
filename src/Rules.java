import java.math.*;

public class Rules {
    // Keep the decision and all intermediate values in one immutable result.
    record Result(int extra, int total, int percent, BigDecimal adjustment,
                  BigDecimal amount, String status, String advice) {}

    static Result assess(int count, int base, BigDecimal fine) {
        if (count < 0 || base < 0 || fine.signum() < 0)
            throw new IllegalArgumentException("Negative input");
        int extra;
        if (count == 0) extra = 0;
        else if (count <= 2) extra = 1;
        else if (count <= 4) extra = 2;
        else extra = 3;
        int total = Math.addExact(base, extra);

        // One branch selects all three outputs to avoid inconsistent bands.
        int percent;
        String status, advice;
        if (total <= 2) {
            percent = 0;
            status = "Safe";
            advice = "No Further Action Required";
        } else if (total <= 5) {
            percent = 10;
            status = "Caution";
            advice = "Mandatory Meeting for one hour counselling";
        } else if (total <= 8) {
            percent = 20;
            status = "High Risk";
            advice = "Mandatory Road Safety Training Recommended";
        } else {
            percent = 30;
            status = "Critical";
            advice = "Refer for Legal Review (One-Day Jail Detention)";
        }
        // Round only the surcharge to the nearest 0.001 OMR.
        BigDecimal adjustment = fine.multiply(BigDecimal.valueOf(percent))
                .movePointLeft(2).setScale(3, RoundingMode.HALF_UP);
        return new Result(extra, total, percent, adjustment,
                fine.add(adjustment), status, advice);
    }
}
