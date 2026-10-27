package ru.agropayback.presentation.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public record CalculationRequest(
        @NotEmpty List<@NotNull @Valid AssetRequest> assets,
        @NotEmpty List<@NotNull @Valid OperationRequest> operations,
        @Valid PaybackRequest payback,
        @Valid ComparisonRequest comparison
) {
    public record AssetRequest(
            @NotBlank String assetId,
            @NotNull BigDecimal purchasePrice,
            @NotNull BigDecimal residualValue,
            @NotNull Integer usefulLifeYears,
            @NotNull BigDecimal annualFixedCashExpenses,
            @NotNull Double annualWorkingHours,
            Long catalogEquipmentId
    ) {}
    public record OperationRequest(
            @NotBlank String operationId,
            @NotBlank String operationCode,
            @NotEmpty List<@NotBlank String> assetIds,
            @NotNull @Valid WorkloadRequest workload,
            @NotNull BigDecimal fuelLitersPerHour,
            @NotNull BigDecimal fuelPricePerLiter,
            @NotNull BigDecimal operatorCostPerHour,
            @NotNull BigDecimal oilCostPerHour,
            @NotNull BigDecimal otherCashCostsPerHour,
            Double processedHectares,
            String cropCode,
            @Valid CalendarRequest calendar
    ) {}
    public record CalendarRequest(
            @NotBlank String periodCode,
            @NotNull Integer workingDays,
            @NotNull Double hoursPerDay
    ) {}
    public record WorkloadRequest(
            @NotBlank String method,
            @Valid AreaRequest area,
            @Valid MassRequest mass,
            @Valid TripsRequest trips,
            @Valid HoursRequest hours,
            @Valid GrainHarvestRequest grain,
            @Valid ForageHarvestRequest forage,
            @Valid RowHarvestRequest row
    ) {}
    public record AreaRequest(
            @NotNull Double hectares, Double workingWidthMeters,
            Double speedKmHour, Double shiftCoefficient,
            Double measuredHaHour
    ) {}
    public record MassRequest(@NotNull Double tonnes,
            @NotNull Double shiftTonnesPerHour) {}
    public record TripsRequest(@NotNull Integer count,
            @NotNull Double distanceKmPerTrip,
            @NotNull Double speedKmHour,
            @NotNull Double extraHoursPerTrip) {}
    public record HoursRequest(@NotNull Double plannedHours) {}
    public record GrainHarvestRequest(
            @NotNull Double hectares, @NotNull Double workingWidthMeters,
            @NotNull Double speedKmHour, Double shiftCoefficient,
            Double grainYieldTonnesPerHectare, Double nonGrainToGrainRatio,
            Double permittedTotalFlowKgPerSecond) {}
    public record ForageHarvestRequest(
            @NotNull Double hectares, @NotNull Double workingWidthMeters,
            @NotNull Double speedKmHour, Double shiftCoefficient,
            Double greenMassYieldTonnesPerHectare,
            Double permittedMassTonnesPerHour) {}
    public record RowHarvestRequest(
            @NotNull Double hectares, @NotNull Integer rowCount,
            @NotNull Double rowSpacingMeters, @NotNull Double speedKmHour,
            Double shiftCoefficient, Double cropYieldTonnesPerHectare,
            Double permittedMassTonnesPerHour) {}
    public record PaybackRequest(
            @NotNull BigDecimal investment,
            @NotNull BigDecimal additionalAnnualRevenue,
            @NotNull BigDecimal annualCostSavings,
            @NotNull BigDecimal additionalAnnualCashExpenses,
            @NotNull Integer chartHorizonYears) {}
    public record ComparisonRequest(
            @NotNull List<String> purchasedAssetIds,
            @NotNull BigDecimal additionalInitialExpenses,
            @NotNull BigDecimal baselineAnnualRevenue,
            @NotNull BigDecimal baselineAnnualCashExpenses,
            @NotNull BigDecimal afterAnnualRevenue,
            @NotNull BigDecimal afterOtherAnnualCashExpenses,
            @NotNull Integer chartHorizonYears) {}
}
