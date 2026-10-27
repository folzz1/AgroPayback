package ru.agropayback.domain.calculation;

import ru.agropayback.domain.model.*;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/** Standalone operation calculation; prefer AnnualCostCalculator for several operations. */
public final class CostCalculator {
    private static final MathContext MC = MathContext.DECIMAL128;
    private final WorkTimeCalculator timeCalculator = new WorkTimeCalculator();

    public CostCalculationResult calculate(CostCalculationInput input) {
        WorkTimeResult time = timeCalculator.calculate(input.annualWorkload());
        double hours = time.hours();
        BigDecimal h = BigDecimal.valueOf(hours);
        BigDecimal variable = money(h.multiply(
                input.fuelLitersPerHour().multiply(input.fuelPricePerLiter())
                .add(input.operatorCostPerHour())
                .add(input.oilCostPerHour())
                .add(input.otherCashCostsPerHour())));
        BigDecimal rawFixed = BigDecimal.ZERO;
        BigDecimal rawDep = BigDecimal.ZERO;
        for (AssetCostInput asset : input.assets()) {
            if (hours > asset.annualWorkingHours() + 1e-8)
                throw new IllegalArgumentException("Annual hours exceeded for " + asset.assetId());
            BigDecimal share = h.divide(BigDecimal.valueOf(asset.annualWorkingHours()), MC);
            rawFixed = rawFixed.add(asset.annualFixedCashExpenses().multiply(share));
            BigDecimal annualDep = asset.purchasePrice().subtract(asset.residualValue())
                    .divide(BigDecimal.valueOf(asset.usefulLifeYears()), MC);
            rawDep = rawDep.add(annualDep.multiply(share));
        }
        BigDecimal fixed = money(rawFixed);
        BigDecimal dep = money(rawDep);
        BigDecimal cash = variable.add(fixed);
        BigDecimal full = cash.add(dep);
        double quantity = quantity(input.annualWorkload());
        Double hectares = hectares(input.annualWorkload(), input.processedHectares());
        String unit = unit(input.annualWorkload());
        BigDecimal perHour = hours <= 0 ? null : full.divide(h, 2, RoundingMode.HALF_UP);
        BigDecimal perUnit = quantity <= 0 ? null : full.divide(
                BigDecimal.valueOf(quantity), 2, RoundingMode.HALF_UP);
        BigDecimal perHa = hectares == null || hectares <= 0 ? null : full.divide(
                BigDecimal.valueOf(hectares), 2, RoundingMode.HALF_UP);
        return new CostCalculationResult(hours, variable, fixed, dep, cash, full,
                perHour, perHa, perUnit, unit, time.warnings());
    }

    public static double quantity(Workload w) {
        if (w instanceof Workload.Area a) return a.hectares();
        if (w instanceof HarvestWorkload h) return h.hectares();
        if (w instanceof Workload.Mass m) return m.tonnes();
        if (w instanceof Workload.Trips t) return t.count();
        return 0;
    }

    public static Double hectares(Workload w, Double processedHectares) {
        if (w instanceof Workload.Area a) return a.hectares();
        if (w instanceof HarvestWorkload h) return h.hectares();
        return processedHectares;
    }

    public static String unit(Workload w) {
        if (w instanceof Workload.Area || w instanceof HarvestWorkload) return "ha";
        if (w instanceof Workload.Mass) return "t";
        if (w instanceof Workload.Trips) return "trip";
        return null;
    }

    private static BigDecimal money(BigDecimal x) {
        return x.setScale(2, RoundingMode.HALF_UP);
    }
}
