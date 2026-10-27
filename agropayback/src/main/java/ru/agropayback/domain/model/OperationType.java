package ru.agropayback.domain.model;

public record OperationType(
        Long id,
        String code,
        String name,
        String calculationMethod
) {
}