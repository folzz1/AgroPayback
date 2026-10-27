package ru.agropayback.domain.model;

import java.util.List;
import java.util.Objects;

public record AnnualCalculationInput(
        List<AssetCostInput> assets,
        List<AnnualOperationInput> operations,
        PaybackInput paybackInput,
        PaybackComparisonInput comparisonInput
) {
    public AnnualCalculationInput(List<AssetCostInput> assets,
            List<AnnualOperationInput> operations, PaybackInput paybackInput) {
        this(assets, operations, paybackInput, null);
    }
    public AnnualCalculationInput {
        assets = List.copyOf(Objects.requireNonNull(assets, "assets"));
        operations = List.copyOf(Objects.requireNonNull(operations, "operations"));
        if (assets.isEmpty() || operations.isEmpty())
            throw new IllegalArgumentException("Assets and operations are required");
        if (paybackInput != null && comparisonInput != null)
            throw new IllegalArgumentException("Choose manual payback or scenario comparison, not both");
    }
}
