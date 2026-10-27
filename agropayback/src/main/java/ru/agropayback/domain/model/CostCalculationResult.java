package ru.agropayback.domain.model;

import java.math.BigDecimal;
import java.util.List;

public record CostCalculationResult(
        double annualHours,
        BigDecimal variableCashCosts,
        BigDecimal allocatedFixedCashCosts,
        BigDecimal allocatedDepreciation,
        BigDecimal totalCashCosts,
        BigDecimal fullCost,
        BigDecimal costPerHour,
        BigDecimal costPerHectare,
        BigDecimal costPerUnit,
        String unit,
        List<String> warnings
) {
    public CostCalculationResult {
        warnings = List.copyOf(warnings);
    }
    public CostCalculationResult(double annualHours, BigDecimal variableCashCosts,
            BigDecimal allocatedFixedCashCosts, BigDecimal allocatedDepreciation,
            BigDecimal totalCashCosts, BigDecimal fullCost, BigDecimal costPerHour,
            BigDecimal costPerHectare, List<String> warnings) {
        this(annualHours, variableCashCosts, allocatedFixedCashCosts,
                allocatedDepreciation, totalCashCosts, fullCost,
                costPerHour, costPerHectare, costPerHectare,
                costPerHectare == null ? null : "ha", warnings);
    }
}
