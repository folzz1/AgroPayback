package ru.agropayback.domain.calculation.strategy;

import ru.agropayback.domain.calculation.WorkTimeResult;
import ru.agropayback.domain.model.Workload;

public interface CalculationStrategy<T extends Workload> {

    WorkTimeResult calculate(T workload);
}