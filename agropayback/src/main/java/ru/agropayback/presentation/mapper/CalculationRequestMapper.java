package ru.agropayback.presentation.mapper;

import org.springframework.stereotype.Component;
import ru.agropayback.domain.model.*;
import ru.agropayback.presentation.dto.request.CalculationRequest;
import ru.agropayback.presentation.dto.request.CalculationRequest.*;

import java.util.List;
import java.util.Locale;

@Component
public class CalculationRequestMapper {
    public AnnualCalculationInput toDomain(CalculationRequest req) {
        List<AssetCostInput> assets = req.assets().stream().map(this::asset).toList();
        List<AnnualOperationInput> operations = req.operations().stream()
                .map(this::operation).toList();
        PaybackInput payback = req.payback() == null ? null : payback(req.payback());
        PaybackComparisonInput comparison = req.comparison() == null
                ? null : comparison(req.comparison());
        return new AnnualCalculationInput(assets, operations, payback, comparison);
    }

    private AssetCostInput asset(AssetRequest a) {
        return new AssetCostInput(a.assetId(), required(a.purchasePrice(), "purchasePrice"),
                required(a.residualValue(), "residualValue"),
                required(a.usefulLifeYears(), "usefulLifeYears"),
                required(a.annualFixedCashExpenses(), "annualFixedCashExpenses"),
                required(a.annualWorkingHours(), "annualWorkingHours"),
                a.catalogEquipmentId());
    }
    private AnnualOperationInput operation(OperationRequest o) {
        OperationCalendar calendar = o.calendar() == null ? null :
                new OperationCalendar(o.calendar().periodCode(),
                        required(o.calendar().workingDays(), "workingDays"),
                        required(o.calendar().hoursPerDay(), "hoursPerDay"));
        return new AnnualOperationInput(o.operationId(), o.operationCode(),
                workload(o.workload()), o.assetIds(),
                required(o.fuelLitersPerHour(), "fuelLitersPerHour"),
                required(o.fuelPricePerLiter(), "fuelPricePerLiter"),
                required(o.operatorCostPerHour(), "operatorCostPerHour"),
                required(o.oilCostPerHour(), "oilCostPerHour"),
                required(o.otherCashCostsPerHour(), "otherCashCostsPerHour"),
                o.processedHectares(), o.cropCode(), calendar);
    }
    private Workload workload(WorkloadRequest w) {
        if (w == null || w.method() == null)
            throw new IllegalArgumentException("Workload method is required");
        String method = w.method().trim().toUpperCase(Locale.ROOT);
        return switch (method) {
            case "AREA" -> {
                AreaRequest a = required(w.area(), "area");
                yield new Workload.Area(required(a.hectares(), "hectares"),
                        a.workingWidthMeters(), a.speedKmHour(),
                        a.shiftCoefficient(), a.measuredHaHour());
            }
            case "MASS" -> {
                MassRequest m = required(w.mass(), "mass");
                yield new Workload.Mass(required(m.tonnes(), "tonnes"),
                        required(m.shiftTonnesPerHour(), "shiftTonnesPerHour"));
            }
            case "TRIPS" -> {
                TripsRequest t = required(w.trips(), "trips");
                yield new Workload.Trips(required(t.count(), "count"),
                        required(t.distanceKmPerTrip(), "distanceKmPerTrip"),
                        required(t.speedKmHour(), "speedKmHour"),
                        required(t.extraHoursPerTrip(), "extraHoursPerTrip"));
            }
            case "HOURS" -> {
                HoursRequest h = required(w.hours(), "hours");
                yield new Workload.Hours(required(h.plannedHours(), "plannedHours"));
            }
            case "GRAIN_HARVEST" -> {
                GrainHarvestRequest g = required(w.grain(), "grain");
                yield new HarvestWorkload.Grain(required(g.hectares(), "hectares"),
                        required(g.workingWidthMeters(), "workingWidthMeters"),
                        required(g.speedKmHour(), "speedKmHour"), g.shiftCoefficient(),
                        g.grainYieldTonnesPerHectare(), g.nonGrainToGrainRatio(),
                        g.permittedTotalFlowKgPerSecond());
            }
            case "FORAGE_HARVEST" -> {
                ForageHarvestRequest f = required(w.forage(), "forage");
                yield new HarvestWorkload.Forage(required(f.hectares(), "hectares"),
                        required(f.workingWidthMeters(), "workingWidthMeters"),
                        required(f.speedKmHour(), "speedKmHour"), f.shiftCoefficient(),
                        f.greenMassYieldTonnesPerHectare(), f.permittedMassTonnesPerHour());
            }
            case "ROW_HARVEST" -> {
                RowHarvestRequest r = required(w.row(), "row");
                yield new HarvestWorkload.Row(required(r.hectares(), "hectares"),
                        required(r.rowCount(), "rowCount"),
                        required(r.rowSpacingMeters(), "rowSpacingMeters"),
                        required(r.speedKmHour(), "speedKmHour"), r.shiftCoefficient(),
                        r.cropYieldTonnesPerHectare(), r.permittedMassTonnesPerHour());
            }
            default -> throw new IllegalArgumentException("Unsupported workload method: " + method);
        };
    }
    private PaybackInput payback(PaybackRequest p) {
        return new PaybackInput(required(p.investment(), "investment"),
                required(p.additionalAnnualRevenue(), "additionalAnnualRevenue"),
                required(p.annualCostSavings(), "annualCostSavings"),
                required(p.additionalAnnualCashExpenses(), "additionalAnnualCashExpenses"),
                required(p.chartHorizonYears(), "chartHorizonYears"));
    }
    private PaybackComparisonInput comparison(ComparisonRequest c) {
        return new PaybackComparisonInput(
                c.purchasedAssetIds(),
                required(c.additionalInitialExpenses(), "additionalInitialExpenses"),
                required(c.baselineAnnualRevenue(), "baselineAnnualRevenue"),
                required(c.baselineAnnualCashExpenses(), "baselineAnnualCashExpenses"),
                required(c.afterAnnualRevenue(), "afterAnnualRevenue"),
                required(c.afterOtherAnnualCashExpenses(), "afterOtherAnnualCashExpenses"),
                required(c.chartHorizonYears(), "chartHorizonYears"));
    }
    private static <T> T required(T value, String name) {
        if (value == null) throw new IllegalArgumentException("Missing required field: " + name);
        return value;
    }
}
