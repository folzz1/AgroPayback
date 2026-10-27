package ru.agropayback.domain.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public record AnnualCalculationResult(
        List<AnnualOperationResult> operations,
        Map<String, Double> annualHoursByAsset,
        double totalOperationHours,
        BigDecimal variableCashCosts,
        BigDecimal allocatedFixedCashCosts,
        BigDecimal allocatedDepreciation,
        BigDecimal totalCashCosts,
        BigDecimal fullCost,
        BigDecimal totalAnnualFixedCashCosts,
        BigDecimal totalAnnualDepreciation,
        BigDecimal unallocatedFixedCashCosts,
        BigDecimal unallocatedDepreciation,
        BigDecimal fullAnnualCashCosts,
        BigDecimal fullAnnualCost,
        PaybackResult paybackResult,
        List<String> warnings
) {
    public AnnualCalculationResult {
        operations = List.copyOf(Objects.requireNonNull(operations));
        annualHoursByAsset = Map.copyOf(Objects.requireNonNull(annualHoursByAsset));
        warnings = List.copyOf(Objects.requireNonNull(warnings));
    }
}
