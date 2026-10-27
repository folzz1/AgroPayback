package ru.agropayback.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/** One physical unit. catalogEquipmentId is optional; assetId is never a catalog ID. */
public record AssetCostInput(
        String assetId,
        BigDecimal purchasePrice,
        BigDecimal residualValue,
        int usefulLifeYears,
        BigDecimal annualFixedCashExpenses,
        double annualWorkingHours,
        Long catalogEquipmentId
) {
    // Preserve compatibility with existing callers.
    public AssetCostInput(String assetId, BigDecimal purchasePrice,
            BigDecimal residualValue, int usefulLifeYears,
            BigDecimal annualFixedCashExpenses, double annualWorkingHours) {
        this(assetId, purchasePrice, residualValue, usefulLifeYears,
                annualFixedCashExpenses, annualWorkingHours, null);
    }

    public AssetCostInput {
        if (assetId == null || assetId.isBlank())
            throw new IllegalArgumentException("Asset ID is required");
        nonNegative(purchasePrice, "purchasePrice");
        nonNegative(residualValue, "residualValue");
        nonNegative(annualFixedCashExpenses, "annualFixedCashExpenses");
        if (residualValue.compareTo(purchasePrice) > 0)
            throw new IllegalArgumentException("Residual value cannot exceed purchase price");
        if (usefulLifeYears <= 0)
            throw new IllegalArgumentException("Useful life must be positive");
        if (!Double.isFinite(annualWorkingHours) || annualWorkingHours <= 0)
            throw new IllegalArgumentException("Annual working hours must be positive");
        if (catalogEquipmentId != null && catalogEquipmentId <= 0)
            throw new IllegalArgumentException("catalogEquipmentId must be positive");
    }

    private static void nonNegative(BigDecimal value, String field) {
        Objects.requireNonNull(value, field);
        if (value.signum() < 0)
            throw new IllegalArgumentException(field + " must not be negative");
    }
}
