package ru.agropayback.domain.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/** A positive payback beyond the selected horizon is deliberately not reported as achieved. */
public record PaybackResult(
        BigDecimal annualNetCashFlow,
        BigDecimal paybackYears,
        BigDecimal paybackMonths,
        List<CashFlowPoint> cashFlowChart,
        String status
) {
    public PaybackResult {
        cashFlowChart = List.copyOf(Objects.requireNonNull(cashFlowChart));
    }
    public record CashFlowPoint(int year, BigDecimal cumulativeCashFlow) {}
}
