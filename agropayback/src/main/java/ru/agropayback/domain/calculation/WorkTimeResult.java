package ru.agropayback.domain.calculation;

import java.util.List;
import java.util.Objects;

public record WorkTimeResult(
        double hours,
        List<String> warnings
) {

    public WorkTimeResult {
        if (!Double.isFinite(hours) || hours < 0) {
            throw new IllegalArgumentException(
                    "Calculated hours must be finite and non-negative"
            );
        }

        warnings = List.copyOf(
                Objects.requireNonNull(warnings)
        );
    }
}