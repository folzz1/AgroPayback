package ru.agropayback.domain.model;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

public record AnnualOperationInput(
        String operationId,
        String operationCode,
        Workload annualWorkload,
        List<String> assetIds,
        BigDecimal fuelLitersPerHour,
        BigDecimal fuelPricePerLiter,
        BigDecimal operatorCostPerHour,
        BigDecimal oilCostPerHour,
        BigDecimal otherCashCostsPerHour,
        Double processedHectares,
        String cropCode,
        OperationCalendar calendar
) {
    // Compatibility with the original 10-field input.
    public AnnualOperationInput(String operationId, String operationCode,
            Workload annualWorkload, List<String> assetIds,
            BigDecimal fuelLitersPerHour, BigDecimal fuelPricePerLiter,
            BigDecimal operatorCostPerHour, BigDecimal oilCostPerHour,
            BigDecimal otherCashCostsPerHour, Double processedHectares) {
        this(operationId, operationCode, annualWorkload, assetIds,
                fuelLitersPerHour, fuelPricePerLiter, operatorCostPerHour,
                oilCostPerHour, otherCashCostsPerHour, processedHectares, null, null);
    }

    public AnnualOperationInput {
        if (operationId == null || operationId.isBlank())
            throw new IllegalArgumentException("Operation ID is required");
        if (operationCode == null || operationCode.isBlank())
            throw new IllegalArgumentException("Operation code is required");
        Objects.requireNonNull(annualWorkload, "annualWorkload");
        assetIds = List.copyOf(Objects.requireNonNull(assetIds, "assetIds"));
        if (assetIds.isEmpty() || assetIds.stream().anyMatch(String::isBlank))
            throw new IllegalArgumentException("Operation must use nonempty asset IDs");
        if (new HashSet<>(assetIds).size() != assetIds.size())
            throw new IllegalArgumentException("Duplicate asset in operation: " + operationId);
        if (cropCode != null && cropCode.isBlank())
            throw new IllegalArgumentException("cropCode must not be blank");
    }
}
