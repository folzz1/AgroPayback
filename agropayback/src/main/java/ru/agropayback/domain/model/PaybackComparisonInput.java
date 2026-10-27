package ru.agropayback.domain.model;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

/** The baseline cash expenses are total baseline expenses.
 * After-other excludes machine costs that AnnualCostCalculator computes. */
public record PaybackComparisonInput(
        List<String> purchasedAssetIds,
        BigDecimal additionalInitialExpenses,
        BigDecimal baselineAnnualRevenue,
        BigDecimal baselineAnnualCashExpenses,
        BigDecimal afterAnnualRevenue,
        BigDecimal afterOtherAnnualCashExpenses,
        int chartHorizonYears
) {
    public PaybackComparisonInput {
        purchasedAssetIds = List.copyOf(Objects.requireNonNull(purchasedAssetIds));
        if (purchasedAssetIds.stream().anyMatch(s -> s == null || s.isBlank()))
            throw new IllegalArgumentException("Invalid purchased asset ID");
        if (new HashSet<>(purchasedAssetIds).size() != purchasedAssetIds.size())
            throw new IllegalArgumentException("Duplicate purchased asset ID");
        nonNegative(additionalInitialExpenses, "additionalInitialExpenses");
        nonNegative(baselineAnnualRevenue, "baselineAnnualRevenue");
        nonNegative(baselineAnnualCashExpenses, "baselineAnnualCashExpenses");
        nonNegative(afterAnnualRevenue, "afterAnnualRevenue");
        nonNegative(afterOtherAnnualCashExpenses, "afterOtherAnnualCashExpenses");
        if (chartHorizonYears < 1 || chartHorizonYears > 50)
            throw new IllegalArgumentException("Chart horizon must be between 1 and 50 years");
    }
    private static void nonNegative(BigDecimal value, String name) {
        Objects.requireNonNull(value, name);
        if (value.signum() < 0)
            throw new IllegalArgumentException(name + " cannot be negative");
    }
}
