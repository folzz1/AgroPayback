package ru.agropayback.domain.model;

import java.util.List;
import java.util.Objects;

public record AnnualOperationResult(
        String operationId,
        String operationCode,
        List<String> assetIds,
        CostCalculationResult costResult
) {

    public AnnualOperationResult {
        assetIds = List.copyOf(assetIds);
        Objects.requireNonNull(costResult, "costResult");
    }
}