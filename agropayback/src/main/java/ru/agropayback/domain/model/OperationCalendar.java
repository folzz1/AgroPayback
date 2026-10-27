package ru.agropayback.domain.model;

/** Optional operation season. Equal periodCode across operations means shared time window. */
public record OperationCalendar(String periodCode, int workingDays, double hoursPerDay) {
    public OperationCalendar {
        if (periodCode == null || periodCode.isBlank())
            throw new IllegalArgumentException("Calendar periodCode is required");
        if (workingDays <= 0)
            throw new IllegalArgumentException("workingDays must be positive");
        if (!Double.isFinite(hoursPerDay) || hoursPerDay <= 0 || hoursPerDay > 24)
            throw new IllegalArgumentException("hoursPerDay must be within (0,24]");
        if (!Double.isFinite(workingDays * hoursPerDay))
            throw new IllegalArgumentException("Invalid calendar duration");
    }
    public double availableHours() { return workingDays * hoursPerDay; }
}
