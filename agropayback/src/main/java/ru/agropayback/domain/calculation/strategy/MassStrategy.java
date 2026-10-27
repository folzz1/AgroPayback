package ru.agropayback.domain.calculation.strategy;

import ru.agropayback.domain.calculation.WorkTimeResult;
import ru.agropayback.domain.model.Workload;

import java.util.List;

public final class MassStrategy
        implements CalculationStrategy<Workload.Mass> {

    @Override
    public WorkTimeResult calculate(Workload.Mass workload) {
        return new WorkTimeResult(
                workload.tonnes() / workload.shiftTonnesPerHour(),
                List.of()
        );
    }
}