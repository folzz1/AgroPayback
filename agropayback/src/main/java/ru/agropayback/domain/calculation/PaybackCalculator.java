package ru.agropayback.domain.calculation;

import ru.agropayback.domain.model.PaybackInput;
import ru.agropayback.domain.model.PaybackResult;
import ru.agropayback.domain.model.PaybackResult.CashFlowPoint;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class PaybackCalculator {
    // Old manual mode remains available.
    public PaybackResult calculate(PaybackInput input) {
        Objects.requireNonNull(input);
        BigDecimal annualFlow = input.additionalAnnualRevenue()
                .add(input.annualCostSavings())
                .subtract(input.additionalAnnualCashExpenses());
        return calculateFromCashFlow(input.investment(), annualFlow,
                input.chartHorizonYears());
    }

    // Works with positive or negative DELTA cash flows (baseline vs purchase).
    public PaybackResult calculateFromCashFlow(BigDecimal investment,
            BigDecimal annualFlow, int chartHorizonYears) {
        Objects.requireNonNull(investment, "investment");
        Objects.requireNonNull(annualFlow, "annualFlow");
        if (investment.signum() <= 0)
            throw new IllegalArgumentException("New investment must be positive");
        if (chartHorizonYears < 1 || chartHorizonYears > 50)
            throw new IllegalArgumentException("Chart horizon must be between 1 and 50 years");

        BigDecimal years = null;
        BigDecimal months = null;
        String status;
        if (annualFlow.signum() <= 0) {
            status = "NO_PAYBACK";
        } else {
            BigDecimal theoreticalYears = investment.divide(annualFlow, 12, RoundingMode.HALF_UP);
            if (theoreticalYears.compareTo(BigDecimal.valueOf(chartHorizonYears)) > 0) {
                status = "BEYOND_HORIZON";
            } else {
                status = "PAID_BACK";
                years = theoreticalYears.setScale(6, RoundingMode.HALF_UP);
                months = investment.multiply(BigDecimal.valueOf(12))
                        .divide(annualFlow, 2, RoundingMode.HALF_UP);
            }
        }
        List<CashFlowPoint> chart = new ArrayList<>();
        for (int year = 0; year <= chartHorizonYears; year++) {
            BigDecimal balance = annualFlow.multiply(BigDecimal.valueOf(year))
                    .subtract(investment).setScale(2, RoundingMode.HALF_UP);
            chart.add(new CashFlowPoint(year, balance));
        }
        return new PaybackResult(annualFlow.setScale(2, RoundingMode.HALF_UP),
                years, months, chart, status);
    }
}
