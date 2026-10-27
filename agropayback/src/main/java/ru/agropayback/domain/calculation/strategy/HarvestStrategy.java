package ru.agropayback.domain.calculation.strategy;

import ru.agropayback.domain.calculation.WorkTimeResult;
import ru.agropayback.domain.model.HarvestWorkload;

import java.util.ArrayList;
import java.util.List;

public final class HarvestStrategy
        implements CalculationStrategy<HarvestWorkload> {

    @Override
    public WorkTimeResult calculate(HarvestWorkload workload) {

        double geometricProductivity = switch (workload) {

            case HarvestWorkload.Grain grain ->
                    grain.workingWidthMeters()
                            * grain.speedKmHour() / 10.0;

            case HarvestWorkload.Forage forage ->
                    forage.workingWidthMeters()
                            * forage.speedKmHour() / 10.0;

            case HarvestWorkload.Row row ->
                    row.rowCount()
                            * row.rowSpacingMeters()
                            * row.speedKmHour() / 10.0;
        };

        requireProductivity(geometricProductivity);

        double productivity = geometricProductivity;
        List<String> warnings = new ArrayList<>();

        switch (workload) {

            case HarvestWorkload.Grain grain -> {

                if (grain.permittedTotalFlowKgPerSecond() == null) {

                    warnings.add(
                            "Неизвестен допустимый общий поток массы "
                                    + "комбайна: массовое ограничение "
                                    + "не учтено."
                    );

                } else {
                    double massLimitHaPerHour =
                            3.6 * grain.permittedTotalFlowKgPerSecond()
                                    / (
                                    grain.grainYieldTonnesPerHectare()
                                            * (1.0 + grain.nonGrainToGrainRatio())
                            );

                    requireProductivity(massLimitHaPerHour);

                    productivity = Math.min(
                            productivity,
                            massLimitHaPerHour
                    );
                }
            }

            case HarvestWorkload.Forage forage -> {

                if (forage.permittedMassTonnesPerHour() == null) {

                    warnings.add(
                            "Неизвестна допустимая массовая "
                                    + "производительность: ограничение "
                                    + "не учтено."
                    );

                } else {
                    double massLimitHaPerHour =
                            forage.permittedMassTonnesPerHour()
                                    / forage.greenMassYieldTonnesPerHectare();

                    requireProductivity(massLimitHaPerHour);

                    productivity = Math.min(
                            productivity,
                            massLimitHaPerHour
                    );
                }
            }

            case HarvestWorkload.Row row -> {

                if (row.permittedMassTonnesPerHour() == null) {

                    warnings.add(
                            "Неизвестна допустимая массовая "
                                    + "производительность: ограничение "
                                    + "не учтено."
                    );

                } else {
                    double massLimitHaPerHour =
                            row.permittedMassTonnesPerHour()
                                    / row.cropYieldTonnesPerHectare();

                    requireProductivity(massLimitHaPerHour);

                    productivity = Math.min(
                            productivity,
                            massLimitHaPerHour
                    );
                }
            }
        }

        if (workload.shiftCoefficient() != null) {
            productivity *= workload.shiftCoefficient();
        } else {
            warnings.add(
                    "Не задан коэффициент сменного времени: "
                            + "получена теоретическая, а не сменная "
                            + "производительность."
            );
        }

        requireProductivity(productivity);

        double hours = workload.hectares() / productivity;

        return new WorkTimeResult(
                hours,
                List.copyOf(warnings)
        );
    }

    private static void requireProductivity(double productivity) {
        if (!Double.isFinite(productivity) || productivity <= 0) {
            throw new IllegalArgumentException(
                    "Calculated productivity must be positive and finite"
            );
        }
    }
}