package ru.agropayback.domain.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.HashSet;

public record CostCalculationInput(
        Workload annualWorkload,
        List<AssetCostInput> assets,
        BigDecimal fuelLitersPerHour,
        BigDecimal fuelPricePerLiter,
        BigDecimal operatorCostPerHour,
        BigDecimal oilCostPerHour,
        BigDecimal otherCashCostsPerHour,
        Double processedHectares
) {

    public CostCalculationInput {
        Objects.requireNonNull(annualWorkload, "annualWorkload");

        assets = List.copyOf(
                Objects.requireNonNull(assets, "assets")
        );

        if (assets.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one asset is required"
            );
        }

        Set<String> assetIds = new HashSet<>();

        for (AssetCostInput asset : assets) {
            if (!assetIds.add(asset.assetId())) {
                throw new IllegalArgumentException(
                        "Duplicate asset: " + asset.assetId()
                );
            }
        }

        requireNonNegative(fuelLitersPerHour, "fuelLitersPerHour");
        requireNonNegative(fuelPricePerLiter, "fuelPricePerLiter");
        requireNonNegative(operatorCostPerHour, "operatorCostPerHour");
        requireNonNegative(oilCostPerHour, "oilCostPerHour");
        requireNonNegative(
                otherCashCostsPerHour,
                "otherCashCostsPerHour"
        );

        if (processedHectares != null) {
            if (!Double.isFinite(processedHectares)
                    || processedHectares < 0) {
                throw new IllegalArgumentException(
                        "Processed hectares cannot be negative"
                );
            }
        }

        if ((annualWorkload instanceof Workload.Area
                || annualWorkload instanceof HarvestWorkload)
                && processedHectares != null) {

            throw new IllegalArgumentException(
                    "Area is already specified in workload"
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