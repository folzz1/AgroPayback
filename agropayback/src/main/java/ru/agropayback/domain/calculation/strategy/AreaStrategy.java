package ru.agropayback.domain.calculation.strategy;

import ru.agropayback.domain.calculation.WorkTimeResult;
import ru.agropayback.domain.model.Workload;

import java.util.List;

public final class AreaStrategy
        implements CalculationStrategy<Workload.Area> {

    @Override
    public WorkTimeResult calculate(Workload.Area workload) {

        double productivity;
        List<String> warnings = List.of();

        if (workload.measuredHaHour() != null) {
            productivity = workload.measuredHaHour();
        } else {
            productivity = workload.workingWidthMeters()
                    * workload.speedKmHour() / 10.0;

            if (workload.shiftCoefficient() != null) {
                productivity *= workload.shiftCoefficient();
            } else {
                warnings = List.of(
                        "Не задан коэффициент использования сменного времени: "
                                + "расчёт основан на идеальной геометрической "
                                + "производительности."
                );
            }
        }

        return new WorkTimeResult(
                workload.hectares() / productivity,
                warnings
        );
    }
}