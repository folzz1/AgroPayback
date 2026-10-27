package ru.agropayback.presentation.dto.response;

import ru.agropayback.domain.model.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record CalculationResponse(
        List<OperationResponse> operations,
        Map<String, Double> annualHoursByAsset,
        double totalOperationHours,
        BigDecimal variableCashCosts,
        BigDecimal allocatedFixedCashCosts,
        BigDecimal allocatedDepreciation,
        BigDecimal totalCashCosts,
        BigDecimal fullCost,
        BigDecimal totalAnnualFixedCashCosts,
        BigDecimal totalAnnualDepreciation,
        BigDecimal unallocatedFixedCashCosts,
        BigDecimal unallocatedDepreciation,
        BigDecimal fullAnnualCashCosts,
        BigDecimal fullAnnualCost,
        PaybackResponse payback,
        List<String> warnings
) {
    public static CalculationResponse from(AnnualCalculationResult r) {
        return new CalculationResponse(
                r.operations().stream().map(OperationResponse::from).toList(),
                r.annualHoursByAsset(), r.totalOperationHours(),
                r.variableCashCosts(), r.allocatedFixedCashCosts(),
                r.allocatedDepreciation(), r.totalCashCosts(), r.fullCost(),
                r.totalAnnualFixedCashCosts(), r.totalAnnualDepreciation(),
                r.unallocatedFixedCashCosts(), r.unallocatedDepreciation(),
                r.fullAnnualCashCosts(), r.fullAnnualCost(),
                r.paybackResult() == null ? null : PaybackResponse.from(r.paybackResult()),
                r.warnings());
    }
    public record OperationResponse(String operationId, String operationCode,
            List<String> assetIds, CostResponse cost) {
        public static OperationResponse from(AnnualOperationResult r) {
            return new OperationResponse(r.operationId(), r.operationCode(),
                    r.assetIds(), CostResponse.from(r.costResult()));
        }
    }
    public record CostResponse(
            double annualHours, BigDecimal variableCashCosts,
            BigDecimal allocatedFixedCashCosts, BigDecimal allocatedDepreciation,
            BigDecimal totalCashCosts, BigDecimal fullCost,
            BigDecimal costPerHour, BigDecimal costPerHectare,
            BigDecimal costPerUnit, String unit, List<String> warnings
    ) {
        public static CostResponse from(CostCalculationResult r) {
            return new CostResponse(r.annualHours(), r.variableCashCosts(),
                    r.allocatedFixedCashCosts(), r.allocatedDepreciation(),
                    r.totalCashCosts(), r.fullCost(), r.costPerHour(),
                    r.costPerHectare(), r.costPerUnit(), r.unit(), r.warnings());
        }
    }
    public record PaybackResponse(BigDecimal annualNetCashFlow,
            BigDecimal paybackYears, BigDecimal paybackMonths,
            List<CashFlowPointResponse> cashFlowChart, String status) {
        public static PaybackResponse from(PaybackResult r) {
            return new PaybackResponse(r.annualNetCashFlow(), r.paybackYears(),
                    r.paybackMonths(), r.cashFlowChart().stream()
                    .map(p -> new CashFlowPointResponse(p.year(), p.cumulativeCashFlow()))
                    .toList(), r.status());
        }
    }
    public record CashFlowPointResponse(int year, BigDecimal cumulativeCashFlow) {}
}
