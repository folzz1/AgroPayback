package ru.agropayback.domain.model;

public sealed interface HarvestWorkload extends Workload
        permits HarvestWorkload.Grain,
        HarvestWorkload.Forage,
        HarvestWorkload.Row {

    double hectares();
    double speedKmHour();
    Double shiftCoefficient();

    record Grain(
            double hectares,
            double workingWidthMeters,
            double speedKmHour,
            Double shiftCoefficient,
            Double grainYieldTonnesPerHectare,
            Double nonGrainToGrainRatio,
            Double permittedTotalFlowKgPerSecond
    ) implements HarvestWorkload {

        public Grain {
            validateBase(hectares, speedKmHour, shiftCoefficient);
            positive(workingWidthMeters, "workingWidthMeters");

            optionalPositive(
                    grainYieldTonnesPerHectare,
                    "grainYieldTonnesPerHectare"
            );
            optionalNonNegative(
                    nonGrainToGrainRatio,
                    "nonGrainToGrainRatio"
            );
            optionalPositive(
                    permittedTotalFlowKgPerSecond,
                    "permittedTotalFlowKgPerSecond"
            );

            if (permittedTotalFlowKgPerSecond != null
                    && (grainYieldTonnesPerHectare == null
                    || nonGrainToGrainRatio == null)) {

                throw new IllegalArgumentException(
                        "Mass limit requires grain yield and non-grain ratio"
                );
            }
        }
    }

    record Forage(
            double hectares,
            double workingWidthMeters,
            double speedKmHour,
            Double shiftCoefficient,
            Double greenMassYieldTonnesPerHectare,
            Double permittedMassTonnesPerHour
    ) implements HarvestWorkload {

        public Forage {
            validateBase(hectares, speedKmHour, shiftCoefficient);
            positive(workingWidthMeters, "workingWidthMeters");

            optionalPositive(
                    greenMassYieldTonnesPerHectare,
                    "greenMassYieldTonnesPerHectare"
            );
            optionalPositive(
                    permittedMassTonnesPerHour,
                    "permittedMassTonnesPerHour"
            );

            if (permittedMassTonnesPerHour != null
                    && greenMassYieldTonnesPerHectare == null) {

                throw new IllegalArgumentException(
                        "Mass limit requires green mass yield"
                );
            }
        }
    }

    record Row(
            double hectares,
            int rowCount,
            double rowSpacingMeters,
            double speedKmHour,
            Double shiftCoefficient,
            Double cropYieldTonnesPerHectare,
            Double permittedMassTonnesPerHour
    ) implements HarvestWorkload {

        public Row {
            validateBase(hectares, speedKmHour, shiftCoefficient);

            if (rowCount <= 0) {
                throw new IllegalArgumentException(
                        "rowCount must be positive"
                );
            }

            positive(rowSpacingMeters, "rowSpacingMeters");

            optionalPositive(
                    cropYieldTonnesPerHectare,
                    "cropYieldTonnesPerHectare"
            );
            optionalPositive(
                    permittedMassTonnesPerHour,
                    "permittedMassTonnesPerHour"
            );

            if (permittedMassTonnesPerHour != null
                    && cropYieldTonnesPerHectare == null) {

                throw new IllegalArgumentException(
                        "Mass limit requires crop yield"
                );
            }
        }
    }

    private static void validateBase(
            double hectares,
            double speedKmHour,
            Double coefficient
    ) {
        nonNegative(hectares, "hectares");
        positive(speedKmHour, "speedKmHour");

        if (coefficient != null) {
            positive(coefficient, "shiftCoefficient");

            if (coefficient > 1) {
                throw new IllegalArgumentException(
                        "shiftCoefficient must not exceed 1"
                );
            }
        }
    }

    private static void positive(double value, String name) {
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException(
                    name + " must be positive and finite"
            );
        }
    }

    private static void nonNegative(double value, String name) {
        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException(
                    name + " must be non-negative and finite"
            );
        }
    }

    private static void optionalPositive(
            Double value,
            String name
    ) {
        if (value != null) {
            positive(value, name);
        }
    }

    private static void optionalNonNegative(
            Double value,
            String name
    ) {
        if (value != null) {
            nonNegative(value, name);
        }
    }
}