package ru.agropayback.domain.calculation.strategy;

import ru.agropayback.domain.calculation.WorkTimeResult;
import ru.agropayback.domain.model.Workload;

import java.util.List;

public final class TripStrategy
        implements CalculationStrategy<Workload.Trips> {

    @Override
    public WorkTimeResult calculate(Workload.Trips workload) {

        double hoursPerTrip =
                workload.distanceKmPerTrip()
                        / workload.speedKmHour()
                        + workload.extraHoursPerTrip();

        return new WorkTimeResult(
                workload.count() * hoursPerTrip,
                List.of()
        );
    }
}