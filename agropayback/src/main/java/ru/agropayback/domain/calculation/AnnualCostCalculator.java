package ru.agropayback.domain.calculation;

import ru.agropayback.domain.model.*;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.*;

/** Calculates operations once; allocates annual fixed cost by physical asset without lost cents. */
public final class AnnualCostCalculator {
    private static final MathContext MC = MathContext.DECIMAL128;
    private static final BigDecimal CENT = new BigDecimal("0.01");
    private final WorkTimeCalculator timeCalculator = new WorkTimeCalculator();
    private final PaybackCalculator paybackCalculator = new PaybackCalculator();

    public AnnualCalculationResult calculate(AnnualCalculationInput input) {
        Objects.requireNonNull(input, "input");
        Map<String, AssetCostInput> assets = new LinkedHashMap<>();
        for (AssetCostInput a : input.assets()) {
            if (assets.putIfAbsent(a.assetId(), a) != null)
                throw new IllegalArgumentException("Duplicate asset ID: " + a.assetId());
        }

        Set<String> operationIds = new HashSet<>();
        Map<String, Double> usageHours = new LinkedHashMap<>();
        Map<String, Double> seasonHours = new HashMap<>();
        Map<String, Double> seasonCapacity = new HashMap<>();
        List<OperationState> states = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        double totalHours = 0;

        for (AnnualOperationInput op : input.operations()) {
            if (!operationIds.add(op.operationId()))
                throw new IllegalArgumentException("Duplicate operation ID: " + op.operationId());
            List<AssetCostInput> participating = new ArrayList<>();
            for (String id : op.assetIds()) {
                AssetCostInput asset = assets.get(id);
                if (asset == null) throw new IllegalArgumentException("Unknown asset ID: " + id);
                participating.add(asset);
            }
            // All financial inputs are checked by the existing domain input constructor.
            new CostCalculationInput(op.annualWorkload(), participating,
                    op.fuelLitersPerHour(), op.fuelPricePerLiter(),
                    op.operatorCostPerHour(), op.oilCostPerHour(),
                    op.otherCashCostsPerHour(), op.processedHectares());
            WorkTimeResult time = timeCalculator.calculate(op.annualWorkload());
            double hours = time.hours();
            totalHours += hours;
            if (!Double.isFinite(totalHours)) throw new IllegalArgumentException("Hours overflow");
            BigDecimal h = BigDecimal.valueOf(hours);
            BigDecimal rate = op.fuelLitersPerHour().multiply(op.fuelPricePerLiter())
                    .add(op.operatorCostPerHour())
                    .add(op.oilCostPerHour())
                    .add(op.otherCashCostsPerHour());
            OperationState state = new OperationState(op, hours,
                    money(h.multiply(rate)), time.warnings());
            states.add(state);
            for (AssetCostInput a : participating) {
                double newHours = usageHours.getOrDefault(a.assetId(), 0d) + hours;
                if (!Double.isFinite(newHours))
                    throw new IllegalArgumentException("Asset hours overflow: " + a.assetId());
                if (newHours > a.annualWorkingHours() + 1e-8)
                    throw new IllegalArgumentException("Annual hours exceeded for asset: " + a.assetId());
                usageHours.put(a.assetId(), newHours);
                if (op.calendar() != null) {
                    String key = a.assetId() + "\u0000" + op.calendar().periodCode();
                    double capacity = op.calendar().availableHours();
                    Double oldCapacity = seasonCapacity.putIfAbsent(key, capacity);
                    if (oldCapacity != null && Math.abs(oldCapacity - capacity) > 1e-7)
                        throw new IllegalArgumentException("Conflicting season capacities for " + key.replace('\u0000', '/'));
                    double seasonTotal = seasonHours.merge(key, hours, Double::sum);
                    if (seasonTotal > capacity + 1e-8)
                        throw new IllegalArgumentException("Season hours exceeded for " + key.replace('\u0000', '/'));
                }
            }
            if (op.calendar() == null)
                warnings.add(op.operationId() + ": сезонный календарь не задан — доступность в сезон не проверена");
            for (String warning : time.warnings())
                warnings.add(op.operationId() + ": " + warning);
        }

        BigDecimal annualFixed = BigDecimal.ZERO;
        BigDecimal annualDep = BigDecimal.ZERO;
        for (AssetCostInput a : assets.values()) {
            BigDecimal fixed = money(a.annualFixedCashExpenses());
            BigDecimal dep = money(a.purchasePrice().subtract(a.residualValue())
                    .divide(BigDecimal.valueOf(a.usefulLifeYears()), MC));
            annualFixed = annualFixed.add(fixed);
            annualDep = annualDep.add(dep);
            // Allocate each asset only to operations where it actually participates.
            List<Integer> indexes = new ArrayList<>();
            for (int i = 0; i < states.size(); i++) {
                if (states.get(i).op.assetIds().contains(a.assetId())) indexes.add(i);
            }
            allocate(states, indexes, fixed, a.annualWorkingHours(), false);
            allocate(states, indexes, dep, a.annualWorkingHours(), true);
            if (indexes.isEmpty())
                warnings.add("Asset is not used: " + a.assetId());
        }

        BigDecimal variable = BigDecimal.ZERO;
        BigDecimal allocatedFixed = BigDecimal.ZERO;
        BigDecimal allocatedDep = BigDecimal.ZERO;
        List<AnnualOperationResult> results = new ArrayList<>();
        for (OperationState s : states) {
            BigDecimal cash = s.variable.add(s.fixed);
            BigDecimal full = cash.add(s.depreciation);
            double q = CostCalculator.quantity(s.op.annualWorkload());
            Double hectares = CostCalculator.hectares(s.op.annualWorkload(), s.op.processedHectares());
            String unit = CostCalculator.unit(s.op.annualWorkload());
            BigDecimal perHour = s.hours <= 0 ? null : full.divide(
                    BigDecimal.valueOf(s.hours), 2, RoundingMode.HALF_UP);
            BigDecimal perUnit = q <= 0 ? null : full.divide(
                    BigDecimal.valueOf(q), 2, RoundingMode.HALF_UP);
            BigDecimal perHa = hectares == null || hectares <= 0 ? null : full.divide(
                    BigDecimal.valueOf(hectares), 2, RoundingMode.HALF_UP);
            CostCalculationResult cost = new CostCalculationResult(s.hours,
                    s.variable, s.fixed, s.depreciation, cash, full, perHour,
                    perHa, perUnit, unit, s.warnings);
            results.add(new AnnualOperationResult(s.op.operationId(),
                    s.op.operationCode(), s.op.assetIds(), cost));
            variable = variable.add(s.variable);
            allocatedFixed = allocatedFixed.add(s.fixed);
            allocatedDep = allocatedDep.add(s.depreciation);
        }
        BigDecimal unallocatedFixed = annualFixed.subtract(allocatedFixed);
        BigDecimal unallocatedDep = annualDep.subtract(allocatedDep);
        if (unallocatedFixed.signum() < 0 || unallocatedDep.signum() < 0)
            throw new IllegalStateException("Allocated annual expenses exceeded annual totals");
        BigDecimal operationsCash = variable.add(allocatedFixed);
        BigDecimal operationsFull = operationsCash.add(allocatedDep);
        // Ownership cost includes idle equipment; not necessarily equal to operation cost.
        BigDecimal annualCash = variable.add(annualFixed);
        BigDecimal annualFull = annualCash.add(annualDep);

        PaybackResult payback = null;
        if (input.comparisonInput() != null) {
            PaybackComparisonInput cmp = input.comparisonInput();
            BigDecimal investment = cmp.additionalInitialExpenses();
            for (String id : cmp.purchasedAssetIds()) {
                AssetCostInput asset = assets.get(id);
                if (asset == null)
                    throw new IllegalArgumentException("Unknown purchased asset ID: " + id);
                investment = investment.add(asset.purchasePrice());
            }
            // Baseline = revenue - all baseline expenses.
            // After = revenue - other after expenses - all calculated machinery cash expenses.
            BigDecimal baselineNet = cmp.baselineAnnualRevenue()
                    .subtract(cmp.baselineAnnualCashExpenses());
            BigDecimal afterNet = cmp.afterAnnualRevenue()
                    .subtract(cmp.afterOtherAnnualCashExpenses())
                    .subtract(annualCash);
            payback = paybackCalculator.calculateFromCashFlow(investment,
                    afterNet.subtract(baselineNet), cmp.chartHorizonYears());
            for (String id : cmp.purchasedAssetIds()) {
                AssetCostInput a = assets.get(id);
                if (payback.paybackYears() != null &&
                        payback.paybackYears().compareTo(
                                BigDecimal.valueOf(a.usefulLifeYears())) > 0)
                    warnings.add("Окупаемость дольше срока службы: " + id);
            }
        } else if (input.paybackInput() != null) {
            payback = paybackCalculator.calculate(input.paybackInput());
            warnings.add("Ручной режим окупаемости: годовой денежный поток введён отдельно от расходов операций");
        }
        if (payback != null && !"PAID_BACK".equals(payback.status())) {
            warnings.add("NO_PAYBACK".equals(payback.status())
                    ? "Покупка не окупается при заданном денежном потоке"
                    : "Вложения не окупаются в заданном горизонте");
        }
        if (unallocatedFixed.signum() > 0 || unallocatedDep.signum() > 0)
            warnings.add("Часть годовых расходов владения не распределена на выбранные операции");

        return new AnnualCalculationResult(results, usageHours, totalHours,
                variable, allocatedFixed, allocatedDep, operationsCash, operationsFull,
                annualFixed, annualDep, unallocatedFixed, unallocatedDep,
                annualCash, annualFull, payback, warnings);
    }

    /** Proportionate allocation by exact shares; largest-remainder distributes the cents.
     * Target is the rounded sum of raw allocations (may be less than annual amount). */
    private static void allocate(List<OperationState> states, List<Integer> indexes,
            BigDecimal annualAmount, double availableHours, boolean depreciation) {
        if (indexes.isEmpty() || annualAmount.signum() == 0) return;
        List<Share> shares = new ArrayList<>();
        BigDecimal rawTotal = BigDecimal.ZERO;
        BigDecimal floorTotal = BigDecimal.ZERO;
        for (int index : indexes) {
            BigDecimal raw = annualAmount.multiply(BigDecimal.valueOf(states.get(index).hours))
                    .divide(BigDecimal.valueOf(availableHours), MC);
            rawTotal = rawTotal.add(raw);
            BigDecimal floor = raw.setScale(2, RoundingMode.DOWN);
            floorTotal = floorTotal.add(floor);
            shares.add(new Share(index, floor, raw.subtract(floor)));
        }
        BigDecimal target = money(rawTotal);
        long extraCents = target.subtract(floorTotal).movePointRight(2).longValueExact();
        shares.sort(Comparator.comparing(Share::fraction).reversed()
                .thenComparingInt(Share::index));
        for (int i = 0; i < shares.size(); i++) {
            Share share = shares.get(i);
            BigDecimal allocated = share.floor().add(i < extraCents ? CENT : BigDecimal.ZERO);
            OperationState s = states.get(share.index());
            if (depreciation) s.depreciation = s.depreciation.add(allocated);
            else s.fixed = s.fixed.add(allocated);
        }
    }

    private record Share(int index, BigDecimal floor, BigDecimal fraction) {}
    private static BigDecimal money(BigDecimal x) {
        return x.setScale(2, RoundingMode.HALF_UP);
    }
    private static final class OperationState {
        final AnnualOperationInput op;
        final double hours;
        final BigDecimal variable;
        final List<String> warnings;
        BigDecimal fixed = BigDecimal.ZERO;
        BigDecimal depreciation = BigDecimal.ZERO;
        OperationState(AnnualOperationInput op, double hours,
                BigDecimal variable, List<String> warnings) {
            this.op = op;
            this.hours = hours;
            this.variable = variable;
            this.warnings = List.copyOf(warnings);
        }
    }
}
