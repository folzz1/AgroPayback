package ru.agropayback.domain.calculation.strategy;

import ru.agropayback.domain.calculation.WorkTimeResult;
import ru.agropayback.domain.model.Workload;

import java.util.List;

public final class HoursStrategy
        implements CalculationStrategy<Workload.Hours> {

    @Override
    public WorkTimeResult calculate(Workload.Hours workload) {
        return new WorkTimeResult(
                workload.plannedHours(),
                List.of()
        );
    }
}