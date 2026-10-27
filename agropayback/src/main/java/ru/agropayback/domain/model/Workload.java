package ru.agropayback.domain.model;

public sealed interface Workload
        permits Workload.Area, Workload.Mass,
        Workload.Trips, Workload.Hours,
        HarvestWorkload {

    record Area(
            double hectares,
            Double workingWidthMeters,
            Double speedKmHour,
            Double shiftCoefficient,
            Double measuredHaHour
    ) implements Workload {

        public Area {
            nonNegative(hectares, "hectares");

            if (measuredHaHour != null) {
                positive(measuredHaHour, "measuredHaHour");

                if (workingWidthMeters != null
                        || speedKmHour != null
                        || shiftCoefficient != null) {
                    throw new IllegalArgumentException(
                            "Choose measured productivity or geometry"
                    );
                }
            } else {
                if (workingWidthMeters == null || speedKmHour == null) {
                    throw new IllegalArgumentException(
                            "Width and speed are required"
                    );
                }

                positive(workingWidthMeters, "workingWidthMeters");
                positive(speedKmHour, "speedKmHour");

                if (shiftCoefficient != null) {
                    positive(shiftCoefficient, "shiftCoefficient");

                    if (shiftCoefficient > 1) {
                        throw new IllegalArgumentException(
                                "Shift coefficient must not exceed 1"
                        );
                    }
                }
            }
        }

        public static Area byGeometry(
                double hectares,
                double widthMeters,
                double speedKmHour,
                Double shiftCoefficient
        ) {
            return new Area(
                    hectares, widthMeters, speedKmHour,
                    shiftCoefficient, null
            );
        }

        public static Area byMeasurement(
                double hectares,
                double measuredHaHour
        ) {
            return new Area(
                    hectares, null, null, null, measuredHaHour
            );
        }
    }

    record Mass(
            double tonnes,
            double shiftTonnesPerHour
    ) implements Workload {

        public Mass {
            nonNegative(tonnes, "tonnes");
            positive(shiftTonnesPerHour, "shiftTonnesPerHour");
        }
    }

    record Trips(
            int count,
            double distanceKmPerTrip,
            double speedKmHour,
            double extraHoursPerTrip
    ) implements Workload {

        public Trips {
            if (count < 0) {
                throw new IllegalArgumentException(
                        "Trip count cannot be negative"
                );
            }

            nonNegative(distanceKmPerTrip, "distanceKmPerTrip");
            positive(speedKmHour, "speedKmHour");
            nonNegative(extraHoursPerTrip, "extraHoursPerTrip");
        }
    }

    record Hours(double plannedHours) implements Workload {

        public Hours {
            nonNegative(plannedHours, "plannedHours");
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
}