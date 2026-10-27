package ru.agropayback.domain.calculation;

import ru.agropayback.domain.calculation.strategy.*;
import ru.agropayback.domain.model.Workload;
import ru.agropayback.domain.model.HarvestWorkload;

public final class WorkTimeCalculator {

    private final AreaStrategy area = new AreaStrategy();
    private final MassStrategy mass = new MassStrategy();
    private final TripStrategy trips = new TripStrategy();
    private final HoursStrategy hours = new HoursStrategy();
    private final HarvestStrategy harvest = new HarvestStrategy();

    public WorkTimeResult calculate(Workload workload) {
        return switch (workload) {
            case Workload.Area w -> area.calculate(w);
            case Workload.Mass w -> mass.calculate(w);
            case Workload.Trips w -> trips.calculate(w);
            case Workload.Hours w -> hours.calculate(w);
            case HarvestWorkload w -> harvest.calculate(w);
        };
    }
}