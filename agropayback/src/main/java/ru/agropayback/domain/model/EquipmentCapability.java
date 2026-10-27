package ru.agropayback.domain.model;

public record EquipmentCapability(
        Long id,
        String operationCode,
        String operationName,
        String calculationMethod,
        String cropCode,
        String cropName,
        String sourceUrl
) {
}