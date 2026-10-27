package ru.agropayback.domain.model;

import java.util.Map;

public record Equipment(
        Long id,
        String code,
        String modelName,
        String equipmentKind,
        String manufacturer,
        String categoryCode,
        String categoryName,
        Map<String, Object> technicalSpecs
) {
}