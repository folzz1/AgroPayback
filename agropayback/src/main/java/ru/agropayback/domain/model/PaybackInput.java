package ru.agropayback.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

public record PaybackInput(
        BigDecimal investment,
        BigDecimal additionalAnnualRevenue,
        BigDecimal annualCostSavings,
        BigDecimal additionalAnnualCashExpenses,
        int chartHorizonYears
) {

    public PaybackInput {
        requireNonNegative(investment, "investment");
        requireNonNegative(
                additionalAnnualRevenue,
                "additionalAnnualRevenue"
        );
        requireNonNegative(
                annualCostSavings,
                "annualCostSavings"
        );
        requireNonNegative(
                additionalAnnualCashExpenses,
                "additionalAnnualCashExpenses"
        );

        if (investment.signum() == 0) {
            throw new IllegalArgumentException(
                    "Investment must be positive"
            );
        }

        if (chartHorizonYears < 1 || chartHorizonYears > 50) {
            throw new IllegalArgumentException(
                    "Chart horizon must be between 1 and 50 years"
            );
        }
    }

    private static void requireNonNegative(
            BigDecimal value,
            String name
    ) {
        Objects.requireNonNull(value, name);

        if (value.signum() < 0) {
            throw new IllegalArgumentException(
                    name + " cannot be negative"
            );
        }
    }
}